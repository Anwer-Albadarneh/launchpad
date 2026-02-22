package com.launchpad.service.scraper;

import com.launchpad.model.App;
import com.launchpad.model.Source;
import com.launchpad.repository.AppRepository;
import com.launchpad.repository.SourceRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class ProductHuntScraperService implements ScraperService {

    private static final Logger log = LoggerFactory.getLogger(ProductHuntScraperService.class);
    private static final String SOURCE_NAME = "producthunt";
    private static final String BASE_URL = "https://www.producthunt.com";
    private static final String USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private final AppRepository appRepository;
    private final SourceRepository sourceRepository;
    private final CategoryDetector categoryDetector;

    public ProductHuntScraperService(AppRepository appRepository, SourceRepository sourceRepository,
                                      CategoryDetector categoryDetector) {
        this.appRepository = appRepository;
        this.sourceRepository = sourceRepository;
        this.categoryDetector = categoryDetector;
    }

    @Override
    public String getSourceName() {
        return SOURCE_NAME;
    }

    @Override
    public int scrape() {
        log.info("Starting Product Hunt scrape...");
        Source source = sourceRepository.findByName(SOURCE_NAME).orElse(null);
        if (source == null) {
            log.error("Source '{}' not found in database.", SOURCE_NAME);
            return 0;
        }

        int saved = 0;
        try {
            Document doc = Jsoup.connect(BASE_URL)
                .userAgent(USER_AGENT)
                .timeout(15000)
                .get();

            // Product Hunt renders product cards with data attributes
            // Try multiple selectors since PH changes their HTML frequently
            Elements productLinks = doc.select("a[href^=/posts/]");

            if (productLinks.isEmpty()) {
                // Fallback: look for any links that look like product pages
                productLinks = doc.select("a[href*=/posts/]");
            }

            java.util.Set<String> seen = new java.util.HashSet<>();

            for (Element link : productLinks) {
                try {
                    String href = link.attr("href");
                    String slug = extractSlug(href);
                    if (slug == null || slug.isEmpty() || seen.contains(slug)) continue;
                    seen.add(slug);

                    // Check deduplication
                    if (appRepository.findBySourceIdAndExternalId(source.getId(), slug).isPresent()) {
                        continue;
                    }

                    // Extract text from the link and its parent
                    String name = extractName(link);
                    if (name == null || name.length() < 2) continue;

                    String description = extractDescription(link);
                    String url = BASE_URL + href;

                    // Try to extract upvote count from nearby elements
                    int upvotes = extractUpvotes(link);

                    App app = new App();
                    app.setName(name);
                    app.setDescription(description != null ? description : name);
                    app.setUrl(url);
                    app.setSource(source);
                    app.setCategory(categoryDetector.detect(name, description));
                    app.setExternalId(slug);
                    app.setLaunchDate(LocalDate.now());
                    app.setScrapedAt(LocalDateTime.now());
                    app.setUpvotesFromSource(upvotes);

                    appRepository.save(app);
                    saved++;
                    log.debug("Saved PH app: {}", name);

                } catch (Exception e) {
                    log.warn("Failed to process PH product link: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Failed to scrape Product Hunt: {}", e.getMessage());
        }

        log.info("Product Hunt scrape complete. Saved {} new apps.", saved);
        return saved;
    }

    private String extractSlug(String href) {
        // /posts/some-product-name -> some-product-name
        if (href == null) return null;
        String[] parts = href.split("/posts/");
        if (parts.length < 2) return null;
        String slug = parts[1].split("[?#]")[0].trim();
        return slug.isEmpty() ? null : slug;
    }

    private String extractName(Element link) {
        // Try direct text, or first child heading/span
        String text = link.ownText().trim();
        if (!text.isEmpty() && text.length() > 2) return text;

        Element heading = link.selectFirst("h2, h3, h4, strong");
        if (heading != null) return heading.text().trim();

        // Try first meaningful text node
        text = link.text().trim();
        if (text.length() > 100) text = text.substring(0, 100);
        return text.isEmpty() ? null : text;
    }

    private String extractDescription(Element link) {
        // Look for description in sibling or parent elements
        Element parent = link.parent();
        if (parent == null) return null;

        Element desc = parent.selectFirst("p, [class*=tagline], [class*=description]");
        if (desc != null) return desc.text().trim();

        // Check next sibling
        Element sibling = link.nextElementSibling();
        if (sibling != null) {
            String text = sibling.text().trim();
            if (!text.isEmpty() && text.length() > 5) return text;
        }

        return null;
    }

    private int extractUpvotes(Element link) {
        // Look for upvote count near the product link
        Element container = link.parent();
        for (int i = 0; i < 3 && container != null; i++) {
            Element voteEl = container.selectFirst("[class*=vote], [class*=upvote], button");
            if (voteEl != null) {
                String text = voteEl.text().replaceAll("[^0-9]", "");
                if (!text.isEmpty()) {
                    try {
                        return Integer.parseInt(text);
                    } catch (NumberFormatException ignored) {}
                }
            }
            container = container.parent();
        }
        return 0;
    }
}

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
public class IndieHackersScraperService implements ScraperService {

    private static final Logger log = LoggerFactory.getLogger(IndieHackersScraperService.class);
    private static final String SOURCE_NAME = "indiehackers";
    private static final String PRODUCTS_URL = "https://www.indiehackers.com/products";
    private static final String BASE_URL = "https://www.indiehackers.com";
    private static final String USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private final AppRepository appRepository;
    private final SourceRepository sourceRepository;
    private final CategoryDetector categoryDetector;

    public IndieHackersScraperService(AppRepository appRepository, SourceRepository sourceRepository,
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
        log.info("Starting IndieHackers scrape...");
        Source source = sourceRepository.findByName(SOURCE_NAME).orElse(null);
        if (source == null) {
            log.error("Source '{}' not found in database.", SOURCE_NAME);
            return 0;
        }

        int saved = 0;
        try {
            Document doc = Jsoup.connect(PRODUCTS_URL)
                .userAgent(USER_AGENT)
                .timeout(15000)
                .get();

            // Try multiple selectors — IndieHackers changes HTML frequently
            Elements productCards = doc.select("a[href*=/product/]");

            if (productCards.isEmpty()) {
                // Fallback selectors
                productCards = doc.select("[class*=product] a, .product-card a, .feed-item a");
            }

            java.util.Set<String> seen = new java.util.HashSet<>();

            for (Element card : productCards) {
                try {
                    String href = card.attr("href");
                    String slug = extractSlug(href);
                    if (slug == null || seen.contains(slug)) continue;
                    seen.add(slug);

                    // Deduplication
                    if (appRepository.findBySourceIdAndExternalId(source.getId(), slug).isPresent()) {
                        continue;
                    }

                    String name = extractName(card);
                    if (name == null || name.length() < 2) continue;

                    String description = extractDescription(card);
                    String url = href.startsWith("http") ? href : BASE_URL + href;

                    App app = new App();
                    app.setName(name);
                    app.setDescription(description != null ? description : name);
                    app.setUrl(url);
                    app.setSource(source);
                    app.setCategory(categoryDetector.detect(name, description));
                    app.setExternalId(slug);
                    app.setLaunchDate(LocalDate.now());
                    app.setScrapedAt(LocalDateTime.now());
                    app.setUpvotesFromSource(0);

                    appRepository.save(app);
                    saved++;
                    log.debug("Saved IH app: {}", name);

                } catch (Exception e) {
                    log.warn("Failed to process IH product: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Failed to scrape IndieHackers: {}", e.getMessage());
        }

        log.info("IndieHackers scrape complete. Saved {} new apps.", saved);
        return saved;
    }

    private String extractSlug(String href) {
        if (href == null) return null;
        String[] parts = href.split("/product/");
        if (parts.length < 2) return null;
        String slug = parts[1].split("[?#/]")[0].trim();
        return slug.isEmpty() ? null : slug;
    }

    private String extractName(Element card) {
        Element heading = card.selectFirst("h2, h3, h4, strong, [class*=name], [class*=title]");
        if (heading != null) {
            String text = heading.text().trim();
            if (!text.isEmpty()) return text;
        }
        String text = card.text().trim();
        if (text.length() > 80) text = text.substring(0, 80);
        return text.isEmpty() ? null : text;
    }

    private String extractDescription(Element card) {
        Element parent = card.parent();
        if (parent == null) return null;

        Element desc = parent.selectFirst("p, [class*=tagline], [class*=description], [class*=subtitle]");
        if (desc != null) {
            String text = desc.text().trim();
            if (!text.isEmpty()) return text;
        }

        return null;
    }
}

package com.launchpad.service.scraper;

import com.launchpad.model.Category;
import com.launchpad.repository.CategoryRepository;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CategoryDetector {

    private final CategoryRepository categoryRepository;

    private static final Map<String, String[]> KEYWORD_MAP = Map.of(
        "ai", new String[]{"ai", "gpt", "llm", "machine learning", "neural", "deep learning", "openai", "chatbot", "nlp", "model"},
        "saas", new String[]{"saas", "subscription", "cloud platform", "b2b"},
        "developer-tools", new String[]{"developer", "dev tool", "api", "sdk", "cli", "open source", "github", "debug", "ide", "code"},
        "productivity", new String[]{"productivity", "task", "calendar", "notes", "todo", "workflow", "automation", "notion"},
        "marketing", new String[]{"marketing", "seo", "analytics", "ads", "growth", "email campaign", "social media"},
        "finance", new String[]{"finance", "fintech", "payment", "invoice", "banking", "crypto", "trading", "budget"},
        "health", new String[]{"health", "fitness", "medical", "wellness", "mental health", "therapy", "diet"},
        "education", new String[]{"education", "learning", "course", "tutorial", "teaching", "student", "school"},
        "social", new String[]{"social", "community", "chat", "messaging", "network", "forum", "dating"}
    );

    public CategoryDetector(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category detect(String title, String description) {
        String text = ((title != null ? title : "") + " " + (description != null ? description : "")).toLowerCase();

        for (Map.Entry<String, String[]> entry : KEYWORD_MAP.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (text.contains(keyword)) {
                    return categoryRepository.findBySlug(entry.getKey()).orElse(null);
                }
            }
        }

        return categoryRepository.findBySlug("other").orElse(null);
    }
}

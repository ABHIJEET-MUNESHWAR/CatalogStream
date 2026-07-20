package com.abhijeet.catalogstream.domain.normalize;

import com.abhijeet.catalogstream.domain.model.RawProductFeed;
import java.util.Map;

/**
 * Maps free-form vendor category labels onto the platform's canonical taxonomy. Unknown labels are
 * lower-cased and slug-normalized so they remain queryable even before an explicit mapping exists.
 */
public final class CategoryMappingStage implements NormalizationStage {

    private static final Map<String, String> CANONICAL = Map.ofEntries(
            Map.entry("tours", "experiences"),
            Map.entry("tour", "experiences"),
            Map.entry("activities", "experiences"),
            Map.entry("attractions", "attractions"),
            Map.entry("attraction", "attractions"),
            Map.entry("tickets", "attractions"),
            Map.entry("day trips", "day-trips"),
            Map.entry("transfers", "transport"),
            Map.entry("transport", "transport"));

    @Override
    public String name() {
        return "category-mapping";
    }

    @Override
    public void apply(RawProductFeed raw, ProductDraft draft) {
        String source = draft.category();
        if (source == null || source.isBlank()) {
            draft.category("uncategorized");
            draft.note("category defaulted to uncategorized");
            return;
        }
        String key = source.strip().toLowerCase();
        String mapped = CANONICAL.get(key);
        if (mapped != null) {
            draft.category(mapped);
            draft.note("category mapped '" + source + "' -> '" + mapped + "'");
        } else {
            draft.category(key.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", ""));
            draft.note("category slug-normalized");
        }
    }
}

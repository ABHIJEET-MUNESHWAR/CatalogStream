package com.abhijeet.catalogstream.domain.normalize;

import com.abhijeet.catalogstream.domain.model.RawProductFeed;

/**
 * Cleans the product title: trims, collapses internal whitespace runs, and caps length so
 * downstream storage and display stay bounded.
 */
public final class TitleNormalizationStage implements NormalizationStage {

    private static final int MAX_TITLE_LENGTH = 160;

    @Override
    public String name() {
        return "title-normalization";
    }

    @Override
    public void apply(RawProductFeed raw, ProductDraft draft) {
        String cleaned = draft.title().strip().replaceAll("\\s+", " ");
        if (cleaned.length() > MAX_TITLE_LENGTH) {
            cleaned = cleaned.substring(0, MAX_TITLE_LENGTH).strip();
            draft.note("title truncated to " + MAX_TITLE_LENGTH + " chars");
        }
        if (!cleaned.equals(draft.title())) {
            draft.note("title whitespace normalized");
        }
        draft.title(cleaned);
    }
}

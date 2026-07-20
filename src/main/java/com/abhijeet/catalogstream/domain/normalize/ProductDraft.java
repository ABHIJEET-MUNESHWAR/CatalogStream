package com.abhijeet.catalogstream.domain.normalize;

import java.util.ArrayList;
import java.util.List;

/**
 * Mutable working buffer threaded through the {@link NormalizationPipeline}. Each
 * {@link NormalizationStage} reads and refines these fields and appends a note describing what it
 * changed. Kept package-private in intent — only the pipeline and its stages mutate it.
 */
public final class ProductDraft {

    private String title;
    private String description;
    private long priceMinor;
    private String category;
    private long quantity;
    private final List<String> notes = new ArrayList<>();

    public ProductDraft(String title, String description, long priceMinor, String category,
                        long quantity) {
        this.title = title;
        this.description = description == null ? "" : description;
        this.priceMinor = priceMinor;
        this.category = category;
        this.quantity = quantity;
    }

    public String title() {
        return title;
    }

    public void title(String value) {
        this.title = value;
    }

    public String description() {
        return description;
    }

    public void description(String value) {
        this.description = value;
    }

    public long priceMinor() {
        return priceMinor;
    }

    public void priceMinor(long value) {
        this.priceMinor = value;
    }

    public String category() {
        return category;
    }

    public void category(String value) {
        this.category = value;
    }

    public long quantity() {
        return quantity;
    }

    public void quantity(long value) {
        this.quantity = value;
    }

    public void note(String note) {
        notes.add(note);
    }

    public List<String> notes() {
        return List.copyOf(notes);
    }
}

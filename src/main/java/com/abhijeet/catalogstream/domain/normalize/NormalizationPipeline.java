package com.abhijeet.catalogstream.domain.normalize;

import com.abhijeet.catalogstream.domain.model.AvailabilityStatus;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.Money;
import com.abhijeet.catalogstream.domain.model.NormalizationResult;
import com.abhijeet.catalogstream.domain.model.RawProductFeed;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/**
 * Ordered, composable pipeline that turns a messy {@link RawProductFeed} into a
 * {@link CanonicalProduct}. Each {@link NormalizationStage} is a pure transformation over a shared
 * {@link ProductDraft}; the pipeline finalizes by deriving availability and a stable content hash
 * that drives idempotent upserts and change detection.
 */
public final class NormalizationPipeline {

    private final List<NormalizationStage> stages;

    public NormalizationPipeline(List<NormalizationStage> stages) {
        if (stages == null || stages.isEmpty()) {
            throw new IllegalArgumentException("pipeline requires at least one stage");
        }
        this.stages = List.copyOf(stages);
    }

    /** The standard normalization order used in production. */
    public static NormalizationPipeline standard() {
        return new NormalizationPipeline(List.of(
                new TitleNormalizationStage(),
                new PriceNormalizationStage(),
                new InventoryNormalizationStage(),
                new CategoryMappingStage()));
    }

    public NormalizationResult normalize(RawProductFeed raw) {
        ProductDraft draft = new ProductDraft(
                raw.title(), raw.description(), raw.priceMinor(), raw.category(), raw.quantity());

        for (NormalizationStage stage : stages) {
            stage.apply(raw, draft);
        }

        Money price = Money.ofMinor(draft.priceMinor(), raw.currency());
        AvailabilityStatus availability = AvailabilityStatus.fromQuantity(draft.quantity());
        String hash = contentHash(raw, draft, availability);

        CanonicalProduct product = new CanonicalProduct(
                raw.canonicalId(),
                raw.vendorId(),
                raw.sku(),
                draft.title(),
                draft.description(),
                price,
                availability,
                draft.category(),
                draft.quantity(),
                hash,
                raw.receivedAt());

        return new NormalizationResult(product, draft.notes());
    }

    public List<String> stageNames() {
        return stages.stream().map(NormalizationStage::name).toList();
    }

    private static String contentHash(RawProductFeed raw, ProductDraft draft,
                                      AvailabilityStatus availability) {
        String payload = String.join("|",
                raw.canonicalId().value(),
                draft.title(),
                draft.description(),
                Long.toString(draft.priceMinor()),
                raw.currency(),
                draft.category(),
                Long.toString(draft.quantity()),
                availability.name());
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed present on every JVM; this cannot occur at runtime.
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}

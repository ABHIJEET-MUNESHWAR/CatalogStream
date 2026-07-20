package com.abhijeet.catalogstream.adapter.in.graphql;

import com.abhijeet.catalogstream.application.port.in.IngestFeedUseCase;
import com.abhijeet.catalogstream.application.port.in.QueryCatalogUseCase;
import com.abhijeet.catalogstream.domain.model.ProductId;
import com.abhijeet.catalogstream.domain.model.RawProductFeed;
import com.abhijeet.catalogstream.domain.model.Sku;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.time.Instant;
import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

/**
 * Inbound GraphQL adapter — the external API surface (GraphQL over REST, per team standard). It is
 * a thin translation layer: it converts GraphQL arguments to domain calls and domain results to
 * views, delegating all logic to the inbound ports.
 */
@Controller
public class CatalogGraphQlController {

    private static final int DEFAULT_LIMIT = 50;

    private final QueryCatalogUseCase query;
    private final IngestFeedUseCase ingest;

    public CatalogGraphQlController(QueryCatalogUseCase query, IngestFeedUseCase ingest) {
        this.query = query;
        this.ingest = ingest;
    }

    @QueryMapping
    public ProductView product(@Argument String id) {
        return ProductView.from(query.product(ProductId.parse(id)));
    }

    @QueryMapping
    public List<ProductView> productsByVendor(@Argument String vendorId, @Argument Integer limit) {
        int bounded = limit == null ? DEFAULT_LIMIT : limit;
        return query.byVendor(VendorId.of(vendorId), bounded).stream()
                .map(ProductView::from)
                .toList();
    }

    @MutationMapping
    public IngestionResultView ingestFeed(@Argument FeedInput feed) {
        return IngestionResultView.from(ingest.ingest(feed.toDomain()));
    }

    /** GraphQL input type for submitting a raw vendor-feed item via the API. */
    public record FeedInput(
            String vendorId,
            String sku,
            String title,
            String description,
            long priceMinor,
            String currency,
            long quantity,
            String category) {

        RawProductFeed toDomain() {
            return new RawProductFeed(
                    VendorId.of(vendorId),
                    Sku.of(sku),
                    title,
                    description,
                    priceMinor,
                    currency,
                    quantity,
                    category,
                    Instant.now());
        }
    }
}

package com.abhijeet.catalogstream.benchmark;

import com.abhijeet.catalogstream.domain.model.NormalizationResult;
import com.abhijeet.catalogstream.domain.model.RawProductFeed;
import com.abhijeet.catalogstream.domain.model.Sku;
import com.abhijeet.catalogstream.domain.model.VendorId;
import com.abhijeet.catalogstream.domain.normalize.NormalizationPipeline;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * Micro-benchmark for the normalization hot path: measures the per-item cost of turning a raw feed
 * record into a canonical product (including SHA-256 content hashing), which bounds ingestion
 * throughput at feed scale.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class NormalizationBenchmark {

    private NormalizationPipeline pipeline;
    private RawProductFeed feed;

    @Setup
    public void setUp() {
        pipeline = NormalizationPipeline.standard();
        feed = new RawProductFeed(
                VendorId.of("acme"), Sku.of("SKU-12345"), "  Grand   Sunset   Tour  ",
                "A relaxing evening experience.", 4999, "USD", 7, "Tours", Instant.now());
    }

    @Benchmark
    public NormalizationResult normalizeFeedItem() {
        return pipeline.normalize(feed);
    }
}

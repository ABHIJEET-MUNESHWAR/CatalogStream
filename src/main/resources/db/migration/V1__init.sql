-- CatalogStream schema: hash-partitioned product table.
-- Partitioning by id (vendor:sku) spreads the tens-of-thousands of catalog rows and their
-- write contention across 16 partitions, keeping index depth shallow and enabling partition-wise
-- maintenance, bulk loads, and vacuum at marketplace scale.

CREATE TABLE product (
    id           VARCHAR(160) NOT NULL,
    vendor_id    VARCHAR(128) NOT NULL,
    sku          VARCHAR(128) NOT NULL,
    title        VARCHAR(200) NOT NULL,
    description  VARCHAR(4000) NOT NULL DEFAULT '',
    price_minor  BIGINT       NOT NULL,
    currency     CHAR(3)      NOT NULL,
    availability VARCHAR(16)  NOT NULL,
    category     VARCHAR(128) NOT NULL DEFAULT 'uncategorized',
    inventory    BIGINT       NOT NULL DEFAULT 0,
    content_hash VARCHAR(64)  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    version      BIGINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) PARTITION BY HASH (id);

CREATE TABLE product_p0  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 0);
CREATE TABLE product_p1  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 1);
CREATE TABLE product_p2  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 2);
CREATE TABLE product_p3  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 3);
CREATE TABLE product_p4  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 4);
CREATE TABLE product_p5  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 5);
CREATE TABLE product_p6  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 6);
CREATE TABLE product_p7  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 7);
CREATE TABLE product_p8  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 8);
CREATE TABLE product_p9  PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 9);
CREATE TABLE product_p10 PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 10);
CREATE TABLE product_p11 PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 11);
CREATE TABLE product_p12 PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 12);
CREATE TABLE product_p13 PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 13);
CREATE TABLE product_p14 PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 14);
CREATE TABLE product_p15 PARTITION OF product FOR VALUES WITH (MODULUS 16, REMAINDER 15);

-- Vendor listing query (newest-updated first) is the hot read path.
CREATE INDEX idx_product_vendor ON product (vendor_id, updated_at DESC);

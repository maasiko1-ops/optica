-- ─── Категории ───────────────────────────────────────────────────────────────
CREATE TABLE categories
(
    id               UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    name             VARCHAR(255)    NOT NULL,
    slug             VARCHAR(255)    UNIQUE NOT NULL,
    parent_id        UUID            REFERENCES categories (id) ON DELETE SET NULL,
    image_url        VARCHAR(500),
    sort_order       INT             NOT NULL DEFAULT 0,
    is_active        BOOLEAN         NOT NULL DEFAULT TRUE,
    meta_title       VARCHAR(255),
    meta_description TEXT,
    created_at       TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- ─── Бренды ───────────────────────────────────────────────────────────────────
CREATE TABLE brands
(
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name       VARCHAR(255) NOT NULL,
    slug       VARCHAR(255) UNIQUE NOT NULL,
    logo_url   VARCHAR(500),
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- ─── Товары ───────────────────────────────────────────────────────────────────
CREATE TABLE products
(
    id               UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    name             VARCHAR(500)    NOT NULL,
    slug             VARCHAR(500)    UNIQUE NOT NULL,
    description      TEXT,
    brand_id         UUID            REFERENCES brands (id) ON DELETE SET NULL,
    category_id      UUID            NOT NULL REFERENCES categories (id) ON DELETE RESTRICT,
    price            NUMERIC(12, 2)  NOT NULL,
    discount_price   NUMERIC(12, 2),
    sku              VARCHAR(100)    UNIQUE,
    badge            VARCHAR(20),
    is_active        BOOLEAN         NOT NULL DEFAULT TRUE,
    meta_title       VARCHAR(255),
    meta_description TEXT,
    created_at       TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- ─── Атрибуты товара ─────────────────────────────────────────────────────────
CREATE TABLE product_attributes
(
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id  UUID         NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    attr_key    VARCHAR(100) NOT NULL,
    attr_value  VARCHAR(255) NOT NULL
);

-- ─── Изображения товара ───────────────────────────────────────────────────────
CREATE TABLE product_images
(
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id  UUID         NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    url         VARCHAR(500) NOT NULL,
    is_primary  BOOLEAN      NOT NULL DEFAULT FALSE,
    sort_order  INT          NOT NULL DEFAULT 0
);

-- ─── Остатки на складе ───────────────────────────────────────────────────────
CREATE TABLE stock
(
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id  UUID    UNIQUE NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    quantity    INT     NOT NULL DEFAULT 0,
    updated_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- ─── Индексы ─────────────────────────────────────────────────────────────────
CREATE INDEX idx_categories_slug      ON categories (slug);
CREATE INDEX idx_categories_parent_id ON categories (parent_id);
CREATE INDEX idx_brands_slug          ON brands (slug);
CREATE INDEX idx_products_slug        ON products (slug);
CREATE INDEX idx_products_category_id ON products (category_id);
CREATE INDEX idx_products_brand_id    ON products (brand_id);
CREATE INDEX idx_products_is_active   ON products (is_active);
CREATE INDEX idx_products_price       ON products (price);
CREATE INDEX idx_product_attrs_pid    ON product_attributes (product_id);
CREATE INDEX idx_product_images_pid   ON product_images (product_id);

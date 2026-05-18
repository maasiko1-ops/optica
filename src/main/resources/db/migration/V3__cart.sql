-- ─── Корзина ─────────────────────────────────────────────────────────────────

CREATE TABLE carts (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE cart_items (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cart_id                UUID NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
    product_id             UUID NOT NULL REFERENCES products(id),
    quantity               INT  NOT NULL CHECK (quantity > 0),
    -- снапшот цены на момент добавления
    price_snapshot         NUMERIC(12,2) NOT NULL,
    discount_price_snapshot NUMERIC(12,2),
    name_snapshot          VARCHAR(500) NOT NULL,
    image_url_snapshot     TEXT,
    added_at               TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (cart_id, product_id)
);

CREATE INDEX idx_cart_items_cart_id ON cart_items(cart_id);

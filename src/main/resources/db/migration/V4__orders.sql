-- ─── Заказы ──────────────────────────────────────────────────────────────────

CREATE TABLE orders (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID         NOT NULL REFERENCES users(id),
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    delivery_method  VARCHAR(20)  NOT NULL DEFAULT 'COURIER',
    payment_method   VARCHAR(30)  NOT NULL DEFAULT 'CARD_ONLINE',

    -- адрес доставки (снапшот)
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    city        VARCHAR(100) NOT NULL,
    street      VARCHAR(200) NOT NULL,
    building    VARCHAR(20)  NOT NULL,
    apartment   VARCHAR(20),
    zip_code    VARCHAR(10),
    comment     TEXT,

    total        NUMERIC(12,2) NOT NULL,
    created_at   TIMESTAMP NOT NULL DEFAULT now(),
    updated_at   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE order_items (
    id                      UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id                UUID         NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id              UUID         REFERENCES products(id),
    name_snapshot           VARCHAR(500) NOT NULL,
    price_snapshot          NUMERIC(12,2) NOT NULL,
    discount_price_snapshot NUMERIC(12,2),
    quantity                INT          NOT NULL CHECK (quantity > 0),
    subtotal                NUMERIC(12,2) NOT NULL
);

CREATE INDEX idx_orders_user_id    ON orders(user_id);
CREATE INDEX idx_order_items_order ON order_items(order_id);

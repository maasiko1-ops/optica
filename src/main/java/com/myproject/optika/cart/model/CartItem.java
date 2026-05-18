package com.myproject.optika.cart.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "cart_items")
@Getter @Setter @NoArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "price_snapshot", nullable = false, precision = 12, scale = 2)
    private BigDecimal priceSnapshot;

    @Column(name = "discount_price_snapshot", precision = 12, scale = 2)
    private BigDecimal discountPriceSnapshot;

    @Column(name = "name_snapshot", nullable = false)
    private String nameSnapshot;

    @Column(name = "image_url_snapshot")
    private String imageUrlSnapshot;

    @Column(name = "added_at", updatable = false)
    private LocalDateTime addedAt = LocalDateTime.now();

    public BigDecimal effectivePrice() {
        return discountPriceSnapshot != null ? discountPriceSnapshot : priceSnapshot;
    }

    public BigDecimal subtotal() {
        return effectivePrice().multiply(BigDecimal.valueOf(quantity));
    }
}

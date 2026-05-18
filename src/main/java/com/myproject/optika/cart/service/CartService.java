package com.myproject.optika.cart.service;

import com.myproject.optika.cart.dto.AddToCartRequest;
import com.myproject.optika.cart.dto.CartResponse;
import com.myproject.optika.cart.model.Cart;
import com.myproject.optika.cart.model.CartItem;
import com.myproject.optika.catalog.entity.Product;
import com.myproject.optika.catalog.repository.ProductRepository;
import com.myproject.optika.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public CartResponse getCart(UUID userId) {
        Cart cart = cartRepository.findByUserIdWithItems(userId)
                .orElseGet(() -> Cart.forUser(userId));
        return CartResponse.from(cart);
    }

    @Transactional
    public CartResponse addItem(UUID userId, AddToCartRequest req) {
        Cart cart = cartRepository.findByUserIdWithItems(userId)
                .orElseGet(() -> cartRepository.save(Cart.forUser(userId)));

        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> new BusinessException("Товар не найден", HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND"));

        if (product.getStockQuantity() == 0) {
            throw new BusinessException("Товар отсутствует в наличии", HttpStatus.CONFLICT, "OUT_OF_STOCK");
        }

        cart.getItems().stream()
                .filter(i -> i.getProductId().equals(req.productId()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> existing.setQuantity(existing.getQuantity() + req.quantity()),
                        () -> {
                            CartItem item = new CartItem();
                            item.setCart(cart);
                            item.setProductId(product.getId());
                            item.setQuantity(req.quantity());
                            item.setPriceSnapshot(product.getPrice());
                            item.setDiscountPriceSnapshot(product.getDiscountPrice());
                            item.setNameSnapshot(product.getName());
                            item.setImageUrlSnapshot(product.getPrimaryImageUrl());
                            cart.getItems().add(item);
                        }
                );

        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse updateItem(UUID userId, UUID productId, int quantity) {
        Cart cart = getCartEntity(userId);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Позиция не найдена в корзине", HttpStatus.NOT_FOUND, "CART_ITEM_NOT_FOUND"));

        item.setQuantity(quantity);
        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(UUID userId, UUID productId) {
        Cart cart = getCartEntity(userId);
        cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(UUID userId) {
        cartRepository.findByUserIdWithItems(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepository.save(cart);
        });
    }

    private Cart getCartEntity(UUID userId) {
        return cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new BusinessException("Корзина не найдена", HttpStatus.NOT_FOUND, "CART_NOT_FOUND"));
    }
}

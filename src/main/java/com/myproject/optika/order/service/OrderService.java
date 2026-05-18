package com.myproject.optika.order.service;

import com.myproject.optika.cart.model.Cart;
import com.myproject.optika.cart.model.CartItem;
import com.myproject.optika.cart.service.CartRepository;
import com.myproject.optika.common.exception.BusinessException;
import com.myproject.optika.order.dto.CreateOrderRequest;
import com.myproject.optika.order.dto.OrderResponse;
import com.myproject.optika.order.entity.Order;
import com.myproject.optika.order.entity.OrderItem;
import com.myproject.optika.order.entity.OrderStatus;
import com.myproject.optika.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;

    @Transactional
    public OrderResponse create(UUID userId, CreateOrderRequest req) {
        Cart cart = cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new BusinessException("Корзина пуста", HttpStatus.BAD_REQUEST, "CART_EMPTY"));

        if (cart.getItems().isEmpty()) {
            throw new BusinessException("Корзина пуста", HttpStatus.BAD_REQUEST, "CART_EMPTY");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setDeliveryMethod(req.deliveryMethod());
        order.setPaymentMethod(req.paymentMethod());
        order.setFirstName(req.firstName());
        order.setLastName(req.lastName());
        order.setPhone(req.phone());
        order.setCity(req.city());
        order.setStreet(req.street());
        order.setBuilding(req.building());
        order.setApartment(req.apartment());
        order.setZipCode(req.zipCode());
        order.setComment(req.comment());

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart.getItems()) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(ci.getProductId());
            item.setNameSnapshot(ci.getNameSnapshot());
            item.setPriceSnapshot(ci.getPriceSnapshot());
            item.setDiscountPriceSnapshot(ci.getDiscountPriceSnapshot());
            item.setQuantity(ci.getQuantity());
            item.setSubtotal(ci.subtotal());
            total = total.add(ci.subtotal());
            order.getItems().add(item);
        }
        order.setTotal(total);

        Order saved = orderRepository.save(order);

        // очищаем корзину
        cart.getItems().clear();
        cartRepository.save(cart);

        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(UUID userId) {
        return orderRepository.findByUserIdWithItems(userId)
                .stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(UUID userId, UUID orderId) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new BusinessException("Заказ не найден", HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND"));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("Доступ запрещён", HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllWithItems()
                .stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public OrderResponse updateStatus(UUID orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("Заказ не найден", HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND"));
        order.setStatus(status);
        return OrderResponse.from(orderRepository.save(order));
    }
}

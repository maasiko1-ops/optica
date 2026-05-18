package com.myproject.optika.order.dto;

import com.myproject.optika.order.entity.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String status,
        String deliveryMethod,
        String paymentMethod,
        String firstName,
        String lastName,
        String phone,
        String city,
        String street,
        String building,
        String apartment,
        String zipCode,
        String comment,
        BigDecimal total,
        List<OrderItemResponse> items,
        LocalDateTime createdAt
) {
    public static OrderResponse from(Order o) {
        return new OrderResponse(
                o.getId(),
                o.getStatus().name(),
                o.getDeliveryMethod().name(),
                o.getPaymentMethod().name(),
                o.getFirstName(),
                o.getLastName(),
                o.getPhone(),
                o.getCity(),
                o.getStreet(),
                o.getBuilding(),
                o.getApartment(),
                o.getZipCode(),
                o.getComment(),
                o.getTotal(),
                o.getItems().stream().map(OrderItemResponse::from).toList(),
                o.getCreatedAt()
        );
    }
}

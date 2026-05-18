package com.myproject.optika.order.dto;

import com.myproject.optika.order.entity.DeliveryMethod;
import com.myproject.optika.order.entity.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String phone,
        @NotBlank String city,
        @NotBlank String street,
        @NotBlank String building,
        String apartment,
        String zipCode,
        String comment,
        @NotNull DeliveryMethod deliveryMethod,
        @NotNull PaymentMethod paymentMethod
) {}

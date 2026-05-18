package com.myproject.optika.order.controller;

import com.myproject.optika.auth.repository.UserRepository;
import com.myproject.optika.auth.security.UserPrincipal;
import com.myproject.optika.catalog.repository.ProductRepository;
import com.myproject.optika.order.dto.AdminStatsResponse;
import com.myproject.optika.order.dto.CreateOrderRequest;
import com.myproject.optika.order.dto.OrderResponse;
import com.myproject.optika.order.entity.OrderStatus;
import com.myproject.optika.order.repository.OrderRepository;
import com.myproject.optika.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @PostMapping("/api/v1/orders")
    public ResponseEntity<OrderResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.create(principal.getId(), request));
    }

    @GetMapping("/api/v1/orders")
    public ResponseEntity<List<OrderResponse>> myOrders(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(orderService.getMyOrders(principal.getId()));
    }

    @GetMapping("/api/v1/orders/{id}")
    public ResponseEntity<OrderResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(orderService.getById(principal.getId(), id));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/api/v1/admin/orders")
    public ResponseEntity<List<OrderResponse>> allOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PatchMapping("/api/v1/admin/orders/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable UUID id,
            @RequestParam OrderStatus status
    ) {
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/api/v1/admin/stats")
    public ResponseEntity<AdminStatsResponse> stats() {
        long total = orderRepository.count();
        long pending = orderRepository.countByStatus(OrderStatus.PENDING);
        java.math.BigDecimal revenue = orderRepository.sumRevenue();
        long products = productRepository.count();
        long users = userRepository.count();
        return ResponseEntity.ok(new AdminStatsResponse(total, pending,
                revenue != null ? revenue : java.math.BigDecimal.ZERO, products, users));
    }
}

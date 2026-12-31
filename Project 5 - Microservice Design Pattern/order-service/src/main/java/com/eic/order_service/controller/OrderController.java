package com.eic.order_service.controller;

import com.eic.order_service.dto.OrderRequest;
import com.eic.order_service.dto.OrderResponse;
import com.eic.order_service.dto.UpdateOrderStatusRequest;
import com.eic.order_service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for creating orders and moving them through their lifecycle.
 * <p>
 * All business rules live in {@link OrderService}; this class only maps HTTP to service calls.
 * Errors are turned into JSON responses by the global exception handler.
 */
@RestController
@RequestMapping(value = "/orders", version = "1")
@Tag(name = "Orders")
@RequiredArgsConstructor
@SecurityRequirement(name = "OpenApiConfig")
public class OrderController
{
    private final OrderService service;

    // POST /orders
    @PostMapping
    @Operation(summary = "Creates an order")
    public ResponseEntity <OrderResponse> createOrder (@Valid @RequestBody OrderRequest request, Authentication authentication)
    {
        OrderResponse response = service.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /orders
    /**
     * Returns orders one page at a time: all of them for admins, only their own for other users.
     * Defaults to 3 orders per page sorted by id; override with {@code ?page=&size=&sort=}.
     */
    @GetMapping
    @Operation(summary = "Retrieves all orders")
    public ResponseEntity <PagedModel<OrderResponse>> getAllOrders(@PageableDefault(size = 3, sort = "id")
                                                                   Pageable pageable,
                                                                   Authentication authentication)
    {
        return ResponseEntity.ok(new PagedModel<>(service.getAll(pageable, authentication)));
    }

    // GET /orders/{id}
    @GetMapping("/{id}")
    @Operation(summary = "Retrieves an order using its ID")
    public ResponseEntity <OrderResponse> getOrderById (@PathVariable Long id, Authentication authentication)
    {
        OrderResponse response = service.getById(id, authentication);
        return ResponseEntity.ok(response);
    }

    // PATCH /orders/{id}/status
    /**
     * Moves an order forward to SHIPPED or DELIVERED. Admins only.
     * PAID and CANCELLED are rejected here; use {@code /pay} and {@code /cancel} instead.
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Updates the status of an order")
    public ResponseEntity <OrderResponse> updateOrderStatus (@PathVariable Long id,
                                                             @Valid @RequestBody UpdateOrderStatusRequest request)
    {
        OrderResponse response = service.updateStatus(id, request);
        return ResponseEntity.ok(response);
    }

    // POST /orders/{id}/pay
    @PostMapping("/{id}/pay")
    @Operation(summary = "Simulates payment for an order")
    public ResponseEntity <OrderResponse> updatePaymentStatus (@PathVariable Long id, Authentication authentication)
    {
        OrderResponse response = service.updatePaymentStatus(id, authentication);
        return ResponseEntity.ok(response);
    }

    // POST /orders/{id}/cancel
    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancels an order")
    public ResponseEntity <OrderResponse> cancelOrderById (@PathVariable Long id, Authentication authentication)
    {
        OrderResponse response = service.cancel(id, authentication);
        return ResponseEntity.ok(response);
    }
}
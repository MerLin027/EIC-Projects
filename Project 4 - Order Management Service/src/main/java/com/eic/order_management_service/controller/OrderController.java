package com.eic.order_management_service.controller;

import com.eic.order_management_service.dto.OrderRequest;
import com.eic.order_management_service.dto.OrderResponse;
import com.eic.order_management_service.dto.UpdateOrderStatusRequest;
import com.eic.order_management_service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@Tag(name = "Orders")
@RequiredArgsConstructor
public class OrderController
{
    private final OrderService service;

    // POST /orders
    @PostMapping
    @Operation(summary = "Creates an order")
    public ResponseEntity <OrderResponse> createOrder (@Valid @RequestBody OrderRequest request)
    {
        OrderResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /orders
    @GetMapping
    @Operation(summary = "Retrieves all orders")
    public ResponseEntity <PagedModel<OrderResponse>> getAllOrders(@PageableDefault(size = 3, sort = "id")
                                                                   Pageable pageable)
    {
        return ResponseEntity.ok(new PagedModel<>(service.getAll(pageable)));
    }

    // GET /orders/{id}
    @GetMapping("/{id}")
    @Operation(summary = "Retrieves an order using its ID")
    public ResponseEntity <OrderResponse> getOrderById (@PathVariable Long id)
    {
        OrderResponse response = service.getById(id);
        return ResponseEntity.ok(response);
    }

    // PATCH /orders/{id}/status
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
    public ResponseEntity <OrderResponse> updatePaymentStatus (@PathVariable Long id)
    {
        OrderResponse response = service.updatePaymentStatus(id);
        return ResponseEntity.ok(response);
    }

    // POST /orders/{id}/cancel
    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancels an order")
    public ResponseEntity <OrderResponse> cancelOrderById (@PathVariable Long id)
    {
        OrderResponse response = service.cancel(id);
        return ResponseEntity.ok(response);
    }
}
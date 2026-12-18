package com.eic.order_management_service.dto;

import com.eic.order_management_service.entity.OrderStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Order details returned by every order endpoint.
 * {@code referenceId} and {@code paymentAt} are null until the order has been paid.
 */
public record OrderResponse(Long id,
                            String customerEmail,
                            OrderStatus orderStatus,
                            BigDecimal totalAmount,
                            @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt,
                            @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime updatedAt,
                            List <OrderItemResponse> orderItems,
                            String referenceId,
                            LocalDateTime paymentAt)
{
}

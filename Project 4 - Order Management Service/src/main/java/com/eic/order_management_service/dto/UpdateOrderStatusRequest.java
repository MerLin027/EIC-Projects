package com.eic.order_management_service.dto;

import com.eic.order_management_service.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Body for {@code PATCH /orders/{id}/status}. Only SHIPPED and DELIVERED are accepted here.
 */
public record UpdateOrderStatusRequest(@NotNull(message = "orderStatus cannot be null")
                                       OrderStatus orderStatus)
{
}

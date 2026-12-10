package com.eic.order_management_service.dto;

import com.eic.order_management_service.entity.OrderStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(@NotNull(message = "orderStatus cannot be null")
                                       OrderStatus orderStatus)
{
}

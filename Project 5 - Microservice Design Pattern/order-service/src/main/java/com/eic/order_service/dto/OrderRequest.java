package com.eic.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Body for {@code POST /orders}. Needs at least one item; the customer email is taken from the token, not sent here.
 */
public record OrderRequest(@NotEmpty(message = "list of order items cannot be empty")
                           @Valid
                           List <OrderItemRequest> orderItems)
{
}

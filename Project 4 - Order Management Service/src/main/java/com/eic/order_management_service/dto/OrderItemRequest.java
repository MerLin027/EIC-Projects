package com.eic.order_management_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * One item in a create-order request. The client sends the unit price; there is no product lookup.
 */
public record OrderItemRequest(@NotNull(message = "productId cannot be null")
                               Long productId,
                               @NotNull(message = "quantity cannot be null")
                               @Positive(message = "quantity must be > 0")
                               Long quantity,
                               @NotNull(message = "unitPrice cannot be null")
                               @PositiveOrZero(message = "unitPrice must be >= 0")
                               BigDecimal unitPrice)
{
}

package com.eic.product_catalogue_api.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductRequest(@NotBlank(message = "Name is required")
                             String name,
                             @NotNull(message = "Category ID is required")
                             Long categoryId,
                             @NotNull(message = "Price is required")
                             @PositiveOrZero(message = "Price should be >= 0")
                             BigDecimal price,
                             @NotNull(message = "Quantity is required")
                             @PositiveOrZero(message = "Quantity should be >= 0")
                             Long quantity,
                             String description)
{
}

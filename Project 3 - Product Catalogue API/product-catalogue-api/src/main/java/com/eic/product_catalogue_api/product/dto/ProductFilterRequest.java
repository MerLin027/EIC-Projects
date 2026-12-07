package com.eic.product_catalogue_api.product.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductFilterRequest(@Positive(message = "Category ID must be positive")
                                   Long categoryId,
                                   @PositiveOrZero(message = "Min price must be >= 0")
                                   BigDecimal minPrice,
                                   @PositiveOrZero(message = "Max price must be >= 0")
                                   BigDecimal maxPrice)
{
}

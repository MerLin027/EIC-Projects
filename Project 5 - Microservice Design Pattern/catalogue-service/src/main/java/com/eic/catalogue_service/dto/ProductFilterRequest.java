package com.eic.catalogue_service.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Query parameters for {@code GET /products/filter}. All are optional; a missing one is simply not filtered on.
 */
public record ProductFilterRequest(@Positive(message = "Category ID must be positive")
                                   Long categoryId,
                                   @PositiveOrZero(message = "Min price must be >= 0")
                                   BigDecimal minPrice,
                                   @PositiveOrZero(message = "Max price must be >= 0")
                                   BigDecimal maxPrice)
{
}

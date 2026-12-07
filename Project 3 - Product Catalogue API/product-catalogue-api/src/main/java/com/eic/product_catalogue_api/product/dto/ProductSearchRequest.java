package com.eic.product_catalogue_api.product.dto;

import jakarta.validation.constraints.NotBlank;

public record ProductSearchRequest(@NotBlank(message = "Name must not be blank")
                                   String name)
{
}
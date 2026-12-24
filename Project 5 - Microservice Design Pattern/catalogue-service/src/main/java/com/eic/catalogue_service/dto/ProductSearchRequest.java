package com.eic.catalogue_service.dto;

import jakarta.validation.constraints.NotBlank;

public record ProductSearchRequest(@NotBlank(message = "Name must not be blank")
                                   String name)
{
}
package com.eic.order_management_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OrderRequest(@NotBlank(message = "customerEmail cannot be null/empty/blank")
                           @Email(message = "customerEmail has to be a proper email")
                           String customerEmail,
                           @NotEmpty(message = "list of order items cannot be empty")
                           @Valid
                           List <OrderItemRequest> orderItems)
{
}

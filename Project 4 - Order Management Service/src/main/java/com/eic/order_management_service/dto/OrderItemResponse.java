package com.eic.order_management_service.dto;

import java.math.BigDecimal;

public record OrderItemResponse(Long id,
                                Long productId,
                                Long quantity,
                                BigDecimal unitPrice,
                                BigDecimal lineTotal)
{
}

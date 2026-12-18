package com.eic.order_management_service.mapper;

import com.eic.order_management_service.dto.OrderItemRequest;
import com.eic.order_management_service.dto.OrderItemResponse;
import com.eic.order_management_service.dto.OrderRequest;
import com.eic.order_management_service.dto.OrderResponse;
import com.eic.order_management_service.entity.Order;
import com.eic.order_management_service.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Converts between order DTOs and entities. MapStruct generates the implementation at compile time.
 * <p>
 * When mapping requests to entities, server-managed fields (ids, status, totals, timestamps,
 * payment details, version) are ignored; {@link com.eic.order_management_service.service.OrderService} fills them in.
 */
@Mapper(componentModel = "spring")
public interface OrderMapper
{
    // OrderRequest -> Order
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderStatus", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "orderItemIds", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "referenceId", ignore = true)
    @Mapping(target = "paymentAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    Order toEntity (OrderRequest request);
    // Order -> OrderResponse
    OrderResponse toResponse (Order order);
    // OrderItemRequest -> OrderItem
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "lineTotal", ignore = true)
    OrderItem toEntity (OrderItemRequest item);
    // OrderItem -> OrderItemResponse
    OrderItemResponse toResponse (OrderItem orderItem);
}

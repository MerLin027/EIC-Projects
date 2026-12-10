package com.eic.order_management_service.entity;

public enum OrderStatus
{
    CREATED,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED;
    //
    public boolean canTransitionTo (OrderStatus target)
    {
        return switch (this)
        {
            case CREATED -> target == PAID || target == CANCELLED;
            case PAID -> target == SHIPPED;
            case SHIPPED -> target == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}

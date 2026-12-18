package com.eic.order_management_service.entity;

/**
 * Lifecycle states of an order.
 * <pre>
 * CREATED -&gt; PAID -&gt; SHIPPED -&gt; DELIVERED
 *    |
 *    +----&gt; CANCELLED
 * </pre>
 * DELIVERED and CANCELLED are terminal.
 */
public enum OrderStatus
{
    CREATED,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED;
    //
    /**
     * Checks whether this status may move directly to {@code target}.
     * Only single forward steps are allowed, plus CREATED to CANCELLED; skipping states or going backwards returns false.
     */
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

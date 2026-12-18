package com.eic.order_management_service.exception;

/**
 * Thrown when no order exists with the requested id. Returned to the client as 404 Not Found.
 */
public class OrderNotFoundException extends RuntimeException
{
    public OrderNotFoundException(String message)
    {
        super(message);
    }
}

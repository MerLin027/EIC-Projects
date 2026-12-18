package com.eic.order_management_service.exception;

/**
 * Thrown when an order is asked to move to a status its current status doesn't allow,
 * such as paying twice or skipping a step. Returned to the client as 400 Bad Request.
 */
public class InvalidStateTransitionException extends RuntimeException
{
    public InvalidStateTransitionException(String message)
    {
        super(message);
    }
}

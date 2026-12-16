package com.eic.order_management_service.exception;

public class InvalidStateTransitionException extends RuntimeException
{
    public InvalidStateTransitionException(String message)
    {
        super(message);
    }
}

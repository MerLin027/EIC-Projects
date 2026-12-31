package com.eic.auth_service.exception;

/**
 * Thrown when registering with an email that is already taken. Returned to the client as 400 Bad Request.
 */
public class DuplicateResourceException extends RuntimeException
{
    public DuplicateResourceException(String message)
    {
        super(message);
    }
}

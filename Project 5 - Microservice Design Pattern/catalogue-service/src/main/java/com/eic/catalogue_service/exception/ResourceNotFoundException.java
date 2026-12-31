package com.eic.catalogue_service.exception;

/**
 * Thrown when no product or category exists with the requested id. Returned to the client as 404 Not Found.
 */
public class ResourceNotFoundException extends RuntimeException
{
    public ResourceNotFoundException(String message)
    {
        super(message);
    }
}

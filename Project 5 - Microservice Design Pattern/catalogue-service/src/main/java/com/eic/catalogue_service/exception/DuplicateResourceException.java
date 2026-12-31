package com.eic.catalogue_service.exception;

/**
 * Thrown when creating a category whose name already exists. Returned to the client as 400 Bad Request.
 */
public class DuplicateResourceException extends RuntimeException
{
    public DuplicateResourceException(String message)
    {
        super(message);
    }
}

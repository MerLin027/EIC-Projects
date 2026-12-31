package com.eic.catalogue_service.exception;

/**
 * Thrown when the parameters are valid one by one but don't make sense together,
 * such as a minimum price above the maximum. Returned to the client as 400 Bad Request.
 */
public class InvalidRequestException extends RuntimeException
{
    public InvalidRequestException(String message)
    {
        super(message);
    }
}

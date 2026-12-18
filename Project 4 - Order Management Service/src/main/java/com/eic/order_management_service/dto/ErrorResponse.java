package com.eic.order_management_service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * JSON body returned for every error.
 *
 * @param status  HTTP status code
 * @param error   HTTP status phrase, e.g. "Bad Request"
 * @param message human-readable explanation
 * @param path    request URI that failed
 * @param details field name to message, only present for validation failures (null fields are left out of the JSON)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime timestamp,
                            int status,
                            String error,
                            String message,
                            String path,
                            Map<String, String> details)
{
}

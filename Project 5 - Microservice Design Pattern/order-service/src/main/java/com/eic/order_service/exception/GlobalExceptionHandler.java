package com.eic.order_service.exception;

import com.eic.order_service.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.accept.InvalidApiVersionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns exceptions thrown anywhere in the app into a consistent JSON {@link ErrorResponse}
 * with the right HTTP status, so clients never see a raw stack trace.
 * Anything not handled specifically becomes a 500 and is logged.
 */
@Slf4j
@RestControllerAdvice
// indicates that this class advices all Controllers
// When any of them throws an exception ask this class how to handle it
public class GlobalExceptionHandler
{
    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity <ErrorResponse> handleOrderNotFoundException(OrderNotFoundException e, HttpServletRequest request)
    {
        // Thrown when resource is not found in the repository
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        404,
                        "Not Found",
                        e.getMessage(),
                        request.getRequestURI(),
                        null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(InvalidStateTransitionException.class)
    public ResponseEntity <ErrorResponse> handleInvalidStateTransitionException(InvalidStateTransitionException e,
                                                                                HttpServletRequest request)
    {
        // Thrown when an invalid state transition tries to take place
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        400,
                        "Bad Request",
                        e.getMessage(),
                        request.getRequestURI(),
                        null);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity <ErrorResponse> handleInvalidJsonFormat(HttpMessageNotReadableException e, HttpServletRequest request)
    {
        // Thrown when a request body has an invalid JSON format
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        400,
                        "Bad Request",
                        "Malformed or invalid JSON request body",
                        request.getRequestURI(),
                        null);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity <ErrorResponse> handleUnsupportedRequestMethod(HttpRequestMethodNotSupportedException e,
                                                                         HttpServletRequest request)
    {
        // Thrown when a request type/endpoint is not supported
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        405,
                        "Method Not Allowed",
                        e.getMessage(),
                        request.getRequestURI(),
                        null);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity <ErrorResponse> handleRequestBodyFieldValidation(MethodArgumentNotValidException e,
                                                                       HttpServletRequest request)
    {
        Map <String, String> details = new LinkedHashMap <> ();
        for (FieldError error : e.getBindingResult().getFieldErrors())
        {
            // isBindingFailure() -> true when the value couldn't be converted (e.g. minPrice=abc),
            // so we show a short message instead of Spring's long conversion text
            String message = error.isBindingFailure() ? "Invalid value '" + error.getRejectedValue() + "'" : error.getDefaultMessage();
            details.putIfAbsent(error.getField(), message);
        }
        // When @Valid runs, the rules that fail are stored and Spring throws MethodArgumentNotValidException
        // It covers request bodies (JSON) and DTOs bound from query parameters
        // BindingResult -> Spring's complete report of the validation run
        // getFieldErrors() -> List of FieldErrors, one per failed rule
        // getField() -> field name (a nested field shows up as "category.name")
        // getDefaultMessage() -> message from our validation tags
        // putIfAbsent -> if one field fails two rules, we keep only the first message
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        400,
                        "Bad Request",
                        "Request Validation Failed",
                        request.getRequestURI(),
                        details);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity <ErrorResponse> handleMissingRequestParam(MissingServletRequestParameterException e,
                                                                    HttpServletRequest request)
    {
        // Thrown when an endpoint has a required @RequestParam and the request does not include it
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        400,
                        "Bad Request",
                        "Required parameter '" + e.getParameterName() + "' is missing",
                        request.getRequestURI(),
                        null);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity <ErrorResponse> handleInvalidContentTypeRequest(HttpMediaTypeNotSupportedException e,
                                                                          HttpServletRequest request)
    {
        // Thrown when a request body is sent in a format the endpoint doesn't accept (eg - text, XML instead of JSON)
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        415,
                        "Unsupported Media Type",
                        e.getMessage(),
                        request.getRequestURI(),
                        null);
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(response);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity <ErrorResponse> handleUnmappedResourceRequest(NoResourceFoundException e, HttpServletRequest request)
    {
        // Thrown when the URL doesn't match any controller (unmapped resource)
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        404,
                        "Not Found",
                        e.getMessage(),
                        request.getRequestURI(),
                        null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity <ErrorResponse> handleInvalidSortField(PropertyReferenceException e,
                                                                 HttpServletRequest request)
    {
        // Thrown for something like ?sort=banana,asc where entity has no such field
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        400,
                        "Bad Request",
                        "Invalid sort field '" + e.getPropertyName() + "'",
                        request.getRequestURI(),
                        null);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity <ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e,
                                                             HttpServletRequest request)
    {
        // Thrown when a path variable or request parameter has the wrong type
        // eg - when this happens : GET /orders/abc, where the id should be a number
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        400,
                        "Bad Request",
                        "Invalid value '" + e.getValue() + "' for parameter '" + e.getName() + "'",
                        request.getRequestURI(),
                        null);
        return  ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity <ErrorResponse> handleOptimisticLockingFailure(OptimisticLockingFailureException e,
                                                                         HttpServletRequest request)
    {
        // Thrown when 2 requests collide - one succeeds, other fails and throws
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        409,
                        "Conflict",
                        "Data was updated by another transaction, reload and try again",
                        request.getRequestURI(),
                        null);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(InvalidApiVersionException.class)
    public ResponseEntity<ErrorResponse> handleInvalidVersion(InvalidApiVersionException e, HttpServletRequest request)
    {
        ErrorResponse response = new ErrorResponse(LocalDateTime.now(), 400, "Bad Request",
                "Unsupported API version", request.getRequestURI(), null);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity <ErrorResponse> handleGenericException(Exception e, HttpServletRequest request)
    {
        // Thrown when an unexpected/unforeseen error occurs
        // The error gets logged
        log.error("Unexpected error on {}", request.getRequestURI(), e);
        ErrorResponse response = new ErrorResponse
                (LocalDateTime.now(),
                        500,
                        "Internal Server Error",
                        "Something went wrong",
                        request.getRequestURI(),
                        null);
        return ResponseEntity.internalServerError().body(response);
    }
}

// 404: order not found, and unknown URLs.
// 400: invalid transition, bad JSON or a bad status value, validation errors, a wrong id type, and an invalid sort field.
// 405 and 415: wrong method and wrong content type.
// 409: Conflict
// 500: anything unexpected, logged with a generic message to the client.

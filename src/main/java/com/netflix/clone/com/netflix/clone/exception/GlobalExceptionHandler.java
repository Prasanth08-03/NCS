package com.netflix.clone.com.netflix.clone.exception;

import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

import java.time.Instant;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


@ExceptionHandler(BadCredentialException.class)
    public ResponseEntity<Map<String,Object>> handlesBadCredentials (BadCredentialException ex){
        log.warn("BadCredentialException: {}",ex.getMessage(),ex);
    return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(AccountDeactivatedException.class)
    public ResponseEntity<Map<String,Object>> handlesAccountDeactivated (AccountDeactivatedException ex){
        log.warn("AccountDeactivatedException: {}",ex.getMessage(),ex);
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<Map<String,Object>> handlesEmailNotVerifiedException (EmailNotVerifiedException ex){
        log.warn("EmailNotVerifiedException: {}",ex.getMessage(),ex);
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(EmailSendingException.class)
    public ResponseEntity<Map<String,Object>> handlesEmailSendingException(EmailSendingException ex){
        log.warn("EmailSendingException: {}",ex.getMessage(),ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<Map<String,Object>> handlesInvalidTokenException (InvalidTokenException ex){
        log.warn("InvalidTokenException: {}",ex.getMessage(),ex);
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Map<String,Object>> handlesEmailAlreadyExistsException (EmailAlreadyExistsException ex){
        log.warn("EmailAlreadyExistsException: {}",ex.getMessage(),ex);
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFound.class)
    public ResponseEntity<Map<String,Object>> handlesResourceNotFound (ResourceNotFound ex){
        log.warn("ResourceNotFound: {}",ex.getMessage(),ex);
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidRoleException.class)
    public ResponseEntity<Map<String,Object>> handlesInvalidRole (InvalidRoleException ex){
        log.warn("InvalidRole: {}",ex.getMessage(),ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialException.class)
    public ResponseEntity<Map<String,Object>> handlesInvalidCredentialException (InvalidCredentialException ex){
        log.warn("InvalidCredentialException: {}",ex.getMessage(),ex);
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handlesValidationException(MethodArgumentNotValidException ex){
        String message=
                ex.getBindingResult().getFieldErrors().stream()
                        .findFirst()
                        .map(DefaultMessageSourceResolvable::getDefaultMessage)
                        .orElse("Invalid request");

        HttpStatus status=HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(Map.of("timeStamp",Instant.now(),
                "status",status.value(),
               "errors",message));
    }

    @ExceptionHandler({AsyncRequestNotUsableException.class, ClientAbortException.class})
    public void handleClientAbort(Exception ex){
    log.debug("Client close connection during streaming(expected for video seeking/buffering) :{}",ex.getMessage());
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handlesGeneric (Exception ex){
        log.warn("Exception: {}",ex.getMessage(),ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    public ResponseEntity<Map<String,Object>> buildResponse(HttpStatus status,String message){
    Map<String,Object> body=Map.of("timeStamp", Instant.now(),"error",message);
    return ResponseEntity.status(status).body(body);
    }
}
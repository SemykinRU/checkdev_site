package ru.checkdev.site.exception;

public class AuthApiException extends RuntimeException {
    public AuthApiException(String message) {
        super(message);
    }
    public AuthApiException(String message, Throwable cause) {
        super(message, cause);
    }
}

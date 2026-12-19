package ru.checkdev.site.exceptions;

public class MockApiServiceException extends RuntimeException {

    public MockApiServiceException(String message) {
        super(message);
    }

    public MockApiServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}

package org.example.homeServiceProviderSystemFinal.myExceptions;

public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}

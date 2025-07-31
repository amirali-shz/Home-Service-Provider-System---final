package org.example.homeServiceProviderSystemFinal.myExceptions;

public class LackOfCreditException extends RuntimeException {
    public LackOfCreditException(String message) {
        super(message);
    }
}

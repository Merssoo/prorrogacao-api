package com.prorrogacao_api.exception;

public class InvalidPasswordResetCodeException extends RuntimeException {

    public InvalidPasswordResetCodeException(String message) {
        super(message);
    }
}

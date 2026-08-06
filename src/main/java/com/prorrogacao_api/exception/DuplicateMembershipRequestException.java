package com.prorrogacao_api.exception;

public class DuplicateMembershipRequestException extends RuntimeException {

    public DuplicateMembershipRequestException(String message) {
        super(message);
    }
}

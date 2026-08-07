package com.prorrogacao_api.exception;

public class MissingActiveTeamException extends RuntimeException {

    public MissingActiveTeamException(String message) {
        super(message);
    }
}

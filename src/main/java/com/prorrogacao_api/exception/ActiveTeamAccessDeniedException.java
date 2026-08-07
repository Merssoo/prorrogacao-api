package com.prorrogacao_api.exception;

public class ActiveTeamAccessDeniedException extends RuntimeException {

    public ActiveTeamAccessDeniedException(String message) {
        super(message);
    }
}

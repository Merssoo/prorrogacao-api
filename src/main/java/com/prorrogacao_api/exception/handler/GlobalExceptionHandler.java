package com.prorrogacao_api.exception.handler;

import com.prorrogacao_api.exception.ActiveTeamAccessDeniedException;
import com.prorrogacao_api.exception.DuplicateEmailException;
import com.prorrogacao_api.exception.DuplicateMembershipRequestException;
import com.prorrogacao_api.exception.MissingActiveTeamException;
import com.prorrogacao_api.exception.EmailAlreadyVerifiedException;
import com.prorrogacao_api.exception.EmailNotVerifiedException;
import com.prorrogacao_api.exception.GameNotFoundException;
import com.prorrogacao_api.exception.InvalidCredentialsException;
import com.prorrogacao_api.exception.InvalidFileException;
import com.prorrogacao_api.exception.InvalidGameRequestException;
import com.prorrogacao_api.exception.InvalidPasswordResetCodeException;
import com.prorrogacao_api.exception.InvalidPasswordResetTokenException;
import com.prorrogacao_api.exception.InvalidMembershipActionException;
import com.prorrogacao_api.exception.InvalidVerificationCodeException;
import com.prorrogacao_api.exception.MembershipRequestNotFoundException;
import com.prorrogacao_api.exception.ProfileNotFoundException;
import com.prorrogacao_api.exception.SquadMemberNotFoundException;
import com.prorrogacao_api.exception.TeamNotFoundException;
import com.prorrogacao_api.exception.TokenRefreshException;
import com.prorrogacao_api.exception.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex,
                                                                  HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Dados inválidos.");
        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message, request);
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateEmail(DuplicateEmailException ex,
                                                                      HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "DUPLICATE_EMAIL", ex.getMessage(), request);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UserNotFoundException ex,
                                                                    HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidVerificationCodeException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidVerificationCode(InvalidVerificationCodeException ex,
                                                                               HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_VERIFICATION_CODE", ex.getMessage(), request);
    }

    @ExceptionHandler(EmailAlreadyVerifiedException.class)
    public ResponseEntity<Map<String, Object>> handleEmailAlreadyVerified(EmailAlreadyVerifiedException ex,
                                                                            HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "EMAIL_ALREADY_VERIFIED", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCredentials(InvalidCredentialsException ex,
                                                                          HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", ex.getMessage(), request);
    }

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<Map<String, Object>> handleEmailNotVerified(EmailNotVerifiedException ex,
                                                                        HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "EMAIL_NOT_VERIFIED", ex.getMessage(), request);
    }

    @ExceptionHandler(TokenRefreshException.class)
    public ResponseEntity<Map<String, Object>> handleTokenRefresh(TokenRefreshException ex,
                                                                    HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "TOKEN_REFRESH_FAILED", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidPasswordResetCodeException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidPasswordResetCode(InvalidPasswordResetCodeException ex,
                                                                                HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_PASSWORD_RESET_CODE", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidPasswordResetTokenException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidPasswordResetToken(InvalidPasswordResetTokenException ex,
                                                                                 HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "INVALID_PASSWORD_RESET_TOKEN", ex.getMessage(), request);
    }

    @ExceptionHandler(ProfileNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProfileNotFound(ProfileNotFoundException ex,
                                                                        HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "PROFILE_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidFileException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidFile(InvalidFileException ex,
                                                                    HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_FILE", ex.getMessage(), request);
    }

    @ExceptionHandler(TeamNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleTeamNotFound(TeamNotFoundException ex,
                                                                     HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "TEAM_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateMembershipRequestException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateMembershipRequest(DuplicateMembershipRequestException ex,
                                                                                   HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "DUPLICATE_MEMBERSHIP_REQUEST", ex.getMessage(), request);
    }

    @ExceptionHandler(MembershipRequestNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleMembershipRequestNotFound(MembershipRequestNotFoundException ex,
                                                                                   HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "MEMBERSHIP_REQUEST_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex,
                                                                      HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Você não tem permissão para essa ação.", request);
    }

    @ExceptionHandler(MissingActiveTeamException.class)
    public ResponseEntity<Map<String, Object>> handleMissingActiveTeam(MissingActiveTeamException ex,
                                                                          HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "MISSING_ACTIVE_TEAM_HEADER", ex.getMessage(), request);
    }

    @ExceptionHandler(ActiveTeamAccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleActiveTeamAccessDenied(ActiveTeamAccessDeniedException ex,
                                                                               HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "ACTIVE_TEAM_ACCESS_DENIED", ex.getMessage(), request);
    }

    @ExceptionHandler(SquadMemberNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSquadMemberNotFound(SquadMemberNotFoundException ex,
                                                                             HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "SQUAD_MEMBER_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidMembershipActionException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidMembershipAction(InvalidMembershipActionException ex,
                                                                                 HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_MEMBERSHIP_ACTION", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidGameRequestException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidGameRequest(InvalidGameRequestException ex,
                                                                           HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_GAME_REQUEST", ex.getMessage(), request);
    }

    @ExceptionHandler(GameNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleGameNotFound(GameNotFoundException ex,
                                                                     HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "GAME_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado ao processar {}", request.getRequestURI(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "Erro interno. Tente novamente mais tarde.", request);
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String code, String message,
                                                                HttpServletRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("code", code);
        body.put("message", message);
        body.put("path", request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}

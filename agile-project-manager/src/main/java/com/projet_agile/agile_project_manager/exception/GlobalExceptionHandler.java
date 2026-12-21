package com.projet_agile.agile_project_manager.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

// Intercepte les exceptions lancées dans les contrôleurs/services pour renvoyer du JSON propre
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404 : ressource introuvable (Projet, Epic, Story, Sprint, Tâche...)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex) {
        log.warn("Ressource introuvable : {}", ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // 400 : règle de gestion métier non respectée
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> handleBusinessRule(BusinessRuleException ex) {
        log.warn("Règle métier violée : {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // 400 : erreur de validation @Valid sur un DTO (@NotBlank, @Min, @Email...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        List<String> erreurs = new ArrayList<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            erreurs.add(fieldError.getField() + " : " + fieldError.getDefaultMessage());
        }
        String message = String.join(" | ", erreurs);
        log.warn("Erreur de validation : {}", message);
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    // 400 : JSON mal formé ou valeur d'enum invalide (ex. priorité inconnue)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableJson(HttpMessageNotReadableException ex) {
        log.warn("Requête JSON invalide : {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, "Format JSON ou valeur de champ invalide");
    }

    // 401 : mauvais email ou mot de passe au login
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex) {
        log.warn("Échec de connexion : identifiants incorrects");
        return buildResponse(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect");
    }

    // 403 : refus d'accès par @PreAuthorize (rôle insuffisant ou non membre du projet)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Accès refusé : {}", ex.getMessage());
        return buildResponse(HttpStatus.FORBIDDEN, "Accès refusé : droits insuffisants pour cette action");
    }

    // 500 : filet de sécurité pour toute erreur imprévue
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
        log.error("Erreur interne inattendue", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue");
    }

    private ResponseEntity<ApiError> buildResponse(HttpStatus status, String message) {
        ApiError apiError = new ApiError(status.value(), status.getReasonPhrase(), message);
        return ResponseEntity.status(status).body(apiError);
    }
}

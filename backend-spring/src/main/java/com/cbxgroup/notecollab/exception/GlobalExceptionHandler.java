package com.cbxgroup.notecollab.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestionnaire global des exceptions pour toute l'application.
 * 
 * RÔLE :
 * - Intercepte toutes les exceptions lancées par les controllers
 * - Transforme les exceptions en réponses JSON claires et structurées
 * - Évite d'avoir des try/catch dans chaque controller
 * 
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody
 * Applique ce gestionnaire à tous les @RestController
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gère les erreurs de validation (@Valid).
     * 
     * EXEMPLE :
     * Si l'email n'est pas valide dans RegisterRequestDto,
     * retourne un JSON avec tous les champs en erreur.
     * 
     * RÉPONSE :
     * {
     *   "timestamp": "2024-10-04T15:30:00",
     *   "status": 400,
     *   "errors": {
     *     "email": "L'email doit être valide",
     *     "password": "Le mot de passe doit contenir au moins 8 caractères"
     *   }
     * }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        
        // Parcourt tous les champs en erreur
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("errors", errors);

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Gère les erreurs d'authentification (mauvais email/password).
     * 
     * RÉPONSE :
     * {
     *   "timestamp": "2024-10-04T15:30:00",
     *   "status": 401,
     *   "error": "Email ou mot de passe incorrect"
     * }
     */
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(BadCredentialsException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.UNAUTHORIZED.value());
        response.put("error", "Email ou mot de passe incorrect");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * Gère le cas où un utilisateur n'est pas trouvé.
     * 
     * RÉPONSE :
     * {
     *   "timestamp": "2024-10-04T15:30:00",
     *   "status": 404,
     *   "error": "Utilisateur non trouvé"
     * }
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UsernameNotFoundException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.NOT_FOUND.value());
        response.put("error", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Gère les IllegalArgumentException (ex: email déjà existant).
     * 
     * RÉPONSE :
     * {
     *   "timestamp": "2024-10-04T15:30:00",
     *   "status": 400,
     *   "error": "Un utilisateur avec cet email existe déjà"
     * }
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Gère les ResourceNotFoundException (ressource non trouvée).
     * 
     * RÉPONSE :
     * {
     *   "timestamp": "2024-10-04T15:30:00",
     *   "status": 404,
     *   "error": "Note non trouvée avec l'ID : 123"
     * }
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.NOT_FOUND.value());
        response.put("error", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Gère les ForbiddenException (accès non autorisé).
     * 
     * RÉPONSE :
     * {
     *   "timestamp": "2024-10-04T15:30:00",
     *   "status": 403,
     *   "error": "Vous n'êtes pas autorisé à accéder à cette note"
     * }
     */
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<Map<String, Object>> handleForbidden(ForbiddenException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.FORBIDDEN.value());
        response.put("error", ex.getMessage());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    /**
     * Gère toutes les autres exceptions non prévues.
     * 
     * RÉPONSE :
     * {
     *   "timestamp": "2024-10-04T15:30:00",
     *   "status": 500,
     *   "error": "Une erreur interne s'est produite"
     * }
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("error", "Une erreur interne s'est produite : " + ex.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

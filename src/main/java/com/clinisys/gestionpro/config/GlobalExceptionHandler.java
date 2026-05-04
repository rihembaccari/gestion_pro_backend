package com.clinisys.gestionpro.config;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * Centralised exception → HTTP response mapping for the entire GestionPro API.
 *
 * Every exception thrown anywhere in a @Service or @RestController is caught
 * here and converted to a clean JSON response: { "error": "..." }
 *
 * Covered exceptions:
 *   EntityNotFoundException        → 404 Not Found
 *   ResponseStatusException        → pass-through (403/404/409/400 etc.)
 *   AccessDeniedException          → 403 Forbidden
 *   AuthenticationException        → 401 Unauthorized
 *   DataIntegrityViolationException→ 409 Conflict  (DB constraint violation)
 *   HttpMessageNotReadableException→ 400 Bad Request (malformed JSON)
 *   MultipartException             → 400 Bad Request (multipart parsing error)
 *   MaxUploadSizeExceededException → 413 Payload Too Large
 *   IllegalArgumentException       → 400 Bad Request
 *   RuntimeException               → 500 Internal Server Error
 *   Exception (catch-all)          → 500 Internal Server Error
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ── 404 Not Found ──────────────────────────────────────────────────
    // Thrown by findOrThrow() in TacheService, ProcessusService etc.
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEntityNotFound(
            EntityNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "error",  "Resource not found",
                        "detail", ex.getMessage() != null ? ex.getMessage() : "ID does not exist"
                ));
    }

    // ── ResponseStatusException — pass through as-is ───────────────────
    // Used extensively: 403 FORBIDDEN (ProjetService), 409 CONFLICT
    // (ProjetService delete, TacheService delete prerequisite),
    // 400 BAD_REQUEST (UserController, UserService),
    // 404 NOT_FOUND (CharterService, ProjetService)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleResponseStatus(
            ResponseStatusException ex) {
        String message = ex.getReason() != null
                ? ex.getReason()
                : ex.getMessage();
        return ResponseEntity
                .status(ex.getStatusCode())
                .body(Map.of("error", message != null ? message : "Error"));
    }

    // ── 403 Forbidden ──────────────────────────────────────────────────
    // Spring Security throws this when @PreAuthorize fails (role check)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(
            AccessDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "Access denied — insufficient permissions"));
    }

    // ── 401 Unauthorized ───────────────────────────────────────────────
    // Thrown when authentication fails (bad/expired token)
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, String>> handleAuthentication(
            AuthenticationException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Authentication required"));
    }

    // ── 409 Conflict — DB constraint violation ─────────────────────────
    // e.g. duplicate email, NOT NULL violation on legacy columns
    // Also covers: duplicate id_tache_string, FK constraint violations
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrity(
            DataIntegrityViolationException ex) {
        String detail = ex.getMostSpecificCause().getMessage();
        String message = "Violation de contrainte de base de données";

        // Make the message more user-friendly
        if (detail != null) {
            if (detail.contains("email"))
                message = "This email is already in use";
            else if (detail.contains("id_tache_string"))
                message = "A task with this ID already exists";
            else if (detail.contains("not-null") || detail.contains("NOT NULL"))
                message = "A required field is missing";
        }

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("error", message, "detail", detail != null ? detail : ""));
    }

    // ── 400 Bad Request — malformed JSON body ──────────────────────────
    // Thrown when @RequestBody JSON cannot be parsed
    // e.g. wrong date format, unknown field, missing quotes
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleBadJson(
            HttpMessageNotReadableException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "error",  "Invalid request body",
                        "detail", "Check JSON format — dates must be: YYYY-MM-DD"
                ));
    }

    // ── 400 Bad Request — multipart boundary missing ───────────────────
    // Thrown when Postman sends multipart without correct Content-Type
    // (no boundary parameter). Frontend never hits this — only Postman.
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Map<String, String>> handleMultipart(
            MultipartException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "error",  "Multipart error",
                        "detail", "N'ajoutez pas Content-Type manuellement dans Postman. " +
                                "Utilisez l'onglet form-data et laissez Postman gérer le boundary."
                ));
    }

    // ── 413 Payload Too Large — file too big ──────────────────────────
    // Thrown when uploaded file exceeds spring.servlet.multipart.max-file-size
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleFileTooLarge(
            MaxUploadSizeExceededException ex) {
        return ResponseEntity
                .status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(Map.of(
                        "error",  "File too large",
                        "detail", "Maximum allowed size is 50 MB"
                ));
    }

    // ── 400 Bad Request — invalid argument ────────────────────────────
    // e.g. invalid role name, invalid enum value
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(
            IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "error",  "Invalid parameter",
                        "detail", ex.getMessage() != null ? ex.getMessage() : ""
                ));
    }

    // ── 500 Internal Server Error — file storage failure ──────────────
    // Thrown by FileStorageService when file cannot be saved to disk
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntime(
            RuntimeException ex) {
        // Don't hide ResponseStatusException — re-throw it
        if (ex instanceof ResponseStatusException) {
            throw (ResponseStatusException) ex;
        }
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error",  "Internal server error",
                        "detail", ex.getMessage() != null ? ex.getMessage() : "Unexpected error"
                ));
    }

    // ── 500 Catch-all ─────────────────────────────────────────────────
    // Safety net for any exception not caught above
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleAll(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error",  "Server error",
                        "detail", ex.getMessage() != null ? ex.getMessage() : "Unexpected error"
                ));
    }
}
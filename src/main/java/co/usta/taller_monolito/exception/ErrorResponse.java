package co.usta.taller_monolito.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Estructura uniforme de respuesta de error para toda la API.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> detalles
) {
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, path, List.of());
    }

    public static ErrorResponse of(int status, String error, String message, String path, List<String> detalles) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, path, detalles);
    }
}

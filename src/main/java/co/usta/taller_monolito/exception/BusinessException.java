package co.usta.taller_monolito.exception;

/**
 * Excepción base para violaciones de reglas de negocio: stock insuficiente,
 * pedidos ya facturados, transiciones de estado inválidas, etc.
 * Es manejada de forma centralizada por {@link GlobalExceptionHandler} y se traduce a HTTP 409.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}

package co.usta.taller_monolito.exception;

/**
 * Se lanza cuando un recurso solicitado (producto, pedido, factura, etc.) no existe.
 * Es manejada de forma centralizada por {@link GlobalExceptionHandler} y se traduce a HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

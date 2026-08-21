package co.usta.taller_monolito.exception;

/**
 * Se lanza cuando se intenta reservar/descontar más stock del disponible para un producto.
 */
public class StockInsuficienteException extends BusinessException {

    public StockInsuficienteException(String message) {
        super(message);
    }
}

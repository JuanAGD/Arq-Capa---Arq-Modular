package co.usta.taller_monolito.service;

import co.usta.taller_monolito.dto.ProductoRequest;
import co.usta.taller_monolito.dto.ProductoResponse;
import co.usta.taller_monolito.model.Producto;

import java.util.List;

public interface InventarioService {

    ProductoResponse crearProducto(ProductoRequest request);

    List<ProductoResponse> listarProductos();

    ProductoResponse obtenerProducto(Long productoId);

    ProductoResponse reponerStock(Long productoId, int cantidad);

    /**
     * Usado internamente por otros dominios (p. ej. Pedidos) para validar disponibilidad
     * y descontar stock de forma atómica. Lanza StockInsuficienteException si no hay
     * unidades suficientes.
     */
    Producto descontarStock(Long productoId, int cantidad);

    /**
     * Usado internamente por otros dominios (p. ej. Pedidos) para devolver stock,
     * por ejemplo al cancelar un pedido.
     */
    void restituirStock(Long productoId, int cantidad);
}

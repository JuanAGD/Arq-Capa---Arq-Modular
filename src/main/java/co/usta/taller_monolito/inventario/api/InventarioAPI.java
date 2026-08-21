package co.usta.taller_monolito.inventario.api;

import co.usta.taller_monolito.inventario.model.Producto;

public interface InventarioAPI {
    Producto descontarStock(Long productoId, int cantidad);
    void restituirStock(Long productoId, int cantidad);
}

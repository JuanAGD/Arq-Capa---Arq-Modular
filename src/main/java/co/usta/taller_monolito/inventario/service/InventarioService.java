package co.usta.taller_monolito.inventario.service;

import co.usta.taller_monolito.inventario.dto.ProductoRequest;
import co.usta.taller_monolito.inventario.dto.ProductoResponse;
import co.usta.taller_monolito.inventario.model.Producto;

import java.util.List;

public interface InventarioService {

    ProductoResponse crearProducto(ProductoRequest request);

    List<ProductoResponse> listarProductos();

    ProductoResponse obtenerProducto(Long productoId);

    ProductoResponse reponerStock(Long productoId, int cantidad);
}

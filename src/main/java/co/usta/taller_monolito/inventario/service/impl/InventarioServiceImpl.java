package co.usta.taller_monolito.inventario.service.impl;

import co.usta.taller_monolito.exception.BusinessException;
import co.usta.taller_monolito.exception.ResourceNotFoundException;
import co.usta.taller_monolito.exception.StockInsuficienteException;
import co.usta.taller_monolito.inventario.api.InventarioAPI;
import co.usta.taller_monolito.inventario.dto.ProductoRequest;
import co.usta.taller_monolito.inventario.dto.ProductoResponse;
import co.usta.taller_monolito.inventario.model.Producto;
import co.usta.taller_monolito.inventario.repository.ProductoRepository;
import co.usta.taller_monolito.inventario.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventarioServiceImpl implements InventarioService, InventarioAPI {

    private final ProductoRepository productoRepository;

    @Override
    @Transactional
    public ProductoResponse crearProducto(ProductoRequest request) {
        if (productoRepository.existsBySku(request.sku())) {
            throw new BusinessException("Ya existe un producto con el SKU '" + request.sku() + "'");
        }
        Producto producto = Producto.builder()
                .sku(request.sku())
                .nombre(request.nombre())
                .descripcion(request.descripcion())
                .precio(request.precio())
                .stock(request.stock())
                .activo(true)
                .build();
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarProductos() {
        return productoRepository.findAll().stream()
                .map(ProductoResponse::desde)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtenerProducto(Long productoId) {
        return ProductoResponse.desde(buscarProductoOrFail(productoId));
    }

    @Override
    @Transactional
    public ProductoResponse reponerStock(Long productoId, int cantidad) {
        Producto producto = buscarProductoOrFail(productoId);
        producto.reponerStock(cantidad);
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public Producto descontarStock(Long productoId, int cantidad) {
        Producto producto = buscarProductoOrFail(productoId);
        if (!producto.tieneStockSuficiente(cantidad)) {
            throw new StockInsuficienteException(
                    "Stock insuficiente para el producto '" + producto.getNombre() +
                            "' (disponible: " + producto.getStock() + ", solicitado: " + cantidad + ")");
        }
        producto.descontarStock(cantidad);
        return productoRepository.save(producto);
    }

    @Override
    @Transactional
    public void restituirStock(Long productoId, int cantidad) {
        Producto producto = buscarProductoOrFail(productoId);
        producto.reponerStock(cantidad);
        productoRepository.save(producto);
    }

    private Producto buscarProductoOrFail(Long productoId) {
        return productoRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el producto con id " + productoId));
    }
}

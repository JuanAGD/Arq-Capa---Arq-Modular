package co.usta.taller_monolito.inventario.controller;

import co.usta.taller_monolito.inventario.dto.AjusteStockRequest;
import co.usta.taller_monolito.inventario.dto.ProductoRequest;
import co.usta.taller_monolito.inventario.dto.ProductoResponse;
import co.usta.taller_monolito.inventario.service.InventarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST del dominio Inventario.
 */
@RestController
@RequestMapping("/api/v1/inventario/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final InventarioService inventarioService;

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventarioService.crearProducto(request));
    }

    @GetMapping
    public ResponseEntity<List<ProductoResponse>> listar() {
        return ResponseEntity.ok(inventarioService.listarProductos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(inventarioService.obtenerProducto(id));
    }

    @PutMapping("/{id}/reponer-stock")
    public ResponseEntity<ProductoResponse> reponerStock(@PathVariable Long id,
                                                          @Valid @RequestBody AjusteStockRequest request) {
        return ResponseEntity.ok(inventarioService.reponerStock(id, request.cantidad()));
    }
}

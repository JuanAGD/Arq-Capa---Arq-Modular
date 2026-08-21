package co.usta.taller_monolito.pedido.service.impl;

import co.usta.taller_monolito.exception.BusinessException;
import co.usta.taller_monolito.exception.ResourceNotFoundException;
import co.usta.taller_monolito.inventario.api.InventarioAPI;
import co.usta.taller_monolito.inventario.model.Producto;
import co.usta.taller_monolito.pedido.api.PedidoAPI;
import co.usta.taller_monolito.pedido.dto.PedidoItemRequest;
import co.usta.taller_monolito.pedido.dto.PedidoRequest;
import co.usta.taller_monolito.pedido.dto.PedidoResponse;
import co.usta.taller_monolito.pedido.model.EstadoPedido;
import co.usta.taller_monolito.pedido.model.Pedido;
import co.usta.taller_monolito.pedido.model.PedidoItem;
import co.usta.taller_monolito.pedido.repository.PedidoRepository;
import co.usta.taller_monolito.pedido.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de pedidos. Depende de {@link InventarioAPI} para validar y
 * reservar/restituir stock, manteniendo la coherencia entre los dominios
 * Inventario y Pedidos dentro del mismo monolito.
 */
@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements PedidoService, PedidoAPI {

    private final PedidoRepository pedidoRepository;
    private final InventarioAPI inventario;

    @Override
    @Transactional
    public PedidoResponse crearPedido(PedidoRequest request) {
        Pedido pedido = Pedido.builder()
                .clienteNombre(request.clienteNombre())
                .clienteDocumento(request.clienteDocumento())
                .fechaCreacion(LocalDateTime.now())
                .estado(EstadoPedido.CONFIRMADO)
                .build();

        for (PedidoItemRequest itemRequest : request.items()) {
            // Valida disponibilidad y descuenta el stock en el dominio Inventario.
            Producto producto = inventario.descontarStock(itemRequest.productoId(), itemRequest.cantidad());

            PedidoItem item = PedidoItem.builder()
                    .productoId(producto.getId())
                    .nombreProducto(producto.getNombre())
                    .cantidad(itemRequest.cantidad())
                    .precioUnitario(producto.getPrecio())
                    .build();
            item.calcularSubtotal();
            pedido.agregarItem(item);
        }

        pedido.recalcularTotal();
        return PedidoResponse.desde(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidos() {
        return pedidoRepository.findAll().stream()
                .map(PedidoResponse::desde)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse obtenerPedido(Long pedidoId) {
        return PedidoResponse.desde(buscarPedidoOrFail(pedidoId));
    }

    @Override
    @Transactional
    public PedidoResponse cancelarPedido(Long pedidoId) {
        Pedido pedido = buscarPedidoOrFail(pedidoId);

        if (pedido.getEstado() == EstadoPedido.FACTURADO) {
            throw new BusinessException("No se puede cancelar el pedido " + pedidoId + " porque ya fue facturado");
        }
        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new BusinessException("El pedido " + pedidoId + " ya se encuentra cancelado");
        }

        // Devuelve el stock reservado por cada item al dominio Inventario.
        for (PedidoItem item : pedido.getItems()) {
            inventario.restituirStock(item.getProductoId(), item.getCantidad());
        }

        pedido.setEstado(EstadoPedido.CANCELADO);
        return PedidoResponse.desde(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional
    public Pedido marcarComoFacturado(Long pedidoId) {
        Pedido pedido = buscarPedidoOrFail(pedidoId);

        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new BusinessException("No se puede facturar el pedido " + pedidoId + " porque está cancelado");
        }
        if (pedido.getEstado() == EstadoPedido.FACTURADO) {
            throw new BusinessException("El pedido " + pedidoId + " ya fue facturado");
        }

        pedido.setEstado(EstadoPedido.FACTURADO);
        return pedidoRepository.save(pedido);
    }

    private Pedido buscarPedidoOrFail(Long pedidoId) {
        return pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el pedido con id " + pedidoId));
    }
}

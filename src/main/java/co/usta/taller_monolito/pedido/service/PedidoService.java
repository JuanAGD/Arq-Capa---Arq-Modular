package co.usta.taller_monolito.pedido.service;

import co.usta.taller_monolito.pedido.dto.PedidoRequest;
import co.usta.taller_monolito.pedido.dto.PedidoResponse;
import co.usta.taller_monolito.pedido.model.Pedido;

import java.util.List;

public interface PedidoService {

    PedidoResponse crearPedido(PedidoRequest request);

    List<PedidoResponse> listarPedidos();

    PedidoResponse obtenerPedido(Long pedidoId);

    PedidoResponse cancelarPedido(Long pedidoId);

    /**
     * Usado internamente por el dominio Facturas para marcar el pedido como facturado.
     * Lanza BusinessException si el pedido no está en un estado facturable.
     */
    Pedido marcarComoFacturado(Long pedidoId);
}

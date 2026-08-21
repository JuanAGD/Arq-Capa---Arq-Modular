package co.usta.taller_monolito.pedido.api;

import co.usta.taller_monolito.pedido.model.Pedido;

public interface PedidoAPI {
    /**
     * Usado internamente por el dominio Facturas para marcar el pedido como facturado.
     * Lanza BusinessException si el pedido no está en un estado facturable.
     */
    Pedido marcarComoFacturado(Long pedidoId);
}

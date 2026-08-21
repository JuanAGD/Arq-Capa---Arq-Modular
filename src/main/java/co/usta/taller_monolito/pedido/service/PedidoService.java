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

}

package co.usta.taller_monolito.pedido.dto;

import co.usta.taller_monolito.pedido.model.EstadoPedido;
import co.usta.taller_monolito.pedido.model.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        String clienteNombre,
        String clienteDocumento,
        LocalDateTime fechaCreacion,
        EstadoPedido estado,
        BigDecimal total,
        List<PedidoItemResponse> items
) {
    public static PedidoResponse desde(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getClienteNombre(),
                pedido.getClienteDocumento(),
                pedido.getFechaCreacion(),
                pedido.getEstado(),
                pedido.getTotal(),
                pedido.getItems().stream().map(PedidoItemResponse::desde).toList()
        );
    }
}

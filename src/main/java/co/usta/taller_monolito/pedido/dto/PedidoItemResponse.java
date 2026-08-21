package co.usta.taller_monolito.pedido.dto;

import co.usta.taller_monolito.pedido.model.PedidoItem;

import java.math.BigDecimal;

public record PedidoItemResponse(
        Long productoId,
        String nombreProducto,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {
    public static PedidoItemResponse desde(PedidoItem item) {
        return new PedidoItemResponse(
                item.getProductoId(),
                item.getNombreProducto(),
                item.getCantidad(),
                item.getPrecioUnitario(),
                item.getSubtotal()
        );
    }
}

package co.usta.taller_monolito.factura.dto;

import co.usta.taller_monolito.factura.model.EstadoFactura;
import co.usta.taller_monolito.factura.model.Factura;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FacturaResponse(
        Long id,
        String numero,
        Long pedidoId,
        LocalDateTime fechaEmision,
        BigDecimal subtotal,
        BigDecimal impuestos,
        BigDecimal total,
        EstadoFactura estado
) {
    public static FacturaResponse desde(Factura factura) {
        return new FacturaResponse(
                factura.getId(),
                factura.getNumero(),
                factura.getPedidoId(),
                factura.getFechaEmision(),
                factura.getSubtotal(),
                factura.getImpuestos(),
                factura.getTotal(),
                factura.getEstado()
        );
    }
}

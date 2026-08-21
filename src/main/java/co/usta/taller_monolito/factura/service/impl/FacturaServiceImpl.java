package co.usta.taller_monolito.factura.service.impl;

import co.usta.taller_monolito.exception.BusinessException;
import co.usta.taller_monolito.exception.ResourceNotFoundException;
import co.usta.taller_monolito.factura.dto.FacturaResponse;
import co.usta.taller_monolito.factura.model.EstadoFactura;
import co.usta.taller_monolito.factura.model.Factura;
import co.usta.taller_monolito.factura.repository.FacturaRepository;
import co.usta.taller_monolito.factura.service.FacturaService;
import co.usta.taller_monolito.pedido.model.Pedido;
import co.usta.taller_monolito.pedido.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de facturas. Depende de {@link PedidoService} para validar y marcar
 * el pedido como facturado, manteniendo la coherencia entre los dominios
 * Pedidos y Facturas dentro del mismo monolito.
 */
@Service
@RequiredArgsConstructor
public class FacturaServiceImpl implements FacturaService {

    private static final BigDecimal TASA_IVA = new BigDecimal("0.19");

    private final FacturaRepository facturaRepository;
    private final PedidoService pedidoService;

    @Override
    @Transactional
    public FacturaResponse generarFactura(Long pedidoId) {
        if (facturaRepository.findByPedidoId(pedidoId).isPresent()) {
            throw new BusinessException("El pedido " + pedidoId + " ya tiene una factura generada");
        }

        // Delega en el dominio Pedidos la validación de estado y el cambio a FACTURADO.
        Pedido pedido = pedidoService.marcarComoFacturado(pedidoId);

        BigDecimal subtotal = pedido.getTotal();
        BigDecimal impuestos = subtotal.multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(impuestos);

        long siguienteConsecutivo = facturaRepository.count() + 1;
        Factura factura = Factura.builder()
                .numero(String.format("FAC-%06d", siguienteConsecutivo))
                .pedidoId(pedido.getId())
                .fechaEmision(LocalDateTime.now())
                .subtotal(subtotal)
                .impuestos(impuestos)
                .total(total)
                .estado(EstadoFactura.EMITIDA)
                .build();

        return FacturaResponse.desde(facturaRepository.save(factura));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacturaResponse> listarFacturas() {
        return facturaRepository.findAll().stream()
                .map(FacturaResponse::desde)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FacturaResponse obtenerFactura(Long facturaId) {
        return FacturaResponse.desde(buscarFacturaOrFail(facturaId));
    }

    @Override
    @Transactional
    public FacturaResponse anularFactura(Long facturaId) {
        Factura factura = buscarFacturaOrFail(facturaId);
        if (factura.getEstado() == EstadoFactura.ANULADA) {
            throw new BusinessException("La factura " + facturaId + " ya se encuentra anulada");
        }
        factura.setEstado(EstadoFactura.ANULADA);
        return FacturaResponse.desde(facturaRepository.save(factura));
    }

    private Factura buscarFacturaOrFail(Long facturaId) {
        return facturaRepository.findById(facturaId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la factura con id " + facturaId));
    }
}

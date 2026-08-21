package co.usta.taller_monolito.service;

import co.usta.taller_monolito.dto.FacturaResponse;

import java.util.List;

public interface FacturaService {

    FacturaResponse generarFactura(Long pedidoId);

    List<FacturaResponse> listarFacturas();

    FacturaResponse obtenerFactura(Long facturaId);

    FacturaResponse anularFactura(Long facturaId);
}

package co.usta.taller_monolito.inventario.dto;

import jakarta.validation.constraints.Positive;

public record AjusteStockRequest(

        @Positive(message = "La cantidad a reponer debe ser mayor que cero")
        int cantidad
) {
}

package co.usta.taller_monolito.pedido.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoItemRequest(

        @NotNull(message = "El id del producto es obligatorio")
        Long productoId,

        @Positive(message = "La cantidad debe ser mayor que cero")
        int cantidad
) {
}

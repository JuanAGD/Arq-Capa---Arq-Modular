package co.usta.taller_monolito.pedido.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PedidoRequest(

        @NotBlank(message = "El nombre del cliente es obligatorio")
        String clienteNombre,

        @NotBlank(message = "El documento del cliente es obligatorio")
        String clienteDocumento,

        @NotEmpty(message = "El pedido debe tener al menos un item")
        @Valid
        List<PedidoItemRequest> items
) {
}

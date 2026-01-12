package es.danieljr.cine.compras.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class CompraCreateDto {
    @NotNull(message = "El ID del usuario es obligatorio")
    private final Long usuarioId;
}



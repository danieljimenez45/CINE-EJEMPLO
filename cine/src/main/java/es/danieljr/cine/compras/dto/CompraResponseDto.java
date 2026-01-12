package es.danieljr.cine.compras.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
@Data
public class CompraResponseDto {
    private Long idCompra;
    private Long usuarioId;
    private String usuarioNombre;
    private Set<Long> entradaIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



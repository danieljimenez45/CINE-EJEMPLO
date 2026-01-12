package es.danieljr.cine.entradas.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@Data
public class EntradaResponseDto {
    private Long idEntrada;
    private LocalDate fecha;
    private Double precio;
    private String metodoPago;
    private Long compraId;
    private Long facturaId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



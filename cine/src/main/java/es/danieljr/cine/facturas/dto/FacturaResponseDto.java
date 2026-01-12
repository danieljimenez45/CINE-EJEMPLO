package es.danieljr.cine.facturas.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@Data
public class FacturaResponseDto {
    private Long idFactura;
    private LocalDate fecha;
    private Double total;
    private Long entradaId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



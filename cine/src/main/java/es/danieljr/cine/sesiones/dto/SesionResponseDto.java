package es.danieljr.cine.sesiones.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

@Builder
@Data
public class SesionResponseDto {
    private Long idSesion;
    private LocalDate fecha;
    private LocalTime hora;
    private Long peliculaId;
    private String peliculaTitulo;
    private Set<Long> usuarioIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



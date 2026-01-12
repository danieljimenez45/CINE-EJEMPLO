package es.danieljr.cine.sesiones.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Builder
@Data
public class SesionUpdateDto {
    private final LocalDate fecha;
    private final LocalTime hora;
    private final Long peliculaId;
}



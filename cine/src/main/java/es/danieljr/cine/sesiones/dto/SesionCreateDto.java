package es.danieljr.cine.sesiones.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Builder
@Data
public class SesionCreateDto {
    @NotNull(message = "La fecha es obligatoria")
    private final LocalDate fecha;

    @NotNull(message = "La hora es obligatoria")
    private final LocalTime hora;

    @NotNull(message = "El ID de la película es obligatorio")
    private final Long peliculaId;
}



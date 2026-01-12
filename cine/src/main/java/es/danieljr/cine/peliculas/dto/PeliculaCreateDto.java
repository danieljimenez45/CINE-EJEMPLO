package es.danieljr.cine.peliculas.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PeliculaCreateDto {
    @NotBlank(message = "El título es obligatorio")
    @Size(min = 1, max = 200, message = "El título debe tener entre 1 y 200 caracteres")
    private final String titulo;

    @NotBlank(message = "El género es obligatorio")
    @Size(max = 50, message = "El género no puede exceder los 50 caracteres")
    private final String genero;

    @NotNull(message = "La duración es obligatoria")
    @Positive(message = "La duración debe ser positiva")
    private final Integer duracion;

    private final String sinopsis;

    private final String actoresPrincipales;

    private final String actoresSecundarios;

    @NotBlank(message = "El director es obligatorio")
    @Size(max = 100, message = "El director no puede exceder los 100 caracteres")
    private final String director;
}



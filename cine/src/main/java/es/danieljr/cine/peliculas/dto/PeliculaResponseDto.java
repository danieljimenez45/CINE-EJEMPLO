package es.danieljr.cine.peliculas.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
@Data
public class PeliculaResponseDto {
    private Long idPelicula;
    private String titulo;
    private String genero;
    private Integer duracion;
    private String sinopsis;
    private String actoresPrincipales;
    private String actoresSecundarios;
    private String director;
    private Set<Long> sesionIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



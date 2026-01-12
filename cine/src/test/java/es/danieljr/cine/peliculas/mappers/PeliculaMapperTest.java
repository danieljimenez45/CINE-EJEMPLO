package es.danieljr.cine.peliculas.mappers;

import es.danieljr.cine.peliculas.dto.PeliculaCreateDto;
import es.danieljr.cine.peliculas.dto.PeliculaResponseDto;
import es.danieljr.cine.peliculas.dto.PeliculaUpdateDto;
import es.danieljr.cine.peliculas.models.Pelicula;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class PeliculaMapperTest {

    private final PeliculaMapper mapper = new PeliculaMapper();

    @Test
    void toPelicula_shouldMapCreateDtoToEntity() {
        PeliculaCreateDto dto = PeliculaCreateDto.builder()
                .titulo("Test")
                .genero("Drama")
                .duracion(120)
                .director("Director")
                .build();

        Pelicula result = mapper.toPelicula(dto);

        assertThat(result).isNotNull();
        assertThat(result.getTitulo()).isEqualTo("Test");
        assertThat(result.getIdPelicula()).isNull();
    }

    @Test
    void toPeliculaResponseDto_shouldMapEntityToResponseDto() {
        Pelicula pelicula = Pelicula.builder()
                .idPelicula(1L)
                .titulo("Test")
                .genero("Drama")
                .duracion(120)
                .director("Director")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        PeliculaResponseDto result = mapper.toPeliculaResponseDto(pelicula);

        assertThat(result).isNotNull();
        assertThat(result.getIdPelicula()).isEqualTo(1L);
        assertThat(result.getTitulo()).isEqualTo("Test");
    }
}



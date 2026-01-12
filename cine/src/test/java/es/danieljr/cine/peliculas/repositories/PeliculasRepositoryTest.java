package es.danieljr.cine.peliculas.repositories;

import es.danieljr.cine.peliculas.models.Pelicula;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Sql(scripts = "/reset.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class PeliculasRepositoryTest {

    @Autowired
    private PeliculasRepository peliculasRepository;

    @Test
    void save_shouldPersistPelicula() {
        Pelicula pelicula = Pelicula.builder()
                .titulo("Test Película")
                .genero("Test")
                .duracion(120)
                .director("Test Director")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Pelicula saved = peliculasRepository.save(pelicula);

        assertThat(saved.getIdPelicula()).isNotNull();
        assertThat(saved.getTitulo()).isEqualTo("Test Película");
    }

    @Test
    void findByTitulo_shouldReturnPeliculas() {
        Pelicula pelicula = Pelicula.builder()
                .titulo("Test")
                .genero("Drama")
                .duracion(100)
                .director("Director")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        peliculasRepository.save(pelicula);

        List<Pelicula> result = peliculasRepository.findByTitulo("Test");

        assertThat(result).isNotEmpty();
    }
}



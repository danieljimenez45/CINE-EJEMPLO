package es.danieljr.cine.peliculas.controllers;

import es.danieljr.cine.peliculas.dto.PeliculaCreateDto;
import es.danieljr.cine.peliculas.dto.PeliculaResponseDto;
import es.danieljr.cine.peliculas.dto.PeliculaUpdateDto;
import es.danieljr.cine.peliculas.exceptions.PeliculaNotFoundException;
import es.danieljr.cine.peliculas.services.PeliculasService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
class PeliculasRestControllerTest {

  private final String ENDPOINT = "/api/v1/peliculas";

  private final PeliculaResponseDto peliculaResponse1 = PeliculaResponseDto.builder()
      .idPelicula(1L)
      .titulo("El Padrino")
      .genero("Drama")
      .duracion(175)
      .sinopsis("La historia de una familia de la mafia italiana")
      .director("Francis Ford Coppola")
      .build();

  private final PeliculaResponseDto peliculaResponse2 = PeliculaResponseDto.builder()
      .idPelicula(2L)
      .titulo("Inception")
      .genero("Ciencia Ficción")
      .duracion(148)
      .sinopsis("Un ladrón que roba secretos")
      .director("Christopher Nolan")
      .build();

  @Autowired
  private MockMvcTester mockMvcTester;

  @MockitoBean
  private PeliculasService peliculasService;

  @Test
  void getAll() {
    var peliculaResponses = List.of(peliculaResponse1, peliculaResponse2);
    when(peliculasService.findAll(null, null)).thenReturn(peliculaResponses);

    var result = mockMvcTester.get()
        .uri(ENDPOINT)
        .contentType(MediaType.APPLICATION_JSON)
        .exchange();

    assertThat(result)
        .hasStatusOk()
        .bodyJson().satisfies(json -> {
          assertThat(json).extractingPath("$.length()").isEqualTo(peliculaResponses.size());
        });

    verify(peliculasService, times(1)).findAll(null, null);
  }

  @Test
  void getById_shouldReturnJsonWithPelicula_whenValidIdProvided() {
    Long id = peliculaResponse1.getIdPelicula();
    when(peliculasService.findById(id)).thenReturn(peliculaResponse1);

    var result = mockMvcTester.get()
        .uri(ENDPOINT + "/" + id.toString())
        .contentType(MediaType.APPLICATION_JSON)
        .exchange();

    assertThat(result)
        .hasStatusOk()
        .bodyJson()
        .convertTo(PeliculaResponseDto.class)
        .isEqualTo(peliculaResponse1);

    verify(peliculasService, only()).findById(anyLong());
  }

  @Test
  void getById_shouldThrowPeliculaNotFound_whenInvalidIdProvided() {
    Long id = 3L;
    when(peliculasService.findById(anyLong())).thenThrow(new PeliculaNotFoundException(id));

    var result = mockMvcTester.get()
        .uri(ENDPOINT + "/" + id)
        .contentType(MediaType.APPLICATION_JSON)
        .exchange();

    assertThat(result)
        .hasStatus4xxClientError()
        .hasFailed().failure()
        .isInstanceOf(PeliculaNotFoundException.class);

    verify(peliculasService, only()).findById(anyLong());
  }

  @Test
  void create() {
    String requestBody = """
           {
              "titulo": "Matrix",
              "genero": "Ciencia Ficción",
              "duracion": 136,
              "sinopsis": "Un programador descubre la realidad",
              "director": "Lana Wachowski"
           }
           """;

    var peliculaSaved = PeliculaResponseDto.builder()
        .idPelicula(1L)
        .titulo("Matrix")
        .genero("Ciencia Ficción")
        .duracion(136)
        .sinopsis("Un programador descubre la realidad")
        .director("Lana Wachowski")
        .createdAt(LocalDateTime.now())
        .updatedAt(LocalDateTime.now())
        .build();

    when(peliculasService.save(any(PeliculaCreateDto.class))).thenReturn(peliculaSaved);

    var result = mockMvcTester.post()
        .uri(ENDPOINT)
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .exchange();

    assertThat(result)
        .hasStatus(HttpStatus.CREATED)
        .bodyJson()
        .convertTo(PeliculaResponseDto.class)
        .satisfies(p -> {
          assertThat(p.getTitulo()).isEqualTo("Matrix");
        });

    verify(peliculasService, only()).save(any(PeliculaCreateDto.class));
  }

  @Test
  void delete() {
    Long id = 1L;
    doNothing().when(peliculasService).deleteById(anyLong());
    
    var result = mockMvcTester.delete()
        .uri(ENDPOINT + "/" + id)
        .exchange();
    
    assertThat(result)
        .hasStatus(HttpStatus.NO_CONTENT);

    verify(peliculasService, only()).deleteById(anyLong());
  }
}



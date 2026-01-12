package es.danieljr.cine.peliculas.services;

import es.danieljr.cine.config.websokets.WebSocketConfig;
import es.danieljr.cine.config.websokets.WebSocketHandler;
import es.danieljr.cine.peliculas.dto.PeliculaCreateDto;
import es.danieljr.cine.peliculas.dto.PeliculaResponseDto;
import es.danieljr.cine.peliculas.dto.PeliculaUpdateDto;
import es.danieljr.cine.peliculas.exceptions.PeliculaNotFoundException;
import es.danieljr.cine.peliculas.mappers.PeliculaMapper;
import es.danieljr.cine.peliculas.models.Pelicula;
import es.danieljr.cine.peliculas.repositories.PeliculasRepository;
import es.danieljr.cine.websockets.notifications.mappers.PeliculaNotificationMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PeliculasServiceImplTest {

  private final Pelicula pelicula1 = Pelicula.builder()
      .idPelicula(1L)
      .titulo("El Padrino")
      .genero("Drama")
      .duracion(175)
      .director("Francis Ford Coppola")
      .createdAt(LocalDateTime.now())
      .updatedAt(LocalDateTime.now())
      .build();

  @Mock
  private PeliculasRepository peliculasRepository;

  @Spy
  private PeliculaMapper peliculaMapper;

  @Mock
  private WebSocketConfig webSocketConfig;

  @Mock
  private PeliculaNotificationMapper peliculaNotificationMapper;

  @Mock
  private ObjectMapper objectMapper;

  @Mock
  private WebSocketHandler webSocketService;

  @InjectMocks
  private PeliculasServiceImpl peliculasService;

  @BeforeEach
  void setUp() {
    peliculasService.setWebSocketService(webSocketService);
  }

  @Test
  void findAll_shouldReturnAllPeliculas_whenNoFilters() {
    List<Pelicula> peliculas = Arrays.asList(pelicula1);
    when(peliculasRepository.findAll()).thenReturn(peliculas);

    List<PeliculaResponseDto> result = peliculasService.findAll(null, null);

    assertThat(result).isNotEmpty();
    verify(peliculasRepository, times(1)).findAll();
  }

  @Test
  void findById_shouldReturnPelicula_whenValidId() {
    when(peliculasRepository.findById(1L)).thenReturn(Optional.of(pelicula1));

    PeliculaResponseDto result = peliculasService.findById(1L);

    assertThat(result).isNotNull();
    assertThat(result.getIdPelicula()).isEqualTo(1L);
    verify(peliculasRepository, times(1)).findById(1L);
  }

  @Test
  void findById_shouldThrowException_whenInvalidId() {
    when(peliculasRepository.findById(999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> peliculasService.findById(999L))
        .isInstanceOf(PeliculaNotFoundException.class);

    verify(peliculasRepository, times(1)).findById(999L);
  }

  @Test
  void save_shouldReturnSavedPelicula() {
    PeliculaCreateDto createDto = PeliculaCreateDto.builder()
        .titulo("Matrix")
        .genero("Ciencia Ficción")
        .duracion(136)
        .director("Lana Wachowski")
        .build();

    when(peliculasRepository.save(any(Pelicula.class))).thenReturn(pelicula1);

    PeliculaResponseDto result = peliculasService.save(createDto);

    assertThat(result).isNotNull();
    verify(peliculasRepository, times(1)).save(any(Pelicula.class));
  }

  @Test
  void deleteById_shouldDeletePelicula_whenValidId() {
    when(peliculasRepository.findById(1L)).thenReturn(Optional.of(pelicula1));
    doNothing().when(peliculasRepository).deleteById(1L);

    peliculasService.deleteById(1L);

    verify(peliculasRepository, times(1)).deleteById(1L);
  }
}



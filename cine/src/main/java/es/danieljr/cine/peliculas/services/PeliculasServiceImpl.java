package es.danieljr.cine.peliculas.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.danieljr.cine.config.websokets.WebSocketConfig;
import es.danieljr.cine.config.websokets.WebSocketHandler;
import es.danieljr.cine.peliculas.dto.PeliculaCreateDto;
import es.danieljr.cine.peliculas.dto.PeliculaResponseDto;
import es.danieljr.cine.peliculas.dto.PeliculaUpdateDto;
import es.danieljr.cine.peliculas.exceptions.PeliculaNotFoundException;
import es.danieljr.cine.peliculas.mappers.PeliculaMapper;
import es.danieljr.cine.peliculas.models.Pelicula;
import es.danieljr.cine.peliculas.repositories.PeliculasRepository;
import es.danieljr.cine.websockets.notifications.dto.PeliculaNotificationResponse;
import es.danieljr.cine.websockets.notifications.mappers.PeliculaNotificationMapper;
import es.danieljr.cine.websockets.notifications.models.Notificacion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@CacheConfig(cacheNames = {"peliculas"})
@Slf4j
@RequiredArgsConstructor
@Service
public class PeliculasServiceImpl implements PeliculasService, InitializingBean {
    private final PeliculasRepository peliculasRepository;
    private final PeliculaMapper peliculaMapper;
    private final WebSocketConfig webSocketConfig;
    private final ObjectMapper objectMapper;
    private final PeliculaNotificationMapper peliculaNotificationMapper;
    private WebSocketHandler webSocketService;

    public void afterPropertiesSet() {
        this.webSocketService = this.webSocketConfig.webSocketCineHandler();
    }

    public void setWebSocketService(WebSocketHandler webSocketHandler) {
        this.webSocketService = webSocketHandler;
    }

    @Override
    public List<PeliculaResponseDto> findAll(String titulo, String genero) {
        if ((titulo == null || titulo.isEmpty()) && (genero == null || genero.isEmpty())) {
            log.info("Buscando todas las películas");
            return peliculaMapper.toResponseDtoList(peliculasRepository.findAll());
        }
        if ((titulo != null && !titulo.isEmpty()) && (genero == null || genero.isEmpty())) {
            log.info("Buscando películas por título: {}", titulo);
            return peliculaMapper.toResponseDtoList(peliculasRepository.findByTitulo(titulo));
        }
        if (titulo == null || titulo.isEmpty()) {
            log.info("Buscando películas por género: {}", genero);
            return peliculaMapper.toResponseDtoList(peliculasRepository.findByGenero(genero));
        }
        log.info("Buscando películas por título: {} y género: {}", titulo, genero);
        return peliculaMapper.toResponseDtoList(
            peliculasRepository.findByTituloAndGenero(titulo, genero));
    }

    @Cacheable(key = "#id")
    @Override
    public PeliculaResponseDto findById(Long id) {
        log.info("Buscando película por id {}", id);
        return peliculaMapper.toPeliculaResponseDto(peliculasRepository.findById(id)
            .orElseThrow(() -> new PeliculaNotFoundException(id)));
    }

    @CachePut(key = "#result.idPelicula")
    @Override
    public PeliculaResponseDto save(PeliculaCreateDto peliculaCreateDto) {
        log.info("Guardando película: {}", peliculaCreateDto);
        Pelicula peliculaSaved = peliculasRepository.save(
              peliculaMapper.toPelicula(peliculaCreateDto));
        onChange(Notificacion.Tipo.CREATE, peliculaSaved);
        return peliculaMapper.toPeliculaResponseDto(peliculaSaved);
    }

    @CachePut(key = "#result.idPelicula")
    @Override
    public PeliculaResponseDto update(Long id, PeliculaUpdateDto peliculaUpdateDto) {
        log.info("Actualizando película por id: {}", id);
        var peliculaActual = peliculasRepository.findById(id).orElseThrow(() -> new PeliculaNotFoundException(id));
        Pelicula peliculaUpdated = peliculasRepository.save(
                peliculaMapper.toPelicula(peliculaUpdateDto, peliculaActual));
        onChange(Notificacion.Tipo.UPDATE, peliculaUpdated);
        return peliculaMapper.toPeliculaResponseDto(peliculaUpdated);
    }

    @CacheEvict(key = "#id")
    @Override
    public void deleteById(Long id) {
        log.debug("Borrando película por id: {}", id);
        Pelicula peliculaDeleted = peliculasRepository.findById(id).orElseThrow(() -> new PeliculaNotFoundException(id));
        peliculasRepository.deleteById(id);
        onChange(Notificacion.Tipo.DELETE, peliculaDeleted);
    }

    @Override
    public PeliculaResponseDto findByIdWithSesiones(Long id) {
        log.info("Buscando película con sesiones por id {}", id);
        return peliculaMapper.toPeliculaResponseDto(
            peliculasRepository.findByIdWithSesiones(id)
                .orElseThrow(() -> new PeliculaNotFoundException(id)));
    }

    void onChange(Notificacion.Tipo tipo, Pelicula data) {
        log.debug("Servicio de películas onChange con tipo: {} y datos: {}", tipo, data);

        if (webSocketService == null) {
            log.warn("No se ha podido enviar la notificación a los clientes ws, no se ha encontrado el servicio");
            webSocketService = this.webSocketConfig.webSocketCineHandler();
        }

        try {
            Notificacion<PeliculaNotificationResponse> notificacion = new Notificacion<>(
                    "PELICULAS",
                    tipo,
                    peliculaNotificationMapper.toPeliculaNotificationDto(data),
                    LocalDateTime.now().toString()
            );

            String json = objectMapper.writeValueAsString((notificacion));

            log.info("Enviando mensaje a los clientes ws");
            Thread senderThread = new Thread(() -> {
                try {
                    webSocketService.sendMessage(json);
                } catch (Exception e) {
                    log.error("Error al enviar el mensaje a través del servicio WebSocket", e);
                }
            });
            senderThread.setName("WebSocketPelicula-" + data.getIdPelicula());
            senderThread.setDaemon(true);
            senderThread.start();
            log.info("Hilo de websocket iniciado: {}", data.getIdPelicula());
        } catch (JsonProcessingException e) {
            log.error("Error al convertir la notificación a JSON", e);
        }
    }
}


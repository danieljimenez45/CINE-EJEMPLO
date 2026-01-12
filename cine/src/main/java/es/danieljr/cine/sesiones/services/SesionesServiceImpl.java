package es.danieljr.cine.sesiones.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.danieljr.cine.config.websokets.WebSocketConfig;
import es.danieljr.cine.config.websokets.WebSocketHandler;
import es.danieljr.cine.peliculas.exceptions.PeliculaNotFoundException;
import es.danieljr.cine.peliculas.models.Pelicula;
import es.danieljr.cine.peliculas.repositories.PeliculasRepository;
import es.danieljr.cine.sesiones.dto.SesionCreateDto;
import es.danieljr.cine.sesiones.dto.SesionResponseDto;
import es.danieljr.cine.sesiones.dto.SesionUpdateDto;
import es.danieljr.cine.sesiones.exceptions.SesionNotFoundException;
import es.danieljr.cine.sesiones.mappers.SesionMapper;
import es.danieljr.cine.sesiones.models.Sesion;
import es.danieljr.cine.sesiones.repositories.SesionesRepository;
import es.danieljr.cine.usuarios.exceptions.UsuarioNotFoundException;
import es.danieljr.cine.usuarios.models.Usuario;
import es.danieljr.cine.usuarios.repositories.UsuariosRepository;
import es.danieljr.cine.websockets.notifications.dto.SesionNotificationResponse;
import es.danieljr.cine.websockets.notifications.mappers.SesionNotificationMapper;
import es.danieljr.cine.websockets.notifications.models.Notificacion;
import org.hibernate.Hibernate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@CacheConfig(cacheNames = {"sesiones"})
@Slf4j
@RequiredArgsConstructor
@Service
public class SesionesServiceImpl implements SesionesService, InitializingBean {
    private final SesionesRepository sesionesRepository;
    private final PeliculasRepository peliculasRepository;
    private final UsuariosRepository usuariosRepository;
    private final SesionMapper sesionMapper;
    private final WebSocketConfig webSocketConfig;
    private final ObjectMapper objectMapper;
    private final SesionNotificationMapper sesionNotificationMapper;
    private WebSocketHandler webSocketService;

    public void afterPropertiesSet() {
        this.webSocketService = this.webSocketConfig.webSocketCineHandler();
    }

    public void setWebSocketService(WebSocketHandler webSocketHandler) {
        this.webSocketService = webSocketHandler;
    }

    @Override
    public List<SesionResponseDto> findAll(Long peliculaId) {
        if (peliculaId == null) {
            log.info("Buscando todas las sesiones");
            return sesionMapper.toResponseDtoList(sesionesRepository.findAll());
        }
        log.info("Buscando sesiones por película: {}", peliculaId);
        return sesionMapper.toResponseDtoList(sesionesRepository.findByPeliculaIdPelicula(peliculaId));
    }

    @Cacheable(key = "#id")
    @Override
    public SesionResponseDto findById(Long id) {
        log.info("Buscando sesión por id {}", id);
        return sesionMapper.toSesionResponseDto(sesionesRepository.findById(id)
            .orElseThrow(() -> new SesionNotFoundException(id)));
    }

    @CachePut(key = "#result.idSesion")
    @Override
    public SesionResponseDto save(SesionCreateDto sesionCreateDto) {
        log.info("Guardando sesión: {}", sesionCreateDto);
        Pelicula pelicula = peliculasRepository.findById(sesionCreateDto.getPeliculaId())
            .orElseThrow(() -> new PeliculaNotFoundException(sesionCreateDto.getPeliculaId()));
        Sesion sesion = sesionMapper.toSesion(sesionCreateDto);
        sesion.setPelicula(pelicula);
        Sesion sesionSaved = sesionesRepository.save(sesion);
        onChange(Notificacion.Tipo.CREATE, sesionSaved);
        return sesionMapper.toSesionResponseDto(sesionSaved);
    }

    @CachePut(key = "#result.idSesion")
    @Override
    public SesionResponseDto update(Long id, SesionUpdateDto sesionUpdateDto) {
        log.info("Actualizando sesión por id: {}", id);
        var sesionActual = sesionesRepository.findById(id).orElseThrow(() -> new SesionNotFoundException(id));
        if (sesionUpdateDto.getPeliculaId() != null) {
            Pelicula pelicula = peliculasRepository.findById(sesionUpdateDto.getPeliculaId())
                .orElseThrow(() -> new PeliculaNotFoundException(sesionUpdateDto.getPeliculaId()));
            sesionActual.setPelicula(pelicula);
        }
        Sesion sesionUpdated = sesionesRepository.save(
                sesionMapper.toSesion(sesionUpdateDto, sesionActual));
        onChange(Notificacion.Tipo.UPDATE, sesionUpdated);
        return sesionMapper.toSesionResponseDto(sesionUpdated);
    }

    @Transactional
    @CacheEvict(key = "#id")
    @Override
    public void deleteById(Long id) {
        log.debug("Borrando sesión por id: {}", id);
        Sesion sesionDeleted = sesionesRepository.findById(id).orElseThrow(() -> new SesionNotFoundException(id));
        // Inicializar la relación lazy antes de capturar los datos
        if (sesionDeleted.getPelicula() != null && !Hibernate.isInitialized(sesionDeleted.getPelicula())) {
            Hibernate.initialize(sesionDeleted.getPelicula());
        }
        // Capturar datos para la notificación antes de borrar (mientras la sesión de Hibernate está activa)
        SesionNotificationResponse notificationData = sesionNotificationMapper.toSesionNotificationDto(sesionDeleted);
        sesionesRepository.deleteById(id);
        onChange(Notificacion.Tipo.DELETE, notificationData);
    }

    @Transactional
    @Override
    public SesionResponseDto asignarUsuario(Long sesionId, Long usuarioId) {
        log.info("Asignando usuario {} a sesión {}", usuarioId, sesionId);
        Sesion sesion = sesionesRepository.findById(sesionId)
            .orElseThrow(() -> new SesionNotFoundException(sesionId));
        Usuario usuario = usuariosRepository.findById(usuarioId)
            .orElseThrow(() -> new UsuarioNotFoundException(usuarioId));
        sesion.getUsuarios().add(usuario);
        Sesion sesionUpdated = sesionesRepository.save(sesion);
        onChange(Notificacion.Tipo.UPDATE, sesionUpdated);
        return sesionMapper.toSesionResponseDto(sesionUpdated);
    }

    void onChange(Notificacion.Tipo tipo, Sesion data) {
        onChange(tipo, sesionNotificationMapper.toSesionNotificationDto(data));
    }

    void onChange(Notificacion.Tipo tipo, SesionNotificationResponse data) {
        log.debug("Servicio de sesiones onChange con tipo: {} y datos: {}", tipo, data);

        if (webSocketService == null) {
            log.warn("No se ha podido enviar la notificación a los clientes ws, no se ha encontrado el servicio");
            webSocketService = this.webSocketConfig.webSocketCineHandler();
        }

        try {
            Notificacion<SesionNotificationResponse> notificacion = new Notificacion<>(
                    "SESIONES",
                    tipo,
                    data,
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
            senderThread.setName("WebSocketSesion-" + data.idSesion());
            senderThread.setDaemon(true);
            senderThread.start();
            log.info("Hilo de websocket iniciado: {}", data.idSesion());
        } catch (JsonProcessingException e) {
            log.error("Error al convertir la notificación a JSON", e);
        }
    }
}


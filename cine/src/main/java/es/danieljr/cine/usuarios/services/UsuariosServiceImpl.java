package es.danieljr.cine.usuarios.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.danieljr.cine.config.websokets.WebSocketConfig;
import es.danieljr.cine.config.websokets.WebSocketHandler;
import es.danieljr.cine.usuarios.dto.UsuarioCreateDto;
import es.danieljr.cine.usuarios.dto.UsuarioResponseDto;
import es.danieljr.cine.usuarios.dto.UsuarioUpdateDto;
import es.danieljr.cine.usuarios.exceptions.UsuarioNotFoundException;
import es.danieljr.cine.usuarios.mappers.UsuarioMapper;
import es.danieljr.cine.usuarios.models.Usuario;
import es.danieljr.cine.usuarios.repositories.UsuariosRepository;
import es.danieljr.cine.websockets.notifications.dto.UsuarioNotificationResponse;
import es.danieljr.cine.websockets.notifications.mappers.UsuarioNotificationMapper;
import es.danieljr.cine.websockets.notifications.models.Notificacion;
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

@CacheConfig(cacheNames = {"usuarios"})
@Slf4j
@RequiredArgsConstructor
@Service
public class UsuariosServiceImpl implements UsuariosService, InitializingBean {
    private final UsuariosRepository usuariosRepository;
    private final UsuarioMapper usuarioMapper;
    private final WebSocketConfig webSocketConfig;
    private final ObjectMapper objectMapper;
    private final UsuarioNotificationMapper usuarioNotificationMapper;
    private WebSocketHandler webSocketService;

    public void afterPropertiesSet() {
        this.webSocketService = this.webSocketConfig.webSocketCineHandler();
    }

    public void setWebSocketService(WebSocketHandler webSocketHandler) {
        this.webSocketService = webSocketHandler;
    }

    @Override
    public List<UsuarioResponseDto> findAll(String nombre, String apellido) {
        if ((nombre == null || nombre.isEmpty()) && (apellido == null || apellido.isEmpty())) {
            log.info("Buscando todos los usuarios");
            return usuarioMapper.toResponseDtoList(usuariosRepository.findAll());
        }
        if ((nombre != null && !nombre.isEmpty()) && (apellido == null || apellido.isEmpty())) {
            log.info("Buscando usuarios por nombre: {}", nombre);
            return usuarioMapper.toResponseDtoList(usuariosRepository.findByNombre(nombre));
        }
        if (nombre == null || nombre.isEmpty()) {
            log.info("Buscando usuarios por apellido: {}", apellido);
            return usuarioMapper.toResponseDtoList(usuariosRepository.findByApellido(apellido));
        }
        log.info("Buscando usuarios por nombre: {} y apellido: {}", nombre, apellido);
        return usuarioMapper.toResponseDtoList(
            usuariosRepository.findByNombreAndApellido(nombre, apellido));
    }

    @Cacheable(key = "#id")
    @Override
    public UsuarioResponseDto findById(Long id) {
        log.info("Buscando usuario por id {}", id);
        return usuarioMapper.toUsuarioResponseDto(usuariosRepository.findById(id)
            .orElseThrow(() -> new UsuarioNotFoundException(id)));
    }

    @CachePut(key = "#result.idUsuario")
    @Override
    public UsuarioResponseDto save(UsuarioCreateDto usuarioCreateDto) {
        log.info("Guardando usuario: {}", usuarioCreateDto);
        if (usuariosRepository.findByCorreo(usuarioCreateDto.getCorreo()).isPresent()) {
            throw new RuntimeException("El correo ya está registrado");
        }
        Usuario usuarioSaved = usuariosRepository.save(
              usuarioMapper.toUsuario(usuarioCreateDto));
        onChange(Notificacion.Tipo.CREATE, usuarioSaved);
        return usuarioMapper.toUsuarioResponseDto(usuarioSaved);
    }

    @CachePut(key = "#result.idUsuario")
    @Override
    public UsuarioResponseDto update(Long id, UsuarioUpdateDto usuarioUpdateDto) {
        log.info("Actualizando usuario por id: {}", id);
        var usuarioActual = usuariosRepository.findById(id).orElseThrow(() -> new UsuarioNotFoundException(id));
        Usuario usuarioUpdated = usuariosRepository.save(
                usuarioMapper.toUsuario(usuarioUpdateDto, usuarioActual));
        onChange(Notificacion.Tipo.UPDATE, usuarioUpdated);
        return usuarioMapper.toUsuarioResponseDto(usuarioUpdated);
    }

    @Transactional
    @CacheEvict(key = "#id")
    @Override
    public void deleteById(Long id) {
        log.debug("Borrando usuario por id: {}", id);
        Usuario usuarioDeleted = usuariosRepository.findById(id).orElseThrow(() -> new UsuarioNotFoundException(id));
        // Quitar relaciones ManyToMany antes de borrar (necesario porque no tienen cascade)
        usuariosRepository.deleteSesionesUsuariosByUsuarioId(id);
        usuariosRepository.deleteById(id);
        onChange(Notificacion.Tipo.DELETE, usuarioDeleted);
    }

    void onChange(Notificacion.Tipo tipo, Usuario data) {
        log.debug("Servicio de usuarios onChange con tipo: {} y datos: {}", tipo, data);

        if (webSocketService == null) {
            log.warn("No se ha podido enviar la notificación a los clientes ws, no se ha encontrado el servicio");
            webSocketService = this.webSocketConfig.webSocketCineHandler();
        }

        try {
            Notificacion<UsuarioNotificationResponse> notificacion = new Notificacion<>(
                    "USUARIOS",
                    tipo,
                    usuarioNotificationMapper.toUsuarioNotificationDto(data),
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
            senderThread.setName("WebSocketUsuario-" + data.getIdUsuario());
            senderThread.setDaemon(true);
            senderThread.start();
            log.info("Hilo de websocket iniciado: {}", data.getIdUsuario());
        } catch (JsonProcessingException e) {
            log.error("Error al convertir la notificación a JSON", e);
        }
    }
}


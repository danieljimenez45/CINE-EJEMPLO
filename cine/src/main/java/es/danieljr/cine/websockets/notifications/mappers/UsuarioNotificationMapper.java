package es.danieljr.cine.websockets.notifications.mappers;

import es.danieljr.cine.usuarios.models.Usuario;
import es.danieljr.cine.websockets.notifications.dto.UsuarioNotificationResponse;
import org.springframework.stereotype.Component;

@Component
public class UsuarioNotificationMapper {
    public UsuarioNotificationResponse toUsuarioNotificationDto(Usuario usuario) {
        return new UsuarioNotificationResponse(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getFechaNacimiento(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getCreatedAt() != null ? usuario.getCreatedAt().toString() : null,
                usuario.getUpdatedAt() != null ? usuario.getUpdatedAt().toString() : null
        );
    }
}



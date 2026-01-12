package es.danieljr.cine.websockets.notifications.dto;

import java.time.LocalDate;

public record UsuarioNotificationResponse(
        Long idUsuario,
        String nombre,
        String apellido,
        LocalDate fechaNacimiento,
        String correo,
        String telefono,
        String createdAt,
        String updatedAt
) {
}



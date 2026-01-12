package es.danieljr.cine.websockets.notifications.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record SesionNotificationResponse(
        Long idSesion,
        LocalDate fecha,
        LocalTime hora,
        Long peliculaId,
        String peliculaTitulo,
        String createdAt,
        String updatedAt
) {
}



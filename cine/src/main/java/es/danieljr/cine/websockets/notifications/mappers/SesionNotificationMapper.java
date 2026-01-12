package es.danieljr.cine.websockets.notifications.mappers;

import es.danieljr.cine.sesiones.models.Sesion;
import es.danieljr.cine.websockets.notifications.dto.SesionNotificationResponse;
import org.springframework.stereotype.Component;

@Component
public class SesionNotificationMapper {
    public SesionNotificationResponse toSesionNotificationDto(Sesion sesion) {
        return new SesionNotificationResponse(
                sesion.getIdSesion(),
                sesion.getFecha(),
                sesion.getHora(),
                sesion.getPelicula() != null ? sesion.getPelicula().getIdPelicula() : null,
                sesion.getPelicula() != null ? sesion.getPelicula().getTitulo() : null,
                sesion.getCreatedAt() != null ? sesion.getCreatedAt().toString() : null,
                sesion.getUpdatedAt() != null ? sesion.getUpdatedAt().toString() : null
        );
    }
}



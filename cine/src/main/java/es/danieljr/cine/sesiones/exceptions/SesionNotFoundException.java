package es.danieljr.cine.sesiones.exceptions;

public class SesionNotFoundException extends RuntimeException {
    public SesionNotFoundException(Long id) {
        super("Sesión no encontrada con id: " + id);
    }
}



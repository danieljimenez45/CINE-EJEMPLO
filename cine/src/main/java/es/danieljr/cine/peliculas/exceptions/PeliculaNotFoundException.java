package es.danieljr.cine.peliculas.exceptions;

public class PeliculaNotFoundException extends RuntimeException {
    public PeliculaNotFoundException(Long id) {
        super("Película no encontrada con id: " + id);
    }
}



package es.danieljr.cine.entradas.exceptions;

public class EntradaNotFoundException extends RuntimeException {
    public EntradaNotFoundException(Long id) {
        super("Entrada no encontrada con id: " + id);
    }
}



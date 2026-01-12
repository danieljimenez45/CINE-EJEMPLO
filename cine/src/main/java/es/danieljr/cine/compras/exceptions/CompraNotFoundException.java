package es.danieljr.cine.compras.exceptions;

public class CompraNotFoundException extends RuntimeException {
    public CompraNotFoundException(Long id) {
        super("Compra no encontrada con id: " + id);
    }
}



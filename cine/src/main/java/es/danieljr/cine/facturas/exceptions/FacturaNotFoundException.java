package es.danieljr.cine.facturas.exceptions;

public class FacturaNotFoundException extends RuntimeException {
    public FacturaNotFoundException(Long id) {
        super("Factura no encontrada con id: " + id);
    }
}



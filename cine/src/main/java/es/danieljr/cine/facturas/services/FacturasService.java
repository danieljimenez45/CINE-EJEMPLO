package es.danieljr.cine.facturas.services;

import es.danieljr.cine.facturas.dto.FacturaResponseDto;

public interface FacturasService {
    FacturaResponseDto findById(Long id);
}



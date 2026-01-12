package es.danieljr.cine.facturas.mappers;

import es.danieljr.cine.facturas.dto.FacturaResponseDto;
import es.danieljr.cine.facturas.models.Factura;
import org.springframework.stereotype.Component;

@Component
public class FacturaMapper {

    public FacturaResponseDto toFacturaResponseDto(Factura factura) {
        return FacturaResponseDto.builder()
                .idFactura(factura.getIdFactura())
                .fecha(factura.getFecha())
                .total(factura.getTotal())
                .entradaId(factura.getEntrada() != null ? factura.getEntrada().getIdEntrada() : null)
                .createdAt(factura.getCreatedAt())
                .updatedAt(factura.getUpdatedAt())
                .build();
    }
}



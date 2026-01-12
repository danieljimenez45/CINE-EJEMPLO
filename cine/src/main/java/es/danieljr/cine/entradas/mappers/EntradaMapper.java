package es.danieljr.cine.entradas.mappers;

import es.danieljr.cine.entradas.dto.EntradaCreateDto;
import es.danieljr.cine.entradas.dto.EntradaResponseDto;
import es.danieljr.cine.entradas.models.Entrada;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class EntradaMapper {

    public Entrada toEntrada(EntradaCreateDto entradaCreateDto) {
        LocalDateTime now = LocalDateTime.now();
        return Entrada.builder()
                .idEntrada(null)
                .fecha(entradaCreateDto.getFecha())
                .precio(entradaCreateDto.getPrecio())
                .metodoPago(entradaCreateDto.getMetodoPago())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public EntradaResponseDto toEntradaResponseDto(Entrada entrada) {
        return EntradaResponseDto.builder()
                .idEntrada(entrada.getIdEntrada())
                .fecha(entrada.getFecha())
                .precio(entrada.getPrecio())
                .metodoPago(entrada.getMetodoPago())
                .compraId(entrada.getCompra() != null ? entrada.getCompra().getIdCompra() : null)
                .facturaId(Hibernate.isInitialized(entrada.getFactura()) && entrada.getFactura() != null ? entrada.getFactura().getIdFactura() : null)
                .createdAt(entrada.getCreatedAt())
                .updatedAt(entrada.getUpdatedAt())
                .build();
    }

    public List<EntradaResponseDto> toResponseDtoList(List<Entrada> entradas) {
        return entradas.stream()
                .map(this::toEntradaResponseDto)
                .toList();
    }
}


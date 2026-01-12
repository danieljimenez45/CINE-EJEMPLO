package es.danieljr.cine.compras.mappers;

import es.danieljr.cine.compras.dto.CompraResponseDto;
import es.danieljr.cine.compras.models.Compra;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CompraMapper {

    public CompraResponseDto toCompraResponseDto(Compra compra) {
        return CompraResponseDto.builder()
                .idCompra(compra.getIdCompra())
                .usuarioId(compra.getUsuario().getIdUsuario())
                .usuarioNombre(compra.getUsuario().getNombre() + " " + compra.getUsuario().getApellido())
                .entradaIds(Hibernate.isInitialized(compra.getEntradas()) && compra.getEntradas() != null && !compra.getEntradas().isEmpty() ?
                    compra.getEntradas().stream()
                        .map(e -> e.getIdEntrada())
                        .collect(Collectors.toSet()) : null)
                .createdAt(compra.getCreatedAt())
                .updatedAt(compra.getUpdatedAt())
                .build();
    }

    public List<CompraResponseDto> toResponseDtoList(List<Compra> compras) {
        return compras.stream()
                .map(this::toCompraResponseDto)
                .toList();
    }
}


package es.danieljr.cine.sesiones.mappers;

import es.danieljr.cine.sesiones.dto.SesionCreateDto;
import es.danieljr.cine.sesiones.dto.SesionResponseDto;
import es.danieljr.cine.sesiones.dto.SesionUpdateDto;
import es.danieljr.cine.sesiones.models.Sesion;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Component
public class SesionMapper {

    public Sesion toSesion(SesionCreateDto sesionCreateDto) {
        LocalDateTime now = LocalDateTime.now();
        return Sesion.builder()
                .idSesion(null)
                .fecha(sesionCreateDto.getFecha())
                .hora(sesionCreateDto.getHora())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public Sesion toSesion(SesionUpdateDto sesionUpdateDto, Sesion sesion) {
        return Sesion.builder()
                .idSesion(sesion.getIdSesion())
                .fecha(sesionUpdateDto.getFecha() != null ? sesionUpdateDto.getFecha() : sesion.getFecha())
                .hora(sesionUpdateDto.getHora() != null ? sesionUpdateDto.getHora() : sesion.getHora())
                .pelicula(sesion.getPelicula())
                .usuarios(sesion.getUsuarios())
                .createdAt(sesion.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public SesionResponseDto toSesionResponseDto(Sesion sesion) {
        return SesionResponseDto.builder()
                .idSesion(sesion.getIdSesion())
                .fecha(sesion.getFecha())
                .hora(sesion.getHora())
                .peliculaId(sesion.getPelicula() != null ? sesion.getPelicula().getIdPelicula() : null)
                .peliculaTitulo(sesion.getPelicula() != null ? sesion.getPelicula().getTitulo() : null)
                .usuarioIds(Hibernate.isInitialized(sesion.getUsuarios()) && sesion.getUsuarios() != null ? 
                    sesion.getUsuarios().stream().map(u -> u.getIdUsuario()).collect(java.util.stream.Collectors.toSet()) : 
                    Collections.emptySet())
                .createdAt(sesion.getCreatedAt())
                .updatedAt(sesion.getUpdatedAt())
                .build();
    }

    public List<SesionResponseDto> toResponseDtoList(List<Sesion> sesiones) {
        return sesiones.stream()
                .map(this::toSesionResponseDto)
                .toList();
    }
}


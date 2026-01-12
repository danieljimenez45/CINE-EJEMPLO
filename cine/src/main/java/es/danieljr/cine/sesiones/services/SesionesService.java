package es.danieljr.cine.sesiones.services;

import es.danieljr.cine.sesiones.dto.SesionCreateDto;
import es.danieljr.cine.sesiones.dto.SesionResponseDto;
import es.danieljr.cine.sesiones.dto.SesionUpdateDto;

import java.util.List;

public interface SesionesService {
    List<SesionResponseDto> findAll(Long peliculaId);
    SesionResponseDto findById(Long id);
    SesionResponseDto save(SesionCreateDto sesionCreateDto);
    SesionResponseDto update(Long id, SesionUpdateDto sesionUpdateDto);
    void deleteById(Long id);
    SesionResponseDto asignarUsuario(Long sesionId, Long usuarioId);
}



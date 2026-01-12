package es.danieljr.cine.peliculas.services;

import es.danieljr.cine.peliculas.dto.PeliculaCreateDto;
import es.danieljr.cine.peliculas.dto.PeliculaResponseDto;
import es.danieljr.cine.peliculas.dto.PeliculaUpdateDto;

import java.util.List;

public interface PeliculasService {
    List<PeliculaResponseDto> findAll(String titulo, String genero);
    PeliculaResponseDto findById(Long id);
    PeliculaResponseDto save(PeliculaCreateDto peliculaCreateDto);
    PeliculaResponseDto update(Long id, PeliculaUpdateDto peliculaUpdateDto);
    void deleteById(Long id);
    PeliculaResponseDto findByIdWithSesiones(Long id);
}



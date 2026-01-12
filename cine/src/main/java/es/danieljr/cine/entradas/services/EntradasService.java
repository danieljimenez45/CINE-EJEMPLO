package es.danieljr.cine.entradas.services;

import es.danieljr.cine.entradas.dto.EntradaCreateDto;
import es.danieljr.cine.entradas.dto.EntradaResponseDto;

import java.util.List;

public interface EntradasService {
    List<EntradaResponseDto> findAll(Long compraId);
    EntradaResponseDto findById(Long id);
    EntradaResponseDto save(EntradaCreateDto entradaCreateDto);
    void deleteById(Long id);
}



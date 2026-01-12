package es.danieljr.cine.compras.services;

import es.danieljr.cine.compras.dto.CompraCreateDto;
import es.danieljr.cine.compras.dto.CompraResponseDto;

import java.util.List;

public interface ComprasService {
    List<CompraResponseDto> findAll(Long usuarioId);
    CompraResponseDto findById(Long id);
    CompraResponseDto save(CompraCreateDto compraCreateDto);
    void deleteById(Long id);
}



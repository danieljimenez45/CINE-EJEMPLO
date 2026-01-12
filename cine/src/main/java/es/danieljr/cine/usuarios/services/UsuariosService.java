package es.danieljr.cine.usuarios.services;

import es.danieljr.cine.usuarios.dto.UsuarioCreateDto;
import es.danieljr.cine.usuarios.dto.UsuarioResponseDto;
import es.danieljr.cine.usuarios.dto.UsuarioUpdateDto;

import java.util.List;

public interface UsuariosService {
    List<UsuarioResponseDto> findAll(String nombre, String apellido);
    UsuarioResponseDto findById(Long id);
    UsuarioResponseDto save(UsuarioCreateDto usuarioCreateDto);
    UsuarioResponseDto update(Long id, UsuarioUpdateDto usuarioUpdateDto);
    void deleteById(Long id);
}



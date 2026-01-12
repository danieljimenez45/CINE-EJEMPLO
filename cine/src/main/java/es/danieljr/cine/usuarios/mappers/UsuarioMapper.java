package es.danieljr.cine.usuarios.mappers;

import es.danieljr.cine.usuarios.dto.UsuarioCreateDto;
import es.danieljr.cine.usuarios.dto.UsuarioResponseDto;
import es.danieljr.cine.usuarios.dto.UsuarioUpdateDto;
import es.danieljr.cine.usuarios.models.Usuario;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class UsuarioMapper {
    public Usuario toUsuario(UsuarioCreateDto usuarioCreateDto) {
        LocalDateTime now = LocalDateTime.now();
        return Usuario.builder()
                .idUsuario(null)
                .nombre(usuarioCreateDto.getNombre())
                .apellido(usuarioCreateDto.getApellido())
                .fechaNacimiento(usuarioCreateDto.getFechaNacimiento())
                .correo(usuarioCreateDto.getCorreo())
                .telefono(usuarioCreateDto.getTelefono())
                .contraseña(usuarioCreateDto.getContraseña())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public Usuario toUsuario(UsuarioUpdateDto usuarioUpdateDto, Usuario usuario) {
        return Usuario.builder()
                .idUsuario(usuario.getIdUsuario())
                .nombre(usuarioUpdateDto.getNombre() != null ? usuarioUpdateDto.getNombre() : usuario.getNombre())
                .apellido(usuarioUpdateDto.getApellido() != null ? usuarioUpdateDto.getApellido() : usuario.getApellido())
                .fechaNacimiento(usuarioUpdateDto.getFechaNacimiento() != null ? usuarioUpdateDto.getFechaNacimiento() : usuario.getFechaNacimiento())
                .correo(usuarioUpdateDto.getCorreo() != null ? usuarioUpdateDto.getCorreo() : usuario.getCorreo())
                .telefono(usuarioUpdateDto.getTelefono() != null ? usuarioUpdateDto.getTelefono() : usuario.getTelefono())
                .contraseña(usuarioUpdateDto.getContraseña() != null ? usuarioUpdateDto.getContraseña() : usuario.getContraseña())
                .createdAt(usuario.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .compras(usuario.getCompras())
                .sesiones(usuario.getSesiones())
                .build();
    }

    public UsuarioResponseDto toUsuarioResponseDto(Usuario usuario) {
        return UsuarioResponseDto.builder()
                .idUsuario(usuario.getIdUsuario())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .fechaNacimiento(usuario.getFechaNacimiento())
                .correo(usuario.getCorreo())
                .telefono(usuario.getTelefono())
                .createdAt(usuario.getCreatedAt())
                .updatedAt(usuario.getUpdatedAt())
                .build();
    }

    public List<UsuarioResponseDto> toResponseDtoList(List<Usuario> usuarios) {
        return usuarios.stream()
                .map(this::toUsuarioResponseDto)
                .toList();
    }
}


package es.danieljr.cine.usuarios.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@Data
public class UsuarioResponseDto {
    private Long idUsuario;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private String correo;
    private String telefono;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



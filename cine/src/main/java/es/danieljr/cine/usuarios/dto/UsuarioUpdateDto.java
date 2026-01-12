package es.danieljr.cine.usuarios.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Builder
@Data
public class UsuarioUpdateDto {
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    private final String nombre;

    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    private final String apellido;

    @Past(message = "La fecha de nacimiento debe ser en el pasado")
    private final LocalDate fechaNacimiento;

    @Email(message = "El formato del correo no es válido")
    @Size(max = 255, message = "El correo no puede exceder los 255 caracteres")
    private final String correo;

    @Size(max = 20, message = "El teléfono no puede exceder los 20 caracteres")
    private final String telefono;

    @Size(min = 6, max = 255, message = "La contraseña debe tener entre 6 y 255 caracteres")
    private final String contraseña;
}



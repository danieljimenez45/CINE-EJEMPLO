package es.danieljr.cine.usuarios.controllers;

import es.danieljr.cine.usuarios.dto.UsuarioCreateDto;
import es.danieljr.cine.usuarios.dto.UsuarioResponseDto;
import es.danieljr.cine.usuarios.dto.UsuarioUpdateDto;
import es.danieljr.cine.usuarios.exceptions.UsuarioNotFoundException;
import es.danieljr.cine.usuarios.services.UsuariosService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador de usuarios del tipo RestController
 * Fijamos la ruta de acceso a este controlador
 * Usamos el servicio de usuarios y lo inyectamos en el constructor con @RequiredArgsConstructor
 *
 * @RequiredArgsConstructor es una anotación Lombok que nos permite inyectar dependencias basadas
 * en las anotaciones @Controller, @Service, @Component, etc.
 * y que se encuentren en nuestro contenedor de Spring
 * con solo declarar las dependencias como final ya que el constructor lo genera Lombok
 */
@Slf4j
@RequiredArgsConstructor
@RestController // Es un controlador Rest
@RequestMapping("api/${api.version}/usuarios") // Es la ruta del controlador
public class UsuariosRestController {
    // Servicio de usuarios
    private final UsuariosService usuariosService;

    /**
     * Obtiene todos los usuarios
     *
     * @param nombre    Nombre del usuario
     * @param apellido  Apellido del usuario
     * @return Lista de usuarios
     */
    @GetMapping()
    public ResponseEntity<List<UsuarioResponseDto>> getAll(@RequestParam(required = false) String nombre,
                                                            @RequestParam(required = false) String apellido) {
        log.info("Buscando usuarios por nombre={}, apellido={}", nombre, apellido);
        return ResponseEntity.ok(usuariosService.findAll(nombre, apellido));
    }

    /**
     * Obtiene un usuario por su id
     *
     * @param id del usuario, se pasa como parámetro de la URL /{id}
     * @return UsuarioResponseDto si existe
     * @throws UsuarioNotFoundException si no existe el usuario (404)
     */
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> getById(@PathVariable Long id) {
        log.info("Buscando usuario por id={}", id);
        return ResponseEntity.ok(usuariosService.findById(id));
    }

    /**
     * Crear un usuario
     *
     * @param usuarioCreateDto a crear
     * @return UsuarioResponseDto creado
     */
    @PostMapping()
    public ResponseEntity<UsuarioResponseDto> create(@Valid @RequestBody UsuarioCreateDto usuarioCreateDto) {
        log.info("Creando usuario : {}", usuarioCreateDto);
        var saved = usuariosService.save(usuarioCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Actualiza un usuario
     *
     * @param id      del usuario a actualizar
     * @param usuarioUpdateDto con los datos a actualizar
     * @return UsuarioResponseDto actualizado
     * @throws UsuarioNotFoundException si no existe el usuario (404)
     */
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> update(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateDto usuarioUpdateDto) {
        log.info("Actualizando usuario id={} con usuario={}", id, usuarioUpdateDto);
        return ResponseEntity.ok(usuariosService.update(id, usuarioUpdateDto));
    }

    /**
     * Actualiza parcialmente un usuario
     *
     * @param id      del usuario a actualizar
     * @param usuarioUpdateDto con los datos a actualizar
     * @return Usuario actualizado
     * @throws UsuarioNotFoundException si no existe el usuario (404)
     */
    @PatchMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> updatePartial(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateDto usuarioUpdateDto) {
        log.info("Actualizando parcialmente usuario con id={} con usuario={}", id, usuarioUpdateDto);
        return ResponseEntity.ok(usuariosService.update(id, usuarioUpdateDto));
    }

    /**
     * Borra un usuario por su id
     *
     * @param id del usuario a borrar
     * @return ResponseEntity con status 204 No Content si se ha conseguido borrar
     * @throws UsuarioNotFoundException si no existe el usuario (404)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Borrando usuario por id: {}", id);
        usuariosService.deleteById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Manejador de excepciones de Validación: 400 Bad Request
     *
     * @param ex excepción
     * @return Mapa de errores de validación con el campo y el mensaje
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        BindingResult result = ex.getBindingResult();
        problemDetail.setDetail("Falló la validación para el objeto='" + result.getObjectName()
                + "'. " + "Núm. errores: " + result.getErrorCount());

        Map<String, String> errores = new HashMap<>();
        result.getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errores.put(fieldName, errorMessage);
        });

        problemDetail.setProperty("errores", errores);
        return problemDetail;
    }
}


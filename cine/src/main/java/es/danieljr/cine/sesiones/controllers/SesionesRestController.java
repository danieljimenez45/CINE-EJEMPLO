package es.danieljr.cine.sesiones.controllers;

import es.danieljr.cine.sesiones.dto.SesionCreateDto;
import es.danieljr.cine.sesiones.dto.SesionResponseDto;
import es.danieljr.cine.sesiones.dto.SesionUpdateDto;
import es.danieljr.cine.sesiones.exceptions.SesionNotFoundException;
import es.danieljr.cine.sesiones.services.SesionesService;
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

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("api/${api.version}/sesiones")
public class SesionesRestController {
    private final SesionesService sesionesService;

    @GetMapping()
    public ResponseEntity<List<SesionResponseDto>> getAll(@RequestParam(required = false) Long peliculaId) {
        log.info("Buscando sesiones por peliculaId={}", peliculaId);
        return ResponseEntity.ok(sesionesService.findAll(peliculaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SesionResponseDto> getById(@PathVariable Long id) {
        log.info("Buscando sesión por id={}", id);
        return ResponseEntity.ok(sesionesService.findById(id));
    }

    @PostMapping()
    public ResponseEntity<SesionResponseDto> create(@Valid @RequestBody SesionCreateDto sesionCreateDto) {
        log.info("Creando sesión : {}", sesionCreateDto);
        var saved = sesionesService.save(sesionCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SesionResponseDto> update(@PathVariable Long id, @Valid @RequestBody SesionUpdateDto sesionUpdateDto) {
        log.info("Actualizando sesión id={} con sesión={}", id, sesionUpdateDto);
        return ResponseEntity.ok(sesionesService.update(id, sesionUpdateDto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SesionResponseDto> updatePartial(@PathVariable Long id, @Valid @RequestBody SesionUpdateDto sesionUpdateDto) {
        log.info("Actualizando parcialmente sesión con id={} con sesión={}", id, sesionUpdateDto);
        return ResponseEntity.ok(sesionesService.update(id, sesionUpdateDto));
    }

    @PostMapping("/{sesionId}/usuarios/{usuarioId}")
    public ResponseEntity<SesionResponseDto> asignarUsuario(@PathVariable Long sesionId, @PathVariable Long usuarioId) {
        log.info("Asignando usuario {} a sesión {}", usuarioId, sesionId);
        return ResponseEntity.ok(sesionesService.asignarUsuario(sesionId, usuarioId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Borrando sesión por id: {}", id);
        sesionesService.deleteById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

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



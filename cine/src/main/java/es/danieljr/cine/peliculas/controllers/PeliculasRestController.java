package es.danieljr.cine.peliculas.controllers;

import es.danieljr.cine.peliculas.dto.PeliculaCreateDto;
import es.danieljr.cine.peliculas.dto.PeliculaResponseDto;
import es.danieljr.cine.peliculas.dto.PeliculaUpdateDto;
import es.danieljr.cine.peliculas.exceptions.PeliculaNotFoundException;
import es.danieljr.cine.peliculas.services.PeliculasService;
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
@RequestMapping("api/${api.version}/peliculas")
public class PeliculasRestController {
    private final PeliculasService peliculasService;

    @GetMapping()
    public ResponseEntity<List<PeliculaResponseDto>> getAll(@RequestParam(required = false) String titulo,
                                                            @RequestParam(required = false) String genero) {
        log.info("Buscando películas por título={}, género={}", titulo, genero);
        return ResponseEntity.ok(peliculasService.findAll(titulo, genero));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PeliculaResponseDto> getById(@PathVariable Long id) {
        log.info("Buscando película por id={}", id);
        return ResponseEntity.ok(peliculasService.findById(id));
    }

    @GetMapping("/{id}/sesiones")
    public ResponseEntity<PeliculaResponseDto> getByIdWithSesiones(@PathVariable Long id) {
        log.info("Buscando película con sesiones por id={}", id);
        return ResponseEntity.ok(peliculasService.findByIdWithSesiones(id));
    }

    @PostMapping()
    public ResponseEntity<PeliculaResponseDto> create(@Valid @RequestBody PeliculaCreateDto peliculaCreateDto) {
        log.info("Creando película : {}", peliculaCreateDto);
        var saved = peliculasService.save(peliculaCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PeliculaResponseDto> update(@PathVariable Long id, @Valid @RequestBody PeliculaUpdateDto peliculaUpdateDto) {
        log.info("Actualizando película id={} con película={}", id, peliculaUpdateDto);
        return ResponseEntity.ok(peliculasService.update(id, peliculaUpdateDto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PeliculaResponseDto> updatePartial(@PathVariable Long id, @Valid @RequestBody PeliculaUpdateDto peliculaUpdateDto) {
        log.info("Actualizando parcialmente película con id={} con película={}", id, peliculaUpdateDto);
        return ResponseEntity.ok(peliculasService.update(id, peliculaUpdateDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Borrando película por id: {}", id);
        peliculasService.deleteById(id);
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



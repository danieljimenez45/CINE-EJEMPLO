package es.danieljr.cine.entradas.controllers;

import es.danieljr.cine.entradas.dto.EntradaCreateDto;
import es.danieljr.cine.entradas.dto.EntradaResponseDto;
import es.danieljr.cine.entradas.exceptions.EntradaNotFoundException;
import es.danieljr.cine.entradas.services.EntradasService;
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
@RequestMapping("api/${api.version}/entradas")
public class EntradasRestController {
    private final EntradasService entradasService;

    @GetMapping()
    public ResponseEntity<List<EntradaResponseDto>> getAll(@RequestParam(required = false) Long compraId) {
        log.info("Buscando entradas por compraId={}", compraId);
        return ResponseEntity.ok(entradasService.findAll(compraId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntradaResponseDto> getById(@PathVariable Long id) {
        log.info("Buscando entrada por id={}", id);
        return ResponseEntity.ok(entradasService.findById(id));
    }

    @PostMapping()
    public ResponseEntity<EntradaResponseDto> create(@Valid @RequestBody EntradaCreateDto entradaCreateDto) {
        log.info("Creando entrada : {}", entradaCreateDto);
        var saved = entradasService.save(entradaCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Borrando entrada por id: {}", id);
        entradasService.deleteById(id);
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



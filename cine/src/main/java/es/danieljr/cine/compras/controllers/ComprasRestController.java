package es.danieljr.cine.compras.controllers;

import es.danieljr.cine.compras.dto.CompraCreateDto;
import es.danieljr.cine.compras.dto.CompraResponseDto;
import es.danieljr.cine.compras.exceptions.CompraNotFoundException;
import es.danieljr.cine.compras.services.ComprasService;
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
@RequestMapping("api/${api.version}/compras")
public class ComprasRestController {
    private final ComprasService comprasService;

    @GetMapping()
    public ResponseEntity<List<CompraResponseDto>> getAll(@RequestParam(required = false) Long usuarioId) {
        log.info("Buscando compras por usuarioId={}", usuarioId);
        return ResponseEntity.ok(comprasService.findAll(usuarioId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompraResponseDto> getById(@PathVariable Long id) {
        log.info("Buscando compra por id={}", id);
        return ResponseEntity.ok(comprasService.findById(id));
    }

    @PostMapping()
    public ResponseEntity<CompraResponseDto> create(@Valid @RequestBody CompraCreateDto compraCreateDto) {
        log.info("Creando compra : {}", compraCreateDto);
        var saved = comprasService.save(compraCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Borrando compra por id: {}", id);
        comprasService.deleteById(id);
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



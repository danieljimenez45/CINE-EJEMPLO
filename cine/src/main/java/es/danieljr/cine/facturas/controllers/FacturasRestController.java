package es.danieljr.cine.facturas.controllers;

import es.danieljr.cine.facturas.dto.FacturaResponseDto;
import es.danieljr.cine.facturas.exceptions.FacturaNotFoundException;
import es.danieljr.cine.facturas.services.FacturasService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("api/${api.version}/facturas")
public class FacturasRestController {
    private final FacturasService facturasService;

    @GetMapping("/{id}")
    public ResponseEntity<FacturaResponseDto> getById(@PathVariable Long id) {
        log.info("Buscando factura por id={}", id);
        return ResponseEntity.ok(facturasService.findById(id));
    }
}



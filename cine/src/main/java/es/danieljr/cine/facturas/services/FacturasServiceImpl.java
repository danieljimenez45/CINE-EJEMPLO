package es.danieljr.cine.facturas.services;

import es.danieljr.cine.facturas.dto.FacturaResponseDto;
import es.danieljr.cine.facturas.exceptions.FacturaNotFoundException;
import es.danieljr.cine.facturas.mappers.FacturaMapper;
import es.danieljr.cine.facturas.repositories.FacturasRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@CacheConfig(cacheNames = {"facturas"})
@Slf4j
@RequiredArgsConstructor
@Service
public class FacturasServiceImpl implements FacturasService {
    private final FacturasRepository facturasRepository;
    private final FacturaMapper facturaMapper;

    @Cacheable(key = "#id")
    @Override
    public FacturaResponseDto findById(Long id) {
        log.info("Buscando factura por id {}", id);
        return facturaMapper.toFacturaResponseDto(facturasRepository.findById(id)
            .orElseThrow(() -> new FacturaNotFoundException(id)));
    }
}



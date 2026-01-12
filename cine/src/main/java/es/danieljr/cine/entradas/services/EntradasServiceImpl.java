package es.danieljr.cine.entradas.services;

import es.danieljr.cine.compras.exceptions.CompraNotFoundException;
import es.danieljr.cine.compras.models.Compra;
import es.danieljr.cine.compras.repositories.ComprasRepository;
import es.danieljr.cine.entradas.dto.EntradaCreateDto;
import es.danieljr.cine.entradas.dto.EntradaResponseDto;
import es.danieljr.cine.entradas.exceptions.EntradaNotFoundException;
import es.danieljr.cine.entradas.mappers.EntradaMapper;
import es.danieljr.cine.entradas.models.Entrada;
import es.danieljr.cine.entradas.repositories.EntradasRepository;
import es.danieljr.cine.facturas.models.Factura;
import es.danieljr.cine.facturas.repositories.FacturasRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@CacheConfig(cacheNames = {"entradas"})
@Slf4j
@RequiredArgsConstructor
@Service
public class EntradasServiceImpl implements EntradasService {
    private final EntradasRepository entradasRepository;
    private final ComprasRepository comprasRepository;
    private final FacturasRepository facturasRepository;
    private final EntradaMapper entradaMapper;

    @Transactional(readOnly = true)
    @Override
    public List<EntradaResponseDto> findAll(Long compraId) {
        if (compraId == null) {
            log.info("Buscando todas las entradas");
            return entradaMapper.toResponseDtoList(entradasRepository.findAll());
        }
        log.info("Buscando entradas por compra: {}", compraId);
        return entradaMapper.toResponseDtoList(entradasRepository.findByCompraIdCompra(compraId));
    }

    @Transactional(readOnly = true)
    @Cacheable(key = "#id")
    @Override
    public EntradaResponseDto findById(Long id) {
        log.info("Buscando entrada por id {}", id);
        return entradaMapper.toEntradaResponseDto(entradasRepository.findById(id)
            .orElseThrow(() -> new EntradaNotFoundException(id)));
    }

    @CachePut(key = "#result.idEntrada")
    @Transactional
    @Override
    public EntradaResponseDto save(EntradaCreateDto entradaCreateDto) {
        log.info("Guardando entrada: {}", entradaCreateDto);
        Compra compra = comprasRepository.findById(entradaCreateDto.getCompraId())
            .orElseThrow(() -> new CompraNotFoundException(entradaCreateDto.getCompraId()));
        
        Entrada entrada = entradaMapper.toEntrada(entradaCreateDto);
        entrada.setCompra(compra);
        Entrada entradaSaved = entradasRepository.save(entrada);
        
        // Generar factura automáticamente
        LocalDateTime now = LocalDateTime.now();
        Factura factura = Factura.builder()
            .fecha(LocalDate.now())
            .total(entrada.getPrecio())
            .entrada(entradaSaved)
            .createdAt(now)
            .updatedAt(now)
            .build();
        factura = facturasRepository.save(factura);
        entradaSaved.setFactura(factura);
        entradaSaved = entradasRepository.save(entradaSaved);
        
        return entradaMapper.toEntradaResponseDto(entradaSaved);
    }

    @Transactional
    @CacheEvict(key = "#id")
    @Override
    public void deleteById(Long id) {
        log.debug("Borrando entrada por id: {}", id);
        var entradaDeleted = entradasRepository.findById(id).orElseThrow(() -> new EntradaNotFoundException(id));
        // Usar delete(entity) para que Hibernate maneje correctamente las cascadas
        entradasRepository.delete(entradaDeleted);
    }
}


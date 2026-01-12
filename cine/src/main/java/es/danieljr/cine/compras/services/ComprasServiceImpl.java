package es.danieljr.cine.compras.services;

import es.danieljr.cine.compras.dto.CompraCreateDto;
import es.danieljr.cine.compras.dto.CompraResponseDto;
import es.danieljr.cine.compras.exceptions.CompraNotFoundException;
import es.danieljr.cine.compras.mappers.CompraMapper;
import es.danieljr.cine.compras.models.Compra;
import es.danieljr.cine.compras.repositories.ComprasRepository;
import es.danieljr.cine.usuarios.exceptions.UsuarioNotFoundException;
import es.danieljr.cine.usuarios.models.Usuario;
import es.danieljr.cine.usuarios.repositories.UsuariosRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@CacheConfig(cacheNames = {"compras"})
@Slf4j
@RequiredArgsConstructor
@Service
public class ComprasServiceImpl implements ComprasService {
    private final ComprasRepository comprasRepository;
    private final UsuariosRepository usuariosRepository;
    private final CompraMapper compraMapper;

    @Transactional(readOnly = true)
    @Override
    public List<CompraResponseDto> findAll(Long usuarioId) {
        if (usuarioId == null) {
            log.info("Buscando todas las compras");
            return compraMapper.toResponseDtoList(comprasRepository.findAll());
        }
        log.info("Buscando compras por usuario: {}", usuarioId);
        return compraMapper.toResponseDtoList(comprasRepository.findByUsuarioIdUsuario(usuarioId));
    }

    @Transactional(readOnly = true)
    @Cacheable(key = "#id")
    @Override
    public CompraResponseDto findById(Long id) {
        log.info("Buscando compra por id {}", id);
        return compraMapper.toCompraResponseDto(comprasRepository.findById(id)
            .orElseThrow(() -> new CompraNotFoundException(id)));
    }

    @Transactional
    @CachePut(key = "#result.idCompra")
    @Override
    public CompraResponseDto save(CompraCreateDto compraCreateDto) {
        log.info("Guardando compra: {}", compraCreateDto);
        Usuario usuario = usuariosRepository.findById(compraCreateDto.getUsuarioId())
            .orElseThrow(() -> new UsuarioNotFoundException(compraCreateDto.getUsuarioId()));
        LocalDateTime now = LocalDateTime.now();
        Compra compra = Compra.builder()
            .usuario(usuario)
            .createdAt(now)
            .updatedAt(now)
            .build();
        Compra compraSaved = comprasRepository.save(compra);
        return compraMapper.toCompraResponseDto(compraSaved);
    }

    @Transactional
    @CacheEvict(key = "#id")
    @Override
    public void deleteById(Long id) {
        log.debug("Borrando compra por id: {}", id);
        var compraDeleted = comprasRepository.findById(id).orElseThrow(() -> new CompraNotFoundException(id));
        // Usar delete(entity) para que Hibernate maneje correctamente las cascadas
        comprasRepository.delete(compraDeleted);
    }
}


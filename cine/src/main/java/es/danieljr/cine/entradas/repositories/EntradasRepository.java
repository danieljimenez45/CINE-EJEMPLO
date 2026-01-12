package es.danieljr.cine.entradas.repositories;

import es.danieljr.cine.entradas.models.Entrada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntradasRepository extends JpaRepository<Entrada, Long> {
    List<Entrada> findByCompraIdCompra(Long compraId);
}



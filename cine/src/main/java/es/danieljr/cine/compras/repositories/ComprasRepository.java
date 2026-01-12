package es.danieljr.cine.compras.repositories;

import es.danieljr.cine.compras.models.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComprasRepository extends JpaRepository<Compra, Long> {
    List<Compra> findByUsuarioIdUsuario(Long usuarioId);
}



package es.danieljr.cine.sesiones.repositories;

import es.danieljr.cine.sesiones.models.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SesionesRepository extends JpaRepository<Sesion, Long> {
    List<Sesion> findByPeliculaIdPelicula(Long peliculaId);
}



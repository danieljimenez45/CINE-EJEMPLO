package es.danieljr.cine.peliculas.repositories;

import es.danieljr.cine.peliculas.models.Pelicula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PeliculasRepository extends JpaRepository<Pelicula, Long> {
    
    List<Pelicula> findByTitulo(String titulo);
    
    List<Pelicula> findByGenero(String genero);
    
    List<Pelicula> findByTituloAndGenero(String titulo, String genero);
    
    @Query("SELECT p FROM Pelicula p LEFT JOIN FETCH p.sesiones WHERE p.idPelicula = :id")
    Optional<Pelicula> findByIdWithSesiones(@Param("id") Long id);
}



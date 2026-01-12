package es.danieljr.cine.usuarios.repositories;

import es.danieljr.cine.usuarios.models.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuariosRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreo(String correo);
    List<Usuario> findByNombre(String nombre);
    List<Usuario> findByApellido(String apellido);
    List<Usuario> findByNombreAndApellido(String nombre, String apellido);
    
    @Modifying
    @Query(value = "DELETE FROM sesiones_usuarios WHERE usuario_id = :usuarioId", nativeQuery = true)
    void deleteSesionesUsuariosByUsuarioId(@Param("usuarioId") Long usuarioId);
}


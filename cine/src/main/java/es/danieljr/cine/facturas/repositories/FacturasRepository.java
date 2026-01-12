package es.danieljr.cine.facturas.repositories;

import es.danieljr.cine.facturas.models.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacturasRepository extends JpaRepository<Factura, Long> {
}



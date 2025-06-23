package es.futurespace.intranet.repository.mantenimiento.cliente;

import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CtTipoGestorDocumentalRepository extends JpaRepository<CtTiposGestorDocumentacion, Integer> {
}

package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.CtTiposGestorDocumental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

@Repository
@Transactional
public interface TiposGestorDocumentalRepository extends JpaRepository<CtTiposGestorDocumental, Integer> {

}

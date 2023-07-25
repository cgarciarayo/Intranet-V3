package es.futurespace.intranet.repository.permisos;

import es.futurespace.intranet.entity.permisos.CtEstadoPermiso;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

@Repository
@Transactional
public interface EstadosRepository extends JpaRepository<CtEstadoPermiso,Integer> {

}

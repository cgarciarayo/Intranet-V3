package es.futurespace.intranet.repository.permisos;

import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PermisosRepository extends JpaRepository<CtTipoPermiso,Integer> {

    boolean existsByNombre(String nombre);

    List<CtTipoPermiso> findAll();

}

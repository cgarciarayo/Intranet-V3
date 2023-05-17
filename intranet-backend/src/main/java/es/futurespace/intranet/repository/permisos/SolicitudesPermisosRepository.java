package es.futurespace.intranet.repository.permisos;

import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudesPermisosRepository extends JpaRepository<PmSolicitudPermiso,Integer> {

    //Comprueba que existe ese permiso en esa Base de Datos
    boolean existsByIdTipoPermiso(Integer id);
}

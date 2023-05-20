package es.futurespace.intranet.repository.permisos;

import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
@Repository
@Transactional
public interface SolicitudesPermisosRepository extends JpaRepository<PmSolicitudPermiso,Integer> {

    /**
     * Método que comprueba si existe algun permiso con ese tipo de permiso
     * @param id
     * @return
     */
    boolean existsByIdTipoPermiso(Integer id);

    @Query(value = "SELECT s from PmSolicitudPermiso s WHERE s.idCiaEmpleado = :idCiaEmpleado")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);


}

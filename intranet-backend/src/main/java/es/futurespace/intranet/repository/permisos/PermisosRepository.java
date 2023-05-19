package es.futurespace.intranet.repository.permisos;


import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
@Repository
@Transactional
public interface PermisosRepository extends JpaRepository<CtTipoPermiso,Integer> {

    boolean existsByNombre(String nombre);

    List<CtTipoPermiso> findAll();

    /**
     * Buscar todos los permisos por nombre
     * @param userTextFilter permiso buscado
     * @return
     */
    @Query(value = "SELECT e FROM CtTipoPermiso e WHERE e.nombre LIKE %:userTextFilter%  ")
    List<CtTipoPermiso> getCtTipoPermisoByNombre(@Param("userTextFilter")String userTextFilter);

    /**
     * Busca todos los permisos activos por nombre
     * @param userTextFilter
     * @return
     */
    @Query(value = "SELECT e FROM CtTipoPermiso e WHERE e.nombre LIKE %:userTextFilter%  AND e.fechaBaja=NULL")
    List<CtTipoPermiso> getCtTipoPermisoActivosByNombre(@Param("userTextFilter")String userTextFilter);
    /**
     * Método que devuelve los permisos de los permisos activos
     * @return una lista con los nombres de los permisos activos
     */
    @Query(value = "SELECT p from CtTipoPermiso p WHERE p.fechaBaja=null ")
    List<CtTipoPermiso> findByBajaNull();

    @Modifying
    @Query(value="DELETE FROM CtTipoPermiso p WHERE p.idTipoPermiso = :idPermiso")
    void deleteCtTipoPermisoByIdTipoPermiso(@Param("idPermiso") Integer idPermiso);
}

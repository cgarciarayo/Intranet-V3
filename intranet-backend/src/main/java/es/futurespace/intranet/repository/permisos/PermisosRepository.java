package es.futurespace.intranet.repository.permisos;


import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

/**
 * REPOSITORIO DE CtTipoPermiso
 */

@Repository
@Transactional
public interface PermisosRepository extends JpaRepository<CtTipoPermiso, Integer> {

    boolean existsByNombre(String nombre);

    CtTipoPermiso getCtTipoPermisoByIdTipoPermiso(Integer idTipoPermiso);

    /**
     * Método que obtiene el permiso según su id y que tenga fecha de baja
     *
     * @param idPermiso El identificaro del tipo de permiso
     * @return Un tipo de permiso
     */
    @Query(value = "SELECT p from CtTipoPermiso  p WHERE p.idTipoPermiso =:idPermiso AND p.fechaBaja!=NULL")
    CtTipoPermiso getByIdTipoPermisoFechaBajaNotNull(@Param("idPermiso") Integer idPermiso);


    /**
     * Método para eliminar un permiso según su id
     *
     * @param idPermiso
     */
    @Modifying
    @Query(value = "DELETE FROM CtTipoPermiso p WHERE p.idTipoPermiso = :idPermiso")
    void deleteCtTipoPermisoByIdTipoPermiso(@Param("idPermiso") Integer idPermiso);

    @Query("SELECT CASE WHEN EXISTS (SELECT 1 FROM CtTipoPermiso p WHERE p.nombre = :nombre AND p.idTipoPermiso <> :id) THEN true ELSE false END")
    boolean existsByNombreNotId(@Param("nombre") String nombre, @Param("id") Integer id);

}

package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface TipoProyectoRepository extends JpaRepository<CtTiposProyecto, Integer> {

    @Query("SELECT tp FROM CtTiposProyecto tp WHERE tp.fechaBaja IS NULL")
    List<CtTiposProyecto> findAllWhereFechaBajaIsNull();

    boolean existsByNombre(String nombre);

    /**
     * El método verifica si existe un registro en la tabla o entidad CtTiposProyecto que cumpla la condición de tener
     * el mismo nombre pero que no tenga el mismo idTipoProyecto pasado por parámetro.
     * @param nombre Nombre del tipo proyecto seleccionado
     * @param idTipoProyecto Id tipo proyecto seleccionado
     * @return true o false
     */
    @Query(value = "SELECT count(tp) > 0 FROM CtTiposProyecto tp WHERE tp.nombre = :nombre And tp.idTipoProyecto != :idTipoProyecto")
    boolean existsByNombreAndDifferentId (@Param("nombre") String nombre, @Param("idTipoProyecto") Integer idTipoProyecto);

    /**
     * Busca proyectos cuya fecha de alta o fecha de modificación sea posterior a la fecha proporcionada.
     *
     * @param fechaAlta        Fecha de alta mínima.
     * @param fechaModi Fecha de modificación mínima.
     * @param pageable         Objeto de paginación.
     * @return Página de proyectos que cumplen con los criterios.
     */
    Page<CtTiposProyecto> findByFechaAltaAfterOrFechaModiAfter(Date fechaAlta, Date fechaModi, Pageable pageable);

}

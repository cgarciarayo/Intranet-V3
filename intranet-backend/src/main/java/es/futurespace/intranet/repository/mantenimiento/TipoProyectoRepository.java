package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface TipoProyectoRepository extends JpaRepository<CtTiposProyecto, Integer> {

    @Query(value = "SELECT tp FROM CtTiposProyecto tp WHERE tp.nombre like :Nombre and tp.fechaBaja is null")
    CtTiposProyecto findByNombreLike(@Param("Nombre") String descripcion);

    @Query("SELECT tp FROM CtTiposProyecto tp WHERE tp.fechaBaja IS NULL")
    List<CtTiposProyecto> findAllWhereFechaBajaIsNull();

    // Method that will return the project types in asc order
    List<CtTiposProyecto> findByOrderByNombreAsc();

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtTiposProyecto ct SET ct.nombre = :nombre, " +
            "ct.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE ct.idTipoProyecto = :idTipoProyecto")
    void updateTipoProyecto(@Param("idTipoProyecto") Integer idTiposProyecto,
                            @Param("nombre") String nombre,
                            @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtTiposProyecto ct SET ct.fechaBaja = :fechaBaja, " +
            "ct.idCiaUsuarioBaja = :idCiaUsuarioBaja " +
            "WHERE ct.idTipoProyecto = :idTipoProyecto")
    void dischargeTipoProyecto(@Param("idTipoProyecto") Integer idTiposProyecto,
                               @Param("fechaBaja") Date fechaBaja,
                               @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);

    boolean existsByNombre(String nombre);
}

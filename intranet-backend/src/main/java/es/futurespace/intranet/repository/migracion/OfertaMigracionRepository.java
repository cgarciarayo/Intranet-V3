package es.futurespace.intranet.repository.migracion;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repositorio utilizado para la migración de la tabla PR_OFERTAS al dataverso
 */
@Repository
public interface OfertaMigracionRepository extends JpaRepository<PrOfertas, Integer> {
    List<PrOfertas> findByFechaModiAfterAndFechaAltaAfter(Date fechaModi, Date fechaAlta);

    List<PrOfertas> findByFechaModiAfter(Date fechaModi);

    List<PrOfertas> findByFechaAltaAfter(Date fechaAlta);

    List<PrOfertas> findByIdProyecto(Integer idProyecto);

    @Query("SELECT rt FROM PrOfertas rt WHERE rt.fechaAlta >=:fechaAlta AND rt.idCiaUsuarioAlta = :idCiaUsuarioAlta")
    List<PrOfertas> findByFechaAltaAndIdCiaUsuarioAlta(Date fechaAlta, Integer idCiaUsuarioAlta);

    @Query("SELECT rt FROM PrOfertas rt WHERE rt.fechaModi >=:fechaModi AND rt.idCiaUsuarioModi = :idCiaUsuarioModi")
    List<PrOfertas> findByFechaModiAndIdCiaUsuarioModi(Date fechaModi, Integer idCiaUsuarioModi);

    List<PrOfertas> findByIdResponsableComercial(Integer idResponsable);

    //---ESCRITURA
    @Modifying
    @Query("UPDATE PrOfertas pr " +
            "SET pr.idResponsableComercial = :#{#ejecucion.idResponsableComercial}, pr.idProyecto = :#{#ejecucion.idProyecto}, pr.numeroOferta = :#{#ejecucion.numeroOferta}, pr.numeroVersion = :#{#ejecucion.numeroVersion}, pr.numeroRevision = :#{#ejecucion.numeroRevision}, pr.url = :#{#ejecucion.url}, pr.idEstadoOferta = :#{#ejecucion.idEstadoOferta}, pr.importe = :#{#ejecucion.importe}, pr.autor = :#{#ejecucion.autor}, pr.idCiaUsuarioModi = :idModi, pr.fechaModi = :fechaModi " +
            "WHERE pr.idCiaUsuarioModi = :id AND pr.fechaModi >= :fecha")
    int updateByIdAndFecha(@Param("idModi") Integer idModi, @Param("id") Integer id, @Param("fecha") Date fecha, @Param("fechaModi") Date fechaModi, @Param("ejecucion") PrOfertas ejecucion);

}

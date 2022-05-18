package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesDia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

@Deprecated
@Repository
@Transactional
public interface ImputacionesDiaRepository extends JpaRepository<IaImputacionesDia, Integer> {

    /**
     * Query para obtener las horas de un empleado en una imputación
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia FROM IaImputacionesDia ia WHERE" +
            " ia.idImputacionProyecto = :idImputacionProyecto ORDER BY ia.idImputacion DESC")
    List<IaImputacionesDia> getImputedHoursByImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para actualizar las horas de una imputación
     * @param idImputacion id de IaImputacionesProyectos
     * @param horasImputadas horas imputadas
     * @param fechaModi fecha de modificación
     * @param idCiaUsuarioModi usuario que ejecuta la consulta
     * @return número con los registros actualizados.
     */
    @Modifying
    @Query(value = "UPDATE IaImputacionesDia ia SET ia.horasImputadas = :horasImputadas, " +
                                                    "ia.fechaModi = :fechaModi, " +
                                                    "ia.idCiaUsuarioModi = :idCiaUsuarioModi WHERE " +
                                                    "ia.idImputacion = :idImputacion")
    Integer updateHorasImputadas(@Param("idImputacion") Integer idImputacion,
                                @Param("horasImputadas") BigDecimal horasImputadas,
                                @Param("fechaModi") Date fechaModi,
                                @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

}

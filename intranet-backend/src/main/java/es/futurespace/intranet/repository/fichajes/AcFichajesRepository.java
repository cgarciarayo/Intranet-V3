package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional

/*
 * Esta clase es el repository de AccessFichaje que sirve de interfaz para realizar operaciones con la base de datos y la tabla
 * ACCESS_FICHAJES
 */

public interface AcFichajesRepository extends JpaRepository<AcFichajes, Integer> {

    /**
     * Query para obtener la lista de fichajes de un empleado según su procedencia en orden descendente para observar el ultimo fichaje del empleado
     * @param idCiaEmpleado el idCia del empleado
     * @param idProcedencia el id de la oficina
     * @return Lista de tipo AccessFichaje que contiene los fichajes de un empleado
     */
    @Query("SELECT at FROM AcFichajes  at WHERE at.idCiaEmpleado= :idCiaEmpleado AND at.acTipoProcedencia.idProcedencia= :idProcedencia ORDER BY at.idFichaje DESC")
    List<AcFichajes> getUltimaConexion(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia );

    @Query("SELECT at FROM AcFichajes at WHERE at.idCiaEmpleado= :idCiaEmpleado AND at.acTipoProcedencia.idProcedencia = :idProcedencia AND at.acTipoFichaje.tipoFichaje= :tipoConexion ORDER BY at.idFichaje DESC")
    List<AcFichajes> getHoraConexion(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia, @Param("tipoConexion") Integer tipoConexion  );

    @Query("SELECT at FROM AcFichajes at WHERE at.horaFichaje >= CURRENT_DATE AND at.idCiaEmpleado = :idCiaEmpleado AND at.acTipoProcedencia.idProcedencia= :idProcedencia ORDER BY at.idFichaje ASC")
    List<AcFichajes> getFichajesOnDate(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia);

    @Query( "SELECT ac FROM AcFichajes ac WHERE ac.horaFichaje BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaEmpleado = :idCiaEmpleado ORDER BY ac.horaFichaje DESC")
    List<AcFichajes> getFichajesByFechasAndIdCiaEmpleado(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") int idCiaEmpleado);

    @Query( "SELECT ac FROM AcFichajes ac WHERE ac.horaFichaje BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaEmpleado = :idCiaEmpleado AND ac.acTipoProcedencia.idProcedencia BETWEEN 0 AND 2 ORDER BY ac.horaFichaje DESC")
    List<AcFichajes> getFichajesByFechasAndIdCiaEmpleadoOnlyOffice(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") int idCiaEmpleado);

    @Query("SELECT DISTINCT ac.idCiaEmpleado FROM AcFichajes ac WHERE ac.horaFichaje >= :fecha")
    List<Integer> getDisctinctIdsEmpleadosCia(@Param("fecha") Date fecha);

}

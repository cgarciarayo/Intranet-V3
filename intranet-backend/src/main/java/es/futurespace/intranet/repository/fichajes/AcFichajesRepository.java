package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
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

/*
 * Esta clase es el repository de AccessFichaje que sirve de interfaz para realizar operaciones con la base de datos y la tabla
 * ACCESS_FICHAJES
 */

public interface AcFichajesRepository extends JpaRepository<AcFichajes, Integer> {

    /**
     * Query para obtener el último fichaje de una determinada procedencia
     * @param idCiaEmpleado el idCia del empleado
     * @param idProcedencia el id de la oficina
     * @return el AccessFichaje que contiene el último fichaje del empleado
     */
    @Query(value = "SELECT * FROM AC_FICHAJES WHERE idCiaEmpleado = :idCiaEmpleado AND idProcedencia = :idProcedencia ORDER BY idFichaje DESC LIMIT 1", nativeQuery = true)
    AcFichajes getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia );

    /**
     * Query para obtener el último fichaje de una determinada procedencia y tipo
     * @param idCiaEmpleado el idCia del empleado
     * @param idProcedencia el id de la oficina
     * @param idTipoFichaje el id del tipo de fichaje
     * @return el AccessFichaje que contiene el último fichaje del empleado
     */
    @Query(value = "SELECT * FROM AC_FICHAJES WHERE idCiaEmpleado = :idCiaEmpleado AND idProcedencia = :idProcedencia AND tipoFichaje = :idTipoFichaje ORDER BY idFichaje DESC LIMIT 1", nativeQuery = true)
    AcFichajes getLastAcFichajesByIdCiaAndIdProcedenciaAndIdTipoFichaje(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia, @Param("idTipoFichaje") Integer idTipoFichaje);

    /**
     * Query para obtener los fichajes de un empleado y de un tipo de procedencia para el dia actual
     * @param idCiaEmpleado el idCia del empleado
     * @param idProcedencia el id de la oficina
     * @return lista con los fichajes del dia actual
     */
    @Query("SELECT at FROM AcFichajes at WHERE at.horaFichaje >= CURRENT_DATE AND at.idCiaEmpleado = :idCiaEmpleado AND at.acTipoProcedencia.idProcedencia= :idProcedencia ORDER BY at.idFichaje ASC")
    List<AcFichajes> getFichajesOnDate(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia);

    /**
     * Query para obtener la hora y fecha actual del servidor de la base de datos
     * @return Date con el timestamp actual
     */
    @Query(value = "SELECT CURRENT_TIMESTAMP", nativeQuery = true)
    Date getDatabaseCurrentTimestamp();

    @Query( "SELECT ac FROM AcFichajes ac WHERE ac.horaFichaje BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaEmpleado = :idCiaEmpleado ORDER BY ac.horaFichaje ASC")
    List<AcFichajes> getFichajesByFechasAndIdCiaEmpleado(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") int idCiaEmpleado);

    @Query( "SELECT ac FROM AcFichajes ac WHERE ac.horaFichaje BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaEmpleado = :idCiaEmpleado AND ac.acTipoProcedencia.idProcedencia BETWEEN 0 AND 2 ORDER BY ac.horaFichaje DESC")
    List<AcFichajes> getFichajesByFechasAndIdCiaEmpleadoOnlyOffice(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") int idCiaEmpleado);

    @Query("SELECT DISTINCT ac.idCiaEmpleado FROM AcFichajes ac WHERE ac.horaFichaje >= :fecha")
    List<Integer> getDisctinctIdsEmpleadosCia(@Param("fecha") Date fecha);

    /**
     * Query para obtener el registro del ultimo fichaje
     * @return el objeto AcFichajes del ultimo registro
     */
    @Query(value = "SELECT * FROM AC_FICHAJES WHERE idProcedencia != 0 ORDER BY horaFichaje DESC LIMIT 1", nativeQuery = true)
    AcFichajes getLastFichajeNotOnline();

    /**
     * Método para obtener la fecha y hora actual de la base de datos
     * @return devuelve el current timestamp en un objeto Date
     */
    @Query(value = "SELECT CURRENT_TIMESTAMP",nativeQuery = true)
    Date getCurrentTimestamp();
}

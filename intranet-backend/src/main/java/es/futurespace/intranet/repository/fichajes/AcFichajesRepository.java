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
     * @param idCiaUsuario el idCia del empleado
     * @param idProcedencia el id de la oficina
     * @return Lista de tipo AccessFichaje que contiene los fichajes de un empleado
     */
    @Query("SELECT at FROM AcFichajes  at WHERE at.idCiaUsuario= :idCiaUsuario AND at.acTipoProcedencia.idProcedencia= :idProcedencia ORDER BY at.idFichaje DESC")
    List<AcFichajes> getUltimaConexion(@Param("idCiaUsuario") Integer idCiaUsuario, @Param("idProcedencia") Integer idProcedencia );

    @Query("SELECT at FROM AcFichajes at WHERE at.idCiaUsuario= :idCiaUsuario AND at.acTipoProcedencia.idProcedencia = :idProcedencia AND at.acTipoFichaje.tipoFichaje= :tipoConexion ORDER BY at.idFichaje DESC")
    List<AcFichajes> getHoraConexion(@Param("idCiaUsuario") Integer idCiaUsuario, @Param("idProcedencia") Integer idProcedencia, @Param("tipoConexion") Integer tipoConexion  );

    @Query("SELECT at FROM AcFichajes at WHERE at.horaFichaje >= CURRENT_DATE AND at.idCiaUsuario = :idCiaUsuario AND at.acTipoProcedencia.idProcedencia= :idProcedencia ORDER BY at.idFichaje ASC")
    List<AcFichajes> getFichajesOnDate(@Param("idCiaUsuario") Integer idCiaUsuario, @Param("idProcedencia") Integer idProcedencia);

    @Query( "SELECT ac FROM AcFichajes ac WHERE ac.horaFichaje BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaUsuario = :idCiaUsuario ORDER BY ac.horaFichaje DESC")
    List<AcFichajes> getFichajesByFechasAndIdCiaUsuario(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaUsuario") int idCiaUsuario);

    @Query( "SELECT ac FROM AcFichajes ac WHERE ac.horaFichaje BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaUsuario = :idCiaUsuario AND ac.acTipoProcedencia.idProcedencia BETWEEN 0 AND 2 ORDER BY ac.horaFichaje DESC")
    List<AcFichajes> getFichajesByFechasAndIdCiaUsuarioOnlyOffice(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaUsuario") int idCiaUsuario);

    @Query("SELECT DISTINCT ac.idCiaUsuario FROM AcFichajes ac WHERE ac.horaFichaje >= :fecha")
    List<Integer> getDisctinctIdsEmpleadosCia(@Param("fecha") Date fecha);

}

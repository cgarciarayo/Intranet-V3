package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.utils.constants.FichajesConstants;
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface AcFichajesRepository extends JpaRepository<AcFichajes, Integer> {

    /**
     * Query para obtener el último fichaje de una determinada procedencia
     *
     * @param idCiaEmpleado el idCia del empleado
     * @param idProcedencia el id de la oficina
     * @return el AccessFichaje que contiene el último fichaje del empleado
     */
    @Query("SELECT a FROM AcFichajes a WHERE a.idCiaEmpleado = :idCiaEmpleado AND a.acTipoProcedencia.idProcedencia = :idProcedencia AND a.horaFichaje >= CURRENT_DATE ORDER BY a.idFichaje DESC")
    List <AcFichajes> obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia, Pageable primerElemento);

    /**
     * Query para obtener el primer fichaje del día de un empleado
     *
     * @param idCiaEmpleado el idCia del empleado
     * @param tipoFichaje el tipo de fichaje (entrada, salida, etc.)
     * @return una lista con el primer fichaje del día del tipo indicado
     */
    @Query(value = "SELECT * FROM INTRANET_V3.AC_FICHAJES WHERE idCiaEmpleado = :idCiaEmpleado AND tipoFichaje = :tipoFichaje AND horaFichaje >= CURDATE() ORDER BY horaFichaje ASC LIMIT 1", nativeQuery = true)
    List<AcFichajes> obtenerPrimerFichajeDelDia(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("tipoFichaje") Integer tipoFichaje);

    /**
     * Query para obtener la última pausa o el último fichaje del día
     *
     * @param idCiaEmpleado el idCia del empleado
     * @return una lista con la última hora del día del tipo indicado
     */
    @Query(value = "SELECT * FROM INTRANET_V3.AC_FICHAJES WHERE idCiaEmpleado = :idCiaEmpleado AND (tipoFichaje = 1 OR tipoFichaje = 2) AND horaFichaje >= CURDATE() ORDER BY horaFichaje DESC LIMIT 1", nativeQuery = true)
    List<AcFichajes> obtenerUltimaHoraDelDia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT a FROM AcFichajes a WHERE a.idCiaEmpleado = :idCiaEmpleado AND a.horaFichaje >= CURRENT_DATE() ORDER BY a.horaFichaje ASC")
    List<AcFichajes> findFichajesDelDia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Query para obtener el último fichaje de una determinada procedencia y tipo
     *
     * @param idCiaEmpleado el idCia del empleado
     * @param idProcedencia el id de la oficina
     * @param idTipoFichaje el id del tipo de fichaje
     * @return el AccessFichaje que contiene el último fichaje del empleado
     */
    @Query(value = """
            SELECT * FROM AC_FICHAJES WHERE idCiaEmpleado = :idCiaEmpleado AND idProcedencia = :idProcedencia \
            AND tipoFichaje = :idTipoFichaje ORDER BY idFichaje DESC LIMIT 1\
            """, nativeQuery = true)
    AcFichajes obtenerUltimoAcFichajesPorIdCiaIdProcedenciaIdTipoFichaje(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia, @Param("idTipoFichaje") Integer idTipoFichaje);
    /**
     * Método para obtener el primer fichaje de conexión después de un fichaje de desconexión o desconexión forzosa.
     * La idea del método es obtener el primer fichaje de conexión sin tener en cuenta las pausas y reconexiones
     * realizadas a lo largo de la jornada.
     *
     * @param idCiaEmpleado código del empleado del que se quiere saber el fichaje
     * @param idProcedencia procedencia de los fichajes que se quieren consultar
     * @return el primer fichaje tipo conexión realizado después de una desconexión o null si no hay ningún fichaje
     * de conexión después del último de conexión
     */
    /*@Query(value = "SELECT * FROM AC_FICHAJES WHERE idCiaEmpleado = :idCiaEmpleado AND idProcedencia = :idProcedencia " +
            "AND horaFichaje > (SELECT ac.horaFichaje FROM AC_FICHAJES ac WHERE ac.idCiaEmpleado = :idCiaEmpleado AND " +
            "(ac.tipoFichaje = :" + FichajesConstants.DESCONECTADO + " OR ac.tipoFichaje=:" + FichajesConstants.DESC_FORZOSA + ") ORDER BY horaFichaje DESC LIMIT 1) ORDER BY horaFichaje LIMIT 1",
            nativeQuery = true)*/
    @Query(value = "SELECT ac FROM AcFichajes ac WHERE ac.idCiaEmpleado = :idCiaEmpleado AND ac.acTipoProcedencia.idProcedencia = :idProcedencia " +
            "AND ac.horaFichaje > (SELECT max(ac2.horaFichaje) FROM AcFichajes ac2 WHERE ac2.idCiaEmpleado = :idCiaEmpleado AND " +
            "(ac2.acTipoFichaje.tipoFichaje = " + FichajesConstants.DESCONECTADO + " OR ac2.acTipoFichaje.tipoFichaje=" + FichajesConstants.DESC_FORZOSA + ")) ORDER BY ac.horaFichaje")
    Page<AcFichajes> obtenerPrimerFichajeDePeriodo(Pageable primerElemento, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia);
    /*@Query("SELECT a FROM AcFichajes a WHERE a.idCiaEmpleado = :idCiaEmpleado AND a.acTipoProcedencia = :idProcedencia " +
            "AND a.horaFichaje > (SELECT ac.horaFichaje FROM AcFichajes ac WHERE ac.idCiaEmpleado = :idCiaEmpleado AND " +
            "(ac.acTipoFichaje = 1 OR ac.acTipoFichaje=3) ORDER BY ac.horaFichaje DESC) ORDER BY a.horaFichaje")
    AcFichajes obtenerPrimerFichajeDePeriodo(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia);*/
    /**
     * Query para obtener los fichajes de un empleado y de un tipo de procedencia para el dia actual
     *
     * @param idCiaEmpleado el idCia del empleado
     * @param idProcedencia el id de la oficina
     * @return lista con los fichajes del dia actual
     */
    @Query("SELECT at FROM AcFichajes at WHERE at.horaFichaje >= CURRENT_DATE AND at.idCiaEmpleado = :idCiaEmpleado AND at.acTipoProcedencia.idProcedencia= :idProcedencia ORDER BY at.idFichaje ASC")
    List<AcFichajes> obtenerFichajeHoy(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProcedencia") Integer idProcedencia);

    @Query("SELECT at FROM AcFichajes at WHERE at.horaFichaje >= CURRENT_DATE AND at.idCiaEmpleado = :idCiaEmpleado AND at.acTipoFichaje.tipoFichaje =" + FichajesConstants.DESC_FORZOSA + " ORDER BY at.idFichaje ASC")
    List<AcFichajes> obtenerPrimerFichajeConexionHoy(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT at FROM AcFichajes at WHERE at.horaFichaje >= CURRENT_DATE AND at.idCiaEmpleado = :idCiaEmpleado AND at.acTipoFichaje.tipoFichaje IN (1, 3) ORDER BY at.idFichaje DESC")
    List<AcFichajes> obtenerUltimoFichajeDesconexionHoy(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT at FROM AcFichajes at WHERE at.horaFichaje >= :horaFichaje AND at.idCiaEmpleado = :idCiaEmpleado")
    List<AcFichajes> cogerFichajesAPartirHoraFichaje(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("horaFichaje") Date horaFichaje);

    /**
     * Query para obtener la hora y fecha actual del servidor de la base de datos
     *
     * @return Date con el timestamp actual
     */
    @Query(value = "SELECT CURRENT_TIMESTAMP", nativeQuery = true)
    Date obtenerFechaActualServidor();

    @Query("SELECT ac FROM AcFichajes ac WHERE ac.horaFichaje BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaEmpleado = :idCiaEmpleado ORDER BY ac.horaFichaje ASC")
    List<AcFichajes> obtenerFichajesPorFechasIdCiaEmpleado(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") int idCiaEmpleado);

    /**
     * Query para obtener el registro del ultimo fichaje
     *
     * @return el objeto AcFichajes del ultimo registro
     */
    /*@Query(value = "SELECT * FROM AC_FICHAJES WHERE idProcedencia != 0 ORDER BY horaFichaje DESC LIMIT 1", nativeQuery = true)
    AcFichajes obtenerUltimoFichaje();*/
    @Query("SELECT a FROM AcFichajes a WHERE a.acTipoProcedencia.idProcedencia != " + FichajesConstants.FICHAJE_ONLINE + " ORDER BY a.horaFichaje DESC")
    List<AcFichajes> obtenerUltimoFichaje(Pageable primerElemento);

    /**
     * Inserta una notificación en la tabla NOTIFICACIONES_OVERTIME.
     *
     * @param idEmpleado         El ID del empleado relacionado con la notificación.
     * @param tipoNotificacion   El tipo de notificación (FIRST, SECOND, CUT_OFF).
     * @param fechaFichaje       La fecha y hora del fichaje relacionado.
     * @param fechaNotificacion  La fecha y hora en que se envió la notificación.
     * @param estado             El estado de la notificación (ENVIADA, ERROR).
     * @param mensajeError       El mensaje de error si hubo problemas al enviar la notificación.
     */
    @Modifying
    @Query(value = """
    INSERT INTO NOTIFICACIONES_OVERTIME 
    (id_empleado, tipo_notificacion, fecha_fichaje, fecha_notificacion, estado, mensaje_error) 
    VALUES (:idEmpleado, :tipoNotificacion, :fechaFichaje, :fechaNotificacion, :estado, :mensajeError)
""", nativeQuery = true)
    void saveNotification(
            @Param("idEmpleado") long idEmpleado,
            @Param("tipoNotificacion") String tipoNotificacion,
            @Param("fechaFichaje") Date fechaFichaje,
            @Param("fechaNotificacion") Date fechaNotificacion,
            @Param("estado") String estado,
            @Param("mensajeError") String mensajeError
    );

    /**
     * Cuenta las notificaciones por tipo y empleado en la tabla NOTIFICACIONES_OVERTIME.
     *
     * @param idEmpleado        El ID del empleado relacionado.
     * @param tipoNotificacion  El tipo de notificación (FIRST, SECOND, CUT_OFF).
     * @return El número de notificaciones encontradas.
     */
    @Query(value = """
        SELECT COUNT(*) 
        FROM NOTIFICACIONES_OVERTIME 
        WHERE id_empleado = :idEmpleado AND tipo_notificacion = :tipoNotificacion
    """, nativeQuery = true)
    int countNotificationsByTypeAndEmployee(
            @Param("idEmpleado") long idEmpleado,
            @Param("tipoNotificacion") String tipoNotificacion
    );

    /**
     * Elimina las notificaciones en la tabla NOTIFICACIONES_OVERTIME mayores a 7 días.
     *
     * @return El número de registros eliminados.
     */
    @Modifying
    @Query(value = """
    DELETE FROM NOTIFICACIONES_OVERTIME
    WHERE creado_en < NOW() - INTERVAL 7 DAY
""", nativeQuery = true)
    int deleteOldNotifications();

    /**
     * Método para buscar fichajes asociados a un número de tarjeta específico.
     *
     * @param cardNumber El número de tarjeta a buscar.
     * @return Una lista de fichajes asociados con el número de tarjeta.
     */
    @Query("SELECT a FROM AcFichajes a WHERE a.tarjeta = :cardNumber")
    List<AcFichajes> findByCardNumber(@Param("cardNumber") String cardNumber);

    /**
     * Devuelve, para un empleado y un rango de fechas, la primera ENTRADA (tipoFichaje = 0)
     * y la última SALIDA (tipoFichaje = 1) de cada día.
     */
    @Query(value = """
    SELECT 
        fecha,
        tipoEntradaSalida,
        DATE_FORMAT(
            CASE 
                WHEN tipoEntradaSalida = 0 THEN MIN(horaFichaje)  
                WHEN tipoEntradaSalida = 1 THEN MAX(horaFichaje)  
            END,
            '%H:%i'
        ) AS hora
    FROM (
        SELECT 
            DATE(horaFichaje) AS fecha,
            CASE 
                WHEN tipoFichaje IN (0, 6) THEN 0
                WHEN tipoFichaje IN (1, 3, 7) THEN 1
            END AS tipoEntradaSalida,
            horaFichaje
        FROM INTRANET_V3.AC_FICHAJES
        WHERE idCiaEmpleado = :idCiaEmpleado
          AND DATE(horaFichaje) BETWEEN :fechaInicio AND :fechaFin
          AND tipoFichaje IN (0, 1, 3, 6, 7)
    ) t
    WHERE tipoEntradaSalida IS NOT NULL 
    GROUP BY fecha, tipoEntradaSalida
    ORDER BY fecha, tipoEntradaSalida
    """,
            nativeQuery = true)
    List<Object[]> findEntradasSalidasSemana(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fechaInicio") java.sql.Date fechaInicio,
            @Param("fechaFin") java.sql.Date fechaFin
    );


    /**
     * Fichajes manuales de usuario (procedencia 5) para un empleado y una fecha concreta.
     * Se utilizan en la pantalla Mis Fichajes.
     */
    @Query(value = """
        SELECT * 
        FROM INTRANET_V3.AC_FICHAJES
        WHERE idCiaEmpleado = :idCiaEmpleado
          AND DATE(horaFichaje) = :fecha
          AND idProcedencia = 5
          AND tipoFichaje IN (6, 7)
        ORDER BY tipoFichaje
        """,
            nativeQuery = true)
    List<AcFichajes> findFichajesManualesDia(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fecha") java.sql.Date fecha
    );

    @Query(value = """
    SELECT * 
    FROM INTRANET_V3.AC_FICHAJES
    WHERE idCiaEmpleado = :idCiaEmpleado
      AND DATE(horaFichaje) = :fecha
      AND tipoFichaje IN (0, 1, 3, 6, 7)
    ORDER BY horaFichaje
    """,
            nativeQuery = true)
    List<AcFichajes> findFichajesDiaMisFichajes(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fecha") java.sql.Date fecha
    );


    /**
     *  Método para obtener las observaciones de un empleado de un rango de tiempo
     * @param empleado Contiene el Id del empleado
     * @param inicio Fecha inicial del rango
     * @param fin Fecha final del rango
     * @return
     */
    @Query(value = """
    SELECT f.horaFichaje, f.observaciones
    FROM AC_FICHAJES f
    INNER JOIN (
        SELECT DATE(horaFichaje) AS dia,
               MAX(FechaModiUsuario) AS max_modi
        FROM AC_FICHAJES
        WHERE idCiaEmpleado = :empleado
          AND horaFichaje BETWEEN :inicio AND :fin
          AND tipoFichaje IN (6, 7)
          AND observaciones IS NOT NULL
        GROUP BY DATE(horaFichaje)
    ) ult
      ON DATE(f.horaFichaje) = ult.dia
     AND f.FechaModiUsuario = ult.max_modi
    WHERE f.idCiaEmpleado = :empleado
      AND f.tipoFichaje IN (6, 7)
      AND f.observaciones IS NOT NULL
    ORDER BY ult.dia ASC
    """, nativeQuery = true)
    List<Tuple> obtenerObservacionesPorEmpleadosYRangoTupla(@Param("empleado") Integer empleado,
                                                            @Param("inicio") Date inicio,
                                                            @Param("fin") Date fin);

    @Query(value = """
    SELECT f.*
    FROM AC_FICHAJES f
    WHERE f.idCiaEmpleado = :idCiaEmpleado
      AND f.tipoFichaje IN (0,6)
      AND f.horaFichaje = (
          SELECT MIN(e.horaFichaje)
          FROM AC_FICHAJES e
          WHERE e.idCiaEmpleado = :idCiaEmpleado
            AND e.horaFichaje >= (NOW() - INTERVAL 2 DAY)
            AND e.tipoFichaje IN (0,6)
            AND (
                (
                  SELECT MAX(s.horaFichaje)
                  FROM AC_FICHAJES s
                  WHERE s.idCiaEmpleado = :idCiaEmpleado
                    AND s.horaFichaje >= (NOW() - INTERVAL 2 DAY)
                    AND s.tipoFichaje IN (1,3,7)
                ) IS NULL
                OR e.horaFichaje > (
                  SELECT MAX(s2.horaFichaje)
                  FROM AC_FICHAJES s2
                  WHERE s2.idCiaEmpleado = :idCiaEmpleado
                    AND s2.horaFichaje >= (NOW() - INTERVAL 2 DAY)
                    AND s2.tipoFichaje IN (1,3,7)
                )
            )
      )
      AND NOT EXISTS (
          SELECT 1
          FROM AC_FICHAJES x
          WHERE x.idCiaEmpleado = :idCiaEmpleado
            AND x.horaFichaje >= (NOW() - INTERVAL 2 DAY)
            AND x.tipoFichaje IN (1,3,7)
            AND x.horaFichaje > (
                SELECT MIN(e2.horaFichaje)
                FROM AC_FICHAJES e2
                WHERE e2.idCiaEmpleado = :idCiaEmpleado
                  AND e2.horaFichaje >= (NOW() - INTERVAL 2 DAY)
                  AND e2.tipoFichaje IN (0,6)
                  AND (
                      (
                        SELECT MAX(s3.horaFichaje)
                        FROM AC_FICHAJES s3
                        WHERE s3.idCiaEmpleado = :idCiaEmpleado
                          AND s3.horaFichaje >= (NOW() - INTERVAL 2 DAY)
                          AND s3.tipoFichaje IN (1,3,7)
                      ) IS NULL
                      OR e2.horaFichaje > (
                        SELECT MAX(s4.horaFichaje)
                        FROM AC_FICHAJES s4
                        WHERE s4.idCiaEmpleado = :idCiaEmpleado
                          AND s4.horaFichaje >= (NOW() - INTERVAL 2 DAY)
                          AND s4.tipoFichaje IN (1,3,7)
                      )
                  )
            )
      )
    LIMIT 1
    """, nativeQuery = true)
        AcFichajes findEntradaAbiertaOnline(@Param("idCiaEmpleado") Integer idCiaEmpleado);



}

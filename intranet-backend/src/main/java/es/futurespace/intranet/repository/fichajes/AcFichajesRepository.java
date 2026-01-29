package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.utils.constants.FichajesConstants;
import jakarta.persistence.Tuple;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
//    @Query("""
//           SELECT a
//           FROM AcFichajes a
//           WHERE a.idCiaEmpleado = :idCiaEmpleado
//             AND a.acTipoProcedencia.idProcedencia = :idProcedencia
//             AND a.horaFichaje >= CURRENT_DATE
//           ORDER BY a.idFichaje DESC
//           """)
//    List<AcFichajes> obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
//            @Param("idCiaEmpleado") Integer idCiaEmpleado,
//            @Param("idProcedencia") Integer idProcedencia,
//            Pageable primerElemento
//    );

    @Query(value = """
       SELECT *
       FROM AC_FICHAJES a
       WHERE a.idCiaEmpleado = :idCiaEmpleado
         AND a.idProcedencia = :idProcedencia
         AND a.horaFichaje >= CURRENT_DATE - INTERVAL 1 DAY
       ORDER BY a.horaFichaje DESC
       """,
            nativeQuery = true)
    List<AcFichajes> obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("idProcedencia") Integer idProcedencia,
            Pageable primerElemento
    );

    /**
     * Query para obtener el primer fichaje del día de un empleado
     *
     * @param idCiaEmpleado el idCia del empleado
     * @param tipoFichaje el tipo de fichaje (entrada, salida, etc.)
     * @return una lista con el primer fichaje del día del tipo indicado
     */
    @Query(
            value = """
                SELECT *
                FROM INTRANET_V3.AC_FICHAJES
                WHERE idCiaEmpleado = :idCiaEmpleado
                  AND tipoFichaje = :tipoFichaje
                  AND horaFichaje >= CURDATE()
                ORDER BY horaFichaje ASC
                LIMIT 1
                """,
            nativeQuery = true
    )
    List<AcFichajes> obtenerPrimerFichajeDelDia(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("tipoFichaje") Integer tipoFichaje
    );

    /**
     * Query para obtener la última pausa o el último fichaje del día
     *
     * @param idCiaEmpleado el idCia del empleado
     * @return una lista con la última hora del día del tipo indicado
     */
    @Query(
            value = """
                SELECT *
                FROM INTRANET_V3.AC_FICHAJES
                WHERE idCiaEmpleado = :idCiaEmpleado
                  AND (tipoFichaje = 1 OR tipoFichaje = 2)
                  AND horaFichaje >= CURDATE()
                ORDER BY horaFichaje DESC
                LIMIT 1
                """,
            nativeQuery = true
    )
    List<AcFichajes> obtenerUltimaHoraDelDia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("""
           SELECT a
           FROM AcFichajes a
           WHERE a.idCiaEmpleado = :idCiaEmpleado
             AND a.horaFichaje >= CURRENT_DATE()
           ORDER BY a.horaFichaje ASC
           """)
    List<AcFichajes> findFichajesDelDia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Query para obtener el último fichaje de una determinada procedencia y tipo
     */
    @Query(
            value = """
                SELECT *
                FROM AC_FICHAJES
                WHERE idCiaEmpleado = :idCiaEmpleado
                  AND idProcedencia = :idProcedencia
                  AND tipoFichaje = :idTipoFichaje
                ORDER BY idFichaje DESC
                LIMIT 1
                """,
            nativeQuery = true
    )
    AcFichajes obtenerUltimoAcFichajesPorIdCiaIdProcedenciaIdTipoFichaje(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("idProcedencia") Integer idProcedencia,
            @Param("idTipoFichaje") Integer idTipoFichaje
    );

    /**
     * Método para obtener el primer fichaje de conexión después de un fichaje de desconexión o desconexión forzosa.
     */
    @Query(
            value = "SELECT ac FROM AcFichajes ac WHERE ac.idCiaEmpleado = :idCiaEmpleado AND ac.acTipoProcedencia.idProcedencia = :idProcedencia "
                    + "AND ac.horaFichaje > (SELECT max(ac2.horaFichaje) FROM AcFichajes ac2 WHERE ac2.idCiaEmpleado = :idCiaEmpleado AND "
                    + "(ac2.acTipoFichaje.tipoFichaje = " + FichajesConstants.DESCONECTADO + " OR ac2.acTipoFichaje.tipoFichaje=" + FichajesConstants.DESC_FORZOSA + ")) "
                    + "ORDER BY ac.horaFichaje"
    )
    Page<AcFichajes> obtenerPrimerFichajeDePeriodo(
            Pageable primerElemento,
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("idProcedencia") Integer idProcedencia
    );

    /**
     * Query para obtener los fichajes de un empleado y de un tipo de procedencia para el dia actual
     */
    @Query("""
           SELECT at
           FROM AcFichajes at
           WHERE at.horaFichaje >= CURRENT_DATE
             AND at.idCiaEmpleado = :idCiaEmpleado
             AND at.acTipoProcedencia.idProcedencia= :idProcedencia
           ORDER BY at.idFichaje ASC
           """)
    List<AcFichajes> obtenerFichajeHoy(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("idProcedencia") Integer idProcedencia
    );

    @Query("""
           SELECT at
           FROM AcFichajes at
           WHERE at.horaFichaje >= CURRENT_DATE
             AND at.idCiaEmpleado = :idCiaEmpleado
             AND at.acTipoFichaje.tipoFichaje = """ + FichajesConstants.DESC_FORZOSA + """
           ORDER BY at.idFichaje ASC
           """)
    List<AcFichajes> obtenerPrimerFichajeConexionHoy(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("""
           SELECT at
           FROM AcFichajes at
           WHERE at.horaFichaje >= CURRENT_DATE
             AND at.idCiaEmpleado = :idCiaEmpleado
             AND at.acTipoFichaje.tipoFichaje IN (1, 3)
           ORDER BY at.idFichaje DESC
           """)
    List<AcFichajes> obtenerUltimoFichajeDesconexionHoy(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("""
           SELECT at
           FROM AcFichajes at
           WHERE at.horaFichaje >= :horaFichaje
             AND at.idCiaEmpleado = :idCiaEmpleado
           """)
    List<AcFichajes> cogerFichajesAPartirHoraFichaje(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("horaFichaje") Date horaFichaje
    );

    /**
     * Query para obtener la hora y fecha actual del servidor de la base de datos
     */
    @Query(value = "SELECT CURRENT_TIMESTAMP", nativeQuery = true)
    Date obtenerFechaActualServidor();

    @Query("""
           SELECT ac
           FROM AcFichajes ac
           WHERE ac.horaFichaje BETWEEN :fechaInicio AND :fechaFin
             AND ac.idCiaEmpleado = :idCiaEmpleado
           ORDER BY ac.horaFichaje ASC
           """)
    List<AcFichajes> obtenerFichajesPorFechasIdCiaEmpleado(
            @Param("fechaInicio") Date fechaInicio,
            @Param("fechaFin") Date fechaFin,
            @Param("idCiaEmpleado") int idCiaEmpleado
    );

    @Query("""
           SELECT a
           FROM AcFichajes a
           WHERE a.acTipoProcedencia.idProcedencia != """ + FichajesConstants.FICHAJE_ONLINE + """
           ORDER BY a.horaFichaje DESC
           """)
    List<AcFichajes> obtenerUltimoFichaje(Pageable primerElemento);

    /**
     * Inserta una notificación en la tabla NOTIFICACIONES_OVERTIME.
     */
    @Modifying
    @Query(
            value = """
                INSERT INTO NOTIFICACIONES_OVERTIME
                    (id_empleado, tipo_notificacion, fecha_fichaje, fecha_notificacion, estado, mensaje_error)
                VALUES
                    (:idEmpleado, :tipoNotificacion, :fechaFichaje, :fechaNotificacion, :estado, :mensajeError)
                """,
            nativeQuery = true
    )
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
     */
//    @Query(
//            value = """
//                SELECT COUNT(*)
//                FROM NOTIFICACIONES_OVERTIME
//                WHERE id_empleado = :idEmpleado
//                  AND tipo_notificacion = :tipoNotificacion
//                """,
//            nativeQuery = true
//    )
//    int countNotificationsByTypeAndEmployee(
//            @Param("idEmpleado") long idEmpleado,
//            @Param("tipoNotificacion") String tipoNotificacion
//    );

    /**
     * Cuenta notificaciones por empleado + tipo + fecha_fichaje (inicio del episodio).
     * Sirve para no repetir FIRST/SECOND/CUT_OFF para el mismo fichaje abierto,
     * aunque el envío caiga en otro día.
     */
    @Query(
            value = """
        SELECT COUNT(*)
        FROM NOTIFICACIONES_OVERTIME
        WHERE id_empleado = :idEmpleado
          AND tipo_notificacion = :tipoNotificacion
          AND fecha_fichaje = :fechaFichaje
        """,
            nativeQuery = true
    )
    int countNotificationsByTypeEmployeeAndFechaFichaje(
            @Param("idEmpleado") long idEmpleado,
            @Param("tipoNotificacion") String tipoNotificacion,
            @Param("fechaFichaje") Date fechaFichaje
    );


    /**
     * Elimina las notificaciones en la tabla NOTIFICACIONES_OVERTIME mayores a 7 días.
     */
    @Modifying
    @Query(
            value = """
                DELETE FROM NOTIFICACIONES_OVERTIME
                WHERE creado_en < NOW() - INTERVAL 7 DAY
                """,
            nativeQuery = true
    )
    int deleteOldNotifications();

    /**
     * Método para buscar fichajes asociados a un número de tarjeta específico.
     */
    @Query("SELECT a FROM AcFichajes a WHERE a.tarjeta = :cardNumber")
    List<AcFichajes> findByCardNumber(@Param("cardNumber") String cardNumber);

    /**
     * Devuelve, para un empleado y un rango de fechas, la primera ENTRADA (tipoFichaje = 0)
     * y la última SALIDA (tipoFichaje = 1) de cada día.
     */
    @Query(
            value = """
                SELECT fecha,
                       tipoEntradaSalida,
                       DATE_FORMAT(
                           CASE
                               WHEN tipoEntradaSalida = 0 THEN MIN(horaFichaje)
                               WHEN tipoEntradaSalida = 1 THEN MAX(horaFichaje)
                           END,
                           '%H:%i'
                       ) AS hora
                FROM (
                    SELECT DATE(horaFichaje) AS fecha,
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
            nativeQuery = true
    )
    List<Object[]> findEntradasSalidasSemana(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fechaInicio") java.sql.Date fechaInicio,
            @Param("fechaFin") java.sql.Date fechaFin
    );

    /**
     * Fichajes manuales de usuario (procedencia 5) para un empleado y una fecha concreta.
     */
    @Query(
            value = """
                SELECT *
                FROM INTRANET_V3.AC_FICHAJES
                WHERE idCiaEmpleado = :idCiaEmpleado
                  AND DATE(horaFichaje) = :fecha
                  AND idProcedencia = 5
                  AND tipoFichaje IN (6, 7)
                ORDER BY tipoFichaje
                """,
            nativeQuery = true
    )
    List<AcFichajes> findFichajesManualesDia(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fecha") java.sql.Date fecha
    );

    @Query(
            value = """
                SELECT *
                FROM INTRANET_V3.AC_FICHAJES
                WHERE idCiaEmpleado = :idCiaEmpleado
                  AND DATE(horaFichaje) = :fecha
                  AND tipoFichaje IN (0, 1, 3, 6, 7)
                ORDER BY horaFichaje
                """,
            nativeQuery = true
    )
    List<AcFichajes> findFichajesDiaMisFichajes(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fecha") java.sql.Date fecha
    );

    /**
     * Método para obtener las observaciones de un empleado de un rango de tiempo
     */
    @Query(
            value = """
                SELECT f.horaFichaje, f.observaciones
                FROM AC_FICHAJES f
                INNER JOIN (
                    SELECT DATE(horaFichaje) AS dia, MAX(FechaModiUsuario) AS max_modi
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
                """,
            nativeQuery = true
    )
    List<Tuple> obtenerObservacionesPorEmpleadosYRangoTupla(
            @Param("empleado") Integer empleado,
            @Param("inicio") Date inicio,
            @Param("fin") Date fin
    );

    @Query(
            value = """
                SELECT f.*
                FROM AC_FICHAJES f
                WHERE f.idCiaEmpleado = :idCiaEmpleado
                  AND f.idProcedencia = :idProcedencia
                  AND f.tipoFichaje IN (0, 6) -- entradas (0) y entrada manual (6)
                  AND f.horaFichaje >= (NOW() - INTERVAL 2 DAY) -- ventana razonable para "ayer" (ajustable)
                  AND NOT EXISTS (
                      SELECT 1
                      FROM AC_FICHAJES s
                      WHERE s.idCiaEmpleado = f.idCiaEmpleado
                        AND s.idProcedencia = f.idProcedencia
                        AND s.horaFichaje > f.horaFichaje
                        AND s.tipoFichaje IN (1, 3, 7) -- salidas (1/3) y salida manual (7)
                  )
                ORDER BY f.horaFichaje ASC
                LIMIT 1
                """,
            nativeQuery = true
    )
    AcFichajes findEntradaAbiertaOnline(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("idProcedencia") Integer idProcedencia
    );

    /**
     * Último fichaje de un empleado (sin filtrar por día).
     */
    @Query(
            value = """
                SELECT *
                FROM INTRANET_V3.AC_FICHAJES
                WHERE idCiaEmpleado = :idCiaEmpleado
                ORDER BY horaFichaje DESC
                LIMIT 1
                """,
            nativeQuery = true
    )
    AcFichajes findUltimoFichajeGlobal(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(
            value = """
                SELECT *
                FROM INTRANET_V3.AC_FICHAJES
                WHERE idCiaEmpleado = :idCiaEmpleado
                  AND horaFichaje <= NOW()
                ORDER BY horaFichaje DESC
                LIMIT 1
                """,
            nativeQuery = true
    )
    AcFichajes findUltimoFichajeGlobalHastaAhora(@Param("idCiaEmpleado") Integer idCiaEmpleado);





    /**
     * Primera entrada del día actual para un empleado (entradas 0 y 6).
     */
    @Query(
            value = """
        SELECT *
        FROM INTRANET_V3.AC_FICHAJES
        WHERE idCiaEmpleado = :idCiaEmpleado
          AND tipoFichaje IN (0, 6)
          AND horaFichaje >= CURDATE()
          AND horaFichaje < (CURDATE() + INTERVAL 1 DAY)
        ORDER BY horaFichaje ASC
        LIMIT 1
        """,
            nativeQuery = true
    )
    AcFichajes findPrimeraEntradaHoy(@Param("idCiaEmpleado") Integer idCiaEmpleado);


    /**
     * Primera entrada (0/6) de AYER para un empleado.
     */
    @Query(
            value = """
                SELECT *
                FROM INTRANET_V3.AC_FICHAJES
                WHERE idCiaEmpleado = :idCiaEmpleado
                  AND DATE(horaFichaje) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)
                  AND tipoFichaje IN (0, 6)
                ORDER BY horaFichaje ASC
                LIMIT 1
                """,
            nativeQuery = true
    )
    AcFichajes findPrimeraEntradaAyer(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Último fichaje de AYER para un empleado.
     */
    @Query(
            value = """
        SELECT *
        FROM INTRANET_V3.AC_FICHAJES
        WHERE idCiaEmpleado = :idCiaEmpleado
          AND DATE(horaFichaje) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)
        ORDER BY horaFichaje DESC
        LIMIT 1
        """,
            nativeQuery = true
    )
    AcFichajes findUltimoFichajeAyer(@Param("idCiaEmpleado") Integer idCiaEmpleado);



}

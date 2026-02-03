package es.futurespace.intranet.repository.solicitudes;

import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;

@Repository
@Transactional
public interface SolicitudesSobreesfuerzoRepository extends JpaRepository<EmDiasSobreesfuerzo, Integer> {

    /**
     * Consulta si la solicitud con el codigo de solicitud especificado existe en BBDD
     *
     * @return EmDiasSobreesfuerzo
     **/
    @Query(value = "SELECT ss FROM EmDiasSobreesfuerzo ss WHERE ss.idSolicitudSE = :idSolicitudSE")
    EmDiasSobreesfuerzo getSolicitudSobreesfuerzoById(@Param("idSolicitudSE") Integer idSolicitudSE);

    /**
     * Consulta todas las solicitudes con el estado especificado
     **/
    @Query(value = "SELECT ss FROM EmDiasSobreesfuerzo ss WHERE ss.idEstado = :idEstado")
    List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoByIdEstado(@Param("idEstado") Integer idEstado);

    /**
     * Consulta todas las solicitudes por administración ordenadas por fecha de alta
     **/
    @Query(value = """
            SELECT ss FROM EmDiasSobreesfuerzo ss WHERE \
            (CAST(ss.idCiaEmpleado as string) LIKE %:textFilter% OR \
            CONCAT(ss.empleado.nombre, ' ', ss.empleado.primerApellido) LIKE %:textFilter% )\
             ORDER BY ss.fechaAlta DESC\
            """)
    Page<EmDiasSobreesfuerzo> getAllSolicitudesByAdminOrderByFechaAlta(Pageable pageable,
                                                                       @Param("textFilter") String textFilter);

    /**
     * Consulta todas las solicitudes por mánager ordenadas por fecha de alta
     **/
    @Query(value = """
            SELECT ss FROM EmDiasSobreesfuerzo ss WHERE ss.idCiaSolicitor =:idCiaEmpleado AND \
            (CAST(ss.idCiaEmpleado as string) LIKE %:textFilter% OR ss.empleado.nombre LIKE %:textFilter% OR \
             ss.empleado.nombre LIKE %:textFilter% )\
            ORDER BY ss.fechaAlta DESC\
            """)
    Page<EmDiasSobreesfuerzo> getAllSolicitudesByManagerOrderByFechaAlta(Pageable pageable,
                                                                         @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                         @Param("textFilter") String textFilter);

    /**
     * Actualiza los datos de la solicitud
     **/
    @Modifying
    @Query(value = """
            UPDATE EmDiasSobreesfuerzo ss SET ss.idEstado = :idEstado, ss.fechaModi = :fechaModi, \
            ss.idCiaUsuarioModi = :idCiaUsuarioModi, ss.observaciones = :observaciones WHERE ss.idSolicitudSE = :idSol\
            """)
    Integer updateSolicitudSobreesfuerzo(@Param("idEstado") Integer idEstado, @Param("fechaModi") Timestamp fechaModi, @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi, @Param("idSol") Integer idSol, @Param("observaciones") String observaciones);

    @Query(value = """ 
            SELECT d FROM EmDiasSobreesfuerzo d
            JOIN EmEmpleados e ON d.idCiaEmpleado = e.idCiaEmpleado
            WHERE d.idEstado = 2 AND e.fechaBajaCia IS NULL
            """)
    List<EmDiasSobreesfuerzo> listaDiasSobreesfuerzoValidados();

    @Modifying
    @Query(value = """
            UPDATE EmDiasSobreesfuerzo d SET d.fechaCaducidad = :fechaCaducidad WHERE d.idSolicitudSE = :idSolicitudSE
            """)
    void updateFechaCaducidadSobreesfuerzo(@Param("idSolicitudSE") Integer idSolicitudSE, @Param("fechaCaducidad") Date fechaCaducidad);

    @Query(value = """
            SELECT d FROM EmDiasSobreesfuerzo d WHERE d.idCiaEmpleado = :idCiaEmpleado AND d.diasPorConsumir > 0
             AND idEstado = 2 ORDER BY d.fechaCaducidad
            """)
    List<EmDiasSobreesfuerzo> getSolicitudesSEConDias(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = """
            SELECT d FROM EmDiasSobreesfuerzo d WHERE d.idCiaEmpleado = :idCiaEmpleado AND d.diasPorConsumir > 0
             AND idEstado = 2 AND d.fechaCaducidad >= :fecha ORDER BY d.fechaCaducidad
            """)
    List<EmDiasSobreesfuerzo> getSolicitudesSEConDiasFechaValida(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                @Param("fecha") Date fecha);

    @Query(value = """
            SELECT d FROM EmDiasSobreesfuerzo d WHERE d.idCiaEmpleado = :idCiaEmpleado
             AND idEstado = 2 AND d.fechaCaducidad >= :fecha ORDER BY d.fechaCaducidad
            """)
    List<EmDiasSobreesfuerzo> getSolicitudesSEFechaValidaParaCancelar(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                 @Param("fecha") Date fecha);


    @Query(value = """
            SELECT d FROM EmDiasSobreesfuerzo d WHERE d.idCiaEmpleado = :idCiaEmpleado AND d.diasPorConsumir < d.numeroDias
            ORDER BY d.idSolicitudSE DESC
            """)
    List<EmDiasSobreesfuerzo> getSolicitudesSEDiasConsumidos(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = """
            SELECT SUM(d.diasPorConsumir) FROM EmDiasSobreesfuerzo d WHERE d.idEstado = 2 AND idCiaEmpleado = :idCiaEmpleado
            """)
    Integer sumaDiasSobreesfuerzoValidados(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = """
            SELECT d FROM EmDiasSobreesfuerzo d WHERE idCiaEmpleado = :idCiaEmpleado
            """)
    List<EmDiasSobreesfuerzo> getSolicitudesSEByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);


}

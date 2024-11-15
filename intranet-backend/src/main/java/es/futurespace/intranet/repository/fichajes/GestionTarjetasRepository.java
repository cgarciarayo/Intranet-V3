package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.utils.constants.TarjetasConstants;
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
public interface GestionTarjetasRepository extends JpaRepository<AcTarjetas, Integer> {

    /**
     * Obtiene una tarjeta de visita por su tarjeta
     * @param tarjeta tarjeta
     * @return AcTarjetas
     */
    AcTarjetas findByTarjetaLike(String tarjeta);

    /**
     * Obtiene una tarjeta según por id del usuario externo
     * @param idUsuario Identificador del usuario
     * @return AcTarjetas
     */
    @Query("SELECT t FROM AcTarjetas t WHERE t.idUsuario = :idUsuario")
    AcTarjetas obtenerTarjetaPorIdUsuarioExterno(@Param("idUsuario") Integer idUsuario);

    /**
     * Obtiene una tarjeta según el idCia del empleado
     * @param idCiaEmpleado Identificador del empleado
     * @return AcTarjetas
     */
    @Query("SELECT t FROM AcTarjetas t WHERE t.idCiaEmpleado = :idCiaEmpleado")
    AcTarjetas obtenerTarjetaPorIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Obtiene la lista de tarjetas de usuarios externos activos en el momento de la consulta
     * @return lista de tarjetas
     */
    @Query("""
            SELECT t FROM AcTarjetas t WHERE (t.idUsuario IS NOT NULL) AND \
            (t.fechaBajaTarjeta IS NULL OR t.fechaBajaTarjeta > CURRENT_DATE)\
            """)
    List<AcTarjetas> obtenerTarjetasUsuariosExternosActivos();

    /**
     * Obtiene la lista de tarjetas de empleados activos en el momento de la consulta
     * @return lista de tarjetas
     */
    @Query("""
            SELECT t FROM AcTarjetas t WHERE (t.idCiaEmpleado IS NOT NULL) AND \
            (t.fechaBajaTarjeta IS NULL OR t.fechaBajaTarjeta > CURRENT_DATE)\
            """)
    List<AcTarjetas> obtenerTarjetasEmpleadosActivos();

    /**
     * Obtiene una lista con los registros de usuarios externos cuya fecha de baja sea inferior a la fecha actual
     * esto se interpreta como que han caducado las tarjetas temporales
     *
     * @return lista de tarjetas
     */
    /*@Query(value = "SELECT * FROM AC_TARJETAS WHERE fechaBajaTarjeta < CURRENT_TIMESTAMP AND tipoTarjeta = 0",
            nativeQuery = true)
    List<AcTarjetas> obtenerTarjetasUsuarioExternoCaducadas();*/
    @Query("SELECT a FROM AcTarjetas a WHERE a.fechaBajaTarjeta < CURRENT_TIMESTAMP AND a.tipoTarjeta = '"+ TarjetasConstants.TIPO_TARJETA_0+"'")
    List<AcTarjetas> obtenerTarjetasUsuarioExternoCaducadas();

    /**
     * Obtiene las tarjetas de los empleados cuya fechaBajaCia sea inferior a la fecha actual
     * @return lista de tarjetas
     */
    /*@Query(value = "SELECT act.* FROM AC_TARJETAS as act INNER JOIN EM_EMPLEADOS as em " +
            "on act.idCiaEmpleado=em.idCiaEmpleado WHERE fechaBajaCia < CURRENT_DATE", nativeQuery = true)
    List<AcTarjetas> obtenerTarjetasEmpleadosBaja();*/
    @Query("""
            SELECT act FROM AcTarjetas act INNER JOIN EmEmpleados em \
            on act.idCiaEmpleado=em.idCiaEmpleado WHERE em.fechaBajaCia < CURRENT_DATE\
            """)
    List<AcTarjetas> obtenerTarjetasEmpleadosBaja();

    /**
     * Obtiene el identificador del usuario más reciente generado con tarjeta
     * @return identificador
     */
    @Query("SELECT MAX(ac.idUsuario) FROM AcTarjetas ac ")
    Integer obtenerUltimoUsuarioGenerado();

    @Modifying
    @Query(value = """
            UPDATE AcTarjetas t SET t.tipoTarjeta = :tipoTarjeta, t.descripcion = :descripcion, \
            t.idCiaUsuarioModi=:idCiaUsuarioModi,\
            t.fechaBajaTarjeta=:fechaBajaTarjeta\
             WHERE t.idUsuario = :idUsuario\
            """)
    void actualizarTarjetaUsuarioExterno(@Param("idUsuario") Integer idUsuario, @Param("tipoTarjeta") String tipoTarjeta,
                                         @Param("descripcion") String descipcion, @Param("fechaBajaTarjeta") Date fechaBajaTarjeta,
                                         @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Query(value = """
            UPDATE AcTarjetas t SET t.tarjeta = :tarjeta, t.descripcion = :descripcion, \
            t.fechaAltaTarjeta=:fechaAltaTarjeta,\
            t.idCiaUsuarioModi=:idCiaUsuarioModi,\
            t.procedencia=:procedencia,\
            t.accesoCPD=:accesoCPD,\
            t.accesoAlmacen=:accesoAlmacen\
             WHERE t.idCiaEmpleado = :idCiaEmpleado\
            """)
    void actualizarTajetaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("tarjeta") String tarjeta,
                                  @Param("descripcion") String descipcion, @Param("fechaAltaTarjeta") Date fechaAltaTarjeta,
                                  @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi, @Param("procedencia") String procedencia,
                                  @Param("accesoCPD") boolean accesoCPD, @Param("accesoAlmacen") boolean accesoAlmacen);

}

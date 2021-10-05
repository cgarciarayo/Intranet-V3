package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcTarjetas;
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
public interface GestionTarjetasRepository  extends JpaRepository<AcTarjetas, Integer> {

    //Obtiene una tarjtea de visita por su tarjeta
    AcTarjetas findByTarjetaLike(String tarjeta);

    //Obtiene una tarjeta según el id del usuario externo
    @Query("SELECT t FROM AcTarjetas t WHERE t.idUsuario = :idUsuario")
    AcTarjetas findExternalUserCardById(@Param("idUsuario") Integer idUsuario);

    //Obtiene una tajeta según el idCia del empleado
    @Query("SELECT t FROM AcTarjetas t WHERE t.idCiaEmpleado = :idCiaEmpleado")
    AcTarjetas findEmployeeCardByIdCia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    //Obtiene una tajeta según el id de la tarjeta en la tabla AC_TARJETA
    @Query("SELECT t FROM AcTarjetas t WHERE t.idCiaEmpleado = :id")
    AcTarjetas getEmployeeCardById(@Param("id") Integer id);

    // Obtiene la lista de tarjetas de usuarios externos activos en el momento de la consulta
    @Query("SELECT t FROM AcTarjetas t WHERE (t.idUsuario IS NOT NULL) AND " +
            "(t.fechaBajaTarjeta IS NULL OR t.fechaBajaTarjeta > CURRENT_DATE)")
    List<AcTarjetas> getAllActiveExternalUserCards();

    // Obtiene la lista de tarjetas de empleados activos en el momento de la consulta
    @Query("SELECT t FROM AcTarjetas t WHERE (t.idCiaEmpleado IS NOT NULL) AND " +
            "(t.fechaBajaTarjeta IS NULL OR t.fechaBajaTarjeta > CURRENT_DATE)")
    List<AcTarjetas> getAllActiveEmployeeCards();

    @Modifying
    @Query(value = "UPDATE AcTarjetas t SET t.tipoTarjeta = :tipoTarjeta, t.descripcion = :descripcion, " +
            "t.idCiaUsuarioModi=:idCiaUsuarioModi,"+ "t.fechaBajaTarjeta=:fechaBajaTarjeta"+
            " WHERE t.idUsuario = :idUsuario")
    void updateExternalUserCard(@Param("idUsuario") Integer idUsuario, @Param("tipoTarjeta") String tipoTarjeta,
                                @Param("descripcion") String descipcion, @Param("fechaBajaTarjeta") Date fechaBajaTarjeta,
                                @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Query(value = "UPDATE AcTarjetas t SET t.tarjeta = :tarjeta, t.descripcion = :descripcion, " +
            "t.fechaAltaTarjeta=:fechaAltaTarjeta," + "t.idCiaUsuarioModi=:idCiaUsuarioModi,"+
            "t.procedencia=:procedencia," + "t.accesoCPD=:accesoCPD," + "t.accesoAlmacen=:accesoAlmacen" +
            " WHERE t.idCiaEmpleado = :idCiaEmpleado")
    void updateEmployeeCard(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("tarjeta") String tarjeta,
                                @Param("descripcion") String descipcion, @Param("fechaAltaTarjeta") Date fechaAltaTarjeta,
                                @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi, @Param("procedencia") String procedencia,
                                @Param("accesoCPD") boolean accesoCPD, @Param("accesoAlmacen") boolean accesoAlmacen);

    //Obtiene una lista con los registros de usuarios externos cuya fecha de baja sea inferior a la fecha actual
    //esto se interpreta como que han caducado las tarjetas temporales
    @Query(value = "SELECT * FROM AC_TARJETAS WHERE CAST(fechaBajaTarjeta AS DATE)"+
            " < CAST(CURRENT_TIMESTAMP AS DATE) AND tipoTarjeta = 0",
            nativeQuery = true)
    List<AcTarjetas> findAllExpiredCardsForCurrentTimestamp();

    //Obtiene las tarjetas de los empleados cuya fechaBajaCia sea inferior a la fecha actual
    @Query(value = "SELECT act.* FROM AC_TARJETAS as act INNER JOIN EM_EMPLEADOS as em " +
            "on act.idCiaEmpleado=em.idCiaEmpleado WHERE fechaBajaCia < CURRENT_DATE", nativeQuery = true)
    List<AcTarjetas> findCardsOfDischargedEmployees();

    @Query( "SELECT MAX(ac.idUsuario) FROM AcTarjetas ac ")
    Integer getLastGenerateUserId();
}

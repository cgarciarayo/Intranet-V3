package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface GestionTarjetasRepository  extends JpaRepository<AcTarjetas, Integer> {

    //Obtiene una tarjtea de visita por su tarjeta
    AcTarjetas findByTarjetaLike(String tarjeta);

    @Query("SELECT t FROM AcTarjetas t WHERE t.idUsuario = :id")
    AcTarjetas findExternalUserCardById(@Param("id") Integer id);

    @Query("SELECT t FROM AcTarjetas t WHERE t.idCiaEmpleado = :id")
    AcTarjetas findEmployeeCardByIdCia(@Param("id") Integer idCia);

    @Query("SELECT t FROM AcTarjetas t WHERE t.idCiaEmpleado = :id")
    AcTarjetas getEmployeeCardById(@Param("id") Integer id);

    // Obtiene la lista de usuarios externos activos en el momento de la consulta
    @Query("SELECT t FROM AcTarjetas t WHERE (t.idUsuario IS NOT NULL) AND (t.fechaBajaTarjeta IS NULL OR t.fechaBajaTarjeta > CURRENT_DATE)")
    List<AcTarjetas> getAllActiveExternalUserCards();

    @Query("SELECT t FROM AcTarjetas t WHERE (t.idCiaEmpleado IS NOT NULL) AND (t.fechaBajaTarjeta IS NULL OR t.fechaBajaTarjeta > CURRENT_DATE)")
    List<AcTarjetas> getAllActiveEmployeeCards();

    @Modifying
    @Query(value = "UPDATE AcTarjetas t SET t.tipoTarjeta = :tipoTarjeta, " +
            "t.idCiaUsuarioModi=:idCiaUsuarioModi, "+ "t.fechaBajaTarjeta=:fechaBajaTarjeta"+
            " WHERE t.idUsuario = :idUsuario")
    void updateExternalUserCard(@Param("idUsuario") Integer idUsuario,
                             @Param("tipoTarjeta") String tipoTarjeta,
                         @Param("fechaBajaTarjeta") Date fechaBajaTarjeta,
                             @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    //Obtiene una lista con los registros de usuarios externos cuya fecha de baja sea inferior a la fecha actual
    //esto se interpreta como que han caducado las tarjetas temporales
    @Query(value = "SELECT * FROM INTRANET_V3.AC_TARJETAS WHERE fechaBajaTarjeta < CURRENT_TIMESTAMP AND tipoTarjeta = 0",
            nativeQuery = true)
    List<AcTarjetas> findAllExpiredCardsForCurrentTimestamp();

    @Query("SELECT t FROM AcTarjetas t WHERE t.idUsuario = :idUsuario")
    AcTarjetas findByIdUsuario(@Param("idUsuario") Integer idUsuario);
}

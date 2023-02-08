package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public interface AlarmasRepository extends JpaRepository<AlAlarmas, Integer> {
    @Query("SELECT alarma FROM AlAlarmas alarma WHERE (alarma.fechaBaja IS NULL) AND (alarma.periodicidad > 0)")
    Page<AlAlarmas> findAllActivas(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    List<AlAlarmas> findByEstado(Boolean estado);

    @Query("SELECT alarma FROM AlAlarmas alarma")
    Page<AlAlarmas> findAllAlarmas(Pageable pageable, @Param("userTextFilter") String userTextFilter);
    @Modifying
    @Transactional
    @Query(value = "UPDATE AlAlarmas al SET al.nombre = :nombre, " +
            "al.periodicidad = :periodicidad, " +
            "al.descripcion = :descripcion, " +
            "al.columnasEmail = :columnasEmail, " +
            "al.tipoNotificacion = :tipoNotificacion, " +
            "al.consulta = :consulta, " +
            "al.fechaInicio = :fechaInicio," +
            "al.asunto = :asunto, " +
            "al.plantilla = :plantilla, " +
            "al.columnasEmail = :columnasEmail, " +
            "al.tipoAlarma = :tipoAlarma, " +
            "al.estado = :estado, " +
            "al.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE al.idAlarma = :idAlarma")
    void updateAlarma(@Param("nombre") String nombre,
                      @Param("periodicidad") Integer periodicidad,
                      @Param("descripcion") String descripcion,
                      @Param("columnasEmail") Integer columnasEmail,
                      @Param("tipoNotificacion") String tipoNotificacion,
                      @Param("consulta") String consulta,
                      @Param("asunto") String asunto,
                      @Param("fechaInicio") Date fechaInicio,
                      @Param("plantilla") String plantilla,
                      @Param("tipoAlarma") Boolean tipoAlarma,
                      @Param("estado") Boolean estado,
                      @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi,
                      @Param("idAlarma") Integer idAlarma);

    @Modifying
    @Transactional
    @Query(value = "UPDATE AlAlarmas al SET " +
            "al.fechaBaja = :fechaBaja, " +
            "al.idCiaUsuarioBaja = :idCiaUsuarioBaja, " +
            "al.estado = false " +
            "WHERE al.idAlarma = :idAlarma")
    void dischargeAlarma(@Param("fechaBaja") Date fechaBaja,
                         @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja,
                         @Param("idAlarma") Integer idAlarma);

    boolean existsByNombre(String nombre);
}

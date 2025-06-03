package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.dto.rentabilidad.RtEjecucionesRentApiDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;

public interface EquiposTrabajoApiRepository extends JpaRepository<PrEquiposTrabajo, Integer> {
    Page<PrEquiposTrabajo> findAll(Pageable pageable);

    //Por ids
    PrEquiposTrabajo findByIdEquipoTrabajo(Integer id);
    Page<PrEquiposTrabajo> findByIdCiaEmpleado(Integer id, Pageable pageable);
    Page<PrEquiposTrabajo> findByIdProyecto(Integer id, Pageable pageable);

    //Por fechas previas o posteriores de alta y modificacion
    //Por fecha de alta e id de usuario alta
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaAlta >=:inicio AND rt.idCiaUsuarioAlta = :idCiaUsuarioAlta")
    Page<PrEquiposTrabajo> findByFechaAltaAndIdAlta(@Param("inicio") Date inicio, @Param("idCiaUsuarioAlta") Integer idCiaUsuarioAlta, Pageable page);

    //Por fecha de modi e id de usuario modi
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaModi >=:inicio AND rt.idCiaUsuarioModi = :idCiaUsuarioModi")
    Page<PrEquiposTrabajo> findByFechaModiAndIdModi(@Param("inicio")Date inicio, @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi, Pageable page);

    //Por fecha de alta
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaAlta >=:inicio AND rt.fechaAlta <=:fin")
    Page<PrEquiposTrabajo> findByFechaAlta(@Param("inicio")Date inicio, @Param("fin") Date fin, Pageable page);

    //Por fecha de modi
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaModi >=:inicio AND rt.fechaModi <=:fin")
    Page<PrEquiposTrabajo> findByFechaModi(@Param("inicio")Date inicio, @Param("fin") Date fin, Pageable page);

    //Posterior fecha de alta
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaAlta >=:fecha")
    Page <PrEquiposTrabajo> findByFechaAltaPosterior(@Param("fecha")Date fecha, Pageable page);

    //Previo fecha de alta
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaAlta <=:fecha")
    Page<PrEquiposTrabajo> findByFechaAltaPrevia(@Param("fecha")Date fecha, Pageable page);

    //Posterior fecha de modi
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaModi >=:fecha")
    Page<PrEquiposTrabajo> findByFechaModiPosterior(@Param("fecha")Date fecha, Pageable page);

    //Previo fecha de mod
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaModi <=:fecha")
    Page<PrEquiposTrabajo> findByFechaModiPrevia(@Param("fecha")Date fecha, Pageable page);

    //Por fechas de fin
    //Por fecha de alta
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaFin >=:inicio AND rt.fechaFin <=:fin")
    Page<PrEquiposTrabajo> findByFechaFin(@Param("inicio")Date inicio, @Param("fin") Date fin, Pageable page);

    //Posterior fecha de modi
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaModi >=:fecha")
    Page<PrEquiposTrabajo> findByFechaFinPosterior(@Param("fecha")Date fecha, Pageable page);

    //Previo fecha de mod
    @Query("SELECT rt FROM PrEquiposTrabajo rt WHERE rt.fechaModi <=:fecha")
    Page<PrEquiposTrabajo> findByFechaFinPrevia(@Param("fecha")Date fecha, Pageable page);

    //---ESCRITURA
    @Transactional
    @Modifying
    @Query("UPDATE PrEquiposTrabajo rt SET rt.idProyecto = :#{#ejecucion.idProyecto}, rt.idCiaEmpleado = :#{#ejecucion.idCiaEmpleado}, rt.dedicacion = :#{#ejecucion.dedicacion}, rt.fechaFin = :#{#ejecucion.fechaFin}, rt.fechaInicio = :#{#ejecucion.fechaInicio}, rt.estado = :#{#ejecucion.estado}, rt.idCiaUsuarioModi = :idModi, rt.fechaModi = :fechaModi " +
            "WHERE rt.idCiaUsuarioModi = :id AND rt.fechaModi >= :fecha")
    int updateByIdAndFecha(@Param("idModi") Integer idModi, @Param("fechaModi") Date fechaModi, @Param("id") Integer id, @Param("fecha") Date fecha, @Param("ejecucion") PrEquiposTrabajo equiposTrabajo);
}

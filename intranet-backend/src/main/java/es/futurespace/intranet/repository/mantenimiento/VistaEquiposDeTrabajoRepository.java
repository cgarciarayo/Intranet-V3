package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface VistaEquiposDeTrabajoRepository extends JpaRepository<PrEquiposTrabajo, Long> {

    List<PrEquiposTrabajo> findByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT et FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado AND et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p WHERE p.fechaInicio >= :fechaInicio AND p.fechaFin <= :fechaFin)")
    List<PrEquiposTrabajo> findEquiposTrabajoByEmpleadoAndFechasInicioFin(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fechaInicio")   java.sql.Date fechaInicio,
            @Param("fechaFin")      java.sql.Date fechaFin);

    @Query("SELECT et FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado AND et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p WHERE p.fechaInicio >= :fechaInicio)")
    List<PrEquiposTrabajo> findEquiposTrabajoByEmpleadoAndFechaInicio(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fechaInicio")   java.sql.Date fechaInicio);


}

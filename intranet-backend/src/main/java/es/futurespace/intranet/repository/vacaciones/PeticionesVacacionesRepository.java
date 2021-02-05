package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.EmSolicitudesVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface PeticionesVacacionesRepository extends JpaRepository<EmSolicitudesVacaciones, Integer> {

    @Query(value = "SELECT * FROM EmSolicitudesVacaciones " +
            "WHERE(idCiaEmpleado = :idCiaEmpleado) AND YEAR(fechaAlta) = :year", nativeQuery = true)
    List<EmSolicitudesVacaciones> findRequestHollidayCurrentYear(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("year") String year);

    @Query(value = "SELECT em FROM EmSolicitudesVacaciones em " +
            "WHERE(em.idCiaEmpleado = :idCiaEmpleado)")
    List<EmSolicitudesVacaciones> findByIdCiaEmpleado(@Param("idCiaEmpleado")Integer idCiaEmpleado);

    @Query(value = "SELECT pa from EmSolicitudesVacaciones pa WHERE " +
            "pa.fechaInicio >= :fInicio AND pa.fechaFin <= :fFin " +
            "AND pa.idCiaEmpleado IN (:idsCiaEmpleado)" +
            "AND pa.idEstadoVacaciones.id IN (:idsEstados) " +
            "ORDER BY pa.empleado.idCiaEmpleado, pa.fechaInicio")
    List<EmSolicitudesVacaciones> findPeticionesByDateAndByEmployees(@Param("idsCiaEmpleado")List<Integer> idsCiaEmpleado, @Param("fInicio") java.sql.Date fInicio, @Param("fFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);

    @Query(value = "SELECT pa from EmSolicitudesVacaciones pa WHERE " +
            "pa.fechaInicio >= :fechaInicio AND pa.fechaFin <= :fechaFin " +
            "AND pa.idEstadoVacaciones.id IN (:idsEstados) " +
            "ORDER BY pa.empleado.idCiaEmpleado, pa.fechaInicio")
    List<EmSolicitudesVacaciones> findAllPeticionesOfAllEmployeesByDate(@Param("fechaInicio") java.sql.Date fInicio, @Param("fechaFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);


    //VALIDACION
    @Query(value = "SELECT em from EmSolicitudesVacaciones em WHERE em.idEstadoVacaciones = 10 " +
            //TODO :"AND em.idCiaEmpleado IN (SELECT et.idCiaEmpleado FROM PrEquiposTrabajo et" +
            //"WHERE et.idProyecto IN (SELECT pr.ID_PROYECTO FROM Proyecto pr WHERE pr.ID_RESPONSABLE_PR = :idCiaPL))" +
            "ORDER BY em.fechaAlta desc, em.fechaInicio")
    List<EmSolicitudesVacaciones> findSolicitudesPorPL(@Param("idCiaPL")Integer idCiaPL);


    @Query(value = "SELECT em from EmSolicitudesVacaciones em WHERE em.idEstadoVacaciones IN (10,11,12,16,18) " +
            "GROUP BY em.idEstadoVacaciones " +
            "ORDER BY em.fechaAlta desc, em.fechaInicio")
    List<EmSolicitudesVacaciones> findSolicitudesPorRRHH();

    @Query(value = "DELETE from VcSolicitudesVacacionesProyecto vc WHERE vc.idSolicitudesVacaciones = :idSolicitudesVacaciones ")
        // TODO: "AND vc.idProyecto IN (SELECT pr.id FROM Proyecto pr WHERE pr.ID_RESPONSABLE_PR = :idCiaPL)")
    void deleteSolicitudesProyecto(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones);
    //void deleteSolicitudesProyecto(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones, @Param("idCiaPL") Integer idCiaPL);

    @Query(value = "SELECT vc.idProyecto from VcSolicitudesVacacionesProyecto vc WHERE vc.idSolicitudesVacaciones = :idSolicitudesVacaciones ")
    List<Integer> findProyectosPorSolicitudes(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones);

    @Modifying
    @Transactional
    @Query(value = "UPDATE EmSolicitudesVacaciones em SET em.descripcion = :descripcion, " +
            "em.idEstadoVacaciones = :idEstadoVacaciones, " +
            "em.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE em.idSolicitudesVacaciones = :idSolicitudesVacaciones")
    void updateEstadoVacaciones(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones,
                                @Param("idEstadoVacaciones") Integer idEstadoVacaciones,
                                @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi,
                                @Param("descripcion") String descripcion);
}


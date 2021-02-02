package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface PeticionesVacacionesRepository extends JpaRepository<EmPeticionesVacaciones, Integer> {

    @Query(value = "SELECT * FROM EM_PETICIONES_VACACIONES " +
            "WHERE(idCiaEmpleado = :idCiaEmpleado) AND YEAR(fechaAlta) = :year", nativeQuery = true)
    List<EmPeticionesVacaciones> findRequestHollidayCurrentYear(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("year") String year);

    List<EmPeticionesVacaciones> findByIdCiaEmpleado(Integer idCiaEmpleado);

    @Query(value = "SELECT pa from EmPeticionesVacaciones pa WHERE " +
            "pa.fechaInicio >= :fInicio AND pa.fechaFin <= :fFin " +
            "AND pa.idCiaEmpleado IN (:idsCiaEmpleado)" +
            "AND pa.idEstadoVacaciones.id IN (:idsEstados) " +
            "ORDER BY pa.empleado.idCiaEmpleado, pa.fechaInicio")
    List<EmPeticionesVacaciones> findPeticionesPorFechasYEmpleados(@Param("idsCiaEmpleado")List<Integer> idsCiaEmpleado, @Param("fInicio") java.sql.Date fInicio, @Param("fFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);

    @Query(value = "SELECT pa from EmPeticionesVacaciones pa WHERE " +
            "pa.fechaInicio >= :fInicio AND pa.fechaFin <= :fFin " +
            "AND pa.idEstadoVacaciones.id IN (:idsEstados) " +
            "ORDER BY pa.empleado.idCiaEmpleado, pa.fechaInicio")
    List<EmPeticionesVacaciones> findPeticionesPorFechas(@Param("fInicio") java.sql.Date fInicio, @Param("fFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);


}

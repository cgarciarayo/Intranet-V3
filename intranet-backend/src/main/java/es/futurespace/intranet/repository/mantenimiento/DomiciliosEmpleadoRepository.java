package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.utils.constants.EmpleadoConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
@Transactional
public interface DomiciliosEmpleadoRepository extends JpaRepository<EmDomiciliosEmpleado, Integer> {

    /**
     * OBTIENE EL DOMICIMILIO HABITUAL DE IUN EMPLEADO
     **/
    /*@Query(value = "SELECT * FROM EM_DOMICILIOS_EMPLEADO e WHERE e.idTipoDomicilio = 1 AND e.idCiaEmpleado = :idCiaEmpleado", nativeQuery = true)
    EmDomiciliosEmpleado getHabitualAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("SELECT e FROM EmDomiciliosEmpleado e WHERE e.idTipoDomicilio = "+ EmpleadoConstants.DOMICILIO_HABITUAL +" AND e.idCiaEmpleado = :idCiaEmpleado")
    EmDomiciliosEmpleado getHabitualAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * OBTIENE EL DOMICILIO PROVISIONAL DE UN EMPLEADO
     **/
    /*@Query(value = "SELECT * FROM EM_DOMICILIOS_EMPLEADO e WHERE e.idTipoDomicilio = 2 AND e.idCiaEmpleado = :idCiaEmpleado", nativeQuery = true)
    EmDomiciliosEmpleado getProvisionalAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("SELECT e FROM EmDomiciliosEmpleado e WHERE e.idTipoDomicilio = " +EmpleadoConstants.DOMICILIO_PROVISIONAL + " AND e.idCiaEmpleado = :idCiaEmpleado")
    EmDomiciliosEmpleado getProvisionalAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado);

}

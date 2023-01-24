package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface DomiciliosEmpleadoRepository extends JpaRepository<EmDomiciliosEmpleado, Integer> {

    /**
     * OBTIENE EL DOMICIMILIO HABITUAL DE IUN EMPLEADO
     **/
    @Query(value = "SELECT * FROM EM_DOMICILIOS_EMPLEADO e WHERE e.idTipoDomicilio = 1 AND e.idCiaEmpleado = :idCiaEmpleado", nativeQuery = true)
    EmDomiciliosEmpleado getHabitualAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * OBTIENE EL DOMICILIO PROVISIONAL DE UN EMPLEADO
     **/
    @Query(value = "SELECT * FROM EM_DOMICILIOS_EMPLEADO e WHERE e.idTipoDomicilio = 2 AND e.idCiaEmpleado = :idCiaEmpleado", nativeQuery = true)
    EmDomiciliosEmpleado getProvisionalAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * OBTIENE TODOS LOS DOMICILIOS DE UN EMPLEADO
     **/
    @Query(value = "SELECT * FROM EM_DOMICILIOS_EMPLEADO e where e.idCiaEmpleado = :idCiaEmpleado", nativeQuery = true)
    List<EmDomiciliosEmpleado> getAllAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * ACTUALIZA EL DOMICILIO DE UN EMPLEADO
     **/

    @Modifying
    @Query(value = "UPDATE EmDomiciliosEmpleado  e SET e.idCiaEmpleado = :idCiaEmpleado, e.idPais = :idPais, e.idProvincia = :idProvincia, " +
            "e.localidad = :localidad, e.codigoPostal = :codigoPostal," +
            "e.direccion = :direccion, e.fechaInicio = :fechaInicio, e.fechaFin = :fechaFin, e.idTipoDomicilio = :idTipoDomicilio, " +
            "e.fechaAlta = :fechaAlta," +
            "e.idCiaUsuarioAlta = :idCiaUsuarioAlta, e.fechaModi = :fechaModi, e.idCiaUsuarioModi = :idCiaUsuarioModi" +
            " WHERE e.idDomicilio = :idDomicilio")
    void updateAdress(@Param("idDomicilio") Integer idDomicilio,
                      @Param("idCiaEmpleado") Integer idCiaEmpleado,
                      @Param("idPais") Integer idPais,
                      @Param("idProvincia") Integer idProvincia,
                      @Param("localidad") String localidad,
                      @Param("codigoPostal") String codigoPostal,
                      @Param("direccion") String direccion,
                      @Param("fechaInicio") java.sql.Date fechaIncio,
                      @Param("fechaFin") java.sql.Date fechaFin,
                      @Param("idTipoDomicilio") Integer idTipoDomicilio,
                      @Param("fechaAlta") java.sql.Date fechaAlta,
                      @Param("idCiaUsuarioAlta") Integer idCiaUsuarioAlta,
                      @Param("fechaModi") java.sql.Date fechaModi,
                      @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

}
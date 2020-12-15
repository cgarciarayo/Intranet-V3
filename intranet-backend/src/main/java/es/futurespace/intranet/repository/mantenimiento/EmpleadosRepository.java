package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.sql.Date;
import java.util.List;

/**
 * Esta clase es el repository de Empleados que sirve de interfaz para realizar operaciones con la base de datos y la tabla
 * EM_EMPLEADOS
 */
@Repository
@Transactional
public interface EmpleadosRepository extends JpaRepository<EmEmpleados, Long> {

  EmEmpleados findByIdCiaEmpleado(Integer idCiaEmpleado);

  // Obtiene una lista de empleados en función del id del puesto
  @Query("SELECT new EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
          " FROM EmEmpleados e WHERE e.idPuesto = :idPuesto ORDER BY e.idCiaEmpleado")
  List<EmEmpleados> findEmpleadoByIdPuesto(@Param("idPuesto") Integer idPuesto);


  @Query("SELECT e FROM EmEmpleados e WHERE e.email = :email AND (e.fechaBajaCia is null OR e.fechaBajaCia >= CURDATE())")
  EmEmpleados findByEmailAndActive(@Param("email") String email);



  @Query("SELECT new EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM EmEmpleados e JOIN e.authorities  ea "
          + " WHERE (e.fechaBajaCia is NULL or e.fechaBajaCia >= :fechaActual) and (ea.idRol = :idRol) ORDER BY e.idCiaEmpleado ")
  List<EmEmpleados> findEmpleadosWithRol(@Param("fechaActual") Date fechaActual, @Param("idRol") Integer idRol);

  /**
   * Query para actualiar el numero de cuenta de un empleado
   * @param idEmpleadoCia - idEmpleadoCia del empleado al que se le quiere actualizar la cuenta
   * @param encriptada - Numero de cuenta del empleado encritpado con el algoritmo de encriptado para bbdd
   */
  @Modifying
  @Query("UPDATE EmEmpleados e SET e.cuentaBancaria =:encriptada  WHERE e.idCiaEmpleado =:idEmpleadoCia")
  void updateCuenta(@Param("idEmpleadoCia") Integer idEmpleadoCia, @Param("encriptada") String encriptada);


//
//  @Query("SELECT new EmEmpleados (e) FROM EmEmpleados e "
//          + " WHERE e.idPuesto not in (0,7,11) AND (e.fechaBajaCia is NULL or e.fechaBajaCia >= CURDATE())"
//          + " AND e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol not in (8))"
//          + " ORDER BY e.idCiaEmpleado ASC")
//  List<EmEmpleados> findEmpleadosRoles();

}

package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Empleado;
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
public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

  Empleado findByIdEmpleadoCia(Integer idEmpleadoCia);

  @Query("SELECT e FROM Empleado e WHERE e.email = :email AND (e.fechaBajaCia is null OR e.fechaBajaCia >= CURDATE())")
  Empleado findByEmailAndActive(@Param("email") String email);

  @Query("SELECT new Empleado (e.idEmpleadoCia, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM Empleado e WHERE e.puestos.abreviatura = 'PM' ORDER BY e.idEmpleadoCia")
  List<Empleado> findEmpleadosPM2();

  @Query("SELECT new Empleado (e.idEmpleadoCia, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM Empleado e JOIN e.authorities  ea "
          + " WHERE (e.fechaBajaCia is NULL or e.fechaBajaCia >= :fechaActual) and (ea.idRol = :idRol) ORDER BY e.idEmpleadoCia ")
  List<Empleado> findEmpleadosWithRol2(@Param("fechaActual") Date fechaActual, @Param("idRol") Integer idRol);

  /**
   * Query para actualiar el numero de cuenta de un empleado
   * @param idEmpleadoCia - idEmpleadoCia del empleado al que se le quiere actualizar la cuenta
   * @param encriptada - Numero de cuenta del empleado encritpado con el algoritmo de encriptado para bbdd
   */
  @Modifying
  @Query("UPDATE Empleado e SET e.numeroCuentaBancaria =:encriptada  WHERE e.idEmpleadoCia =:idEmpleadoCia")
  void updateCuenta(@Param("idEmpleadoCia") Integer idEmpleadoCia, @Param("encriptada") String encriptada);



  @Query("SELECT new Empleado (e) FROM Empleado e  "
          + " WHERE e.puestos not in (0,7,11) AND (e.fechaBajaCia is NULL or e.fechaBajaCia >= CURDATE())"
          + " ORDER BY e.idEmpleadoCia ASC")
  List<Empleado> findEmpleadosRoles();

}

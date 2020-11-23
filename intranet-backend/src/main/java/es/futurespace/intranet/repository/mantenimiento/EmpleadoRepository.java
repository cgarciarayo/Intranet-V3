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

@Repository
@Transactional
public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

  Empleado findByIdEmpleadoCia(Integer idEmpleadoCia);

  @Query("SELECT e FROM Empleado e WHERE e.email = :email AND (e.fechaBajaCia is null OR e.fechaBajaCia >= CURDATE())")
  Empleado findByEmailAndActive(@Param("email") String email);

  @Query("SELECT new Empleado (e.idEmpleadoCia, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM Empleado e WHERE e.puestos.abreviatura = 'PM' ORDER BY e.idEmpleadoCia")
  List<Empleado> findEmpleadosPM2();

  @Query("SELECT new Empleado (e.idEmpleadoCia, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM User u, Empleado  e JOIN u.authorities  ua "
          + " WHERE e.email = u.email and (e.fechaBajaCia is NULL or e.fechaBajaCia >= :fechaActual) and (ua.name = :role) ORDER BY e.idEmpleadoCia ")
  List<Empleado> findEmpleadosWithRol2(@Param("fechaActual") Date fechaActual, @Param("role") String role);

  //Actualiza el numero de cuenta del usuario logeado cogiendolo desde su email
  @Modifying
  @Query("UPDATE Empleado e SET e.numeroCuentaBancaria =:encriptada  WHERE e.email =:email")
  void updateCuenta(@Param("email") String email, @Param("encriptada") String encriptada);

}

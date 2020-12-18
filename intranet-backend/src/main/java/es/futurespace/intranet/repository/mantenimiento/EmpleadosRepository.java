package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface EmpleadosRepository extends JpaRepository<EmEmpleados, Integer> {

  ////////////////////////////////////////////////Revisado\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

  // Obtiene la lista de empleados activos en el momento de la consulta
  @Query("SELECT e FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE ")
  List<EmEmpleados> getAllEmpleadosActives();

  EmEmpleados findByIdCiaEmpleado(Integer idCiaEmpleado);

  // Obtiene el un empleado capado a través de su id Cia
  @Query(value = "Select new EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
          "FROM EmEmpleados e where e.idCiaEmpleado = :idCiaEmpleado ")
  EmEmpleados findByIdCiaEmpleadoLimited(@Param("idCiaEmpleado") Integer idCiaEmpleado);


  /////////////////////////////// Puestos \\\\\\\\\\\\\\\\\\\\\\\\\

  // Obtiene una lista de empleados en función del id del puesto
  @Query("SELECT new EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
          " FROM EmEmpleados e WHERE e.idPuesto = :idPuesto ORDER BY e.idCiaEmpleado")
  List<EmEmpleados> findEmpleadoByIdPuesto(@Param("idPuesto") Integer idPuesto);

  /////////////////////////////// Roles \\\\\\\\\\\\\\\\\\\\\\\\\\

  @Query("SELECT new EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
          " FROM EmEmpleados e JOIN e.authorities  ea WHERE (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE)" +
          " AND (ea.idRol = :idRol) ORDER BY e.idCiaEmpleado ")
  List<EmEmpleados> findEmpleadosWithIdRol(@Param("idRol") Integer idRol);

  // Obtiene la lista de empleados que no contiene el idRol indicado
  @Query("SELECT e FROM EmEmpleados e WHERE e.idPuesto NOT IN (0,7,11)" +
          " AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE )" +
          " AND e.idCiaEmpleado NOT IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere" +
          " WHERE ere.idRol IN (:idRol)) ORDER BY e.idCiaEmpleado ASC")
  List<EmEmpleados> findEmpleadosWithoutConsultedIdRol(@Param("idRol") Integer idRol);


  /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////


  @Query("SELECT e FROM EmEmpleados e WHERE e.email = :email AND (e.fechaBajaCia is null OR e.fechaBajaCia >= current_date)")
  EmEmpleados findByEmailAndActive(@Param("email") String email);


  @Modifying
  @Query("UPDATE EmEmpleados e SET e.cuentaBancaria =:encriptada  WHERE e.idCiaEmpleado =:idEmpleadoCia")
  void updateCuenta(@Param("idEmpleadoCia") Integer idEmpleadoCia, @Param("encriptada") String encriptada);


  ////SIRVE PARA OBTENER SOLO LOS MANAGERS
  @Query("SELECT DISTINCT er.idCiaEmpleado FROM EmRolesEmpleado er"
          + " WHERE er.idRol = 6 "
          + "AND er.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmEmpleados ere WHERE ere.fechaBajaCia is NULL)"
          + " ORDER BY er.idCiaEmpleado ")
  List<Integer> findIdManager();

  //Devuelve todos los empleados correspondientes a un manager que recibe el id del manager o managers por parametro (para listado de empleados de manager)
  @Query("SELECT e.idCiaEmpleado FROM EmEmpleados  e WHERE e.idCiaManager IN (:ids) AND e.fechaBajaCia is NULL ORDER BY e.idCiaEmpleado")
  List<Integer> empleadosDeManagers(@Param("ids") List<Integer> ids);

  @Query("SELECT e.idCiaEmpleado from EmEmpleados e WHERE e.idCiaManager IN(:id) AND (e.fechaBajaCia is NULL)")
  List<Integer> findEmpleadoByIdCiaManager(@Param("id") Integer id);

  @Query("SELECT e FROM EmEmpleados e WHERE e.idPuesto not in (0,7,11) AND (e.fechaBajaCia is NULL or e.fechaBajaCia >= CURDATE())"
          + " AND e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol not in (8))"
          + " ORDER BY e.idCiaEmpleado ASC")
  List<EmEmpleados> findEmpleadosWithMoreThanUserRole();




}

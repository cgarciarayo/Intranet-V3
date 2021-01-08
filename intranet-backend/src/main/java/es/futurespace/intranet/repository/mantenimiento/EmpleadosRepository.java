package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.lang.annotation.Native;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface EmpleadosRepository extends JpaRepository<EmEmpleados, Integer> {

  ////////////////////////////////////////////////Revisado\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

  // Obtiene la lista de empleados activos en el momento de la consulta
  @Query("SELECT e FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE ")
  List<EmEmpleados> getAllEmpleadosActives();

  @Query("SELECT e FROM EmEmpleados  e WHERE e.idCiaEmpleado IN(:idCiaEmpleado)")
  EmEmpleados findByIdCiaEmpleado(Integer idCiaEmpleado);

  // Obtiene el un empleado capado a través de su id Cia
  @Query(value = "Select new EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
          "FROM EmEmpleados e where e.idCiaEmpleado = :idCiaEmpleado ")
  EmEmpleados findByIdCiaEmpleadoLimited(@Param("idCiaEmpleado") Integer idCiaEmpleado);

  @Modifying
  @Query(value = "UPDATE EmEmpleados e SET e.tarjeta = :tarjeta, e.horasSemanales = :horasSemanales," +
          " e.fechaAltaCia = :fechaAltaCia, e.fechaBajaCia = :fechaBajaCia, e.nombre = :nombre," +
          " e.primerApellido = :primerApellido, e.segundoApellido = :segundoApellido, e.email = :email," +
          " e.idPuesto = :idPuesto, e.idOficina = :idOficina, e.excluidoNotificaciones = :excluidoNotificaciones," +
          " e.idCiaManager = :idCiaManager, e.diasVacaciones = :diasVacaciones," +
          " e.diasVacacionesPasado = :diasVacacionesPasado, e.diasVacacionesFuturo = :diasVacacionesFuturo," +
          " e.idCiaUsuarioModi = :idCiaUsuarioModi WHERE e.idCiaEmpleado = :idCiaEmpleado")
  void updateEmployee(@Param("idCiaEmpleado") Integer idDocumento,
                      @Param("tarjeta") String tarjeta,
                      @Param("horasSemanales") BigDecimal horasSemanales,
                      @Param("fechaAltaCia") Date fechaAltaCia,
                      @Param("fechaBajaCia") Date fechaBajaCia,
                      @Param("nombre") String nombre,
                      @Param("primerApellido") String primerApellido,
                      @Param("segundoApellido") String segundoApellido,
                      @Param("email") String email,
                      @Param("idPuesto") Integer idPuesto,
                      @Param("idOficina") Integer idOficina,
                      @Param("excluidoNotificaciones") boolean excluidoNotificaciones,
                      @Param("idCiaManager") Integer idCiaManager,
                      @Param("diasVacaciones") Integer diasVacaciones,
                      @Param("diasVacacionesPasado") Integer diasVacacionesPasado,
                      @Param("diasVacacionesFuturo") Integer diasVacacionesFuturo,
                      @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);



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

  @Query(value="SELECT * FROM EM_EMPLEADOS WHERE idCiaEmpleado IN"+
          "(SELECT DISTINCT idCiaManager FROM EM_EMPLEADOS WHERE idCiaManager IS NOT NULL)"+
          "AND (fechaBajaCia IS NULL OR (fechaBajaCia IS NOT NULL AND fechaBajaCia >= current_date()))",nativeQuery = true)
  List<EmEmpleados> findManagersWithEmployees();


  @Query(value="SELECT e FROM EmEmpleados e WHERE e.idCiaManager IN(:idsCiaManagers) AND e.fechaBajaCia is NULL " +
          "OR (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia >=current_date)")
  List<EmEmpleados> findEmpleadosManagerByIdCiaManager(@Param("idsCiaManagers") List<Integer> idsCiaManagers);

  @Query("SELECT e from EmEmpleados e WHERE e.idCiaManager IN(:idsCiaManagers) AND (e.fechaBajaCia is NULL)")
  List<EmEmpleados> findEmpleadoByIdCiaManager(@Param("idsCiaManagers") List<Integer> idsCiaManagers);

  @Query(value="SELECT DISTINCT e.idCiaManager FROM EmEmpleados e WHERE e.idCiaManager IS NOT NULL " +
          "AND e.fechaBajaCia is NULL OR (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia >=current_date)")
  List<Integer> findAllIdCiaManagersActive();

  @Query("SELECT e FROM EmEmpleados e WHERE e.idPuesto not in (0,7,11) AND (e.fechaBajaCia is NULL or e.fechaBajaCia >= CURDATE())"
          + " AND e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol not in (8))"
          + " ORDER BY e.idCiaEmpleado ASC")
  List<EmEmpleados> findEmpleadosWithMoreThanUserRole();

  @Query(value = "SELECT e.diasVacacionesTotales FROM EM_EMPLEADOS e " +
          "WHERE(idCiaEmpleado = :idCiaEmpleado);", nativeQuery = true)
  Integer findVacationsTotalAvailableEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);

  @Query(value = "SELECT e.diasVacaciones FROM EM_EMPLEADOS e " +
          "WHERE(idCiaEmpleado = :idCiaEmpleado)", nativeQuery = true)
  Integer findNumPendingVacationsEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);


}

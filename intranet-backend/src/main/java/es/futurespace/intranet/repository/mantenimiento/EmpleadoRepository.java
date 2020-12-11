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

  @Query("SELECT new Empleado (e.idEmpleadoCia, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM Empleado e WHERE e.puestos.idPuesto = :idPuesto ORDER BY e.idEmpleadoCia")
  List<Empleado> findEmpleadoByIdPuesto(@Param("idPuesto") Integer idPuesto);

  @Query("SELECT new Empleado (e.idEmpleadoCia, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM Empleado e JOIN e.authorities  ea "
          + " WHERE (e.fechaBajaCia is NULL or e.fechaBajaCia >= :fechaActual) and (ea.idRol = :idRol) ORDER BY e.idEmpleadoCia ")
  List<Empleado> findEmpleadosWithRol(@Param("fechaActual") Date fechaActual, @Param("idRol") Integer idRol);

  /**
   * Query para actualiar el numero de cuenta de un empleado
   * @param idEmpleadoCia - idEmpleadoCia del empleado al que se le quiere actualizar la cuenta
   * @param encriptada - Numero de cuenta del empleado encritpado con el algoritmo de encriptado para bbdd
   */
  @Modifying
  @Query("UPDATE Empleado e SET e.numeroCuentaBancaria =:encriptada  WHERE e.idEmpleadoCia =:idEmpleadoCia")
  void updateCuenta(@Param("idEmpleadoCia") Integer idEmpleadoCia, @Param("encriptada") String encriptada);

  @Query("SELECT e FROM Empleado  e WHERE e.id IN (:ids)")
  public List<Empleado> empleadosPorIds(@Param("ids") List<Long> ids);

  @Query("SELECT new Empleado (e) FROM Empleado e  "
          + " WHERE e.puestos not in (0,7,11) AND (e.fechaBajaCia is NULL or e.fechaBajaCia >= CURDATE())"
          + " ORDER BY e.idEmpleadoCia ASC")
  List<Empleado> findEmpleadosRoles();

  // Consulta la procedencia actual del empleado
  @Query("SELECT e.txProcedencia FROM Empleado e WHERE e.idEmpleadoCia=:idCia")
  String findProcedencia(@Param("idCia")Integer idCia);

  // Consulta la procedencia de un empleado para una fecha
  @Query(nativeQuery = true, value = "SELECT TX_PROCEDENCIA FROM EM_EMPLEADOS_H WHERE ID_EMPLEADO_CIA=:idCia " +
          "AND F_MODI >= :fechaIa  AND TX_PROCEDENCIA IS NOT NULL ORDER BY F_MODI ASC LIMIT 1")
  String findProcedenciaHistorico (@Param("idCia")Integer idCia,@Param("fechaIa")Date fechaIa);

  @Query("SELECT e FROM Empleado e WHERE e.id = :id")
  public Empleado findEmpleadoById(@Param("id") Long id);

  @Query(nativeQuery =true, value = "SELECT EM_EMPLEADOS.* FROM EM_EMPLEADOS INNER JOIN PR_CLIENTES ON PR_CLIENTES.ID_EMPLEADO_TAM = EM_EMPLEADOS.ID_EMPLEADO INNER JOIN PR_PROYECTOS ON PR_CLIENTES.ID_CLIENTE = PR_PROYECTOS.ID_CLIENTE WHERE (PR_PROYECTOS.ID_PROYECTO = :idProyecto)")
  public List<Empleado> getTAMProyecto (@Param("idProyecto") Integer idProyecto);

  @Query(nativeQuery = true, value = "SELECT EM_EMPLEADOS.* FROM EM_EMPLEADOS INNER JOIN CT_UNIDADES_EJECUCION ON CT_UNIDADES_EJECUCION.idCiaPM = EM_EMPLEADOS.ID_EMPLEADO_CIA INNER JOIN PR_PROYECTOS ON CT_UNIDADES_EJECUCION.idUnidadEjecucion = PR_PROYECTOS.ID_SECCION WHERE PR_PROYECTOS.ID_PROYECTO = :idProyecto")
  public List<Empleado> getPMProyecto(@Param("idProyecto") Integer idProyecto);

  @Query("SELECT e.puestos.idPuesto FROM Empleado e WHERE e.idEmpleadoCia=:idCia")
  public Long findTipoCategoria(@Param("idCia")Integer idCia);

  @Query(nativeQuery = true, value = "SELECT ID_TIPOCAT FROM EM_EMPLEADOS_H WHERE ID_EMPLEADO_CIA=:idCia AND ID_TIPOCAT <> :categoriaActual AND F_MODI >= :fechaIa ORDER BY F_MODI ASC LIMIT 1")
  public Long findTipoCategoriaHistorico(@Param("idCia")Integer idCia, @Param("categoriaActual")Long categoriaActual, @Param("fechaIa")Date fechaIa);

  @Query("SELECT new Empleado (e) FROM Empleado e "
          + " WHERE e.puestos not in (0,7,11) AND (e.fechaBajaCia is NULL or e.fechaBajaCia >= CURDATE())"
          + " AND e.idEmpleadoCia IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol not in (8))"
          + " ORDER BY e.idEmpleadoCia ASC")
  List<Empleado> findEmpleadosNotOnlyUser();


  @Query("SELECT new Empleado (e) FROM Empleado e "
          + " WHERE e.puestos not in (0,7,11) AND (e.fechaBajaCia is NULL or e.fechaBajaCia >= CURDATE())"
          + " AND e.idEmpleadoCia NOT IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (:idRol))"
          + " ORDER BY e.idEmpleadoCia ASC")
  List<Empleado> findEmpleadosRolesExcept(@Param("idRol") Integer idRol);

}

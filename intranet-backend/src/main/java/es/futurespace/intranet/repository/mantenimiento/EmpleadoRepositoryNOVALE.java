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


@Repository
@Transactional
public interface EmpleadoRepositoryNOVALE extends JpaRepository<EmEmpleados, Long> {

  EmEmpleados findByIdCiaEmpleado(Integer idEmpleadoCia);

  @Query("SELECT e FROM EmEmpleados e WHERE e.email = :email AND (e.fechaBajaCia is null OR e.fechaBajaCia >= CURDATE())")
  EmEmpleados findByEmailAndActive(@Param("email") String email);

  @Query("SELECT e FROM EmEmpleados  e WHERE e.idEmpleado IN (:ids)")
  public List<EmEmpleados> empleadosPorIds(@Param("ids") List<Long> ids);

  // Consulta la procedencia actual del empleado
  @Query("SELECT e.oficina.nombre FROM EmEmpleados e WHERE e.idEmpleado=:idCia")
  String findProcedencia(@Param("idCia")Integer idCia);

  // Consulta la procedencia de un empleado para una fecha
  @Query(nativeQuery = true, value = "SELECT TX_PROCEDENCIA FROM EM_EMPLEADOS_H WHERE ID_EMPLEADO_CIA=:idCia " +
          "AND F_MODI >= :fechaIa  AND TX_PROCEDENCIA IS NOT NULL ORDER BY F_MODI ASC LIMIT 1")
  String findProcedenciaHistorico (@Param("idCia")Integer idCia,@Param("fechaIa")Date fechaIa);

  @Query("SELECT e FROM EmEmpleados e WHERE e.idEmpleado = :id")
  public EmEmpleados findEmpleadoById(@Param("id") Integer id);

  @Query(nativeQuery =true, value = "SELECT EM_EMPLEADOS.* FROM EM_EMPLEADOS INNER JOIN PR_CLIENTES ON PR_CLIENTES.ID_EMPLEADO_TAM = EM_EMPLEADOS.ID_EMPLEADO INNER JOIN PR_PROYECTOS ON PR_CLIENTES.ID_CLIENTE = PR_PROYECTOS.ID_CLIENTE WHERE (PR_PROYECTOS.ID_PROYECTO = :idProyecto)")
  public List<EmEmpleados> getTAMProyecto (@Param("idProyecto") Integer idProyecto);

  @Query(nativeQuery = true, value = "SELECT EM_EMPLEADOS.* FROM EM_EMPLEADOS INNER JOIN CT_UNIDADES_EJECUCION ON CT_UNIDADES_EJECUCION.idCiaPM = EM_EMPLEADOS.ID_EMPLEADO_CIA INNER JOIN PR_PROYECTOS ON CT_UNIDADES_EJECUCION.idUnidadEjecucion = PR_PROYECTOS.ID_SECCION WHERE PR_PROYECTOS.ID_PROYECTO = :idProyecto")
  public List<EmEmpleados> getPMProyecto(@Param("idProyecto") Integer idProyecto);

  @Query("SELECT e.idPuesto FROM EmEmpleados e WHERE e.idCiaEmpleado=:idCia")
  public Long findTipoCategoria(@Param("idCia")Integer idCia);

  @Query(nativeQuery = true, value = "SELECT ID_TIPOCAT FROM EM_EMPLEADOS_H WHERE ID_EMPLEADO_CIA=:idCia AND ID_TIPOCAT <> :categoriaActual AND F_MODI >= :fechaIa ORDER BY F_MODI ASC LIMIT 1")
  public Long findTipoCategoriaHistorico(@Param("idCia")Integer idCia, @Param("categoriaActual")Long categoriaActual, @Param("fechaIa")Date fechaIa);


}

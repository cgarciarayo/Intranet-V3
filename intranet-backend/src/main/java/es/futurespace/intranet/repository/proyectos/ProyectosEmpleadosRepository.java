package es.futurespace.intranet.repository.proyectos;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.ProyectosEmpleados;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;


@Repository
@Transactional
public interface ProyectosEmpleadosRepository extends JpaRepository<ProyectosEmpleados, Long> {

    /* Devuelve los proyectosEmpleado de los cuales soy PL */
    @Query(value = "SELECT pe FROM ProyectosEmpleados pe WHERE pe.proyecto.id in :id")
    public List<ProyectosEmpleados> findByIdProyecto(@Param("id") Integer id);

    @Query(value = "SELECT pe FROM ProyectosEmpleados pe WHERE pe.proyecto.id in :id")
    public ProyectosEmpleados findById(@Param("id") Integer id);

    @Query(value = "SELECT pe.empleado FROM ProyectosEmpleados pe WHERE pe.proyecto.id = :id")
	public List<EmEmpleados> findByIdEmpleadosDelProyecto(@Param("id") Integer id);

	@Query(value = "SELECT pe.empleado.idEmpleado FROM ProyectosEmpleados pe WHERE pe.proyecto.id = :id")
	public List<Long> getIdByIdEmpleadosDelProyecto(@Param("id") Long id);

    @Query(value = "SELECT distinct pe.proyecto.id FROM ProyectosEmpleados pe GROUP BY pe.proyecto.id HAVING count(pe.empleado.idEmpleado)>1")
    public List<Long> getCountEmpleadosProyecto();

    @Query(value = "SELECT COUNT(pe) > 0 FROM ProyectosEmpleados pe WHERE pe.empleado.idPuesto IN :puestosAnalysts AND pe.proyecto.id = :idProyecto")
    boolean areAnalystsInProject(@Param("puestosAnalysts") List<Integer> puestosAnalysts, @Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT pe FROM ProyectosEmpleados pe WHERE pe.empleado.idEmpleado = :idE and pe.proyecto.id = :idP ")
    ProyectosEmpleados findByIdEmpleadoAndIdProyecto(@Param("idE") Integer idE, @Param("idP") Integer idP);
}

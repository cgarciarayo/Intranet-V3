package es.futurespace.intranet.repository.proyectos;


import es.futurespace.intranet.entity.proyectos.EquipoTrabajoId;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;


@Repository
@Transactional
public interface ValidadoresRepository extends JpaRepository<PrValidadores, Long> {



	//SE UTILIZA
	@Query("SELECT v FROM PrValidadores v WHERE v.equipoTrabajoId.proyecto.id = :idProyecto")
	List<PrValidadores> findByIdProyecto(@Param("idProyecto") Integer idProyecto);

	@Query("SELECT v FROM PrValidadores v WHERE v.equipoTrabajoId.empleado.idCiaEmpleado = :idCiaEmpleado")
	List<PrValidadores> findByIdValidador(@Param("idCiaEmpleado") Integer idCiaEmpleado);

	@Query("SELECT v FROM PrValidadores v WHERE v.equipoTrabajoId.proyecto.id = :idProyecto")
	PrValidadores findValidadorById(@Param("idProyecto") Integer idProyecto);
}

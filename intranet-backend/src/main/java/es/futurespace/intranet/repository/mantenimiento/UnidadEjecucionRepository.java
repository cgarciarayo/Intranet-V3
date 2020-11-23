package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface UnidadEjecucionRepository extends JpaRepository<CtUnidadesEjecucion, Long> {

	public CtUnidadesEjecucion findByNombreLike(@Param("Nombre") String nombre);

	@Query(value = "SELECT p FROM CtUnidadesEjecucion p " +
			"WHERE p.id LIKE CONCAT('%',:query,'%') " +
			"OR LOWER(p.nombre) LIKE LOWER(CONCAT('%',:query,'%'))")
	public Page<CtUnidadesEjecucion> search(@Param("query") String query, @Param("pageable") Pageable pageable);

	@Query(value = "SELECT p FROM CtUnidadesEjecucion p" +
			" WHERE (p.fechaBaja is null OR p.fechaBaja > NOW()) ORDER BY p.nombre ASC")
	public List<CtUnidadesEjecucion> searchActives();

	@Query (nativeQuery = true, value = "SELECT * " +
			" FROM EM_EMPLEADOS where ID_EMPLEADO_CIA = :idEmpleado")
	public Object [] findPMorDirector (@Param("idEmpleado") Integer idEmpleado);

	//Se mantiene fu

	@Query(value = "SELECT p.id FROM CtUnidadesEjecucion p ")
	public List<Integer> getAllId();

	@Query(value = "SELECT ue FROM CtUnidadesEjecucion ue ")
	public Page<UnidadesEjecucionDTO> findAllDTO(Pageable pageable);

	@Query(value = "SELECT p FROM CtUnidadesEjecucion p ")
	public List<CtUnidadesEjecucion> todos();

//	@Query(value = "SELECT DISTINCT(p.unidadEjecucion) FROM Proyecto p WHERE p.empresponsable.id = :id " +
//			"OR p.empcomercial.id = :id " +
//			"OR :id IN (SELECT ds.idEmpleado FROM DirectorUnidadesEjecucion ds WHERE ds.idEmpleado = :id)")
//	public List<CtUnidadesEjecucion> findByRol (@Param("id") Long id);

	//Se mantiene el metodo fuera de las caches

	@Query(value = "SELECT p FROM CtUnidadesEjecucion p WHERE p.id = :idUE")
	public CtUnidadesEjecucion findById (@Param("idUE") Integer idUE);

//	@Query(value = "SELECT p FROM CtUnidadesEjecucion p WHERE p.id IN (SELECT ds.idUnidadEjecucion FROM DirectorUnidadesEjecucion ds WHERE ds.idEmpleado = :id)")
//	public List<CtUnidadesEjecucion> seccionesPosibles (@Param("id") Long id);

	@Query(value = "SELECT p FROM CtUnidadesEjecucion p WHERE p.id NOT IN (:id)")
	public List<CtUnidadesEjecucion> seccionesNotPosibles (@Param("id") List<Integer> id);
}

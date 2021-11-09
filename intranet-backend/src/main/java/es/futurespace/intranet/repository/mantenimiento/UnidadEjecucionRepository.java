package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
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
public interface UnidadEjecucionRepository extends JpaRepository<CtUnidadesEjecucion, Integer> {

	//Devuelve una lista con las unidades de ejecución activas
	@Query(value = "SELECT p FROM CtUnidadesEjecucion p" +
			" WHERE (p.fechaBaja is null OR p.fechaBaja > CURRENT_TIMESTAMP ) ORDER BY p.nombre ASC")
	List<CtUnidadesEjecucion> searchActives();

	@Modifying
	@Transactional
	//Actualiza la unidad de ejecución con el id que le pasemos
	@Query(value = "UPDATE CtUnidadesEjecucion ct SET ct.nombre = :nombre," +
			" ct.idCiaUsuarioModi=:idCiaUsuarioModi,"+
			" ct.idCiaDirector=:idCiaDirector,"+
			" ct.idCiaPM=:idCiaPM"+
			" WHERE ct.idUnidadEjecucion = :idUnidadEjecucion")
	void updateUnidadEjecucion(@Param("idUnidadEjecucion") Integer idUnidadEjecucion,
					  @Param("nombre") String nombre,
					  @Param("idCiaDirector") Integer idCiaDirector,
					  @Param("idCiaPM") Integer idCiaPM,
					  @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

	// Obtiene una lista de unidades de ejecución activas para un rango de fechas
	@Query(value = "SELECT ue from CtUnidadesEjecucion ue WHERE ue.fechaAlta <= :fechaFin AND (ue.fechaBaja IS NULL" +
			" OR (ue.fechaBaja BETWEEN :fechaInicio AND :fechaFin))")
	List<CtUnidadesEjecucion> getAllActiveExecutionUnitsOnDateRange(@Param("fechaInicio") Date fechaInicio,
																	@Param("fechaFin") Date fechaFin);

	//Devuelve una lista con los id de las unidades de ejecución asignadas al director que le pasemos
	@Query(value = "SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue " +
			"WHERE ue.idCiaDirector = :idCiaDirector")
	List<Integer> findIdUnidadEjecucionByIdCiaDirector(@Param("idCiaDirector")Integer idCiaDirector);

	//Devuelve una lista con los id de las unidades de ejecución asignadas al PM que le pasemos
	@Query(value = "SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue " +
			"WHERE ue.idCiaPM = :idCiaPM")
	List<Integer> findIdUnidadEjecucionByIdCiaPM(@Param("idCiaPM")Integer idCiaPM);

	//Devuelve una lista con las unidades de ejecución que estén incluidas en la lista que le pasemos
	@Query(value="SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idUnidadEjecucion IN(:unidadesEjecucionElegidas)")
	List<Integer> getUnidadesEjecucionValidas(@Param("unidadesEjecucionElegidas") List<Integer> unidadesEjecucionElegidas);

}
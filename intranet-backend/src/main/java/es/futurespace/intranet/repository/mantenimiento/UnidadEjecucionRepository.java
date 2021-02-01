package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface UnidadEjecucionRepository extends JpaRepository<CtUnidadesEjecucion, Integer> {

	@Query(value = "SELECT p FROM CtUnidadesEjecucion p" +
			" WHERE (p.fechaBaja is null OR p.fechaBaja > CURRENT_TIMESTAMP ) ORDER BY p.nombre ASC")
	List<CtUnidadesEjecucion> searchActives();

	@Modifying
	@Transactional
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


	@Query(value = "SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue " +
			"WHERE ue.idCiaDirector = :idCiaDirector")
	List<Integer> findIdUnidadEjecucionByIdCiaDirector(@Param("idCiaDirector")Integer idCiaDirector);

}
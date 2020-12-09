package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface SectoresRepository extends JpaRepository<CtSectores, Integer>{

	// Method that will return the sectors in asc order
	List<CtSectores> findByOrderByNombreAsc();

	@Query(value = "SELECT sub FROM CtSectores sub where sub.fechaBaja = null ")
	List<CtSectores> getAllNotFbaja();

	@Modifying
	@Transactional
	@Query(value = "UPDATE CtSectores ct SET ct.nombre = :nombre, " +
			"ct.idCiaUsuarioModi = :idCiaUsuarioModi " +
			"WHERE ct.idSector = :idSector")
	void updateSector(@Param("idSector") Integer idSector,
							@Param("nombre") String nombre,
							@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

	@Modifying
	@Transactional
	@Query(value = "UPDATE CtSectores ct SET ct.fechaBaja = :fechaBaja, " +
			"ct.idCiaUsuarioBaja = :idCiaUsuarioBaja " +
			"WHERE ct.idSector = :idSector")
	void dischargeSector(@Param("idSector") Integer idSector,
							   @Param("fechaBaja") Date fechaBaja,
							   @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);
}
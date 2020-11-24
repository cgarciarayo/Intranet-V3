package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface SectoresRepository extends JpaRepository<CtSectores, Integer>{

	// Method that will return the sectors in asc order
	List<CtSectores> findByOrderByNombreAsc();

	@Query(value = "SELECT sub FROM CtSectores sub where sub.fechaBaja = null ")
	List<CtSectores> getAllNotFbaja();

}

package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;


@Transactional
public interface PuestosRepository extends JpaRepository<CtPuestos, Long> {

	@Query(nativeQuery =true, value = "SELECT CT_PUESTOS_H.costeHora  FROM CT_PUESTOS_H " +
			"WHERE idPuesto = :id AND costeHora IS NOT NULL AND fechaModi >= :fInicioProyecto ORDER BY fechaModi ASC LIMIT 1")
    BigDecimal costeHoraByPuestoHistorico(@Param("fInicioProyecto") Date fInicioProyecto, @Param("id") Long id);

	@Query("SELECT t.costeHora FROM CtPuestos t WHERE t.idPuesto = :id")
    BigDecimal costeHoraByPuesto(@Param("id") Long id);

	@Query(value = "SELECT p FROM CtPuestos p" +
			" WHERE (p.fechaBaja is null OR p.fechaBaja > NOW()) ORDER BY p.nombre ASC")
	List<CtPuestos> searchActives();

}

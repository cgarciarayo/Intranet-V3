package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import org.springframework.data.jpa.repository.JpaRepository;

import java.sql.Date;
import java.util.List;

public interface CtPuestosBecaRepository extends JpaRepository<CtPuestos, Integer> {

    List<CtPuestos> findByIdCiaUsuarioAltaAndFechaInicioAplicacionBetween(Integer idCiaUsuarioAlta, Date from, Date to);

    List<CtPuestos> findByFechaModiAfter(Date since);
}

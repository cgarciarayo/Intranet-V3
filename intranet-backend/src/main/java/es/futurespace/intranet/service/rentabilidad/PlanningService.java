package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.rentabilidad.RtPlanning;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;

public interface PlanningService {

    Page<RtPlanning> obtenerPlanningCreadoOModificadoDesde(Date fecha, Pageable pageable);
}

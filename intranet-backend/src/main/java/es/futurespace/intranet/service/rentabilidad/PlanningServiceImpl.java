package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.rentabilidad.RtPlanning;
import es.futurespace.intranet.repository.rentabilidad.PlanningRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Log4j2
public class PlanningServiceImpl implements PlanningService {

    private final PlanningRepository planningRepository;

    public PlanningServiceImpl(PlanningRepository planningRepository){
        this.planningRepository = planningRepository;
    }

    @Override
    public Page<RtPlanning> obtenerPlanningCreadoOModificadoDesde(Date fecha, Pageable pageable) {
        return planningRepository.obtenerPlanningCreadoOModificadoDesde(fecha, pageable);
    }
}

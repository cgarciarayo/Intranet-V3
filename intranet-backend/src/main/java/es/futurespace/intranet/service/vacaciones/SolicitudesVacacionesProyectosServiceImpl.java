package es.futurespace.intranet.service.vacaciones;


import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.enums.ErroresEnum.LN_DOESNT_EXIST;

@Service
@Slf4j
@Transactional
public class SolicitudesVacacionesProyectosServiceImpl implements SolicitudesVacacionesProyectosService {

    @Autowired
    private SolicitudesVacacionesProyectoRepository solicitudVacacionesProyectoRepository;


    @Override
    public Page<VcSolicitudesVacacionesProyecto> findAll(Pageable pageable) throws IntranetException {
        return solicitudVacacionesProyectoRepository.findAll(pageable);
    }

    @Override
    public VcSolicitudesVacacionesProyecto findSVPById(Integer id) throws IntranetException {
        Optional<VcSolicitudesVacacionesProyecto> existingSVP = solicitudVacacionesProyectoRepository.findById(id); // Busca el proyecto por su id_proyecto (id_proyecto)
        if (existingSVP.isPresent()) {
            return existingSVP.orElseThrow(() -> new IntranetException(LN_DOESNT_EXIST));
        }
        return null;
    }


    @Override
    public List<VcSolicitudesVacacionesProyecto> findByIdSolicitudVacaciones(Integer id) {
        return solicitudVacacionesProyectoRepository.findByIdSolicitudVacaciones(id);
    }


    @Override
    public List<VcSolicitudesVacacionesProyecto> findByIdProyecto(Integer id) {
        return solicitudVacacionesProyectoRepository.findByIdProyecto(id);
    }

    @Override
    public List<VcSolicitudesVacacionesProyecto> findFechaModi(LocalDate fModi) {
        return solicitudVacacionesProyectoRepository.findFechaModi(fModi);
    }

    @Override
    public VcSolicitudesVacacionesProyecto addsvp(VcSolicitudesVacacionesProyecto svp) {
        log.info("Adding svp to Database ....  ");

        if (svp.getIdSolicitudVacacionesProyecto() != null && solicitudVacacionesProyectoRepository.existsById(svp.getIdSolicitudVacacionesProyecto())) {
            log.info("Error: SolicitudVacacionesProyecto with ID {} already exists", svp.getIdSolicitudVacacionesProyecto());
            return null;
        }

        VcSolicitudesVacacionesProyecto savedsvp = solicitudVacacionesProyectoRepository.save(svp);
        log.info("Added svp to Database with ID {}", savedsvp.getIdSolicitudVacacionesProyecto());
        return savedsvp;

    }


    @Override
    public VcSolicitudesVacacionesProyecto updatesvp(Integer id, VcSolicitudesVacacionesProyecto update_svp) throws IntranetException {
        log.info("Updating svp to Database ....  ");
        Optional<VcSolicitudesVacacionesProyecto> vsp_opt = solicitudVacacionesProyectoRepository.findById(id);

        if (vsp_opt.isPresent()) {
            VcSolicitudesVacacionesProyecto existingvsp = vsp_opt.get();
            existingvsp.setIdSolicitudVacaciones(update_svp.getIdSolicitudVacaciones());
            existingvsp.setIdProyecto(update_svp.getIdProyecto());
            existingvsp.setIdEstadoVacaciones(update_svp.getIdEstadoVacaciones());
            existingvsp.setIdCiaUsuarioAlta(update_svp.getIdCiaUsuarioAlta());
            existingvsp.setFechaModi(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            existingvsp.setIdCiaUsuarioModi(update_svp.getIdCiaUsuarioModi());
            return solicitudVacacionesProyectoRepository.save(existingvsp);
        }

        return null;

    }
}

package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.exception.IntranetException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface SolicitudesVacacionesProyectosService {

    Page<VcSolicitudesVacacionesProyecto> findAll(Pageable pageable) throws IntranetException;

    VcSolicitudesVacacionesProyecto findSVPById(Integer id) throws IntranetException;

    List<VcSolicitudesVacacionesProyecto> findByIdSolicitudVacaciones(Integer id);

    List<VcSolicitudesVacacionesProyecto> findByIdProyecto(Integer id);

    List<VcSolicitudesVacacionesProyecto> findFechaModi(LocalDate fModi);

    VcSolicitudesVacacionesProyecto addsvp(@Valid VcSolicitudesVacacionesProyecto svp);

    VcSolicitudesVacacionesProyecto updatesvp(Integer id ,@Valid VcSolicitudesVacacionesProyecto svp) throws IntranetException;
}

package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * Esta clase es una interfaz para el servicio de Gestion de Proyectos GestionProyectosServiceImpl
 */
public interface GestionProyectosService {
    Page<GestionProyectosDTO> getGestionProyectosDTO(SolicitudListaProyectosDTO solicitudListaProyectosDTO, String vistaOrigen)
            throws IntranetException;

    List<SelectorProyectosDTO> getAllActiveProjects();

    List<PrProyectos> getParentProjectsOfProjectsByCurrentUser(boolean fromActiveProjects) throws IntranetException;

    ModelAndView getProyectosExcelView(SolicitudListaProyectosDTO dto, HttpServletResponse response, String vistaOrigen) throws IntranetException;

    Page<SelectorProyectosDTO> getSelectorProjectsPageable(Pageable page, String userTextFilter, Boolean activos, String originView, Integer idCiaEmpleado) throws IntranetException;
}

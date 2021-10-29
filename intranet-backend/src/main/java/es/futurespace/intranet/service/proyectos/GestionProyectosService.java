package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Esta clase es una interfaz para el servicio de Gestion de Proyectos GestionProyectosServiceImpl
 */
public interface GestionProyectosService {
    public Page<GestionProyectosDTO> getGestionProyectosDTO(Pageable pageable, boolean activos, String userTextFilter,
                                                            int filterOption, List<Integer> unidadesEjecucionElegidas,
                                                            List<Integer> idsCliente) throws IntranetException;
}

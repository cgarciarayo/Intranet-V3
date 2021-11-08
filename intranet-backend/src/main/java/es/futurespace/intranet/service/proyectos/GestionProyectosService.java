package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Esta clase es una interfaz para el servicio de Gestion de Proyectos GestionProyectosServiceImpl
 */
public interface GestionProyectosService {
    public Page<GestionProyectosDTO> getGestionProyectosDTO(
            @NotNull Pageable pageable, @NotNull boolean activos,
            @NotNull Integer filterOption, String searchByCode, String searchByName, String filterStartDateStart,
            String filterStartDateEnd, String filterEndDateStart, String filterEndDateEnd,
            List<Integer> estados, List<Integer> unidadesEjecucionElegidas, List<Integer> idsCliente)
            throws IntranetException;
}

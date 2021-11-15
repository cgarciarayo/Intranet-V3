package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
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
    Page<GestionProyectosDTO> getGestionProyectosDTO(
            @NotNull Pageable pageable, @NotNull boolean activos,
            String searchByCode, String searchByName, String filterStartDateDesde,
            String filterStartDateHasta, String filterEndDateDesde, String filterEndDateHasta,
            List<Integer> estados, List<Integer> unidadesEjecucionElegidas, List<Integer> idsCliente,
            List<Integer> idsRts, List<Integer> idsRCs)
            throws IntranetException;

    List<PrProyectos> getAllActiveProjects();
}

package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.LineasNegocioDTO;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Unidades de Ejecucion
 */
public interface LineasNegocioService {

    List<CtLineasNegocio> getAllLineasNegocio(Integer unidadEjecucion);

    /*
     * Obtiene todas las líneas de negocio
     *
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    Page<LineasNegocioDTO> getAllByFilter(Pageable pageable, String userTextFilter, Boolean activo);

    void deleteLineasNegocio(Integer idLineasNegocio) throws IntranetException;

    CtLineasNegocio createLineaNegocio(CtLineasNegocio lineaNegocio) throws IntranetException;

    CtLineasNegocio updateLineaNegocio(CtLineasNegocio lineaNegocio) throws IntranetException;

    void activateLineasNegocio(Integer id) throws IntranetException;

    Page<CtLineasNegocio> findByFechaAltaDesdeOrFechaModiDesde(LocalDate fecha, Pageable pageable);

}

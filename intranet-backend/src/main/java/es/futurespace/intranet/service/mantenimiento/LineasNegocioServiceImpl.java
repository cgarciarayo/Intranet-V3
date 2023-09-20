package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.LineasNegocioRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * Clase que implementa interfaz LineasNegocioService para la gestion de operaciones relativas a Unidades de Ejecucion
 */
@Service
@Log4j2
public class LineasNegocioServiceImpl implements LineasNegocioService {

    private final AuthenticationFacade principal;

    private final LineasNegocioRepository lineasNegocioRepository;

    private final EmpleadosRepository empleadosRepository;

    @Autowired
    LineasNegocioServiceImpl(LineasNegocioRepository lineasNegocioRepository, EmpleadosRepository empleadosRepository, AuthenticationFacade principal) {
        this.lineasNegocioRepository = lineasNegocioRepository;
        this.empleadosRepository = empleadosRepository;
        this.principal = principal;
    }

    /*
     * Obtiene todas las líneas de ejecución
     *
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    public List<CtLineasNegocio> getAllLineasNegocio(Integer unidadEjecucion) {
        List<CtLineasNegocio> listLineasNegocio;
        try {
            listLineasNegocio = lineasNegocioRepository.findAllByIdUnidadEjecucion(unidadEjecucion);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_LINEASNEGOCIO,e.getMessage());
            throw e;
        }
        return listLineasNegocio;
    }

}



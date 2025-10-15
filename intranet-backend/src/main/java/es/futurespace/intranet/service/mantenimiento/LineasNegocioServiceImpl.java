package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.LineasNegocioDTO;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.LineasNegocioRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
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

    LineasNegocioServiceImpl(LineasNegocioRepository lineasNegocioRepository, EmpleadosRepository empleadosRepository, AuthenticationFacade principal) {
        this.lineasNegocioRepository = lineasNegocioRepository;
        this.empleadosRepository = empleadosRepository;
        this.principal = principal;
    }

    /*
     * Obtiene todas las líneas de negocio por unidad de ejecución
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

    /*
     * Obtiene todas las líneas de negocio
     *
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @Override
    public Page<LineasNegocioDTO> getAllByFilter(Pageable pageable, String userTextFilter, Boolean activo) {
        if (activo) {
            return lineasNegocioRepository.findAllByFilterActivos(pageable, userTextFilter);
        } else {
            return lineasNegocioRepository.findAllByFilter(pageable, userTextFilter);
        }
    }

    /**
     * Método para dar de baja una línea de negocio
     *
     * @param idLineasNegocio id de la línea de negocio a dar de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja la línea de negocio
     */
    @Override
    public void deleteLineasNegocio(Integer idLineasNegocio) throws IntranetException {
        lineasNegocioRepository.deactivateById(idLineasNegocio,principal.getLoggedIdCia());
    }

    /**
     * Método para dar de alta de una Línea de negocio
     *
     * @param idLineasNegocio id de la línea de negocio a dar de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja la línea de negocio
     */
    @Override
    public void activateLineasNegocio(Integer idLineasNegocio) throws IntranetException {
        lineasNegocioRepository.activateById(idLineasNegocio,principal.getLoggedIdCia());
    }

    /**
     * Método para dar de alta una nueva línea de negocio
     *
     * @param lineaNegocio Línea de negocio a insertar en Base de Datos
     * @return la linea de negocio dada de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta
     */
    @Override
    public CtLineasNegocio createLineaNegocio(CtLineasNegocio lineaNegocio) throws IntranetException {
        // comprobar si ya existe una linea de negocio con el id dado, o si existe una con el mismo nombre y unidad de ejecucion dada de alta
        if (lineasNegocioRepository.existsById(lineaNegocio.getIdLineaNegocio())
                || lineasNegocioRepository.existsByNombreUnidadEjecucionAndFechaBajaNull(lineaNegocio.getLineaNegocio(), lineaNegocio.getIdUnidadEjecucion())) {
            throw new IntranetException(ErroresEnum.LN_ALREADY_EXISTS);
        }

        // Comprobar si hay una igual a la que se intenta crear, pero dada de baja
        // Si ese es el caso, se da de activa (dar de alta) a la ya existente
        if(lineasNegocioRepository.existsByNombreUnidadEjecucionAndFechaBajaNotNull(lineaNegocio.getLineaNegocio(), lineaNegocio.getIdUnidadEjecucion())){
            CtLineasNegocio aux = lineasNegocioRepository.findByNombreAndUnidadEjecucion(lineaNegocio.getLineaNegocio(), lineaNegocio.getIdUnidadEjecucion()).get(0);
            lineasNegocioRepository.activateById(aux.getIdLineaNegocio(), principal.getLoggedIdCia());
            return aux;
        } else {
            //guardamos la nueva linea de negocio asignando como autor el usuario autenticado
            lineaNegocio.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        }

        return lineasNegocioRepository.save(lineaNegocio);
    }

    /**
     * Método para actualizar una línea de negocio
     *
     * @param lineaNegocio Línea de negocio a actualizar en Base de Datos
     * @return Línea de negocio a actualizar
     * @throws IntranetException en el caso de que no se pueda actualizar
     */
    @Override
    public CtLineasNegocio updateLineaNegocio(CtLineasNegocio lineaNegocio) throws IntranetException {
        // comprobar si no existe una linea de negocio con el id dado
        if (!lineasNegocioRepository.existsById(lineaNegocio.getIdLineaNegocio())) {
            throw new IntranetException(ErroresEnum.LN_DOESNT_EXIST);
        }

        // Comprobar que no exista ya una con esos datos
        if (lineasNegocioRepository.existsByNombreAndUnidadEjecucionAndDifferentId
                (lineaNegocio.getLineaNegocio(), lineaNegocio.getIdUnidadEjecucion(), lineaNegocio.getIdLineaNegocio())) {
            throw new IntranetException(ErroresEnum.LN_ALREADY_EXISTS);
        }

        //guardamos la nueva línea de negocio asignando como autor el usuario autenticado
        lineaNegocio.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        return lineasNegocioRepository.save(lineaNegocio);
    }

    // Lineas de negocio registradas a partir de una fecha de alta o de modificación
    @Override
    public Page<CtLineasNegocio> findByFechaAltaDesdeOrFechaModiDesde(LocalDate fecha, Pageable pageable) {
        ZoneId tz = ZoneId.systemDefault();
        LocalDateTime inicioDia = fecha.atStartOfDay();

        Date fechaAltaDesde = Date.from(inicioDia.atZone(tz).toInstant());
        LocalDateTime fechaModi = inicioDia;

        return lineasNegocioRepository.findByFechaAltaGreaterThanEqualOrFechaModiGreaterThanEqual(
                fechaAltaDesde, fechaModi, pageable);
    }


}



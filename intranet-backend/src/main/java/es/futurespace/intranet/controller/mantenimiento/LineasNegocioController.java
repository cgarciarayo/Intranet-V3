package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.LineasNegocioDTO;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.LineasNegocioService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static es.futurespace.intranet.utils.HeaderUtil.createEntityDeletionAlert;

/**
 * Controller para gestionar las unidades de ejecución
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class LineasNegocioController {

    private final LineasNegocioService lineasNegocioService;

    @Autowired
    public LineasNegocioController(LineasNegocioService lineasNegocioService) {
        this.lineasNegocioService = lineasNegocioService;
    }

    /**
     * GET /lineasNegocio/getLineasNegocio
     * Obtiene todas las líneas de ejecución
     *
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.LINEASNEGOCIOCONTROLLER_GETLINEASNEGOCIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtLineasNegocio>> getAllLineasNegocio(@RequestParam("unidadEjecucion") Integer unidadEjecucion,
                                                                     @RequestParam("activo") Boolean activo)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        log.info(LogConstants.LOG_GET_LINEASNEGOCIO, userLoggedIn, RequestMethod.GET);

        List<CtLineasNegocio> lineasNegocio = lineasNegocioService.getAllLineasNegocio(unidadEjecucion);
        return new ResponseEntity<>(lineasNegocio, HttpStatus.OK);
    }

    /**
     * GET /lineasNegocio/getAllLineasNegocio
     * Obtiene todas las líneas de ejecución
     *
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.LINEASNEGOCIOCONTROLLER_GETALLLINEASNEGOCIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<LineasNegocioDTO>> getAllByFilter(Pageable pageable,
                                                                 @RequestParam(value = "userTextFilter", required = false,
                                                                defaultValue = "") String userTextFilter,
                                                                 @RequestParam(value = "activo") Boolean activo)
                                                        throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        log.info(LogConstants.LOG_GET_LINEASNEGOCIO, userLoggedIn, RequestMethod.GET, userTextFilter);

        Page<LineasNegocioDTO> lineasNegocio = lineasNegocioService.getAllByFilter(pageable, userTextFilter, activo);
        return new ResponseEntity<>(lineasNegocio, HttpStatus.OK);
    }

    /**
     * POST /lineasNegocio/delete/:id
     * Metodo que borra de manera lógica la linea de negocio a partir de su id
     *
     * @param id de la línea de negocio a borrar
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.LINEASNEGOCIOCONTROLLER_DELETE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteLineasNegocio(@RequestParam Integer id) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_LINEASNEGOCIO, userLoggedIn, RequestMethod.POST, id);
            lineasNegocioService.deleteLineasNegocio(id);
            return ResponseEntity.ok().headers(createEntityDeletionAlert(CtLineasNegocio.class.getName(),
                    id.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * POST /lineasNegocio/activate/:id
     * Metodo que habilita la línea de negocio a partir de su id
     *
     * @param id de la línea de negocio a habilitar
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.LINEASNEGOCIOCONTROLLER_ACTIVATE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> activateLineasNegocio(@RequestParam Integer id) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACTIVATE_LINEASNEGOCIO, userLoggedIn, RequestMethod.POST, id);
            lineasNegocioService.activateLineasNegocio(id);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtLineasNegocio.class.getName(),
                    id.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * POST  /lineasNegocio/save
     * Método que crea una nueva linea de negocio
     *
     * @param lineaNegocio Linea de negocio a crear
     * @return ResponseEntity con status 201 (Created) y body de la nueva linea de negocio
     * ResponseEntity con status 400 (Bad Request) si la linea de negocio ya existe
     * ResponseEntity con status 500 (Internal Server Error) si la linea de negocio no se pudo crear
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.LINEASNEGOCIOCONTROLLER_CREATE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtLineasNegocio> createLineaNegocio(@RequestBody CtLineasNegocio lineaNegocio)
            throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);
        try {
            log.info(LogConstants.LOG_CREATE_LINEASNEGOCIO,userLogin,RequestMethod.POST,lineaNegocio.getLineaNegocio());
            CtLineasNegocio retrievedLineaNegocio = lineasNegocioService.createLineaNegocio(lineaNegocio);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtLineasNegocio.class.getName(),
                    retrievedLineaNegocio.getIdUnidadEjecucion().toString())).body(retrievedLineaNegocio);
        }catch (IntranetException e){
            log.error(e.getMessage());
            throw e;
        }
    }

    /**
     * POST  /lineasNegocio/update
     * Método que crea una nueva linea de negocio
     *
     * @param lineaNegocio Linea de negocio a crear
     * @return ResponseEntity con status 201 (Created) y body de la nueva linea de negocio
     * ResponseEntity con status 400 (Bad Request) si la linea de negocio ya existe
     * ResponseEntity con status 500 (Internal Server Error) si la linea de negocio no se pudo crear
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.LINEASNEGOCIOCONTROLLER_UPDATE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtLineasNegocio> updateLineaNegocio(@RequestBody CtLineasNegocio lineaNegocio)
            throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);
        try {
            log.info(LogConstants.LOG_UPDATE_LINEASNEGOCIO,userLogin,RequestMethod.POST,lineaNegocio.getLineaNegocio());
            CtLineasNegocio retrievedLineaNegocio = lineasNegocioService.updateLineaNegocio(lineaNegocio);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtLineasNegocio.class.getName(),
                    retrievedLineaNegocio.getIdUnidadEjecucion().toString())).body(retrievedLineaNegocio);
        }catch (IntranetException e){
            log.error(e.getMessage());
            throw e;
        }
    }

}
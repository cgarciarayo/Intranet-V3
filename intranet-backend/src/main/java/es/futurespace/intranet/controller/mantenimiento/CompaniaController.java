package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CompaniaDTO;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.CompaniaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;

@Controller
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
public class CompaniaController {

    private static final Logger log = LogManager.getLogger(CompaniaController.class);


    private static final String URI_BASE = "/api/compania/";

    private final CompaniaService companiaService;

    @Autowired
    public CompaniaController(CompaniaService companiaService) {
        this.companiaService = companiaService;
    }


    /*
    @GetMapping(value = ApiConstants.COMPANIACONTROLLER_OBTENERLISTACOMPROMISOS_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<CoCompania>> getCompanias(boolean filtroActivo) throws IntranetException{
       String userLoggedIn = SecurityUtils.getCurrentUserLogin();
       log.info(LogConstants.LOG_GET_COCOMPANIAS,userLoggedIn,RequestMethod.GET);
       HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
       List<CoCompania> companias;
        try{
            checkCurrentUserIsLogged(userLoggedIn);
            httpStatus=HttpStatus.OK;
            if (filtroActivo){
                companias=companiaService.getCompaniasActive(userLoggedIn);
            } else {
                companias=companiaService.getAllCompanias(userLoggedIn);
            }
            return new ResponseEntity<>(companias,httpStatus);
        }catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CoCompania.class, filtroActivo);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
    */
    /**
     * GET  /compania: Devuelve la lista de compañías con paginación dependiendo del
     * parametro que se introduzca en el fintro de busqueda.
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF o  Sector. Input de busqueda.
     * @return - ResponseEntity con status 201 (Created) y body con lista de clientes dependiendo dependiendo
     * de la paginación y del filtro de busqueda,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista de companias
*/
    @GetMapping(value = ApiConstants.COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CoCompania>> getCompaniaPageable(Pageable pageable,
                                                                @RequestParam(value = "userTextFilter", required = false,
                                                                        defaultValue = "") String userTextFilter,boolean filtroActivo) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Page<CoCompania> compania;
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;


        try {
            /* Check current user*/
            checkCurrentUserIsLogged(userLogin);

            if(filtroActivo) {
                // Obtenemos la lista de Clientes con Paginacion del servicio
                compania = companiaService.getCompaniaPageable(pageable, userTextFilter);
            }
            else {
                compania = companiaService.getAllCompanias(pageable,userTextFilter);

            }
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(compania, Constants.ENTITY_NAME_COMPANIA);
            return ResponseEntity.ok().headers(headers).body(compania);



        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CoCompania.class, pageable);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }


    /**
     * GET  /companiaFilter: Devuelve la lista de compañías con paginación dependiendo del
     * parametro que se introduzca en el fintro de busqueda, devuelve un DTO con los campos idCompania, nombre, cif
     * y pais.
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF. Input de busqueda.
     * @return - ResponseEntity con status 201 (Created) y body con lista de clientes dependiendo dependiendo
     * de la paginación y del filtro de busqueda,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista de companias
     */
    @GetMapping(value = ApiConstants.COMPANIACONTROLLER_OBTENERLISTACOMPANIASPAGINACION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CompaniaDTO>> getCompaniaDTOPageable(Pageable pageable,
                                                                    @RequestParam(value = "userTextFilter", required = false,
                                                                            defaultValue = "") String userTextFilter) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            /* Check current user */
            checkCurrentUserIsLogged(userLogin);
            // Obtenemos la lista de Clientes con Paginacion del servicio

            Page<CompaniaDTO> companiaDTOs = companiaService.getCompaniaDTOPageable(pageable, userTextFilter);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(companiaDTOs, Constants.ENTITY_NAME_COMPANIA);

            return ResponseEntity.ok().headers(headers).body(companiaDTOs);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CompaniaDTO.class, pageable);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    @GetMapping(value = ApiConstants.COMPANIACONTROLLER_OBTENERCOMPANIAPORDEFECTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CompaniaDTO> getCompaniaDTOPageable() throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            /* Check current user */
            checkCurrentUserIsLogged(userLogin);
            // Se obtiene la compañia por defecto

            CompaniaDTO companiaDefDTO = companiaService.getDefaultCompaniaDTO();

            return ResponseEntity.ok().body(companiaDefDTO);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CompaniaDTO.class, HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * Método que actualiza una compañia existente en BBDD
     *
     * @param compania
     * @return
     */
    @PutMapping(value = ApiConstants.COMPANIACONTROLLER_ACTUALIZARCOMPANIA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CoCompania> updateCompania(@RequestBody CoCompania compania) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_UPDATE_COMPANIA, userLogin, RequestMethod.POST);

            /* Check current user */
            checkCurrentUserIsLogged(userLogin);

            compania.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            CoCompania companiaUpdated = companiaService.updateCompania(compania);

            return ResponseEntity.created(new URI(URI_BASE + companiaUpdated.getIdCompania()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_COMPANIA,
                            companiaUpdated.getIdCompania().toString()))
                    .body(companiaUpdated);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CoCompania.class, compania);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * POST  /Compania: Crea una nueva compañia
     *
     * @return - ResponseEntity con status 201 (Created) y body con compañia creado,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo crear la compañia
     */
    @PostMapping(value = ApiConstants.COMPANIACONTROLLER_CREARCOMPANIA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CoCompania> createCompania(@RequestBody CoCompania compania) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_CREATE_COMPANIA, userLogin, RequestMethod.POST);

            /* Check current user */
            checkCurrentUserIsLogged(userLogin);

            compania.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            CoCompania companiaCreated = companiaService.createCompania(compania);

            return ResponseEntity.created(new URI(URI_BASE + companiaCreated.getIdCompania()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_COMPANIA,
                            companiaCreated.getIdCompania().toString()))
                    .body(companiaCreated);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CoCompania.class, compania);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    @DeleteMapping(value = ApiConstants.COMPANIASCONTROLLER_BORRARCOMPANIAID_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaCompania(@PathVariable Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info(LogConstants.LOG_DELETE_COMPANIAID,userLoggedIn,RequestMethod.DELETE,id);
        try{
            checkCurrentUserIsLogged(userLoggedIn);
            CoCompania compania=companiaService.bajaCompania(id,userLoggedIn);
            httpStatus=HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CoCompania.class.getName(),compania.toString())).build();
        } catch (IntranetException e){
            log.info(e);
            throw e;
        } catch (Exception e){
            log.info(e);
            throw new IntranetException(CoCompania.class,id);
        } finally {
            log.info(FINALLY_RESPONSE,userLoggedIn,httpStatus);
        }
    }
    @PutMapping(value = ApiConstants.COMPANIASCONTROLLER_ACTIVAR_COMPROMISO_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<CoCompania> activarCompania(@RequestBody CoCompania compania) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_ACTIVAR_COMPANIA,userLoggedIn,RequestMethod.PUT);
        try {
            checkCurrentUserIsLogged(userLoggedIn);
            CoCompania coCompania=companiaService.activarCompania(compania,userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CoCompania.class.getName(),compania.getIdCompania().toString())).body(coCompania);
        } catch (IntranetException e){
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CoCompania.class, compania);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Valida que el usuario que llame al método sea valido
     *
     * @param userLoggedIn String con el nombre del usuario
     * @throws IntranetException UNAUTHORIZED
     */
    private void checkCurrentUserIsLogged(String userLoggedIn) throws IntranetException {
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }


}
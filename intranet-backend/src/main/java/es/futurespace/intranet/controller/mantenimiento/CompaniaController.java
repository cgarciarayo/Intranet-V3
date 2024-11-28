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
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
@Log4j2
public class CompaniaController {

    private final CompaniaService companiaService;

    public CompaniaController(CompaniaService companiaService) {
        this.companiaService = companiaService;
    }

    /**
     * GET  /compania: Devuelve la lista de compañías con paginación dependiendo del
     * parametro que se introduzca en el fintro de busqueda.
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF o  Sector. Input de busqueda.
     * @return - ResponseEntity con status 201 (Created) y body con lista de clientes dependiendo
     * de la paginación y del filtro de búsqueda,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no está logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista de companias
     */
    @GetMapping(value = ApiConstants.COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CoCompania>> getCompaniaPageable(Pageable pageable,
                                                                @RequestParam(required = false,
                                                                        defaultValue = "") String userTextFilter, boolean filtroActivo,@RequestParam Integer userLoggedSecure) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_COMPANIA,userLogin,RequestMethod.GET);
            Page<CoCompania> compania = null;

            /******************************************************************************
             * Modificación: se comprueba si el usuario ha escrito en el buscador o no,   *
             * y dentro de cada uno de esos casos, se comprueba si está activo el check   *
             * de "Ver Activas" para realizar una consulta u otra.                        *
             ******************************************************************************/

            if(userTextFilter.isEmpty()){ //Buscador Vacío.
                if(filtroActivo){ //Ver Activas ON
                    compania = companiaService.getAllCompaniasActive(pageable);
                }
                else { //Ver Activas OFF
                    compania = companiaService.getAllCompanias(pageable, userTextFilter);
                }
            }
            else { //Buscador con Contenido.
                if(filtroActivo){ //Ver Activas ON
                    compania = companiaService.getCompaniaPageableActive(pageable, userTextFilter);
                }
                else { //Ver Activas OFF
                    compania = companiaService.getCompaniaPageable(pageable, userTextFilter);
                }
            }

            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(compania, Constants.ENTITY_NAME_COMPANIA);
            return ResponseEntity.ok().headers(headers).body(compania);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CompaniaDTO.class, pageable);
        }
    }

    /**
     * GET /companiaFilter: Devuelve la lista de compañías con paginación dependiendo del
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
                                                                    @RequestParam(required = false,
                                                                            defaultValue = "") String userTextFilter, @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_COMPANIA,userLogin,RequestMethod.GET);
            Page<CompaniaDTO> companiaDTOs = companiaService.getCompaniaDTOPageable(pageable, userTextFilter);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(companiaDTOs, Constants.ENTITY_NAME_COMPANIA);
            return ResponseEntity.ok().headers(headers).body(companiaDTOs);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CompaniaDTO.class, pageable);
        }
    }

    /**
     * Gets compania dto pageable.
     *
     * @return the compania dto pageable
     * @throws IntranetException the intranet exception
     */
    @GetMapping(value = ApiConstants.COMPANIACONTROLLER_OBTENERCOMPANIAPORDEFECTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CompaniaDTO> getCompaniaDTOPageable(@RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_COMPANIA,userLogin,RequestMethod.GET);
            CompaniaDTO companiaDefDTO = companiaService.getDefaultCompaniaDTO();
            return ResponseEntity.ok().body(companiaDefDTO);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Update compania response entity.
     *
     * @param compania the compania
     * @return the response entity
     * @throws IntranetException the intranet exception
     */
    @PutMapping(value = ApiConstants.COMPANIACONTROLLER_ACTUALIZARCOMPANIA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CoCompania> updateCompania(@RequestBody CoCompania compania,@RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_COMPANIA, userLogin, RequestMethod.POST,compania.getIdCompania());
            compania.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            CoCompania companiaUpdated = companiaService.updateCompania(compania);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_COMPANIA,
                            companiaUpdated.getIdCompania().toString()))
                    .body(companiaUpdated);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * POST  /Compania: Crea una nueva compañía
     *
     * @return - ResponseEntity con status 201 (Created) y body con compañia creado,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo crear la compañia
     */
    @PostMapping(value = ApiConstants.COMPANIACONTROLLER_CREARCOMPANIA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CoCompania> createCompania(@RequestBody CoCompania compania,@RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_CREATE_COMPANIA, userLogin, RequestMethod.POST,compania.getNombre());

            compania.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            CoCompania companiaCreated = companiaService.createCompania(compania);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_COMPANIA,
                            companiaCreated.getIdCompania().toString()))
                    .body(companiaCreated);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping(value = ApiConstants.COMPANIASCONTROLLER_BORRARCOMPANIAID_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaCompania(@PathVariable Integer id,@RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_DELETE_COMPANIAID, userLogin, RequestMethod.DELETE, id);

            CoCompania compania = companiaService.bajaCompania(id, userLogin);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CoCompania.class.getName(), compania.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping(value = ApiConstants.COMPANIASCONTROLLER_ACTIVAR_COMPROMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CoCompania> activarCompania(@RequestBody CoCompania compania,@RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_ACTIVAR_COMPANIA, userLogin, RequestMethod.PUT,compania.getIdCompania());

            CoCompania coCompania = companiaService.activarCompania(compania, userLogin);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CoCompania.class.getName(), compania.getIdCompania().toString())).body(coCompania);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
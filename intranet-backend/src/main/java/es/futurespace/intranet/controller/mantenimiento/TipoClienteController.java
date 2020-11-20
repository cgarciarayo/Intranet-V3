package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoClienteOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.UserRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.TipoClienteService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * REST controller for managing TipoCliente.
 */
@CrossOrigin // para dejar acceder a mi API
@RestController
@RequestMapping("/api")
public class TipoClienteController {

    private static final Logger log = LogManager.getLogger(TipoClienteController.class);
    private final String regExp = "('(''|[^'])*')|(;)|(\b(ALTER|CREATE|DELETE|DROP|EXEC(UTE){0,1}|INSERT( +INTO){0,1}" +
            "|MERGE|SELECT|UPDATE|UNION( +ALL){0,1})\b)";

    @Autowired
    private TipoClienteService tipoClienteService;

    @Autowired
    private UserRepository userRepository;

    /**
     * POST /TipoCliente : Create a new TipoCliente.
     *
     * @param tipoCliente
     *            the tipoCliente to create
     * @return the ResponseEntity with status 201 (Created) and with body the
     *         new tipoCliente, or with status 400 (Bad Request) if the
     *         tipoCliente has already an ID
     * @throws URISyntaxException
     *             if the Location URI syntax is incorrect
     */
    @RequestMapping(value = "/tiposCliente",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTipoCliente> createTipoCliente(@RequestBody CtTipoCliente tipoCliente) throws URISyntaxException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idEmpleadoCia = SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - create tiposCliente", userLoggedIn, RequestMethod.POST);
        try{
            log.debug("REST request to save tipoCliente : {}", tipoCliente);
            tipoCliente.setIdCiaUsuarioAlta(idEmpleadoCia);
            CtTipoCliente retrievedTipoCliente = tipoClienteService.createTipoCliente(tipoCliente, idEmpleadoCia);
            return ResponseEntity.created(new URI("/api/tiposCliente/" + retrievedTipoCliente.getIdTiposCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert("TiposCliente", retrievedTipoCliente.getIdTiposCliente().toString()))
                    .body(retrievedTipoCliente);
        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * PUT /tipoCliente : Updates an existing tipoCliente.
     *
     * @param tipoCliente
     *            the tipoCliente to update
     * @return the ResponseEntity with status 200 (OK) and with body the updated
     *         tipoCliente, or with status 400 (Bad Request) if the tipoCliente
     *         is not valid, or with status 500 (Internal Server Error) if the
     *         tipoCliente couldnt be updated
     * @throws URISyntaxException
     *             if the Location URI syntax is incorrect
     */
    @RequestMapping(value = "/tiposCliente",
            method = RequestMethod.PUT,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTipoCliente> updateTipoCliente(@RequestBody CtTipoCliente tipoCliente)
            throws URISyntaxException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idEmpleadoCia=SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - update puestos", userLoggedIn, RequestMethod.POST);
        try{
            log.debug("REST request to update tipoCliente : {}", tipoCliente);
            CtTipoCliente result = tipoClienteService.updateTipoCliente(tipoCliente, idEmpleadoCia);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert("TiposCliente", tipoCliente.getIdTiposCliente().toString()))
                    .body(result);
        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * GET /tipoCliente : get all the tipoCliente.
     *
     * @return the ResponseEntity with status 200 (OK) and the list of
     *         tipoCliente in body
     */
    @RequestMapping(value = "/tiposCliente",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL+  ","+ AuthoritiesConstants.DIRECTOR+"')")
    public ResponseEntity<List<CtTipoCliente>> getAlltipoCliente(boolean filtroActivo) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idEmpleadoCia = SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        TipoClienteOnStartupCache tipoClienteCache=TipoClienteOnStartupCache.getInstance();
        log.info("[{}] {} - all tiposCliente", userLoggedIn, RequestMethod.GET);
        List<CtTipoCliente> resultList;
        try {
            if (filtroActivo) {
                List<CtTipoCliente> listaResultado = new ArrayList<>();
                for (CtTipoCliente tipoCliente : tipoClienteCache.getAllTipoCliente()) {
                    if (tipoCliente.getFechaBaja() == null)
                        listaResultado.add(tipoCliente);
                }
                //return listaResultado;
                //resultList = tipoClienteService.getTipoClienteActivoList(idEmpleadoCia);
                //httpStatus = HttpStatus.OK;
                return new ResponseEntity<>(listaResultado, httpStatus);
            } else {
                resultList = tipoClienteService.getAllTipoCliente(idEmpleadoCia);
                httpStatus = HttpStatus.OK;
                return new ResponseEntity<>(resultList, httpStatus);
            }
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", idEmpleadoCia, httpStatus);
        }
    }

    //@RequestMapping(value = "/tiposCliente/getAllNotFbaja",
    //	method = RequestMethod.GET,
    //	produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL+  ","+ AuthoritiesConstants.DIRECTOR+"')")
    //public List<TipoCliente> getAllTipoClienteNotFbaja(){
    //	log.debug("REST request to get all tipo cliente without Fbaja");
    //	TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();

    //	return tipoClienteCache.getAllTipoClienteFBajaList();

    /**
     * DELETE /tipoCliente/:id : delete the "id" tipoCliente.
     *
     * @param id
     *            the id of the tipoCliente to delete
     * @return the ResponseEntity with status 200 (OK)
     */
    @RequestMapping(value = "/tiposCliente/{id}",
            method = RequestMethod.DELETE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<Void> deleteTipoCliente(@PathVariable Integer id){
        Integer userLoggedIn = SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info("[{}] {} - baja Tipos Cliente id[{}]", userLoggedIn, RequestMethod.DELETE, id);
        try{
            CtTipoCliente tipoCliente = tipoClienteService.bajaTipoCliente(id,userLoggedIn);
            httpStatus = HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("tipoCliente", tipoCliente.toString())).build();
        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }
}

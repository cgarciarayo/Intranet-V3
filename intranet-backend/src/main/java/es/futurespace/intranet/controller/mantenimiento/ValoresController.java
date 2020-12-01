package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.cache.onstartup.ValoresOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.ValoresService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import java.net.URI;
import java.util.Date;
import java.util.List;

//Clase actualmente interna para su uso en las validaciones
@Controller
@RequestMapping("/api")
public class ValoresController {

    Integer valoresTipo = 001;
    @Inject
    private ValoresRepository valoresRepository;

    private static final Logger log = LogManager.getLogger(ValoresController.class);
    private static final String ENTITY_NAME = "CtValores";
    private static final String URI_BASE = "/api/valores/";

    @Autowired
    ValoresService valoresService;

    //Llamada para recoger los valores para calcular los dias posibles de validacion
    public CtValores getValueByRol(String clave) {
        ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();
        return valoresCache.getByClaveByTipo(clave, valoresTipo);
    }

    public CtValores getValueByClaveAndTipo(String clave, Integer tipo) {
        ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

        return valoresCache.getByClaveByTipo(clave, tipo);
    }

    /**
     * Recuperamos los dias de margen que tiene un role para validar.
     * <b>El tipo siempre va a ser '001'</b>
     *
     * @param key <pre><b>String</b> con la clave del role del usuario. PE: <i>ROLE_USER</i> </pre>
     */
    public Integer getValorMargen(String key) {
        ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

        return new Integer(valoresCache.getByRolString(key));
    }

    /**
     * @param valores
     * @return guarda un valor en base de datos
     */
    @PostMapping(value = "/api/valores",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtValores> createValores(@RequestBody CtValores valores) {
        HttpStatus httpStatus= HttpStatus.OK;
        try {
            log.info("[{}] {} - create valores", SecurityUtils.getCurrentUserLogin(), RequestMethod.POST);

            CtValores valoresNew = new CtValores();

            /* Check current user */
            Integer idCiaUsuarioAlta = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioAlta == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for tipoDesarrollo new */
            valoresNew.setDescripcion(valores.getDescripcion());
            valoresNew.setClave(valores.getClave());
            valoresNew.setTipo(valores.getTipo());
            valoresNew.setValor(valores.getValor());
            valoresNew.setIdCiaUsuarioAlta(idCiaUsuarioAlta);

            /* Creating new tipoDesarrollo */
            valoresService.createValores(valoresNew);

            /* Getting tipoDesarrolloCreated */
            CtValores valoresCreated = valoresService.findValoresByDescripcion(valores.getDescripcion());

            return ResponseEntity.created(new URI(URI_BASE + valoresCreated.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            valoresCreated.getId().toString()))
                    .body(valoresCreated);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    httpStatus);
        }
    }

        /**
     * @return una lista con todas los valores de la tabla CM_VALORES
     */
        @GetMapping(value = "/valores",
                produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
        public ResponseEntity<List<CtValores>> getAllValores(@RequestParam boolean filtroActivo) {
            try{
                log.info("[{}] {} - getAll valores", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

                /* Check current user */
                String userLogin = SecurityUtils.getCurrentUserLogin();
                if (userLogin == null) {
                    return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
                }

                List<CtValores> valoresList = (filtroActivo)?
                        valoresService.getValoresFiltereActive():
                        valoresService.getAllValores();



                return ResponseEntity.ok()
                        .headers(HeaderUtil.createAlert(
                                ENTITY_NAME))
                        .body(valoresList);

            }
            catch (IntranetException e){
                return ResponseEntity.badRequest()
                        .headers(HeaderUtil.createFailureAlert(
                                e.getEntityName(),
                                e.getErrorKey(),
                                e.getDefaultMessage()))
                        .body(null);
            }
            catch (Exception e){
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }
            finally{
                log.info("[{}] Response {}",
                        SecurityUtils.getCurrentUserLogin(),
                        HttpStatus.OK);
            }
    }

    /**
     * @param idValor
     * @return un valor entero con la cantidad de filas actualizadas (0 es un no borrado, y 1 un borrado)
     */
    @DeleteMapping(value = "/api/valores",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtValores> deleteValores(@PathVariable Integer idValor) {

        try {
            log.info("[{}] {} - discharge tipoDesarrollo", SecurityUtils.getCurrentUserLogin(), RequestMethod.DELETE);

            /* Check current user */
            Integer idCiaUsuarioBaja = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioBaja == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for tipoDesarrolloAux */
            CtValores valoresAux = valoresService.findValoresByIdValores(idValor);
            valoresAux.setIdCiaUsuarioBaja(idCiaUsuarioBaja);

            /* Updating tipoDesarrollo in the database */
            valoresService.bajaValores(valoresAux);

            CtValores valoresDischarged = valoresService.findValoresByIdValores(idValor);

            return ResponseEntity.created(new URI(URI_BASE + valoresDischarged.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            valoresDischarged.getId().toString()))
                    .body(valoresDischarged);

        } catch (IntranetException e) {
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }
    @PutMapping(value = "/valores",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtValores> updateValores(@RequestBody CtValores valores){
        try{
            log.info("[{}] {} - update tipoDesarrollo", SecurityUtils.getCurrentUserLogin(), RequestMethod.PUT);

            /* Check current user */
            Integer idCiaUsuarioModi = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioModi == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for tipoDesarrolloNew */
            CtValores valoresNew = new CtValores();
            valoresNew.setId(valores.getId());
            valoresNew.setDescripcion(valores.getDescripcion());
            valoresNew.setIdCiaUsuarioModificacion(idCiaUsuarioModi);

            valoresNew.setFechaModificacion(new Date(System.currentTimeMillis()));

            /* Updating tipoDesarrollo in the database */
            valoresService.updateValores(valoresNew);

            /* Getting tipoDesarrolloUpdated */
            CtValores valoresUpdated = valoresService.findValoresByIdValores(valores.getId());

            return ResponseEntity.created(new URI(URI_BASE + valoresUpdated.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            valoresUpdated.getId().toString()))
                    .body(valoresUpdated);

        }
        catch (IntranetException e){
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        finally{
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }

    @GetMapping(value = "/valores/{idValores}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtValores> getValores(@PathVariable Integer idValores) {
        try{
            log.info("[{}] {} - get valores", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Getting tipoDesarrolloFind */
            CtValores valoresFind = valoresService.findValoresByIdValores(idValores);

            return ResponseEntity.created(new URI(URI_BASE + valoresFind.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            valoresFind.getId().toString()))
                    .body(valoresFind);

        }
        catch (IntranetException e){
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        finally{
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }

    }
}




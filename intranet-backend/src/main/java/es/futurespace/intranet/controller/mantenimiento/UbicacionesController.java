package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.UbicacionesService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

@Controller
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
public class UbicacionesController {

    private static final Logger log = LogManager.getLogger(UbicacionesController.class);
    private static final String ENTITY_NAME_COUNTRY = "CtPaises";
    private static final String ENTITY_NAME_PROVINCE = "CtPaises";

    @Autowired
    private UbicacionesService ubicacionesService;

    /**
     * GET  /clientes/ubicaciones: Devuelve DTO con listas de paises y provincias.
     *
     * @return - ResponseEntity con status 201 (Created) y body con DTO de paises y provincias,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el DTO
     */
    @GetMapping(value = ApiConstants.UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UbicacionesDTO> getUbicaciones() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_GET_ALLUBICACIONES, userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            UbicacionesDTO ubicaciones = ubicacionesService.getUbicaciones();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_COUNTRY + ", " + ENTITY_NAME_PROVINCE))
                    .body(ubicaciones);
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
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET  /ubicaciones/paises: Devuelve lista de paises.
     *
     * @return - ResponseEntity con status 201 (Created) y body con List<CtPaises> ,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value =ApiConstants.UBICACIONESCONTROLLER_OBTENERPAISES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtPaises>> getPaises() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_GET_ALLPAISES, userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            List<CtPaises> paisesList = ubicacionesService.getPaises();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_COUNTRY))
                    .body(paisesList);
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
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET  /ubicaciones/provincias: Devuelve lista de provincias.
     *
     * @return - ResponseEntity con status 201 (Created) y body con List<CtPaises> ,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = ApiConstants.UBICACIONESCONTROLLER_OBTENERPROVINCIAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtProvincias>> getProvincias() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_GET_ALLPROVINCIAS, userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            List<CtProvincias> provinciasList = ubicacionesService.getProvincias();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_PROVINCE))
                    .body(provinciasList);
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
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

}

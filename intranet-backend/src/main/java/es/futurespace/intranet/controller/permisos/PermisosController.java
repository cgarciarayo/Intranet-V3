package es.futurespace.intranet.controller.permisos;
import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.dto.permisos.TipoPermisoDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.permisos.PermisosService;
import es.futurespace.intranet.service.permisos.SolicitudPermisosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import io.swagger.models.auth.In;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.List;


/**
 * CONTROLADOR DE TIPO DE PERMISOS
 */

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class PermisosController {


    private final PermisosService permisosService;


    @Autowired
    public PermisosController(PermisosService permisosService) {
        this.permisosService = permisosService;
    }

    /**
     * GET /permiso
     * Método para obtener todos los permisos
     * @return Lista de tipos de permiso
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<TipoPermisoDTO>> getPermisos() throws IntranetException {
        //Se comprueba que el usuario esta logged
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try {
            log.info(LogConstants.LOG_GET_PERMISOS,userLogged,RequestMethod.GET);
            List<TipoPermisoDTO> permisos = permisosService.getAllPermisos();
            return ResponseEntity.ok(permisos);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }



    /**
     * POST /permiso
     * Método que crea un nuevo permiso
     * @param permiso Permiso nuevo creado
     * @return ResponseEntity con status 201 (Created) y body del nuevo puesto
     * @throws IntranetException ResponseEntity con status 400 (Bad Request) si el puesto ya existe
     *                           ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo crear
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.PERMISOSCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public  ResponseEntity<String>  createPermiso(@RequestBody TipoPermisoDTO permiso) throws IntranetException {
        //Se comprueba que el usuario esta logged
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try {
            log.info(LogConstants.LOG_CREATE_PERMISO,userLogged,RequestMethod.POST,
                    permiso.getNombre());
            permisosService.createPermiso(permiso);
            return ResponseEntity.ok().body(Constants.OK_STRING);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /**
     * PUT /permiso
     * Método que actualiza el permiso pasado por parámetro
     * @param permiso Permiso que deseo actualizar
     * @return String de tipo OK
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> updatePermiso(@RequestBody TipoPermisoDTO permiso) throws IntranetException {
        //Se comprueba que el usuario esta logged
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try {
            log.info(LogConstants.LOG_UPDATE_PERMISO,userLogged,RequestMethod.PUT,
                    permiso.getIdTipoPermiso());
            ResponseEntity.ok(permisosService.updatePermiso(permiso));
            return ResponseEntity.ok().body(Constants.OK_STRING);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * DELETE /permiso/deletePermission/{id}
     * Método para eliminar un permiso
     * @param id Identificador del permiso que se desea eliminar
     * @return String de confirmación
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_BORRARPERMISOID_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> deletePermiso(@PathVariable Integer id) throws IntranetException{
        //Se comprueba que el usuario esta logged
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try{
            log.info(LogConstants.LOG_DELETE_PERMISO, userLogged,RequestMethod.PUT,
                    id);
            permisosService.deletePermiso(id);
            return ResponseEntity.ok().body(Constants.OK_STRING);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
    /**
     * PUT /permiso/darBajaPermission/{id}
     * Método para eliminar o dar de baja permiso
     * @param id  id del permiso que se desea dar de baja
     * @return String de tipo OK
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_BAJAPERMISOID_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> bajaPermiso(@PathVariable Integer id) throws IntranetException {
        //Se comprueba que el usuario esta logged
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try{
            log.info(LogConstants.LOG_BAJA_PERMISO,userLogged,RequestMethod.PUT,
                    id);
            permisosService.bajaPermiso(id);
            return ResponseEntity.ok().body(Constants.OK_STRING);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT /permiso/activar/{id}
     * Método que sirve para activar el permiso pasado por parámetro
     * @param id , es Id del permiso que sea desea activar
     * @return String de tipo OK
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_ACTIVAR_PERMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> activarPermiso(@PathVariable Integer id) throws IntranetException {
        //Se comprueba que el usuario esta logged
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try{
            log.info(LogConstants.LOG_ACTIVAR_PERMISO,userLogged,RequestMethod.PUT,id);
            permisosService.activarPermiso(id);
            return ResponseEntity.ok().body(Constants.OK_STRING);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CtTipoPermiso.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
















}

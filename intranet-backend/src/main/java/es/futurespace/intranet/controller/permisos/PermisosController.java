package es.futurespace.intranet.controller.permisos;

import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.dto.permisos.TipoPermisoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.permisos.PermisosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.Constants;
import io.swagger.models.auth.In;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;


//Controller para gestionar PERMISOS

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class PermisosController {

    private final PermisosService permisosService;

    private final EmpleadosService empleadosService;

    @Autowired
    public PermisosController(PermisosService permisosService,EmpleadosService empleadosService){
        this.permisosService=permisosService;
        this.empleadosService = empleadosService;
    }

    /**
     * GET /permiso
     * Método que obtiene todos los permiso segun si quiero activos, o por nombre
     * @return
     * @throws IntranetException
     */
    @GetMapping(value= ApiConstants.PERMISOSCONTROLLER_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<TipoPermisoDTO>> getPermisos() throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        List<TipoPermisoDTO> permisos=permisosService.getAllPermisos();
        return ResponseEntity.ok(permisos);
    }


    /**
     * POST /permiso
     * Método que crea un nuevo permiso
     * @param permiso
     * @return ResponseEntity con status 201 (Created) y body del nuevo puesto
     * @throws IntranetException
     * ResponseEntity con status 400 (Bad Request) si el puesto ya existe
     * ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo crear
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value= ApiConstants.PERMISOSCONTROLLER_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTipoPermiso> createPermiso(@RequestBody CtTipoPermiso permiso)throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        return ResponseEntity.ok(permisosService.createPermiso(permiso));
    }

    /**
     * PUT /permiso
     * Método que actualiza el permiso pasado por parámetro
     * @param permiso Permiso que deseo actualizar
     * @return
     * @throws IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping (value= ApiConstants.PERMISOSCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTipoPermiso> updatePermiso(@RequestBody CtTipoPermiso permiso) throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        return ResponseEntity.ok(permisosService.updatePermiso(permiso));
    }

    /**
     * DELETE /permiso/permiso/{id}
     * Método para eliminar o dar de baja permiso
     * @param id
     * @return
     * @throws IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping (value= ApiConstants.PERMISOSCONTROLLER_BORRARPERMISOID_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTipoPermiso> bajaPermiso(@PathVariable Integer id)throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        permisosService.bajaPermiso(id);
        return ResponseEntity.ok().build();
    }

    /**
     * PUT /permiso/activar/{id}
     * @param id
     * @return
     * @throws IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_ACTIVAR_PERMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE )
    public ResponseEntity<CtTipoPermiso> activarPermiso(@PathVariable Integer id)throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        permisosService.activarPermiso(id);
        return ResponseEntity.ok().build();
    }


    /**
     * GET /permiso/solicitudes
     *Método para obtener todas las solicitudes de permisos de un empleado
     * @param idCiaEmpleado
     * @return
     * @throws IntranetException
     */
    @GetMapping(value= ApiConstants.PERMISOSCONTROLLER_SOLICITUDES_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesPermisos(@RequestParam("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        List<SolicitudPermisosDTO> solicitudes=permisosService.getSolicitudesPermisos(idCiaEmpleado);
        return ResponseEntity.ok(solicitudes);

    }

    /**
     * POST /permiso/solicitudes
     * Método para crear un solicitud de permiso
     * @param solicitud
     * @return
     * @throws IntranetException
     */
    @PostMapping(value= ApiConstants.PERMISOSCONTROLLER_SOLICITUDES_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PmSolicitudPermiso> createSolicitud(@RequestBody SolicitudPermisosDTO solicitud) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        PmSolicitudPermiso solicitudPermiso=permisosService.createSolicitud(solicitud);
        return ResponseEntity.ok(solicitudPermiso);

    }
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_OBTENERVALIDACIONPERMISOS_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesManager(@PathVariable String originView) throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        List<SolicitudPermisosDTO> solicitudPermisosValidacion=null;
        switch (originView){
            case Constants.ADMINISTRACION:
                solicitudPermisosValidacion= permisosService.getAllSolicitudesPermisosByAdmin();
                break;
            case Constants.MANAGER:
                solicitudPermisosValidacion= permisosService.getAllSolicitudesPermisosByManager();
                break;
        }

        return ResponseEntity.ok(solicitudPermisosValidacion);
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @PostMapping(value =ApiConstants.PERMISOSCONTROLLER_UPDATEESTADOPERMISO_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SolicitudPermisosDTO> updateEstadoSolicitudValidacionAprobada(@PathVariable String originView,@RequestBody SolicitudPermisosDTO solicitud) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        switch (originView){
            case Constants.ADMINISTRACION:

                break;
            case Constants.MANAGER:

                break;
        }

        permisosService.updateSolicitudAprobada(solicitud);
return null;
    }
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @PostMapping(value =ApiConstants.PERMISOSCONTROLLER_UPDATEESTADOPERMISO_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SolicitudPermisosDTO> updateEstadoSolicitudValidacionRechazada(@PathVariable String originView,@RequestBody SolicitudPermisosDTO solicitud) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);


        switch (originView){
            case Constants.ADMINISTRACION:

                break;
            case Constants.MANAGER:

                break;
        }

        permisosService.updateSolicitudRechazada(solicitud);
        return null;
    }
}

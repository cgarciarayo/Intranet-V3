package es.futurespace.intranet.controller.permisos;

import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.permisos.PermisosService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;


//Controller para gesitonar PERMISOS

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class PermisosController {

    private final PermisosService permisosService;

    @Autowired
    public PermisosController(PermisosService permisosService){this.permisosService=permisosService;}

    /**
     * GET /permiso
     * Método que obtiene todos los permiso
     * @return
     * @throws IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value= ApiConstants.PERMISOSCONTROLLER_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTipoPermiso>> getPermisos() throws IntranetException{
        List<CtTipoPermiso> permisos=permisosService.getAllPermisos();
        return ResponseEntity.ok(permisos);
    }

    /**
     * GET /permiso/nombres
     * @return
     * @throws IntranetException
     */

    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_TIPOS_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTipoPermiso>> getPermisosSinBaja() throws IntranetException{
        List<CtTipoPermiso> tipospermisos=permisosService.getAllPermisosSinBaja();
        return ResponseEntity.ok(tipospermisos);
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
        return ResponseEntity.ok(permisosService.updatePermiso(permiso));
    }
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping (value= ApiConstants.PERMISOSCONTROLLER_BORRARPERMISOID_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaPermiso(@PathVariable Integer id)throws IntranetException{
        permisosService.bajaPermiso(id);
        return ResponseEntity.ok().build();
    }
}

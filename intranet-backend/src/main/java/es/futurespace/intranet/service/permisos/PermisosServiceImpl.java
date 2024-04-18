package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.dto.permisos.TipoPermisoDTO;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.excel.ConsultaProyectosExcelView;
import es.futurespace.intranet.excel.PermisosExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.permisos.PermisosRepository;
import es.futurespace.intranet.repository.permisos.SolicitudesPermisosRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.*;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

/**
 * SERVICIO PARA LOS TIPOS DE PERMISOS
 */
@Service
@Log4j2
public class PermisosServiceImpl implements PermisosService {

    private final PermisosRepository permisosRepository;

    private final SolicitudesPermisosRepository solicitudesPermisosRepository;

    @Autowired
    public PermisosServiceImpl(PermisosRepository permisosRepository, SolicitudesPermisosRepository solicitudesPermisosRepository) {
        this.permisosRepository = permisosRepository;
        this.solicitudesPermisosRepository = solicitudesPermisosRepository;
    }


    /**
     * Método para obtener todos los permisos
     *
     * @return Lista de permisos
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public List<TipoPermisoDTO> getAllPermisos() throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try {
            //Obtengo todos los permisos
            List<CtTipoPermiso> permisos = permisosRepository.findAll();
            List<TipoPermisoDTO> result = new ArrayList<>();
            log.info(LogConstants.LOG_CREATING_DTO,userLogged,StackTraceElement.class);
            //Creo la lista de DTOs
            for (CtTipoPermiso permiso : permisos) {
                TipoPermisoDTO permisoDTOS;
                //Miro si esta en uso el permiso
                Boolean enUso = solicitudesPermisosRepository.existsByIdTipoPermiso(permiso.getIdTipoPermiso());
                permisoDTOS = new TipoPermisoDTO(permiso, enUso);
                result.add(permisoDTOS);
            }
            return result;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(TipoPermisoDTO.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * Método para dar de alta un nuevo permiso
     *
     * @param permiso Permiso que se quiere dar de alta
     * @throws IntranetException en caso de que ya exista
     */
    public void createPermiso(TipoPermisoDTO permiso) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EXIST_PERMISO,userLogged,permiso.getNombre());
            //Compruebo si existe el permiso
            if (permisosRepository.existsByNombre(permiso.getNombre())) {
                throw new IntranetException(ErroresEnum.PERMISSION_ALREADY_EXIST);
            }
            //Creo un objeto CtTipoPermiso por que tengo un DTO
            CtTipoPermiso permisoNuevo = new CtTipoPermiso();
            //Doy valores a los campos del objeto
            permisoNuevo.setNombre(permiso.getNombre());
            permisoNuevo.setDescripcion(permiso.getDescripcion());
            permisoNuevo.setCasoPorHoras(permiso.getCasoPorHoras());
            permisoNuevo.setDias(permiso.getDias());
            permisoNuevo.setCondicionEspecial(permiso.getCondicionEspecial());
            permisoNuevo.setDescCondicionEspecial(permiso.getDescCondicionEspecial());
            permisoNuevo.setDiasExtra(permiso.getDiasExtra());
            permisoNuevo.setIdActividad(permiso.getIdActividad());
            //Guardamos objeto en la Base de datos
            permisosRepository.save(permisoNuevo);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /**
     * Método para actualizar un permiso
     *
     * @param permiso Permiso que se quiere editar
     * @return Permiso que se ha actualizado
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public CtTipoPermiso updatePermiso(TipoPermisoDTO permiso) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_PERMISO_ANTIGUO,userLogged,permiso.getIdTipoPermiso());
            //Obtengo el permiso antiguo por su id
            CtTipoPermiso oldPermission = permisosRepository.findById(permiso.getIdTipoPermiso()).orElseThrow(() -> new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));
            //Creo un objeto CtTipoPermiso por que tengo un DTO
            CtTipoPermiso permisoActualizado = new CtTipoPermiso();
            //Actualizo los atributos del objeto
            permisoActualizado.setNombre(permiso.getNombre());
            permisoActualizado.setDescripcion(permiso.getDescripcion());
            permisoActualizado.setDias(permiso.getDias());
            permisoActualizado.setCasoPorHoras(permiso.getCasoPorHoras());
            permisoActualizado.setDescCondicionEspecial(permiso.getDescCondicionEspecial());
            permisoActualizado.setDiasExtra(permiso.getDiasExtra());
            permisoActualizado.setCondicionEspecial(permiso.getCondicionEspecial());
            permisoActualizado.setIdTipoPermiso(permiso.getIdTipoPermiso());
            permisoActualizado.setIdActividad(permiso.getIdActividad());
            //Compruebo que el nombre no es el mismo
            if (permiso.getNombre().equals(oldPermission.getNombre()) && permisosRepository.existsByNombre(permiso.getNombre())) {
                //Guardo el objeto
                return permisosRepository.save(permisoActualizado);
            } else {
                throw new IntranetException(ErroresEnum.PERMISSION_NAME_SAME);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para dar de baja un permiso
     *
     * @param idPermiso identificador del permiso que se quiere dar de baja
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void bajaPermiso(Integer idPermiso) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_FIND_PERMISO, userLogged,idPermiso);
            //Obtengo el permiso con ese identificador
            CtTipoPermiso permiso = permisosRepository.findById(idPermiso).orElseThrow(() -> new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));
            log.info(LogConstants.LOG_BAJA_PERMISO_NOMBRE,userLogged,permiso.getNombre(),System.currentTimeMillis());
            //Le asigno la fecha actual al campo de fechaBaja
            permiso.setFechaBaja(new Date(System.currentTimeMillis()));
            //Guardo el objeto
            permisosRepository.save(permiso);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para eliminar un permiso
     *
     * @param idPermiso Identificar del tipo de permiso
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void deletePermiso(Integer idPermiso) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_FIND_PERMISO, userLogged,idPermiso);
            //Obtengo el permiso con ese identificador
            CtTipoPermiso permiso=permisosRepository.findById(idPermiso).orElseThrow(() -> new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));
            //Compruebo que existe alguna solicitud utilizando ese tipo de permiso
            if (!solicitudesPermisosRepository.existsByIdTipoPermiso(idPermiso)) {
                log.info(LogConstants.LOG_DELETE_PERMISO_NOMBRE,userLogged,permiso.getNombre());
                //Elimino el permiso
                permisosRepository.deleteCtTipoPermisoByIdTipoPermiso(idPermiso);
            }else{
                throw new IntranetException(ErroresEnum.PERMISSION_ALREADY_USED);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para activar un permiso
     *
     * @param idPermiso Identificador del permiso que se quiere activar
     * @return El permiso activado
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public CtTipoPermiso activarPermiso(Integer idPermiso) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_FIND_PERMISO, userLogged,idPermiso);
            //Obtengo el permiso con ese identificador y me aseguro que tenga la fecha de baja no sea null
            CtTipoPermiso permisoConBajaNoNUll = permisosRepository.getByIdTipoPermisoFechaBajaNotNull(idPermiso);
            if (permisoConBajaNoNUll == null) {
                throw new IntranetException(ErroresEnum.PERMISSION_ALREADY_CANCELED);
            } else {
                log.info(LogConstants.LOG_ACTIVAR_PERMISO_NOMBRE,userLogged,permisoConBajaNoNUll.getNombre());
                //Pongo la fecha de baja a null
                permisoConBajaNoNUll.setFechaBaja(null);
                return permisosRepository.save(permisoConBajaNoNUll);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}

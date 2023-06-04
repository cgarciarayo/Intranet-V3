package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.dto.permisos.TipoPermisoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.permisos.PermisosRepository;
import es.futurespace.intranet.repository.permisos.SolicitudesPermisosRepository;
import es.futurespace.intranet.service.vacaciones.VacacionesService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import jdk.nashorn.internal.runtime.regexp.joni.exception.InternalException;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.EMPLOYEE_NOT_FOUND;
import static es.futurespace.intranet.utils.enums.ErroresEnum.SOLICITUD_NOT_FOUND;

@Service
@Log4j2
public class PermisosServiceImpl implements PermisosService {
    @Autowired
    private PermisosRepository permisosRepository;
    @Autowired
    private SolicitudesPermisosRepository solicitudesPermisosRepository;

    private EmpleadosRepository empleadosRepository;

    private static final Integer ESTADO_PENDIENTE_MANAGER = 1;
    private static final Integer ESTADO_RECHAZADA_MANAGER = 2;
    private static final Integer ESTADO_PENDIENTE_RRHH = 3;
    private static final Integer ESTADO_RECHAZADA_RRHH = 4;
    private static final Integer ESTADO_JUSTIFICANTE_PENDIENTE = 5;
    private static final Integer ESTADO_APROBADA = 6;

    @Override
    public List<TipoPermisoDTO> getAllPermisos() throws IntranetException{
            //Obtengo todos los permisos
            List<CtTipoPermiso> permisos=permisosRepository.findAll();
            //Obtengo todas las solicitudes
            List<TipoPermisoDTO> result=new ArrayList<>();
            for (CtTipoPermiso permiso:permisos){
                TipoPermisoDTO permisoDTOS;
                //Miro si esta en uso el permiso
                Boolean enUso=solicitudesPermisosRepository.existsByIdTipoPermiso(permiso.getIdTipoPermiso());
                permisoDTOS=new TipoPermisoDTO(permiso,enUso);
                result.add(permisoDTOS);
            }
        return result;
    }


    /**
     * Método para dar de alta un nuevo permiso
     * @param permiso
     * @return permiso que se da de alta
     * @throws IntranetException en caso de que ya exista
     */
    @Override
    public CtTipoPermiso createPermiso(CtTipoPermiso permiso) throws IntranetException{
        //Compruebo si existe el permiso
        if(permisosRepository.existsByNombre(permiso.getNombre())){
            throw new IntranetException(ErroresEnum.PERMISSION_ALREADY_EXIST);
        }
        //Guardamos objeto en la Base de datos
        return permisosRepository.save(permiso);
    }

    /**
     * Método para actualizar un permiso
     * @param permiso
     * @return
     * @throws IntranetException
     */
    @Override
    public CtTipoPermiso updatePermiso(CtTipoPermiso permiso) throws IntranetException{
        //Obtengo el permiso antiguo por su id
        CtTipoPermiso oldPermission=permisosRepository.findById(permiso.getIdTipoPermiso())
                .orElseThrow(()->new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));
        //Compruebo que el nombre no es el mismo
        if (permiso.getNombre().equals(oldPermission.getNombre())&& permisosRepository.existsByNombre(permiso.getNombre())){
            return permisosRepository.save(permiso);
        }else {
            throw new IntranetException(ErroresEnum.PERMISSION_NAME_SAME);
        }
        //Actualizamos objeto en la Base de datos

    }

    /**
     * Método para dar de baja en caso de que este en uso, o eliminar el permiso
     * @param idPermiso identificador del permiso que se quiere dar de baja
     * @return
     * @throws IntranetException
     */
    public CtTipoPermiso bajaPermiso(Integer idPermiso) throws IntranetException{

        //Obtengo el permiso con ese id
        CtTipoPermiso permiso=permisosRepository.findById(idPermiso)
                .orElseThrow(()->new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));
        //Comprobar si esta en uso en las solicitud de permisos, en caso de no estar la elimino
        if(!solicitudesPermisosRepository.existsByIdTipoPermiso(idPermiso)) {
           permisosRepository.deleteCtTipoPermisoByIdTipoPermiso(idPermiso);
            return new CtTipoPermiso();
        }else {
            permiso.setFechaBaja(new Date(System.currentTimeMillis()));
            return permisosRepository.save(permiso);
        }

    }
    public CtTipoPermiso activarPermiso(Integer idPermiso)throws IntranetException{
        CtTipoPermiso permiso=permisosRepository.findById(idPermiso)
                .orElseThrow(()->new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));

        CtTipoPermiso permisoConBajaNoNUll=permisosRepository.getByIdTipoPermisoFechaBajaNotNull(permiso.getIdTipoPermiso());
        if(permisoConBajaNoNUll ==null){
            throw new IntranetException(ErroresEnum.PERMISSION_ALREADY_CANCELED);
        }else {
            permisoConBajaNoNUll.setFechaBaja(null);
            return permisosRepository.save(permisoConBajaNoNUll);
        }

    }

    public List<SolicitudPermisosDTO>getSolicitudesPermisos(Integer idCiaEmpleado) throws IntranetException{
            List<SolicitudPermisosDTO> solicitudPermisosDTOS=new ArrayList<>();
            List<PmSolicitudPermiso> solicitudPermisos=solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleado(idCiaEmpleado);
            for (PmSolicitudPermiso solicitud:solicitudPermisos){
                SolicitudPermisosDTO permiso;
                Boolean justificado;
                Boolean justicantePendiente;
                if(solicitud.getJustificante()==null){//Si no hay justificante subido
                    justificado=false;

                }else {
                    justificado=true;
                }
                if(solicitud.getIdEstado()==ESTADO_JUSTIFICANTE_PENDIENTE){//Compruebo si esta esta pendiente el justificante
                    justicantePendiente=true;
                }else {
                    justicantePendiente=false;
                }
                permiso=new SolicitudPermisosDTO(solicitud,justificado,justicantePendiente);
                solicitudPermisosDTOS.add(permiso);
            }
            return solicitudPermisosDTOS;
    }


    public PmSolicitudPermiso createSolicitud(SolicitudPermisosDTO solicitud) throws IntranetException{
        //Mirar si hay que comprobar algo
        PmSolicitudPermiso solicitudPermiso=new PmSolicitudPermiso();
        solicitudPermiso.setIdCiaEmpleado(solicitud.getIdCiaEmpleado());
        solicitudPermiso.setIdTipoPermiso(solicitud.getIdTipoPermiso());
        solicitudPermiso.setFechaSolicitud(solicitud.getFechaSolicitud());
        solicitudPermiso.setFechaInicio(solicitud.getFechaInicio());
        solicitudPermiso.setFechaFin(solicitud.getFechaFin());
        //Le pongo a 1 que es "Pendiente Validación Mánager"
        solicitudPermiso.setIdEstado(ESTADO_PENDIENTE_MANAGER);

       return solicitudesPermisosRepository.save(solicitudPermiso);
    }

    public List<SolicitudPermisosDTO>getAllSolicitudesPermisosByManager()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        List<SolicitudPermisosDTO> permisosAdmin=new ArrayList<>();
        System.out.println(SecurityUtils.getCurrentUserUidCia());
        try{
            List<PmSolicitudPermiso> permisosList=solicitudesPermisosRepository.getPermisosPendientesDeValidarPorManagerByIdCiaManager(SecurityUtils.getCurrentUserUidCia());

            for(PmSolicitudPermiso permisos: permisosList){
                SolicitudPermisosDTO solicitud;
                solicitud=new SolicitudPermisosDTO(permisos);
                permisosAdmin.add(solicitud);
            }
            return permisosAdmin;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }


    }

    public List<SolicitudPermisosDTO> getAllSolicitudesPermisosByAdmin() throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        List<SolicitudPermisosDTO> permisosAdmin = new ArrayList<>();
        try {
            //Busco la que tenga el estado 3 que es "Pendiente de Validación RRHH"
            List<PmSolicitudPermiso> permisosList = solicitudesPermisosRepository.getPermisosPendientesDeValidarByIdRRHH();
            for (PmSolicitudPermiso permisos : permisosList) {
                Boolean justificado;
                Boolean justicantePendiente;
                if(permisos.getJustificante()==null){//Si no hay justificante subido
                    justificado=false;

                }else {
                    justificado=true;
                }
                if(permisos.getIdEstado()==ESTADO_JUSTIFICANTE_PENDIENTE){//Compruebo si esta esta pendiente el justificante
                    justicantePendiente=true;
                }else {
                    justicantePendiente=false;
                }
                SolicitudPermisosDTO solicitud;
                solicitud = new SolicitudPermisosDTO(permisos,justificado,justicantePendiente);
                permisosAdmin.add(solicitud);
            }
            return permisosAdmin;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }


    }

    public void checkResponseValidationPermisoManager(Integer idSolicitud,Boolean isValidada,String motivo) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_MANAGER_CHECK_PERMISSION, userLoggedIn);

        //Obtengo el permiso
        PmSolicitudPermiso solicitudPermiso=solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
        //Se comprueba que existe la solicitud
        if (solicitudPermiso == null) {
            log.error(LogConstants.LOG_VACACIONES_ID_NOT_FOUND, userLoggedIn, idSolicitud);
            throw new IntranetException(SOLICITUD_NOT_FOUND);
        }

        try{
            if(isValidada){
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_PENDIENTE_RRHH);
                //Mandar correo??
            }else {
                //Incluir motivo rechazo
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_RECHAZADA_MANAGER);
                //Mandar correo
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        }

    }

    public void checkRespondeValidationPermisoRRHH(Integer idSolicitud,Boolean isValidada,String motivo) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_RRHH_CHECK_PERMISSION, userLoggedIn);

        //Obtengo el permiso
        PmSolicitudPermiso solicitudPermiso=solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
        //Se comprueba que existe la solicitud
        if (solicitudPermiso == null) {
            log.error(LogConstants.LOG_VACACIONES_ID_NOT_FOUND, userLoggedIn, idSolicitud);
            throw new IntranetException(SOLICITUD_NOT_FOUND);
        }
        try{
            if(isValidada){
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_JUSTIFICANTE_PENDIENTE);
                //mail
            }else {
                //Motivo del rechazo
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_RECHAZADA_RRHH);
                //mail
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        }
    }
    public List<SolicitudPermisosDTO> getSolicitudesConsulta()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<SolicitudPermisosDTO> permisosBuscados=new ArrayList<>();
        //Busco la que tenga el estado 3 que es "Pendiente de Validación RRHH"
        try {
            List<PmSolicitudPermiso> permisosList = solicitudesPermisosRepository.findAll();
            Boolean justificado;
            for (PmSolicitudPermiso permisos : permisosList) {
                SolicitudPermisosDTO solicitud;
                if(permisos.getJustificante()==null){//Si no hay justificante subido
                    justificado=false;

                }else {
                    justificado=true;
                }


                solicitud = new SolicitudPermisosDTO(permisos,justificado);
                permisosBuscados.add(solicitud);
            }
            return permisosBuscados;

        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }

    }
}

package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.ImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.permisos.EstadosRepository;
import es.futurespace.intranet.repository.permisos.PermisosRepository;
import es.futurespace.intranet.repository.permisos.SolicitudesPermisosRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import javax.mail.MessagingException;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;
import static java.time.temporal.ChronoUnit.DAYS;

@Service
@Log4j2
public class SolicitudPermisosServiceImpl implements SolicitudPermisosService{

    /*Constantes de los estados de las solicitudes*/
    private static final Integer ESTADO_PENDIENTE_MANAGER = 1;
    private static final Integer ESTADO_RECHAZADA_MANAGER = 2;
    private static final Integer ESTADO_PENDIENTE_RRHH = 3;
    private static final Integer ESTADO_RECHAZADA_RRHH = 4;
    private static final Integer ESTADO_JUSTIFICANTE_PENDIENTE = 5;
    private static final Integer ESTADO_APROBADA = 6;
    private static final Integer ESTADO_CANCELADA=7;
    private static final Integer ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE=8;
    private static final String PERMISSION = Constants.PETICIONESPERMISOS_PERMISOS;
    private static final String BARRA = System.getProperty(Constants.BARRA);
    private static final String ROOT_DIRECTORY = (BARRA.equals("\\")) ? "C:\\" : "/";

    private static final String DIRECTORIO_JUSTIFIANTES="Justificantes";
    private final SolicitudesPermisosRepository solicitudesPermisosRepository;
    private final PermisosRepository permisosRepository;
    private final EmailService emailService;
    private final EmpleadosRepository empleadosRepository;
    private final PeriodoImputacionesRepository periodoImputacionesRepository;
    private final IaImputacionesHorasRepository imputacionesHorasRepository;
    private final ImputacionesProyectosRepository imputacionesProyectosRepository;
    private final EmpleadosService empleadosService;

    private final EquiposTrabajoService equiposTrabajoService;

    private final EstadosRepository estadosRepository;

    @Autowired
    public SolicitudPermisosServiceImpl(SolicitudesPermisosRepository solicitudesPermisosRepository,
                                        EmailService emailService,EmpleadosRepository empleadosRepository,
                                        PermisosRepository permisosRepository,PeriodoImputacionesRepository periodoImputacionesRepository,
                                        IaImputacionesHorasRepository imputacionesHorasRepository,
                                        ImputacionesProyectosRepository imputacionesProyectosRepository,EmpleadosService empleadosService,EquiposTrabajoService equiposTrabajoService,EstadosRepository estadosRepository){
        this.solicitudesPermisosRepository=solicitudesPermisosRepository;
        this.emailService=emailService;
        this.empleadosRepository=empleadosRepository;
        this.permisosRepository=permisosRepository;
        this.periodoImputacionesRepository=periodoImputacionesRepository;
        this.imputacionesProyectosRepository=imputacionesProyectosRepository;
        this.imputacionesHorasRepository=imputacionesHorasRepository;
        this.empleadosService=empleadosService;
        this.equiposTrabajoService=equiposTrabajoService;
        this.estadosRepository=estadosRepository;
    }


    public List<SolicitudPermisosDTO>getSolicitudesPermisos(Integer idCiaEmpleado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            List<SolicitudPermisosDTO> solicitudPermisosDTOS=new ArrayList<>();
            List<PmSolicitudPermiso> solicitudPermisos=solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleado(idCiaEmpleado);
            for (PmSolicitudPermiso solicitud:solicitudPermisos){
                SolicitudPermisosDTO permiso;
                Boolean justificado = StringUtils.hasText(solicitud.getJustificante());
                Boolean justificantePendiente=ESTADO_JUSTIFICANTE_PENDIENTE.equals(solicitud.getIdEstado());
                Boolean cancelado=ESTADO_CANCELADA.equals(solicitud.getIdEstado());
                permiso=new SolicitudPermisosDTO(solicitud,justificado,justificantePendiente,cancelado,solicitud.getMotivo());
                solicitudPermisosDTOS.add(permiso);
            }
            return solicitudPermisosDTOS;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }

    }
public PmSolicitudPermiso createSolicitud(SolicitudPermisosDTO solicitud) throws IntranetException {
    String userLoggedIn = SecurityUtils.getCurrentUserLogin();
    try {
        //Busco si existe ese permiso
        PmSolicitudPermiso solicitudExistente = solicitudesPermisosRepository.findByIdSolicitudPermiso(solicitud.getIdSolicitudPermiso());
        //Se comprueba si existe ya esa solicitud
        if (solicitudExistente != null) {
            log.error(LogConstants.LOG_PERMISSION_ID_ALREADY_EXIST, userLoggedIn, solicitud.getIdSolicitudPermiso());
            throw new IntranetException(ErroresEnum.PERMISSION_REQUEST_ALREADY_EXIST);
        }
        PmSolicitudPermiso solicitudPermiso = new PmSolicitudPermiso();
        solicitudPermiso.setIdCiaEmpleado(solicitud.getIdCiaEmpleado());
        solicitudPermiso.setIdTipoPermiso(solicitud.getIdTipoPermiso());
        solicitudPermiso.setFechaSolicitud(new java.util.Date());
        solicitudPermiso.setFechaInicio(solicitud.getFechaInicio());
        solicitudPermiso.setFechaFin(solicitud.getFechaFin());
        solicitudPermiso.setIdEstado(ESTADO_PENDIENTE_MANAGER);
        solicitudesPermisosRepository.save(solicitudPermiso);
        //Envío mail
        Optional<EmEmpleados> empleadoSolicitante = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado());
        CtTipoPermiso permiso = permisosRepository.getCtTipoPermisoByIdTipoPermiso(solicitudPermiso.getIdTipoPermiso());


        EmEmpleados to = null;
        if (empleadoSolicitante.isPresent()) {
            to = empleadoSolicitante.get().getManager();
        }
        EmEmpleados cc = null;
        if (empleadoSolicitante.isPresent()) {
            cc = empleadoSolicitante.get();
        }
        String tipoPermiso = permiso.getNombre();
        EmEmpleados empleado = cc;
        Calendar calendar=Calendar.getInstance();
        calendar.setTime(solicitud.getFechaInicio());
        String periodo;
        if(calendar.get(Calendar.HOUR) != 0){

            periodo = formateDateConHoras(solicitud.getFechaInicio()) + "  , " + formateDateConHoras(solicitud.getFechaFin());
        }else {
            periodo =formateDate(solicitud.getFechaInicio()) + "  ,  " + formateDate(solicitud.getFechaFin());
        }

        notificacionSolicitudPermisos(to, cc, empleado, periodo, tipoPermiso);
        return solicitudPermiso;
    }catch (IntranetException e){
        log.error(e);
        throw e;
    }catch (Exception e){
        log.error(e);
        throw new IntranetException(SolicitudPermisosDTO.class, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
    public List<SolicitudPermisosDTO> getAllSolicitudesPermisosByAdmin() throws IntranetException{
        List<SolicitudPermisosDTO> permisosAdmin = new ArrayList<>();
        try {
            //Busco la que tenga el estado 3 que es "Pendiente de Validación RRHH"
            List<PmSolicitudPermiso> permisosList = solicitudesPermisosRepository.getPermisosPendientesDeValidarByIdRRHH();
            return getSolicitudPermisosDTOS(permisosList, permisosAdmin);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(SolicitudPermisosDTO.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public List<SolicitudPermisosDTO> getAllSolicitudesPermisosByManager()throws IntranetException{
        List<SolicitudPermisosDTO> permisosAdmin=new ArrayList<>();
        try{
            List<PmSolicitudPermiso> permisosList=solicitudesPermisosRepository.getPermisosPendientesDeValidarPorManagerByIdCiaManager(SecurityUtils.getCurrentUserUidCia());
            for(PmSolicitudPermiso permisos: permisosList){
                SolicitudPermisosDTO solicitud;
                solicitud=new SolicitudPermisosDTO(permisos);
                permisosAdmin.add(solicitud);
            }
            return permisosAdmin;
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(SolicitudPermisosDTO.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public void checkResponseValidationPermisoManager(Integer idSolicitud,Boolean isValidada,String motivo) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_MANAGER_CHECK_PERMISSION, userLoggedIn);
        try{
        //Obtengo el permiso
        PmSolicitudPermiso solicitudPermiso=solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
        //Se comprueba que existe la solicitud

        if (solicitudPermiso == null) {
            log.error(LogConstants.LOG_PERMISSION_REQUEST_NOT_FOUND, userLoggedIn, idSolicitud);
            throw new IntranetException(PERMISSION_REQUEST_NOT_FOUND);
        }
            String tipoPermiso=solicitudPermiso.getPermiso().getNombre();
            String periodo=formateDate(solicitudPermiso.getFechaInicio())+" - "+formateDate(solicitudPermiso.getFechaFin());
            if(isValidada){
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_PENDIENTE_RRHH,null);
                //Mandar correo??
                EmEmpleados empleado=solicitudPermiso.getEmpleado();
                String estado=solicitudPermiso.getEstado().getEstado();
                //To es RRHH
                notificacionCambioEstado(null, empleado,empleado,periodo,tipoPermiso,estado);
            }else {
                //Incluir motivo rechazo
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_RECHAZADA_MANAGER,motivo);
                //Mandar correo al empleado y cc al manager
                EmEmpleados to=solicitudPermiso.getEmpleado();
                EmEmpleados cc=to.getManager();
                EmEmpleados empleado=to;
                notificacionRechazoPermiso(to,cc,empleado,periodo,tipoPermiso,motivo);
            }
        }catch (IntranetException e) {
            log.error(e);
            throw e;
        }catch (Exception e){
           log.error(e);
           throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }

    }
    public void checkResponseValidationPermisoRRHH(Integer idSolicitud,Boolean isValidada,String motivo) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_RRHH_CHECK_PERMISSION, userLoggedIn);
        try{
            //Obtengo el permiso
            PmSolicitudPermiso solicitudPermiso=solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
            Integer estadoSolicitud=solicitudPermiso.getIdEstado();
            //Se comprueba que existe la solicitud
            if (solicitudPermiso == null) {
                log.error(LogConstants.LOG_PERMISSION_REQUEST_NOT_FOUND, userLoggedIn, idSolicitud);
                throw new IntranetException(SOLICITUD_NOT_FOUND);
            }
            if(Boolean.TRUE.equals(isValidada)){
                String tipoPermiso=solicitudPermiso.getPermiso().getNombre();
                String periodo=formateDate(solicitudPermiso.getFechaInicio())+" - "+formateDate(solicitudPermiso.getFechaFin());
                EmEmpleados empleado=solicitudPermiso.getEmpleado();
                if(ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE.equals(estadoSolicitud)) {
                    solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_APROBADA,null);

                    imputacionesSolicitudesAprobadas(solicitudPermiso);
                    List<EmEmpleados> to=getPlsEmpleado(solicitudPermiso);
                    List<EmEmpleados> cc=new ArrayList<>();
                    EmEmpleados copiaNotificacionCambio=solicitudPermiso.getEmpleado().getManager();

                    String estado=estadosRepository.findById(ESTADO_APROBADA).get().getEstado();
                    notificacionCambioEstado(empleado,copiaNotificacionCambio,empleado,periodo,tipoPermiso,estado);
                    notificacionPls(to,cc,empleado,tipoPermiso,periodo);
                }else {
                    solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_JUSTIFICANTE_PENDIENTE,null);
                    String estado=estadosRepository.findById(ESTADO_JUSTIFICANTE_PENDIENTE).get().getEstado();
                    //Mandar correo al empleado y cc al manager
                    EmEmpleados cc=solicitudPermiso.getEmpleado();
                    notificacionCambioEstado(null,cc,empleado,periodo,tipoPermiso,estado);
                }
                //mail a PLS
            }else {
                EmEmpleados to=solicitudPermiso.getEmpleado();
                EmEmpleados cc=to.getManager();
                String tipoPermiso=solicitudPermiso.getPermiso().getNombre();
                String periodo=formateDate(solicitudPermiso.getFechaInicio())+" - "+formateDate(solicitudPermiso.getFechaFin());
                if(ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE.equals(solicitudPermiso.getIdEstado())){
                        solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_JUSTIFICANTE_PENDIENTE,motivo);
                        solicitudesPermisosRepository.updateJustificanteNull(idSolicitud);
                        eliminacionJustificante(userLoggedIn,idSolicitud);
                        notificacionRechazoPermiso(to,cc, to,periodo,tipoPermiso,motivo);
                }else{
                    //Motivo del rechazo
                    solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_RECHAZADA_RRHH,motivo);
                    notificacionRechazoPermiso(to,cc, to,periodo,tipoPermiso,motivo);
                }
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    public List<SolicitudPermisosDTO> getSolicitudesConsulta()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<SolicitudPermisosDTO> permisosBuscados=new ArrayList<>();
        try {
            List<PmSolicitudPermiso> permisosList = solicitudesPermisosRepository.findAll();
            for (PmSolicitudPermiso permisos : permisosList) {
                SolicitudPermisosDTO solicitud;
                boolean justificado=permisos.getJustificante()!=null;
                if(ESTADO_PENDIENTE_MANAGER.equals(permisos.getIdEstado())||ESTADO_PENDIENTE_RRHH.equals(permisos.getIdEstado())||ESTADO_JUSTIFICANTE_PENDIENTE.equals(permisos.getIdEstado())){
                    solicitud = new SolicitudPermisosDTO(permisos,justificado);
                    permisosBuscados.add(solicitud);
                }
            }
            return permisosBuscados;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }
    public void cancelSolicitud(Integer idSolicitud)throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            //Obtengo el permiso
            PmSolicitudPermiso solicitudPermiso=solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
            //Se comprueba que existe la solicitud
            if (solicitudPermiso == null) {
                log.error(LogConstants.LOG_PERMISSION_REQUEST_NOT_FOUND, userLoggedIn, idSolicitud);
                throw new IntranetException(ErroresEnum.PERMISSION_REQUEST_NOT_FOUND);
            }
            //Compruebo que no se encuentre ya aprobada
            if(!ESTADO_APROBADA.equals(solicitudPermiso.getIdEstado())){
                solicitudPermiso.setIdEstado(ESTADO_CANCELADA);
                solicitudesPermisosRepository.save(solicitudPermiso);

                //MAILS
                EmEmpleados empleado=solicitudPermiso.getEmpleado();
                EmEmpleados cc = empleado;
                EmEmpleados to=empleado.getManager();
                String tipoPermiso=solicitudPermiso.getPermiso().getNombre();
                String periodo=formateDate(solicitudPermiso.getFechaInicio())+" , "+formateDate(solicitudPermiso.getFechaFin());

                notificacionCancelacionPermiso(to,cc,empleado,periodo,tipoPermiso);
            }
        }catch (IntranetException e) {
            log.error(e);
            throw e;
        }catch(Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    public List<SolicitudPermisosDTO> getSolicitudesByEstado(Integer idEstado) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            List<PmSolicitudPermiso> solicitudesDePermiso;
            if(ESTADO_PENDIENTE_MANAGER.equals(idEstado)){
                solicitudesDePermiso=solicitudesPermisosRepository.getPermisosPendientesDeValidarPorManagerByIdCiaManager(SecurityUtils.getCurrentUserUidCia());
            }else {
                solicitudesDePermiso= solicitudesPermisosRepository.getPmSolicitudPermisoByIdEstado(idEstado);
            }
            List<SolicitudPermisosDTO> solicitudPermisosDTOS =new ArrayList<>();
            return getSolicitudPermisosDTOS(solicitudesDePermiso, solicitudPermisosDTOS);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * Método para crear los DTOS de las solicitudes de permisos
     * @param solicitesDePermiso
     * @param solicitudPermisosDTOS
     * @return
     */
    private List<SolicitudPermisosDTO> getSolicitudPermisosDTOS(List<PmSolicitudPermiso> solicitesDePermiso, List<SolicitudPermisosDTO> solicitudPermisosDTOS) {
        for (PmSolicitudPermiso solicitudes : solicitesDePermiso) {
            Boolean justificado = StringUtils.hasText(solicitudes.getJustificante());
            Boolean justificantePendiente=ESTADO_JUSTIFICANTE_PENDIENTE.equals(solicitudes.getIdEstado());
            Boolean cancelado=ESTADO_CANCELADA.equals(solicitudes.getIdEstado());
            SolicitudPermisosDTO solicitud;
            solicitud = new SolicitudPermisosDTO(solicitudes,justificado,justificantePendiente,cancelado,solicitudes.getMotivo());
            solicitudPermisosDTOS.add(solicitud);
        }
        return solicitudPermisosDTOS;
    }

    public List<SolicitudPermisosDTO> getSolicitudByNombreAndByYear(Integer idCiaEmpleado,Integer year) throws IntranetException{

        try {
            List<PmSolicitudPermiso> permisosEmpleado=new ArrayList<>();
            if(idCiaEmpleado==null && year!=null){
                permisosEmpleado=solicitudesPermisosRepository.getPmSolicitudPermisoByYearAprobado(year);
            }else if(idCiaEmpleado!=null && year==null){
                permisosEmpleado=solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleadoAprobada(idCiaEmpleado);
            }else if(idCiaEmpleado!=null){
               permisosEmpleado=solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleadoAndYear(idCiaEmpleado,year);
            }

          List<SolicitudPermisosDTO> solicitudPermisosDTOS=new ArrayList<>();
          for(PmSolicitudPermiso permisos: permisosEmpleado){
              SolicitudPermisosDTO permiso;
              permiso=new SolicitudPermisosDTO(permisos);
              solicitudPermisosDTOS.add(permiso);
          }
          return solicitudPermisosDTOS;

        }catch (Exception e){
            log.error(e);
            throw new IntranetException(SolicitudPermisosDTO.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    public void notificacionSolicitudPermisos(EmEmpleados to,EmEmpleados cc,EmEmpleados empleado,String periodo, String tipoPermiso) throws IntranetException{
        try {
            emailService.solicitudPermisos(SecurityUtils.getCurrentUserLogin(),to,cc,empleado,periodo,tipoPermiso);
        }catch (MessagingException e){
            throw new RuntimeException(e);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }

    }
    public void notificacionCambioEstado(EmEmpleados to,EmEmpleados cc,EmEmpleados empleado,String periodo, String tipoPermiso,String estado) throws IntranetException {
        try {
            emailService.notificacionCambioEstadoPermiso(SecurityUtils.getCurrentUserLogin(),to,cc,empleado,periodo,tipoPermiso,estado);
        }catch (MessagingException e){
            throw new RuntimeException(e);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    public void notificacionRechazoPermiso(EmEmpleados to,EmEmpleados cc,EmEmpleados empleado,String periodo, String tipoPermiso,String motivo) throws IntranetException{
        try {
            emailService.rechazoSolicitudPermiso(SecurityUtils.getCurrentUserLogin(),to,cc,empleado,periodo,tipoPermiso, motivo);
        }catch (MessagingException e){
            throw new RuntimeException(e);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }
    public void notificacionCancelacionPermiso(EmEmpleados to,EmEmpleados cc,EmEmpleados empleado,String periodo, String tipoPermiso) throws IntranetException{
        try {
            emailService.cancelacionSolicitudPermiso(SecurityUtils.getCurrentUserLogin(),to,cc,empleado,periodo,tipoPermiso);
        }catch (MessagingException e){
            throw new RuntimeException(e);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    public List<EmEmpleados> getPlsEmpleado(PmSolicitudPermiso solicitud) throws IntranetException {
        List<PrProyectos> proyectosEmpleadoList=equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(solicitud.getIdCiaEmpleado(),new Date(System.currentTimeMillis()));
        List<EmEmpleados> plsEmpleado=new ArrayList<>();
        for(PrProyectos proyecto: proyectosEmpleadoList){
            plsEmpleado.add(proyecto.getResponsableTecnico());

        }
        return plsEmpleado;
    }
    public void notificacionPls(List<EmEmpleados> to, List<EmEmpleados> cc,EmEmpleados empleado, String tipoPermiso, String periodo) throws IntranetException {
        try {
        emailService.avisoPermisoPls(SecurityUtils.getCurrentUserLogin(),to,cc,empleado,tipoPermiso,periodo);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    public void imputacionesSolicitudesAprobadas(PmSolicitudPermiso solicitud) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        try {
            Date fechaInicio=new Date(solicitud.getFechaInicio().getTime());
            Date fechaFin=new Date(solicitud.getFechaFin().getTime());
            int idCiaEmpleado = solicitud.getIdCiaEmpleado();
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            IaPeriodoImputaciones iaPeriodoImputaciones=new IaPeriodoImputaciones();
            iaPeriodoImputaciones.setIdCiaEmpleado(idCiaEmpleado);
            iaPeriodoImputaciones.setFechaInicio(fechaInicio);
            iaPeriodoImputaciones.setFechaFin(fechaFin);
            iaPeriodoImputaciones.setIdEstadoImputacion(3);
            iaPeriodoImputaciones.setObservaciones(PERMISSION);
            iaPeriodoImputaciones.setIdCiaValidador(userUidCia);
            iaPeriodoImputaciones.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
            iaPeriodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
            iaPeriodoImputaciones.setIdCiaUsuarioModi(null);
            iaPeriodoImputaciones.setFechaModi(null);
            guardarIaImputaciones(solicitud,fechaInicio,fechaFin,idCiaEmpleado,empleado,
                    iaPeriodoImputaciones);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    public void guardarIaImputaciones(PmSolicitudPermiso solicitudPermisos,Date fechaInicio,Date fechaFin,
                                      int idCiaEmpleado,EmEmpleados empleado,IaPeriodoImputaciones iaPeriodoImputaciones) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        try {
            periodoImputacionesRepository.save(iaPeriodoImputaciones);
            Integer idPeriodoImputacion=periodoImputacionesRepository.getIdPeriodoImputacion(idCiaEmpleado,
                    fechaInicio,
                    fechaFin,
                    PERMISSION);
            Integer idActividad=solicitudPermisos.getPermiso().getIdActividad();
            IaImputacionesProyectos iaImputacionesProyectos=new IaImputacionesProyectos();
            iaImputacionesProyectos.setIdPeriodoImputacion(idPeriodoImputacion);
            iaImputacionesProyectos.setIdProyecto(0);
            iaImputacionesProyectos.setIdTipoActividad(idActividad);
            iaImputacionesProyectos.setIdEstadoImputacion(3);
            iaImputacionesProyectos.setObservaciones(PERMISSION);
            iaImputacionesProyectos.setIdCiaValidador(userUidCia);
            iaImputacionesProyectos.setFechaAlta(empleado.getFechaAlta());
            iaImputacionesProyectos.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
            iaImputacionesProyectos.setFechaModi(null);
            iaImputacionesProyectos.setIdCiaUsuarioModi(null);
            imputacionesProyectosRepository.save(iaImputacionesProyectos);
            Integer idImputacionProyecto=imputacionesProyectosRepository.getIdImputacionProyecto(
                    idPeriodoImputacion,0,idActividad,3);
            BigDecimal jornadaEmpleado=empleado.getHorasSemanales();
            if(jornadaEmpleado==null){
                jornadaEmpleado=new BigDecimal(40);
            }
            int jornada=jornadaEmpleado.intValue();
            float horasImputadas = jornada/5f;

            IaImputacionesHoras iaImputacionesHoras = new IaImputacionesHoras();
            iaImputacionesHoras.setIdImputacionProyecto(idImputacionProyecto);
            iaImputacionesHoras.setHorasImputadas(horasImputadas);
            iaImputacionesHoras.setFechaAlta(empleado.getFechaAlta());
            iaImputacionesHoras.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
            iaImputacionesHoras.setFechaModi(null);
            iaImputacionesHoras.setIdCiaUsuarioModi(null);
            Calendar calendar=Calendar.getInstance();
            calendar.setTime(fechaInicio);
            if(calendar.get(Calendar.HOUR) != 0){
                //Relleno de las IAs
                guardarImputacionIaCasoPorHoras(fechaInicio,fechaFin,iaImputacionesHoras);
            }else {
                guardarImputacionesIaCasoPorDias(fechaInicio,fechaFin,iaImputacionesHoras,horasImputadas);
            }

            log.info(LogConstants.LOG_RRHH_VALIDATION_PERMISSION_ID,userLoggedIn,
                    solicitudPermisos.getIdSolicitudPermiso());
            //MAIL
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
   public void guardarImputacionIaCasoPorHoras(Date fechaInicio,Date fechaFin,
                                               IaImputacionesHoras iaImputacionesHoras){
       long diffTime = fechaFin.getTime()-fechaInicio.getTime();
       long minutosTotales = diffTime/60000;
       long horas = minutosTotales/60;
       long minutos = minutosTotales%60;
       float horasYminFloat = horas+(minutos/60.0f);
       iaImputacionesHoras.setFechaImputacion(fechaInicio);
       iaImputacionesHoras.setHorasImputadas(horasYminFloat);
       imputacionesHorasRepository.save(iaImputacionesHoras);
   }
   public void guardarImputacionesIaCasoPorDias(Date fechaInicio,Date fechaFin,IaImputacionesHoras iaImputacionesHoras,float horasImputadas) {
       LocalDate fIni = LocalDate.parse(fechaInicio.toString());
       LocalDate fFin = LocalDate.parse(fechaFin.toString());
       long diffDays = DAYS.between(fIni, fFin);
       for (int i = 0; i < diffDays; i++) {
               iaImputacionesHoras.setHorasImputadas(horasImputadas);
               iaImputacionesHoras.setFechaImputacion(fechaInicio);
               imputacionesHorasRepository.save(iaImputacionesHoras);
       }
   }
   public List<PmSolicitudPermiso> jusitificantePendiente() throws IntranetException{
        try {
             return solicitudesPermisosRepository.getPmSolicitudPermisoByIdEstado(ESTADO_JUSTIFICANTE_PENDIENTE);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String subidaJustificante(MultipartFile multipartFile, String usuario,Integer idSolicitud) throws IOException,IntranetException{
        PmSolicitudPermiso solicitud=solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
        Path directorio= Paths.get(ROOT_DIRECTORY + DIRECTORIO_JUSTIFIANTES + BARRA + usuario);

        if(!Files.exists(directorio)){
            Files.createDirectories(directorio);
        }
        try {
            String fechaInicio=formateDate(solicitud.getFechaInicio());
            String fechaFin=formateDate(solicitud.getFechaFin());
           fechaFin=fechaFin.replace("/","-");
            fechaInicio=fechaInicio.replace("/","-");
            String extension = multipartFile.getOriginalFilename().split("\\.")[1];
            String fileName = usuario+fechaInicio+"_"+fechaFin+"."+extension;
            File file=new File(directorio + BARRA + fileName);
            validateSpecialCharactersFilename(fileName,usuario);
            validateReservedFilenames(fileName,usuario);
            validateFilenameLength(fileName,usuario);
            validateFileExtension(fileName,usuario);
            solicitud.setJustificante(file.toString());
            solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE,null);
            solicitudesPermisosRepository.save(solicitud);
            try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
                fileOutputStream.write(multipartFile.getBytes());
            }

        }catch (Exception e){
            log.error(e);
            throw e;
        }

        return null;
    }
    public void eliminacionJustificante(String usuario,Integer idSolicitud) throws IOException,IntranetException{
        PmSolicitudPermiso solicitudPermiso=solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
       try {
           Path uploadDirectory=Paths.get(solicitudPermiso.getJustificante());
           Files.delete(uploadDirectory);
        }catch (Exception e){
            log.error(e);
            throw e;
        }
    }
    @Override
    public Resource descargaJustificante(Integer idSolicitud, String userLoggedIn) throws IntranetException{
        PmSolicitudPermiso solicitudPermiso=solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
        if((solicitudPermiso.getJustificante() == null|| solicitudPermiso.getJustificante().isEmpty())){
            throw new IntranetException(FILE_NOT_FOUND);
        }
        try {
            Path uploadDirectory=Paths.get(solicitudPermiso.getJustificante());
            if(Files.exists(uploadDirectory)){
                return new UrlResource(uploadDirectory.toUri());
            }else {
                throw  new IntranetException(FILE_NOT_FOUND);
            }
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        throw new IntranetException(e);
        }

    }
    public String formateDate(java.util.Date fecha){

        DateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
        return formatoFecha.format(fecha);

    }
    public String formateDateConHoras(java.util.Date fecha){
        DateFormat formatoFecha=new SimpleDateFormat("hh:mm dd/MM/yyy");
        return formatoFecha.format(fecha);
    }
    private void validateSpecialCharactersFilename(String justificante, String userLoggedIn) throws IntranetException {
        final String REGEX = "^[\\w-]+\\.[\\w-]+$";
        if (justificante.contains("\\")) {
            justificante = justificante.substring(justificante.lastIndexOf('\\') + 1);
        } else if (justificante.contains("/")) {
            justificante = justificante.substring(justificante.lastIndexOf('/') + 1);
        }

        final Pattern PATTERN = Pattern.compile(REGEX);
        final Matcher MATCHER = PATTERN.matcher(justificante);

        if (!MATCHER.find()) {
            log.error(LogConstants.LOG_CARACTER,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(SPECIAL_CHARACTERS);
        }
    }
    private void validateReservedFilenames(String justificante, String userLoggedIn) throws IntranetException {
        final String REGEX = "^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*$|^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*\\.+.*$";


        if (justificante.contains("\\")) {
            justificante = justificante.substring(justificante.lastIndexOf('\\') + 1);
        } else if (justificante.contains("/")) {
            justificante = justificante.substring(justificante.lastIndexOf('/') + 1);
        }

        final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher MATCHER = PATTERN.matcher(justificante);

        if (MATCHER.find()) {
            log.error(LogConstants.LOG_RESERVADO,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(RESERVED_NAMES);
        }
    }
    private void validateFilenameLength(String justificante, String userLoggedIn) throws IntranetException {


        if (justificante.contains("\\")) {
            justificante = justificante.substring(justificante.lastIndexOf('\\') + 1);
        } else if (justificante.contains("/")) {
            justificante = justificante.substring(justificante.lastIndexOf('/') + 1);
        }

        if (justificante != null && justificante.length() > 100) {
            log.error(LogConstants.LOG_CARACTER2,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
    }
    private void validateFileExtension(String justificante, String userLoggedIn) throws IntranetException {
        final String REGEX = "^.*\\s*\\.+(?:XLSX|DOCX|PDF|PNG)$";
        if (justificante.contains("\\")) {
            justificante = justificante.substring(justificante.lastIndexOf('\\') + 1);
        } else if (justificante.contains("/")) {
            justificante = justificante.substring(justificante.lastIndexOf('/') + 1);
        }

        final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher MATCHER = PATTERN.matcher(justificante);

        if (!MATCHER.find()) {
            log.error(LogConstants.LOG_EXTENSION,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_FILE_EXTENSION);
        }
    }

}
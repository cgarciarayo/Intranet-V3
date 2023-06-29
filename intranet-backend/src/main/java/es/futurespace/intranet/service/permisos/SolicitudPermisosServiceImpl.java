package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.dto.ia.ImputacionActividadDTO;
import es.futurespace.intranet.dto.ia.ImputacionDTO;
import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.permisos.PermisosRepository;
import es.futurespace.intranet.repository.permisos.SolicitudesPermisosRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.ia.IaPeriodoImputacionesService;
import es.futurespace.intranet.service.ia.ImputacionesActividadService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.SOLICITUD_NOT_FOUND;

@Service
@Log4j2
public class SolicitudPermisosServiceImpl implements SolicitudPermisosService{

    private static final Integer ESTADO_PENDIENTE_MANAGER = 1;
    private static final Integer ESTADO_RECHAZADA_MANAGER = 2;
    private static final Integer ESTADO_PENDIENTE_RRHH = 3;
    private static final Integer ESTADO_RECHAZADA_RRHH = 4;
    private static final Integer ESTADO_JUSTIFICANTE_PENDIENTE = 5;
    private static final Integer ESTADO_APROBADA = 6;
    private static final Integer ESTADO_CANCELADA=7;


    private static final String ROOTDIRECTORY ="C:\\Users\\fgarcia\\Escritorio\\a";

    private static final String urlOfertaNew="prueba";
    private final SolicitudesPermisosRepository solicitudesPermisosRepository;
    private final PermisosRepository permisosRepository;
    private final EmailService emailService;
    private final EmpleadosRepository empleadosRepository;
    private final ImputacionesActividadService imputacionesActividadService;
    @Autowired
    public SolicitudPermisosServiceImpl(SolicitudesPermisosRepository solicitudesPermisosRepository,
                                        EmailService emailService,EmpleadosRepository empleadosRepository,
                                        PermisosRepository permisosRepository,ImputacionesActividadService imputacionesActividadService){
        this.solicitudesPermisosRepository=solicitudesPermisosRepository;
        this.emailService=emailService;
        this.empleadosRepository=empleadosRepository;
        this.permisosRepository=permisosRepository;
        this.imputacionesActividadService=imputacionesActividadService;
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
        //Mirar si hay que comprobar algo
        PmSolicitudPermiso solicitudPermiso = new PmSolicitudPermiso();
        solicitudPermiso.setIdCiaEmpleado(solicitud.getIdCiaEmpleado());
        solicitudPermiso.setIdTipoPermiso(solicitud.getIdTipoPermiso());
        solicitudPermiso.setFechaSolicitud(solicitud.getFechaSolicitud());
        solicitudPermiso.setFechaInicio(solicitud.getFechaInicio());
        solicitudPermiso.setFechaFin(solicitud.getFechaFin());
        solicitudPermiso.setIdEstado(ESTADO_PENDIENTE_MANAGER);
        solicitudesPermisosRepository.save(solicitudPermiso);
        //Envío mail
        Optional<EmEmpleados> empleadoSolicitante = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado());
        CtTipoPermiso permiso = permisosRepository.getCtTipoPermisoByIdTipoPermiso(solicitudPermiso.getIdTipoPermiso());


        EmEmpleados to = null;
        if (empleadoSolicitante.isPresent()) {
            to = empleadoSolicitante.get();
        }
        EmEmpleados cc = null;
        if (empleadoSolicitante.isPresent()) {
            cc = empleadoSolicitante.get().getManager();
        }
        String tipoPermiso = permiso.getNombre();
        EmEmpleados empleado = to;
        String periodo = solicitud.getFechaInicio() + "-" + solicitud.getFechaFin();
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
            for (PmSolicitudPermiso permisos : permisosList) {
                Boolean justificado=StringUtils.hasText(permisos.getJustificante());
                Boolean justificantePendiente=ESTADO_JUSTIFICANTE_PENDIENTE.equals(permisos.getIdEstado());
                Boolean cancelado=ESTADO_CANCELADA.equals(permisos.getIdEstado());
                SolicitudPermisosDTO solicitud;
                solicitud = new SolicitudPermisosDTO(permisos,justificado,justificantePendiente,cancelado,permisos.getMotivo());
                permisosAdmin.add(solicitud);
            }
            return permisosAdmin;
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
            throw new IntranetException(SOLICITUD_NOT_FOUND);
        }
            String tipoPermiso=solicitudPermiso.getPermiso().getNombre();
            String periodo=solicitudPermiso.getFechaInicio()+" - "+solicitudPermiso.getFechaFin();
            if(isValidada){
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_PENDIENTE_RRHH,null);
                //Mandar correo??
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
    public void checkRespondeValidationPermisoRRHH(Integer idSolicitud,Boolean isValidada,String motivo) throws IntranetException{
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
                if(ESTADO_JUSTIFICANTE_PENDIENTE.equals(estadoSolicitud)) {
                    solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_APROBADA,null);
                    //mail
                    //idCiaEmpleado, fechaInicio,fechaFin,idEstado,List<ImputacionDTO>
                    //ImputacionDTO: idProyecto, idTipoActividad,idEstado,idImputacionProyecto,List<Float> horas
                    //Guardar en la IA
                   // imputacionesActividadService.saveIA()
                }else {
                    solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_JUSTIFICANTE_PENDIENTE,motivo);
                    //Mandar correo al empleado y cc al manager

                }
                //mail a PLS
            }else {
                //Motivo del rechazo
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud,ESTADO_RECHAZADA_RRHH,motivo);
                EmEmpleados to=solicitudPermiso.getEmpleado();
                EmEmpleados cc=to.getManager();
                String tipoPermiso=solicitudPermiso.getPermiso().getNombre();
                String periodo=solicitudPermiso.getFechaInicio()+" - "+solicitudPermiso.getFechaFin();
                notificacionRechazoPermiso(to,cc, to,periodo,tipoPermiso,motivo);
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
                if(ESTADO_PENDIENTE_MANAGER.equals(permisos.getIdEstado())||ESTADO_PENDIENTE_RRHH.equals(permisos.getIdEstado())){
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
                //Mandar mails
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
            List<PmSolicitudPermiso> solicitesDePermiso;
            if(ESTADO_PENDIENTE_MANAGER.equals(idEstado)){
                solicitesDePermiso=solicitudesPermisosRepository.getPermisosPendientesDeValidarPorManagerByIdCiaManager(SecurityUtils.getCurrentUserUidCia());
            }else {
                solicitesDePermiso= solicitudesPermisosRepository.getPmSolicitudPermisoByIdEstado(idEstado);
            }
            List<SolicitudPermisosDTO> solicitudPermisosDTOS =new ArrayList<>();
            for (PmSolicitudPermiso solitudes : solicitesDePermiso) {
                SolicitudPermisosDTO solicitud;
                solicitud = new SolicitudPermisosDTO(solitudes);
                solicitudPermisosDTOS.add(solicitud);
            }
            return solicitudPermisosDTOS;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }
    public List<SolicitudPermisosDTO> getSolicitudByNombreAndByYear(Integer idCiaEmpleado,Integer year) throws IntranetException{

        try {
          List<PmSolicitudPermiso> permisosEmpleado=solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleadoAndYear(idCiaEmpleado,year);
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
    public void notificacionCancelacionPermiso(EmEmpleados to,EmEmpleados cc,EmEmpleados empleado,String periodo, String tipoPermiso,String motivo) throws IntranetException{
        try {
            emailService.rechazoSolicitudPermiso(SecurityUtils.getCurrentUserLogin(),to,cc,empleado,periodo,tipoPermiso, motivo);
        }catch (MessagingException e){
            throw new RuntimeException(e);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }
    /*
    public ImputacionActividadDTO imputacionesSolicitudesAprobadas(SolicitudPermisosDTO solicitud){
        //ImputacionDTO: idProyecto, idTipoActividad,idEstado,idImputacionProyecto,List<Float> horas
        //idProyecto=0
        //idTipoActividad=hay que buscar en CT_tipos_actividad
        List<ImputacionDTO> listaImputaciones=new ArrayList<>();
        //Obtener los días que hay entre fechaIncio y fechaFin
       LocalDate fechaInicio=((Date) solicitud.getFechaInicio()).toLocalDate();
       LocalDate fechaFin=((Date) solicitud.getFechaFin()).toLocalDate();
       List<LocalDate> fechasIntermedias=new ArrayList<>();
       //Cálculo de la cantidad de días entra la fecha de inicio y la fecha de fin
       long cantidadDias= ChronoUnit.DAYS.between(fechaInicio,fechaFin);
       for(int i=0;i<cantidadDias;i++){
           LocalDate fechaIntermedia=fechaInicio.plusDays(i);
           fechasIntermedias.add(fechaIntermedia);
       }
        for(int j=0;j<fechasIntermedias.size();j++){
            ImputacionDTO imputacion=new ImputacionDTO(0,solicitud.getPermiso().getIdActividad(),3,)
        }

        //idEstado=1 ->pendiente
        //idEstado=3->validada
        return new ImputacionActividadDTO(solicitud.getIdCiaEmpleado(),
                sqlDateInicio,sqlDateFin,3,lista);

    }
*/
   public List<PmSolicitudPermiso> jusitificantePendiente() throws IntranetException{
        try {
             return solicitudesPermisosRepository.getPmSolicitudPermisoByIdEstado(ESTADO_JUSTIFICANTE_PENDIENTE);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    public String subidaJustificante(MultipartFile multipartFile) throws IOException {

        File path = new File(ROOTDIRECTORY);

        if (!path.exists()) {
            log.info(LogConstants.LOG_DIRECTORIO);
            String nuevo = urlOfertaNew.replaceAll(multipartFile.getOriginalFilename(), "");
            File path2 = new File(nuevo);

            log.info("PATH: " + path);
            log.info("PATH2: " + path2);

            path2.mkdirs();
        }

        path.createNewFile();

        // Se escribe en ese directorio el contenido del fichero enviado.
        try (FileOutputStream output = new FileOutputStream(path)) {
            output.write(multipartFile.getBytes());
        }
        return multipartFile.getOriginalFilename();
    }
}
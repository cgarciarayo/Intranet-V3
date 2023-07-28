package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Service
@EnableScheduling
@Log4j2
public class PermisosCron {

    private final SolicitudPermisosService solicitudPermisosService;
    private final EmailService emailService;

    @Autowired
    public  PermisosCron(SolicitudPermisosService solicitudPermisosService,EmailService emailService){
        this.solicitudPermisosService=solicitudPermisosService;
        this.emailService=emailService;
    }
    @Scheduled(cron = "${permisos.recordatorio.justificante}")
    public void recordatorioJusiticante(){
        try {
            System.out.println("manda correo");
            List<PmSolicitudPermiso> solicitudesJustPendiente= solicitudPermisosService.getJusitificantePendiente();

            for(PmSolicitudPermiso solicitud: solicitudesJustPendiente){
                EmEmpleados destinatario=solicitud.getEmpleado();
                EmEmpleados manager=solicitud.getEmpleado().getManager().toEmEmpleado();
                String fechaSolicitud=formateDate(solicitud.getFechaSolicitud());
                String periodo=formateDate(solicitud.getFechaInicio()) + " - "+formateDate(solicitud.getFechaFin());
                String tipoPermiso=solicitud.getPermiso().getNombre();
                emailService.justificantePendiente(Constants.USER_LOGGED,destinatario,manager,fechaSolicitud,periodo,tipoPermiso);

            }
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE,PermisosCron.class.getSimpleName(),
                    e.getClass().getSimpleName(),e.getMessage());
        }
    }
    public String formateDate(Date fecha){

        DateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
       return formatoFecha.format(fecha);

    }

}



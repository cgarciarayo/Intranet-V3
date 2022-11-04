package es.futurespace.intranet.service.ia;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.proyectos.ProyectosCron;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

@Service
@EnableScheduling
public class IasCron {

    private static final Logger log = FsLogManager.getLogger(ProyectosCron.class);

    private static final String USER_LOGGED = "FUTURE SPACE";
    private static final String CRON_INICIO_PERIODO_VALIDACION = "Aviso inicio periodo de validación";
    private static final Integer USER_UIDCIA = 0;

    private final EmpleadosRepository empleadosRepository;

    private final EmailService emailService;

    public IasCron(EmpleadosRepository empleadosRepository, EmailService emailService) {
        this.empleadosRepository = empleadosRepository;
        this.emailService = emailService;
    }

    /**
     * Manda correo de aviso a los mánagers de que ya ha empezado el periodo de validación.
     */
    @Scheduled(cron = "${ias.inicio.periodoValidacion}")
    private void setMessageToManagersOfFirstDayValidation() {
        log.info("[{}] CRON - setMessageToManagersOfFirstDayValidation", USER_LOGGED);

        List<EmEmpleados> managers = empleadosRepository.findAllActiveManagers();

        Date date = new Date(System.currentTimeMillis());
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int i = c.get(Calendar.DAY_OF_WEEK) - c.getFirstDayOfWeek();
        c.add(Calendar.DATE, -i - 7);
        java.util.Date start = c.getTime();
        c.add(Calendar.DATE, 6);
        java.util.Date end = c.getTime();

        //Formateo de fechas
        SimpleDateFormat sm = new SimpleDateFormat("dd-MM-yyyy");
        String startDate = sm.format(start);
        String endDate = sm.format(end);

        managers.forEach(item -> {
            try {
                emailService.emailInicioPeriodoValidacionManager(CRON_INICIO_PERIODO_VALIDACION, item, startDate, endDate);
            } catch (MessagingException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * TODO
     * Manda correo de aviso a los mánagers de que ya ha terminado el periodo de validación.
     */
    @Scheduled(cron = "${ias.final.periodoValidacion}")
    private void setMessageToManagersOfLastDayValidation() {
        log.info("[{}] CRON - setMessageToManagersOfFirstDayValidation", USER_LOGGED);

        List<EmEmpleados> managers = empleadosRepository.findAllActiveManagers();

        Date date = new Date(System.currentTimeMillis());
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int i = c.get(Calendar.DAY_OF_WEEK) - c.getFirstDayOfWeek();
        c.add(Calendar.DATE, -i - 7);
        java.util.Date start = c.getTime();
        c.add(Calendar.DATE, 6);
        java.util.Date end = c.getTime();

        //Formateo de fechas
        SimpleDateFormat sm = new SimpleDateFormat("dd-MM-yyyy");
        String startDate = sm.format(start);
        String endDate = sm.format(end);

        managers.forEach(item -> {
            try {
                emailService.emailFinalPeriodoValidacionManager(CRON_INICIO_PERIODO_VALIDACION, item, startDate, endDate);
            } catch (MessagingException e) {
                throw new RuntimeException(e);
            }
        });

    }

    /**
     * Manda correo de aviso a los RT de que ya ha empezado el periodo de validación.
     */
    @Scheduled(cron = "${ias.inicio.periodoValidacion}")
    private void setMessageRTsOfFirstDayValidation() {
        log.info("[{}] CRON - setMessageToManagersOfFirstDayValidation", USER_LOGGED);

        //Obtengo los rt's de los proyectos activos
        List<EmEmpleados> responsablesTecnicos = empleadosRepository.getAllRcsFromActiveProjects();

        Date date = new Date(System.currentTimeMillis());
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int i = c.get(Calendar.DAY_OF_WEEK) - c.getFirstDayOfWeek();
        c.add(Calendar.DATE, -i - 7);
        java.util.Date start = c.getTime();
        c.add(Calendar.DATE, 6);
        java.util.Date end = c.getTime();

        //Formateo de fechas
        SimpleDateFormat sm = new SimpleDateFormat("dd-MM-yyyy");
        String startDate = sm.format(start);
        String endDate = sm.format(end);

        responsablesTecnicos.forEach(item -> {
            try {
                emailService.emailInicioPeriodoValidacionRT(CRON_INICIO_PERIODO_VALIDACION, item, startDate, endDate);
            } catch (MessagingException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Manda correo de aviso a los RT de que ya ha terminado el periodo de validación.
     */
    @Scheduled(cron = "${ias.final.periodoValidacion}")
    private void setMessageToRTOfLastDayValidation() {
        log.info("[{}] CRON - setMessageToManagersOfFirstDayValidation", USER_LOGGED);

        List<EmEmpleados> managers = empleadosRepository.findAllActiveManagers();

        Date date = new Date(System.currentTimeMillis());
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int i = c.get(Calendar.DAY_OF_WEEK) - c.getFirstDayOfWeek();
        c.add(Calendar.DATE, -i - 7);
        java.util.Date start = c.getTime();
        c.add(Calendar.DATE, 6);
        java.util.Date end = c.getTime();

        //Formateo de fechas
        SimpleDateFormat sm = new SimpleDateFormat("dd-MM-yyyy");
        String startDate = sm.format(start);
        String endDate = sm.format(end);

        managers.forEach(item -> {
            try {
                emailService.emailFinalPeriodoValidacionRT(CRON_INICIO_PERIODO_VALIDACION, item, startDate, endDate);
            } catch (MessagingException e) {
                throw new RuntimeException(e);
            }
        });

    }

}

package es.futurespace.intranet.service.ia;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.IasConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Calendar;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;

@Service
@EnableScheduling
@Log4j2
public class IasCron {

    private final EmpleadosRepository empleadosRepository;

    private final EmailService emailService;
    private final ImputacionesActividadService imputacionesActividadService;

    private static final String DD_MM_YYY_PATTERN = "dd-MM-yyyy";

    @Value("${ias.final.mes.revisionImputaciones.overrideDate:}")
    private String overrideDate;

    public IasCron(EmpleadosRepository empleadosRepository, EmailService emailService, ImputacionesActividadService imputacionesActividadService) {
        this.empleadosRepository = empleadosRepository;
        this.emailService = emailService;
        this.imputacionesActividadService = imputacionesActividadService;
    }

    /**
     * Manda correo de aviso a los mánagers de que ya ha empezado el periodo de validación.
     */
    @Scheduled(cron = "${ias.inicio.periodoValidacion}")
    private void setMessageToManagersOfFirstDayValidation() {
        log.info(LogConstants.LOG_SET_MESSAGE, Constants.USER_LOGGED);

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
        SimpleDateFormat sm = new SimpleDateFormat(DD_MM_YYY_PATTERN);
        String startDate = sm.format(start);
        String endDate = sm.format(end);

        managers.forEach(item -> {
            try {
                emailService.emailInicioPeriodoValidacionManager(IasConstants.CRON_INICIO_PERIODO_VALIDACION, item, startDate, endDate);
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
        log.info(LogConstants.LOG_SET_MESSAGE, Constants.USER_LOGGED);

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
        SimpleDateFormat sm = new SimpleDateFormat(DD_MM_YYY_PATTERN);
        String startDate = sm.format(start);
        String endDate = sm.format(end);

        managers.forEach(item -> {
            try {
                emailService.emailFinalPeriodoValidacionManager(IasConstants.CRON_FINAL_PERIODO_VALIDACION, item, startDate, endDate);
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
        log.info("[{}] CRON - setMessageToManagersOfFirstDayValidation", Constants.USER_LOGGED);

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
        SimpleDateFormat sm = new SimpleDateFormat(DD_MM_YYY_PATTERN);
        String startDate = sm.format(start);
        String endDate = sm.format(end);

        responsablesTecnicos.forEach(item -> {
            try {
                emailService.emailInicioPeriodoValidacionRT(IasConstants.CRON_INICIO_PERIODO_VALIDACION, item, startDate, endDate);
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
        log.info(LogConstants.LOG_SET_MESSAGE, Constants.USER_LOGGED);

        List<EmEmpleados> RTs = empleadosRepository.getAllRTsFromActiveProjects();

        Date date = new Date(System.currentTimeMillis());
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int i = c.get(Calendar.DAY_OF_WEEK) - c.getFirstDayOfWeek();
        c.add(Calendar.DATE, -i - 7);
        java.util.Date start = c.getTime();
        c.add(Calendar.DATE, 6);
        java.util.Date end = c.getTime();

        //Formateo de fechas
        SimpleDateFormat sm = new SimpleDateFormat(DD_MM_YYY_PATTERN);
        String startDate = sm.format(start);
        String endDate = sm.format(end);

        RTs.forEach(item -> {
            try {
                emailService.emailFinalPeriodoValidacionRT(IasConstants.CRON_FINAL_PERIODO_VALIDACION, item, startDate, endDate);
            } catch (MessagingException e) {
                throw new RuntimeException(e);
            }
        });

    }

    /**
     * Manda correo de aviso a los empleados de que ha comenzado el periodo de imputación de IAs
     */
    @Scheduled(cron = "${ias.inicio.periodoImputacion}")
    private void setMessageToAllEmployees() {
        log.info(LogConstants.LOG_SET_MESSAGE, Constants.USER_LOGGED);
        List<EmEmpleados> empleados = empleadosRepository.getAllActiveEmployees();
        empleados.forEach(item -> {
            try {
                emailService.cronRecordatorioRellenarIA(IasConstants.CRON_AVISO_IMPUTACION, item);
            } catch (MessagingException e) {
                throw new RuntimeException(e);
            }
        });

    }

    @Scheduled(cron = "${ias.final.mes.revisionImputaciones}")
    public void sendReminderMissingIAsPreviousMonth() {

        log.info("[CRON FINAL MES] INICIO sendReminderMissingIAsPreviousMonth");

        ZoneId zone = ZoneId.of("Europe/Madrid");

        LocalDate today;
        //Para pruebas. En application-dev.properties incluir un overrideDate con formato "yyyy-mm-dd" para simular el último día de mes
        if (overrideDate != null && !overrideDate.isBlank()) {
            today = LocalDate.parse(overrideDate);
            log.warn("[CRON FINAL MES] MODO TEST -> overrideDate aplicado: {}", today);
        } else { //Para funcionamiento normal
            today = LocalDate.now(zone);
        }

        log.info("[CRON FINAL MES] Fecha actual ({}): {}", zone, today);

        // Comprobación último día de mes
        LocalDate lastDayOfMonth = today.with(TemporalAdjusters.lastDayOfMonth());
        log.info("[CRON FINAL MES] Último día del mes calculado: {}", lastDayOfMonth);

        if (!today.equals(lastDayOfMonth)) {
            log.info("[CRON FINAL MES] No es último día del mes. El proceso no se ejecuta.");
            return;
        }

        log.info("[CRON FINAL MES] Es último día del mes. Se inicia revisión de imputaciones.");

        // Empleados activos
        List<EmEmpleados> empleados = empleadosRepository.getAllActiveEmployees();
        log.info("[CRON FINAL MES] Número de empleados activos encontrados: {}", empleados.size());

        // Rango: mes actual completo
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        java.sql.Date start = java.sql.Date.valueOf(firstDayOfMonth);
        java.sql.Date end   = java.sql.Date.valueOf(today);

        log.info("[CRON FINAL MES] Rango revisión -> Inicio: {} | Fin: {}", start, end);

        try {
            imputacionesActividadService.checkAndNotifyMissingIAs(empleados, start, end);
            log.info("[CRON FINAL MES] Llamada a checkAndNotifyMissingIAs realizada correctamente.");
        } catch (Exception e) {
            log.error("[CRON FINAL MES] ERROR ejecutando checkAndNotifyMissingIAs", e);
        }

        log.info("[CRON FINAL MES] FIN sendReminderMissingIAsPreviousMonth");
    }

}

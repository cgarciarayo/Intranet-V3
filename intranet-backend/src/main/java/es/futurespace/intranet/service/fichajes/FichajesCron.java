package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.entity.fichajes.AcMantenimientoFichajes;
import es.futurespace.intranet.entity.fichajes.AcTipoFichaje;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.repository.fichajes.AcMantenimientoFichajesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.constants.FichajesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ProcedenciaEnum;
import es.futurespace.intranet.utils.enums.TipoFichajesEnum;
import es.futurespace.intranet.utils.enums.ValoresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;

import javax.mail.MessagingException;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static es.futurespace.intranet.utils.constants.Constants.*;
import static es.futurespace.intranet.utils.constants.FichajesConstants.*;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Controller
@Log4j2
public class FichajesCron {

    private final AcFichajesRepository acFichajesRepository;

    private final AcHorasTotalesRepository acHorasTotalesRepository;

    private final AcMantenimientoFichajesRepository acMantenimientoFichajesRepository;

    private final EmpleadosRepository empleadosRepository;

    private final GestionTarjetasService gestionTarjetasService;

    private final Environment env;

    private final ValoresRepository valoresRepository;

    private final EmailService emailService;

    private final ProyectoRepository proyectoRepository;


    @Autowired
    public FichajesCron(AcHorasTotalesRepository acHorasTotalesRepository,
                        AcFichajesRepository acFichajesRepository,
                        EmpleadosRepository empleadosRepository,
                        GestionTarjetasService gestionTarjetasService,
                        Environment env,
                        ValoresRepository valoresRepository,
                        AcMantenimientoFichajesRepository acMantenimientoFichajesRepository,
                        EmailService emailService,
                        ProyectoRepository proyectoRepository) {
        this.acFichajesRepository = acFichajesRepository;
        this.acHorasTotalesRepository = acHorasTotalesRepository;
        this.empleadosRepository = empleadosRepository;
        this.gestionTarjetasService = gestionTarjetasService;
        this.env = env;
        this.valoresRepository = valoresRepository;
        this.acMantenimientoFichajesRepository = acMantenimientoFichajesRepository;
        this.emailService = emailService;
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Métod0 que calcula las horas totales de los empleados que han fichado desde la última vez que se ejecutó este
     * mismo métod0
     */
    @Scheduled(cron = "${fichajeCalculoHorasTotal}")
    public void fichajesCalculoHorasTotal() {
        log.info(LogConstants.LOG_HORAS_TOTAL, FichajesCron.class.getSimpleName());

        // Establezco la fecha de ejecución del CRON y la convierto a Date
        LocalDateTime ldtHoy = LocalDate.now().atStartOfDay();

        // Obtengo la fecha del último registro de cálculo de horas
        AcMantenimientoFichajes mantenimientoFichajes = acMantenimientoFichajesRepository.obtenerMantenimientoFichaje(MANTENIMIENTO_FICHAJES_CALCULO_HORAS_TOTALES);
        Date dateUltimoRegistro = mantenimientoFichajes.getFechaRegistro();

        // Convierto a LocalDateTime la fecha del último registro para poder incrementar en días su valor
        LocalDateTime ldFechaPuntero = dateUltimoRegistro.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

        while (ldFechaPuntero.isBefore(ldtHoy)) {

            // Obtengo la lista de todos los empleados
            List<EmEmpleados> listaEmpleados = empleadosRepository.getAllActiveEmployeesOnDateRangeLimited(java.sql.Date.
                    valueOf(ldFechaPuntero.toLocalDate()), java.sql.Date.valueOf(ldFechaPuntero.plusDays(1).toLocalDate()));

            // Paso las fechas del último registro y del día siguiente
            saveEmpleadosXDia(ldFechaPuntero, listaEmpleados);

            // Incremento el día del último registro y del día posterior al último registro
            ldFechaPuntero = ldFechaPuntero.plusDays(1);

            // actualizar la fecha de ldPuntero con la fecha de hoy a las 00:00 que es hasta donde se han calculado las horas totales
            Date fechaMantenimiento = java.util.Date.from(ldFechaPuntero.atZone(ZoneId.systemDefault()).toInstant());
            acMantenimientoFichajesRepository.actualizarMantenimientoFichaje(fechaMantenimiento, MANTENIMIENTO_FICHAJES_CALCULO_HORAS_TOTALES);
        }
    }

    /**
     * Métod0 que guarda para cada empleado de la listaIdsCia el cálculo de horas totales correspondiente a la
     * fechaPuntero
     *
     * @param fechaPuntero   Fecha de fichajes
     * @param listaEmpleados lista de empleados que ficharon el dia fechaPuntero
     */
    private void saveEmpleadosXDia(LocalDateTime fechaPuntero, List<EmEmpleados> listaEmpleados) {

        for (EmEmpleados empleado : listaEmpleados) {
            List<AcFichajes> listaFichajes = acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(
                    java.util.Date.from(fechaPuntero.atZone(ZoneId.systemDefault()).toInstant())
                    , java.util.Date.from(fechaPuntero.plusDays(1).atZone(ZoneId.systemDefault()).toInstant())
                    , empleado.getIdCiaEmpleado());

            AcFichajesHorasTotales horasTotales = new AcFichajesHorasTotales();
            horasTotales.setFechaJornada(java.util.Date.from(fechaPuntero.plusHours(3).atZone(ZoneId.systemDefault()).toInstant()));
            horasTotales.setIdCiaEmpleado(empleado.getIdCiaEmpleado());

            if (listaFichajes.isEmpty()) {
                if (ultimoFichajeDiaAnterior(fechaPuntero, empleado.getIdCiaEmpleado()).getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)) {
                    horasTotales.setEstado(ESTADO_VALIDACION);
                    horasTotales.setTiempoTotal(86399); // 23:59:59
                } else {
                    horasTotales.setEstado(ESTADO_VALIDACION2);
                    horasTotales.setTiempoTotal(0); // 23:59:59
                }
            } else {
                acHorasTotalesRepository.delete(horasTotales);
                Pair<String, Integer> estadoHoras = calculoTiempoTrabajado(listaFichajes);
                horasTotales.setEstado(estadoHoras.getFirst());
                horasTotales.setTiempoTotal(estadoHoras.getSecond());
            }

            acHorasTotalesRepository.save(horasTotales);
        }
    }

    /**
     * Métod0 que realiza el cálculo de horas trabajadas a partir de una lista con los fichajes realizados por un
     * empleado en un día
     *
     * @param listaFichajesEmpleado lista de objetos tipo AcFichajes con los fichajes realizados por un empleado en un día
     * @return nùmero de horas totales trabajadas
     */
    private Pair<String, Integer> calculoTiempoTrabajado(List<AcFichajes> listaFichajesEmpleado) {
        Pair<String, Integer> result;
        Integer tipoFichaje = ESTADO_PRIMERO;
        String estado = "";
        Integer procedenciaFichaje = ESTADO_PRIMERO;
        long inicioJornada = 0;
        long finJornada = 0;
        long tiempoTrabajado = 0;

        for (AcFichajes fichaje : listaFichajesEmpleado) {

            if (fichaje.getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)) {
                inicioJornada = fichaje.getHoraFichaje().getTime();
                tipoFichaje = ESTADO_CONECTADO;
                procedenciaFichaje = fichaje.getAcTipoProcedencia().getIdProcedencia();
            } else {
                if (inicioJornada == 0) {
                    inicioJornada = java.util.Date.from(fichaje.getHoraFichaje().toInstant().atZone(ZoneId.systemDefault()).
                            toLocalDate().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()).getTime();
                    finJornada = fichaje.getHoraFichaje().getTime();
                    tiempoTrabajado += (finJornada - inicioJornada);
                    tipoFichaje = ESTADO_DESCONECTADO;
                    procedenciaFichaje = fichaje.getAcTipoProcedencia().getIdProcedencia();
                } else {
                    if (fichaje.getAcTipoProcedencia().getIdProcedencia().equals(procedenciaFichaje)) {
                        if (fichaje.getAcTipoFichaje().getTipoFichaje().equals(tipoFichaje)) {
                            tiempoTrabajado += fichaje.getHoraFichaje().getTime() - finJornada;
                            finJornada = fichaje.getHoraFichaje().getTime();
                        } else {
                            finJornada = fichaje.getHoraFichaje().getTime();
                            tiempoTrabajado += (finJornada - inicioJornada);
                            tipoFichaje = ESTADO_DESCONECTADO;
                        }

                    } else {
                        estado = ESTADO_VALIDACION3;
                    }
                }
            }
        }
        if (estado.equals("")) {
            estado = ESTADO_VALIDACION2;
        }
        // si el al finalizar, el estado se mantiene en conectado quiere decir que el empleado ha finalizado su jornada
        // conectado por lo que se debe contar el tiempo desde que se conectó hasta que acaba el día a las 00:00:00 del
        // día siguiente
        if (tipoFichaje.equals(ESTADO_CONECTADO)) {
            long fin = java.util.Date.from(new Date(inicioJornada).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                    .plusDays(1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()).getTime();
            tiempoTrabajado += (fin - inicioJornada);
        }

        result = Pair.of(estado, (int) tiempoTrabajado / 1000);
        return result;
    }

    private AcFichajes ultimoFichajeDiaAnterior(LocalDateTime fechaPuntero, Integer idCiaEmpleado) {
        AcFichajes result;
        List<AcFichajes> fichajesList;
        int contadorDias = 0;
        do {
            fechaPuntero = fechaPuntero.minusDays(1);
            fichajesList = acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(
                    java.util.Date.from(fechaPuntero.atZone(ZoneId.systemDefault()).toInstant())
                    , java.util.Date.from(fechaPuntero.plusDays(1).atZone(ZoneId.systemDefault()).toInstant())
                    , idCiaEmpleado);
            contadorDias++;
        } while (fichajesList.isEmpty() && contadorDias < 3);

        if (contadorDias >= 3) {
            AcTipoFichaje acTipoFichaje = new AcTipoFichaje();
            acTipoFichaje.setTipoFichaje(ESTADO_DESCONECTADO);

            result = new AcFichajes();
            result.setIdFichaje(-1);
            result.setIdCiaEmpleado(idCiaEmpleado);
            result.setAcTipoFichaje(acTipoFichaje);
        } else {
            result = fichajesList.get(fichajesList.size() - 1);
        }

        return result;
    }

    //////////////////////////////////////Crons gestion de tarjetas////////////////////////////////////////////////////

    /**
     * Cron para eliminar las tarjetas temporales que han caducado (Tomando como referencia el CURRENT_TIMESTAMP).
     * Si la tarjeta temporal es de un empleado que sigue dado de alta y tiene una tarjeta permanente asignada, se
     * sustituye la tarjeta temporal por su tarjeta permanente
     */
    @Scheduled(cron = "${fichajes.gestionTarjetas.eliminarTarjetasTemporales}")
    public void deleteExpiredTemporalCards() {
        log.info(LogConstants.LOG_CRON_DELETE, USER_LOGGED);
        try {
            gestionTarjetasService.deleteExpiredTemporalCards(USER_LOGGED, USER_UIDCIA);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    /**
     * Cron para eliminar de las rasp las tarjetas de los empleados que han sido dados de baja
     */
    @Scheduled(cron = "${fichajes.gestionTarjetas.eliminarTarjetasEmpleadosBaja}")
    public void deleteDischargedEmployeeCards() {
        log.info(LogConstants.LOG_CRON_DELETE2,USER_LOGGED);
        try {
            gestionTarjetasService.deleteDischargedEmployeeCards(USER_LOGGED, USER_UIDCIA);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    /**
     * Cron para comprobar que las tarjetas registradas en la tabla AC_TARJETAS tienen el mismo código que las tarjetas
     * almacenadas en las raspberrys
     */
    @Scheduled(cron = "${fichajes.gestionTarjetas.comprobacionTarjetasCoincidenV3yRasp}")
    public void checkRegisteredCards() {
        log.info(LogConstants.LOG_CRON_CHECK,USER_LOGGED);
        try {
            gestionTarjetasService.checkRegisteredCards(USER_LOGGED, USER_UIDCIA);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    ////////////////////////////////////////Crons gestion de fichajes///////////////////////////////////////////////////
    @Scheduled(cron = "${fichajes.volcadoDeFichajes}")
    public void getAccessLogsFromRaspberries() {
        log.info(LogConstants.LOG_CRON_ACCESS,USER_LOGGED);
        try {
            gestionTarjetasService.getSignsFromRaspberriesAndSaveInDataBase(USER_UIDCIA, USER_LOGGED);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    @Scheduled(cron = "${fichajes.comprobacionTiempoConexion}")
    public void checkConnectionTimeOfEmployees() {
         log.info(LogConstants.LOG_CRON_CHECK_LOG,USER_LOGGED);

        List<EmEmpleados> listEmpleadosActivos = empleadosRepository.getAllActiveEmployees();
        AcFichajes lastFichajeOficina = null;
        AcFichajes lastFichajeOnline = null;
        Page<AcFichajes> firstFichajeOnlinePeriod;
        Date currentTimestamp = acFichajesRepository.obtenerFechaActualServidor();

        try {
            Pageable primerElemento = PageRequest.of(0, 1);
            for (EmEmpleados empleado : listEmpleadosActivos) {
                List <AcFichajes> lastFichajesOficina;
                List <AcFichajes> lastFichajesOnline;
                lastFichajesOficina = acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                        empleado.getIdCiaEmpleado(), empleado.getIdOficina(), primerElemento);
                if (!lastFichajesOficina.isEmpty()){
                    lastFichajeOficina = lastFichajesOficina.get(0);
                }

                lastFichajesOnline = acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                        empleado.getIdCiaEmpleado(), ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia(), primerElemento);
                if(!lastFichajesOnline.isEmpty()){
                    lastFichajeOnline = lastFichajesOnline.get(0);
                }

                //Si existe un fichaje en la oficina se envía a la función que comprueba el fichaje
                if (lastFichajeOficina != null && (lastFichajeOficina.getAcTipoFichaje().getTipoFichaje() ==
                        TipoFichajesEnum.CONEXION.getIdTipoFichaje())) {
                    this.checkConnectionTime(lastFichajeOficina, empleado);
                }

                //Si existe un fichaje online se envía a la función que comprueba el fichaje
                if ((lastFichajeOnline != null) &&
                        (lastFichajeOnline.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje() ||
                                lastFichajeOnline.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.PAUSA.getIdTipoFichaje())) {
                    firstFichajeOnlinePeriod = acFichajesRepository.obtenerPrimerFichajeDePeriodo(PageRequest.of(0, 1),empleado.getIdCiaEmpleado(),
                            ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia());
                    if (firstFichajeOnlinePeriod.getTotalElements()>0 && firstFichajeOnlinePeriod.getContent().get(0) != null) {
                        this.checkConnectionTime(firstFichajeOnlinePeriod.getContent().get(0), empleado);
                    } else {
                        this.checkConnectionTime(lastFichajeOnline, empleado);
                    }
                }
            }
            acMantenimientoFichajesRepository.actualizarMantenimientoFichaje(currentTimestamp, MANTENIMIENTO_FICHAJES_ULTIMA_COMPROBACION_FICHAJES);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(),
                    e.getMessage());
        }

        log.info(LogConstants.LOG_CRON_FINISH,USER_LOGGED);
    }

    public int checkConnectionTime(@NotNull AcFichajes fichaje, @NotNull EmEmpleados empleado) throws MessagingException {
        ZoneId currentZoneId = ZoneId.of(Objects.requireNonNull(env.getProperty("spring.server.timezone")));

        Date currentTimestamp = new Date();
        Date lastCheckTimestamp = acMantenimientoFichajesRepository.obtenerMantenimientoFichaje(MANTENIMIENTO_FICHAJES_ULTIMA_COMPROBACION_FICHAJES).getFechaRegistro();
        ZonedDateTime currentDateTime = ZonedDateTime.ofInstant(currentTimestamp.toInstant(), currentZoneId);
        ZonedDateTime lastFichajeDateTime;
        AcFichajes cutOfSign;
        AcTipoFichaje tipoFichajeForcedDisconnect = new AcTipoFichaje();
        tipoFichajeForcedDisconnect.setTipoFichaje(3);
        ZonedDateTime calculoAproximadoHoraCorteFichaje;

        int n;

        int differenceOfCronChecksInSeconds = (int) ((currentTimestamp.getTime() - lastCheckTimestamp.getTime()) / 1000);

        int notificationThreshold = valoresRepository.findCtValoresValueById(
                ValoresEnum.UMBRAL_NOTIFICACION_CONEXION_PROLONGADA.getId());
        int notificationPeriod = valoresRepository.findCtValoresValueById(
                ValoresEnum.PERIODO_NOTIFICACION_CONEXION_PROLONGADA.getId());
        int cutOfConnectionThreshold = valoresRepository.findCtValoresValueById(
                ValoresEnum.UMBRAL_CORTE_CONEXION.getId());

        lastFichajeDateTime = ZonedDateTime.ofInstant(fichaje.getHoraFichaje().toInstant(),
                currentZoneId);

        //Se calcula la hora aproximada de corte de fichaje y se pone el contador de minutos y segundos a 0 restando el
        //valor actual
        calculoAproximadoHoraCorteFichaje = lastFichajeDateTime.plusHours((long) cutOfConnectionThreshold + 1);
        calculoAproximadoHoraCorteFichaje = calculoAproximadoHoraCorteFichaje.minusMinutes(
                calculoAproximadoHoraCorteFichaje.getMinute());
        calculoAproximadoHoraCorteFichaje = calculoAproximadoHoraCorteFichaje.minusSeconds(
                calculoAproximadoHoraCorteFichaje.getSecond());

        //Diferencia de tiempo en horas entre la la hora del fichaje y la hora actual
        float differenceBetweenCheckAndCurrentTimestamp =
                (float) ChronoUnit.SECONDS.between(lastFichajeDateTime, currentDateTime) / (3600);

        //Se cogen los proyectos a los que pertenece el empleado
        List<PrProyectos> proyectos = proyectoRepository.findActiveProjectsByEmployee(empleado.getIdCiaEmpleado());

        //Se comprueba si la diferencia entre la hora de fichaje y la hora actual supera el umbral de corte
        if (differenceBetweenCheckAndCurrentTimestamp >= cutOfConnectionThreshold) {
            //No se indica la tarjeta por que es un fichaje que registra la maquina de forma forzosa
            cutOfSign = new AcFichajes();
            cutOfSign.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
            cutOfSign.setHoraFichaje(currentTimestamp);
            cutOfSign.setAcTipoProcedencia(fichaje.getAcTipoProcedencia());
            cutOfSign.setAcTipoFichaje(tipoFichajeForcedDisconnect);

            if (fichaje.getAcTipoProcedencia().getIdProcedencia() == 0) {
                log.info(FichajesConstants.CUT_OF_NOTIFICATION_ONLINE_SIGN, USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
               emailService.cronFichajesCutOff(USER_LOGGED, empleado, proyectos, cutOfConnectionThreshold, calculoAproximadoHoraCorteFichaje.format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES)));

            } else {
                log.info(FichajesConstants.CUT_OF_NOTIFICATION_OFFICE_SIGN, USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
            }
            acFichajesRepository.save(cutOfSign);
        }
        //Si no es momento todavía de cortar la conexión se comprueba si hay que enviar la notificación
        //Se comprueba si la diferencia de tiempos no supera el umbral de notificación mas el periodo de ejecución del
        //cron para saber si esta es la primera notificación que se debe mandar
        else if ((differenceBetweenCheckAndCurrentTimestamp >= notificationThreshold) &&
                (differenceBetweenCheckAndCurrentTimestamp < notificationThreshold +
                        ((float) differenceOfCronChecksInSeconds / 3600))) {

            if (fichaje.getAcTipoProcedencia().getIdProcedencia() == 0) {
                log.info(FichajesConstants.OVERTIME_NOTIFICATION_ONLINE_SIGN, USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
                emailService.cronFichajesOvertime(USER_LOGGED, empleado, notificationThreshold, calculoAproximadoHoraCorteFichaje.format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES)));
            } else {
                log.info(FichajesConstants.OVERTIME_NOTIFICATION_OFFICE_SIGN, USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
            }
        } else {
            //Si no es la primera notificación se comprueba si toca enviarla
            //Para decidir si toca enviar o no notificación se comprueba que se cumpla la siguiente
            //condición:
            //notificationThreshold + (n*notificationPeriod) <= differenceBetweenCheckAndCurrentTimestamp < notificationThreshold + (n*notificationPeriod) + (differenceOfCronChecksInSeconds/3600)
            //siendo n=1,2,3,... hasta que differenceBetweenCheckAndCurrentTimestamp supere el limite de corte de fichaje.
            //Esta condición solo funciona bien si notificationPeriod >= differenceOfCronChecksInSeconds,
            //siendo differenceOfCronChecksInSeconds el periodo de ejecución del cron que actualmente es de 1h
            n = 1;
            while (true) {
                if ((notificationThreshold + (n * notificationPeriod) <= differenceBetweenCheckAndCurrentTimestamp) &&
                        (differenceBetweenCheckAndCurrentTimestamp <
                                notificationThreshold + (n * notificationPeriod) + ((float) differenceOfCronChecksInSeconds / 3600))) {
                    if (fichaje.getAcTipoProcedencia().getIdProcedencia() == 0) {
                        log.info(FichajesConstants.OVERTIME_NOTIFICATION_ONLINE_SIGN_RESEND, USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
                        emailService.cronFichajesOvertime(USER_LOGGED, empleado, cutOfConnectionThreshold, calculoAproximadoHoraCorteFichaje.format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES)));
                    } else {
                        log.info(FichajesConstants.OVERTIME_NOTIFICATION_OFFICE_SIGN_RESEND, USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
                    }
                }
                if ((notificationThreshold + (n * notificationPeriod)) > cutOfConnectionThreshold) {
                    break;
                } else {
                    n++;
                }
            }
        }
        return 0;
    }
}



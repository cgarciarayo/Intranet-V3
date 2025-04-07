package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.repository.fichajes.AcMantenimientoFichajesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ProcedenciaEnum;
import es.futurespace.intranet.utils.enums.TipoFichajesEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static es.futurespace.intranet.utils.constants.Constants.*;
import static es.futurespace.intranet.utils.constants.FichajesConstants.*;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Controller
@Log4j2
public class FichajesCron {
    @Autowired
    private DataSource dataSource;

    private final AcFichajesRepository acFichajesRepository;
    private final AcHorasTotalesRepository acHorasTotalesRepository;
    private final AcMantenimientoFichajesRepository acMantenimientoFichajesRepository;
    private final EmpleadosRepository empleadosRepository;
    private final GestionTarjetasService gestionTarjetasService;
    private final Environment env;
    private final ValoresRepository valoresRepository;
    private final EmailService emailService;
    private final ProyectoRepository proyectoRepository;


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
       /* List<AcFichajes> listaFichajes = acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(
                java.util.Date.from(fechaPuntero.atZone(ZoneId.systemDefault()).toInstant())
                , java.util.Date.from(fechaPuntero.plusDays(1).atZone(ZoneId.systemDefault()).toInstant())
                , empleado.getIdCiaEmpleado());*/
            List<AcFichajes> listaFichajes = acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(
                    new Date(1742774400)
                    , new Date(1742860800)
                    , 1791);
            AcFichajesHorasTotales horasTotales = new AcFichajesHorasTotales();
            horasTotales.setFechaJornada(new Date(1742774400));
            horasTotales.setIdCiaEmpleado(1791);
            Pair<Integer, Integer> estadoHoras = calculoTiempoTrabajado(listaFichajes);
            horasTotales.setIdEstado(estadoHoras.getFirst());
            horasTotales.setTiempoTotal(estadoHoras.getSecond());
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
    private Pair<Integer, Integer> calculoTiempoTrabajado(List<AcFichajes> listaFichajesEmpleado) {
        Pair<Integer, Integer> result;
        Integer tipoFichaje = ESTADO_PRIMERO;
        Integer estado = null;
        Integer procedenciaFichaje = ESTADO_PRIMERO;
        long inicioJornada = 0;
        long finJornada = 0;
        long tiempoTrabajado = 0;

        for (AcFichajes fichaje : listaFichajesEmpleado) {

            if (fichaje.getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)) {
                log.info("Estoy dentro de estado conectado");
                inicioJornada = fichaje.getHoraFichaje().getTime();
                log.info("Inicio jornada: {}",inicioJornada);
                tipoFichaje = ESTADO_CONECTADO;
                procedenciaFichaje = fichaje.getAcTipoProcedencia().getIdProcedencia();
            } else {
                if (inicioJornada == 0) {
                    log.info("Estoy dentro del if el cual inicioJornada es igual cero");
                    inicioJornada = java.util.Date.from(fichaje.getHoraFichaje().toInstant().atZone(ZoneId.systemDefault()).
                            toLocalDate().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()).getTime();
                    log.info("Inicio jornada dentro de estado diferente a conectado: {}",inicioJornada);
                    finJornada = fichaje.getHoraFichaje().getTime();
                    log.info("fin jornada: {}",finJornada);
                    tiempoTrabajado += (finJornada - inicioJornada);
                    log.info(" Tiempo trabajado: {}",tiempoTrabajado);
                    tipoFichaje = ESTADO_DESCONECTADO;
                    procedenciaFichaje = fichaje.getAcTipoProcedencia().getIdProcedencia();
                } else {
                    log.info("Estoy dentro del else el cual inicioJornada es diferente de 0 cero");
                    if (fichaje.getAcTipoProcedencia().getIdProcedencia().equals(procedenciaFichaje)) {
                        if (fichaje.getAcTipoFichaje().getTipoFichaje().equals(tipoFichaje)) {
                            log.info("Estoy dentro del if fichaje.getAcTipoFichaje().getTipoFichaje().equals(tipoFichaje)");
                            tiempoTrabajado += fichaje.getHoraFichaje().getTime() - finJornada;
                            finJornada = fichaje.getHoraFichaje().getTime();
                            log.info("tiempoTrabajado: {}",tiempoTrabajado);
                            log.info("finJornada: {}",finJornada);
                        } else {
                            log.info("Estoy dentro del else fichaje.getAcTipoFichaje().getTipoFichaje().equals(tipoFichaje)");
                            finJornada = fichaje.getHoraFichaje().getTime();
                            tiempoTrabajado += (finJornada - inicioJornada);
                            log.info("tiempoTrabajado del else: {}",tiempoTrabajado);
                            log.info("finJornada del else: {}",finJornada);
                            tipoFichaje = ESTADO_DESCONECTADO;
                        }

                    } else {
                        estado = ESTADO_FICHAJE_NOVALIDO;
                    }
                }
            }
        }
        if (estado == null) {
            estado = ESTADO_FICHAJE_VALIDO;
        }
        // si el al finalizar, el estado se mantiene en conectado quiere decir que el empleado ha finalizado su jornada
        // conectado por lo que se debe contar el tiempo desde que se conectó hasta que acaba el día a las 00:00:00 del
        // día siguiente
        if (tipoFichaje.equals(ESTADO_CONECTADO)) {
            log.info("Estoy dentro del if tipoFichaje.equals(ESTADO_CONECTADO)");
            long fin = java.util.Date.from(new Date(inicioJornada).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                    .plusDays(1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()).getTime();
            log.info("fin: {}",fin);
            tiempoTrabajado += (fin - inicioJornada);
            log.info("tiempoTrabajado: {}",tiempoTrabajado);
        }

        result = Pair.of(estado, (int) tiempoTrabajado / 1000);
        log.info("result: {}",result);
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
            log.error(LogConstants.LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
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
            log.error(LogConstants.LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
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
            log.error(LogConstants.LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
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

    enum NotificationType {
        FIRST, SECOND, CUT_OFF
    }

    private final int firstNotificationThresholdHours = 10; // Primera notificación
    private final int secondNotificationThresholdHours = 16; // Segunda notificación
    private final int cutOffThresholdHours = 18; // Desconexión forzosa

    @Scheduled(cron = "${fichajes.comprobacionTiempoConexion}")
    public void checkConnectionTimeOfEmployees() {
        log.info(LogConstants.LOG_CRON_CHECK_LOG, USER_LOGGED);

        if (!isTableExists()) {
            createNotificationsTable();
        }

        List<EmEmpleados> listEmpleadosActivos = empleadosRepository.getAllActiveEmployees();
        if (listEmpleadosActivos == null || listEmpleadosActivos.isEmpty()) {
            log.warn("No se encontraron empleados activos.");
            return;
        }

        log.info("Número de empleados activos encontrados: {}", listEmpleadosActivos.size());

        try {
            Pageable pageable = PageRequest.of(0, 1);

            for (EmEmpleados empleado : listEmpleadosActivos) {
                if (empleado == null) {
                    log.warn("Empleado nulo encontrado en la lista.");
                    continue;
                }

                try {
                    processFichajeEmpleado(empleado, pageable);
                } catch (Exception e) {
                    log.error("Error procesando fichajes para empleado con ID: {}. Error: {}",
                            empleado.getIdCiaEmpleado(), e.getMessage(), e);
                }
            }
        } catch (Exception e) {
            log.error("Error general en el CRON de fichajes: {}", e.getMessage(), e);
        }

        log.info(LogConstants.LOG_CRON_FINISH, USER_LOGGED);
    }

    private void processFichajeEmpleado(EmEmpleados empleado, Pageable pageable) {
        List<AcFichajes> lastFichajes = acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                empleado.getIdCiaEmpleado(), ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia(), pageable);

        if (lastFichajes == null || lastFichajes.isEmpty()) {
            log.info("No se encontraron fichajes para el empleado con ID: {} y procedencia: {}",
                    empleado.getIdCiaEmpleado(), ProcedenciaEnum.FICHAJE_ONLINE);
            return;
        }

        AcFichajes lastFichaje = lastFichajes.get(0);
        log.info("Último fichaje encontrado para el empleado con ID: {} es de tipo: {}",
                empleado.getIdCiaEmpleado(), lastFichaje.getAcTipoFichaje().getTipoFichaje());

        checkConnectionTime(lastFichaje, empleado);
    }

    public void checkConnectionTime(@NotNull AcFichajes fichaje, @NotNull EmEmpleados empleado) {
        try {
            ZonedDateTime currentDateTime = ZonedDateTime.now();
            ZonedDateTime lastFichajeDateTime = ZonedDateTime.ofInstant(fichaje.getHoraFichaje().toInstant(), ZoneId.systemDefault());

            long timeDifferenceInSeconds = ChronoUnit.SECONDS.between(lastFichajeDateTime, currentDateTime);
            NotificationType notificationType = getNotificationType(timeDifferenceInSeconds);

            if (notificationType == null) {
                log.info("No se requiere notificación para el empleado con ID: {}", empleado.getIdCiaEmpleado());
                return;
            }

            if (!shouldSendNotification(empleado.getIdCiaEmpleado(), notificationType)) {
                log.info("Notificación ya enviada para el empleado con ID: {} y tipo: {}", empleado.getIdCiaEmpleado(), notificationType);
                return;
            }

            switch (notificationType) {
                case FIRST:
                    sendNotification(empleado, NotificationType.FIRST, firstNotificationThresholdHours, lastFichajeDateTime);
                    break;
                case SECOND:
                    sendNotification(empleado, NotificationType.SECOND, secondNotificationThresholdHours, lastFichajeDateTime);
                    break;
                case CUT_OFF:
                    sendForcedDisconnect(empleado, lastFichajeDateTime, currentDateTime);
                    break;
            }
        } catch (Exception e) {
            log.error("Error en checkConnectionTime para el empleado con ID: {}. Error: {}", empleado.getIdCiaEmpleado(), e.getMessage(), e);
        }
    }

    private boolean shouldSendNotification(int idCiaEmpleado, NotificationType notificationType) {
        return acFichajesRepository.countNotificationsByTypeAndEmployee(idCiaEmpleado, notificationType.name()) == 0;
    }

    private void saveNotificationRecord(int idCiaEmpleado, Date fechaFichaje, String estado, String mensajeError) {
        acFichajesRepository.saveNotification(
                idCiaEmpleado,
                NotificationType.CUT_OFF.name(),
                fechaFichaje,
                new Date(),
                estado,
                mensajeError
        );
    }

    // Primera o Segunda notificación
    private void sendNotification(EmEmpleados empleado, NotificationType tipo, int notificationThresholdHour, ZonedDateTime lastFichajeDateTime) {
        Date fechaFichaje = Date.from(lastFichajeDateTime.toInstant());
        Date fechaNotificacion = new Date();
        String estado = "ENVIADA";
        String mensajeError = null;

        try {
            emailService.cronFichajesOvertime(
                    USER_LOGGED,
                    empleado,
                    notificationThresholdHour,
                    lastFichajeDateTime.plusSeconds(notificationThresholdHour * 3600L)
                            .format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES))
            );
        } catch (Exception e) {
            estado = "ERROR";
            mensajeError = e.getMessage();
            log.error("Error al enviar la notificación para el empleado con ID: {}", empleado.getIdCiaEmpleado(), e);
        }

        acFichajesRepository.saveNotification(
                empleado.getIdCiaEmpleado(),
                tipo.name(),
                fechaFichaje,
                fechaNotificacion,
                estado,
                mensajeError
        );
    }

    // Desconexión forzosa
    private void sendForcedDisconnect(EmEmpleados empleado, ZonedDateTime lastFichajeDateTime, ZonedDateTime currentDateTime) {
        AcFichajes nuevaDesconexion = new AcFichajes();
        nuevaDesconexion.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
        nuevaDesconexion.setHoraFichaje(Date.from(currentDateTime.toInstant()));

        AcTipoFichaje tipoFichajeForzosa = new AcTipoFichaje();
        tipoFichajeForzosa.setTipoFichaje(TipoFichajesEnum.DESCONEXION_FORZOSA.getIdTipoFichaje());
        nuevaDesconexion.setAcTipoFichaje(tipoFichajeForzosa);

        AcTipoProcedencia tipoProcedencia = new AcTipoProcedencia();
        tipoProcedencia.setIdProcedencia(ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia());
        nuevaDesconexion.setAcTipoProcedencia(tipoProcedencia);

        acFichajesRepository.save(nuevaDesconexion);

        String estado = "ENVIADA";
        String mensajeError = null;

        try {
            emailService.cronFichajesCutOff(
                    USER_LOGGED,
                    empleado,
                    cutOffThresholdHours,
                    lastFichajeDateTime.plusSeconds(cutOffThresholdHours * 3600)
                            .format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES))
            );
        } catch (Exception e) {
            estado = "ERROR";
            mensajeError = e.getMessage();
            log.error("Error al enviar la notificación para el empleado con ID: {}", empleado.getIdCiaEmpleado(), e);
        }

        // Registrar notificación
        saveNotificationRecord(
                empleado.getIdCiaEmpleado(),
                Date.from(lastFichajeDateTime.toInstant()),
                estado,
                mensajeError
        );
    }

    private NotificationType getNotificationType(long timeDifferenceInSeconds) {
        long firstThresholdMin = firstNotificationThresholdHours * 3600;
        long firstThresholdMax = (firstNotificationThresholdHours * 3600) + (59 * 60);

        long secondThresholdMin = secondNotificationThresholdHours * 3600;
        long secondThresholdMax = (secondNotificationThresholdHours * 3600) + (59 * 60);

        long cutOffThresholdMin = cutOffThresholdHours * 3600;
        long cutOffThresholdMax = (cutOffThresholdHours * 3600) + (59 * 60);

        if (timeDifferenceInSeconds >= firstThresholdMin && timeDifferenceInSeconds <= firstThresholdMax) {
            return NotificationType.FIRST;
        } else if (timeDifferenceInSeconds >= secondThresholdMin && timeDifferenceInSeconds <= secondThresholdMax) {
            return NotificationType.SECOND;
        } else if (timeDifferenceInSeconds >= cutOffThresholdMin && timeDifferenceInSeconds <= cutOffThresholdMax) {
            return NotificationType.CUT_OFF;
        }

        return null; // No se envía más notificaciones pesao
    }

    @Scheduled(cron = "0 0 0 * * SUN") // Cada domingo a las 00:00:00
    public void cleanOldNotifications() {
        try {
            int rowsDeleted = acFichajesRepository.deleteOldNotifications();
            log.info("Limpieza completada: {} registros eliminados de NOTIFICACIONES_OVERTIME.", rowsDeleted);
        } catch (Exception e) {
            log.error("Error durante la limpieza de la tabla NOTIFICACIONES_OVERTIME: {}", e.getMessage(), e);
        }
    }

    private boolean isTableExists() {
        String query = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, "NOTIFICACIONES_OVERTIME");
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            log.error("Error verificando la existencia de la tabla {}: {}", "NOTIFICACIONES_OVERTIME", e.getMessage(), e);
        }
        return false;
    }

    private void createNotificationsTable() {
        String createTableSQL = "CREATE TABLE `NOTIFICACIONES_OVERTIME` (" +
                "`id_empleado` BIGINT(20) NOT NULL COMMENT 'Identificador del empleado relacionado con la notificación.', " +
                "`tipo_notificacion` ENUM('FIRST','SECOND','CUT_OFF') NOT NULL COMMENT 'Tipo de notificación enviada (Primera, Segunda o Desconexión).', " +
                "`fecha_fichaje` DATETIME NOT NULL COMMENT 'Fecha y hora del fichaje relacionado con la notificación.', " +
                "`fecha_notificacion` DATETIME NOT NULL COMMENT 'Fecha y hora en que se envió la notificación.', " +
                "`estado` ENUM('ENVIADA','ERROR') DEFAULT 'ENVIADA' COMMENT 'Estado de la notificación (Enviada o Error).', " +
                "`mensaje_error` VARCHAR(255) DEFAULT NULL COMMENT 'Mensaje de error si hubo problemas al enviar la notificación.', " +
                "`creado_en` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Marca de tiempo automática cuando se inserta el registro.', " +
                "`actualizado_en` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Marca de tiempo automática cuando se actualiza el registro.' " +
                ") ENGINE=InnoDB DEFAULT CHARSET=latin1;";
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createTableSQL);
            log.info("Tabla NOTIFICACIONES_OVERTIME creada exitosamente.");
        } catch (SQLException e) {
            log.error("Error creando la tabla NOTIFICACIONES_OVERTIME: {}", e.getMessage(), e);
        }
    }
}



package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesHRepository;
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
    private final AcHorasTotalesHRepository acHorasTotalesHRepository;


    // Estado especial para registros modificados manualmente desde "Mis Fichajes"
    // (según documento técnico: estado = 4)
    private static final int ESTADO_FICHAJE_MODIFICADO_USUARIO = 4;

    // Nº de días hacia atrás (incluido hoy) para recalcular horas totales
    private static final int NUM_DIAS_RECALCULO_HORAS_TOTALES = 7;

    public FichajesCron(AcHorasTotalesRepository acHorasTotalesRepository,
                        AcFichajesRepository acFichajesRepository,
                        EmpleadosRepository empleadosRepository,
                        GestionTarjetasService gestionTarjetasService,
                        Environment env,
                        ValoresRepository valoresRepository,
                        AcMantenimientoFichajesRepository acMantenimientoFichajesRepository,
                        EmailService emailService,
                        ProyectoRepository proyectoRepository, AcHorasTotalesHRepository acHorasTotalesHRepository) {
        this.acFichajesRepository = acFichajesRepository;
        this.acHorasTotalesRepository = acHorasTotalesRepository;
        this.empleadosRepository = empleadosRepository;
        this.gestionTarjetasService = gestionTarjetasService;
        this.env = env;
        this.valoresRepository = valoresRepository;
        this.acMantenimientoFichajesRepository = acMantenimientoFichajesRepository;
        this.emailService = emailService;
        this.proyectoRepository = proyectoRepository;
        this.acHorasTotalesHRepository = acHorasTotalesHRepository;
    }

    /**
     * CRON de "reprocesado histórico" basado en la tabla de mantenimiento.
     * Calcula horas totales desde la última fecha registrada hasta AYER.
     * (No toca el día actual)
     */
    @Scheduled(cron = "${fichajeCalculoHorasTotal}")
    public void fichajesCalculoHorasTotal() {
        log.info(LogConstants.LOG_HORAS_TOTAL, FichajesCron.class.getSimpleName());

        LocalDateTime ldtHoy = LocalDate.now().atStartOfDay();

        AcMantenimientoFichajes mantenimientoFichajes =
                acMantenimientoFichajesRepository.obtenerMantenimientoFichaje(MANTENIMIENTO_FICHAJES_CALCULO_HORAS_TOTALES);
        Date dateUltimoRegistro = mantenimientoFichajes.getFechaRegistro();

        LocalDateTime ldFechaPuntero =
                dateUltimoRegistro.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

        while (ldFechaPuntero.isBefore(ldtHoy)) {

            List<EmEmpleados> listaEmpleados =
                    empleadosRepository.getAllActiveEmployeesOnDateRangeLimited(
                            java.sql.Date.valueOf(ldFechaPuntero.toLocalDate()),
                            java.sql.Date.valueOf(ldFechaPuntero.plusDays(1).toLocalDate())
                    );

            saveEmpleadosXDia(ldFechaPuntero, listaEmpleados);

            ldFechaPuntero = ldFechaPuntero.plusDays(1);

            Date fechaMantenimiento =
                    java.util.Date.from(ldFechaPuntero.atZone(ZoneId.systemDefault()).toInstant());
            acMantenimientoFichajesRepository.actualizarMantenimientoFichaje(
                    fechaMantenimiento, MANTENIMIENTO_FICHAJES_CALCULO_HORAS_TOTALES);
        }
    }

//    /**
//     * CRON diario a las 23:00 (propiedad: fichajes.horasTotales)
//     * Calcula las horas totales del DÍA ACTUAL en función de AC_FICHAJES
//     * y las guarda/actualiza en AC_FICHAJES_HORAS_TOTALES, sin machacar
//     * los registros marcados con estado = 4 (modificados desde Mis Fichajes).
//     */
//    @Scheduled(cron = "${fichajes.horasTotales}")
//    public void fichajesCalculoHorasTotalDiaActual() {
//        LocalDate hoy = LocalDate.now();
//
//        log.info("Iniciando cron diario de horas totales para los últimos {} días. Día actual: {}",
//                NUM_DIAS_RECALCULO_HORAS_TOTALES, hoy);
//
//        for (int i = 0; i < NUM_DIAS_RECALCULO_HORAS_TOTALES; i++) {
//            LocalDate fecha = hoy.minusDays(i);              // hoy, ayer, anteayer…
//            LocalDateTime inicioDia = fecha.atStartOfDay();
//
//            List<EmEmpleados> listaEmpleados =
//                    empleadosRepository.getAllActiveEmployeesOnDateRangeLimited(
//                            java.sql.Date.valueOf(fecha),
//                            java.sql.Date.valueOf(fecha.plusDays(1))
//                    );
//
//            log.info("Calculando horas totales para la fecha {}. Empleados activos: {}",
//                    fecha,
//                    (listaEmpleados != null ? listaEmpleados.size() : 0));
//
//            saveEmpleadosXDia(inicioDia, listaEmpleados);
//        }
//
//        log.info("Finalizado cron diario de horas totales para los últimos {} días. Día actual: {}",
//                NUM_DIAS_RECALCULO_HORAS_TOTALES, hoy);
//    }


    /**
     * Recalcula las horas totales de un empleado para un día concreto
     * cuando el usuario modifica sus fichajes manualmente desde "Mis Fichajes".
     *
     * - Usa la misma lógica que el cron (saveEmpleadosXDia + calculoTiempoTrabajado).
     * - Marca el registro en AC_FICHAJES_HORAS_TOTALES con estado = 4
     *   para dejar constancia de que es una modificación de usuario.
     */
    public void recalcularHorasTotalesDiaManual(Integer idCiaEmpleado, LocalDate fecha) {

        LocalDateTime fechaPuntero = fecha.atStartOfDay();

        Date fechaJornada = Date.from(
                fechaPuntero.plusHours(3).atZone(ZoneId.systemDefault()).toInstant()
        );

        java.sql.Date fechaSql = java.sql.Date.valueOf(fecha);

        // 1) Obtenemos los fichajes del día
        List<AcFichajes> listaFichajes = acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(
                Date.from(fechaPuntero.atZone(ZoneId.systemDefault()).toInstant()),
                Date.from(fechaPuntero.plusDays(1).atZone(ZoneId.systemDefault()).toInstant()),
                idCiaEmpleado
        );

        // 2) Obtenemos (o creamos) el registro en AC_FICHAJES_HORAS_TOTALES
        Optional<AcFichajesHorasTotales> existenteOpt =
                acHorasTotalesRepository.findByIdCiaEmpleadoAndFechaJornada(
                        idCiaEmpleado,
                        fechaSql
                );

        AcFichajesHorasTotales horasTotales;
        if (existenteOpt.isPresent()) {
            // Guardamos el estado anterior en AC_FICHAJES_HORAS_TOTALES_H
            guardarHorasTotalesEnHistorico(existenteOpt.get());
            horasTotales = existenteOpt.get();
        } else {
            horasTotales = new AcFichajesHorasTotales();
        }

        horasTotales.setIdCiaEmpleado(idCiaEmpleado);
        horasTotales.setFechaJornada(fechaJornada);

        if (listaFichajes.isEmpty()) {
            // Misma lógica que saveEmpleadosXDia
            if (ultimoFichajeDiaAnterior(fechaPuntero, idCiaEmpleado)
                    .getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)) {
                horasTotales.setIdEstado(ESTADO_FICHAJE_INCONGRUENTE);
                horasTotales.setTiempoTotal(86399); // 23:59:59
            } else {
                horasTotales.setIdEstado(ESTADO_FICHAJE_VALIDO);
                horasTotales.setTiempoTotal(0);
            }
        } else {
            Pair<Integer, Integer> estadoHoras = calculoTiempoTrabajado(listaFichajes);
            // Marcamos como "modificado usuario"
            horasTotales.setIdEstado(ESTADO_FICHAJE_MODIFICADO_USUARIO);
            horasTotales.setTiempoTotal(estadoHoras.getSecond());
        }

        acHorasTotalesRepository.save(horasTotales);
    }

    /**
     * Método que guarda para cada empleado de la lista el cálculo de horas totales
     * correspondiente a la fechaPuntero.
     *
     * Reglas importantes (documento técnico):
     *  - Un SOLO registro por día y empleado en AC_FICHAJES_HORAS_TOTALES.
     *  - Si existe registro con estado = 4 (modificado por usuario) → NO se machaca.
     *  - Si no existe, o su estado != 4 → se recalcula y se hace upsert.
     *
     * @param fechaPuntero   Fecha del día a procesar (00:00 de ese día)
     * @param listaEmpleados lista de empleados que han estado activos ese día
     */
    private void saveEmpleadosXDia(LocalDateTime fechaPuntero, List<EmEmpleados> listaEmpleados) {

        Date fechaJornada = java.util.Date.from(
                fechaPuntero.plusHours(3).atZone(ZoneId.systemDefault()).toInstant()
        );

        java.sql.Date fechaSql = java.sql.Date.valueOf(fechaPuntero.toLocalDate());

        for (EmEmpleados empleado : listaEmpleados) {

            Integer idCiaEmpleado = empleado.getIdCiaEmpleado();

            Optional<AcFichajesHorasTotales> existenteOpt =
                    acHorasTotalesRepository.findByIdCiaEmpleadoAndFechaJornada(
                            idCiaEmpleado,
                            fechaSql
                    );

            if (existenteOpt.isPresent()
                && Objects.equals(existenteOpt.get().getIdEstado(), ESTADO_FICHAJE_MODIFICADO_USUARIO)) {

                log.debug("Saltando cálculo de horas totales para idCiaEmpleado={} fecha={} porque estado=4 (modificado usuario)",
                        idCiaEmpleado, fechaSql);
                continue;
            }

            List<AcFichajes> listaFichajes = acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(
                    java.util.Date.from(fechaPuntero.atZone(ZoneId.systemDefault()).toInstant()),
                    java.util.Date.from(fechaPuntero.plusDays(1).atZone(ZoneId.systemDefault()).toInstant()),
                    idCiaEmpleado
            );

            AcFichajesHorasTotales horasTotales = existenteOpt.orElseGet(AcFichajesHorasTotales::new);
            horasTotales.setFechaJornada(fechaJornada);
            horasTotales.setIdCiaEmpleado(idCiaEmpleado);

            if (listaFichajes.isEmpty()) {
                if (ultimoFichajeDiaAnterior(fechaPuntero, idCiaEmpleado)
                        .getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)) {
                    horasTotales.setIdEstado(ESTADO_FICHAJE_INCONGRUENTE);
                    horasTotales.setTiempoTotal(86399); // 23:59:59
                } else {
                    horasTotales.setIdEstado(ESTADO_FICHAJE_VALIDO);
                    horasTotales.setTiempoTotal(0);
                }
            } else {
                Pair<Integer, Integer> estadoHoras = calculoTiempoTrabajado(listaFichajes);
                horasTotales.setIdEstado(estadoHoras.getFirst());
                horasTotales.setTiempoTotal(estadoHoras.getSecond());
            }

            acHorasTotalesRepository.save(horasTotales);
        }
    }

    /**
     * Calcula el tiempo trabajado de un día tomando:
     *  - La PRIMERA ENTRADA del día (tipo 0 o 6)
     *  - La ÚLTIMA SALIDA del día (tipo 1, 3 o 7)
     *
     * Devuelve Pair<estado, tiempoTotalEnSegundos>.
     */
    private Pair<Integer, Integer> calculoTiempoTrabajado(List<AcFichajes> listaFichajesEmpleado) {
        Pair<Integer, Integer> result;
        Integer tipoFichaje = ESTADO_PRIMERO;
        Integer estado = null;
        Integer procedenciaFichaje = ESTADO_PRIMERO;
        long inicioJornada = 0;
        long finJornada = 0;
        long tiempoTrabajado = 0;

        boolean tieneCorreccionManual = false;
        boolean tieneSalida = false; // NUEVO

        for (AcFichajes fichaje : listaFichajesEmpleado) {

            int tipoOriginal = fichaje.getAcTipoFichaje().getTipoFichaje();

            if (tipoOriginal == 6 || tipoOriginal == 7) {
                tieneCorreccionManual = true;
            }

            if (tipoOriginal == 1 || tipoOriginal == 3 || tipoOriginal == 7) {
                tieneSalida = true;
            }

            int tipoNormalizado;
            if (tipoOriginal == 6) {
                tipoNormalizado = ESTADO_CONECTADO;
            } else if (tipoOriginal == 7) {
                tipoNormalizado = ESTADO_DESCONECTADO;
            } else {
                tipoNormalizado = tipoOriginal;
            }

            boolean esManual = (tipoOriginal == 6 || tipoOriginal == 7); // NUEVO

            if (tipoNormalizado == ESTADO_CONECTADO) {
                // ENTRADA
                inicioJornada = fichaje.getHoraFichaje().getTime();
                tipoFichaje = ESTADO_CONECTADO;
                procedenciaFichaje = fichaje.getAcTipoProcedencia().getIdProcedencia();

            } else {
                // SALIDA
                if (inicioJornada == 0) {
                    inicioJornada = java.util.Date.from(
                            fichaje.getHoraFichaje().toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate()
                                    .atStartOfDay()
                                    .atZone(ZoneId.systemDefault())
                                    .toInstant()
                    ).getTime();
                    finJornada = fichaje.getHoraFichaje().getTime();
                    tiempoTrabajado += (finJornada - inicioJornada);
                    tipoFichaje = ESTADO_DESCONECTADO;
                    procedenciaFichaje = fichaje.getAcTipoProcedencia().getIdProcedencia();

                } else {

                    Integer procActual = fichaje.getAcTipoProcedencia().getIdProcedencia();

                    boolean mismaProcedencia =
                            esManual
                            || procedenciaFichaje == null
                            || Objects.equals(procActual, procedenciaFichaje)
                            || Objects.equals(procActual, 5)
                            || Objects.equals(procedenciaFichaje, 5);

                    if (mismaProcedencia) {
                        if (tipoNormalizado == tipoFichaje) {
                            tiempoTrabajado += fichaje.getHoraFichaje().getTime() - finJornada;
                            finJornada = fichaje.getHoraFichaje().getTime();
                        } else {
                            finJornada = fichaje.getHoraFichaje().getTime();
                            tiempoTrabajado += (finJornada - inicioJornada);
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

        if (!tieneSalida) {
            estado = ESTADO_FICHAJE_INCONGRUENTE;
        } else if (tipoFichaje.equals(ESTADO_CONECTADO)) {
            long fin = java.util.Date.from(
                    new Date(inicioJornada).toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                            .plusDays(1)
                            .atStartOfDay()
                            .atZone(ZoneId.systemDefault())
                            .toInstant()
            ).getTime();
            tiempoTrabajado += (fin - inicioJornada);
        }

        if (tieneCorreccionManual) {
            estado = ESTADO_FICHAJE_MODIFICADO_USUARIO;
        }

        result = Pair.of(estado, (int) Math.abs(tiempoTrabajado / 1000));
        return result;
    }


    private AcFichajes ultimoFichajeDiaAnterior(LocalDateTime fechaPuntero, Integer idCiaEmpleado) {
        AcFichajes result;
        List<AcFichajes> fichajesList;
        int contadorDias = 0;
        do {
            fechaPuntero = fechaPuntero.minusDays(1);
            fichajesList = acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(
                    java.util.Date.from(fechaPuntero.atZone(ZoneId.systemDefault()).toInstant()),
                    java.util.Date.from(fechaPuntero.plusDays(1).atZone(ZoneId.systemDefault()).toInstant()),
                    idCiaEmpleado);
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
     * Cron para eliminar las tarjetas temporales que han caducado.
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
     * Cron para eliminar de las rasp las tarjetas de los empleados que han sido dados de baja.
     */
    @Scheduled(cron = "${fichajes.gestionTarjetas.eliminarTarjetasEmpleadosBaja}")
    public void deleteDischargedEmployeeCards() {
        log.info(LogConstants.LOG_CRON_DELETE2, USER_LOGGED);
        try {
            gestionTarjetasService.deleteDischargedEmployeeCards(USER_LOGGED, USER_UIDCIA);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    /**
     * Cron para comprobar que las tarjetas registradas en la tabla AC_TARJETAS
     * tienen el mismo código que las tarjetas almacenadas en las raspberrys.
     */
    @Scheduled(cron = "${fichajes.gestionTarjetas.comprobacionTarjetasCoincidenV3yRasp}")
    public void checkRegisteredCards() {
        log.info(LogConstants.LOG_CRON_CHECK, USER_LOGGED);
        try {
            gestionTarjetasService.checkRegisteredCards(USER_LOGGED, USER_UIDCIA);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    ////////////////////////////////////////Crons gestion de fichajes///////////////////////////////////////////////////

    @Scheduled(cron = "${fichajes.volcadoDeFichajes}")
    public void getAccessLogsFromRaspberries() {
        log.info(LogConstants.LOG_CRON_ACCESS, USER_LOGGED);
        try {
            gestionTarjetasService.getSignsFromRaspberriesAndSaveInDataBase(USER_UIDCIA, USER_LOGGED);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    enum NotificationType {
        FIRST, SECOND, CUT_OFF
    }

    private final int firstNotificationThresholdHours = 10;   // Primera notificación
    private final int secondNotificationThresholdHours = 16;  // Segunda notificación
    private final int cutOffThresholdHours = 18;              // Desconexión forzosa

    private static final int SEGUNDOS_DIA = 86399; // 23:59:59
    private static final int TIPO_DESCONEXION_FORZOSA = TipoFichajesEnum.DESCONEXION_FORZOSA.getIdTipoFichaje();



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
                    processFichajeEmpleado(empleado);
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

    private void processFichajeEmpleado(EmEmpleados empleado) {

        Integer idCiaEmpleado = empleado.getIdCiaEmpleado();

        AcFichajes entradaAbierta = acFichajesRepository.findEntradaAbiertaOnline(idCiaEmpleado);

        if (entradaAbierta == null) {
            log.debug("No hay entrada abierta ONLINE para idCiaEmpleado={}", idCiaEmpleado);
            return;
        }

        log.info("Entrada abierta encontrada para idCiaEmpleado={} hora={} tipo={}",
                idCiaEmpleado, entradaAbierta.getHoraFichaje(), entradaAbierta.getAcTipoFichaje().getTipoFichaje());

        checkConnectionTime(entradaAbierta, empleado);
    }

    public void checkConnectionTime(@NotNull AcFichajes fichaje, @NotNull EmEmpleados empleado) {
        try {
            ZonedDateTime currentDateTime = ZonedDateTime.now();
            ZonedDateTime lastFichajeDateTime =
                    ZonedDateTime.ofInstant(fichaje.getHoraFichaje().toInstant(), ZoneId.systemDefault());

            long timeDifferenceInSeconds =
                    ChronoUnit.SECONDS.between(lastFichajeDateTime, currentDateTime);
            NotificationType notificationType = getNotificationType(timeDifferenceInSeconds);

            if (notificationType == null) {
                log.info("No se requiere notificación para el empleado con ID: {}", empleado.getIdCiaEmpleado());
                return;
            }

            if (!shouldSendNotification(empleado.getIdCiaEmpleado(), notificationType)) {
                log.info("Notificación ya enviada para el empleado con ID: {} y tipo: {}",
                        empleado.getIdCiaEmpleado(), notificationType);
                return;
            }

            switch (notificationType) {
                case FIRST:
                    sendNotification(empleado, NotificationType.FIRST,
                            firstNotificationThresholdHours, lastFichajeDateTime);
                    break;
                case SECOND:
                    sendNotification(empleado, NotificationType.SECOND,
                            secondNotificationThresholdHours, lastFichajeDateTime);
                    break;
                case CUT_OFF:
                    sendForcedDisconnect(empleado, lastFichajeDateTime, currentDateTime);
                    break;
            }
        } catch (Exception e) {
            log.error("Error en checkConnectionTime para el empleado con ID: {}. Error: {}",
                    empleado.getIdCiaEmpleado(), e.getMessage(), e);
        }
    }

    private boolean shouldSendNotification(int idCiaEmpleado, NotificationType notificationType) {
        return acFichajesRepository.countNotificationsByTypeAndEmployee(idCiaEmpleado, notificationType.name()) == 0;
    }

    private void saveNotificationRecord(int idCiaEmpleado, Date fechaFichaje,
                                        String estado, String mensajeError) {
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
    private void sendNotification(EmEmpleados empleado,
                                  NotificationType tipo,
                                  int notificationThresholdHour,
                                  ZonedDateTime lastFichajeDateTime) {

        Date fechaFichaje = Date.from(lastFichajeDateTime.toInstant());
        Date fechaNotificacion = new Date();
        String estado = "ENVIADA";
        String mensajeError = null;

        String horaCorte = lastFichajeDateTime
                .plusHours(cutOffThresholdHours)
                .format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES));

        try {
            emailService.cronFichajesOvertime(
                    USER_LOGGED,
                    empleado,
                    notificationThresholdHour,
                    horaCorte
            );
        } catch (Exception e) {
            estado = "ERROR";
            mensajeError = e.getMessage();
            log.error("Error al enviar la notificación para el empleado con ID: {}",
                    empleado.getIdCiaEmpleado(), e);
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
    private void sendForcedDisconnect(EmEmpleados empleado,
                                      ZonedDateTime lastFichajeDateTime,
                                      ZonedDateTime currentDateTime) {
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

        try {
            recalcularHorasTotalesDiaCutOff(empleado.getIdCiaEmpleado(), lastFichajeDateTime.toLocalDate());
        } catch (Exception e) {
            log.error("Error recalculando horas totales tras desconexión forzosa. idCiaEmpleado={} fecha={}",
                    empleado.getIdCiaEmpleado(), lastFichajeDateTime.toLocalDate(), e);
        }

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
            log.error("Error al enviar la notificación para el empleado con ID: {}",
                    empleado.getIdCiaEmpleado(), e);
        }

        // Registrar notificación
        saveNotificationRecord(
                empleado.getIdCiaEmpleado(),
                Date.from(lastFichajeDateTime.toInstant()),
                estado,
                mensajeError
        );
    }

    /**
     * Recalcula horas totales del día de entrada cuando el cierre (cut-off)
     * puede caer en el día siguiente.
     *
     * Importante:
     * - NO machaca si el registro tiene estado=4 (modificado por usuario).
     * - Permite usar una DESCONEXION_FORZOSA del día siguiente como "salida" del día objetivo.
     */
    public void recalcularHorasTotalesDiaCutOff(Integer idCiaEmpleado, LocalDate fecha) {

        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finVentana = inicioDia.plusDays(2); // cubre día objetivo + día siguiente completo

        Date fechaJornada = Date.from(
                inicioDia.plusHours(3).atZone(ZoneId.systemDefault()).toInstant()
        );
        java.sql.Date fechaSql = java.sql.Date.valueOf(fecha);

        // 1) Traer fichajes en ventana ampliada
        List<AcFichajes> lista = acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(
                Date.from(inicioDia.atZone(ZoneId.systemDefault()).toInstant()),
                Date.from(finVentana.atZone(ZoneId.systemDefault()).toInstant()),
                idCiaEmpleado
        );

        // 2) Obtener registro existente de horas totales
        Optional<AcFichajesHorasTotales> existenteOpt =
                acHorasTotalesRepository.findByIdCiaEmpleadoAndFechaJornada(idCiaEmpleado, fechaSql);

        // Si estado=4 (modificado por usuario) => NO tocar
        if (existenteOpt.isPresent()
            && Objects.equals(existenteOpt.get().getIdEstado(), ESTADO_FICHAJE_MODIFICADO_USUARIO)) {
            log.debug("NO recalculo (cut-off) idCiaEmpleado={} fecha={} porque estado=4 (modificado usuario)",
                    idCiaEmpleado, fechaSql);
            return;
        }

        AcFichajesHorasTotales horasTotales;
        if (existenteOpt.isPresent()) {
            guardarHorasTotalesEnHistorico(existenteOpt.get());
            horasTotales = existenteOpt.get();
        } else {
            horasTotales = new AcFichajesHorasTotales();
        }

        horasTotales.setIdCiaEmpleado(idCiaEmpleado);
        horasTotales.setFechaJornada(fechaJornada);

        // 3) Calcular tiempo del día objetivo usando salida cruzada si aplica
        Pair<Integer, Integer> estadoHoras = calculoTiempoTrabajadoDiaConSalidaCruzada(lista, fecha);

        horasTotales.setIdEstado(estadoHoras.getFirst());
        horasTotales.setTiempoTotal(estadoHoras.getSecond());

        acHorasTotalesRepository.save(horasTotales);
    }

    /**
     * Calcula las horas del "día objetivo" pero permitiendo que la salida
     * sea una DESCONEXION_FORZOSA en el día siguiente.
     *
     * Reglas:
     * - Entrada: primera del día objetivo (tipo 0 o 6)
     * - Salida:
     *    - última salida del día objetivo (tipo 1,3,7) si existe
     *    - si no existe, buscar DESCONEXION_FORZOSA a partir de 00:00 del día siguiente
     *    - si tampoco existe, cerrar a fin de día (00:00 del siguiente día)
     *
     * Devuelve Pair<estado, segundos>.
     */
    private Pair<Integer, Integer> calculoTiempoTrabajadoDiaConSalidaCruzada(List<AcFichajes> lista, LocalDate diaObjetivo) {

        if (lista == null || lista.isEmpty()) {
            return Pair.of(ESTADO_FICHAJE_VALIDO, 0);
        }

        // Ordenar por hora
        lista.sort(Comparator.comparing(AcFichajes::getHoraFichaje));

        // 1) Buscar primera entrada del día objetivo (0 o 6)
        AcFichajes entrada = null;
        for (AcFichajes f : lista) {
            int t = f.getAcTipoFichaje().getTipoFichaje();
            if ((t == 0 || t == 6) && isSameLocalDate(f.getHoraFichaje(), diaObjetivo)) {
                entrada = f;
                break;
            }
        }

        if (entrada == null) {
            return Pair.of(ESTADO_FICHAJE_VALIDO, 0);
        }

        ZonedDateTime zEntrada = ZonedDateTime.ofInstant(entrada.getHoraFichaje().toInstant(), ZoneId.systemDefault());
        ZonedDateTime inicioDiaSiguiente = diaObjetivo.plusDays(1).atStartOfDay(ZoneId.systemDefault());

        // 2) Buscar última salida del día objetivo (1,3,7)
        AcFichajes salidaMismoDia = null;
        for (AcFichajes f : lista) {
            int t = f.getAcTipoFichaje().getTipoFichaje();
            if ((t == 1 || t == 3 || t == 7) && isSameLocalDate(f.getHoraFichaje(), diaObjetivo)) {
                salidaMismoDia = f; // al estar ordenado, se irá quedando la última
            }
        }

        ZonedDateTime zSalida = null;

        if (salidaMismoDia != null) {
            zSalida = ZonedDateTime.ofInstant(salidaMismoDia.getHoraFichaje().toInstant(), ZoneId.systemDefault());
        } else {
            // 3) Si no hay salida ese día, buscar DESCONEXION_FORZOSA en el día siguiente
            AcFichajes salidaForzosa = null;
            for (AcFichajes f : lista) {
                int t = f.getAcTipoFichaje().getTipoFichaje();
                if (t == TIPO_DESCONEXION_FORZOSA) {
                    ZonedDateTime z = ZonedDateTime.ofInstant(f.getHoraFichaje().toInstant(), ZoneId.systemDefault());
                    if (!z.isBefore(inicioDiaSiguiente)) {
                        salidaForzosa = f;
                        break; // primera forzosa a partir de las 00:00 del día siguiente
                    }
                }
            }

            if (salidaForzosa != null) {
                zSalida = ZonedDateTime.ofInstant(salidaForzosa.getHoraFichaje().toInstant(), ZoneId.systemDefault());
            } else {
                // 4) Si no hay salida ni forzosa, cerramos a fin de día (00:00 del día siguiente)
                zSalida = inicioDiaSiguiente;
            }
        }

        long segundos = ChronoUnit.SECONDS.between(zEntrada, zSalida);
        if (segundos < 0) segundos = 0;

        // Si quieres asegurarte de que en cut-off quede EXACTAMENTE en 18h
        // (solo si la salida usada es la forzosa o el cierre al fin de día)
        segundos = Math.min(segundos, cutOffThresholdHours * 3600L);

        int estado = ESTADO_FICHAJE_VALIDO;

        // Si no había salida real ese día, podrías marcar incongruente, pero para cut-off
        // interesa mantenerlo como válido porque estamos cerrando de manera controlada.
        // Si quieres marcar un estado específico, puedes hacerlo aquí.

        return Pair.of(estado, (int) segundos);
    }

    private boolean isSameLocalDate(Date date, LocalDate day) {
        if (date == null || day == null) return false;
        LocalDate d = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return d.equals(day);
    }


    private NotificationType getNotificationType(long timeDifferenceInSeconds) {
        long firstThresholdMin = firstNotificationThresholdHours * 3600L;
        long firstThresholdMax = firstThresholdMin + 3600L - 1;   // 10:59:59

        long secondThresholdMin = secondNotificationThresholdHours * 3600L;
        long secondThresholdMax = secondThresholdMin + 3600L - 1; // 16:59:59

        long cutOffThresholdMin = cutOffThresholdHours * 3600L;
        long cutOffThresholdMax = cutOffThresholdMin + 3600L - 1; // 18:59:59

        if (timeDifferenceInSeconds >= firstThresholdMin && timeDifferenceInSeconds <= firstThresholdMax) {
            return NotificationType.FIRST;
        } else if (timeDifferenceInSeconds >= secondThresholdMin && timeDifferenceInSeconds <= secondThresholdMax) {
            return NotificationType.SECOND;
        } else if (timeDifferenceInSeconds >= cutOffThresholdMin && timeDifferenceInSeconds <= cutOffThresholdMax) {
            return NotificationType.CUT_OFF;
        }

        return null;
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

    private void guardarHorasTotalesEnHistorico(AcFichajesHorasTotales actual) {
        if (actual == null || actual.getIdFichajeHorasTotales() == null) {
            return;
        }

        AcFichajesHorasTotalesH h = new AcFichajesHorasTotalesH();

        h.setIdFichajeHorasTotales(actual.getIdFichajeHorasTotales());
        h.setIdCiaEmpleado(actual.getIdCiaEmpleado());
        h.setFechaJornada(actual.getFechaJornada());
        h.setTiempoTotal(actual.getTiempoTotal());
        h.setEstado(actual.getIdEstado());

        acHorasTotalesHRepository.save(h);
    }

}

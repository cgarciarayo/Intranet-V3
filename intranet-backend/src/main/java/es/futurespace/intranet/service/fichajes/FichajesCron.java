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

        int tiempoTotalSeg;

        if (listaFichajes.isEmpty()) {
            // Misma lógica que saveEmpleadosXDia
            if (ultimoFichajeDiaAnterior(fechaPuntero, idCiaEmpleado)
                    .getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)) {
                horasTotales.setIdEstado(ESTADO_FICHAJE_INCONGRUENTE);
                tiempoTotalSeg = 86399; // 23:59:59
            } else {
                horasTotales.setIdEstado(ESTADO_FICHAJE_VALIDO);
                tiempoTotalSeg = 0;
            }
        } else {
            Pair<Integer, Integer> estadoHoras = calculoTiempoTrabajado(listaFichajes);

            // Marcamos como "modificado usuario"
            horasTotales.setIdEstado(ESTADO_FICHAJE_MODIFICADO_USUARIO);

            tiempoTotalSeg = estadoHoras.getSecond();
        }

        // ✅ RESTAR descanso_manual (si existe) ANTES de guardar
        tiempoTotalSeg = aplicarDescansoManualEnSegundos(horasTotales, tiempoTotalSeg);
        horasTotales.setTiempoTotal(tiempoTotalSeg);

        acHorasTotalesRepository.save(horasTotales);
    }

    private void guardarHorasTotalesEnHistorico(AcFichajesHorasTotales actual) {
        if (actual == null || actual.getIdFichajeHorasTotales() == null) {
            return;
        }
        AcFichajesHorasTotalesH h = new AcFichajesHorasTotalesH();
        h.setIdFichajeHorasTotales(actual.getIdFichajeHorasTotales());
        h.setIdCiaEmpleado(actual.getIdCiaEmpleado());
        h.setFechaJornada(actual.getFechaJornada());
        Integer tiempo = actual.getTiempoTotal();
        h.setTiempoTotal(tiempo != null ? tiempo : 0);
        Integer estado = actual.getIdEstado();
        h.setEstado(estado != null ? estado : ESTADO_FICHAJE_MODIFICADO_USUARIO);
        acHorasTotalesHRepository.save(h);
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

            int tiempoTotalSeg;

            if (listaFichajes.isEmpty()) {
                if (ultimoFichajeDiaAnterior(fechaPuntero, idCiaEmpleado)
                        .getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)) {
                    horasTotales.setIdEstado(ESTADO_FICHAJE_INCONGRUENTE);
                    tiempoTotalSeg = 86399; // 23:59:59
                } else {
                    horasTotales.setIdEstado(ESTADO_FICHAJE_VALIDO);
                    tiempoTotalSeg = 0;
                }
            } else {
                Pair<Integer, Integer> estadoHoras = calculoTiempoTrabajado(listaFichajes);
                horasTotales.setIdEstado(estadoHoras.getFirst());
                tiempoTotalSeg = estadoHoras.getSecond();
            }

            // ✅ RESTAR descanso_manual si está informado en el registro
            tiempoTotalSeg = aplicarDescansoManualEnSegundos(horasTotales, tiempoTotalSeg);
            horasTotales.setTiempoTotal(tiempoTotalSeg);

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

    // 19:00 - primer aviso
    @Scheduled(cron = "${fichajes.cronTiempoProlongadoPrimerAviso}") // "0 0 19 * * *"
    public void cronTiempoProlongadoPrimerAviso() {
        runDailyCheck(NotificationType.FIRST);
    }

    // 21:00 - segundo aviso
    @Scheduled(cron = "${fichajes.cronTiempoProlongadoSegundoAviso}") // "0 0 21 * * *"
    public void cronTiempoProlongadoSegundoAviso() {
        runDailyCheck(NotificationType.SECOND);
    }

    // 23:55 - cierre forzoso (sin correo)
    @Scheduled(cron = "${fichajes.cronTiempoProlongadoCierreForzoso}") // "0 55 23 * * *"
    public void cronTiempoProlongadoCierreForzoso() {
        runDailyCheck(NotificationType.CUT_OFF);
    }

    private void runDailyCheck(NotificationType type) {
        log.info(LogConstants.LOG_CRON_CHECK_LOG, USER_LOGGED);
        List<EmEmpleados> activos = empleadosRepository.getAllActiveEmployees();
        if (activos == null || activos.isEmpty()) {
            log.warn("No se encontraron empleados activos.");
            return;
        }
        log.info("Número de empleados activos encontrados: {}", activos.size());
        for (EmEmpleados empleado : activos) {
            if (empleado == null) {
                log.warn("Empleado nulo encontrado en la lista.");
                continue;
            }
            try {
                processEmpleadoForDailyCut(empleado, type);
            } catch (Exception e) {
                log.error("Error procesando empleado idCiaEmpleado={} tipo={}. Error: {}",
                        empleado.getIdCiaEmpleado(), type, e.getMessage(), e);
            }
        }
        log.info(LogConstants.LOG_CRON_FINISH, USER_LOGGED);
    }

    private void processEmpleadoForDailyCut(EmEmpleados empleado, NotificationType type) {
        Integer idCiaEmpleado = empleado.getIdCiaEmpleado();
        Integer online = ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia();
        AcFichajes entradaAbierta = acFichajesRepository.findEntradaAbiertaOnline(idCiaEmpleado, online);
        if (entradaAbierta == null) {
            log.debug("No hay entrada abierta ONLINE para idCiaEmpleado={}", idCiaEmpleado);
            return;
        }
        ZonedDateTime lastFichajeDateTime =
                ZonedDateTime.ofInstant(entradaAbierta.getHoraFichaje().toInstant(), ZoneId.systemDefault());
        switch (type) {
            case FIRST:
            case SECOND:
                sendDailyWarningEmail(empleado, lastFichajeDateTime);
                break;
            case CUT_OFF:
                forceDisconnectWithoutEmailIfStillOpen(empleado);
                break;
        }
    }

    private void sendDailyWarningEmail(EmEmpleados empleado, ZonedDateTime lastFichajeDateTime) {
        try {
            String today = ZonedDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String mensaje = "Tiempo prolongado de conexión, a las 23:55 del día " + today +
                             " se le cerrará forzosamente el fichaje";

            emailService.cronFichajesOvertime(USER_LOGGED, empleado, 0, today);
            log.info("Aviso enviado a empleado={} (entrada abierta desde {})",
                    empleado.getIdCiaEmpleado(), lastFichajeDateTime);
        } catch (Exception e) {
            log.error("Error enviando aviso diario empleado={}. Error: {}",
                    empleado.getIdCiaEmpleado(), e.getMessage(), e);
        }
    }

    /**
     * Cierra solo si a la hora del cron sigue existiendo entrada abierta.
     * Re-consulta para evitar duplicados si el cron se dispara dos veces.
     */
    private void forceDisconnectWithoutEmailIfStillOpen(EmEmpleados empleado) {
        Integer idCiaEmpleado = empleado.getIdCiaEmpleado();
        Integer online = ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia();
        AcFichajes entradaAbierta = acFichajesRepository.findEntradaAbiertaOnline(idCiaEmpleado, online);
        if (entradaAbierta == null) {
            log.info("A las 23:55 ya no hay entrada abierta para empleado={}. No se cierra.", idCiaEmpleado);
            return;
        }
        ZonedDateTime currentDateTime = ZonedDateTime.now();

        AcFichajes nuevaDesconexion = new AcFichajes();
        nuevaDesconexion.setIdCiaEmpleado(idCiaEmpleado);
        nuevaDesconexion.setHoraFichaje(Date.from(currentDateTime.toInstant()));

        AcTipoFichaje tipoFichajeForzosa = new AcTipoFichaje();
        tipoFichajeForzosa.setTipoFichaje(TipoFichajesEnum.DESCONEXION_FORZOSA.getIdTipoFichaje());
        nuevaDesconexion.setAcTipoFichaje(tipoFichajeForzosa);

        AcTipoProcedencia tipoProcedencia = new AcTipoProcedencia();
        tipoProcedencia.setIdProcedencia(ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia());
        nuevaDesconexion.setAcTipoProcedencia(tipoProcedencia);

        acFichajesRepository.save(nuevaDesconexion);

        log.info("Desconexión forzosa creada para empleado={} a las {}",
                idCiaEmpleado, currentDateTime);
    }



    private int aplicarDescansoManualEnSegundos(AcFichajesHorasTotales horasTotales, int tiempoTotalSegundos) {

        if (horasTotales == null) return Math.max(tiempoTotalSegundos, 0);

        Integer descansoSeg = null;
        try {
            // Ajusta el getter al nombre real de tu entity
            descansoSeg = horasTotales.getDescansoManual(); // INT segundos
        } catch (Exception ignored) {
            descansoSeg = null;
        }

        int d = (descansoSeg == null ? 0 : Math.max(0, descansoSeg));

        int finalSeg = tiempoTotalSegundos - d;
        return Math.max(finalSeg, 0);
    }


}

package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.repository.fichajes.AcMantenimientoFichajesRepository;
import es.futurespace.intranet.repository.fichajes.GestionTarjetasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.enums.ValoresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import es.futurespace.intranet.utils.mail.MailSender;
import javafx.util.Pair;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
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
import java.util.*;

import static es.futurespace.intranet.utils.Constants.*;
import static es.futurespace.intranet.utils.definitions.MailConstants.*;

//TODO sustituir etiqueta Controller por Service cuando se termine la clase
@Controller
public class FichajesCron {


    private static final Logger log = FsLogManager.getLogger(FichajesCron.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String USER_LOGGED = "FUTURE SPACE";
    private static final Integer USER_UIDCIA = 0;
    private static final String ENV_MAIL_RRHH = "mail.rrhh";

 /*   @Autowired
    private GestionSinronizacionTarjetas gestionSincronizacionTarjetas;*/

    private final AcFichajesRepository acFichajesRepository;

    private final AcHorasTotalesRepository acHorasTotalesRepository;

    private final AcMantenimientoFichajesRepository acMantenimientoFichajesRepository;

    private final EmpleadosService empleadosService;

    private final EmpleadosRepository empleadosRepository;

    private final GestionTarjetasRepository gestionTarjetasRepository;

    private final GestionTarjetasService gestionTarjetasService;

    private final Environment env;

    private final ValoresRepository valoresRepository;

    private final MailSender mailSender;

    private final EmailService emailService;


    @Autowired
    public FichajesCron(EmpleadosService empleadosService,
                        AcHorasTotalesRepository acHorasTotalesRepository,
                        AcFichajesRepository acFichajesRepository,
                        EmpleadosRepository empleadosRepository,
                        GestionTarjetasRepository gestionTarjetasRepository,
                        GestionTarjetasService gestionTarjetasService,
                        Environment env,
                        ValoresRepository valoresRepository,
                        AcMantenimientoFichajesRepository acMantenimientoFichajesRepository,
                        @Qualifier("smtpMailSender") MailSender mailSender, EmailService emailService){
        this.acFichajesRepository = acFichajesRepository;
        this.acHorasTotalesRepository = acHorasTotalesRepository;
        this.empleadosService = empleadosService;
        this.empleadosRepository = empleadosRepository;
        this.gestionTarjetasRepository = gestionTarjetasRepository;
        this.gestionTarjetasService = gestionTarjetasService;
        this.env = env;
        this.valoresRepository = valoresRepository;
        this.acMantenimientoFichajesRepository = acMantenimientoFichajesRepository;
        this.mailSender = mailSender;
        this.emailService = emailService;
    }

    private final static Integer ESTADO_CONECTADO = 0;
    private final static Integer ESTADO_DESCONECTADO = 1;
    private final static Integer ESTADO_PRIMERO = -1;

    private final static Integer MANTENIMIENTO_FICHAJES_HORAS_TOTALES = 0;
    private final static Integer MANTENIMIENTO_FICHAJES_VOLCADO_FICHAJES = 1;

    private enum TipoConexionEnum {
        FICHAJE_ONLINE(0),
        TARJETA(1),
        DOBLE(2);
        int idTipoConexion;

        TipoConexionEnum(int idTipoConexion) {
            this.idTipoConexion = idTipoConexion;
        }
    }

    private enum OrigenRaspBerry {
        OFICINA_MADRID(0,"Oficina Madrid" ,"AccessControll.madrid"),
        CPD(1,"CPD","AccessControll.CPD"),
        ALMACEN(2, "Almacen", "AccessControll.Almacen");
        int idOrigenRaspBerry;
        String property;
        String nombre;

        OrigenRaspBerry(int idOrigenRaspBerry, String nombre, String property){
            this.idOrigenRaspBerry = idOrigenRaspBerry;
            this.nombre = nombre;
            this.property = property;
        }

        public int getIdOrigenRaspBerry() {
            return idOrigenRaspBerry;
        }

        public String getProperty() {
            return property;
        }

        public String getNombre() {
            return nombre;
        }
    }

    /*Crons de traida de datos de fichajes*/

    /*
     * Crones que se traen los fichajes del CPD a la base de datos de la Intranet
     * CPD -> 6:04 AM todos los dias
     * Almacen -> 6:03 AM todos los dias
     * Oficina Madrid -> 6:02 AM todos los dias
     */

    /**
     * Cron fichajes del CPD
     */
    //@Scheduled(cron = "0 * * * * *")
    //@Scheduled(cron = "${batch.datos.sincronizacionFichajesCPD}")
    public void getFichajesCPD(){
        getDatosSincronizacionBatch(OrigenRaspBerry.CPD);
    }

    /**
     * Cron Fichajes del Almacen
     */
    //@Scheduled(cron = "1 * * * * *")
    //@Scheduled(cron = "${batch.datos.sincronizacionFichajesAlmacen}")
    public void getFichajesAlmacen(){
        getDatosSincronizacionBatch(OrigenRaspBerry.ALMACEN);
    }

    /**
     * Cron Fichajes de la oficina de Madrid
     */
    //@Scheduled(cron = "2 * * * * *")
    //@Scheduled(cron = "${batch.datos.sincronizacionFichajes}")
    public void getFichajesMadrid(){
        getDatosSincronizacionBatch(OrigenRaspBerry.OFICINA_MADRID);
    }

    //TODO Revisar método sin refactorizar
    public void getDatosSincronizacionBatch(OrigenRaspBerry origenRaspBerry) {
        /* CODIGO MAGICAMENTE ARREGLADO ASI QUE NO SE TOCA *//*
        log.info("Comienza la migracion de fichajes diario de {}", origenRaspBerry.getNombre());
        List<Long> peticionesDiarias = new ArrayList<>();
        // Semanas para traerse del batch, actualmente se trae la totalidad del dato que se establece en el batch
        // 20 semanas es lo que hay en la base de datos mas reciente (a fecha 13/03/2020)
        // 71 semanas es lo que hay en la base de datos antigua

            Calendar diario = Calendar.getInstance();
            java.util.Date date = new java.util.Date();
            diario.setTime(date);
            diario.set(Calendar.HOUR_OF_DAY, 0);
            diario.set(Calendar.MINUTE, 0);
            diario.set(Calendar.SECOND, 0);
            diario.set(Calendar.MILLISECOND, 0);
            diario.add(Calendar.DAY_OF_WEEK, -1);
            long fechaPeticion = diario.getTimeInMillis();
            log.info("Nos traemos desde el timestamp: " + fechaPeticion);
            log.info("Pidiendo datos desde la fecha: " + new java.sql.Date(fechaPeticion));

            //Conseguir los datos de la base de datos de Javi
            Calendar calendar = Calendar.getInstance();
            Long fechaBatch = fechaPeticion / 1000L; // Antes habia un 100L y daba fallo
            calendar.setTime(new java.sql.Date(fechaBatch));
            ResponseEntity<String> response = gestionSincronizacionTarjetas.obtenerFichajes(calendar, origenRaspBerry.getProperty());

            Object obj;
            JSONArray data = null;
            if (response.getBody() != null) { // Si se ha traido dato, si el dato no existe pero no hay error el array de datos viene vacio
                try {
                    obj = new JSONParser().parse(response.getBody());
                    JSONObject jo = (JSONObject) obj;
                    data = (JSONArray) jo.get("data");
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                log.info("Llamada a sincronizar trajetas OK");

                List<AcFichajes> listaTarjetas = new ArrayList<>();

                for( Object tarjeta:data){
                    int idEmpleado = Integer.parseInt(((JSONObject) tarjeta).get("idEmpleado").toString());
                    int puerta = Integer.parseInt(((JSONObject) tarjeta).get("puerta").toString());
                    long tiempo = Long.parseLong(((JSONObject) tarjeta).get("ts").toString());
                    tiempo = tiempo * 1000;
                    java.util.Date ts = new java.util.Date(tiempo);

                    String card = null;
                    if(((JSONObject) tarjeta).get("card") != null){
                        card = (String) ((JSONObject) tarjeta).get("card");
                    }
                    AcFichajes fichaje= new AcFichajes();

                    // We set the origin
                    switch (origenRaspBerry){
                        case OFICINA_MADRID:
                            fichaje.setAcTipoProcedencia(new AcTipoProcedencia(ProcedenciaEnum.MADRID.getIdProcedencia()));
                            break;
                        case CPD:
                            fichaje.setAcTipoProcedencia(new AcTipoProcedencia(ProcedenciaEnum.CPD.getIdProcedencia()));
                            break;
                        case ALMACEN:
                            fichaje.setAcTipoProcedencia(new AcTipoProcedencia(ProcedenciaEnum.ALMACEN.getIdProcedencia()));
                            break;
                    }

                    //We set the id, if the recieved id is -1, it means the Rasp didnt recognize
                    if(idEmpleado == -1){
                        idEmpleado = empleadosService.getIdEmpleadoByTarjeta(card);
                    }
                    fichaje.setAcTipoFichaje(new AcTipoFichaje(puerta));
                    fichaje.setHoraFichaje(ts);
                    fichaje.setIdCiaEmpleado(idEmpleado);
                    fichaje.setTarjeta(card);
                    listaTarjetas.add(fichaje);
                }


                if (!listaTarjetas.isEmpty()) {
                    log.info("Llamamos al guardado en base de datos");
                    //Guardar esos datos en la base de datos
                    acFichajesRepository.saveAll(listaTarjetas);
                    log.info("Guardado en base de datos OK");

                } else{
                    log.info("La peticion con TS: " + fechaPeticion + " no ha fallado pero no ha traido dato");
                }
            } else {
                log.info("La peticion con TS: " + fechaPeticion + " Ha fallado, servidor caido u otro fallo");
            }
            // End


        // Hasta aqui solo hemos gestionado cuantos elementos del batch cogemos
        log.info("FIN DE LA TRANSFERENCIA DE DATOS DE FICHAJE");*/
    }

    /**
     * Métod0 que calcula las horas totales de los empleados que han fichado desde la última vez que se ejecutó este
     * mismo métod0
     */
    @Scheduled(cron = "${fichajeCalculoHorasTotal}")
    public void fichajesCalculoHorasTotal(){
        log.info("[{}] Inicio cálculo de horas totales", FichajesCron.class.getSimpleName());

        // Establezco la fecha de ejecución del CRON y la convierto a Date
        LocalDateTime ldtHoy = LocalDate.now().atStartOfDay();

        // Obtengo la fecha del último registro de cálculo de horas
        AcMantenimientoFichajes mantenimientoFichajes = acMantenimientoFichajesRepository.findMantenimientoById(MANTENIMIENTO_FICHAJES_HORAS_TOTALES);
        Date dateUltimoRegistro = mantenimientoFichajes.getFechaRegistro();

        // Convierto a LocalDateTime la fecha del último registro para poder incrementar en días su valor
        LocalDateTime ldFechaPuntero = dateUltimoRegistro.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

        while(ldFechaPuntero.isBefore(ldtHoy)){

            // Obtengo la lista de todos los empleados
            List<EmEmpleados> listaEmpleados = empleadosRepository.getAllActiveEmployeesOnDateRangeLimited(java.sql.Date.
                        valueOf(ldFechaPuntero.toLocalDate()), java.sql.Date.valueOf(ldFechaPuntero.plusDays(1).toLocalDate()));

            // Paso las fechas del último registro y del día siguiente
            saveEmpleadosXDia(ldFechaPuntero, listaEmpleados);

            // Incremento el día del último registro y del día posterior al último registro
            ldFechaPuntero = ldFechaPuntero.plusDays(1);

            // actualizar la fecha de ldPuntero con la fecha de hoy a las 00:00 que es hasta donde se han calculado las horas totales
            Date fechaMantenimiento = java.util.Date.from(ldFechaPuntero.atZone(ZoneId.systemDefault()).toInstant());
            acMantenimientoFichajesRepository.update(fechaMantenimiento, MANTENIMIENTO_FICHAJES_HORAS_TOTALES);
        }
    }

    /**
     * Métod0 que guarda para cada empleado de la listaIdsCia el cálculo de horas totales correspondiente a la
     * fechaPuntero
     * @param fechaPuntero Fecha de fichajes
     * @param listaEmpleados lista de empleados que ficharon el dia fechaPuntero
     */
    private void saveEmpleadosXDia(LocalDateTime fechaPuntero, List<EmEmpleados> listaEmpleados){

        for(EmEmpleados empleado : listaEmpleados){
            List<AcFichajes> listaFichajes = acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(
                                                    java.util.Date.from(fechaPuntero.atZone(ZoneId.systemDefault()).toInstant())
                                                    , java.util.Date.from(fechaPuntero.plusDays(1).atZone(ZoneId.systemDefault()).toInstant())
                                                    , empleado.getIdCiaEmpleado());

            AcFichajesHorasTotales horasTotales = new AcFichajesHorasTotales();
            horasTotales.setFechaJornada(java.util.Date.from(fechaPuntero.atZone(ZoneId.systemDefault()).toInstant()));
            horasTotales.setIdCiaEmpleado(empleado.getIdCiaEmpleado());

            if(listaFichajes.isEmpty()){
                if (ultimoFichajeDiaAnterior(fechaPuntero, empleado.getIdCiaEmpleado()).getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)){
                    horasTotales.setEstado("Incongruente");
                    horasTotales.setTiempoTotal(86399); // 23:59:59
                } else {
                    horasTotales.setEstado("Válido");
                    horasTotales.setTiempoTotal(0); // 23:59:59
                }
            } else {
                Pair<String, Integer> estadoHoras = calculoTiempoTrabajado(listaFichajes);
                horasTotales.setEstado(estadoHoras.getKey());
                horasTotales.setTiempoTotal(estadoHoras.getValue());
            }


            acHorasTotalesRepository.save(horasTotales);
        }
    }

    /**
     * Métod0 que realiza el cálculo de horas trabajadas a partir de una lista con los fichajes realizados por un
     * empleado en un día
     * @param listaFichajesEmpleado lista de objetos tipo AcFichajes con los fichajes realizados por un empleado en un día
     * @return nùmero de horas totales trabajadas
     */
    private Pair<String, Integer> calculoTiempoTrabajado(List<AcFichajes> listaFichajesEmpleado){
        Pair <String, Integer> result;
        Integer tipoFichaje = ESTADO_PRIMERO;
        String estado = "";
        Integer procedenciaFichaje = ESTADO_PRIMERO;
        long inicioJornada = 0;
        long finJornada = 0;
        long tiempoTrabajado = 0;

        for(AcFichajes fichaje : listaFichajesEmpleado){

            if (fichaje.getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)) {
                inicioJornada = fichaje.getHoraFichaje().getTime();
                tipoFichaje = ESTADO_CONECTADO;
                procedenciaFichaje = fichaje.getAcTipoProcedencia().getIdOficina();
            } else {
                if (inicioJornada == 0) {
                    inicioJornada = java.util.Date.from(fichaje.getHoraFichaje().toInstant().atZone(ZoneId.systemDefault()).
                            toLocalDate().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()).getTime();
                    finJornada = fichaje.getHoraFichaje().getTime();
                    tiempoTrabajado += (finJornada - inicioJornada);
                    tipoFichaje = ESTADO_DESCONECTADO;
                    procedenciaFichaje = fichaje.getAcTipoProcedencia().getIdOficina();
                } else {
                    if (fichaje.getAcTipoProcedencia().getIdOficina().equals(procedenciaFichaje)){
                        if (fichaje.getAcTipoFichaje().getTipoFichaje().equals(tipoFichaje)){
                            tiempoTrabajado += fichaje.getHoraFichaje().getTime() - finJornada;
                            finJornada = fichaje.getHoraFichaje().getTime();
                        } else {
                            finJornada = fichaje.getHoraFichaje().getTime();
                            tiempoTrabajado += (finJornada - inicioJornada);
                            tipoFichaje = ESTADO_DESCONECTADO;
                        }

                    } else {
                        estado = "No válido";
                    }
                }
            }
        }
        if (estado.equals("")){
            estado = "Válido";
        }
        // si el al finalizar, el estado se mantiene en conectado quiere decir que el empleado ha finalizado su jornada
        // conectado por lo que se debe contar el tiempo desde que se conectó hasta que acaba el día a las 00:00:00 del
        // día siguiente
        if(tipoFichaje.equals(ESTADO_CONECTADO)){
            long fin = java.util.Date.from(new Date(inicioJornada).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                    .plusDays(1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()).getTime();
            tiempoTrabajado += (fin - inicioJornada);
        }

        result = new Pair<>(estado, (int) tiempoTrabajado/1000);
        return result;
    }

    private AcFichajes ultimoFichajeDiaAnterior(LocalDateTime fechaPuntero, Integer idCiaEmpleado) {
        AcFichajes result;
        List<AcFichajes> fichajesList;
        int contadorDias = 0;
        do{
            fechaPuntero = fechaPuntero.minusDays(1);
            fichajesList = acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(
                    java.util.Date.from(fechaPuntero.atZone(ZoneId.systemDefault()).toInstant())
                    , java.util.Date.from(fechaPuntero.plusDays(1).atZone(ZoneId.systemDefault()).toInstant())
                    , idCiaEmpleado);
            contadorDias++;
        } while (fichajesList.isEmpty() && contadorDias < 3);

        if(contadorDias >= 3){
            result = new AcFichajes(-1, idCiaEmpleado, null, null, null, new AcTipoFichaje(ESTADO_DESCONECTADO, null));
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
    public void deleteExpiredTemporalCards(){
        log.info("Started cron for delete expired temporal cards");
        try{
            gestionTarjetasService.deleteExpiredTemporalCards(USER_LOGGED, USER_UIDCIA);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, USER_LOGGED, Utilities.printStackTrace(e));
        }
    }

    /**
     * Cron para eliminar de las rasp las tarjetas de los empleados que han sido dados de baja
     */
    @Scheduled(cron = "${fichajes.gestionTarjetas.eliminarTarjetasEmpleadosBaja}")
    public void deleteDischargedEmployeeCards(){
        log.info("Started cron for delete discharged employees cards");
        try{
            gestionTarjetasService.deleteDischargedEmployeeCards(USER_LOGGED,USER_UIDCIA);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, USER_LOGGED, Utilities.printStackTrace(e));
        }
    }

    /**
     * Cron para comprobar que las tarjetas registradas en la tabla AC_TARJETAS tienen el mismo código que las tarjetas
     * almacenadas en las raspberrys
     */
    @Scheduled(cron = "${fichajes.gestionTarjetas.comprobacionTarjetasCoincidenV3yRasp}")
    public void checkRegisteredCards(){
        log.info("Started cron for check that the cards are correctly registered in the rapsberrys");
        try{
            gestionTarjetasService.checkRegisteredCards(USER_LOGGED,USER_UIDCIA);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, USER_LOGGED, Utilities.printStackTrace(e));
        }
    }

    ////////////////////////////////////////Crons gestion de fichajes///////////////////////////////////////////////////
    @Scheduled(cron = "${fichajes.volcadoDeFichajes}")
    public void getAccessLogsFromRaspberries(){
        log.info("Started cron for get access logs registered in the raspberries");
        try{
            gestionTarjetasService.getSignsFromRaspberriesAndSaveInDataBase(USER_UIDCIA,USER_LOGGED);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, USER_LOGGED, Utilities.printStackTrace(e));
        }
    }

    @Scheduled(cron = "${fichajes.comprobacionTiempoConexion}")
    public void checkConnectionTimeOfEmployees(){
        log.info("Started cron to check employee login time");

        List<EmEmpleados> listEmpleadosActivos = empleadosRepository.getAllActiveEmployees();
        AcFichajes lastFichajeOficina;
        AcFichajes lastFichajeOnline;
        AcFichajes firstFichajeOnlinePeriod;
        Date currentTimestamp = acFichajesRepository.getCurrentTimestamp();

        try{
            for (EmEmpleados empleado : listEmpleadosActivos){
                lastFichajeOficina = acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(
                        empleado.getIdCiaEmpleado(),empleado.getIdOficina());
                lastFichajeOnline = acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(
                        empleado.getIdCiaEmpleado(), ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia());

                //Si existe un fichaje en la oficina se envía a la función que comprueba el fichaje
                if (lastFichajeOficina != null && (lastFichajeOficina.getAcTipoFichaje().getTipoFichaje() ==
                        TipoFichajesEnum.CONEXION.getIdTipoFichaje())){
                    this.checkConnectionTime(lastFichajeOficina,empleado);
                }

                //Si existe un fichaje online se envía a la función que comprueba el fichaje
                if ((lastFichajeOnline != null) &&
                        (lastFichajeOnline.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje() ||
                        lastFichajeOnline.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.PAUSA.getIdTipoFichaje()))
                {
                    firstFichajeOnlinePeriod = acFichajesRepository.getFirstFichajeOfPeriod(empleado.getIdCiaEmpleado(),
                            ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia());
                    if (firstFichajeOnlinePeriod!=null){
                        this.checkConnectionTime(firstFichajeOnlinePeriod,empleado);
                    }else {
                        this.checkConnectionTime(lastFichajeOnline,empleado);
                    }
                }
            }
            acMantenimientoFichajesRepository.update(currentTimestamp,2);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE,USER_LOGGED,e.getClass().getSimpleName(),
                    e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE,USER_LOGGED, Utilities.printStackTrace(e));
        }

        log.info("Finished cron to check employee login time");
    }

    public int checkConnectionTime(@NotNull AcFichajes fichaje, @NotNull EmEmpleados empleado) {
        ZoneId currentZoneId = ZoneId.of(Objects.requireNonNull(env.getProperty("spring.server.timezone")));

        Date currentTimestamp = acFichajesRepository.getCurrentTimestamp();
        Date lastCheckTimestamp = acMantenimientoFichajesRepository.findMantenimientoById(2).getFechaRegistro();
        ZonedDateTime currentDateTime = ZonedDateTime.ofInstant(currentTimestamp.toInstant(), currentZoneId);
        ZonedDateTime lastFichajeDateTime;
        AcFichajes cutOfSign;
        AcTipoFichaje tipoFichajeForcedDisconnect = new AcTipoFichaje();
        tipoFichajeForcedDisconnect.setTipoFichaje(3);
        ZonedDateTime calculoAproximadoHoraCorteFichaje;

        String mailBody;
        String mailSubject;
        String emailManager = "";

        int n;

        int differenceOfCronChecksInSeconds = (int) ((currentTimestamp.getTime() - lastCheckTimestamp.getTime()) /1000 );

        int notificationThreshold = valoresRepository.findCtValoresValueById(
                ValoresEnum.UMBRAL_NOTIFICACION_CONEXION_PROLONGADA.getId());
        int notificationPeriod = valoresRepository.findCtValoresValueById(
                ValoresEnum.PERIODO_NOTIFICACION_CONEXION_PROLONGADA.getId());
        int cutOfConnectionThreshold = valoresRepository.findCtValoresValueById(
                ValoresEnum.UMBRAL_CORTE_CONEXION.getId());

        lastFichajeDateTime = ZonedDateTime.ofInstant(fichaje.getHoraFichaje().toInstant(),
                currentZoneId);
        if (empleado.getManager()!=null){
            emailManager = empleado.getManager().getEmail();
        }

        //Se calcula la hora aproximada de corte de fichaje y se pone el contador de minutos y segundos a 0 restando el
        //valor actual
        calculoAproximadoHoraCorteFichaje = lastFichajeDateTime.plusHours((long)cutOfConnectionThreshold+1);
        calculoAproximadoHoraCorteFichaje =  calculoAproximadoHoraCorteFichaje.minusMinutes(
                calculoAproximadoHoraCorteFichaje.getMinute());
        calculoAproximadoHoraCorteFichaje = calculoAproximadoHoraCorteFichaje.minusSeconds(
                calculoAproximadoHoraCorteFichaje.getSecond());

        //Diferencia de tiempo en horas entre la la hora del fichaje y la hora actual
        float differenceBetweenCheckAndCurrentTimestamp =
                (float)ChronoUnit.SECONDS.between(lastFichajeDateTime,currentDateTime)/(3600);


        //Se comprueba si la diferencia entre la hora de fichaje y la hora actual supera el umbral de corte
        if (differenceBetweenCheckAndCurrentTimestamp >= cutOfConnectionThreshold) {
            //No se indica la tarjeta por que es un fichaje que registra la maquina de forma forzosa
            cutOfSign = new AcFichajes();
            cutOfSign.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
            cutOfSign.setHoraFichaje(currentTimestamp);
            cutOfSign.setAcTipoProcedencia(fichaje.getAcTipoProcedencia());
            cutOfSign.setAcTipoFichaje(tipoFichajeForcedDisconnect);

            if (fichaje.getAcTipoProcedencia().getIdOficina()==0){
                log.info(CUT_OF_NOTIFICATION_ONLINE_SIGN,
                        USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());

                mailBody = String.format(CUT_OF_ONLINE_NOTIFICATION_BODY,
                        cutOfConnectionThreshold, calculoAproximadoHoraCorteFichaje.format(
                                DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES)));

                this.sendSignNotificationEmail(empleado.getEmail(),CUT_OF_ONLINE_NOTIFICATION_SUBJECT,mailBody);

                //Al manager se le envía un correo distinto
                mailSubject = String.format(CUT_OF_ONLINE_NOTIFICATION_TO_MANAGER_SUBJECT, empleado.getNombre() + " "
                        +empleado.getPrimerApellido() + " " +empleado.getSegundoApellido());
                mailBody = String.format(CUT_OF_ONLINE_NOTIFICATION_TO_MANAGER_BODY,
                        empleado.getNombre() + " " +empleado.getPrimerApellido() + " " +empleado.getSegundoApellido(),
                        empleado.getIdCiaEmpleado(), cutOfConnectionThreshold, calculoAproximadoHoraCorteFichaje.format(
                                DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES)));

                this.sendSignNotificationEmail(emailManager, mailSubject,mailBody);

            }else{
                log.info(CUT_OF_NOTIFICATION_OFFICE_SIGN,
                        USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
            }
            acFichajesRepository.save(cutOfSign);
        }
        //Si no es momento todavía de cortar la conexión se comprueba si hay que enviar la notificación
        //Se comprueba si la diferencia de tiempos no supera el umbral de notificación mas el periodo de ejecución del
        //cron para saber si esta es la primera notificación que se debe mandar
        else if ((differenceBetweenCheckAndCurrentTimestamp >= notificationThreshold)&&
                (differenceBetweenCheckAndCurrentTimestamp < notificationThreshold +
                        ((float)differenceOfCronChecksInSeconds/3600))) {

            if (fichaje.getAcTipoProcedencia().getIdOficina() == 0) {
                log.info(OVERTIME_NOTIFICATION_ONLINE_SIGN,
                        USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());

                mailBody = String.format(OVERTIME_ONLINE_NOTIFICATION_BODY,
                        notificationThreshold, calculoAproximadoHoraCorteFichaje
                                .format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES)));
                this.sendSignNotificationEmail(empleado.getEmail(), OVERTIME_ONLINE_NOTIFICATION_SUBJECT, mailBody);

            } else {
                log.info(OVERTIME_NOTIFICATION_OFFICE_SIGN,
                        USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
            }
        }
        else {
            //Si no es la primera notificación se comprueba si toca enviarla
            //Para decidir si toca enviar o no notificación se comprueba que se cumpla la siguiente
            //condición:
            //notificationThreshold + (n*notificationPeriod) <= differenceBetweenCheckAndCurrentTimestamp < notificationThreshold + (n*notificationPeriod) + (differenceOfCronChecksInSeconds/3600)
            //siendo n=1,2,3,... hasta que differenceBetweenCheckAndCurrentTimestamp supere el limite de corte de fichaje.
            //Esta condición solo funciona bien si notificationPeriod >= differenceOfCronChecksInSeconds,
            //siendo differenceOfCronChecksInSeconds el periodo de ejecución del cron que actualmente es de 1h
            n = 1;
            while (true) {
                if ((notificationThreshold +(n*notificationPeriod) <= differenceBetweenCheckAndCurrentTimestamp)&&
                        (differenceBetweenCheckAndCurrentTimestamp <
                                notificationThreshold +(n*notificationPeriod)+((float)differenceOfCronChecksInSeconds/3600))) {
                    if (fichaje.getAcTipoProcedencia().getIdOficina() == 0) {
                        log.info(OVERTIME_NOTIFICATION_ONLINE_SIGN_RESEND,
                                USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
                        mailBody = String.format(OVERTIME_ONLINE_NOTIFICATION_RESEND_BODY,
                                notificationThreshold, calculoAproximadoHoraCorteFichaje
                                        .format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_EMAIL_FICHAJES)));
                        this.sendSignNotificationEmail(empleado.getEmail(),OVERTIME_ONLINE_NOTIFICATION_RESEND_SUBJECT,
                                mailBody);
                    } else {
                        log.info(OVERTIME_NOTIFICATION_OFFICE_SIGN_RESEND,
                                USER_LOGGED, empleado.getIdCiaEmpleado(), fichaje.getHoraFichaje());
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

    /**
     * Método para enviar los correos de avisos relativos al cron de fichajes
     * @param emailEmpleado email del empleado que hay como destinatario
     * @param subject asunto del correo
     * @param body cuerpo del correo
     */
    private void sendSignNotificationEmail(String emailEmpleado, String subject, String body){
        try {

            //mailSender.send(emailEmpleado, "", subject, body);

            emailService.cronFichajes("CronNotice", emailEmpleado, subject, body);

        } catch (MessagingException messagingException) {
            log.error(ERROR_SENDING_EMAIL, USER_LOGGED, emailEmpleado);
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED,messagingException.getClass().getSimpleName(),
                    messagingException.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, USER_LOGGED,Utilities.printStackTrace(messagingException));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}



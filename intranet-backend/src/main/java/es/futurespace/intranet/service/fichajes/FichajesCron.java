package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.repository.fichajes.AcMantenimientoFichajesRepository;
import es.futurespace.intranet.repository.fichajes.GestionTarjetasRepository;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.*;

import static es.futurespace.intranet.utils.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_ERROR_RESPONSE;

//TODO sustituir etiqueta Controller por Service cuando se termine la clase
@Controller
public class FichajesCron {


    private static final Logger log = FsLogManager.getLogger(FichajesCron.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String CORRECTO = "Correcto";
    private static final String INCONGRUENTE = "Incongruente";
    private static final String NO_VALIDO = "No Valido";
    private static final String USER_LOGGED = "FUTURE SPACE";
    private static final Integer USER_UIDCIA = 0;

 /*   @Autowired
    private GestionSinronizacionTarjetas gestionSincronizacionTarjetas;*/

    private final AcFichajesRepository acFichajesRepository;

    private final AcHorasTotalesRepository acHorasTotalesRepository;

    @Autowired
    private AcMantenimientoFichajesRepository acMantenimientoFichajesRepository;

    private final EmpleadosService empleadosService;

    private final GestionTarjetasRepository gestionTarjetasRepository;

    private final GestionTarjetasService gestionTarjetasService;

    private final Environment env;


    @Autowired
    public FichajesCron(EmpleadosService empleadosService, AcHorasTotalesRepository acHorasTotalesRepository,
                        AcFichajesRepository acFichajesRepository, GestionTarjetasRepository gestionTarjetasRepository,
                        GestionTarjetasService gestionTarjetasService, Environment env){
        this.acFichajesRepository = acFichajesRepository;
        this.acHorasTotalesRepository = acHorasTotalesRepository;
        this.empleadosService = empleadosService;
        this.gestionTarjetasRepository = gestionTarjetasRepository;
        this.gestionTarjetasService = gestionTarjetasService;
        this.env = env;
    }

    private final static Integer ESTADO_CONECTADO = 0;
    private final static Integer ESTADO_DESCONECTADO = 1;
    private final static Integer ESTADO_PAUSA = 2;
    private final static Integer ESTADO_ERROR = -1;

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

    @Scheduled(cron = "${fichajeCalculoHorasTotal}")
    private void newfichajesCalculoHorasTotal(){
        log.info("[{}]Inicio cálculo de horas totales", FichajesCron.class.getSimpleName());

        // Establezco la fecha de ejecución del CRON y la convierto a Date
        LocalDate ldtHoy = LocalDate.now();

        // Obtengo la fecha del último registro de cálculo de horas
        AcMantenimientoFichajes mantenimientoFichajes = acMantenimientoFichajesRepository.getOne(MANTENIMIENTO_FICHAJES_HORAS_TOTALES);
        java.sql.Date dateUltimoRegistro = mantenimientoFichajes.getFechaRegistro();

        // Convierto a LocalDateTime la fecha del último registro para poder incrementar en días su valor
        LocalDate ldFechaPuntero = dateUltimoRegistro.toLocalDate().plusDays(1);

        while(ldFechaPuntero.isBefore(ldtHoy)){

            // Paso las fechas del último registro y del día siguiente
            List<Integer> listaIdsCia = acFichajesRepository.getDisctinctIdsEmpleadosCia(java.sql.Date.valueOf(ldFechaPuntero));
            saveEmpleadosXDia(ldFechaPuntero, listaIdsCia);

            // Incremento el día del último registro y del día posterior al último registro
            ldFechaPuntero = ldFechaPuntero.plusDays(1);
        }
        acMantenimientoFichajesRepository.update(java.sql.Date.valueOf(ldFechaPuntero.minusDays(1)), MANTENIMIENTO_FICHAJES_HORAS_TOTALES);
    }

    /**
     * Métod0 que guarda para cada empleado de la listaIdsCia el cálculo de horas totales correspondiente a la
     * fechaPuntero
     * @param fechaPuntero Fecha de fichajes
     * @param listaIdsCia lista de empleados que ficharon el dia fechaPuntero
     */
    private void saveEmpleadosXDia(LocalDate fechaPuntero, List<Integer> listaIdsCia){
        for(Integer idCiaEmpleado : listaIdsCia){
            List<AcFichajes> listaFichajes = acFichajesRepository.getFichajesByFechasAndIdCiaEmpleadoOnlyOffice(
                    java.sql.Date.valueOf(fechaPuntero.plusDays(1)), java.sql.Date.valueOf(fechaPuntero), idCiaEmpleado);

            AcFichajesHorasTotales horasTotales = new AcFichajesHorasTotales();
            horasTotales.setFechaJornada(java.sql.Date.valueOf(fechaPuntero));
            horasTotales.setIdCiaEmpleado(idCiaEmpleado);
            horasTotales.setTiempoTotal(calculoTiempoTrabajado(listaFichajes));
            acHorasTotalesRepository.saveAndFlush(horasTotales);
        }
    }

    /**
     * Métod0 que realiza el cálculo de horas trabajadas a partir de una lista con los fichajes realizados por un
     * empleado en un día
     * @param listaFichajesEmpleado lista de objetos tipo AcFichajes con los fichajes realizados por un empleado en un día
     * @return nùmero de horas totales trabajadas
     */
    private Integer calculoTiempoTrabajado(List<AcFichajes> listaFichajesEmpleado){
        Integer estadoFichaje = ESTADO_DESCONECTADO;
        long inicioJornada = 0;
        long tiempoTrabajado = 0;

        for(AcFichajes fichaje : listaFichajesEmpleado){

            // TODO: Luis - Pendiente de definir
            if (!estadoFichaje.equals(ESTADO_ERROR)) {
                if (fichaje.getAcTipoFichaje().getTipoFichaje().equals(estadoFichaje)){
                    estadoFichaje = ESTADO_ERROR;
                } else {
                    if (fichaje.getAcTipoFichaje().getTipoFichaje().equals(ESTADO_CONECTADO)){
                        inicioJornada = fichaje.getHoraFichaje().getTime();
                        estadoFichaje = ESTADO_CONECTADO;
                    } else {
                        tiempoTrabajado += (fichaje.getHoraFichaje().getTime() - inicioJornada);
                        estadoFichaje = ESTADO_DESCONECTADO;
                    }
                }
            } else tiempoTrabajado = 0;
        }

        return (int) tiempoTrabajado/1000;
    }
/*
    //@Scheduled(cron = "${fichajeCalculoHorasTotal}")
    //@Scheduled(cron = "0 25 9 * * *")
    public void fichajesCalculoHorasTotal() {
        log.info("[{}] Inicio de calculo de horas totales de los fichajes traidos ayer",
                FichajesCron.class.getSimpleName());
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 1);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        Date hoy = cal.getTime();
        cal.add(Calendar.DAY_OF_YEAR, -1);
        Date ayer = cal.getTime();


        //First we retrieve the (distinct) ids of the employees who clocked from fechaInicio to the actual date
        List<Integer> listaIdsCias = acFichajesRepository.getDisctinctIdsEmpleadosCia(ayer);

        //Then we take the days between fechaInicio and the actual date

        java.util.Date fechaEntrada = null;
        java.util.Date fechaEntradaAnterior = null;
        java.util.Date fechaSalidaAnterior = null;
        java.util.Date fechaSalida = null;
        int horasEnSegundos = 0;
        int tipoConexionOnline;
        int tipoConexionTarjeta;
        boolean entrada = false;
        String estado = null;
        TipoConexionEnum tipoConexion;
        boolean primeraEntrada;
        boolean entradasSeguidas;
        boolean entradaAux;


        for (Integer idCiaEmpleado : listaIdsCias) {
            entrada = false;
            tipoConexionOnline = 0;
            tipoConexionTarjeta = 0;

            log.info("[{}] Recopilando fichajes del id {}", FichajesCron.class.getSimpleName(),
                    idCiaEmpleado);
            List<AcFichajes> acFichajesList = acFichajesRepository.getFichajesByFechasAndIdCiaEmpleadoOnlyOffice(ayer,
                    hoy, idCiaEmpleado);
            if (!acFichajesList.isEmpty()) {
                int longitud = acFichajesList.size();
                log.info("[{}] El id {} tiene {} fichajes a partir de la fecha {}", FichajesCron.class.getSimpleName(),
                        idCiaEmpleado, acFichajesList.size(), ayer);
                // Ordered by date in DESC order, implies the first acFichaje (last clock of the user) should be of clocking out
                // Otherwise is invalid and not considered in the adding

                if (acFichajesList.get(0).getAcTipoFichaje().getTipoFichaje()
                        == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()) {

                    for (AcFichajes acFichaje : acFichajesList) {
                        if (acFichaje.getAcTipoProcedencia().getIdOficina()
                                == ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia())
                            tipoConexionOnline++;
                        if (acFichaje.getAcTipoProcedencia().getIdOficina()
                                == ProcedenciaEnum.MADRID.getIdProcedencia())
                            tipoConexionTarjeta++;

                    }
                    // We determine if the connections are only online, only from card or both
                    if (longitud == tipoConexionOnline)
                        tipoConexion = TipoConexionEnum.FICHAJE_ONLINE;
                    else if (longitud == tipoConexionTarjeta)
                        tipoConexion = TipoConexionEnum.TARJETA;
                    else
                        tipoConexion = TipoConexionEnum.DOBLE;

                    switch (tipoConexion) {
                        case FICHAJE_ONLINE:
                            if (acFichajesList.get(0).getAcTipoFichaje().getTipoFichaje()
                                    == TipoFichajesEnum.CONEXION.getIdTipoFichaje())
                                entrada = true;
                            for (AcFichajes acFichaje : acFichajesList) {
                                //We loop through the clocks of the user
                                int tipoFichaje = acFichaje.getAcTipoFichaje().getTipoFichaje();

                                if (tipoFichaje == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                        && entrada) { //We store the clock out
                                    fechaEntrada = acFichaje.getHoraFichaje();
                                    entrada = false;
                                }

                                if (tipoFichaje == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                        && !entrada) { //We store the clock in
                                    fechaSalida = acFichaje.getHoraFichaje();
                                    entrada = true;
                                }

                                //We first check the hours arent null (invalid connections)
                                if (fechaSalida != null && fechaEntrada != null) {
                                    horasEnSegundos = horasEnSegundos + (int) (fechaSalida.getTime() - fechaEntrada.getTime());
                                    entrada = false;
                                }
                            }
                            if (horasEnSegundos > 0)
                                estado = CORRECTO;
                            break;

                        case TARJETA:
                            if (acFichajesList.size() % 2 == 0)
                                estado = CORRECTO;
                            else
                                estado = INCONGRUENTE;
                            primeraEntrada = false;
                            entradasSeguidas = false;
                            for (AcFichajes acFichaje : acFichajesList) {
                                if (acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                        && !primeraEntrada)
                                    primeraEntrada = true;
                                else if (acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                        && primeraEntrada)
                                    primeraEntrada = false;
                                else if (acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                        && primeraEntrada)
                                    entradasSeguidas = true;
                            }
                            if (entradasSeguidas)
                                estado = INCONGRUENTE;
                            // We loop over the same list but in ASC order
                            for (int j = acFichajesList.size() - 1; j >= 0; j--) {
                                if (acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()) {
                                    fechaEntrada = acFichajesList.get(j).getHoraFichaje();
                                    entrada = true;
                                }
                                if (acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                        && entrada) {
                                    horasEnSegundos = horasEnSegundos + (int) (acFichajesList.get(j).getHoraFichaje()
                                            .getTime() - fechaEntrada.getTime());
                                    entrada = false;
                                }
                            }
                            break;
                        case DOBLE:
                            if (longitud % 2 == 0) {
                                //Loop through the clocks in inverted order
                                for (int j = acFichajesList.size() - 1; j >= 0; j--) {
                                    if (acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                            && !entrada) {
                                        fechaEntrada = acFichajesList.get(j).getHoraFichaje();
                                        entrada = true;
                                    }
                                    if (acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                            && entrada) {
                                        horasEnSegundos = horasEnSegundos + (int) (acFichajesList.get(j).getHoraFichaje()
                                                .getTime() - fechaEntrada.getTime());
                                        entrada = false;
                                    }
                                }
                                if (horasEnSegundos > 0)
                                    estado = CORRECTO;
                            } else {
                                estado = INCONGRUENTE;
                                entradasSeguidas = false;
                                entradaAux = false;
                                for (AcFichajes acFichaje : acFichajesList) {
                                    if (acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                            && !entradaAux)
                                        entradaAux = true;
                                    else if (acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                            && entradaAux)
                                        entradaAux = false;
                                    else
                                        entradasSeguidas = true;
                                }

                                if (entradasSeguidas) {
                                    //If there is still clockings for that day we keep the calc
                                    for (AcFichajes acFichaje : acFichajesList) {
                                        if (acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()) {
                                            if (fechaEntradaAnterior == null)
                                                fechaEntradaAnterior = acFichaje.getHoraFichaje();
                                            fechaEntrada = acFichaje.getHoraFichaje();
                                            if (fechaEntrada.getTime() >= fechaEntradaAnterior.getTime())
                                                fechaEntradaAnterior = fechaEntrada;
                                        } else {
                                            if (fechaSalidaAnterior == null)
                                                fechaSalidaAnterior = acFichaje.getHoraFichaje();
                                            fechaSalida = acFichaje.getHoraFichaje();
                                            if (fechaSalida.getTime() >= fechaSalidaAnterior.getTime())
                                                fechaSalidaAnterior = fechaSalida;
                                        }
                                    }
                                } else {
                                    for (int j = acFichajesList.size() - 1; j >= 0; j--) {
                                        if (acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                                && !entrada) {
                                            fechaEntrada = acFichajesList.get(j).getHoraFichaje();
                                            entrada = true;
                                        }
                                        if (acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                                && entrada) {
                                            horasEnSegundos = horasEnSegundos + (int) (acFichajesList.get(j).getHoraFichaje()
                                                    .getTime() - fechaEntrada.getTime());
                                            entrada = false;
                                        }
                                    }
                                }
                            }
                            break;
                        default:
                            errorLog.info("[{}] Tipo de Fichaje null", FichajesCron.class.getSimpleName());
                    }

                    // Now we put the hours calculated into the tables
                    horasEnSegundos = horasEnSegundos / 1000;
                    AcFichajesHorasTotales horasTotales = new AcFichajesHorasTotales();
                    horasTotales.setFechaJornada(ayer);
                    horasTotales.setIdCiaEmpleado(idCiaEmpleado);
                    horasTotales.setTiempoTotal(horasEnSegundos);
                    horasTotales.setEstado(estado);
                    acHorasTotalesRepository.save(horasTotales);
                    horasEnSegundos = 0;
                    log.info("[{}] Horas totales {} del dia {} guardadas", FichajesCron.class.getSimpleName(), horasTotales.getTiempoTotal(),
                            ayer);
                }
                // en el caso de que el ultimo registro no sea desconexion:
                else {
                    estado = NO_VALIDO;
                    AcFichajesHorasTotales horaTotalAux =
                            new AcFichajesHorasTotales();
                    horaTotalAux.setFechaJornada(ayer);
                    horaTotalAux.setIdCiaEmpleado(idCiaEmpleado);
                    horaTotalAux.setEstado(estado);
                    horaTotalAux.setTiempoTotal(horasEnSegundos);
                    acHorasTotalesRepository.save(horaTotalAux);
                }
            }
        }
        log.info("[{}] Calculo de las horas totales finalizado", FichajesCron.class.getSimpleName());
    }
*/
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
}

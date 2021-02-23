package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.time.temporal.ChronoUnit;
import java.util.*;


public class FichajesCron {



    private static final Logger log = FsLogManager.getLogger(FichajesCron.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static Queue<Long> incioBatch;
    private static final String CORRECTO = "Correcto";
    private static final String INCONGRUENTE = "Incongruente";
    private static final String NO_VALIDO = "No Valido";

    @Autowired
    private GestionSinronizacionTarjetas gestionSinronizacionTarjetas;

    @Autowired
    private AcFichajesRepository acFichajesRepository;

    @Autowired
    private AcHorasTotalesRepository acHorasTotalesRepository;

    private enum TipoConexionEnum {
        FICHAJE_ONLINE(0),
        TARJETA(1),
        DOBLE(2);
        int idTipoConexion;
        TipoConexionEnum(int idTipoConexion){
            this.idTipoConexion = idTipoConexion;
        }
    }

    //TODO: No activar cron hasta que este testeado
    //@Scheduled(cron = "${batch.datos.sincronizacionFichajes}")
    public void getDatosSincronizacionBatch(){
        log.info("Inicio de sincronizacion de datos");
        List<Long> peticionesDiarias = new ArrayList<>();

        // If the batch is empty, we synchronize the timings beginning the day before
        Calendar fechaSincronizacionDiaria = Calendar.getInstance();

        // Fechas de inicio de semanas que contiene el batch
        // 20 semanas es lo que hay en la base de datos mas reciente (a fecha 13/03/2020)
        // 71 semanas es lo que hay en la base de datos antigua
        int semanas = incioBatch.size();
        if(incioBatch.isEmpty()){
            fechaSincronizacionDiaria.setTime(new Date(System.currentTimeMillis()));
            fechaSincronizacionDiaria.set(Calendar.HOUR_OF_DAY, 0);
            fechaSincronizacionDiaria.set(Calendar.MINUTE, 0);
            fechaSincronizacionDiaria.set(Calendar.SECOND, 0);
            fechaSincronizacionDiaria.set(Calendar.MILLISECOND, 0);
            fechaSincronizacionDiaria.add(Calendar.DAY_OF_WEEK, -1); // Yesterday 00:00
            peticionesDiarias.add(fechaSincronizacionDiaria.getTimeInMillis());
        }
        else{ // If there are dates in the batch
            for(int i = 0; i < semanas; i++){
                peticionesDiarias.add(incioBatch.remove());
            }
        }

        // Loop to retrieve timings of the employees
        for(Long fechaInicio : peticionesDiarias){
            Calendar fechaInicioCalendar = Calendar.getInstance();
            fechaInicioCalendar.setTime(new Date(fechaInicio));
            JSONObject jsonObject;
            JSONArray jsonArray = null;

            // We do the petition
            ResponseEntity<String> respuestaJson = gestionSinronizacionTarjetas.obtenerFichajes(fechaInicioCalendar);
            if(respuestaJson.hasBody()){
                // We parse the JSON body to a POJO
                try{
                    jsonObject = (JSONObject) new JSONParser().parse(respuestaJson.getBody());
                    jsonArray = (JSONArray) jsonObject.get("data");
                }catch(ParseException parseException){
                    errorLog.info("[{}] Error al parsear el json de la Raspberry", FichajesCron.class.getSimpleName());
                    parseException.printStackTrace();
                }catch (NullPointerException nullPointerException){
                    errorLog.info("[{}] Json recibido de la Raspberry es null", FichajesCron.class.getSimpleName());
                    nullPointerException.printStackTrace();
                }


                log.info("[{}] Peticion de los fichajes: {}", FichajesCron.class.getSimpleName(),
                        respuestaJson.getStatusCode());
                // Here we create the list in which we store all the timings from the Raspberry
                List<AcFichajes> listaFichajes = new ArrayList<>();

                //Loop for the storing of the data
                for(Object fichaje: jsonArray){
                    Integer idFichaje = Integer.parseInt(((JSONObject) fichaje).get("id").toString());
                    Integer idCiaEmpleado = Integer.parseInt(((JSONObject) fichaje).get("idEmpleado").toString());
                    Integer idTipoFichaje = Integer.parseInt(((JSONObject) fichaje).get("puerta").toString());
                    long horaFichajeMiliSeg = Long.parseLong(((JSONObject) fichaje).get("ts").toString());
                    Date horaFichaje = new Date(horaFichajeMiliSeg);
                    String tarjeta = null;
                    if(((org.json.simple.JSONObject) fichaje).get("card") != null){
                        tarjeta = (String) ((JSONObject) fichaje).get("card");
                    }

                    // The data retrieved is from the Madrid office
                    Integer idProcedencia = ProcedenciaEnum.MADRID.getIdProcedencia();

                    //We create the timing with the retrieved data and store it
                    AcFichajes acFichaje = new AcFichajes(idFichaje, idCiaEmpleado, tarjeta, horaFichaje,
                            new AcTipoProcedencia(idProcedencia, "Madrid"), new AcTipoFichaje(idTipoFichaje));
                    listaFichajes.add(acFichaje);
                }
                if(!listaFichajes.isEmpty()){
                    log.info("[{}] Guardando {} fichajes", FichajesCron.class.getSimpleName(), listaFichajes.size());
                    acFichajesRepository.saveAll(listaFichajes);
                }
                else{
                    log.info("[{}] Peticion sin fichajes", FichajesCron.class.getSimpleName());
                }
            }
            else{
                errorLog.info("[{}] Respuesta de la peticion sin cuerpo", FichajesCron.class.getSimpleName());
            }
        }
        log.info("[{}] {} peticiones a la Raspberry completadas", FichajesCron.class.getSimpleName(), peticionesDiarias.size());
    }

    private void calculoHorasTotalesPorFechaInicio(Calendar fechaInicio){
        log.info("[{}] Inicio de calculo de horas totales a partir de la fecha {}",
                FichajesCron.class.getSimpleName(), fechaInicio);
        Calendar fechaActual = Calendar.getInstance();
        fechaActual.set(Calendar.HOUR_OF_DAY, 1);
        fechaActual.set(Calendar.MINUTE, 0);
        fechaActual.set(Calendar.SECOND, 0);
        fechaActual.set(Calendar.MILLISECOND, 0);

        fechaInicio.set(Calendar.HOUR_OF_DAY, 1);
        fechaInicio.set(Calendar.MINUTE, 0);
        fechaInicio.set(Calendar.SECOND, 0);
        fechaInicio.set(Calendar.MILLISECOND, 0);

        //First we retrieve the (distinct) ids of the employees who clocked from fechaInicio to the actual date
        List<Integer> listaIdsCias = acFichajesRepository.getDisctinctIdsEmpleadosCia(fechaInicio.getTime());

        //Then we take the days between fechaInicio and the actual date
        int days = (int) ChronoUnit.DAYS.between(fechaInicio.toInstant(), fechaActual.toInstant());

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

        for(int i = 0; i <= days; i++){
            java.util.Date fechaInicioAux = fechaInicio.getTime();
            fechaInicio.add(Calendar.DAY_OF_YEAR, +1);
            java.util.Date fechaFin = fechaInicio.getTime();
            for(Integer idCiaEmpleado: listaIdsCias){
                entrada = false;
                tipoConexionOnline = 0;
                tipoConexionTarjeta = 0;

                log.info("[{}] Recopilando fichajes del id {}", FichajesCron.class.getSimpleName(),
                        idCiaEmpleado);
                List<AcFichajes> acFichajesList = acFichajesRepository.getFichajesByFechasAndIdCiaUsuario(fechaInicio.getTime(),
                        fechaFin, idCiaEmpleado);
                if(!acFichajesList.isEmpty()){
                    int longitud = acFichajesList.size();
                    log.info("[{}] El id {} tiene {} fichajes a partir de la fecha {}", FichajesCron.class.getSimpleName(),
                            idCiaEmpleado, acFichajesList.size(), fechaInicio);
                    // Ordered by date in DESC order, implies the first acFichaje (last clock of the user) should be of clocking out
                    // Otherwise is invalid and not considered in the adding

                    if(acFichajesList.get(0).getAcTipoFichaje().getTipoFichaje()
                            == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()){

                        for(AcFichajes acFichaje: acFichajesList){
                            if(acFichaje.getAcTipoProcedencia().getIdOficina()
                            == ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia())
                                tipoConexionOnline++;
                            if(acFichaje.getAcTipoProcedencia().getIdOficina()
                            == ProcedenciaEnum.MADRID.getIdProcedencia())
                                tipoConexionTarjeta++;

                        }
                        // We determine if the connections are only online, only from card or both
                        if(longitud == tipoConexionOnline)
                            tipoConexion = TipoConexionEnum.FICHAJE_ONLINE;
                        else if(longitud == tipoConexionTarjeta)
                            tipoConexion = TipoConexionEnum.TARJETA;
                        else
                            tipoConexion = TipoConexionEnum.DOBLE;

                        switch(tipoConexion){
                            case FICHAJE_ONLINE:
                                if(acFichajesList.get(0).getAcTipoFichaje().getTipoFichaje()
                                        == TipoFichajesEnum.CONEXION.getIdTipoFichaje())
                                    entrada = true;
                                for( AcFichajes acFichaje: acFichajesList){
                                    //We loop through the clocks of the user
                                    int tipoFichaje = acFichaje.getAcTipoFichaje().getTipoFichaje();

                                    if(tipoFichaje == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                    && entrada){ //We store the clock out
                                        fechaEntrada = acFichaje.getHoraFichaje();
                                        entrada = false;
                                    }

                                    if(tipoFichaje == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                    && !entrada){ //We store the clock in
                                        fechaSalida = acFichaje.getHoraFichaje();
                                        entrada = true;
                                    }

                                    //We first check the hours arent null (invalid connections)
                                    if(fechaSalida != null && fechaEntrada != null){
                                        horasEnSegundos = horasEnSegundos + (int) (fechaSalida.getTime() - fechaEntrada.getTime());
                                        entrada = false;
                                    }
                                }
                                if(horasEnSegundos > 0)
                                    estado = CORRECTO;
                                break;

                            case TARJETA:
                                if(acFichajesList.size()%2 == 0)
                                    estado = CORRECTO;
                                else
                                    estado = INCONGRUENTE;
                                primeraEntrada = false;
                                entradasSeguidas = false;
                                for(AcFichajes acFichaje : acFichajesList){
                                   if(acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                   && !primeraEntrada)
                                       primeraEntrada = true;
                                   else if(acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                           && primeraEntrada)
                                       primeraEntrada = false;
                                   else if(acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                           && primeraEntrada)
                                       entradasSeguidas = true;
                                }
                                if(entradasSeguidas)
                                    estado = INCONGRUENTE;

                                // We loop over the same list but in ASC order
                                for(int j = acFichajesList.size() - 1; j >= 0; j--){
                                    if(acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()){
                                        fechaEntrada = acFichajesList.get(j).getHoraFichaje();
                                        entrada = true;
                                    }
                                    if(acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                    && entrada){
                                        horasEnSegundos = horasEnSegundos + (int) (acFichajesList.get(j).getHoraFichaje()
                                                .getTime() - fechaEntrada.getTime());
                                        entrada = false;
                                    }
                                }
                                break;
                            case DOBLE:
                                if(longitud %2 == 0){
                                    //Loop through the clocks in inverted order
                                    for(int j = acFichajesList.size() - 1; j >= 0; j--){
                                        if(acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                            && !entrada){
                                            fechaEntrada = acFichajesList.get(j).getHoraFichaje();
                                            entrada = true;
                                        }
                                        if(acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                                && entrada){
                                            horasEnSegundos = horasEnSegundos + (int) (acFichajesList.get(j).getHoraFichaje()
                                                    .getTime() - fechaEntrada.getTime());
                                            entrada = false;
                                        }
                                    }
                                    if(horasEnSegundos > 0)
                                        estado = CORRECTO;
                                }
                                else{
                                    estado = INCONGRUENTE;
                                    entradasSeguidas = false;
                                    entradaAux = false;
                                    for(AcFichajes acFichaje : acFichajesList){
                                        if(acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                            && !entradaAux)
                                            entradaAux = true;
                                        else if(acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                                && entradaAux)
                                            entradaAux = false;
                                        else
                                            entradasSeguidas = true;
                                    }
                                    
                                    if(entradasSeguidas){
                                        //If there is still clockings for that day we keep the calc
                                        for(AcFichajes acFichaje : acFichajesList){
                                            if(acFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()){
                                                if(fechaEntradaAnterior == null)
                                                    fechaEntradaAnterior = acFichaje.getHoraFichaje();
                                                fechaEntrada = acFichaje.getHoraFichaje();
                                                if(fechaEntrada.getTime() >= fechaEntradaAnterior.getTime())
                                                    fechaEntradaAnterior = fechaEntrada;
                                            }
                                            else{
                                                if(fechaSalidaAnterior == null)
                                                    fechaSalidaAnterior = acFichaje.getHoraFichaje();
                                                fechaSalida = acFichaje.getHoraFichaje();
                                                if(fechaSalida.getTime() >= fechaSalidaAnterior.getTime())
                                                    fechaSalidaAnterior = fechaSalida;
                                            }
                                        }
                                    }
                                    else {
                                        for(int j = acFichajesList.size() - 1; j >= 0; j--){
                                            if(acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                                                    && !entrada){
                                                fechaEntrada = acFichajesList.get(j).getHoraFichaje();
                                                entrada = true;
                                            }
                                            if(acFichajesList.get(j).getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
                                                    && entrada){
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
                        horasTotales.setAcFichajesHorasTotalesPK(
                                new AcFichajesHorasTotalesPK(idCiaEmpleado, fechaInicio.getTime())
                        );
                        horasTotales.setTiempoTotal(horasEnSegundos);
                        horasTotales.setEstado(estado);
                        acHorasTotalesRepository.save(horasTotales);
                        horasEnSegundos = 0;
                        log.info("[{}] Horas totales {} del dia {} guardadas", FichajesCron.class.getSimpleName(), horasTotales.getTiempoTotal(),
                                fechaInicio.getTime());
                    }
                    else{
                        estado = NO_VALIDO;
                        AcFichajesHorasTotales horaTotalAux =
                                new AcFichajesHorasTotales();
                        horaTotalAux.setAcFichajesHorasTotalesPK(new AcFichajesHorasTotalesPK(idCiaEmpleado, fechaInicio.getTime()));
                        horaTotalAux.setEstado(estado);
                        horaTotalAux.setTiempoTotal(horasEnSegundos);
                        acHorasTotalesRepository.save(horaTotalAux);
                    }
                }
            }
        }



    }
}

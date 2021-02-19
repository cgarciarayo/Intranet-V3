package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcTipoFichaje;
import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.*;

public class FichajesCron {
    private static final Logger log = FsLogManager.getLogger(FichajesCron.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static Queue<Long> incioBatch;

    @Autowired
    private GestionSinronizacionTarjetas gestionSinronizacionTarjetas;

    @Autowired
    private AcFichajesRepository acFichajesRepository;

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
}

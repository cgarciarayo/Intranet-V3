package es.futurespace.intranet.service.fichajes;


import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.fichajes.AcUsuariosExternos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.GestionTarjetasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.commons.codec.binary.Base64;
import org.apache.logging.log4j.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.security.Key;
import java.security.MessageDigest;
import java.util.Date;
import java.util.List;


import static es.futurespace.intranet.utils.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_ERROR_RESPONSE;

@Service
public class GestionTarjetasServiceImpl implements GestionTarjetasService {

    // Constantes de clase
    private static final Logger log = FsLogManager.getLogger(GestionTarjetasServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String ACCESS_CONTROL_MADRID_PROPERTIES = "AccessControll.madrid";
    private static final String ACCESS_CONTROL_CUENCA_PROPERTIES = "AccessControll.cuenca";
    private static final String KEY = "Bar12345Bar12345";

    private final GestionTarjetasRepository gestionTarjetasRepository;
    private final EmpleadosService empleadosService;
    private final EmpleadosRepository empleadosRepository;
    private final Environment env;
    private final RestTemplate restTemplate;

    @Autowired
    public GestionTarjetasServiceImpl(GestionTarjetasRepository gestionTarjetasRepository,EmpleadosRepository empleadosRepository, EmpleadosService empleadosService, Environment env, RestTemplate restTemplate){
        this.gestionTarjetasRepository = gestionTarjetasRepository;
        this.empleadosRepository = empleadosRepository;
        this.empleadosService = empleadosService;
        this.env = env;
        this.restTemplate = restTemplate;
    }


    /*
     * Método que realiza las llamadas a las raspberrys para traerse los datos de las tarjetas de empleados externos
     * @return devuelve la lista de tarjetas de todos los empleados
     * @throws IntranetException excepción que salta si hay un fallo en la conexión con la raspberry
     * @throws ParseException excepción que salta si hay un fallo al parsear los datos en JSON a objetos
     */
    /*
    public List<TarjetasControlAccesoDTO> getAllAccessControlCards() throws IntranetException, ParseException {

        String uri;
        String params = "{ \"ts\" : "+2032655356L+" }";
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try{
            String paramsMD5=getMd5(params);
            String intracrypt = encryptSign(paramsMD5);
            List<TarjetasControlAccesoDTO> listaTarjetas = new ArrayList<>();

            uri =  env.getProperty(ACCESS_CONTROL_MADRID_PROPERTIES) + "/obtenerTarjetas";
            ResponseEntity<String> tarjetasMadridResponse = restTemplate.exchange(uri+"?s="+ intracrypt +"&h="+ "", HttpMethod.POST,new HttpEntity<>(params),String.class);
            log.info("El codigo de estado de la comunicación con el control de acceso de Madrid ha sido el {}", tarjetasMadridResponse.getStatusCode().value());

            uri =  env.getProperty(ACCESS_CONTROL_CUENCA_PROPERTIES) + "/obtenerTarjetas";
            ResponseEntity<String> tarjetasCuencaResponse = restTemplate.exchange(uri+"?s="+ intracrypt +"&h="+ "", HttpMethod.POST,new HttpEntity<>(params),String.class);
            log.info("El codigo de estado de la comunicación con el control de acceso de Cuenca ha sido el {}", tarjetasCuencaResponse.getStatusCode().value());

            if (tarjetasMadridResponse.getStatusCode().value()== 200 && tarjetasCuencaResponse.getStatusCode().value()== 200){
                if (tarjetasMadridResponse.getBody()!=null) {
                    listaTarjetas.addAll(parseJsonToAccessCard(tarjetasMadridResponse.getBody()));
                }
                if(tarjetasCuencaResponse.getBody()!=null) {
                    listaTarjetas.addAll(parseJsonToAccessCard(tarjetasCuencaResponse.getBody()));
                }
            }
            else {
                log.error("[{}] Fallo de conexión con la Raspberry de control de acceso. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ACCESS_CONTROL_CONNECTION_ERROR);
            }
            return listaTarjetas;

        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }*/

    /*
     * Método que transforma los datos de las tarjetas de empleados externos en formato JSON a objetos y realiza la
     * petición a base de datos para traerse las tarjetas de empleados
     * @param tarjetasJson datos de tarjetas en formato JSON
     * @return devuelve la lista de tarjetas que le pasemos convertidas de JSON a objeto java
     * @throws ParseException excepción que salta si hay un fallo al parsear los datos en JSON a objetos
     * @throws IntranetException excepción que salta si no se encuentr un usuario
     */
/*
    private List<TarjetasControlAccesoDTO> parseJsonToAccessCard(String tarjetasJson) throws ParseException, IntranetException {

        List<TarjetasControlAccesoDTO> listaTarjetasControlAcceso = new ArrayList<>();

        if (tarjetasJson != null) {
            JSONParser jsonParser = new JSONParser();
            JSONObject jsonObject = (JSONObject) jsonParser.parse(tarjetasJson);
            JSONArray arrayTarjetasJson = (JSONArray) jsonObject.get("data");

            int idUsuario;
            String tarjeta;

            TarjetasControlAccesoDTO tarjetasControlAcceso;

            EmEmpleados empleado;
            AcUsuariosExternos usuarioExterno;

            for (Object tarjetaObject : arrayTarjetasJson) {
                idUsuario = Integer.parseInt(((JSONObject) tarjetaObject).get("id").toString());
                tarjeta = (String) ((JSONObject) tarjetaObject).get("card");

                empleado = empleadosService.findEmpleadoByIdCia(idUsuario);
                usuarioExterno = gestionTarjetasRepository.findExternalUserById(idUsuario);

                tarjetasControlAcceso = new TarjetasControlAccesoDTO();
                if (empleado != null) {
                    tarjetasControlAcceso.setProcedencia(empleado.getOficina().getNombre());
                    tarjetasControlAcceso.setDescripcion(empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido());
                    tarjetasControlAcceso.setTarjetaIntranet(empleado.getTarjeta());
                    tarjetasControlAcceso.setTipoTarjeta("Empleado");
                } else if (usuarioExterno != null) {
                    tarjetasControlAcceso.setProcedencia(usuarioExterno.getProcedencia());
                    tarjetasControlAcceso.setDescripcion(usuarioExterno.getDescripcion());
                    tarjetasControlAcceso.setTarjetaIntranet(usuarioExterno.getTarjeta());
                    tarjetasControlAcceso.setTipoTarjeta(usuarioExterno.getTipo());
                } else {
                    log.error("[{}] No se ha encontrado el usuario con id {}. Lanzando {}",
                            SecurityUtils.getCurrentUserLogin(), idUsuario, IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.USER_NOT_FOUND);
                }

                tarjetasControlAcceso.setIdUsuario(idUsuario);
                tarjetasControlAcceso.setTarjetaControlAcceso(tarjeta);

                listaTarjetasControlAcceso.add(tarjetasControlAcceso);
            }
        }
        return listaTarjetasControlAcceso;
    }*/


    //Hacer cifrado MD5
    private  String getMd5(String input) {
        try {
            // Static getInstance method is called with hashing MD5
            MessageDigest md = MessageDigest.getInstance("MD5");

            // digest() method is called to calculate message digest
            //  of an input digest() return array of byte
            byte[] messageDigest = md.digest(input.getBytes());

            // Convert byte array into signum representation
            BigInteger no = new BigInteger(1, messageDigest);

            // Convert message digest into hex value
            String hashtext = no.toString(16);
            while (hashtext.length() < 32) {
                hashtext = "0" + hashtext;
            }
            return hashtext;
        }
        catch(Exception e){
            errorLog.error(Utilities.printStackTrace(e));
            return null;
        }
    }


    /**
     * Método que realiza el cifrado de texto para la firma y establecer la comunicación
     * @param
     * @return devuelve el string que le hhemos pasado codificado
     */
    private String encryptSign(String text) {
        try {
            // texto a cifrar, le añadimos la fecha actual para su posterior comprobación y de este modo se añade una capa más de seguridad
            text += ":" + new Date().getTime();
            //generamos el secrretKey a partir de la clave para poder trabajar con ella
            Key aeskey = new SecretKeySpec(KEY.getBytes(), "AES");
            //Se establece el algoritmo para el cifrado
            Cipher cipher = Cipher.getInstance("AES");
            //Se cifra el texto
            cipher.init(Cipher.ENCRYPT_MODE, aeskey);
            //obtiene el texto cifrado lo devuelve en byte
            byte[] encrypted = cipher.doFinal(text.getBytes());
            //devolvemos el byte realizando el encode a string para que se pueda tratar en el otro lado de la comunicación.
            return Base64.encodeBase64String(encrypted);
        } catch (Exception e) {
            errorLog.error(Utilities.printStackTrace(e));
            return null;
        }

    }

    public List<AcTarjetas> getAllActiveEmployeeCards (){

        List<AcTarjetas> tarjetasEmpleados ;

        try{
            // Obtiene los empleados activos
            tarjetasEmpleados = gestionTarjetasRepository.getAllActiveEmployeeCards();

            int i;
            for (i=0; i<tarjetasEmpleados.size(); i++){
                if (tarjetasEmpleados.get(i).getTipoTarjeta().equals("1")){
                    tarjetasEmpleados.get(i).setTipoTarjeta("Permanente");
                }
                else{
                    tarjetasEmpleados.get(i).setTipoTarjeta("Temporal");
                }
            }



        }catch (Exception e){
            log.error("Error getting list of employees", e);
            throw e;
        }
        return tarjetasEmpleados;
    }

    @Override
    public List<AcUsuariosExternos> getExternalUsersCards() {
        return null;
    }

    public List<AcTarjetas> getAllActiveGestCards(){

        List<AcTarjetas> tarjetasInvitados;

        try{
            // Obtiene los usuarios externos activos

            tarjetasInvitados = gestionTarjetasRepository.getAllActiveGestCards();

            int i;
            for (i=0; i<tarjetasInvitados.size(); i++){
                if (tarjetasInvitados.get(i).getTipoTarjeta().equals("1")){
                    tarjetasInvitados.get(i).setTipoTarjeta("Permanente");
                }
                else{
                    tarjetasInvitados.get(i).setTipoTarjeta("Temporal");
                }

            }

        }catch (Exception e){
            log.error("Error getting list of ecternal users", e);
            throw e;
        }
        return tarjetasInvitados;
    }


    public AcTarjetas createGuestCard (AcTarjetas acTarjetas) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] createExternalCard", userLoggedIn);

        try {
            // Seteamos el usuario de alta y guardamos
            if(acTarjetas.getTipoTarjeta().equals("Temporal")){
                acTarjetas.setTipoTarjeta("0");
            }
            else{
                acTarjetas.setTipoTarjeta("1");
            }
            acTarjetas.setIdCiaEmpleado(null);
            acTarjetas.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            gestionTarjetasRepository.save(acTarjetas);

            return gestionTarjetasRepository.findByTarjetaLike(acTarjetas.getTarjeta());

        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }
    public AcTarjetas createTemporaryEmployeeCard (AcTarjetas acTarjetas) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] createTemporaryEmployeeCard", userLoggedIn);

        try {

            acTarjetas.setTipoTarjeta("0");
            acTarjetas.setIdUsuario(null);
            acTarjetas.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            gestionTarjetasRepository.save(acTarjetas);

            return gestionTarjetasRepository.findByTarjetaLike(acTarjetas.getTarjeta());

        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

/*    @Override
    public AcUsuariosExternos deleteExternalCard(Integer idUsuario, String userLoggedIn) throws Exception {

        try {
            AcUsuariosExternos acUsuariosExternos = gestionTarjetasRepository.findExternalUserById(idUsuario);
            if (acUsuariosExternos == null) {
                log.error("[{}] Intentando dar de baja un acUsuariosExternos con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idUsuario, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_NOT_FOUND);
            }

            log.debug("[{}] Dando de baja acUsuariosExternos con id[{}]", userLoggedIn, idUsuario);
            acUsuariosExternos.setFechaBaja(new Date(System.currentTimeMillis()));
            acUsuariosExternos.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            gestionTarjetasRepository.save(acUsuariosExternos);
            //gestionTarjetasRepository.delete(acUsuariosExternos);
            log.debug("[{}] acUsuariosExternos con id[{}] dada de baja. Usuario_modificacion=[{}], fBaja=[{}]",
                    userLoggedIn, idUsuario, acUsuariosExternos.getIdCiaUsuarioModi(), acUsuariosExternos.getFechaBaja());

            return acUsuariosExternos;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }*/

    /**
     * Método para eliminar las tarjetas de un usuario externo a partir de su código de usuario
     * @param idUsuario del usuario externo del que se quiere eliminar la tarjeta
     * @param userLoggedInIdCia código del empleado que está realizando la operación
     * @throws IntranetException cuando no se encuentra el idUsuario en la tabla de AC_TARJETAS
     */

    public void deleteCardForExternalUser(Integer idUsuario, Integer userLoggedInIdCia) throws IntranetException {
        try{
            AcTarjetas tarjeta = gestionTarjetasRepository.findByIdUsuario(idUsuario);
            if (tarjeta == null){
                throw new IntranetException(ErroresEnum.EXTERNAL_USER_CARD_NOT_FOUND);
            }
            log.info("Deleting external user card with user code: {}",idUsuario);
            tarjeta.setIdCiaUsuarioBaja(userLoggedInIdCia);
            gestionTarjetasRepository.delete(tarjeta);

        }catch (Exception e){
            log.info("Error deleting external user card");
            log.error(LOG_ERROR_RESPONSE, idUsuario ,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, idUsuario,Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para obtener las tarjetas temporales que han caducado
     * @return lista con las tarjetas temporales cuya fechaBajaTarjeta es inferior a CURRENT_TIMESTAMP
     */
    public List<AcTarjetas> findAllExpiredCardsForCurrentTimestamp(){
        return gestionTarjetasRepository.findAllExpiredCardsForCurrentTimestamp();
    }

    /**
     * Método que añade una tarjeta de un usuario de la base de datos de la raspberry indicada en la procedencia.
     * @param idEmpleado id del empleado que tiene asignada la tarjeta
     * @param numTarjeta código de la tarjeta
     * @param procedencia raspberry de la cual se quiere borrar la tarjeta
     * @return respuesta con solo el HttpStatus
     */
    public ResponseEntity<String> addCard2RaspBerry(String idEmpleado, String numTarjeta, String procedencia){
        log.info("Request to remove card from Raspberry: {} with user: {} and card: {}",procedencia, idEmpleado,
                numTarjeta);
        String uri;
        String params = "{ \"idEmpleado\" : "+ "\"" + idEmpleado + "\"" +" , \"numTarjeta\" : "+  "\"" + numTarjeta + "\"" +" }";
        String paramsMD5=getMd5(params);

        try{
            uri =  env.getProperty("AccessControll."+ procedencia.toLowerCase())  + "/vincularTarjeta";
            String intracrypt = encryptSign(paramsMD5);
            ResponseEntity<String> response = restTemplate.exchange(uri+"?s="+ intracrypt,HttpMethod.POST,
                    new HttpEntity<>(params),String.class);
            log.info("The status code of the communication has been the : {}", response.getStatusCode().value());
            if(response.getStatusCode().value()==200){
                log.info("Card registered successfully");
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                log.info("The server could not register the user's card, status code: {}",
                        response.getStatusCode().value());
            }
        }catch (Exception e){
            log.info("Failure to connect to the server to register the card");
            log.error(LOG_ERROR_RESPONSE, idEmpleado ,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, idEmpleado,Utilities.printStackTrace(e));
            throw e;
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Método que modifica el código de la tarjeta de un usuario de la base de datos de la raspberry indicada en la
     * procedencia
     * @param idEmpleado id del empleado que tiene asignada la tarjeta
     * @param numTarjeta código de la tarjeta
     * @param procedencia raspberry de la cual se quiere borrar la tarjeta
     * @return respuesta con solo el HttpStatus
     */
    public ResponseEntity<String> modifyCardFromRaspBerry(String idEmpleado, String numTarjeta,String procedencia){
        log.info("Request to modify card from Raspberry: {} with user: {} and card: {}",procedencia, idEmpleado,
                numTarjeta);
        String uri;
        String params = "{ \"idEmpleado\" : "+ "\"" + idEmpleado + "\"" +" , \"numTarjeta\" : "+
                "\"" + numTarjeta + "\"" +" }";
        String paramsMD5=getMd5(params);

        try{
            uri = env.getProperty("AccessControll."+ procedencia.toLowerCase()) + "/modificarTarjeta";
            String intracrypt = encryptSign(paramsMD5);
            ResponseEntity<String> response = restTemplate.exchange(uri+"?s="+ intracrypt,HttpMethod.POST,
                    new HttpEntity<>(params),String.class);
            log.info("The status code of the communication has been the : {}", response.getStatusCode().value());
            if(response.getStatusCode().value()==200){
                log.info("Card modified successfully");
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                log.info("The server could not delete the user's card, status code : {}",
                        response.getStatusCode().value());
            }
        }catch (Exception e){
            log.info("Failure to connect to the server to modify the card");
            log.error(LOG_ERROR_RESPONSE, idEmpleado ,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, idEmpleado,Utilities.printStackTrace(e));
            throw e;
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Método que elimina la tarjeta de un usuario de la base de datos de la raspberry indicada en la procedencia
     * @param idEmpleado id del empleado que tiene asignada la tarjeta
     * @param numTarjeta código de la tarjeta
     * @param procedencia raspberry de la cual se quiere borrar la tarjeta
     * @return respuesta con solo el HttpStatus
     */
    public ResponseEntity<String> deleteCardFromRaspBerry(String idEmpleado, String numTarjeta, String procedencia){
        log.info("Request to remove card from Raspberry: {} with user: {} and card: {}",procedencia, idEmpleado,
                numTarjeta);
        String uri;
        String params = "{ \"idEmpleado\" : "+ "\"" + idEmpleado + "\"" +" , \"numTarjeta\" : "+
                "\"" + numTarjeta + "\"" +" }";

        String paramsMD5=getMd5(params);

        try{
            uri = env.getProperty("AccessControll."+ procedencia.toLowerCase()) + "/eliminarTarjetas";
            String intracrypt = encryptSign(paramsMD5);
            ResponseEntity<String> response = restTemplate.exchange(uri+"?s="+ intracrypt + "&h="+ "",
                    HttpMethod.POST,new HttpEntity<>(params),String.class);
            log.info("The status code of the communication has been the : {}", response.getStatusCode().value());
            if(response.getStatusCode().value()==200){
                log.info("Card removed successfully");
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                log.info("The server could not delete the user's card, status code : {}",
                        response.getStatusCode().value());
            }
        }catch (Exception e){
            log.info("Failure to connect to the server to delete the card");
            log.error(LOG_ERROR_RESPONSE, idEmpleado ,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, idEmpleado,Utilities.printStackTrace(e));
            throw e;
        }

        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);

    }


}

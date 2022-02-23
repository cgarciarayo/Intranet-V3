package es.futurespace.intranet.service.fichajes;


import es.futurespace.intranet.dto.fichajes.FichajesControlAccesoDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.*;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.commons.codec.binary.Base64;
import org.apache.logging.log4j.Logger;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.security.Key;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.Constants.*;
import static es.futurespace.intranet.utils.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.exception.ErroresEnum.*;

@Service
public class GestionTarjetasServiceImpl implements GestionTarjetasService {

    // Constantes de clase
    private static final Logger log = FsLogManager.getLogger(GestionTarjetasServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String TEMPORAL = "Temporal";
    private static final String PERMANENT = "Permanente";
    private static final String TEMPORAL_NUMBER = "0";
    private static final String PERMANENT_NUMBER = "1";
    private static final String KEY = "Bar12345Bar12345";
    private static final String PROPERTIES_PREFIX = "AccessControll.";

    private final GestionTarjetasRepository gestionTarjetasRepository;
    private final EmpleadosRepository empleadosRepository;
    private final AcMantenimientoFichajesRepository mantenimientoFichajesRepository;
    private final Environment env;
    private final RestTemplate restTemplate;
    private final MailSender mailSender;
    private final EmailService emailService;
    private final AcFichajesRepository fichajesRepository;
    private final AcFichajesErroneosRepository fichajesErroneosRepository;
    private final AcFichajesExternosRepository fichajesExternosRepository;

    @Autowired
    public GestionTarjetasServiceImpl(GestionTarjetasRepository gestionTarjetasRepository,
                                      AcMantenimientoFichajesRepository mantenimientoFichajesRepository,
                                      EmpleadosRepository empleadosRepository,
                                      Environment env, RestTemplate restTemplate,
                                      @Qualifier("smtpMailSender") MailSender mailSender,
                                      EmailService emailService, AcFichajesRepository fichajesRepository,
                                      AcFichajesErroneosRepository fichajesErroneosRepository,
                                      AcFichajesExternosRepository fichajesExternosRepository){
        this.gestionTarjetasRepository = gestionTarjetasRepository;
        this.mantenimientoFichajesRepository = mantenimientoFichajesRepository;
        this.empleadosRepository = empleadosRepository;
        this.env = env;
        this.restTemplate = restTemplate;
        this.mailSender = mailSender;
        this.emailService = emailService;
        this.fichajesRepository = fichajesRepository;
        this.fichajesErroneosRepository = fichajesErroneosRepository;
        this.fichajesExternosRepository = fichajesExternosRepository;
    }

    /**
     * Método que realiza las llamadas a las raspberrys para traerse los datos de las tarjetas de empleados externos
     * @param procedencia raspberry de la cual se quiere ver sus tarjetas
     * @param userLogged string con el nombre del usuario que realiza la operación
     * @return devuelve la lista de tarjetas de todos los empleados
     * @throws IntranetException excepción que salta si hay un fallo en la conexión con la raspberry
     * @throws ParseException excepción que salta si hay un fallo al parsear los datos en JSON a objetos
     */

    public List<TarjetasControlAccesoDTO> getAccessControlCardsBySite(String procedencia, String userLogged)
            throws IntranetException, ParseException {

        String uri;
        String params = "{ \"ts\" : "+2032655356L+" }";

        try{
            String paramsMD5=getMd5(params);
            String intracrypt = encryptSign(paramsMD5);
            List<TarjetasControlAccesoDTO> listaTarjetas = new ArrayList<>();

            uri =  env.getProperty(PROPERTIES_PREFIX + procedencia) + "/obtenerTarjetas";
            ResponseEntity<String> tarjetasResponse = restTemplate.exchange(uri+"?s="+ intracrypt +"&h="+ "",
                    HttpMethod.POST,new HttpEntity<>(params),String.class);
            log.info("The status code of the communication with the access control in {} was {}", procedencia,
                    tarjetasResponse.getStatusCode().value());

            if (tarjetasResponse.getStatusCode().value()== 200){
                if (tarjetasResponse.getBody()!=null) {
                    listaTarjetas.addAll(this.parseJsonToAccessCard(tarjetasResponse.getBody()));
                }
            }
            else {
                log.error("[{}] The access control module {} has not completed the operation correctly. Error {}",
                        SecurityUtils.getCurrentUserLogin(),procedencia, IntranetException.class.getSimpleName());
                throw new IntranetException(ACCESS_CONTROL_FAILED_REQUEST);
            }
            return listaTarjetas;

        }catch (ResourceAccessException e){
            log.error(LOG_ERROR_CONNECTION,
                    SecurityUtils.getCurrentUserLogin(),procedencia, IntranetException.class.getSimpleName());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método que transforma los datos de las tarjetas de empleados externos en formato JSON a objetos y realiza la
     * petición a base de datos para traerse las tarjetas de empleados
     * @param tarjetasJson datos de tarjetas en formato JSON
     * @return devuelve la lista de tarjetas que le pasemos convertidas de JSON a objeto java
     * @throws ParseException excepción que salta si hay un fallo al parsear los datos en JSON a objetos
     */

    private List<TarjetasControlAccesoDTO> parseJsonToAccessCard(String tarjetasJson) throws ParseException {

        List<TarjetasControlAccesoDTO> listaTarjetasControlAcceso = new ArrayList<>();

        if (tarjetasJson != null) {
            JSONParser jsonParser = new JSONParser();
            JSONObject jsonObject;
            JSONArray arrayTarjetasJson;
            try{
                jsonObject = (JSONObject) jsonParser.parse(tarjetasJson);
                arrayTarjetasJson = (JSONArray) jsonObject.get("data");
            }catch (ParseException e){
                log.error("Error when parsing JSON to AcessCard");
                throw e;
            }

            int idUsuario;
            String tarjeta;

            TarjetasControlAccesoDTO tarjetasControlAcceso;

            for (Object tarjetaObject : arrayTarjetasJson) {
                idUsuario = Integer.parseInt(((JSONObject) tarjetaObject).get("id").toString());
                tarjeta = (String) ((JSONObject) tarjetaObject).get("card");

                tarjetasControlAcceso = new TarjetasControlAccesoDTO();

                tarjetasControlAcceso.setTarjetaControlAcceso(tarjeta);

                tarjetasControlAcceso.setIdUsuario(idUsuario);

                listaTarjetasControlAcceso.add(tarjetasControlAcceso);
            }
        }
        return listaTarjetasControlAcceso;
    }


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
     * @param text texto a encriptar
     * @return devuelve el string que le hemos pasado, encriptado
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
            return "";
        }

    }

    /**Método que realiza la petición para traerse todas las tarjetas de empleados activos de la tabla AC_TARJETAS
     * @return devuelve la lista de tarjetas de empleados
     */
    public List<AcTarjetas> getAllActiveEmployeeCards () throws IntranetException, ParseException {

        List<AcTarjetas> tarjetasEmpleados ;

        try{
            // Obtiene los empleados activos
            tarjetasEmpleados = gestionTarjetasRepository.getAllActiveEmployeeCards();

            int i;
            for (i=0; i<tarjetasEmpleados.size(); i++){
                if (tarjetasEmpleados.get(i).getTipoTarjeta().equals(PERMANENT_NUMBER)){
                    tarjetasEmpleados.get(i).setTipoTarjeta(PERMANENT);
                }
                else{
                    tarjetasEmpleados.get(i).setTipoTarjeta(TEMPORAL);
                }
            }


        }catch (Exception e){
            log.error("Error getting list of cards", e);
            throw e;
        }
        return tarjetasEmpleados;
    }

    /**Método que realiza la petición para traerse todas las tarjetas de las bases de datos de las raspberrys de Cuenca y Madrid
     * @return devuelve la lista de tarjetas de las raspberrys de Cuenca y Madrid
     */
    public List<TarjetasControlAccesoDTO> getAllCardsFromRaspberrys () throws IntranetException, ParseException {

        List<TarjetasControlAccesoDTO> listaTarjetasCuenca;
        List<TarjetasControlAccesoDTO> listaTarjetasMadrid;
        List<TarjetasControlAccesoDTO> listaTarjetas = new ArrayList<>();

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try{
            // Obtiene las tarjetas de las Raspberrys
            listaTarjetasCuenca = getAccessControlCardsBySite("Cuenca", userLoggedIn);
            listaTarjetasMadrid = getAccessControlCardsBySite("Madrid", userLoggedIn);

            listaTarjetas.addAll(listaTarjetasCuenca);
            listaTarjetas.addAll(listaTarjetasMadrid);

        }catch (Exception e){
            log.error("Error getting list of cards from Raspberry", e);
            throw e;
        }
        return listaTarjetas;
    }


    /**Método que realiza la petición para traerse todas las tarjetas de usuarios externos activos de la tabla AC_TARJETAS
     * @return devuelve la lista de tarjetas de usuarios externos
     */
    public List<AcTarjetas> getAllActiveExternalUserCards(){

        List<AcTarjetas> tarjetasInvitados;

        try{
            // Obtiene los usuarios externos activos

            tarjetasInvitados = gestionTarjetasRepository.getAllActiveExternalUserCards();

            int i;
            for (i=0; i<tarjetasInvitados.size(); i++){
                if (tarjetasInvitados.get(i).getTipoTarjeta().equals(PERMANENT_NUMBER)){
                    tarjetasInvitados.get(i).setTipoTarjeta(PERMANENT);
                }
                else{
                    tarjetasInvitados.get(i).setTipoTarjeta(TEMPORAL);
                }

            }

        }catch (Exception e){
            log.error("Error getting list of external users", e);
            throw e;
        }
        return tarjetasInvitados;
    }

    /**
     * Método para dar de alta tarjetas de usuarios externos
     * @param acTarjetas Objeto tarjeta que va a ser almacenado
     * @return AcTarjetas Objeto tarjeta que se ha dado de alta
     */
    public AcTarjetas createExternalUserCard (AcTarjetas acTarjetas) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] createExternalCard", userLoggedIn);

        try {
            //Validaciones
            validateExternalUserCard(acTarjetas);

            if(acTarjetas.getTipoTarjeta().equals(TEMPORAL)){
                acTarjetas.setTipoTarjeta(TEMPORAL_NUMBER);
            }
            else{
                acTarjetas.setTipoTarjeta(PERMANENT_NUMBER);
            }

            //Añade la hora, los minutos y los segundo a la fecha de alta
            Calendar auxFechaAlta = Calendar.getInstance();
            auxFechaAlta.setTime( acTarjetas.getFechaAltaTarjeta());

            Calendar calendarAlta = Calendar.getInstance();
            calendarAlta.set(auxFechaAlta.get(Calendar.YEAR), auxFechaAlta.get(Calendar.MONTH),
                             auxFechaAlta.get(Calendar.DATE), calendarAlta.get(Calendar.HOUR_OF_DAY),
                             calendarAlta.get(Calendar.MINUTE), calendarAlta.get(Calendar.SECOND));

            Date fechaAlta= calendarAlta.getTime();
            acTarjetas.setFechaAltaTarjeta(fechaAlta);

            //Añade la hora, los minutos y los segundo a la fecha de baja
            if(acTarjetas.getFechaBajaTarjeta() != null) {
                Calendar auxFechaBaja = Calendar.getInstance();
                auxFechaBaja.setTime(acTarjetas.getFechaBajaTarjeta());
                Calendar calendarBaja = Calendar.getInstance();
                calendarBaja.set(auxFechaBaja.get(Calendar.YEAR), auxFechaBaja.get(Calendar.MONTH),
                        auxFechaBaja.get(Calendar.DATE), 18, 0, 0);

                Date fechaBaja = calendarBaja.getTime();
                acTarjetas.setFechaBajaTarjeta(fechaBaja);
            }
            acTarjetas.setIdCiaEmpleado(null);
            acTarjetas.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            acTarjetas.setIdUsuario(gestionTarjetasRepository.getLastGenerateUserId()+1);
            gestionTarjetasRepository.saveAndFlush(acTarjetas);

            //Añade la tarjeta  a la raspberry indicada
            addCard2RaspBerry(Integer.toString(acTarjetas.getIdUsuario()), acTarjetas.getTarjeta(), acTarjetas.getProcedencia(), userLoggedIn);

            return gestionTarjetasRepository.findByTarjetaLike(acTarjetas.getTarjeta());

        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }


    /**
     * Método para dar de alta tarjetas temporales a empleados
     * @param acTarjetas Objeto tarjeta que va a ser almacenado
     * @return AcTarjetas Objeto tarjeta que se ha dado de alta
     */
    public AcTarjetas createTemporaryEmployeeCard (AcTarjetas acTarjetas) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] createTemporaryEmployeeCard", userLoggedIn);

        try {
            //Validaciones
            validateTemporaryEmployeeCard(acTarjetas);

            //Setea la fecha de baja al dia siguiente a las 6:00 AM
            Calendar f =Calendar.getInstance();
            f.set(f.get(Calendar.YEAR), f.get(Calendar.MONTH), f.get(Calendar.DAY_OF_MONTH) + 1,5,59, 58);
            Date date = f.getTime();

            acTarjetas.setFechaAltaTarjeta(new Date());
            acTarjetas.setFechaBajaTarjeta(date);
            acTarjetas.setTipoTarjeta("0");
            acTarjetas.setIdUsuario(null);
            acTarjetas.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());


            //validación
            AcTarjetas deleteTarjeta = gestionTarjetasRepository.findEmployeeCardByIdCia(acTarjetas.getIdCiaEmpleado());


            //Borra la tarjeta permanente de la tabla AC_TARJETAS y de la raspberry en caso de que existiera
            if (deleteTarjeta != null) {

                deleteTarjeta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                //Borra la tarjeta de la raspberry
                String IdCiaEmpleadoRaspberry = Integer.toString(deleteTarjeta.getIdCiaEmpleado());
                deleteCardFromRaspBerry(IdCiaEmpleadoRaspberry, deleteTarjeta.getTarjeta(), deleteTarjeta.getProcedencia(), userLoggedIn);

                gestionTarjetasRepository.delete(deleteTarjeta);
                log.info("Deleting permanent employee card while the temporary card is active for employee with id: {}",acTarjetas.getIdCiaEmpleado());

            }
            //Añade la tarjeta temporal a la raspberry indicada
            addCard2RaspBerry(Integer.toString(acTarjetas.getIdCiaEmpleado()), acTarjetas.getTarjeta(), acTarjetas.getProcedencia(), userLoggedIn);
            //Guarda la tarjeta en base de datos
            gestionTarjetasRepository.save(acTarjetas);

            return gestionTarjetasRepository.findByTarjetaLike(acTarjetas.getTarjeta());

        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método para modificar las tarjetas de usuarios externos
     * @param acTarjetas Objeto tarjeta que va a ser modificado
     * @return AcTarjetas Objeto tarjeta que se ha modificado
     */
    @Override
    public AcTarjetas updateExternalUserCard(AcTarjetas acTarjetas) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            validateExternalUserCard(acTarjetas);
            if(acTarjetas.getTipoTarjeta().equals(TEMPORAL)){
                acTarjetas.setTipoTarjeta(TEMPORAL_NUMBER);
            }
            else{
                acTarjetas.setTipoTarjeta(PERMANENT_NUMBER);
            }

            //Añade la hora, los minutos y los segundo a la fecha de baja
            if(acTarjetas.getFechaBajaTarjeta() != null) {
                Calendar auxFechaBaja = Calendar.getInstance();
                auxFechaBaja.setTime(acTarjetas.getFechaBajaTarjeta());
                Calendar calendarBaja = Calendar.getInstance();
                calendarBaja.set(auxFechaBaja.get(Calendar.YEAR), auxFechaBaja.get(Calendar.MONTH),
                                 auxFechaBaja.get(Calendar.DATE), calendarBaja.get(Calendar.HOUR_OF_DAY),
                                 calendarBaja.get(Calendar.MINUTE), calendarBaja.get(Calendar.SECOND));

                Date fechaBaja = calendarBaja.getTime();
                acTarjetas.setFechaBajaTarjeta(fechaBaja);
            }
            gestionTarjetasRepository.updateExternalUserCard(
                    acTarjetas.getIdUsuario(),
                    acTarjetas.getTipoTarjeta(),
                    acTarjetas.getDescripcion(),
                    acTarjetas.getFechaBajaTarjeta(),
                    acTarjetas.getIdCiaUsuarioModi()
            );
            log.info(LOG_INFO + " - updated acTarjetas ",
                    userLoggedIn,
                    RequestMethod.POST);


           return gestionTarjetasRepository.findExternalUserCardById(acTarjetas.getIdUsuario());


        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para modificar las tarjetas de empleados
     * @param acTarjetas Objeto tarjeta que va a ser modificado
     * @return AcTarjetas Objeto tarjeta que se ha modificado
     */
    @Override
    public AcTarjetas updateEmployeeCard(AcTarjetas acTarjetas) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            //Validaciones
            validateTemporaryEmployeeCard(acTarjetas);
            if(acTarjetas.getTipoTarjeta().equals(TEMPORAL)){
                acTarjetas.setTipoTarjeta(TEMPORAL_NUMBER);
            }
            else{
                acTarjetas.setTipoTarjeta(PERMANENT_NUMBER);
            }

            //Añade la hora, los minutos y los segundo a la fecha de alta

            Calendar auxFechaAlta = Calendar.getInstance();
            auxFechaAlta.setTime(acTarjetas.getFechaAltaTarjeta());
            Calendar calendarAlta = Calendar.getInstance();
            calendarAlta.set(auxFechaAlta.get(Calendar.YEAR), auxFechaAlta.get(Calendar.MONTH),
                    auxFechaAlta.get(Calendar.DATE), calendarAlta.get(Calendar.HOUR_OF_DAY),
                    calendarAlta.get(Calendar.MINUTE), calendarAlta.get(Calendar.SECOND));

            Date fechaAlta = calendarAlta.getTime();
            acTarjetas.setFechaAltaTarjeta(fechaAlta);

            gestionTarjetasRepository.updateEmployeeCard(
                    acTarjetas.getIdCiaEmpleado(),
                    acTarjetas.getTarjeta(),
                    acTarjetas.getDescripcion(),
                    acTarjetas.getFechaAltaTarjeta(),
                    acTarjetas.getIdCiaUsuarioModi(),
                    acTarjetas.getProcedencia(),
                    acTarjetas.getAccesoCPD(),
                    acTarjetas.getAccesoAlmacen()
            );

            modifyCardFromRaspBerry(acTarjetas.getIdCiaEmpleado().toString(), acTarjetas.getTarjeta(), acTarjetas.getProcedencia(), userLoggedIn);

            //Inserto un registro en la tabla de EM_EMPLEADOS
            EmEmpleados empleado;
            empleado = empleadosRepository.findByIdCiaEmpleado(acTarjetas.getIdCiaEmpleado());

            empleadosRepository.updateEmployee(empleado.getIdCiaEmpleado(), acTarjetas.getTarjeta(), acTarjetas.getAccesoCPD(),
                    acTarjetas.getAccesoAlmacen(), empleado.getHorasSemanales(), empleado.getFechaAltaCia(),
                    empleado.getFechaBajaCia(), empleado.getNombre(), empleado.getPrimerApellido(), empleado.getSegundoApellido(),
                    empleado.getEmail(), empleado.getIdPuesto(), empleado.getIdOficina(), empleado.isExcluidoNotificaciones(),
                    empleado.getIdCiaManager(), empleado.getDiasVacacionesPasado(), empleado.isVacacionesPasadoNoCaducan(),
                    empleado.getDiasVacacionesPresente(), empleado.getDiasVacacionesFuturo(), acTarjetas.getIdCiaUsuarioModi());
            log.info(LOG_INFO + " - updated acTarjetas ",
                    userLoggedIn,
                    RequestMethod.POST);


            return gestionTarjetasRepository.findEmployeeCardByIdCia(acTarjetas.getIdCiaEmpleado());


        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que elimina la tarjeta de un empleado a partir de su idCia
     * @param idCiaEmpleado idCia del empleado al que pertenece la tarjeta que se va a dar de baja
     * @param userLoggedIn string con el nombre del usuario que realiza la operación
     * @return devuelve el objeto con la tarjeta que se va a eliminar
     * @throws IntranetException cuando no se encuentra el idCiaEmpleado en la tabla de AC_TARJETAS
     */
    public AcTarjetas deleteCardForEmployee(Integer idCiaEmpleado, String userLoggedIn) throws IntranetException {
        try{
            //validación
            AcTarjetas deleteTarjeta = gestionTarjetasRepository.findEmployeeCardByIdCia(idCiaEmpleado);
            if (deleteTarjeta == null) {
                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
            }
            log.info("Deleting external user card for employee with id: {}",idCiaEmpleado);

            deleteTarjeta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

            //Borra la tarjeta de la raspberry
            this.deleteCardFromRaspBerry(Integer.toString(deleteTarjeta.getIdCiaEmpleado()), deleteTarjeta.getTarjeta(), deleteTarjeta.getProcedencia(), userLoggedIn);

            //Borra la tarjeta de la tabla AC_TARJETAS
            gestionTarjetasRepository.delete(deleteTarjeta);

            //Pone a null el campo tarjeta de la tabla empleados
            EmEmpleados empleado;
            empleado = empleadosRepository.findByIdCiaEmpleado(deleteTarjeta.getIdCiaEmpleado());

            empleadosRepository.updateEmployee(empleado.getIdCiaEmpleado(), null, deleteTarjeta.getAccesoCPD(),
                    deleteTarjeta.getAccesoAlmacen(), empleado.getHorasSemanales(), empleado.getFechaAltaCia(),
                    empleado.getFechaBajaCia(), empleado.getNombre(), empleado.getPrimerApellido(), empleado.getSegundoApellido(),
                    empleado.getEmail(), empleado.getIdPuesto(), empleado.getIdOficina(), empleado.isExcluidoNotificaciones(),
                    empleado.getIdCiaManager(), empleado.getDiasVacacionesPasado(), empleado.isVacacionesPasadoNoCaducan(),
                    empleado.getDiasVacacionesPresente(), empleado.getDiasVacacionesFuturo(), empleado.getIdCiaUsuarioModi());

            log.debug("[{}] Tarjeta con id[{}] dada de baja. Usuario_modificacion=[{}], fechaBaja=[{}]", userLoggedIn,
                    idCiaEmpleado,deleteTarjeta.getIdCiaUsuarioModi(), deleteTarjeta.getFechaModi());
            return deleteTarjeta;
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que elimina la tarjeta de un usuario externo a partir de su código de usuario
     * @param idUsuario del usuario externo del que se quiere eliminar la tarjeta
     * @param userLoggedIn código del empleado que está realizando la operación
     * @throws IntranetException cuando no se encuentra el idUsuario en la tabla de AC_TARJETAS
     */
    public AcTarjetas deleteCardForExternalUser(Integer idUsuario, String userLoggedIn) throws IntranetException {
        try{
            AcTarjetas tarjeta = gestionTarjetasRepository.findExternalUserCardById(idUsuario);
            if (tarjeta == null){
                throw new IntranetException(EXTERNAL_USER_CARD_NOT_FOUND);
            }
            log.info("Deleting external user card with user code: {}",idUsuario);
            tarjeta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            //Borra la tarjeta de la raspberry
            this.deleteCardFromRaspBerry(Integer.toString(tarjeta.getIdUsuario()), tarjeta.getTarjeta(), tarjeta.getProcedencia(), userLoggedIn);

            gestionTarjetasRepository.delete(tarjeta);
            return tarjeta;
        }catch (Exception e){
            log.info("Error deleting external user card");
            log.error(LOG_ERROR_RESPONSE, userLoggedIn ,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn,Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que registra en la tabla AC_TARJETAS la tarjeta permanente que un empleado tiene asignada en la tabla
     * EM_EMPLEADOS. Para que funcione el empleado no tiene que tener previamente ninguna tarjeta registrada
     * @param empleado el empleado al que se le quiere activar la tarjeta
     * @param userLoggedIn nombre del usuario que realiza la operación
     * @param userLoggedIdCia idCia del usuario que realiza la operación
     * @return objeto AcTarjetas de la nueva tarjeta creada
     * @throws IntranetException cuando el empleado no se ha encontrado, cuando el empleado no tiene tarjeta permanente
     *         registrada en la tabla EM_EMPLEADOS o cuando ya tiene una tarjeta registrada en AC_TARJETAS
     */
    public AcTarjetas registerPermanentCardForEmployee(EmEmpleados empleado, String userLoggedIn, int userLoggedIdCia)
            throws IntranetException{
        try{
            //validación
            if (empleado == null) {
                throw new IntranetException(EMPLOYEE_NOT_FOUND);
            }
            if (empleado.getTarjeta() == null) {
                throw new IntranetException(CARD_NULL);
            }
            AcTarjetas deleteTarjeta = gestionTarjetasRepository.getEmployeeCardById(empleado.getIdCiaEmpleado());
            if (deleteTarjeta != null) {
                throw new IntranetException(CARD_ALREADY_REGISTER_FOR_EMPLOYEE);
            }
            log.info("Registering permanent user card with id: {} for employee with code: {}",
                    empleado.getTarjeta(), empleado.getIdCiaEmpleado());

            AcTarjetas newTarjeta = new AcTarjetas();
            newTarjeta.setTarjeta(empleado.getTarjeta());
            newTarjeta.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
            if (empleado.getIdOficina()==1){
                newTarjeta.setProcedencia("Madrid");
            }
            else {
                newTarjeta.setProcedencia("Cuenca");
            }


            newTarjeta.setTipoTarjeta("1");
            newTarjeta.setIdCiaUsuarioAlta(userLoggedIdCia);
            newTarjeta.setDescripcion(empleado.getNombre() + " " + empleado.getPrimerApellido() + " " +
                    empleado.getSegundoApellido());
            newTarjeta.setAccesoCPD(empleado.isAccesoCPD());
            newTarjeta.setAccesoAlmacen(empleado.isAccesoAlmacen());

            //Fecha de alta de la tarjeta
            Calendar auxFechaAlta = Calendar.getInstance();
            auxFechaAlta.setTime(empleado.getFechaAltaCia());
            Calendar calendarAlta = Calendar.getInstance();
            calendarAlta.set(auxFechaAlta.get(Calendar.YEAR), auxFechaAlta.get(Calendar.MONTH),
                    auxFechaAlta.get(Calendar.DATE), calendarAlta.get(Calendar.HOUR_OF_DAY),
                    calendarAlta.get(Calendar.MINUTE), calendarAlta.get(Calendar.SECOND));

            Date fechaAlta = calendarAlta.getTime();
            newTarjeta.setFechaAltaTarjeta(fechaAlta);

            gestionTarjetasRepository.save(newTarjeta);
            log.debug("[{}] Tarjeta permanente con id[{}] para el usuario con código [{}] se ha registrado", userLoggedIn,
                    empleado.getTarjeta(), empleado.getIdCiaEmpleado());
            return newTarjeta;
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    /////////////////////////////////////Servicios para comunicarse con las Raspberries//////////////////////////////////
    /**
     * Método que añade una tarjeta de un usuario de la base de datos de la raspberry indicada en la procedencia.
     * @param idEmpleado id del empleado que tiene asignada la tarjeta
     * @param numTarjeta código de la tarjeta
     * @param procedencia raspberry de la cual se quiere borrar la tarjeta
     * @param usserLogged usuario que esta realizando la operación
     * @return respuesta con solo el HttpStatus
     */
    public ResponseEntity<String> addCard2RaspBerry(String idEmpleado, String numTarjeta, String procedencia,
                                                    String usserLogged) throws IntranetException{
        log.info("Request to remove card from Raspberry: {} with user: {} and card: {}",procedencia, idEmpleado,
                numTarjeta);
        String uri;
        String params = "{ \"idEmpleado\" : "+ "\"" + idEmpleado + "\"" +" , \"numTarjeta\" : "+  "\"" + numTarjeta + "\"" +" }";
        String paramsMD5=getMd5(params);

        try{
            uri =  env.getProperty(PROPERTIES_PREFIX + procedencia)  + "/vincularTarjeta";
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
        }catch (ResourceAccessException e) {
            log.error(LOG_ERROR_CONNECTION,
                    SecurityUtils.getCurrentUserLogin(), procedencia, IntranetException.class.getSimpleName());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        }catch (Exception e){
            log.info("Failure to connect to the server to register the card");
            log.error(LOG_ERROR_RESPONSE, usserLogged ,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, usserLogged,Utilities.printStackTrace(e));
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Método que modifica el código de la tarjeta de un usuario de la base de datos de la raspberry indicada en la
     * procedencia
     * @param idEmpleado id del empleado que tiene asignada la tarjeta
     * @param numTarjeta código de la tarjeta
     * @param procedencia raspberry de la cual se quiere borrar la tarjeta
     * @param usserLogged usuario que esta realizando la operación
     * @return respuesta con solo el HttpStatus
     */
    public ResponseEntity<String> modifyCardFromRaspBerry(String idEmpleado, String numTarjeta,String procedencia,
                                                          String usserLogged) throws IntranetException{
        log.info("Request to modify card from Raspberry: {} with user: {} and card: {}",procedencia, idEmpleado,
                numTarjeta);
        String uri;
        String params = "{ \"idEmpleado\" : "+ "\"" + idEmpleado + "\"" +" , \"numTarjeta\" : "+
                "\"" + numTarjeta + "\"" +" }";
        String paramsMD5=getMd5(params);

        try{
            uri = env.getProperty(PROPERTIES_PREFIX + procedencia) + "/modificarTarjeta";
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
        }catch (ResourceAccessException e) {
            log.error(LOG_ERROR_CONNECTION,
                    SecurityUtils.getCurrentUserLogin(), procedencia, IntranetException.class.getSimpleName());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        }catch (Exception e){
            log.info("Failure to connect to the server to modify the card");
            log.error(LOG_ERROR_RESPONSE, usserLogged ,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, usserLogged,Utilities.printStackTrace(e));
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Método que elimina la tarjeta de un usuario de la base de datos de la raspberry indicada en la procedencia
     * @param idEmpleado id del empleado que tiene asignada la tarjeta
     * @param numTarjeta código de la tarjeta
     * @param procedencia raspberry de la cual se quiere borrar la tarjeta
     * @param usserLogged usuario que esta realizando la operación
     * @return respuesta con solo el HttpStatus
     */
    public ResponseEntity<String> deleteCardFromRaspBerry(String idEmpleado, String numTarjeta, String procedencia,
                                                          String usserLogged) throws IntranetException{
        log.info("Request to remove card from Raspberry: {} with user: {} and card: {}",procedencia, idEmpleado,
                numTarjeta);
        String uri;
        String params = "{ \"idEmpleado\" : "+ "\"" + idEmpleado + "\"" +" , \"numTarjeta\" : "+
                "\"" + numTarjeta + "\"" +" }";

        String paramsMD5=getMd5(params);

        try{
            uri = env.getProperty(PROPERTIES_PREFIX + procedencia) + "/eliminarTarjetas";
            String intracrypt = encryptSign(paramsMD5);
            ResponseEntity<String> response = restTemplate.exchange(uri+"?s="+ intracrypt + "&h="+ "",
                    HttpMethod.POST,new HttpEntity<>(params),String.class);
            log.info("The status code of the communication has been the : {}", response.getStatusCode().value());
            if(response.getStatusCode().value()==200){
                log.info("[{}] Card removed successfully", usserLogged);
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                log.info("[{}] The server could not delete the user's card, status code : {}", usserLogged,
                        response.getStatusCode().value());
            }
        }catch (ResourceAccessException e) {
            log.error(LOG_ERROR_CONNECTION,
                    SecurityUtils.getCurrentUserLogin(), procedencia, IntranetException.class.getSimpleName());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        }catch (Exception e){
            log.info("[{}] Failure to connect to the server to delete the card", usserLogged);
            log.error(LOG_ERROR_RESPONSE, usserLogged ,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, usserLogged,Utilities.printStackTrace(e));
        }

        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);

    }

    /**
     * Método para obtener la lista de fichajes de la raspberry realizados desde la fecha de inicio indicada y durante
     * los 7 dias siguientes
     * @param dateTimeInicio fecha de inicio desde la que se empiezan a recoger los fichajes
     * @param procedencia raspberry de la que se quieren obtener
     * @param usserLogged usuario que esta realizando la operación
     * @return lista con los fichajes obtenidos
     * @throws IntranetException cuando no puede comunicarse ocn la raspberry
     */
    public List<FichajesControlAccesoDTO> getSignsFromRapsBerry(Date dateTimeInicio, String procedencia,
                                                                              String usserLogged) throws IntranetException, ParseException {
        log.info("Request to get access log from: {}",procedencia);
        String uri;
        List<FichajesControlAccesoDTO> listaTarjetas = null;
        //La base de datos de la raspberry guarda los timestamp como un entero que representa los segundos que han
        //pasado desde el 1 de Enero de 1970, 00:00:00 (UTC), el objeto Date por defecto trabaja en milisegundos por lo
        //que hay que dividir entre mil para pasarlo a segundos y que lo entienda correctamente la aplicación de la
        //raspberry
        String params = "{ \"ts\" : "+(int)(dateTimeInicio.getTime()/1000)+" }";

        String paramsMD5=getMd5(params);

        try{
            listaTarjetas = new ArrayList<>();
            uri = env.getProperty(PROPERTIES_PREFIX + procedencia) + "/logAccesoNoDelete";
            String intracrypt = encryptSign(paramsMD5);
            ResponseEntity<String> response = restTemplate.exchange(uri+"?s="+ intracrypt + "&h="+ "",
                    HttpMethod.POST,new HttpEntity<>(params),String.class);
            log.info("[{}] The status code of the communication has been the : {}", usserLogged, response.getStatusCode().value());
            if(response.getStatusCode().value()==200){
                log.info("[{}] Logs successfully obtained", usserLogged);
                listaTarjetas.addAll(this.parseJsonToAccessSigns(response.getBody()));

            }else{
                log.info("[{}] The server could not get log data, status code : {}", usserLogged,
                        response.getStatusCode().value());
            }
            return listaTarjetas;
        }catch (ResourceAccessException e) {
            log.error(LOG_ERROR_CONNECTION,
                    SecurityUtils.getCurrentUserLogin(), procedencia, IntranetException.class.getSimpleName());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        }catch (Exception e){
            log.info("[{}] Failure complete the operation", usserLogged);
            log.error(LOG_ERROR_RESPONSE, usserLogged ,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, usserLogged,Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para parsear los datos recibidos de la raspberry y obtener una lista de FichajesControlAccesoDTO
     * @param logJson String con la información a convertir
     * @return lista con los datos obtenidos
     * @throws ParseException cuando ocurre un error al parsear los datos al inicio
     */
    private List<FichajesControlAccesoDTO> parseJsonToAccessSigns(String logJson) throws ParseException {

        List<FichajesControlAccesoDTO> listaFichajesControlAcceso = new ArrayList<>();
        Date dateAux;

        if (logJson != null) {
            JSONParser jsonParser = new JSONParser();
            JSONObject jsonObject;
            JSONArray arrayLogsJson;
            try{
                jsonObject = (JSONObject) jsonParser.parse(logJson);
                arrayLogsJson = (JSONArray) jsonObject.get("data");
            }catch (ParseException e){
                log.error("Error when parsing JSON to AcessLog");
                throw e;
            }

            FichajesControlAccesoDTO fichajesControlAccesoDTO;

            for (Object logObject : arrayLogsJson) {

                fichajesControlAccesoDTO= new FichajesControlAccesoDTO();

                fichajesControlAccesoDTO.setIdUsuario(
                        Integer.parseInt(((JSONObject) logObject).get("idEmpleado").toString()));
                fichajesControlAccesoDTO.setTarjetaControlAcceso(
                        (String) ((JSONObject) logObject).get("card"));
                fichajesControlAccesoDTO.setTarjetaControlAcceso(
                        fichajesControlAccesoDTO.getTarjetaControlAcceso().replaceAll("["+'\u0002'+ '\u0003' + "]",""));
                fichajesControlAccesoDTO.setPuerta(
                        Integer.parseInt(((JSONObject) logObject).get("puerta").toString()));
                fichajesControlAccesoDTO.setFichajeValido(
                        Integer.parseInt(((JSONObject) logObject).get("idEmpleado").toString()) != -1);

                dateAux = new Date();
                //Como la raspberry almacena el timestamp como los segundos que pasaron desde la fecha de referencia
                //(01/01/1970 00:00:00 UTC) y el objeto Date trabaja con milisegundos, hay que multiplicar por 1000
                dateAux.setTime(Long.parseLong(((JSONObject) logObject).get("ts").toString())*1000);
                fichajesControlAccesoDTO.setFechaHoraFichaje(dateAux);

                listaFichajesControlAcceso.add(fichajesControlAccesoDTO);
            }
        }
        return listaFichajesControlAcceso;
    }


    ////////////////////////////////////////////////Servicios para los crons/////////////////////////////////////////////
    /**
     * Método para buscar y eliminar las tarjetas temporales que hayan caducado, tomando como referencia la fecha actual
     * Este método está pensado para ser utilizado desde un cron.
     * @param userLogged string con el nombre del usuario que realiza la operación
     * @param userLoggedIdCia idCia del usuario que realiza la operación
     */

    public void deleteExpiredTemporalCards(String userLogged, int userLoggedIdCia){

        List<AcTarjetas> expiredCards = gestionTarjetasRepository.findAllExpiredCardsForCurrentTimestamp();
        ResponseEntity<String> response;
        EmEmpleados empleado = null;
        AcTarjetas tarjetaRegistered;
        String modulosErrorDelete = "";

        if (expiredCards.isEmpty()){
            log.info("There is not expired card to delete");
            return;
        }

        for (AcTarjetas expiredCard: expiredCards) {
            try {
                boolean shouldBeModified = false;
                if (expiredCard.getIdCiaEmpleado() !=null){
                    empleado= empleadosRepository.findByIdCiaEmpleado(expiredCard.getIdCiaEmpleado());
                    if (empleado!=null) {
                        if (empleado.getFechaBajaCia() !=null) {
                            LocalDate fechaBajaCia = empleado.getFechaBajaCia().toLocalDate();
                            LocalDate currentDate = LocalDate.now();

                            if ((fechaBajaCia.compareTo(currentDate) >= 0)
                                    && empleado.getTarjeta() != null) {
                                shouldBeModified = true;
                            }
                        }else {
                            shouldBeModified = true;
                        }
                    }
                }

                if (shouldBeModified){
                    //Si es un empleado y tiene tarjeta permanente, lo que se hace es sustituir la tarjeta en lugar
                    //de eliminarla
                    deleteCardForEmployee(expiredCard.getIdCiaEmpleado(),userLogged);
                    //Se vuelve a activar la tarjeta permanente
                    tarjetaRegistered = registerPermanentCardForEmployee(empleado,userLogged,
                            userLoggedIdCia);
                    response = this.addCard2RaspBerry(
                            tarjetaRegistered.getIdCiaEmpleado().toString(),
                            tarjetaRegistered.getTarjeta(), tarjetaRegistered.getProcedencia(), userLogged);
                    if((response.getStatusCode().value()==400)){
                        log.info("ERROR when modifying the temporal card of the user with code: {} in {} access control",
                                expiredCard.getIdUsuario(), expiredCard.getProcedencia());
                        modulosErrorDelete = modulosErrorDelete.concat(expiredCard.getProcedencia() + ",");

                    }
                    //Si tiene acceso al CPD o al almacén se eliminan de alli
                    if (empleado.isAccesoAlmacen()){
                        this.deleteCardFromRaspBerry(
                                tarjetaRegistered.getIdCiaEmpleado().toString(),
                                tarjetaRegistered.getTarjeta(), ProcedenciaEnum.ALMACEN.getNombreOficina(), userLogged);
                        response = this.addCard2RaspBerry(
                                tarjetaRegistered.getIdCiaEmpleado().toString(),
                                tarjetaRegistered.getTarjeta(), ProcedenciaEnum.ALMACEN.getNombreOficina(), userLogged);
                        if((response.getStatusCode().value()==400)){
                            log.info("ERROR when modifying the temporal card of the user with code: {} in {} access control",
                                    expiredCard.getIdUsuario(), ProcedenciaEnum.ALMACEN.getNombreOficina());
                            modulosErrorDelete = modulosErrorDelete.concat(ProcedenciaEnum.ALMACEN.getNombreOficina() + ",");
                        }
                    }
                    if (empleado.isAccesoCPD()){
                        this.deleteCardFromRaspBerry(
                                tarjetaRegistered.getIdCiaEmpleado().toString(),
                                tarjetaRegistered.getTarjeta(), ProcedenciaEnum.CPD.getNombreOficina(), userLogged);
                        response = this.addCard2RaspBerry(
                                tarjetaRegistered.getIdCiaEmpleado().toString(),
                                tarjetaRegistered.getTarjeta(), ProcedenciaEnum.CPD.getNombreOficina(), userLogged);
                        if((response.getStatusCode().value()==400)){
                            log.info("ERROR when modifying the temporal card of the user with code: {} in {} access control",
                                    expiredCard.getIdUsuario(), ProcedenciaEnum.CPD.getNombreOficina());
                            modulosErrorDelete = modulosErrorDelete.concat(ProcedenciaEnum.CPD.getNombreOficina() + ",");
                        }
                    }

                }else {
                    if (expiredCard.getIdCiaEmpleado()!=null){
                        this.deleteCardForEmployee(expiredCard.getIdCiaEmpleado(), userLogged);
                    }else{
                        this.deleteCardForExternalUser(expiredCard.getIdUsuario(),userLogged);
                    }
                    //Si tiene acceso al CPD o al almacén se eliminan de alli
                    if(empleado!=null){
                        if (empleado.isAccesoAlmacen()){
                            response = this.deleteCardFromRaspBerry(
                                    Integer.toString(expiredCard.getIdCiaEmpleado()),
                                    expiredCard.getTarjeta(), ProcedenciaEnum.ALMACEN.getNombreOficina(), userLogged);
                            if((response.getStatusCode().value()==400)){
                                log.info("ERROR when deleting the temporal card of the user with code: {} in {} access control",
                                        expiredCard.getIdUsuario(), ProcedenciaEnum.ALMACEN.getNombreOficina());
                                modulosErrorDelete = modulosErrorDelete.concat(ProcedenciaEnum.ALMACEN.getNombreOficina() + ",");
                            }
                        }
                        if (empleado.isAccesoCPD()){
                            response = this.deleteCardFromRaspBerry(
                                    Integer.toString(expiredCard.getIdCiaEmpleado()),
                                    expiredCard.getTarjeta(), ProcedenciaEnum.CPD.getNombreOficina(), userLogged);
                            if((response.getStatusCode().value()==400)){
                                log.info("ERROR when deleting the temporal card of the user with code: {} in {} access control",
                                        expiredCard.getIdUsuario(), ProcedenciaEnum.CPD.getNombreOficina());
                                modulosErrorDelete = modulosErrorDelete.concat(ProcedenciaEnum.CPD.getNombreOficina() + ",");
                            }
                        }
                    }
                }
                if(modulosErrorDelete.length()>0){
                    sendRRHHEmailErrorDeleteCard(expiredCard.getIdCiaEmpleado(),modulosErrorDelete);
                }
                modulosErrorDelete="";
            }catch (Exception e){
                log.error(LOG_ERROR_RESPONSE,userLogged,e.getClass().getSimpleName(),
                        e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE,userLogged, Utilities.printStackTrace(e));
            }
        }
    }

    /**
     * Método para enviar un correo a RRHH cuando ha habido un error al eliminar una tarjeta
     * @param idCiaUsuario id cia del usuario al que pertenece la tarjeta en cuestión
     */
    private void sendRRHHEmailErrorDeleteCard(int idCiaUsuario, String moduloAcceso){
        try {
            /*
            mailSender.send(env.getProperty("mail.rrhh"), "",
                    "Tarjetas temporales: ERROR al Borrar",
                    "No se ha podido borrar la Tarjeta temporal del usuario con código: ["+ idCiaUsuario+
                    "] en el modulo de control de acceso de [" + moduloAcceso + "].");

             */

            emailService.avisoTarjetas("cardNoticeEmail", env.getProperty("mail.rrhh"),
                    "Tarjetas temporales: ERROR al Borrar",
                    "No se ha podido borrar la Tarjeta temporal del usuario con código: ["+ idCiaUsuario+
                            "] en el modulo de control de acceso de [" + moduloAcceso + "].");

            log.info("Sending the email to rrhh about the temporary business cards that could not be deleted");
        } catch (Exception e) {
            log.info("Error sending email to rrhh in en GestionTarjetasResource.java: {}", e.getMessage());
        }
    }

    /**
     * Servicio para eliminar las tarjetas de los empleados que han sido dados de baja
     * @param userLogged usuario que llama a la operación
     * @param userLoggedIdCia idCia del usuario que llama a la operación
     */

    public void deleteDischargedEmployeeCards(String userLogged, Integer userLoggedIdCia){
        EmEmpleados empleado;
        List<AcTarjetas> tarjetasDDBB= gestionTarjetasRepository.findCardsOfDischargedEmployees();

        //Primero se revisan las tarjetas que hay en la raspberry
        try {
            for (AcTarjetas tarjetaDDBB : tarjetasDDBB){
                empleado = empleadosRepository.findByIdCiaEmpleado(tarjetaDDBB.getIdCiaEmpleado());

                log.info("[{}] The employee with code {} has been discharged and has an active card."+
                                "Card with code {} will be disabled",userLogged, empleado.getIdCiaEmpleado(),
                        tarjetaDDBB.getTarjeta());
                this.deleteCardForEmployee(tarjetaDDBB.getIdCiaEmpleado(),userLogged);

                if (empleado.isAccesoCPD()){
                    this.deleteCardFromRaspBerry(tarjetaDDBB.getIdCiaEmpleado().toString(),tarjetaDDBB.getTarjeta(),
                            ProcedenciaEnum.CPD.getNombreOficina(),userLogged);
                }
                if (empleado.isAccesoAlmacen()){
                    this.deleteCardFromRaspBerry(tarjetaDDBB.getIdCiaEmpleado().toString(),tarjetaDDBB.getTarjeta(),
                            ProcedenciaEnum.ALMACEN.getNombreOficina(),userLogged);
                }

                empleado.setTarjeta(null);

                empleadosRepository.updateEmployee(empleado.getIdCiaEmpleado(),
                        empleado.getTarjeta(), empleado.isAccesoCPD(), empleado.isAccesoAlmacen(),
                        empleado.getHorasSemanales(), empleado.getFechaAltaCia(),
                        empleado.getFechaBajaCia(), empleado.getNombre(),
                        empleado.getPrimerApellido(), empleado.getSegundoApellido(),
                        empleado.getEmail(), empleado.getIdPuesto(), empleado.getIdOficina(),
                        empleado.isExcluidoNotificaciones(), empleado.getIdCiaManager(),
                        empleado.getDiasVacacionesPasado(), empleado.isVacacionesPasadoNoCaducan(),
                        empleado.getDiasVacacionesPresente(), empleado.getDiasVacacionesFuturo(),
                        empleado.getIdCiaUsuarioModi());
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE,userLogged,e.getClass().getSimpleName(),
                    e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE,userLogged, Utilities.printStackTrace(e));
        }

    }

    /**
     * Funcion para revisar las tarjetas de las raspberrys y las almacenadas en BBDD y comprobar que coincidan, si no lo
     * hacen se envia un correo a rrhh
     * @param userLogged usuario que ha iniciado la operación
     * @param userLoggedIdCia código cia del usuario que ha iniciado la operación
     */
    public void checkRegisteredCards(String userLogged, Integer userLoggedIdCia){
        List<TarjetasControlAccesoDTO> tarjetasMadrid = new ArrayList<>();
        List<TarjetasControlAccesoDTO> tarjetasCuenca = new ArrayList<>();
        List<TarjetasControlAccesoDTO> tarjetasCPD = new ArrayList<>();
        List<TarjetasControlAccesoDTO> tarjetasAlmacen = new ArrayList<>();
        AcTarjetas tarjetaEmpleado;
        AcTarjetas tarjetaUsuarioExterno;
        StringBuilder listaErroresDetectados = new StringBuilder(1);
        String errorMessageAux = "";

        try{
            tarjetasMadrid = this.getAccessControlCardsBySite(ProcedenciaEnum.MADRID.getNombreOficina(),userLogged);
            tarjetasCuenca = this.getAccessControlCardsBySite(ProcedenciaEnum.CUENCA.getNombreOficina(),userLogged);
            tarjetasCPD= this.getAccessControlCardsBySite(ProcedenciaEnum.CPD.getNombreOficina(),userLogged);
            tarjetasAlmacen = this.getAccessControlCardsBySite(ProcedenciaEnum.ALMACEN.getNombreOficina(),userLogged);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE,userLogged,e.getClass().getSimpleName(),
                    e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE,userLogged, Utilities.printStackTrace(e));
        }

        List<List<TarjetasControlAccesoDTO>> listasTarjetasProcedencia = new ArrayList<>();
        listasTarjetasProcedencia.add(tarjetasMadrid);
        listasTarjetasProcedencia.add(tarjetasCuenca);
        listasTarjetasProcedencia.add(tarjetasCPD);
        listasTarjetasProcedencia.add(tarjetasAlmacen);

        List<String> procedencias = new ArrayList<>();
        procedencias.add(ProcedenciaEnum.MADRID.getNombreOficina());
        procedencias.add(ProcedenciaEnum.CUENCA.getNombreOficina());
        procedencias.add(ProcedenciaEnum.CPD.getNombreOficina());
        procedencias.add(ProcedenciaEnum.ALMACEN.getNombreOficina());

        //Esta variable sirve para saber en que iteración del bucle principal esta la aplicación, es importante saber de
        //que raspberry son las tarjetas ya que para el CPD y Almacén el DTO puede ser el mismo y no se podría diferenciar
        int iteracion = 0;
        for (List<TarjetasControlAccesoDTO> tarjetasProcedencia : listasTarjetasProcedencia){
            for (TarjetasControlAccesoDTO tarjetaDTO : tarjetasProcedencia){
                tarjetaEmpleado = gestionTarjetasRepository.findEmployeeCardByIdCia(tarjetaDTO.getIdUsuario());
                tarjetaUsuarioExterno = gestionTarjetasRepository.findExternalUserCardById(tarjetaDTO.getIdUsuario());
                try{
                    if (tarjetaEmpleado!=null){
                        if (!tarjetaEmpleado.getTarjeta().equals(tarjetaDTO.getTarjetaControlAcceso())){
                            errorMessageAux = "<br/>-Código empleado: " + tarjetaDTO.getIdUsuario() + ", nombre: "+
                                    tarjetaEmpleado.getDescripcion() + ", discordancia en el módulo de: " +
                                    procedencias.get(iteracion) + ". Tarjeta registrada: " +
                                    tarjetaEmpleado.getTarjeta()+ ", tarjeta almacenada en el módulo: " +
                                    tarjetaDTO.getTarjetaControlAcceso() + ".";
                            //Si las tarjetas son diferentes en la BBDD de la intranet y en la de la raspberry se envía el correo
                            listaErroresDetectados.setLength(listaErroresDetectados.length()+errorMessageAux.length());
                            listaErroresDetectados.append(errorMessageAux);
                        }
                    }else if (tarjetaUsuarioExterno!=null){
                        if (!tarjetaUsuarioExterno.getTarjeta().equals(tarjetaDTO.getTarjetaControlAcceso())){
                            errorMessageAux = "<br/>-Código usuario: " + tarjetaDTO.getIdUsuario() +
                                    ", descripción de la "+ "tarjeta: "+ tarjetaUsuarioExterno.getDescripcion() +
                                    ", discordancia en el módulo de: " + procedencias.get(iteracion) +
                                    ". Tarjeta registrada: " + tarjetaUsuarioExterno.getTarjeta() +
                                    ", tarjeta almacenada en el módulo: " + tarjetaDTO.getTarjetaControlAcceso()
                                    + ".";
                            //Si las tarjetas son diferentes en la BBDD de la intranet y en la de la raspberry se envía el correo
                            listaErroresDetectados.setLength(listaErroresDetectados.length()+errorMessageAux.length());
                            listaErroresDetectados.append(errorMessageAux);
                        }
                    }else {
                        log.info("[{}] A card for user with code {} has been detected in the {} access "+
                                        "control that is not active, it will be deleted.",userLogged,
                                tarjetaDTO.getIdUsuario(), procedencias.get(iteracion) );
                        this.deleteCardFromRaspBerry(tarjetaDTO.getIdUsuario().toString(),
                                tarjetaDTO.getTarjetaControlAcceso(),procedencias.get(iteracion), userLogged);
                    }

                }catch (Exception e){
                    log.error(LOG_ERROR_RESPONSE, userLogged,e.getClass().getSimpleName(), e.getMessage());
                    errorLog.error(ERROR_LOG_RESPONSE, userLogged,Utilities.printStackTrace(e));
                }
            }
            iteracion++;
        }
        if (listaErroresDetectados.length()>1){
            sendRRHHEmailCardsDoNotMatch(listaErroresDetectados.toString());
        }

    }

    private void sendRRHHEmailCardsDoNotMatch(String listaErrores){
        try {
            /*mailSender.send(env.getProperty("mail.rrhh"), "",
                    "Error en los registros de las tarjetas",
                    "Se han detectado discordancias entre los datos de las tarjetas asignadas y las tarjetas"+
                            " almacenadas en los módulos de control de acceso. A continuación se listan los usuarios"+
                            " a los que los códigos de las tarjetas no les coinciden: <br/>" + listaErrores + "<br/>"
            );

             */
            emailService.avisoTarjetas("cardNoticeEmail", env.getProperty("mail.rrhh"),
                    "Error en los registros de las tarjetas",
                    "Se han detectado discordancias entre los datos de las tarjetas asignadas y las tarjetas"+
                            " almacenadas en los módulos de control de acceso. A continuación se listan los usuarios"+
                            " a los que los códigos de las tarjetas no les coinciden: <br/>" + listaErrores + "<br/>"
                    );
            log.info("Sending the email to rrhh about the cards that not match with data in raspberrys.");
        } catch (Exception e) {
            log.info("Error sending email to rrhh in GestionTarjetasResource.java: {}", e.getMessage());
        }
    }

    /**
     * Servicio para volcar los fichajes de las raspberries en la base de datos
     * @param userLoggedIdCia idCia del usuario que llama a la operación
     * @param userLogged nombre de usuario que llama a la operación
     * @throws IntranetException si no se puede detectar la ultima fecha en la que se realizo un volcado
     */

    public void getSignsFromRaspberriesAndSaveInDataBase(int userLoggedIdCia, String userLogged) throws IntranetException{
        List<FichajesControlAccesoDTO> fichajesMadrid = new ArrayList<>();
        List<FichajesControlAccesoDTO> fichajesCuenca = new ArrayList<>();
        List<FichajesControlAccesoDTO> fichajesCPD = new ArrayList<>();
        List<FichajesControlAccesoDTO> fichajesAlmacen = new ArrayList<>();
        List<List<FichajesControlAccesoDTO>> listasTarjetas = new ArrayList<>();
        listasTarjetas.add(fichajesMadrid);
        listasTarjetas.add(fichajesCuenca);
        listasTarjetas.add(fichajesCPD);
        listasTarjetas.add(fichajesAlmacen);

        Date ultimaFechaFichajesCorrectos;
        Date fechaHoraActual;

        String raspDondeHaFallado = "";
        boolean madridFailed = false;
        boolean cuencaFailed = false;
        boolean cpdFailed = false;
        boolean almacenFailed = false;

        AcMantenimientoFichajes ultimoVolcado = mantenimientoFichajesRepository.findMantenimientoById(1);
        fechaHoraActual = mantenimientoFichajesRepository.getCurrentTimestamp();
        if (ultimoVolcado != null){
            ultimaFechaFichajesCorrectos = ultimoVolcado.getFechaRegistro();
        }else{
            log.error("[{}] There is no information about last signs dump date in database", userLogged);
            throw new IntranetException(LAST_SIGNS_DUMP_DATE_NOT_FOUND);
        }

        ZonedDateTime dateTimeAux = ZonedDateTime.ofInstant(ultimaFechaFichajesCorrectos.toInstant(),
                ZoneId.of("Europe/Madrid"));

        Date fechaInicio;

        AcFichajes lastFichaje = fichajesRepository.getLastFichajeNotOnline();
        AcFichajesErroneos lastFichajeErroneo = fichajesErroneosRepository.getLastFichaje();
        AcFichajesExternos lastFichajeExterno = fichajesExternosRepository.getLastFichaje();

        Date dateLastFichaje = new Date();
        Date dateLastFichajeErroneo = new Date();
        Date dateLastFichajeExterno = new Date();

        if (lastFichaje == null){
            dateLastFichaje.setTime(0);
        }else {
            dateLastFichaje = lastFichaje.getHoraFichaje();
        }

        if (lastFichajeErroneo == null){
            dateLastFichajeErroneo.setTime(0);
        }else {
            dateLastFichajeErroneo = lastFichajeErroneo.getHoraFichaje();
        }

        if (lastFichajeExterno == null){
            dateLastFichajeExterno.setTime(0);
        }else {
            dateLastFichajeExterno = lastFichajeExterno.getHoraFichaje();
        }

        //Como la raspberry solo devuelve datos en periodos de 7 dias, hay que repetir la consulta tantas veces como sean
        //necesarias para obtener los datos hasta la fecha actual
        while (dateTimeAux.compareTo(ZonedDateTime.now())<1){
            fechaInicio = Date.from(dateTimeAux.toInstant());
            try{
                fichajesMadrid.addAll(this.getSignsFromRapsBerry(fechaInicio,ProcedenciaEnum.MADRID.getNombreOficina(),userLogged));
             }catch (Exception e){
                log.error(LOG_ERROR_RESPONSE,userLogged,e.getClass().getSimpleName(),
                        e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE,userLogged, Utilities.printStackTrace(e));
                madridFailed = true;
            }
            try{
                fichajesCuenca.addAll(this.getSignsFromRapsBerry(fechaInicio, ProcedenciaEnum.CUENCA.getNombreOficina(),userLogged));
            }catch (Exception e){
                log.error(LOG_ERROR_RESPONSE,userLogged,e.getClass().getSimpleName(),
                        e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE,userLogged, Utilities.printStackTrace(e));
                cuencaFailed = true;
            }

            try{
                fichajesCPD.addAll(this.getSignsFromRapsBerry(fechaInicio, ProcedenciaEnum.CPD.getNombreOficina(),userLogged));
            }catch (Exception e){
                log.error(LOG_ERROR_RESPONSE,userLogged,e.getClass().getSimpleName(),
                        e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE,userLogged, Utilities.printStackTrace(e));
                cpdFailed = true;
            }
            try {
                fichajesAlmacen.addAll(this.getSignsFromRapsBerry(fechaInicio, ProcedenciaEnum.ALMACEN.getNombreOficina(),userLogged));
            }catch (Exception e){
                log.error(LOG_ERROR_RESPONSE,userLogged,e.getClass().getSimpleName(),
                        e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE,userLogged, Utilities.printStackTrace(e));
                almacenFailed = true;
            }
            dateTimeAux = dateTimeAux.plusDays(7);
        }

        //Si en una de las raspberries falla la obtención de los datos aunque sea 1 sola vez, se vacia su lista y no se vuelcan
        if(madridFailed){
            fichajesMadrid.clear();
        }
        if(cuencaFailed){
            fichajesCuenca.clear();
        }
        if(cpdFailed){
            fichajesCPD.clear();
        }
        if(almacenFailed){
            fichajesAlmacen.clear();
        }

        int idProcedencia = 1;
        AcFichajes fichajesAux;
        AcFichajesExternos fichajesExternosAux;
        AcFichajesErroneos fichajesErroneosAux;
        AcTipoFichaje tipoFichajeAux;
        AcTipoProcedencia tipoProcedenciaAux;

        for (List<FichajesControlAccesoDTO> listaTarjetasRasp : listasTarjetas){
            for (FichajesControlAccesoDTO fichajeRasp : listaTarjetasRasp){
                tipoFichajeAux = new AcTipoFichaje();
                if (fichajeRasp.getPuerta()==0){
                    tipoFichajeAux.setNombre(TipoFichajesEnum.CONEXION.getNombreTipoFichajes());
                    tipoFichajeAux.setTipoFichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje());
                }else {
                    tipoFichajeAux.setNombre(TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes());
                    tipoFichajeAux.setTipoFichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje());
                }
                tipoProcedenciaAux = new AcTipoProcedencia();
                tipoProcedenciaAux.setIdOficina(ProcedenciaEnum.values()[idProcedencia].getIdProcedencia());
                tipoProcedenciaAux.setNombre(ProcedenciaEnum.values()[idProcedencia].getNombreOficina());

                try {
                    //Caso de fichaje no valido
                    if ((fichajeRasp.getIdUsuario()==-1)&&
                            (fichajeRasp.getFechaHoraFichaje().getTime()>dateLastFichajeErroneo.getTime())){
                        fichajesErroneosAux = new AcFichajesErroneos();
                        fichajesErroneosAux.setIdUsuario(fichajeRasp.getIdUsuario());
                        fichajesErroneosAux.setHoraFichaje(fichajeRasp.getFechaHoraFichaje());
                        fichajesErroneosAux.setTarjeta(fichajeRasp.getTarjetaControlAcceso());

                        fichajesErroneosAux.setAcTipoFichaje(tipoFichajeAux);

                        fichajesErroneosAux.setAcTipoProcedencia(tipoProcedenciaAux);

                        fichajesErroneosRepository.save(fichajesErroneosAux);

                    }else if(fichajeRasp.getIdUsuario() >=10000 &&
                            (fichajeRasp.getFechaHoraFichaje().getTime()>dateLastFichajeExterno.getTime())) {
                        //Caso de fichaje de usuario externo
                        fichajesExternosAux = new AcFichajesExternos();
                        fichajesExternosAux.setIdUsuario(fichajeRasp.getIdUsuario());
                        fichajesExternosAux.setHoraFichaje(fichajeRasp.getFechaHoraFichaje());
                        fichajesExternosAux.setTarjeta(fichajeRasp.getTarjetaControlAcceso());

                        fichajesExternosAux.setAcTipoFichaje(tipoFichajeAux);

                        fichajesExternosAux.setAcTipoProcedencia(tipoProcedenciaAux);

                        fichajesExternosRepository.save(fichajesExternosAux);

                    }else if (fichajeRasp.getFechaHoraFichaje().getTime()>dateLastFichaje.getTime()){
                        //Caso de fichaje de empleado
                        fichajesAux = new AcFichajes();
                        fichajesAux.setIdCiaEmpleado(fichajeRasp.getIdUsuario());
                        fichajesAux.setHoraFichaje(fichajeRasp.getFechaHoraFichaje());
                        fichajesAux.setTarjeta(fichajeRasp.getTarjetaControlAcceso());

                        fichajesAux.setAcTipoFichaje(tipoFichajeAux);

                        fichajesAux.setAcTipoProcedencia(tipoProcedenciaAux);

                        fichajesRepository.save(fichajesAux);
                    }
                }catch (Exception e){
                    log.error(LOG_ERROR_RESPONSE,userLogged,e.getClass().getSimpleName(),
                            e.getMessage());
                    errorLog.error(ERROR_LOG_RESPONSE,userLogged, Utilities.printStackTrace(e));

                    switch (idProcedencia){
                        case 1:
                            madridFailed = true;
                            break;
                        case 2:
                            cuencaFailed=true;
                            break;
                        case 3:
                            cpdFailed=true;
                            break;
                        case 4:
                            almacenFailed=true;
                            break;
                        default:
                            break;
                    }
                    break;
                }

            }
            idProcedencia++;
        }
        if (madridFailed){
            raspDondeHaFallado = raspDondeHaFallado.concat("<br/>-Madrid");
        }
        if (cuencaFailed){
            raspDondeHaFallado = raspDondeHaFallado.concat("<br/>-Cuenca");
        }
        if (cpdFailed){
            raspDondeHaFallado = raspDondeHaFallado.concat("<br/>-CPD");
        }
        if (almacenFailed){
            raspDondeHaFallado = raspDondeHaFallado.concat("<br/>-Almacén");
        }

        if (raspDondeHaFallado.length()>0){
            this.sendRRHHEmailGetSignsFromRaspberriesFailed(raspDondeHaFallado);
        }else {
            this.mantenimientoFichajesRepository.update(fechaHoraActual,1);
        }
    }

    /**
     * Método para enviar un correo a rrhh en caso de que falle el servicio para volcar los fichajes.
     * @param listaFallosRasp la lista con las raspberries en las que se han producido fallos, con el formato
     *                        correspondiente para incluirlo en el cuerpo del mensaje.
     */
    private void sendRRHHEmailGetSignsFromRaspberriesFailed(String listaFallosRasp){
        try {
            /*
            mailSender.send(env.getProperty("mail.rrhh"), "",
                    "Error al volcar los fichajes de las raspberries",
                    "Se ha producido un error al volcar los datos de las siguientes raspberries: <br/>" +
                            listaFallosRasp + "<br/>"
            );

             */
            emailService.avisoTarjetas("cardNoticeEmail", env.getProperty("mail.rrhh"),
                    "Error al volcar los fichajes de las raspberries",
                    "Se ha producido un error al volcar los datos de las siguientes raspberries: <br/>" +
                            listaFallosRasp + "<br/>"
            );

            log.info("Sending the email to rrhh about the error getting signs from raspberries");
        } catch (Exception e) {
            log.info("Error sending email to rrhh in GestionTarjetasResource.java: {}", e.getMessage());
        }
    }
    /////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////
    /**
     * Comprueba que los campos de la tarjeta de usuarios externos son válidos
     * @param acTarjetas Objeto tarjeta a validar
     * @throws IntranetException  NAME_NULL, EXTERNAL_USER_CARD_ALREADY_EXISTS, EXTERNAL_USER_CARD_NOT_FOUND, INVALID_DATES
     */
    private void validateExternalUserCard (AcTarjetas acTarjetas) throws IntranetException{

        Integer idUsuario = acTarjetas.getIdUsuario();
        String tarjeta = acTarjetas.getTarjeta();
        Date fechaBaja = acTarjetas.getFechaBajaTarjeta();
        Date fechaAlta = acTarjetas.getFechaAltaTarjeta();
        Date date = new Date();
        AcTarjetas tarjetaAux;

      //* Create validations *//
      if(idUsuario == null) {
          // Validación tarjeta
          if (tarjeta == null) {
              log.error("[{}] El campo tarjeta  no puede ser null. Lanzando {}",
                      SecurityUtils.getCurrentUserLogin(),
                      IntranetException.class.getSimpleName());
              throw new IntranetException(ErroresEnum.NAME_NULL);
          } else {   // Check tarjeta not exist already
              tarjetaAux = gestionTarjetasRepository.findByTarjetaLike(tarjeta);
              if (tarjetaAux != null) {
                  log.error("[{}] Usuario Externo con tarjeta {} ya existe. Lanzando {}",
                          SecurityUtils.getCurrentUserLogin(), tarjetaAux.getTarjeta(),
                          IntranetException.class.getSimpleName());
                  throw new IntranetException(ErroresEnum.EXTERNAL_USER_CARD_ALREADY_EXISTS);
              }
          }
      }
      //* Update validations *//
      else{
          if (tarjeta == null) {
              log.error("[{}] El campo tarjeta  no puede ser null. Lanzando {}",
                      SecurityUtils.getCurrentUserLogin(),
                      IntranetException.class.getSimpleName());
              throw new IntranetException(ErroresEnum.NAME_NULL);
          }
          tarjetaAux = gestionTarjetasRepository.findExternalUserCardById(idUsuario);

          if(tarjetaAux == null){
              log.error("[{}] Usuario externo con tarjeta {} no existe. Id [{}] no encontrado. Lanzando {}",
                      SecurityUtils.getCurrentUserLogin(), tarjeta, idUsuario, IntranetException.class.getSimpleName());
              throw new IntranetException(ErroresEnum.EXTERNAL_USER_CARD_NOT_FOUND);
          }
      }
        //Validación fechas
        if(fechaBaja != null) {
            if (fechaBaja.getTime() < date.getTime()) {
                log.error("[{}] La fecha de baja no puede ser anterior a la fecha actual. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_DATES);
            }
            if (fechaBaja.getTime() < fechaAlta.getTime()) {
                log.error("[{}] La fecha de baja no puede ser anterior a la fecha de alta. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_DATES);
            }
        }

        validateParamsLength(acTarjetas);

    }

    /**
     * Comprueba que los campos de la tarjeta de empleados son válidos
     * @param acTarjetas Objeto tarjeta a validar
     * @throws IntranetException  NAME_NULL, TEMPORARY_EMPLOYEE_CARD_ALREADY_EXISTS, INVALID_DATES
     */
    private void validateTemporaryEmployeeCard (AcTarjetas acTarjetas) throws IntranetException{

        Integer idCiaEmpleado = acTarjetas.getIdCiaEmpleado();
        String tarjeta = acTarjetas.getTarjeta();
        AcTarjetas tarjetaAux;

        //* Create validations *//
            // Validación tarjeta
            if (tarjeta == null) {
                log.error("[{}] El campo tarjeta no puede ser null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NAME_NULL);

            }  else {   // Check tarjeta not exists already
                tarjetaAux = gestionTarjetasRepository.findByTarjetaLike(tarjeta);
                if ((tarjetaAux != null) && (!acTarjetas.getIdCiaEmpleado().equals(tarjetaAux.getIdCiaEmpleado()))) {
                    log.error("[{}] La tarjeta temporal {} ya existe. Lanzando {}",
                            SecurityUtils.getCurrentUserLogin(), tarjetaAux.getTarjeta(),
                            IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.TEMPORARY_EMPLOYEE_CARD_ALREADY_EXISTS);
                }
            }

        validateParamsLength(acTarjetas);

    }

    /**
     * Comprueba que la longitud de los parametos de la tarjeta de usuarios externos son validos
     * @param acTarjetas Objeto tarjeta a validar
     * @throws IntranetException MAX_LENGTH_FIELD_EXCEEDED
     */
    private void validateParamsLength(AcTarjetas acTarjetas) throws IntranetException {
        if (acTarjetas.getTarjeta() != null && acTarjetas.getTarjeta().length() > 50) {
            log.error("[{}] El campo tarjeta de la tajeta invitado no puede exceder 50 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (acTarjetas.getDescripcion() != null && acTarjetas.getDescripcion().length() > 100) {
            log.error("[{}] El campo descripción de la tajeta invitado no puede exceder 100 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
    }

}

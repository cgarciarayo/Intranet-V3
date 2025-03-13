package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.FichajesControlAccesoDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.*;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.constants.TarjetasConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.ProcedenciaEnum;
import es.futurespace.intranet.utils.enums.TipoFichajesEnum;
import es.futurespace.intranet.utils.tarjetas.TarjetasUtil;
import org.springframework.http.*;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import jakarta.mail.MessagingException;
import java.math.BigInteger;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import static es.futurespace.intranet.utils.constants.LogConstants.*;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;

@Service
@Log4j2
public class GestionTarjetasServiceImpl implements GestionTarjetasService {

    private final GestionTarjetasRepository gestionTarjetasRepository;
    private final EmpleadosRepository empleadosRepository;
    private final AcMantenimientoFichajesRepository mantenimientoFichajesRepository;
    private final Environment env;
    private final RestTemplate restTemplate;
    private final EmailService emailService;
    private final AcFichajesRepository fichajesRepository;
    private final AcFichajesErroneosRepository fichajesErroneosRepository;
    private final AcFichajesExternosRepository fichajesExternosRepository;

    public GestionTarjetasServiceImpl(GestionTarjetasRepository gestionTarjetasRepository,
                                      AcMantenimientoFichajesRepository mantenimientoFichajesRepository,
                                      EmpleadosRepository empleadosRepository,
                                      Environment env, RestTemplate restTemplate,
                                      EmailService emailService, AcFichajesRepository fichajesRepository,
                                      AcFichajesErroneosRepository fichajesErroneosRepository,
                                      AcFichajesExternosRepository fichajesExternosRepository) {
        this.gestionTarjetasRepository = gestionTarjetasRepository;
        this.mantenimientoFichajesRepository = mantenimientoFichajesRepository;
        this.empleadosRepository = empleadosRepository;
        this.env = env;
        this.restTemplate = restTemplate;
        this.emailService = emailService;
        this.fichajesRepository = fichajesRepository;
        this.fichajesErroneosRepository = fichajesErroneosRepository;
        this.fichajesExternosRepository = fichajesExternosRepository;
    }

    /**
     * Método que realiza las llamadas a las raspberrys para traerse los datos de las tarjetas de empleados externos
     *
     * @param procedencia raspberry de la cual se quiere ver sus tarjetas
     * @param userLogged  string con el nombre del usuario que realiza la operación
     * @return devuelve la lista de tarjetas de todos los empleados
     * @throws IntranetException excepción que salta si hay un fallo en la conexión con la raspberry
     * @throws ParseException    excepción que salta si hay un fallo al parsear los datos en JSON a objetos
     */
/*
    public List<TarjetasControlAccesoDTO> getAccessControlCardsBySite(String procedencia, String userLogged)
            throws IntranetException, ParseException {

        String uri;
        String params = "{ \"ts\" : " + 2032655356L + " }";

        try {
            log.info("params: {}", params);
            String paramsMD5 = getMd5(params);
            log.info("paramsMD5: {}", paramsMD5);
            String intracrypt = encryptSign(paramsMD5);
            log.info("intracrypt: {}", intracrypt);

            List<TarjetasControlAccesoDTO> listaTarjetas = new ArrayList<>();

            uri = env.getProperty(TarjetasConstants.ACCESS_CONTROL + procedencia) + "/obtenerTarjetas";
            log.info("uri: {}", uri);
            ResponseEntity<String> tarjetasResponse = restTemplate.exchange(uri + "?s=" + intracrypt + "&h=" + "",
                    HttpMethod.POST, new HttpEntity<>(params), String.class);
            log.info(LogConstants.LOG_INFO_STATUS_CODE, procedencia,
                    tarjetasResponse.getStatusCode().value());

            if (tarjetasResponse.getStatusCode().value() == 200) {
                if (tarjetasResponse.getBody() != null) {
                    listaTarjetas.addAll(this.parseJsonToAccessCard(tarjetasResponse.getBody()));
                }
            } else {
                log.error(LogConstants.LOG_CONTROL_ACCESS,
                        SecurityUtils.getCurrentUserLogin(), procedencia, IntranetException.class.getSimpleName());
                throw new IntranetException(ACCESS_CONTROL_FAILED_REQUEST);
            }
            return listaTarjetas;

        } catch (ResourceAccessException e) {
            log.error(LogConstants.ERROR_LOG_RASPBERRY_CONNECTION, userLogged, procedencia, e.getMessage());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }
*/

    public List<TarjetasControlAccesoDTO> getAccessControlCardsBySite(String procedencia, String userLogged)
            throws IntranetException, ParseException {

        String uri = "";
        Long date=2032655356L;
        String params = "{ \"ts\" : "+date+" }";
        String paramsMD5=getMd5(params);

        try {
            log.info("params: {}", params);
            log.info("paramsMD5: {}", paramsMD5);
            String intracrypt = encryptSign(paramsMD5);
            String depc = decryptSign(intracrypt);
            log.info("intracrypt: {}", intracrypt);

            List<TarjetasControlAccesoDTO> listaTarjetas = new ArrayList<>();

            uri = env.getProperty(TarjetasConstants.ACCESS_CONTROL + procedencia) + "/obtenerTarjetas";
            log.info("uri: {}", uri);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<String> tarjetasResponse = restTemplate.exchange(uri+"?s="+ intracrypt +"&h="+ "",HttpMethod.POST,new HttpEntity<>(params),String.class);
            log.info(LogConstants.LOG_INFO_STATUS_CODE, procedencia,
                    tarjetasResponse.getStatusCode().value());

            if (tarjetasResponse.getStatusCode().value() == 200) {
                if (tarjetasResponse.getBody() != null) {
                    listaTarjetas.addAll(this.parseJsonToAccessCard(tarjetasResponse.getBody()));
                }
            } else {
                log.error(LogConstants.LOG_CONTROL_ACCESS,
                        SecurityUtils.getCurrentUserLogin(), procedencia, IntranetException.class.getSimpleName());
                throw new IntranetException(ACCESS_CONTROL_FAILED_REQUEST);
            }
            return listaTarjetas;

        } catch (ResourceAccessException e) {
            log.error(LogConstants.ERROR_LOG_RASPBERRY_CONNECTION, userLogged, procedencia, e.getMessage());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    public String decryptSign(String textEncrypt) {
        try {
            //Algoritmo para el cifrado
            Cipher cipher = Cipher.getInstance("AES");
            //generamos el secrretKey a partir de la clave para poder trabajar con ella
            Key aeskey = new SecretKeySpec(TarjetasConstants.ACCESS_KEY.getBytes(), "AES");
            //descifra el texto
            cipher.init(Cipher.DECRYPT_MODE, aeskey);
            //guarda el texto descifrado como byte
            byte[] bytes = cipher.doFinal(Base64.decodeBase64(textEncrypt));
            //devuelve el texto descifrado como un string
            return new String(bytes);
        } catch (Exception ex) {
            ex.printStackTrace(System.err);
        }
        return null;
    }
    /**
     * Método que transforma los datos de las tarjetas de empleados externos en formato JSON a objetos y realiza la
     * petición a base de datos para traerse las tarjetas de empleados
     *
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
            try {
                jsonObject = (JSONObject) jsonParser.parse(tarjetasJson);
                arrayTarjetasJson = (JSONArray) jsonObject.get(TarjetasConstants.OBJETO_OBTENIDO);
            } catch (ParseException e) {
                log.error(LogConstants.LOG_ERROR_JSON);
                throw e;
            }

            int idUsuario;
            String tarjeta;

            TarjetasControlAccesoDTO tarjetasControlAcceso;

            for (Object tarjetaObject : arrayTarjetasJson) {
                idUsuario = Integer.parseInt(((JSONObject) tarjetaObject).get(TarjetasConstants.OBJETO_OBTENIDO2).toString());
                tarjeta = (String) ((JSONObject) tarjetaObject).get(TarjetasConstants.OBJETO_OBTENIDO3);

                tarjetasControlAcceso = new TarjetasControlAccesoDTO();

                tarjetasControlAcceso.setTarjetaControlAcceso(tarjeta);

                tarjetasControlAcceso.setIdUsuario(idUsuario);

                listaTarjetasControlAcceso.add(tarjetasControlAcceso);
            }
        }
        return listaTarjetasControlAcceso;
    }

/**
    //Hacer cifrado MD5
    private String getMd5(String input) {
        try {
            // Static getInstance method is called with hashing MD5
            log.info("CIFRADO_INSTANCE: {}", TarjetasConstants.CIFRADO_INSTANCE);
            MessageDigest md = MessageDigest.getInstance(TarjetasConstants.CIFRADO_INSTANCE);

            // digest() method is called to calculate message digest
            //  of an input digest() return array of byte
            byte[] messageDigest = md.digest(input.getBytes());

            // Convert byte array into signum representation
            BigInteger no = new BigInteger(1, messageDigest);

            // Convert message digest into hex value
            StringBuilder hashtext = new StringBuilder(no.toString(16));
            while (hashtext.length() < 32) {
                hashtext.insert(0, "0");
            }
            return hashtext.toString();
        } catch (Exception e) {
            return null;
        }
    }
*/
public  String getMd5(String input)
{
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

    // For specifying wrong message digest algorithms
    catch (NoSuchAlgorithmException e) {
        throw new RuntimeException(e);
    }
}

    /**
     * Método que realiza el cifrado de texto para la firma y establecer la comunicación
     *
     * @param text texto a encriptar
     * @return devuelve el string que le hemos pasado, encriptado
     */
    /*private String encryptSign(String text) {
        try {
            // texto a cifrar, le añadimos la fecha actual para su posterior comprobación y de este modo se añade una capa más de seguridad
            text += ":" + new Date().getTime();
            log.info("ACCESS_KEY: {}", TarjetasConstants.ACCESS_KEY.getBytes());
            log.info("CIFRADO_BYTES: {}", Constants.CIFRADO_BYTES);
            //generamos el secrretKey a partir de la clave para poder trabajar con ella
            Key aeskey = new SecretKeySpec(TarjetasConstants.ACCESS_KEY.getBytes(), Constants.CIFRADO_BYTES);
            //Se establece el algoritmo para el cifrado
            Cipher cipher = Cipher.getInstance(Constants.CIFRADO_BYTES);
            //Se cifra el texto
            log.info("ENCRYPT_MODE: {}", Cipher.ENCRYPT_MODE);
            cipher.init(Cipher.ENCRYPT_MODE, aeskey);
            //obtiene el texto cifrado lo devuelve en byte
            byte[] encrypted = cipher.doFinal(text.getBytes());
            String encrytedText = Base64.encodeBase64String(encrypted);
            log.info("encrytedText: {}", encrytedText);
            //devolvemos el byte realizando el encode a string para que se pueda tratar en el otro lado de la comunicación.
            return encrytedText.replace("+","%");
        } catch (Exception e) {
            log.error(e.getMessage());
            return StringUtils.EMPTY;
        }
    }
*/
    public String encryptSign(String text) {
        try {
            // texto a cifrar, le añadimos la fecha actual para su posterior comprobación y de este modo se añade una capa más de seguridad
            text += ":" + new Date().getTime();
            //generamos el secrretKey a partir de la clave para poder trabajar con ella
            Key aeskey = new SecretKeySpec(TarjetasConstants.ACCESS_KEY.getBytes(), "AES");
            //Se establece el algoritmo para el cifrado
            Cipher cipher = Cipher.getInstance("AES");
            //Se cifra el texto
            cipher.init(Cipher.ENCRYPT_MODE, aeskey);
            //obtiene el texto cifrado lo devuelve en byte
            byte[] encrypted = cipher.doFinal(text.getBytes());
            //devolvemos el byte realizando el encode a string para que se pueda tratar en el otro lado de la comunicación.
            return Base64.encodeBase64String(encrypted);
        } catch (Exception ex) {
            ex.printStackTrace(System.err);
        }
        return null;

    }
    /**
     * Método que obtiene todas las tarjetas activas de empleados y las convierte en una lista de objetos DTO.
     *
     * Pasos del proceso:
     * 1. Se obtienen las tarjetas activas de empleados desde el repositorio.
     * 2. Por cada tarjeta activa, se crea un objeto DTO (`AcTarjetasDTO`) y se mapean sus atributos.
     * 3. El tipo de tarjeta (int) se convierte a su representación textual (String) basada en constantes.
     * 4. La lista de DTOs se devuelve como resultado.
     *
     * @return List<AcTarjetasDTO> Lista de tarjetas activas de empleados en formato DTO.
     */
    public List<AcTarjetasDTO> getAllActiveEmployeeCardsDTO() {
        List<AcTarjetas> tarjetasEmpleados = gestionTarjetasRepository.obtenerTarjetasEmpleadosActivos();
        List<AcTarjetasDTO> tarjetasEmpleadosDTO = new ArrayList<>();

        for (AcTarjetas tarjetasEmpleado : tarjetasEmpleados) {
            AcTarjetasDTO dto = new AcTarjetasDTO();
            dto.setTarjeta(tarjetasEmpleado.getTarjeta());
            dto.setIdCiaEmpleado(tarjetasEmpleado.getIdCiaEmpleado());
            dto.setIdUsuario(tarjetasEmpleado.getIdUsuario());
            dto.setDescripcion(tarjetasEmpleado.getDescripcion());
            dto.setAccesoCPD(tarjetasEmpleado.getAccesoCPD());
            dto.setAccesoAlmacen(tarjetasEmpleado.getAccesoAlmacen());
            dto.setProcedencia(tarjetasEmpleado.getProcedencia());
            dto.setFechaAltaTarjeta(tarjetasEmpleado.getFechaAltaTarjeta() != null ? tarjetasEmpleado.getFechaAltaTarjeta().toString() : null);
            dto.setFechaBajaTarjeta(tarjetasEmpleado.getFechaBajaTarjeta() != null ? tarjetasEmpleado.getFechaBajaTarjeta().toString() : null);

            // Convertir el tipo de tarjeta de int a String
            dto.setTipoTarjeta(
                    tarjetasEmpleado.getTipoTarjeta() == TarjetasConstants.TIPO_TARJETA_1
                            ? TarjetasConstants.PERMANENT
                            : TarjetasConstants.TEMPORAL
            );

            tarjetasEmpleadosDTO.add(dto);
        }

        return tarjetasEmpleadosDTO;
    }

    /**
     * Método que realiza la petición para traerse todas las tarjetas de las bases de datos de las raspberrys de Cuenca y Madrid
     *
     * @return devuelve la lista de tarjetas de las raspberrys de Cuenca y Madrid
     */
    public List<TarjetasControlAccesoDTO> getAllCardsFromRaspberrys() throws IntranetException, ParseException {
        List<TarjetasControlAccesoDTO> listaTarjetas = new ArrayList<>();

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        // Obtiene las tarjetas de las Raspberrys
        List<TarjetasControlAccesoDTO> listaTarjetasCuenca = getAccessControlCardsBySite(Constants.CONTROL_LOCALIZACION, userLoggedIn);
        List<TarjetasControlAccesoDTO> listaTarjetasMadrid = getAccessControlCardsBySite(Constants.CONTROL_LOCALIZACION2, userLoggedIn);

        listaTarjetas.addAll(listaTarjetasCuenca);
        listaTarjetas.addAll(listaTarjetasMadrid);

        return listaTarjetas;
    }


    /**
     * Método que realiza la petición para traerse todas las tarjetas de usuarios externos activos de la tabla AC_TARJETAS
     *
     * @return devuelve la lista de tarjetas de usuarios externos
     */
    public List<AcTarjetasDTO> getAllActiveExternalUserCards() {
        List<AcTarjetas> tarjetasInvitados = gestionTarjetasRepository.obtenerTarjetasUsuariosExternosActivos();
        return tarjetasInvitados.stream().map(TarjetasUtil::generarAcTarjetasDTO).collect(Collectors.toList());
    }

    /**
     * Método para crear una tarjeta de usuario externo.
     *
     * Este método realiza las siguientes acciones:
     * - Valida los datos de la tarjeta proporcionada.
     * - Configura las fechas de alta y baja de la tarjeta, asegurando que tengan horas estándar.
     * - Genera un nuevo ID de usuario único para el usuario externo.
     * - Establece configuraciones predeterminadas para los accesos (almacén y CPD).
     * - Asocia la tarjeta con el control de acceso de la Raspberry correspondiente.
     * - Guarda la tarjeta en la base de datos y la devuelve como resultado.
     *
     * @param acTarjetas Objeto de tipo AcTarjetas que contiene los datos de la tarjeta a crear.
     * @return Objeto AcTarjetas creado y almacenado en la base de datos.
     * @throws IntranetException Si ocurre un error durante el proceso de validación, configuración o almacenamiento.
     */
    public AcTarjetas createExternalUserCard(AcTarjetas acTarjetas) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_EXTERNAL_CARD, userLoggedIn);

        try {
            validateExternalUserCard(acTarjetas);

            Calendar auxFechaAlta = Calendar.getInstance();
            auxFechaAlta.setTime(acTarjetas.getFechaAltaTarjeta());

            Calendar calendarAlta = Calendar.getInstance();
            calendarAlta.set(auxFechaAlta.get(Calendar.YEAR), auxFechaAlta.get(Calendar.MONTH),
                    auxFechaAlta.get(Calendar.DATE), calendarAlta.get(Calendar.HOUR_OF_DAY),
                    calendarAlta.get(Calendar.MINUTE), calendarAlta.get(Calendar.SECOND));

            Date fechaAlta = calendarAlta.getTime();
            acTarjetas.setFechaAltaTarjeta(fechaAlta);

            //Añade la hora, los minutos y los segundo a la fecha de baja
            if (acTarjetas.getFechaBajaTarjeta() != null) {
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
            try {
                acTarjetas.setIdUsuario(gestionTarjetasRepository.obtenerUltimoUsuarioGenerado() + 1);
            } catch (Exception ex) {
                acTarjetas.setIdUsuario(1);
            }
            acTarjetas.setAccesoAlmacen(false);
            acTarjetas.setAccesoCPD(false);

            // Añade la tarjeta a la raspberry indicada
            addCard2RaspBerry(Integer.toString(acTarjetas.getIdUsuario()), acTarjetas.getTarjeta(), acTarjetas.getProcedencia(), userLoggedIn);
            gestionTarjetasRepository.saveAndFlush(acTarjetas);
            return gestionTarjetasRepository.findByTarjetaLike(acTarjetas.getTarjeta());

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para dar de alta tarjetas temporales a empleados
     *
     * @param acTarjetas Objeto tarjeta que va a ser almacenado
     * @return AcTarjetas Objeto tarjeta que se ha dado de alta
     */
    public AcTarjetas createTemporaryEmployeeCard(AcTarjetas acTarjetas) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_EMPLOYEE_CARD, userLoggedIn);

        try {
            //Validaciones
            validateTemporaryEmployeeCard(acTarjetas);

            //Setea la fecha de baja al dia siguiente a las 6:00 AM
            Calendar f = Calendar.getInstance();
            f.set(f.get(Calendar.YEAR), f.get(Calendar.MONTH), f.get(Calendar.DAY_OF_MONTH) + 1, 5, 59, 58);
            Date date = f.getTime();

            acTarjetas.setFechaAltaTarjeta(new Date());
            acTarjetas.setFechaBajaTarjeta(date);
            acTarjetas.setTipoTarjeta(TarjetasConstants.TIPO_TARJETA_0);
            acTarjetas.setIdUsuario(null);
            acTarjetas.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());


            //validación
            AcTarjetas deleteTarjeta = gestionTarjetasRepository.obtenerTarjetaPorIdCiaEmpleado(acTarjetas.getIdCiaEmpleado());


            //Borra la tarjeta permanente de la tabla AC_TARJETAS y de la raspberry en caso de que existiera
            if (deleteTarjeta != null) {

                deleteTarjeta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                //Borra la tarjeta de la raspberry
                String idCiaEmpleadoRaspberry = Integer.toString(deleteTarjeta.getIdCiaEmpleado());
                deleteCardFromRaspBerry(idCiaEmpleadoRaspberry, deleteTarjeta.getTarjeta(), deleteTarjeta.getProcedencia(), userLoggedIn);

                gestionTarjetasRepository.delete(deleteTarjeta);
                log.info(LogConstants.LOG_INFO_DELETE_EMPLOYEE, acTarjetas.getIdCiaEmpleado());

            }
            //Añade la tarjeta temporal a la raspberry indicada
            addCard2RaspBerry(Integer.toString(acTarjetas.getIdCiaEmpleado()), acTarjetas.getTarjeta(), acTarjetas.getProcedencia(), userLoggedIn);
            //Guarda la tarjeta en base de datos
            gestionTarjetasRepository.save(acTarjetas);

            return gestionTarjetasRepository.findByTarjetaLike(acTarjetas.getTarjeta());

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para modificar las tarjetas de usuarios externos
     *
     * @param acTarjetas Objeto tarjeta que va a ser modificado
     * @return AcTarjetas Objeto tarjeta que se ha modificado
     */
    @Override
    public AcTarjetas updateExternalUserCard(AcTarjetas acTarjetas) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            // Validar los datos de la tarjeta antes de procesarla
            validateExternalUserCard(acTarjetas);

            // Añadir la hora, los minutos y los segundos a la fecha de baja
            if (acTarjetas.getFechaBajaTarjeta() != null) {
                Calendar auxFechaBaja = Calendar.getInstance();
                auxFechaBaja.setTime(acTarjetas.getFechaBajaTarjeta());

                Calendar calendarBaja = Calendar.getInstance();
                calendarBaja.set(auxFechaBaja.get(Calendar.YEAR), auxFechaBaja.get(Calendar.MONTH),
                        auxFechaBaja.get(Calendar.DATE), calendarBaja.get(Calendar.HOUR_OF_DAY),
                        calendarBaja.get(Calendar.MINUTE), calendarBaja.get(Calendar.SECOND));

                Date fechaBaja = calendarBaja.getTime();
                acTarjetas.setFechaBajaTarjeta(fechaBaja);
            }

            // Actualizar la tarjeta en la base de datos
            try {
                gestionTarjetasRepository.actualizarTarjetaUsuarioExterno(
                        acTarjetas.getIdUsuario(),
                        acTarjetas.getTipoTarjeta(),
                        acTarjetas.getDescripcion(),
                        acTarjetas.getFechaBajaTarjeta(),
                        acTarjetas.getIdCiaUsuarioModi()
                );
            } catch (DataAccessException ex) {
                log.error(LogConstants.LOG_ERROR_UPDATE_CARD, ex.getMessage(), ex);
                throw new IntranetException(ErroresEnum.DATABASE_ACCESS_UPDATE_CARD_ERROR, ex);
            }

            // Registrar en el log la tarjeta actualizada
            log.info(LogConstants.LOG_CARD_UPDATED, userLoggedIn, acTarjetas.getIdUsuario(), acTarjetas.getTipoTarjeta(), acTarjetas.getDescripcion());

            // Obtener la tarjeta actualizada desde la base de datos
            AcTarjetas tarjetaActualizada = gestionTarjetasRepository.obtenerTarjetaPorIdUsuarioExterno(acTarjetas.getIdUsuario());
            if (tarjetaActualizada == null) {
                throw new IntranetException(String.format(ErroresEnum.CARD_UPDATE_NOT_FOUND.getValue(), acTarjetas.getIdUsuario()));
            }

            return tarjetaActualizada;

        } catch (Exception e) {
            // Registrar errores en el log
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para modificar las tarjetas de empleados
     *
     * @param acTarjetas Objeto tarjeta que va a ser modificado
     * @return AcTarjetas Objeto tarjeta que se ha modificado
     */
    /**
     * Método para modificar las tarjetas de empleados
     *
     * @param acTarjetas Objeto tarjeta que va a ser modificado
     * @return AcTarjetas Objeto tarjeta que se ha modificado
     */
    @Override
    public AcTarjetas updateEmployeeCard(AcTarjetas acTarjetas) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            // Validaciones
            validateTemporaryEmployeeCard(acTarjetas);

            // Ajustar la fecha de alta con horas, minutos y segundos
            Calendar auxFechaAlta = Calendar.getInstance();
            auxFechaAlta.setTime(acTarjetas.getFechaAltaTarjeta());
            Calendar calendarAlta = Calendar.getInstance();
            calendarAlta.set(auxFechaAlta.get(Calendar.YEAR), auxFechaAlta.get(Calendar.MONTH),
                    auxFechaAlta.get(Calendar.DATE), calendarAlta.get(Calendar.HOUR_OF_DAY),
                    calendarAlta.get(Calendar.MINUTE), calendarAlta.get(Calendar.SECOND));

            Date fechaAlta = calendarAlta.getTime();
            acTarjetas.setFechaAltaTarjeta(fechaAlta);

            // Actualizar tarjeta en el repositorio
            gestionTarjetasRepository.actualizarTajetaEmpleado(
                    acTarjetas.getIdCiaEmpleado(),
                    acTarjetas.getTarjeta(),
                    acTarjetas.getDescripcion(),
                    acTarjetas.getFechaAltaTarjeta(),
                    acTarjetas.getIdCiaUsuarioModi(),
                    acTarjetas.getProcedencia(),
                    acTarjetas.getAccesoCPD(),
                    acTarjetas.getAccesoAlmacen()
            );

            // Modificar la tarjeta en la Raspberry
            modifyCardFromRaspBerry(
                    acTarjetas.getIdCiaEmpleado().toString(),
                    acTarjetas.getTarjeta(),
                    acTarjetas.getProcedencia(),
                    userLoggedIn
            );

            // Actualizar el empleado relacionado en la base de datos
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(acTarjetas.getIdCiaEmpleado())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

            empleadosRepository.updateEmployee(
                    empleado.getIdCiaEmpleado(), null, acTarjetas.getAccesoCPD(),
                    acTarjetas.getAccesoAlmacen(), empleado.getHorasSemanales(), empleado.getFechaAltaCia(),
                    empleado.getFechaBajaCia(), empleado.getNombre(), empleado.getPrimerApellido(), empleado.getSegundoApellido(),
                    empleado.getIdUnidadEjecucion(), empleado.getEmail(), empleado.getIdPuesto(), empleado.getIdOficina(),
                    empleado.isExcluidoNotificaciones(), empleado.getIdCiaManager(), empleado.getDiasVacacionesPasado(),
                    empleado.isVacacionesPasadoNoCaducan(), empleado.getDiasVacacionesPresente(),
                    empleado.getDiasSobreesfuerzo(), empleado.getDiasVacacionesFuturo(), empleado.getDiasVacacionesTotal(),
                    empleado.getIdCiaUsuarioModi()
            );

            // Log de éxito
            log.info(LogConstants.LOG_CARD_MODIFY, userLoggedIn, acTarjetas.getIdCiaEmpleado(), acTarjetas.getTarjeta());

            // Retornar la tarjeta actualizada
            return gestionTarjetasRepository.obtenerTarjetaPorIdCiaEmpleado(acTarjetas.getIdCiaEmpleado());

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que elimina la tarjeta de un empleado a partir de su idCia
     *
     * @param idCiaEmpleado idCia del empleado al que pertenece la tarjeta que se va a dar de baja
     * @param userLoggedIn  string con el nombre del usuario que realiza la operación
     * @return devuelve el objeto con la tarjeta que se va a eliminar
     * @throws IntranetException cuando no se encuentra el idCiaEmpleado en la tabla de AC_TARJETAS
     */
    public AcTarjetas deleteCardForEmployee(Integer idCiaEmpleado, String userLoggedIn) throws IntranetException {
        try {
            //validación
            AcTarjetas deleteTarjeta = gestionTarjetasRepository.obtenerTarjetaPorIdCiaEmpleado(idCiaEmpleado);
            if (deleteTarjeta == null) {
                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
            }
            log.info(LogConstants.LOG_INFO_DELETE_EXTERNAL_USER, idCiaEmpleado);

            deleteTarjeta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

            //Borra la tarjeta de la raspberry
            this.deleteCardFromRaspBerry(Integer.toString(deleteTarjeta.getIdCiaEmpleado()), deleteTarjeta.getTarjeta(), deleteTarjeta.getProcedencia(), userLoggedIn);

            //Borra la tarjeta de la tabla AC_TARJETAS
            gestionTarjetasRepository.delete(deleteTarjeta);

            //Pone a null el campo tarjeta de la tabla empleados
            EmEmpleados empleado;
            empleado = empleadosRepository.findByIdCiaEmpleado(deleteTarjeta.getIdCiaEmpleado())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

            empleadosRepository.updateEmployee(empleado.getIdCiaEmpleado(), null, deleteTarjeta.getAccesoCPD(),
                    deleteTarjeta.getAccesoAlmacen(), empleado.getHorasSemanales(), empleado.getFechaAltaCia(),
                    empleado.getFechaBajaCia(), empleado.getNombre(), empleado.getPrimerApellido(), empleado.getSegundoApellido(),
                    empleado.getIdUnidadEjecucion(), empleado.getEmail(), empleado.getIdPuesto(), empleado.getIdOficina(), empleado.isExcluidoNotificaciones(),
                    empleado.getIdCiaManager(), empleado.getDiasVacacionesPasado(), empleado.isVacacionesPasadoNoCaducan(),
                    empleado.getDiasVacacionesPresente(),empleado.getDiasSobreesfuerzo(), empleado.getDiasVacacionesFuturo(), empleado.getDiasVacacionesTotal(), empleado.getIdCiaUsuarioModi());

            log.debug(LogConstants.LOG_CARD_BAJA, userLoggedIn,
                    idCiaEmpleado, deleteTarjeta.getIdCiaUsuarioModi(), deleteTarjeta.getFechaModi());
            return deleteTarjeta;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que elimina la tarjeta de un usuario externo a partir de su código de usuario
     *
     * @param idUsuario    del usuario externo del que se quiere eliminar la tarjeta
     * @param userLoggedIn código del empleado que está realizando la operación
     * @throws IntranetException cuando no se encuentra el idUsuario en la tabla de AC_TARJETAS
     */
    public AcTarjetas deleteCardForExternalUser(Integer idUsuario, String userLoggedIn) throws IntranetException {
        try {
            AcTarjetas tarjeta = gestionTarjetasRepository.obtenerTarjetaPorIdUsuarioExterno(idUsuario);
            if (tarjeta == null) {
                throw new IntranetException(EXTERNAL_USER_CARD_NOT_FOUND);
            }
            log.info(LogConstants.LOG_INFO_DELETE_EXTERNAL_USER2, idUsuario);
            tarjeta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            //Borra la tarjeta de la raspberry
            this.deleteCardFromRaspBerry(Integer.toString(tarjeta.getIdUsuario()), tarjeta.getTarjeta(), tarjeta.getProcedencia(), userLoggedIn);

            gestionTarjetasRepository.delete(tarjeta);
            return tarjeta;
        } catch (Exception e) {
            log.info(LogConstants.LOG_INFO_DELETE_EXTERNAL_USER_ERROR);
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que registra en la tabla AC_TARJETAS la tarjeta permanente que un empleado tiene asignada en la tabla
     * EM_EMPLEADOS. Para que funcione el empleado no tiene que tener previamente ninguna tarjeta registrada
     *
     * @param empleado        el empleado al que se le quiere activar la tarjeta
     * @param userLoggedIn    nombre del usuario que realiza la operación
     * @param userLoggedIdCia idCia del usuario que realiza la operación
     * @return objeto AcTarjetas de la nueva tarjeta creada
     * @throws IntranetException cuando el empleado no se ha encontrado, cuando el empleado no tiene tarjeta permanente
     *                           registrada en la tabla EM_EMPLEADOS o cuando ya tiene una tarjeta registrada en AC_TARJETAS
     */
    public AcTarjetas registerPermanentCardForEmployee(EmEmpleados empleado, String userLoggedIn, int userLoggedIdCia)
            throws IntranetException {

        try {
            //validación
            if (empleado == null) {
                throw new IntranetException(EMPLOYEE_NOT_FOUND);
            }
            if (empleado.getTarjeta() == null) {
                throw new IntranetException(CARD_NULL);
            }
            AcTarjetas deleteTarjeta = gestionTarjetasRepository.obtenerTarjetaPorIdCiaEmpleado(empleado.getIdCiaEmpleado());
            if (deleteTarjeta != null) {
                throw new IntranetException(CARD_ALREADY_REGISTER_FOR_EMPLOYEE);
            }
            log.info(LogConstants.LOG_INFO_REGISTER_CARD,
                    empleado.getTarjeta(), empleado.getIdCiaEmpleado());

            AcTarjetas newTarjeta = new AcTarjetas();
            newTarjeta.setTarjeta(empleado.getTarjeta());
            newTarjeta.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
            if (empleado.getIdOficina() == 1) {
                newTarjeta.setProcedencia(Constants.CONTROL_LOCALIZACION2);
            } else {
                newTarjeta.setProcedencia(Constants.CONTROL_LOCALIZACION);
            }

            newTarjeta.setTipoTarjeta(TarjetasConstants.TIPO_TARJETA_1);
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
            log.debug(LogConstants.LOG_CARD_REGISTRADA, userLoggedIn,
                    empleado.getTarjeta(), empleado.getIdCiaEmpleado());
            return newTarjeta;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /////////////////////////////////////Servicios para comunicarse con las Raspberries//////////////////////////////////

    /**
     * Método que añade una tarjeta de un usuario de la base de datos de la raspberry indicada en la procedencia.
     *
     * @param idEmpleado  id del empleado que tiene asignada la tarjeta
     * @param numTarjeta  código de la tarjeta
     * @param procedencia raspberry de la cual se quiere borrar la tarjeta
     * @param usserLogged usuario que esta realizando la operación
     * @return respuesta con solo el HttpStatus
     */
    public ResponseEntity<String> addCard2RaspBerry(String idEmpleado, String numTarjeta, String procedencia,
                                                    String usserLogged) throws IntranetException {
        log.info(LogConstants.LOG_INFO_REMOVE_CARD, procedencia, idEmpleado,
                numTarjeta);
        String uri;
        String params = "{ \"idEmpleado\" : \"%s\", \"numTarjeta\" : \"%s\"}".formatted(idEmpleado, numTarjeta);

        String paramsMD5 = getMd5(params);

        try {
            uri = env.getProperty(TarjetasConstants.ACCESS_CONTROL + procedencia) + "/vincularTarjeta";
            String intracrypt = encryptSign(paramsMD5);
            ResponseEntity<String> response = restTemplate.exchange(uri + "?s=" + intracrypt, HttpMethod.POST,
                    new HttpEntity<>(params), String.class);
            log.info(LogConstants.LOG_INFO_STATUS_CODE2, response.getStatusCode().value());
            if (response.getStatusCode().value() == 200) {
                log.info(LogConstants.LOG_CARD_REGISTER);
                return new ResponseEntity<>(HttpStatus.OK);
            } else {
                log.info(LogConstants.LOG_CARD_NOT_USER,
                        response.getStatusCode().value());
            }
        } catch (ResourceAccessException e) {
            log.error(LogConstants.ERROR_LOG_RASPBERRY_CONNECTION,
                    SecurityUtils.getCurrentUserLogin(), procedencia, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ACCESS_CONTROL_CONNECTION_ERROR);
        } catch (Exception e) {
            log.info(LogConstants.LOG_FAILURE_CONNECT);
            log.error(LogConstants.LOG_ERROR_RESPONSE, usserLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Método que modifica el código de la tarjeta de un usuario de la base de datos de la raspberry indicada en la procedencia
     *
     * @param idEmpleado  id del empleado que tiene asignada la tarjeta
     * @param numTarjeta  código de la tarjeta
     * @param procedencia raspberry de la cual se quiere modificar la tarjeta
     * @param usserLogged usuario que está realizando la operación
     * @return respuesta con solo el HttpStatus
     */
    @Override
    public ResponseEntity<Object> modifyCardFromRaspBerry(String idEmpleado, String numTarjeta, String procedencia,
                                                          String usserLogged) throws IntranetException {
        log.info(LogConstants.LOG_INFO_CARD_MODIFY, procedencia, idEmpleado, numTarjeta);
        String uri;
        String params = "{ \"idEmpleado\" : \"" + idEmpleado + "\" , \"numTarjeta\" : \"" + numTarjeta + "\" }";
        String paramsMD5 = getMd5(params);

        try {
            uri = env.getProperty(TarjetasConstants.ACCESS_CONTROL + procedencia) + "/modificarTarjeta";
            String intracrypt = encryptSign(paramsMD5);
            ResponseEntity<String> response = restTemplate.exchange(uri + "?s=" + intracrypt, HttpMethod.POST,
                    new HttpEntity<>(params), String.class);
            log.info(LogConstants.LOG_COMMUNICATION, response.getStatusCode().value());
            if (response.getStatusCode().value() == 200) {
                log.info(LogConstants.LOG_CARD_MODIFY);
                return ResponseEntity.ok().build();
            } else {
                log.info(LogConstants.LOG_SERVER_NOT_DELETE, response.getStatusCode().value());
            }
        } catch (ResourceAccessException e) {
            log.error(LogConstants.ERROR_LOG_RASPBERRY_CONNECTION, SecurityUtils.getCurrentUserLogin(), procedencia, e.getMessage());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        } catch (Exception e) {
            log.info(LogConstants.LOG_FAILURE_CONNECT2);
            log.error(LogConstants.LOG_ERROR_RESPONSE, usserLogged, e.getClass().getSimpleName(), e.getMessage());
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * Método que elimina la tarjeta de un usuario de la base de datos de la raspberry indicada en la procedencia
     *
     * @param idEmpleado  id del empleado que tiene asignada la tarjeta
     * @param numTarjeta  código de la tarjeta
     * @param procedencia raspberry de la cual se quiere borrar la tarjeta
     * @param usserLogged usuario que esta realizando la operación
     * @return respuesta con solo el HttpStatus
     */
    public ResponseEntity<String> deleteCardFromRaspBerry(String idEmpleado, String numTarjeta, String procedencia,
                                                          String usserLogged) throws IntranetException {
        log.info(LogConstants.LOG_INFO_REMOVE_CARD, procedencia, idEmpleado,
                numTarjeta);
        String uri;
        String params = "{ \"idEmpleado\" : " + "\"" + idEmpleado + "\"" + " , \"numTarjeta\" : " +
                "\"" + numTarjeta + "\"" + " }";

        String paramsMD5 = getMd5(params);

        try {
            uri = env.getProperty(TarjetasConstants.ACCESS_CONTROL + procedencia) + "/eliminarTarjetas";
            String intracrypt = encryptSign(paramsMD5);
            ResponseEntity<String> response = restTemplate.exchange(uri + "?s=" + intracrypt + "&h=" + "",
                    HttpMethod.POST, new HttpEntity<>(params), String.class);
            log.info(LogConstants.LOG_INFO_STATUS_CODE2, response.getStatusCode().value());
            if (response.getStatusCode().value() == 200) {
                log.info(LogConstants.LOG_CARD_REMOVE, usserLogged);
                return new ResponseEntity<>(HttpStatus.OK);
            } else {
                log.info(LogConstants.LOG_SERVER_NOT_DELETE, usserLogged,
                        response.getStatusCode().value());
            }
        } catch (ResourceAccessException e) {
            log.error(LogConstants.ERROR_LOG_RASPBERRY_CONNECTION,
                    SecurityUtils.getCurrentUserLogin(), procedencia, IntranetException.class.getSimpleName());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        } catch (Exception e) {
            log.info(LogConstants.LOG_CARD_FAILED_DELETE, usserLogged);
            log.error(LogConstants.LOG_ERROR_RESPONSE, usserLogged, e.getClass().getSimpleName(), e.getMessage());
        }

        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Método para obtener la lista de fichajes de la raspberry realizados desde la fecha de inicio indicada y durante
     * los 7 dias siguientes
     *
     * @param dateTimeInicio fecha de inicio desde la que se empiezan a recoger los fichajes
     * @param procedencia    raspberry de la que se quieren obtener
     * @param usserLogged    usuario que esta realizando la operación
     * @return lista con los fichajes obtenidos
     * @throws IntranetException cuando no puede comunicarse ocn la raspberry
     */
    public List<FichajesControlAccesoDTO> getSignsFromRapsBerry(Date dateTimeInicio, String procedencia,
                                                                String usserLogged) throws IntranetException, ParseException {
        log.info(LogConstants.LOG_INFO_GET_ACCESS, procedencia);
        String uri;
        List<FichajesControlAccesoDTO> listaTarjetas = null;
        //La base de datos de la raspberry guarda los timestamp como un entero que representa los segundos que han
        //pasado desde el 1 de Enero de 1970, 00:00:00 (UTC), el objeto Date por defecto trabaja en milisegundos por lo
        //que hay que dividir entre mil para pasarlo a segundos y que lo entienda correctamente la aplicación de la
        //raspberry
        String params = "{ \"ts\" : " + (int) (dateTimeInicio.getTime() / 1000) + " }";

        String paramsMD5 = getMd5(params);

        try {
            listaTarjetas = new ArrayList<>();
            uri = env.getProperty(TarjetasConstants.ACCESS_CONTROL + procedencia) + "/logAccesoNoDelete";
            String intracrypt = encryptSign(paramsMD5);
            ResponseEntity<String> response = restTemplate.exchange(uri + "?s=" + intracrypt + "&h=" + "",
                    HttpMethod.POST, new HttpEntity<>(params), String.class);
            log.info(LogConstants.LOG_COMMUNICATION, usserLogged, response.getStatusCode().value());
            if (response.getStatusCode().value() == 200) {
                log.info(LogConstants.LOG_OBTAINED, usserLogged);
                listaTarjetas.addAll(this.parseJsonToAccessSigns(response.getBody()));

            } else {
                log.info(LogConstants.LOG_SERVER_NOT_DATA, usserLogged,
                        response.getStatusCode().value());
            }
            return listaTarjetas;
        } catch (ResourceAccessException e) {
            log.error(ERROR_LOG_RASPBERRY_CONNECTION,
                    SecurityUtils.getCurrentUserLogin(), procedencia, IntranetException.class.getSimpleName());
            throw new IntranetException(ACCESS_CONTROL_CONNECTION_ERROR);
        } catch (Exception e) {
            log.info(LogConstants.LOG_FAILED, usserLogged);
            log.error(LogConstants.LOG_ERROR_RESPONSE, usserLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para parsear los datos recibidos de la raspberry y obtener una lista de FichajesControlAccesoDTO
     *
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
            try {
                jsonObject = (JSONObject) jsonParser.parse(logJson);
                arrayLogsJson = (JSONArray) jsonObject.get(TarjetasConstants.OBJETO_OBTENIDO);
            } catch (ParseException e) {
                log.error(LogConstants.LOG_ERROR_JSON2);
                throw e;
            }

            FichajesControlAccesoDTO fichajesControlAccesoDTO;

            for (Object logObject : arrayLogsJson) {

                fichajesControlAccesoDTO = new FichajesControlAccesoDTO();

                fichajesControlAccesoDTO.setIdUsuario(
                        Integer.parseInt(((JSONObject) logObject).get(TarjetasConstants.OBJETO_OBTENIDO4).toString()));
                fichajesControlAccesoDTO.setTarjetaControlAcceso(
                        (String) ((JSONObject) logObject).get(TarjetasConstants.OBJETO_OBTENIDO3));
                fichajesControlAccesoDTO.setTarjetaControlAcceso(
                        fichajesControlAccesoDTO.getTarjetaControlAcceso().replaceAll("[" + '\u0002' + '\u0003' + "]", ""));
                fichajesControlAccesoDTO.setPuerta(
                        Integer.parseInt(((JSONObject) logObject).get(TarjetasConstants.OBJETO_OBTENIDO5).toString()));
                fichajesControlAccesoDTO.setFichajeValido(
                        Integer.parseInt(((JSONObject) logObject).get(TarjetasConstants.OBJETO_OBTENIDO4).toString()) != -1);

                dateAux = new Date();
                //Como la raspberry almacena el timestamp como los segundos que pasaron desde la fecha de referencia
                //(01/01/1970 00:00:00 UTC) y el objeto Date trabaja con milisegundos, hay que multiplicar por 1000
                dateAux.setTime(Long.parseLong(((JSONObject) logObject).get("ts").toString()) * 1000);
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
     *
     * @param userLogged      string con el nombre del usuario que realiza la operación
     * @param userLoggedIdCia idCia del usuario que realiza la operación
     */

    public void deleteExpiredTemporalCards(String userLogged, int userLoggedIdCia) {

        List<AcTarjetas> expiredCards = gestionTarjetasRepository.obtenerTarjetasUsuarioExternoCaducadas();
        ResponseEntity<String> response;
        EmEmpleados empleado = null;
        AcTarjetas tarjetaRegistered;
        String modulosErrorDelete = "";

        if (expiredCards.isEmpty()) {
            log.info(LogConstants.LOG_INFO_CARD_NOT_EXPIRED);
            return;
        }

        for (AcTarjetas expiredCard : expiredCards) {
            try {
                boolean shouldBeModified = false;
                if (expiredCard.getIdCiaEmpleado() != null) {
                    empleado = empleadosRepository.findByIdCiaEmpleado(expiredCard.getIdCiaEmpleado())
                            .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
                    if (empleado != null) {
                        if (empleado.getFechaBajaCia() != null) {
                            LocalDate fechaBajaCia = empleado.getFechaBajaCia().toLocalDate();
                            LocalDate currentDate = LocalDate.now();

                            if ((fechaBajaCia.compareTo(currentDate) >= 0)
                                    && empleado.getTarjeta() != null) {
                                shouldBeModified = true;
                            }
                        } else {
                            shouldBeModified = true;
                        }
                    }
                }

                if (shouldBeModified) {
                    //Si es un empleado y tiene tarjeta permanente, lo que se hace es sustituir la tarjeta en lugar
                    //de eliminarla
                    deleteCardForEmployee(expiredCard.getIdCiaEmpleado(), userLogged);
                    //Se vuelve a activar la tarjeta permanente
                    tarjetaRegistered = registerPermanentCardForEmployee(empleado, userLogged,
                            userLoggedIdCia);
                    response = this.addCard2RaspBerry(
                            tarjetaRegistered.getIdCiaEmpleado().toString(),
                            tarjetaRegistered.getTarjeta(), tarjetaRegistered.getProcedencia(), userLogged);
                    if ((response.getStatusCode().value() == 400)) {
                        log.info(LogConstants.LOG_ERROR_MOD_TEMPORAL_CARD, expiredCard.getIdUsuario(), expiredCard.getProcedencia());
                        modulosErrorDelete = modulosErrorDelete.concat(expiredCard.getProcedencia() + ",");

                    }
                    //Si tiene acceso al CPD o al almacén se eliminan de alli
                    if (empleado.isAccesoAlmacen()) {
                        this.deleteCardFromRaspBerry(
                                tarjetaRegistered.getIdCiaEmpleado().toString(),
                                tarjetaRegistered.getTarjeta(), ProcedenciaEnum.ALMACEN.getNombreOficina(), userLogged);
                        response = this.addCard2RaspBerry(
                                tarjetaRegistered.getIdCiaEmpleado().toString(),
                                tarjetaRegistered.getTarjeta(), ProcedenciaEnum.ALMACEN.getNombreOficina(), userLogged);
                        if ((response.getStatusCode().value() == 400)) {
                            log.info(LogConstants.LOG_ERROR_MOD_TEMPORAL_CARD,
                                    expiredCard.getIdUsuario(), ProcedenciaEnum.ALMACEN.getNombreOficina());
                            modulosErrorDelete = modulosErrorDelete.concat(ProcedenciaEnum.ALMACEN.getNombreOficina() + ",");
                        }
                    }
                    if (empleado.isAccesoCPD()) {
                        this.deleteCardFromRaspBerry(
                                tarjetaRegistered.getIdCiaEmpleado().toString(),
                                tarjetaRegistered.getTarjeta(), ProcedenciaEnum.CPD.getNombreOficina(), userLogged);
                        response = this.addCard2RaspBerry(
                                tarjetaRegistered.getIdCiaEmpleado().toString(),
                                tarjetaRegistered.getTarjeta(), ProcedenciaEnum.CPD.getNombreOficina(), userLogged);
                        if ((response.getStatusCode().value() == 400)) {
                            log.info(LogConstants.LOG_ERROR_MOD_TEMPORAL_CARD,
                                    expiredCard.getIdUsuario(), ProcedenciaEnum.CPD.getNombreOficina());
                            modulosErrorDelete = modulosErrorDelete.concat(ProcedenciaEnum.CPD.getNombreOficina() + ",");
                        }
                    }

                } else {
                    if (expiredCard.getIdCiaEmpleado() != null) {
                        this.deleteCardForEmployee(expiredCard.getIdCiaEmpleado(), userLogged);
                    } else {
                        this.deleteCardForExternalUser(expiredCard.getIdUsuario(), userLogged);
                    }
                    //Si tiene acceso al CPD o al almacén se eliminan de alli
                    if (empleado != null) {
                        if (empleado.isAccesoAlmacen()) {
                            response = this.deleteCardFromRaspBerry(
                                    Integer.toString(expiredCard.getIdCiaEmpleado()),
                                    expiredCard.getTarjeta(), ProcedenciaEnum.ALMACEN.getNombreOficina(), userLogged);
                            if ((response.getStatusCode().value() == 400)) {
                                log.info(LogConstants.LOG_ERROR_DEL_TEMPORAL_CARD,
                                        expiredCard.getIdUsuario(), ProcedenciaEnum.ALMACEN.getNombreOficina());
                                modulosErrorDelete = modulosErrorDelete.concat(ProcedenciaEnum.ALMACEN.getNombreOficina() + ",");
                            }
                        }
                        if (empleado.isAccesoCPD()) {
                            response = this.deleteCardFromRaspBerry(
                                    Integer.toString(expiredCard.getIdCiaEmpleado()),
                                    expiredCard.getTarjeta(), ProcedenciaEnum.CPD.getNombreOficina(), userLogged);
                            if ((response.getStatusCode().value() == 400)) {
                                log.info(LogConstants.LOG_ERROR_DEL_TEMPORAL_CARD,
                                        expiredCard.getIdUsuario(), ProcedenciaEnum.CPD.getNombreOficina());
                                modulosErrorDelete = modulosErrorDelete.concat(ProcedenciaEnum.CPD.getNombreOficina() + ",");
                            }
                        }
                    }
                }
                if (modulosErrorDelete.length() > 0) {
                    emailService.avisoTarjetasErrorDeleteCard(userLogged, expiredCard, modulosErrorDelete);
                }
                modulosErrorDelete = "";
            } catch (Exception e) {
                log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                        e.getMessage());
            }
        }
    }

    /**
     * Servicio para eliminar las tarjetas de los empleados que han sido dados de baja
     *
     * @param userLogged      usuario que llama a la operación
     * @param userLoggedIdCia idCia del usuario que llama a la operación
     */
    public void deleteDischargedEmployeeCards(String userLogged, Integer userLoggedIdCia) {
        EmEmpleados empleado;
        List<AcTarjetas> tarjetasDDBB = gestionTarjetasRepository.obtenerTarjetasEmpleadosBaja();

        //Primero se revisan las tarjetas que hay en la raspberry
        try {
            for (AcTarjetas tarjetaDDBB : tarjetasDDBB) {
                empleado = empleadosRepository.findByIdCiaEmpleado(tarjetaDDBB.getIdCiaEmpleado())
                        .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

                log.info(LogConstants.LOG_EMPLOYEE_DISCHARGED +
                                LogConstants.LOG_INFO_CARD_DISABLE, userLogged, empleado.getIdCiaEmpleado(),
                        tarjetaDDBB.getTarjeta());
                this.deleteCardForEmployee(tarjetaDDBB.getIdCiaEmpleado(), userLogged);

                if (empleado.isAccesoCPD()) {
                    this.deleteCardFromRaspBerry(tarjetaDDBB.getIdCiaEmpleado().toString(), tarjetaDDBB.getTarjeta(),
                            ProcedenciaEnum.CPD.getNombreOficina(), userLogged);
                }
                if (empleado.isAccesoAlmacen()) {
                    this.deleteCardFromRaspBerry(tarjetaDDBB.getIdCiaEmpleado().toString(), tarjetaDDBB.getTarjeta(),
                            ProcedenciaEnum.ALMACEN.getNombreOficina(), userLogged);
                }

                empleado.setTarjeta(null);

                empleadosRepository.updateEmployee(empleado.getIdCiaEmpleado(),
                        empleado.getTarjeta(), empleado.isAccesoCPD(), empleado.isAccesoAlmacen(),
                        empleado.getHorasSemanales(), empleado.getFechaAltaCia(),
                        empleado.getFechaBajaCia(), empleado.getNombre(),
                        empleado.getPrimerApellido(), empleado.getSegundoApellido(),
                        empleado.getIdUnidadEjecucion(), empleado.getEmail(), empleado.getIdPuesto(), empleado.getIdOficina(),
                        empleado.isExcluidoNotificaciones(), empleado.getIdCiaManager(),
                        empleado.getDiasVacacionesPasado(), empleado.isVacacionesPasadoNoCaducan(),
                        empleado.getDiasVacacionesPresente(), empleado.getDiasSobreesfuerzo(), empleado.getDiasVacacionesFuturo(),
                        empleado.getDiasVacacionesTotal(), empleado.getIdCiaUsuarioModi());
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                    e.getMessage());
        }
    }

    /**
     * Funcion para revisar las tarjetas de las raspberrys y las almacenadas en BBDD y comprobar que coincidan, si no lo
     * hacen se envia un correo a rrhh
     *
     * @param userLogged      usuario que ha iniciado la operación
     * @param userLoggedIdCia código cia del usuario que ha iniciado la operación
     */
    public void checkRegisteredCards(String userLogged, Integer userLoggedIdCia) throws MessagingException {
        List<TarjetasControlAccesoDTO> tarjetasMadrid = new ArrayList<>();
        List<TarjetasControlAccesoDTO> tarjetasCuenca = new ArrayList<>();
        List<TarjetasControlAccesoDTO> tarjetasCPD = new ArrayList<>();
        List<TarjetasControlAccesoDTO> tarjetasAlmacen = new ArrayList<>();
        AcTarjetas tarjetaEmpleado;
        AcTarjetas tarjetaUsuarioExterno;
        StringBuilder listaErroresDetectados = new StringBuilder(1);
        String errorMessageAux = "";

        try {
            tarjetasMadrid = this.getAccessControlCardsBySite(ProcedenciaEnum.MADRID.getNombreOficina(), userLogged);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                    e.getMessage());
        }

        try {
            tarjetasCuenca = this.getAccessControlCardsBySite(ProcedenciaEnum.CUENCA.getNombreOficina(), userLogged);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                    e.getMessage());
        }
        try {
            tarjetasCPD = this.getAccessControlCardsBySite(ProcedenciaEnum.CPD.getNombreOficina(), userLogged);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                    e.getMessage());
        }
        try {
            tarjetasAlmacen = this.getAccessControlCardsBySite(ProcedenciaEnum.ALMACEN.getNombreOficina(), userLogged);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                    e.getMessage());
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
        for (List<TarjetasControlAccesoDTO> tarjetasProcedencia : listasTarjetasProcedencia) {
            for (TarjetasControlAccesoDTO tarjetaDTO : tarjetasProcedencia) {
                tarjetaEmpleado = gestionTarjetasRepository.obtenerTarjetaPorIdCiaEmpleado(tarjetaDTO.getIdUsuario());
                tarjetaUsuarioExterno = gestionTarjetasRepository.obtenerTarjetaPorIdUsuarioExterno(tarjetaDTO.getIdUsuario());
                try {
                    if (tarjetaEmpleado != null) {
                        if (!tarjetaEmpleado.getTarjeta().equals(tarjetaDTO.getTarjetaControlAcceso())) {
                            EmEmpleados empleado = empleadosRepository.getEmployeeByidCia(tarjetaDTO.getIdUsuario());
                            errorMessageAux = "<br/>-Código empleado: " + tarjetaDTO.getIdUsuario() + ", nombre: " +
                                    empleado.getNombre() + " " + empleado.getPrimerApellido()  + ", discordancia en el módulo de: " +
                                    procedencias.get(iteracion) + ". Tarjeta registrada: " +
                                    tarjetaEmpleado.getTarjeta() + ", tarjeta almacenada en el módulo: " +
                                    tarjetaDTO.getTarjetaControlAcceso() + ".";
                            //Si las tarjetas son diferentes en la BBDD de la intranet y en la de la raspberry se envía el correo
                            listaErroresDetectados.setLength(listaErroresDetectados.length() + errorMessageAux.length());
                            listaErroresDetectados.append(errorMessageAux);
                        }
                    } else if (tarjetaUsuarioExterno != null) {
                        if (!tarjetaUsuarioExterno.getTarjeta().equals(tarjetaDTO.getTarjetaControlAcceso())) {
                            errorMessageAux = "<br/>-Código usuario: " + tarjetaDTO.getIdUsuario() +
                                    ", descripción de la " + "tarjeta: " + tarjetaUsuarioExterno.getDescripcion() +
                                    ", discordancia en el módulo de: " + procedencias.get(iteracion) +
                                    ". Tarjeta registrada: " + tarjetaUsuarioExterno.getTarjeta() +
                                    ", tarjeta almacenada en el módulo: " + tarjetaDTO.getTarjetaControlAcceso()
                                    + ".";
                            //Si las tarjetas son diferentes en la BBDD de la intranet y en la de la raspberry se envía el correo
                            listaErroresDetectados.setLength(listaErroresDetectados.length() + errorMessageAux.length());
                            listaErroresDetectados.append(errorMessageAux);
                        }
                    } else {
                        log.info(LogConstants.LOG_CARD_USER + "control that is not active, it will be deleted.", userLogged,
                                tarjetaDTO.getIdUsuario(), procedencias.get(iteracion));
                        this.deleteCardFromRaspBerry(tarjetaDTO.getIdUsuario().toString(),
                                tarjetaDTO.getTarjetaControlAcceso(), procedencias.get(iteracion), userLogged);
                    }

                } catch (Exception e) {
                    log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
                }
            }
            iteracion++;
        }
        if (listaErroresDetectados.length() > 1) {
            emailService.avisoTarjetasErrorCardsMatch(userLogged, listaErroresDetectados.toString());
        }

    }

    /**
     * Servicio para volcar los fichajes de las raspberries en la base de datos
     *
     * @param userLoggedIdCia idCia del usuario que llama a la operación
     * @param userLogged      nombre de usuario que llama a la operación
     * @throws IntranetException si no se puede detectar la ultima fecha en la que se realizo un volcado
     */
    public void getSignsFromRaspberriesAndSaveInDataBase(int userLoggedIdCia, String userLogged) throws IntranetException, MessagingException {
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

        AcMantenimientoFichajes ultimoVolcado = mantenimientoFichajesRepository.obtenerMantenimientoFichaje(1);
        fechaHoraActual = fichajesRepository.obtenerFechaActualServidor();

        if (ultimoVolcado != null) {
            ultimaFechaFichajesCorrectos = ultimoVolcado.getFechaRegistro();
        } else {
            log.error(LogConstants.LOG_INFO_DATABASE, userLogged);
            throw new IntranetException(LAST_SIGNS_DUMP_DATE_NOT_FOUND);
        }

        ZonedDateTime dateTimeAux = ZonedDateTime.ofInstant(ultimaFechaFichajesCorrectos.toInstant(),
                ZoneId.of(Constants.CONTROL_LOCALIZACION3));

        Date fechaInicio;
        Pageable primerElemento = PageRequest.of(0, 1);
        List <AcFichajes> lastFichajes = fichajesRepository.obtenerUltimoFichaje(primerElemento);
        AcFichajes lastFichaje = null;
        if(!lastFichajes.isEmpty()){
            lastFichaje = lastFichajes.get(0);
        }
        List <AcFichajesErroneos> lastFichajeErroneos = fichajesErroneosRepository.obtenerUltimoFichaje(primerElemento);
        AcFichajesErroneos lastFichajeErroneo = null;
        if(!lastFichajeErroneos.isEmpty()){
            lastFichajeErroneo = lastFichajeErroneos.get(0);
        }
        List <AcFichajesExternos> lastFichajeExternos = fichajesExternosRepository.obtenerUltimoFichaje(primerElemento);
        AcFichajesExternos lastFichajeExterno = null;
        if (!lastFichajeExternos.isEmpty()){
            lastFichajeExterno = lastFichajeExternos.get(0);
        }

        Date dateLastFichaje = new Date();
        Date dateLastFichajeErroneo = new Date();
        Date dateLastFichajeExterno = new Date();

        if (lastFichaje == null) {
            dateLastFichaje.setTime(0);
        } else {
            dateLastFichaje = lastFichaje.getHoraFichaje();
        }

        if (lastFichajeErroneo == null) {
            dateLastFichajeErroneo.setTime(0);
        } else {
            dateLastFichajeErroneo = lastFichajeErroneo.getHoraFichaje();
        }

        if (lastFichajeExterno == null) {
            dateLastFichajeExterno.setTime(0);
        } else {
            dateLastFichajeExterno = lastFichajeExterno.getHoraFichaje();
        }

        //Como la raspberry solo devuelve datos en periodos de 7 dias, hay que repetir la consulta tantas veces como sean
        //necesarias para obtener los datos hasta la fecha actual
        while (dateTimeAux.compareTo(ZonedDateTime.now()) < 1) {
            fechaInicio = Date.from(dateTimeAux.toInstant());
            try {
                fichajesMadrid.addAll(this.getSignsFromRapsBerry(fechaInicio, ProcedenciaEnum.MADRID.getNombreOficina(), userLogged));
            } catch (Exception e) {
                log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                        e.getMessage());
                madridFailed = true;
            }
            try {
                fichajesCuenca.addAll(this.getSignsFromRapsBerry(fechaInicio, ProcedenciaEnum.CUENCA.getNombreOficina(), userLogged));
            } catch (Exception e) {
                log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                        e.getMessage());
                cuencaFailed = true;
            }

            try {
                fichajesCPD.addAll(this.getSignsFromRapsBerry(fechaInicio, ProcedenciaEnum.CPD.getNombreOficina(), userLogged));
            } catch (Exception e) {
                log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                        e.getMessage());
                cpdFailed = true;
            }
            try {
                fichajesAlmacen.addAll(this.getSignsFromRapsBerry(fechaInicio, ProcedenciaEnum.ALMACEN.getNombreOficina(), userLogged));
            } catch (Exception e) {
                log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                        e.getMessage());
                almacenFailed = true;
            }
            dateTimeAux = dateTimeAux.plusDays(7);
        }

        //Si en una de las raspberries falla la obtención de los datos aunque sea 1 sola vez, se vacia su lista y no se vuelcan
        if (madridFailed) {
            fichajesMadrid.clear();
        }
        if (cuencaFailed) {
            fichajesCuenca.clear();
        }
        if (cpdFailed) {
            fichajesCPD.clear();
        }
        if (almacenFailed) {
            fichajesAlmacen.clear();
        }

        int idProcedencia = 1;
        AcFichajes fichajesAux;
        AcFichajesExternos fichajesExternosAux;
        AcFichajesErroneos fichajesErroneosAux;
        AcTipoFichaje tipoFichajeAux;
        AcTipoProcedencia tipoProcedenciaAux;

        for (List<FichajesControlAccesoDTO> listaTarjetasRasp : listasTarjetas) {
            for (FichajesControlAccesoDTO fichajeRasp : listaTarjetasRasp) {
                tipoFichajeAux = new AcTipoFichaje();
                if (fichajeRasp.getPuerta() == 0) {
                    tipoFichajeAux.setNombre(TipoFichajesEnum.CONEXION.getNombreTipoFichajes());
                    tipoFichajeAux.setTipoFichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje());
                } else {
                    tipoFichajeAux.setNombre(TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes());
                    tipoFichajeAux.setTipoFichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje());
                }
                tipoProcedenciaAux = new AcTipoProcedencia();
                tipoProcedenciaAux.setIdProcedencia(ProcedenciaEnum.values()[idProcedencia].getIdProcedencia());
                tipoProcedenciaAux.setNombre(ProcedenciaEnum.values()[idProcedencia].getNombreOficina());

                try {
                    //Caso de fichaje no valido
                    if ((fichajeRasp.getIdUsuario() == -1) &&
                            (fichajeRasp.getFechaHoraFichaje().getTime() > dateLastFichajeErroneo.getTime())) {
                        fichajesErroneosAux = new AcFichajesErroneos();
                        fichajesErroneosAux.setIdUsuario(fichajeRasp.getIdUsuario());
                        fichajesErroneosAux.setHoraFichaje(fichajeRasp.getFechaHoraFichaje());
                        fichajesErroneosAux.setTarjeta(fichajeRasp.getTarjetaControlAcceso());

                        fichajesErroneosAux.setAcTipoFichaje(tipoFichajeAux);

                        fichajesErroneosAux.setAcTipoProcedencia(tipoProcedenciaAux);

                        fichajesErroneosRepository.save(fichajesErroneosAux);

                    } else if (fichajeRasp.getIdUsuario() >= 10000 &&
                            (fichajeRasp.getFechaHoraFichaje().getTime() > dateLastFichajeExterno.getTime())) {
                        //Caso de fichaje de usuario externo
                        fichajesExternosAux = new AcFichajesExternos();
                        fichajesExternosAux.setIdUsuario(fichajeRasp.getIdUsuario());
                        fichajesExternosAux.setHoraFichaje(fichajeRasp.getFechaHoraFichaje());
                        fichajesExternosAux.setTarjeta(fichajeRasp.getTarjetaControlAcceso());

                        fichajesExternosAux.setAcTipoFichaje(tipoFichajeAux);

                        fichajesExternosAux.setAcTipoProcedencia(tipoProcedenciaAux);

                        fichajesExternosRepository.save(fichajesExternosAux);

                    } else if (fichajeRasp.getFechaHoraFichaje().getTime() > dateLastFichaje.getTime()) {
                        //Caso de fichaje de empleado
                        fichajesAux = new AcFichajes();
                        fichajesAux.setIdCiaEmpleado(fichajeRasp.getIdUsuario());
                        fichajesAux.setHoraFichaje(fichajeRasp.getFechaHoraFichaje());
                        fichajesAux.setTarjeta(fichajeRasp.getTarjetaControlAcceso());

                        fichajesAux.setAcTipoFichaje(tipoFichajeAux);

                        fichajesAux.setAcTipoProcedencia(tipoProcedenciaAux);

                        fichajesRepository.save(fichajesAux);
                    }
                } catch (Exception e) {
                    log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(),
                            e.getMessage());

                    switch (idProcedencia) {
                        case 1:
                            madridFailed = true;
                            break;
                        case 2:
                            cuencaFailed = true;
                            break;
                        case 3:
                            cpdFailed = true;
                            break;
                        case 4:
                            almacenFailed = true;
                            break;
                        default:
                            break;
                    }
                    break;
                }

            }
            idProcedencia++;
        }
        if (madridFailed) {
            raspDondeHaFallado = raspDondeHaFallado.concat("<br/>-Madrid");
        }
        if (cuencaFailed) {
            raspDondeHaFallado = raspDondeHaFallado.concat("<br/>-Cuenca");
        }
        if (cpdFailed) {
            raspDondeHaFallado = raspDondeHaFallado.concat("<br/>-CPD");
        }
        if (almacenFailed) {
            raspDondeHaFallado = raspDondeHaFallado.concat("<br/>-Almacén");
        }

        if (raspDondeHaFallado.length() > 0) {
            emailService.avisoTarjetasErrorSignsRaspberry(userLogged, raspDondeHaFallado);
        } else {
            this.mantenimientoFichajesRepository.actualizarMantenimientoFichaje(fechaHoraActual, 1);
        }
    }

    /////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////

    /**
     * Comprueba que los campos de la tarjeta de usuarios externos son válidos
     *
     * @param acTarjetas Objeto tarjeta a validar
     * @throws IntranetException NAME_NULL, EXTERNAL_USER_CARD_ALREADY_EXISTS, EXTERNAL_USER_CARD_NOT_FOUND, INVALID_DATES
     */
    private void validateExternalUserCard(AcTarjetas acTarjetas) throws IntranetException {

        Integer idUsuario = acTarjetas.getIdUsuario();
        String tarjeta = acTarjetas.getTarjeta();
        Date fechaBaja = acTarjetas.getFechaBajaTarjeta();
        Date fechaAlta = acTarjetas.getFechaAltaTarjeta();
        Date date = new Date();
        AcTarjetas tarjetaAux;

        //* Create validations *//
        if (idUsuario == null) {
            // Validación tarjeta
            if (tarjeta == null) {
                log.error(LogConstants.LOG_CARD_NOT_NULL,
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NAME_NULL);
            } else {   // Check tarjeta not exist already
                tarjetaAux = gestionTarjetasRepository.findByTarjetaLike(tarjeta);
                if (tarjetaAux != null) {
                    log.error(LogConstants.LOG_EXTERNAL_UDER_EXIST,
                            SecurityUtils.getCurrentUserLogin(), tarjetaAux.getTarjeta(),
                            IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.EXTERNAL_USER_CARD_ALREADY_EXISTS);
                }
            }
        }
        //* Update validations *//
        else {
            if (tarjeta == null) {
                log.error(LogConstants.LOG_CARD_NOT_NULL,
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NAME_NULL);
            }
            tarjetaAux = gestionTarjetasRepository.obtenerTarjetaPorIdUsuarioExterno(idUsuario);

            if (tarjetaAux == null) {
                log.error(LogConstants.LOG_EXTERNAL_UDER_NOT_EXIST,
                        SecurityUtils.getCurrentUserLogin(), tarjeta, idUsuario, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EXTERNAL_USER_CARD_NOT_FOUND);
            }
        }
        //Validación fechas
        if (fechaBaja != null) {
            if (fechaBaja.getTime() < date.getTime()) {
                log.error(LogConstants.LOG_FBAJA_ANTERIOR,
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_DATES);
            }
            if (fechaBaja.getTime() < fechaAlta.getTime()) {
                log.error(LogConstants.LOG_FBAJA_ANTERIOR_FALTA,
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_DATES);
            }
        }
        validateParamsLength(acTarjetas);
    }

    /**
     * Comprueba que los campos de la tarjeta de empleados son válidos
     *
     * @param acTarjetas Objeto tarjeta a validar
     * @throws IntranetException NAME_NULL, TEMPORARY_EMPLOYEE_CARD_ALREADY_EXISTS, INVALID_DATES
     */
    private void validateTemporaryEmployeeCard(AcTarjetas acTarjetas) throws IntranetException {
        String tarjeta = acTarjetas.getTarjeta();
        AcTarjetas tarjetaAux;

        //* Create validations *//
        // Validación tarjeta
        if (tarjeta == null) {
            log.error(LogConstants.LOG_CARD_NOT_NULL,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);

        } else {   // Check tarjeta not exists already
            tarjetaAux = gestionTarjetasRepository.findByTarjetaLike(tarjeta);
            if ((tarjetaAux != null) && (!acTarjetas.getIdCiaEmpleado().equals(tarjetaAux.getIdCiaEmpleado()))) {
                log.error(LogConstants.LOG_CARD_TEMPORAL,
                        SecurityUtils.getCurrentUserLogin(), tarjetaAux.getTarjeta(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TEMPORARY_EMPLOYEE_CARD_ALREADY_EXISTS);
            }
        }

        validateParamsLength(acTarjetas);
    }

    /**
     * Comprueba que la longitud de los parametos de la tarjeta de usuarios externos son validos
     *
     * @param acTarjetas Objeto tarjeta a validar
     * @throws IntranetException MAX_LENGTH_FIELD_EXCEEDED
     */
    private void validateParamsLength(AcTarjetas acTarjetas) throws IntranetException {
        if (acTarjetas.getTarjeta() != null && acTarjetas.getTarjeta().length() > 50) {
            log.error(LogConstants.LOG_CARD_INV_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (acTarjetas.getDescripcion() != null && acTarjetas.getDescripcion().length() > 100) {
            log.error(LogConstants.LOG_CARD_DESC_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
    }

    /**
     * Encuentra una tarjeta asociada a un empleado por su ID de compañía.
     *
     * @param idCiaEmpleado ID de compañía del empleado.
     * @return La tarjeta encontrada o null si no existe.
     */
    public AcTarjetas findCardByEmployeeId(Integer idCiaEmpleado) {
        return gestionTarjetasRepository.obtenerTarjetaPorIdCiaEmpleado(idCiaEmpleado);
    }

    /**
     * Actualiza los detalles de una tarjeta existente en la base de datos.
     *
     * @param tarjeta Objeto tarjeta con los datos actualizados.
     * @return
     */
    public AcTarjetas updateCard(AcTarjetas tarjeta) {
        gestionTarjetasRepository.actualizarTajetaEmpleado(
                tarjeta.getIdCiaEmpleado(),
                tarjeta.getTarjeta(),
                tarjeta.getDescripcion(),
                tarjeta.getFechaAltaTarjeta(),
                tarjeta.getIdCiaUsuarioModi(),
                tarjeta.getProcedencia(),
                tarjeta.getAccesoCPD(),
                tarjeta.getAccesoAlmacen()
        );
        return tarjeta;
    }

    /**
     * Comprueba si una tarjeta está actualmente en uso.
     *
     * @param cardNumber Código de la tarjeta que se quiere verificar.
     * @return true si la tarjeta está en uso, false en caso contrario.
     */
    @Override
    public boolean isCardInUse(String cardNumber) throws IntranetException {
        try {
            // Comprueba si la tarjeta está asociada a algún empleado activo
            List<EmEmpleados> empleados = empleadosRepository.findByCardNumber(cardNumber);
            if (!empleados.isEmpty()) {
                for (EmEmpleados empleado : empleados) {
                    // Verifica si el empleado está activo
                    if (empleado.getFechaBajaCia() == null || empleado.getFechaBajaCia().after(new Date())) {
                        return true;
                    }
                }
            }

            // Comprueba si la tarjeta está registrada en la tabla de fichajes
            List<AcFichajes> fichajes = fichajesRepository.findByCardNumber(cardNumber);
            if (!fichajes.isEmpty()) {
                return true;
            }

            // Otros chequeos adicionales, como tarjetas temporales, si aplica
            AcTarjetas tarjeta = gestionTarjetasRepository.findByTarjetaLike(cardNumber);
            if (tarjeta != null) {
                // Comprueba si la tarjeta está activa
                return tarjeta.getFechaBajaTarjeta() == null || tarjeta.getFechaBajaTarjeta().after(new Date());
            }

            return false;
        } catch (Exception e) {
            log.error("Error verificando si la tarjeta está en uso: {}", e.getMessage());
        }
        return false;
    }
}

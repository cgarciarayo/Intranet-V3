package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.commons.codec.binary.Base64;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.inject.Inject;
import java.math.BigInteger;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Calendar;
import java.util.Date;


/**
 * Clase que contendra la comunicacion con los endpoints hacia las raspberrys de la oficina
 */
@Service
public class GestionSinronizacionTarjetas {
    private static final Logger log = FsLogManager.getLogger(GestionSinronizacionTarjetas.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String key = "Bar12345Bar12345";

    @Autowired
    private Environment env;

    @Inject
    private RestTemplate restTemplate;

    public ResponseEntity<String> obtenerFichajes(Calendar fechaInicio, String propertyacceso) {
        String uri = "";
        Long date = (fechaInicio.getTime().getTime());
        String params = "{ \"ts\" : "+date+" }";
        String paramsMD5=getMd5(params);

        try{
            RestTemplate rest = new RestTemplate();
            //            uri = "http://192.168.10.57:8888/logAcceso";
            uri =  env.getProperty(propertyacceso) + "/logAccesoNoDelete";

            String intracrypt = encryptSign(paramsMD5);
            String depc = decryptSign(intracrypt);
            //String depc = decryptSign(intracrypt);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<String> response = restTemplate.exchange(uri+"?s="+ intracrypt +"&h="+ date,HttpMethod.POST, new HttpEntity<>(params),String.class);
            log.info("El codigo de estado de la comunicación ha sido el :" + response.getStatusCode().value());
            return response;

        }catch (Exception ex){
            log.info("Error al pedir los datos de fichajes " + ex);
        }
        return new ResponseEntity<String>(HttpStatus.BAD_REQUEST);
    }

    public String encryptSign(String text) {
        try {
            // texto a cifrar, le añadimos la fecha actual para su posterior comprobación y de este modo se añade una capa más de seguridad
            text += ":" + new Date().getTime();
            //generamos el secrretKey a partir de la clave para poder trabajar con ella
            Key aeskey = new SecretKeySpec(key.getBytes(), "AES");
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


    private String getMd5(String input) {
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
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return null;
    }
    public String decryptSign(String textEncrypt) {
        try {
            //Algoritmo para el cifrado
            Cipher cipher = Cipher.getInstance("AES");
            //generamos el secrretKey a partir de la clave para poder trabajar con ella
            Key aeskey = new SecretKeySpec(key.getBytes(), "AES");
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
}

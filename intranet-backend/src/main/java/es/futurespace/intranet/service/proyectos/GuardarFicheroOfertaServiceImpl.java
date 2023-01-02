package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.PathCreator;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Iterator;
import java.util.Map;

/**
 * Servicio para la gestion de los ficheros de oferta
 */
@Service
public class GuardarFicheroOfertaServiceImpl implements GuardarFicheroOfertaService {

    private static final Logger log = LogManager.getLogger(GuardarFicheroOfertaServiceImpl.class);
    private final Logger logError = FsLogManager.getErrorLog();
    private static final String ESTADO_SUBIDA = Constants.ESTADO_SUBIDA;
    private static final String API_URL = Constants.API_URL;

    /**
     * REST_Api Da la orden de crear la estructura de carpetas necesaria para guardar una oferta y guarda el fichero de
     * la oferta.
     *
     * @param response 200 -> si se ha guardado correctamente el fichero
     *                 401 -> si no se tienen permisos de escritura en la carpeta de destino
     *                 417 -> si ocurre algún error al crear el fichero
     *                 <p>
     *                 POST /GestorArchivosOfertas
     */
    @Override
    public ResponseEntity<String> conexion(HttpServletRequest request, HttpServletResponse response) throws URISyntaxException, IOException, JSONException {
        String userLoggedIn = null;

        try {
            userLoggedIn = SecurityUtils.getCurrentUserLogin();
            log.info(LogConstants.LOG_CONEXION, userLoggedIn);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERRORUSU, e.getMessage());
        }

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.setLocation(new URI(API_URL));
        responseHeaders.add(ESTADO_SUBIDA, "");

        ResponseEntity<String> resultado = new ResponseEntity<>(HttpStatus.CHECKPOINT);
        JSONObject respuesta = new JSONObject();

        MultipartHttpServletRequest mRequest;
        InputStream input;

        log.debug(LogConstants.LOG_GUARDARFICHERO, userLoggedIn);

        String filePathString = Constants.FILE_PATH;
        String estadoString = Constants.ESTADO;
        String errorString = Constants.ERROR_STRING;

        try {
            mRequest = (MultipartHttpServletRequest) request;
            mRequest.getParameterMap();

            Iterator<String> itr = mRequest.getFileNames();
            while (itr.hasNext()) {
                MultipartFile mFile = mRequest.getFile(itr.next());

                log.info(LogConstants.LOG_INTENTARGUARDAR, userLoggedIn, mFile.getName());

                input = mFile.getInputStream();
                String filePath = PathCreator.guardarFichero(mFile.getName(), getBytes(input));
                input.close();
                log.info(LogConstants.LOG_FICHEROCORRECTO, userLoggedIn);
                response.addHeader(HttpHeaders.CONNECTION, HttpStatus.OK.toString());
                response.setStatus(HttpServletResponse.SC_OK);
                responseHeaders.set(HttpHeaders.ACCEPT, LogConstants.LOG_SFTP);
                responseHeaders.set(ESTADO_SUBIDA, LogConstants.LOG_SATISFACTORIA);
                respuesta.put(filePathString, filePath);
                respuesta.put(estadoString, Constants.OK_STRING);
                resultado = new ResponseEntity<>(respuesta.toString(), responseHeaders, HttpStatus.OK);
            }
        } catch (IOException ioe) {
            log.error(LogConstants.LOG_ERRORGUARDAR, userLoggedIn, ioe.getMessage());
            response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED, ioe.getMessage());//417
            responseHeaders.set(ESTADO_SUBIDA, errorString);
            respuesta.put(filePathString, "");
            respuesta.put(estadoString, ioe);
            resultado = new ResponseEntity<>(respuesta.toString(), responseHeaders, HttpStatus.NOT_MODIFIED);//304
        } catch (SecurityException se) {
            log.error(LogConstants.LOG_ERRORGUARDAR, userLoggedIn, se.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, se.getMessage());//401
            responseHeaders.set(ESTADO_SUBIDA, errorString);
            respuesta.put(filePathString, "");
            respuesta.put(estadoString, se.getMessage());
            resultado = new ResponseEntity<>(respuesta.toString(), responseHeaders, HttpStatus.NOT_MODIFIED);//304
        }

        return resultado;
    }

    /**
     * Metodo para extraer el contenido de los ficheros
     */
    public static byte[] getBytes(InputStream is) throws IOException, OutOfMemoryError {
        int len;
        int size = 2 * 1024 * 1024;
        byte[] buf;

        if (is instanceof ByteArrayInputStream) {
            size = is.available();
            buf = new byte[size];
            is.read(buf, 0, size);
        } else {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            buf = new byte[size];
            while ((len = is.read(buf, 0, size)) != -1)
                bos.write(buf, 0, len);
            buf = bos.toByteArray();
        }
        return buf;
    }

    /**
     * REST_Api Da la orden de crear la estructura de carpetas necesaria para guardar una oferta y guarda el fichero de
     * la oferta.
     */
    public void saveOfertaFromProyecto(Map<String, MultipartFile> files) throws Exception {
        String userLoggedIn = null;
        try {
            userLoggedIn = SecurityUtils.getCurrentUserLogin();
            log.info(LogConstants.LOG_SAVEOFERTAPROYECTO, userLoggedIn);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERRORUSU, e.getMessage());
            logError.error(LogConstants.LOG_ERRORUSU, e.getMessage());
            throw new IntranetException(ErroresEnum.PROJECT_OFERTA_LOGGED_USER_ERROR);
        }

        InputStream input;

        log.debug(LogConstants.LOG_GUARDARFICHERO, userLoggedIn);

        for (Map.Entry<String, MultipartFile> fileEntry : files.entrySet()) {
            MultipartFile mFile = fileEntry.getValue();

            log.info(LogConstants.LOG_INTENTARGUARDAR, userLoggedIn, mFile.getName());

            input = mFile.getInputStream();
            String filePath = PathCreator.guardarFichero(fileEntry.getKey(), getBytes(input));
            input.close();
            log.info(LogConstants.LOG_FICHEROCORRECTO, userLoggedIn);
        }
    }

    /**
     * REST_Api que obtiene el fichero de la oferta
     *
     * @param response 200 -> si se ha encontrado el fichero y los bytes del fichero
     *                 304 -> si la ruta es null o no se puede acceder al fichero
     *                 GET /conexionSFTP
     */
    @Override
    public ResponseEntity<byte[]> getFicheroOferta(HttpServletRequest request, HttpServletResponse response) {
        String userLoggedIn = null;
        try {
            userLoggedIn = SecurityUtils.getCurrentUserLogin();
            log.info(LogConstants.LOG_GETFICHEROOFERTA, userLoggedIn);
        } catch (
                Exception e) {
            log.error(LogConstants.LOG_ERRORUSU, e.getMessage());
        }

        ResponseEntity<byte[]> resultado;
        String ruta;
        byte[] datos;

        ruta = request.getParameter(Constants.OK_RUTA);//Si la ruta es null, saltará el error NullPointerException
        try (InputStream is = new FileInputStream(ruta)) {
            datos = getBytes(is);
            log.debug(LogConstants.LOG_FICHERORECUPERADO, userLoggedIn, datos.length / (1024));
            response.setStatus(HttpServletResponse.SC_OK);
            resultado = new ResponseEntity<>(datos, HttpStatus.OK);
            log.info(LogConstants.LOG_FICHERODESCARGADO, userLoggedIn, ruta);

        } catch (NullPointerException npe) {
            String msg = LogConstants.LOG_FICHERONODESCARGADO;
            resultado = new ResponseEntity<>(msg.getBytes(), HttpStatus.NOT_MODIFIED);
            log.error(msg);
            logError.error(msg);
        } catch (FileNotFoundException fnfe) {
            String msg = LogConstants.LOG_FICHERONODESCARGADO2
                    .concat(fnfe.getMessage());
            response.addHeader(Constants.ERROR_STRING, msg);

            resultado = new ResponseEntity<>(msg.getBytes(), HttpStatus.NO_CONTENT);
            log.error(msg);
        } catch (IOException ioe) {
            String msg = LogConstants.LOG_FICHERONODESCARGADO3
                    .concat(ioe.getMessage());
            resultado = new ResponseEntity<>(msg.getBytes(), HttpStatus.NOT_MODIFIED);
            log.error(msg);
            logError.error(msg);
        }

        return resultado;
    }


}

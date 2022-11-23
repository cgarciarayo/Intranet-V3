package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.PathCreator;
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
    private static final String ESTADO_SUBIDA = "Estado_Subida";
    private static final String API_URL = "/GestorArchivosOfertas";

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
            log.info("[{}] - conexion", userLoggedIn);
        } catch (Exception e) {
            log.error("Error al obtener el usuario logado: \t{}", e.getMessage());
        }

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.setLocation(new URI(API_URL));
        responseHeaders.add(ESTADO_SUBIDA, "");

        ResponseEntity<String> resultado = new ResponseEntity<>(HttpStatus.CHECKPOINT);
        JSONObject respuesta = new JSONObject();

        MultipartHttpServletRequest mRequest;
        InputStream input;

        log.debug("[{}] Tratamos de guardar el fichero", userLoggedIn);

        String filePathString = "filePath";
        String estadoString = "Estado";
        String errorString = "Error";

        try {
            mRequest = (MultipartHttpServletRequest) request;
            mRequest.getParameterMap();

            Iterator<String> itr = mRequest.getFileNames();
            while (itr.hasNext()) {
                MultipartFile mFile = mRequest.getFile(itr.next());

                log.info("[{}] Intentando guardar el fichero:\t{}", userLoggedIn, mFile.getName());

                input = mFile.getInputStream();
                String filePath = PathCreator.guardarFichero(mFile.getName(), getBytes(input));
                input.close();
                log.info("[{}] Fichero creado correctamente", userLoggedIn);
                response.addHeader(HttpHeaders.CONNECTION, HttpStatus.OK.toString());
                response.setStatus(HttpServletResponse.SC_OK);
                responseHeaders.set(HttpHeaders.ACCEPT, "Conexión a SFTP correcta");
                responseHeaders.set(ESTADO_SUBIDA, "Satisfactoria");
                respuesta.put(filePathString, filePath);
                respuesta.put(estadoString, "OK");
                resultado = new ResponseEntity<>(respuesta.toString(), responseHeaders, HttpStatus.OK);
            }
        } catch (IOException ioe) {
            log.error("[{}] Error al guardar un fichero. \t{}", userLoggedIn, ioe.getMessage());
            response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED, ioe.getMessage());//417
            responseHeaders.set(ESTADO_SUBIDA, errorString);
            respuesta.put(filePathString, "");
            respuesta.put(estadoString, ioe);
            resultado = new ResponseEntity<>(respuesta.toString(), responseHeaders, HttpStatus.NOT_MODIFIED);//304
        } catch (SecurityException se) {
            log.error("[{}] Error al guardar un fichero. \t{}", userLoggedIn, se.getMessage());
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
            log.info("[{}] - saveOfertaFromProyecto", userLoggedIn);
        } catch (Exception e) {
            log.error("Error al obtener el usuario logado: \t{}", e.getMessage());
            logError.error("Error al obtener el usuario logado: \t{}", e.getMessage());
            throw new IntranetException(ErroresEnum.PROJECT_OFERTA_LOGGED_USER_ERROR);
        }

        InputStream input;

        log.debug("[{}] Tratamos de guardar el fichero", userLoggedIn);

        for (Map.Entry<String, MultipartFile> fileEntry : files.entrySet()) {
            MultipartFile mFile = fileEntry.getValue();

            log.info("[{}] Intentando guardar el fichero:\t{}", userLoggedIn, mFile.getName());

            input = mFile.getInputStream();
            String filePath = PathCreator.guardarFichero(fileEntry.getKey(), getBytes(input));
            input.close();
            log.info("[{}] Fichero creado correctamente", userLoggedIn);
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
            log.info("[{}] - getFicheroOferta", userLoggedIn);
        } catch (
                Exception e) {
            log.error("Error al obtener el usuario logado: \t{}", e.getMessage());
        }

        ResponseEntity<byte[]> resultado;
        String ruta;
        byte[] datos;

        ruta = request.getParameter("ruta");//Si la ruta es null, saltará el error NullPointerException
        try (InputStream is = new FileInputStream(ruta)) {
            datos = getBytes(is);
            log.debug("[{}]  fichero recuperado tiene {}KB", userLoggedIn, datos.length / (1024));
            response.setStatus(HttpServletResponse.SC_OK);
            resultado = new ResponseEntity<>(datos, HttpStatus.OK);
            log.info("[{}] La descarga del fichero {} ha sido correcta", userLoggedIn, ruta);

        } catch (NullPointerException npe) {
            String msg = "No se puede descargar el fichero.\tNo se ha guardado nada aún.";
            resultado = new ResponseEntity<>(msg.getBytes(), HttpStatus.NOT_MODIFIED);
            log.error(msg);
            logError.error(msg);
        } catch (FileNotFoundException fnfe) {
            String msg = ("No se puede descargar el fichero.\tNo se ha encontrado el fichero especificado.\n"
                    .concat(fnfe.getMessage()));
            response.addHeader("Error", msg);

            resultado = new ResponseEntity<>(msg.getBytes(), HttpStatus.NO_CONTENT);
            log.error(msg);
        } catch (IOException ioe) {
            String msg = ("No se puede descargar el fichero.\tHa ocurrido un error inesperado.\n"
                    .concat(ioe.getMessage()));
            resultado = new ResponseEntity<>(msg.getBytes(), HttpStatus.NOT_MODIFIED);
            log.error(msg);
            logError.error(msg);
        }

        return resultado;
    }


}

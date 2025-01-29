package es.futurespace.intranet.utils.proyectos;

import es.futurespace.intranet.exception.IntranetException;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static es.futurespace.intranet.utils.constants.LogConstants.*;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;

@Log4j2
public final class ProyectosFilesUtils {

    private ProyectosFilesUtils() {
    }

    /**
     * Método que guarda en un directorio una oferta y que devuelve el nombre del fichero guardado
     *
     * @param path path en el que se guarda el fichero
     * @param multipartFile fichero a guardar
     */
    public static void guardadoFichero(Path path, MultipartFile multipartFile, String userLoggedIn) throws IntranetException {
        boolean newFile = false;
        try {
            if (multipartFile == null || multipartFile.isEmpty()) {
                throw new IntranetException(FILE_IS_EMPTY);
            }

            // Crear directorios si no existen
            if (!Files.exists(path)) {
                Files.createDirectories(path.getParent());
                log.info("-------------> CREACION DEL DIRECTORIO PORQUE NO EXISTIA: {}",path.toString());
                Files.createFile(path);
                newFile = true;
                log.info(LOG_NUEVO_FICHERO, userLoggedIn, path);
            }

            // Escribir el archivo
            log.info("-------------> ESCRITURA EN EL ARCHIVO: {}",multipartFile.getOriginalFilename());
            escribirSobreFichero(path, multipartFile, userLoggedIn);

        } catch (IntranetException e) {
            if (newFile) {
                deleteFichero(path, userLoggedIn);
            }
            throw e;
        } catch (IOException e) {
            log.error("Error de IO al escribir el archivo. Usuario: " + userLoggedIn + ". Error: " + e.getMessage());
            throw new IntranetException(FILE_WRITE_ERROR);
        } catch (Exception e) {
            log.error("Error inesperado al guardar el archivo. Usuario: " + userLoggedIn + ". Error: " + e.getMessage());
            throw new IntranetException(FILE_WRITE_ERROR);
        }
    }

    /**
     * Método para sobreescribir un fichero existente
     * @param path ruta del fichero
     * @param multipartFile fichero con el nuevo contenido que se va a aguardar
     * @param userLoggedIn usuario que está haciendo la operación
     * @throws IntranetException si falla la escritura del fichero
     */
    public static void escribirSobreFichero(Path path, MultipartFile multipartFile, String userLoggedIn) throws IntranetException{
        try(FileOutputStream output = new FileOutputStream(path.toFile())){
            log.info("-------------> BYTES A ESCRIBIR: ", multipartFile.getBytes());
            output.write(multipartFile.getBytes());
            log.info(LOG_FICHERO_EDITADO, userLoggedIn, path);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(FILE_WRITE_ERROR);
        }
    }

    /**
     * Método para eliminar ficheros
     * @param path2Delete fichero a eliminar
     * @param userLoggedIn usuario que esta logueado
     */
    public static void deleteFichero(Path path2Delete, String userLoggedIn){
        //El fichero se va a guardar en este directorio
        try{
            Files.deleteIfExists(path2Delete);
            log.info(LOG_FICHERO_ELIMINADO, userLoggedIn, path2Delete);

        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    /**
     * Comprueba si existe el fichero
     * @param path el path al fichero
     * @throws IntranetException si el fichero existe
     */
    public static void checkIfFileExists(Path path) throws IntranetException {

        if(Files.exists(path)){
            throw new IntranetException(FILE_JUST_EXISTS);
        }
    }
}

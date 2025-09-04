package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.OfertaDTO;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.proyectos.ProyectosFilesUtils;
import jakarta.validation.constraints.Null;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;

/**
 * Clase que implementa los metodos para el control de los ficheros de ofertas del panel de proyecto
 */
@Service
@Log4j2
public class OfertasServiceImpl implements OfertasService {

    private static final String OFERTAS = Constants.OFERTAS;

    @Value("${project.files.folder}")
    private String rootDirectory;

    private final OfertasRepository ofertasRepository;

    private final ProyectoRepository proyectoRepository;

    private final EmpleadosRepository empleadosRepository;

    public OfertasServiceImpl(OfertasRepository ofertasRepository, ProyectoRepository proyectoRepository,EmpleadosRepository empleadosRepository ) {
        this.ofertasRepository = ofertasRepository;
        this.proyectoRepository = proyectoRepository;
        this.empleadosRepository = empleadosRepository;
    }

    /**
     * Metodo que devuelve los datos de los ficheros de oferta de un proyecto por su id
     *
     * @param id - id del proyecto
     * @return - Lista de ofertas
     */
    public List<PrOfertas> findByProyecto(Integer id, String userLoggedIn) throws IntranetException {
        try {
            if (id == null) {
                throw new IntranetException(ErroresEnum.ID_PROYECT_NULL);
            }
            List<PrOfertas> ofertas = ofertasRepository.findByProyecto(id);
            log.debug(LogConstants.LOG_PROYECTOSAVE4, ofertas.size());
            return ofertas;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /***
     * Devuelve una lista con los ids de proyectos que contienen ofertas
     */
    public List<Long> getOfertasProyectoIdOnly(String userLoggedIn) {
        try {
            List<Long> listaId = ofertasRepository.getOfertasProyectoIdOnly();
            log.debug(LogConstants.LOG_PROYECTOSOFERTAS, listaId.size());
            return listaId;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Crea la oferta en base de datos
     *
     * @param oferta - Lista de ofertas
     * @return - Devuelve la lista de PrOfertas
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrOfertas altaOferta(OfertaDTO oferta, MultipartFile file, String userLoggedIn) throws IntranetException {

        PrOfertas nuevaOferta = new PrOfertas();
        nuevaOferta.setIdProyecto(oferta.getIdProyecto());
        nuevaOferta.setIdResponsableComercial(oferta.getIdResponsableComercial());
        nuevaOferta.setIdEstadoOferta(oferta.getIdEstadoOferta());
        nuevaOferta.setNumeroOferta(oferta.getNumeroOferta());
        nuevaOferta.setNumeroVersion(oferta.getNumeroVersion());
        nuevaOferta.setNumeroRevision(oferta.getNumeroRevision());
        nuevaOferta.setAutor(obtenerAutor(oferta.getAutor(),SecurityUtils.getCurrentUserUidCia()));

        nuevaOferta.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

        Path path = parseUrl(nuevaOferta,file.getOriginalFilename());
        log.info("-------------> PATH OFERTA: {}", path.toString());
        Path pathAbsoluto = Paths.get(rootDirectory,path.toString());
        log.info("-------------> PATH ABSOLUTO OFERTA: {}", pathAbsoluto.toString());
        ProyectosFilesUtils.checkIfFileExists(pathAbsoluto);
        log.info("-------------> URL DE LA OFERTA: {}", path.toString());
        nuevaOferta.setUrl(path.toString());


        log.debug(LogConstants.LOG_CREAEROFERTA, oferta.getIdOferta(), userLoggedIn);
        log.debug(LogConstants.LOG_OFERTA, oferta.getNumeroOferta());
        this.applyAllValidations(nuevaOferta, userLoggedIn);

        try {

            PrProyectos proyectoOferta = proyectoRepository.getProyectoById(oferta.getIdProyecto());
            Integer estadoProyecto= proyectoOferta.getIdEstadoProyecto();

            if((estadoProyecto==3 || estadoProyecto==4) && (oferta.getIdEstadoOferta()==1)) {
                List<PrOfertas> ofertas = ofertasRepository.findByProyecto(oferta.getIdProyecto());

                for (PrOfertas o : ofertas) {
                    if (o.getIdEstadoOferta() == 1) {
                        o.setIdEstadoOferta(2);
                    }
                }
            }


            nuevaOferta.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            log.info("-------------> GUARDADO DE LA OFERTA: {}", nuevaOferta.getUrl());
            PrOfertas ofertas = ofertasRepository.save(nuevaOferta);
            log.info("-------------> GUARDADO DEL FILE OFERTA: {}", file.getOriginalFilename());
            ProyectosFilesUtils.guardadoFichero(pathAbsoluto,file, userLoggedIn);

            return ofertas;

        } catch (DataAccessException e) {
            log.error(LogConstants.LOG_NOOFERTA, oferta.getIdOferta(), e.getMessage());
            throw new IntranetException(LogConstants. LOG_ERROR_OFERTA);
        }

    }

    /**
     * Edita la oferta en base de datos
     *
     * @param oferta - Oferta a editar
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editarOferta(OfertaDTO oferta, MultipartFile file, String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_EDITAR_OFERTA, oferta.getIdOferta(), userLoggedIn);

        Optional<PrOfertas> ofertasOptional= ofertasRepository.findById(oferta.getIdOferta());

        if(ofertasOptional.isEmpty()){
            throw new IntranetException(OFFER_NOT_FOUND);
        }

        PrOfertas oferta2Update = ofertasOptional.get();

        oferta2Update.setIdResponsableComercial(oferta.getIdResponsableComercial());
        oferta2Update.setIdEstadoOferta(oferta.getIdEstadoOferta());
        oferta2Update.setNumeroOferta(oferta.getNumeroOferta());
        oferta2Update.setNumeroVersion(oferta.getNumeroVersion());
        oferta2Update.setNumeroRevision(oferta.getNumeroRevision());
        oferta2Update.setAutor(obtenerAutor(oferta.getAutor(),SecurityUtils.getCurrentUserUidCia()));
        oferta2Update.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

        Path path = null;
        Path oldPath = Paths.get(oferta2Update.getUrl());
        Path pathAbsoluto = null;
        if(file != null){
            path = parseUrl(oferta2Update, file.getOriginalFilename());
            pathAbsoluto = Paths.get(rootDirectory,path.toString());
            if (!path.getFileName().toString().equals(oldPath.getFileName().toString())){
                ProyectosFilesUtils.checkIfFileExists(pathAbsoluto);
            }
            oferta2Update.setUrl(path.toString());
        }

        this.applyAllValidations(oferta2Update, userLoggedIn);

        try {
            ofertasRepository.editarOferta(oferta2Update.getIdOferta(),
                    oferta2Update.getNumeroVersion(), oferta2Update.getNumeroRevision(),
                    oferta2Update.getUrl(), oferta2Update.getIdEstadoOferta(),
                    oferta2Update.getIdResponsableComercial(), oferta2Update.getAutor(), SecurityUtils.getCurrentUserUidCia());

            if (file != null){
                ProyectosFilesUtils.guardadoFichero(pathAbsoluto,file, userLoggedIn);
                if (!path.getFileName().toString().equals(oldPath.getFileName().toString())){
                    //Se elimina el fichero antiguo en caso de que se haya generado un fichero nuevo
                    ProyectosFilesUtils.deleteFichero(Paths.get(rootDirectory,oldPath.toString()),userLoggedIn);
                }
            }

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_EDITAR, oferta.getIdOferta(),e.getMessage());
            throw e;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer bajaOferta(Integer idOferta,String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_RESET_USUOFERTA, idOferta);
        try {
            // Itero sobre la lista de ofertas las cuales se hará set su fecha de baja
            if (idOferta != null) {
                // Recuperamos una oferta
                Optional<PrOfertas> ofertasOptional= ofertasRepository.findById(idOferta);

                if(ofertasOptional.isEmpty()){
                    throw new IntranetException(OFFER_NOT_FOUND);
                }

                PrOfertas ofert = ofertasOptional.get();
                log.debug(LogConstants.LOG_ID_FECHA_OFERTA, idOferta, ofert.getFechaBaja());

                try {
                    log.info(LogConstants.LOG_BORRAR_OFERTA, userLoggedIn, ofert.getUrl());
                    ofertasRepository.darDeBajaOfertaPorId(idOferta);



                    /***********************************************************************************************
                     * Modificación: ya no se requiere que el archivo del documento antiguo que se ha borrado de   *
                     * la BBDD, permanezca guardado en el sistema de archivos, por lo que se consigue el path      *
                     * y se elimina con "deleteFichero"                                                            *
                     ***********************************************************************************************/

                    Path oldPath = Paths.get(ofert.getUrl());
                    ProyectosFilesUtils.deleteFichero(Paths.get(rootDirectory,oldPath.toString()),userLoggedIn);



                    log.info(LogConstants.LOG_BORRAR_OFERTA2, userLoggedIn, ofert.getUrl());
                } catch (Exception e) {
                    log.error(LogConstants.LOG_BORRAR_OFERTA3, idOferta, e.getMessage());
                    throw new IntranetException(OFFER_DISABLE_GENERAL_ERROR);
                }
            }

            return idOferta;
        }catch (IntranetException e){
            log.error(LogConstants.LOG_DARBAJA_OFERTA, userLoggedIn, idOferta,e.getMessage());
            throw e;
        }

    }

    /**
     * Método para activar una oferta
     *
     * @param idOferta     identificador de la oferta a activar
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción relativa a errores
     */
    @Override
    public void activarOferta(int idOferta, String userLoggedIn) throws IntranetException {
        log.info(LogConstants.LOG_OFERTA_ACTIVAR, userLoggedIn, idOferta);
        try {
            ofertasRepository.activarOferta(idOferta, null);
        } catch (NullPointerException e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_GENERAL_ERROR);
        }
    }

    private void applyAllValidations(PrOfertas oferta, String userLoggedIn) throws IntranetException{

        try {
            log.info(LogConstants.LOG_VALIDATIONS,userLoggedIn,oferta.getIdOferta());
            validateNOferta(oferta, userLoggedIn);
            validateNVersion(oferta, userLoggedIn);
            validateNRevision(oferta, userLoggedIn);
            validateIdResponsableComercial(oferta, userLoggedIn);
            validateSpecialCharactersFilename(oferta, userLoggedIn);
            validateReservedFilenames(oferta, userLoggedIn);
            validateFilenameLength(oferta, userLoggedIn);
            validateFileExtension(oferta, userLoggedIn);
        }catch (IntranetException e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Devuelve el path adaptado al entorno de ejecución donde se encuentre la oferta.
     *
     * @param oferta objeto que contiene los datos para generar el path
     * @param filename nombre del fichero
     * @return Path donde está la oferta o donde se debe guardar
     */

    private Path parseUrl(PrOfertas oferta, String filename) {
        PrProyectos proyecto = proyectoRepository.getProyectoById(oferta.getIdProyecto());

        // Se obtiene el nombre del documento

        return Paths.get(OFERTAS, proyecto.getCliente().getNombre().substring(0,1), proyecto.getCliente().getNombre(), proyecto.getIdProyecto() + "-" + proyecto.getNombre(),
                Constants.BARRA1, Constants.BARRA2, filename);

    }


    /**
     * Se descarga la oferta partir de su id
     *
     * @param idOferta el id de la oferta
     * @return el fichero
     * @throws IntranetException si ocurre algún error o si no se encuentra la oferta
     */
    @Override
    public Resource descargaFicheroDeOferta(Integer idOferta, String userLoggedIn) throws IntranetException {
        Optional<PrOfertas> oferta = ofertasRepository.findById(idOferta);

        if(oferta.isEmpty()){
            throw new IntranetException(OFFER_NOT_FOUND);
        }

        try{
            log.info("-------------> URL PARA DESCARGAR LA OFERTA: ", oferta.get().getUrl());
            Path uploadDirectory = Paths.get(rootDirectory, oferta.get().getUrl());

            if (Files.exists(uploadDirectory)) {
                log.info("-------------> URL RESOURCE OFERTA: ", uploadDirectory.toString());
                return new UrlResource(uploadDirectory.toUri());
            }else{
                throw new IntranetException(FILE_NOT_FOUND);
            }
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(FILE_READ_ERROR);
        }

    }

    /////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////

    public void validateNVersion(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        try {
            if (oferta.getNumeroVersion() == null) {
                log.error(LogConstants.LOG_ERROR_NUMEROVERSION, userLoggedIn);
                throw new IntranetException(ErroresEnum.N_VERSION_NOT_NULL);
            }
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    public void validateNOferta(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        try {
            if (oferta.getNumeroOferta() == null) {
                log.error(LogConstants.LOG_ERROR_NUMEROOFERTA, userLoggedIn);
                throw new IntranetException(ErroresEnum.N_OFERTA_NOT_NULL);
            }
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    public void validateNRevision(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        try {
            if (oferta.getNumeroRevision() == null) {
                log.error(LogConstants.LOG_ERROR_NUMEROVERSION, userLoggedIn);
                throw new IntranetException(ErroresEnum.N_REVISION_NOT_NULL);
            }
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    public void validateIdResponsableComercial(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        try {
            if (oferta.getIdResponsableComercial() == null) {
                log.error(LogConstants.LOG_ERROR_IDRESPONSABLECOMERCIAL, userLoggedIn);
                throw new IntranetException(ErroresEnum.ID_RESPONSABLE_COMERCIAL_NOT_NULL);
            }
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    private void validateSpecialCharactersFilename(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        final String REGEX = "^[\\w- ]+\\.{1}[\\w-]+$";
        String nombre = oferta.getUrl();
        String fileName = oferta.getUrl();

        if (nombre.contains("\\")) {
            fileName = nombre.substring(nombre.lastIndexOf('\\') + 1);
        } else if (nombre.contains("/")) {
            fileName = nombre.substring(nombre.lastIndexOf('/') + 1);
        }

        final Pattern PATTERN = Pattern.compile(REGEX);
        final Matcher MATCHER = PATTERN.matcher(fileName);

        if (!MATCHER.find()) {
            log.error(LogConstants.LOG_CARACTER,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(SPECIAL_CHARACTERS);
        }
    }

    private void validateReservedFilenames(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        final String REGEX = "^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*$|^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*\\.+.*$";
        String nombre = oferta.getUrl();
        String fileName = oferta.getUrl();

        if (nombre.contains("\\")) {
            fileName = nombre.substring(nombre.lastIndexOf('\\') + 1);
        } else if (nombre.contains("/")) {
            fileName = nombre.substring(nombre.lastIndexOf('/') + 1);
        }

        final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher MATCHER = PATTERN.matcher(fileName);

        if (MATCHER.find()) {
            log.error(LogConstants.LOG_RESERVADO,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(RESERVED_NAMES);
        }
    }

    private void validateFilenameLength(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        String fileName = oferta.getUrl();

        if (oferta.getUrl().contains("\\")) {
            fileName = oferta.getUrl().substring(oferta.getUrl().lastIndexOf('\\') + 1);
        } else if (oferta.getUrl().contains("/")) {
            fileName = oferta.getUrl().substring(oferta.getUrl().lastIndexOf('/') + 1);
        }

        if (fileName != null && fileName.length() > 100) {
            log.error(LogConstants.LOG_CARACTER2,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    private void validateFileExtension(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        final String REGEX = ".*\\.[^.]+$";
        String nombre = oferta.getUrl();
        String fileName = oferta.getUrl();

        if (nombre.contains("\\")) {
            fileName = nombre.substring(nombre.lastIndexOf('\\') + 1);
        } else if (nombre.contains("/")) {
            fileName = nombre.substring(nombre.lastIndexOf('/') + 1);
        }

        final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher MATCHER = PATTERN.matcher(fileName);

        if (!MATCHER.find()) {
            log.error(LogConstants.LOG_EXTENSION,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_FILE_EXTENSION);
        }
    }
    private String obtenerAutor(String autor, Integer idCia) {
        if (autor == null) {
            EmEmpleados empleado = empleadosRepository.getEmployeeByidCia(idCia);
            return empleado.getIdCiaEmpleado() + " - " + empleado.getNombre() + " " + empleado.getPrimerApellido()+ " " + empleado.getSegundoApellido();
        } else {
            return autor;
        }
    }

    @Override
    public Page<PrOfertas> obtenerOfertasEjCreadasOModificadasDesde(Date fecha, Pageable pageable) {
        return ofertasRepository.obtenerOfertasCreadasOModificadasDesde(fecha, pageable);
    }

}

package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.IntranetGlobalDefinitions;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static es.futurespace.intranet.exception.ErroresEnum.*;

/**
 * Clase que implementa los metodos para el control de los ficheros de ofertas del panel de proyecto
 */
@Service
public class OfertasServiceImpl implements OfertasService {

    private static final Logger log = LogManager.getLogger(OfertasServiceImpl.class);
    private final Logger logError = FsLogManager.getErrorLog();
    private static final String OFERTAS = "Ofertas";

    private Path ficheroEncontrado;
    //Recoge el tipo de slash dependiendo del entono (Unix o Win).
    private static final String BARRA = System.getProperty("file.separator");
    //private static final String ROOTDIRECTORY ="C:\\Users\\palvarez\\Documents\\Intranet\\UploadDownloadFiles";     // Para pruebas en local
    private static final String ROOTDIRECTORY = (BARRA.equals("\\")) ? "C:\\" : "/";                  // Para pruebas en dev/pre
    //private static final String OFERTAS = (BARRA.equals("\\")) ? "C:\\Ofertas" : "/Ofertas";
    private static String urlOfertaNew;

    private final ClienteRepository clienteRepository;

    private final OfertasRepository ofertasRepository;

    private final GuardarFicheroOfertaService guardarFicheroOfertaService;

    private final Environment env;

    private final ProyectoRepository proyectoRepository;

    @Autowired
    public OfertasServiceImpl(ClienteRepository clienteRepository, OfertasRepository ofertasRepository, GuardarFicheroOfertaService guardarFicheroOfertaService, Environment env, ProyectoRepository proyectoRepository) {
        this.clienteRepository = clienteRepository;
        this.ofertasRepository = ofertasRepository;
        this.guardarFicheroOfertaService = guardarFicheroOfertaService;
        this.env = env;
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Metodo para el control de ofertas al guardar o editar un proyecto desde el panel de proyecto
     *
     * @param proyectoDTO - Bean con los datos de proyecto
     * @param fileMap     - Mapa de ficheros
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void controlOfertas(PanelProyectoDTO proyectoDTO, Map<String, MultipartFile> fileMap, String userLoggedIn) throws Exception {
        log.info(" {} - saveAllProyecto - controlOfertas - Iniciando Control de PrOfertas", RequestMethod.POST);
        List<PrOfertas> newOfertas = proyectoDTO.getOfertasNuevas();
        List<PrOfertas> updateOfertas = proyectoDTO.getOfertasEditadas();
        ResponseEntity response = new ResponseEntity(HttpStatus.OK);
        try {
            if (!newOfertas.isEmpty()) {
                response = crearOfertas(newOfertas, proyectoDTO, userLoggedIn);
                if (response.getStatusCode().equals(HttpStatus.OK)) {
                    guardarFicheroOfertaService.saveOfertaFromProyecto(fileMap);
                }
            }

            if (!updateOfertas.isEmpty()) {
                response = editarOfertas(updateOfertas, userLoggedIn);
            }
            log.info(" {} - saveAllProyecto - controlOfertas - Respuesta Control de PrOfertas {}", RequestMethod.POST, response.getStatusCode().value());
            log.info(" {} - saveAllProyecto - controlOfertas - Fin Control de PrOfertas", RequestMethod.POST);
        } catch (Exception e) {
            logError.error(e.getMessage());
            log.error(e.getMessage());
            throw new IntranetException(ErroresEnum.PROJECT_OFERTA_GENERAL_ERROR);
        }

        if (!response.getStatusCode().equals(HttpStatus.OK)) {
            throw new IntranetException(ErroresEnum.PROJECT_OFERTA_GENERAL_ERROR);
        }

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
            log.debug("Número de ofertas asociadas al proyecto: {}", ofertas.size());
            return ofertas;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /***
     * Devuelve una lista con los ids de proyectos que contienen ofertas
     */
    public List<Long> getOfertasProyectoIdOnly(String userLoggedIn) {
        try {
            List<Long> listaId = ofertasRepository.getOfertasProyectoIdOnly();
            log.debug("Número de proyectos con ofertas: {}", listaId.size());
            return listaId;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Crea la oferta en base de datos
     *
     * @param listaOfertas - Lista de ofertas
     * @param proyectoDTO  - Bean de guardado de proyecto
     * @return - Devuelve la lista de PrOfertas
     */
    @Override
    public ResponseEntity<PrOfertas> crearOfertas(List<PrOfertas> listaOfertas, PanelProyectoDTO proyectoDTO,
                                                  String userLoggedIn) throws Exception {
        try {
            HttpHeaders responseHeaders = new HttpHeaders();
            String uri = "/ofertasProyecto";
            responseHeaders.setLocation(new URI(uri));
            responseHeaders.add("Crear_ofertas", "Creando ofertas");

            ResponseEntity<PrOfertas> resultado = new ResponseEntity<>(HttpStatus.CHECKPOINT);

            if (userLoggedIn == null) {
                log.debug(IntranetGlobalDefinitions.OFERTASRESOURCE_ERROR_LOGIN_DEFAULT);
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            log.debug("REST request to create Oferta's list: {} by {}", listaOfertas.size(), userLoggedIn);
            //String ROOTDIRECTORY = "C:";
            /*boolean origin = env.getProperty("spring.datasource.url").equals("jdbc:mysql://192.168.10.19:3306/INTRANET_DES?useSSL=false");

            if (env.getActiveProfiles()[0].equals("pre") && origin) {
                ROOTDIRECTORY = "C:";
            }*/

            for (PrOfertas oferta : listaOfertas) {
                log.debug("Oferta a crearse: {}", oferta.getNumeroOferta());
                oferta = validateNOferta(oferta, userLoggedIn);
                oferta = validateNVersion(oferta, userLoggedIn);
                oferta = validateNRevision(oferta, userLoggedIn);
                oferta = validateidResponsableComercial(oferta, userLoggedIn);
                validateSpecialCharactersFilename(oferta, userLoggedIn);
                validateReservedFilenames(oferta, userLoggedIn);
                validateFilenameLength(oferta, userLoggedIn);
                validateFileExtension(oferta, userLoggedIn);

//                oferta.setIdProyecto(proyectoDTO.getProyecto().getIdProyecto());
                oferta.setNumeroOferta(oferta.getNumeroOferta());
                oferta.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oferta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
                oferta.setAutor(oferta.getAutor());
                //String urlFinal = parseUrl(oferta);
                String urlFinal = oferta.getUrl();
                oferta.setUrl(urlFinal);
                try {
                    ofertasRepository.save(oferta);
                    resultado = new ResponseEntity<>(oferta, responseHeaders, HttpStatus.OK);
                } catch (DataAccessException e) {
                    log.error("No se ha podido encontrar la oferta {}: \t{}", oferta.getIdOferta(), e.getMessage());
                    resultado = new ResponseEntity<>(oferta, responseHeaders, HttpStatus.BAD_GATEWAY);
                }
            }
            return resultado;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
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
    public List<PrOfertas> altaOferta(PrOfertas oferta, String userLoggedIn) throws Exception {
        try {
            HttpHeaders responseHeaders = new HttpHeaders();
            String uri = "/ofertasProyecto";
            responseHeaders.setLocation(new URI(uri));
            responseHeaders.add("Crear_ofertas", "Creando ofertas");
            List<PrOfertas> resultado = new ArrayList<>();

            log.debug("REST request to create Oferta: {} by {}", oferta.getIdOferta(), userLoggedIn);

            if (oferta != null) {
                log.debug("Oferta a crearse: {}", oferta.getNumeroOferta());

                oferta = validateNOferta(oferta, userLoggedIn);
                oferta = validateNVersion(oferta, userLoggedIn);
                oferta = validateNRevision(oferta, userLoggedIn);
                oferta = validateidResponsableComercial(oferta, userLoggedIn);
                validateSpecialCharactersFilename(oferta, userLoggedIn);
                validateReservedFilenames(oferta, userLoggedIn);
                validateFilenameLength(oferta, userLoggedIn);
                validateFileExtension(oferta, userLoggedIn);

                //Añado el objeto Cliente a la oferta
                ClClientes cliente = clienteRepository.findByIdCliente(oferta.getProyecto().getIdCliente());
                PrProyectos proyecto = oferta.getProyecto();
                proyecto.setCliente(cliente);
                oferta.setProyecto(proyecto);


                String urlOferta = parseUrl(oferta);
                if (!urlOferta.equals("")) {
                    oferta.setUrl(urlOferta);
                }
                //oferta.setUrl(ROOTDIRECTORY + urlOferta);
                urlOfertaNew = oferta.getUrl();
                try {
                    PrOfertas nuevaOferta = new PrOfertas();
                    nuevaOferta.setIdProyecto(oferta.getIdProyecto());
                    nuevaOferta.setIdResponsableComercial(oferta.getEmpleadoResponsableComercial().getIdCiaEmpleado());
                    nuevaOferta.setIdEstadoOferta(oferta.getEstadoOferta().getIdEstadoOferta());
                    nuevaOferta.setNumeroOferta(oferta.getNumeroOferta());
                    nuevaOferta.setNumeroVersion(oferta.getNumeroVersion());
                    nuevaOferta.setNumeroRevision(oferta.getNumeroRevision());
                    nuevaOferta.setUrl(oferta.getUrl());
                    nuevaOferta.setAutor(oferta.getAutor());
                    nuevaOferta.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    nuevaOferta.setFechaAlta(new Date(System.currentTimeMillis()));

                    ofertasRepository.save(nuevaOferta);
                    resultado.add(nuevaOferta);
                } catch (DataAccessException e) {
                    log.error("No se ha podido encontrar la oferta {}: \t{}", oferta.getIdOferta(), e.getMessage());
                    throw new IntranetException("Error durante el guardado, No se ha podido crear la oferta. Error Interno");
                }
            }
            return resultado;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Edita la oferta en base de datos
     *
     * @param oferta - Oferta a editar
     * @return - Devuelve la oferta editada
     */
    @Override
    public PrOfertas editarOferta(PrOfertas oferta, String userLoggedIn) throws Exception {
        try {

            //String ROOTDIRECTORY = "C:"; // Descomentar subida a pre/dev
            /*boolean origin = env.getProperty("spring.datasource.url").equals("jdbc:mysql://192.168.10.19:3306/INTRANET_DES?useSSL=false");

            if (env.getActiveProfiles()[0].equals("pre") && origin) {
                ROOTDIRECTORY = "C:";
            }*/

            log.debug("REST request to edit Offer: {} by {}", oferta.getIdOferta(), userLoggedIn);

            if (oferta != null) {
                oferta = validateNOferta(oferta, userLoggedIn);
                oferta = validateNVersion(oferta, userLoggedIn);
                oferta = validateNRevision(oferta, userLoggedIn);
                oferta = validateidResponsableComercial(oferta, userLoggedIn);
                validateSpecialCharactersFilename(oferta, userLoggedIn);
                validateReservedFilenames(oferta, userLoggedIn);
                validateFilenameLength(oferta, userLoggedIn);
                validateFileExtension(oferta, userLoggedIn);

                try {
                    //Añado el objeto proyecto a la oferta
                    PrProyectos proyecto = proyectoRepository.findProyectoById(oferta.getIdProyecto());
                    oferta.setProyecto(proyecto);

                    //Añado el objeto cliente a la oferta
                    ClClientes cliente = clienteRepository.findByIdCliente(oferta.getProyecto().getIdCliente());
                    proyecto.setCliente(cliente);

                    String urlOferta = parseUrl(oferta);
                    if (!urlOferta.equals("")) {
                        oferta.setUrl(urlOferta);
                    }
                    urlOfertaNew = oferta.getUrl();
                    Integer idEstadoOferta = oferta.getIdEstadoOferta();
                    Integer idResponsableComercial = oferta.getIdResponsableComercial();

                    ofertasRepository.editarOferta(oferta.getIdOferta(), oferta.getNumeroVersion(), oferta.getNumeroRevision(), oferta.getUrl(),
                            idEstadoOferta, idResponsableComercial, oferta.getAutor());
                    urlOfertaNew = oferta.getUrl();
                } catch (Exception e) {
                    log.error("Error al editar la oferta : {}: \t{}", oferta.getIdOferta(), e.getMessage());
                    e.printStackTrace();
                    throw new IntranetException("Error durante el guardado, No se ha podido crear la oferta. Error Interno");
                }
            }
            return oferta;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Da de baja la oferta de bbdd
     *
     * @param idOferta - lista con los ids de oferta
     * @return devuelve el id de la oferta
     * @throws Exception
     */
    @Override
    public Integer bajaOferta(Integer idOferta, Date fechaBaja, String userLoggedIn) throws Exception {
        List<PrOfertas> ofertaList = new ArrayList<>();
        HttpHeaders responseHeaders = new HttpHeaders();
        String uri = "/oferta";
        responseHeaders.setLocation(new URI(uri));
        responseHeaders.add("Borrado de ofertas", "Borrando ofertas");


        log.debug("REST request to ususcribe Oferta with id: {}", idOferta);
        // Itero sobre la lista de ofertas las cuales se hará set su fecha de baja
        if (idOferta != null) {
            // Recuperamos una oferta
            PrOfertas oferta = ofertasRepository.getOne(idOferta);
            if (oferta == null) {
                log.error("[{}] Intentando dar de baja una Oferta con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idOferta, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND);
            }
            log.debug("\n\tId Oferta: {}\n\tFechaBaja: {}", idOferta, oferta.getFechaBaja());

            try {
                log.info("\n{} va a borrar la oferta {}", userLoggedIn, oferta.getUrl());
                ofertasRepository.actualizarFechaBajaOfertaPorIdOferta(idOferta, fechaBaja);
                log.info("\n{} Oferta {} borrada correctamente", userLoggedIn, oferta.getUrl());
                ofertaList.add(oferta);
            } catch (Exception e) {
                log.error("No se ha podido borrar la oferta {}: \n\t{}", oferta.getIdOferta(), e.getMessage());
                logError.error("No se ha podido borrar la oferta {}: \n\t{}", oferta.getIdOferta(), e.getMessage());
                throw new IntranetException("Error durante el guardado, No se ha podido borrar la oferta. Error Interno");
            }

            // Al dar de baja la oferta en BBDD, se elimina también el fichero guardado en la URL de la ruta determinada
            try {
                String rutaOferta = oferta.getUrl();
                FileUtils.forceDelete(FileUtils.getFile(rutaOferta));
                log.info("\n{} ha eliminado la oferta correctamente: {}", userLoggedIn, oferta.getUrl());
            } catch (IOException e) {
                log.error("Excepcion al intentar eliminar la ruta del fichero: {}", e.getMessage());
            }
        }

        //Eliminamos la oferta de la bbdd
        return idOferta;
    }

    /**
     * Edita la oferta en base de datos
     *
     * @param listaOfertas - Lista de PrOfertas a editar
     * @return respuesta
     * @throws Exception
     */
    @Override
    public ResponseEntity<Void> editarOfertas(List<PrOfertas> listaOfertas, String userLoggedIn) throws Exception {
        if (userLoggedIn == null) {
            log.debug(IntranetGlobalDefinitions.OFERTASRESOURCE_ERROR_LOGIN_DEFAULT);
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        /*String ROOTDIRECTORY = "";
        boolean origin = env.getProperty("spring.datasource.url").equals("jdbc:mysql://192.168.10.19:3306/INTRANET_DES?useSSL=false");

        if (env.getActiveProfiles()[0].equals("pre") && origin) {
            ROOTDIRECTORY = "C:";
        }*/

        log.debug("REST request to update Oferta's list: {}", listaOfertas.size());

        for (PrOfertas oferta : listaOfertas) {
            log.debug("Oferta a actualizar: {}", oferta.getIdOferta());
            oferta = validateNOferta(oferta, userLoggedIn);
            oferta = validateNVersion(oferta, userLoggedIn);
            oferta = validateNRevision(oferta, userLoggedIn);
            oferta = validateidResponsableComercial(oferta, userLoggedIn);
            validateSpecialCharactersFilename(oferta, userLoggedIn);
            validateReservedFilenames(oferta, userLoggedIn);
            validateFilenameLength(oferta, userLoggedIn);
            validateFileExtension(oferta, userLoggedIn);

            oferta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            String urlFinal = parseUrl(oferta);
            oferta.setUrl(ROOTDIRECTORY + urlFinal);
            log.debug("Oferta actualizada en URL {} por el usuario {}", urlFinal, userLoggedIn);
            ofertasRepository.save(oferta);
        }
        return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("PrOfertas actualizadas")).build();
    }

    /**
     * Devuelve el path adaptado al entorno de ejecución donde de encuentre la oferta.
     *
     * @param oferta archivo del que hay que extraer la URL
     * @return String con el path absoluto donde se encuentra la oferta.
     */
    @Override
    public String parseUrl(PrOfertas oferta) {
        //String createUrl = oferta.getUrl(); //.replaceAll("[Ñ|ñ|á|é|í|ó|ú|Á|É|Í|Ó|Ú]", "_")
        String projectID = oferta.getProyecto().getIdProyecto().toString();
        String nombreCliente = oferta.getProyecto().getCliente().getNombre();
        String projectDescription = oferta.getProyecto().getNombre();
        String fileName = oferta.getUrl();
        char firstCharRoot = nombreCliente.charAt(0);
        /*if (projectDescription.contains("/")) {
            Integer index = projectDescription.indexOf('/');
            String projectDescriptionCut = projectDescription.substring(0, index);
            return BARRA + OFERTAS + BARRA + firstCharRoot + BARRA + nombreCliente + BARRA + projectID + "-" +
                    projectDescriptionCut + BARRA + "20 Confeccion de la Oferta" + BARRA + "21 Propuesta Tecnica-Oferta" + BARRA + fileName;
        }*/
        // Se obtiene el nombre del documento
        if (!oferta.getUrl().contains(OFERTAS)) {
            return OFERTAS + BARRA + firstCharRoot + BARRA + nombreCliente + BARRA + projectID + "-" +
                    projectDescription + BARRA + "20 Confeccion de la Oferta" + BARRA + "21 Propuesta Tecnica-Oferta" + BARRA + fileName;
        }
        return "";
        /*return "/" + OFERTAS + "/" + firstCharRoot + "/" + nombreCliente + "/" + projectID + "-" +
                projectDescription + "/" + "20 Confeccion de la Oferta" + "/" + "21 Propuesta Tecnica-Oferta" + "/" + fileName;*/
    }

    /**
     * Método que guarda en un directorio una oferta y que devuelve el nombre del fichero guardado
     *
     * @param multipartFile
     * @return
     * @throws IOException
     */
    @Override
    public String subidaNombreFicheroGuardado(MultipartFile multipartFile) throws IOException {
        //El fichero se va a guardar en este directorio
        /*File path = new File("C:\\Users\\palvarez\\Documents\\Intranet\\UploadDownloadFiles\\Archivos\\"+
                multipartFile.getOriginalFilename());*/ // Pruebas en localhost
        File path = new File(ROOTDIRECTORY + urlOfertaNew);   // Pruebas en DEV/PRE
        if (!path.exists()) {
            log.info("\nSe crea un nuevo directorio");
            String nuevo = urlOfertaNew.replaceAll(multipartFile.getOriginalFilename(), "");
            File path2 = new File(nuevo);
            path2.mkdirs();
        }

        path.createNewFile();

        // Se escribe en ese directorio el contenido del fichero enviado.
        FileOutputStream output = new FileOutputStream(path);
        output.write(multipartFile.getBytes());
        output.close();
        return multipartFile.getOriginalFilename();
    }

    /**
     * Se descarga la oferta desde el directorio correspondiente.
     *
     * @param urlFichero
     * @param urlFichero
     * @return
     * @throws IOException
     */
    @Override
    public Resource descargaFicheroGuardadPorNombre(String urlFichero) throws IOException {
        //Path uploadDirectory = Paths.get("C:\\Users\\palvarez\\Documents\\Intranet\\UploadDownloadFiles\\PrOfertas\\C\\CISCO\\15824-prueba eq4\\20 Confeccion de la Oferta\\21 Propuesta Tecnica-Oferta"); -- Pruebas en Local
        String fileName = null;

        if (urlFichero.contains("\\")) {
            fileName = urlFichero.substring(urlFichero.lastIndexOf('\\') + 1);
        } else if (urlFichero.contains("/")) {
            fileName = urlFichero.substring(urlFichero.lastIndexOf('/') + 1);
        }
        //fileName = urlFichero.substring(urlFichero.lastIndexOf(BARRA)+1);

        String urlFicheroSinNombre = urlFichero.replace(fileName, "");
        Path uploadDirectory = Paths.get(ROOTDIRECTORY + urlFicheroSinNombre);

        // Se busca en los ficheros de ese directorio, el que tenga el nombre del fichero correspontiente
        String finalFileName = fileName;
        Files.list(uploadDirectory).forEach(file -> {
            if (finalFileName.contains(file.getFileName().toString())) {
                ficheroEncontrado = file;
                return;
            }
        });

        if (ficheroEncontrado != null) {
            UrlResource prueba = new UrlResource(ficheroEncontrado.toUri());
            return prueba;
        }
        return null;
    }

    /////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////

    @Override
    public PrOfertas validateNVersion(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        try {
            if (oferta.getNumeroVersion() == null) {
                log.error("[{}] El campo numeroVersion no puede ser nulo", userLoggedIn);
                throw new IntranetException(ErroresEnum.N_VERSION_NOT_NULL);
            } else {
                return oferta;
            }
        } catch (IntranetException e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public PrOfertas validateNOferta(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        try {
            if (oferta.getNumeroOferta() == null) {
                log.error("[{}] El campo numeroOferta no puede ser nulo", userLoggedIn);
                throw new IntranetException(ErroresEnum.N_OFERTA_NOT_NULL);
            } else {
                return oferta;
            }
        } catch (IntranetException e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public PrOfertas validateNRevision(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        try {
            if (oferta.getNumeroRevision() == null) {
                log.error("[{}] El campo numeroRevision no puede ser nulo", userLoggedIn);
                throw new IntranetException(ErroresEnum.N_REVISION_NOT_NULL);
            } else {
                return oferta;
            }
        } catch (IntranetException e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public PrOfertas validateidResponsableComercial(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        try {
            if (oferta.getIdResponsableComercial() == null) {
                log.error("[{}] El campo idResponsableComercial no puede ser nulo", userLoggedIn);
                throw new IntranetException(ErroresEnum.ID_RESPONSABLE_COMERCIAL_NOT_NULL);
            } else {
                return oferta;
            }
        } catch (IntranetException e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    private void validateSpecialCharactersFilename(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        final String REGEX = "^[\\w-]+\\.{1}[\\w-]+$";
        String nombre = oferta.getUrl();

        final Pattern PATTERN = Pattern.compile(REGEX);
        final Matcher MATCHER = PATTERN.matcher(nombre);

        if (!MATCHER.find()) {
            log.error("[{}] El nombre del archivo no puede contener caracteres especiales. Lanzando {}",
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(SPECIAL_CHARACTERS);
        }
    }

    private void validateReservedFilenames(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        final String REGEX = "^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*$|^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*\\.+.*$";
        String nombre = oferta.getUrl();

        final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher MATCHER = PATTERN.matcher(nombre);

        if (MATCHER.find()) {
            log.error("[{}] El nombre del archivo no puede tener un nombre reservado. Lanzando {}",
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(RESERVED_NAMES);
        }
    }

    private void validateFilenameLength(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        if (oferta.getUrl() != null && oferta.getUrl().length() > 100) {
            log.error("[{}] El nombre del archivo no puede exceder 100 caracteres. Lanzando {}",
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    private void validateFileExtension(PrOfertas oferta, String userLoggedIn) throws IntranetException {
        final String REGEX = "^.*\\s*\\.+(?:XLSX|DOCX|PDF){1}$";
        String nombre = oferta.getUrl();

        final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher MATCHER = PATTERN.matcher(nombre);

        if (!MATCHER.find()) {
            log.error("[{}] Extensión de archivo inválida. Lanzando {}",
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_FILE_EXTENSION);
        }
    }

}
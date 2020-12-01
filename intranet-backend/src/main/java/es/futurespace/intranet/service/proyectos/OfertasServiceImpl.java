package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.Ofertas;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.definitions.IntranetGlobalDefinitions;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.multipart.MultipartFile;

import javax.inject.Inject;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Clase que implementa los metodos para el control de los ficheros de ofertas del panel de proyecto
 *
 * */
@Service
public class OfertasServiceImpl implements OfertasService {

    private static final Logger log = LogManager.getLogger(OfertasServiceImpl.class);
    private final Logger logError = FsLogManager.getErrorLog();
    private static final String OFERTAS = "Ofertas";
    private static final String BARRA = System.getProperty("file.separator");//Recoge el tipo de slash dependiendo del entono (Unix o Win).

    @Inject
    private OfertasRepository ofertasRepository;

    @Inject
    private GuardarFicheroOfertaService guardarFicheroOfertaService;

    @Inject
    private Environment env;

    /**
     * Metodo para el control de de ofertas al guardar o editar un proyecto desde el panel de proyecto
     * @param proyectoDTO - Bean con los datos de proyecto
     * @param fileMap - Mapa de ficheros
     * @return - Devuelve  una respuesta al Front
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void controlOfertas(PanelProyectoDTO proyectoDTO, Map<String, MultipartFile> fileMap) throws Exception{
        log.info(" {} - saveAllProyecto - controlOfertas - Iniciando Control de Ofertas", RequestMethod.POST);
        List<Ofertas> newOfertas = proyectoDTO.getOfertasNuevas();
        List<Integer> deleteOfertas = proyectoDTO.getOfertasABorrar();
        List<Ofertas> updateOfertas = proyectoDTO.getOfertasEditadas();
        ResponseEntity response = new ResponseEntity(HttpStatus.OK);
        try {
            if (!newOfertas.isEmpty()) {
                response = crearOfertas(newOfertas, proyectoDTO);
                if (response.getStatusCode().equals(HttpStatus.OK)) {
                    guardarFicheroOfertaService.saveOfertaFromProyecto(fileMap);
                }
            }

            if (!deleteOfertas.isEmpty()) {
                response = bajaOfertas(deleteOfertas);
            }

            if (!updateOfertas.isEmpty()) {
                response = editarOfertas(updateOfertas);
            }
            log.info(" {} - saveAllProyecto - controlOfertas - Respuesta Control de Ofertas {}", RequestMethod.POST, response.getStatusCode().value());
            log.info(" {} - saveAllProyecto - controlOfertas - Fin Control de Ofertas", RequestMethod.POST);
        }catch (Exception e){
            logError.error(e.getMessage());
            log.error(e.getMessage());
            throw new IntranetException(ErroresEnum.PROJECT_OFERTA_GENERAL_ERROR);
        }

        if(!response.getStatusCode().equals(HttpStatus.OK)){
            throw new IntranetException(ErroresEnum.PROJECT_OFERTA_GENERAL_ERROR);
        }

    }

    /**
     * Metodo que devuelce los datos de los ficheros de oferta de un proyecto por su id
     * @param id - id del proyecto
     * @return - Lista de ofertas
     */
    @Override
    public List<Ofertas> findByProyecto(Long id, String userLoggedIn) throws IntranetException {
        try{
            if (id == null) {
                throw new IntranetException(ErroresEnum.ID_PROJECT_NULL);
            }
            List<Ofertas> ofertas = ofertasRepository.findByProyecto(id);
            log.debug("Número de ofertas asociadas al proyecto: {}", ofertas.size());
            return ofertas;
        } catch(Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /***
     * Devuelve una lista con los ids de proyectos que contienen ofertas
     */
    public List<Long> getOfertasProyectoIdOnly() {
        List <Long> listaId = ofertasRepository.getOfertasProyectoIdOnly();
        log.debug("Número de proyectos con ofertas: {}", listaId.size());
        return listaId;
    }

    /**
     * Crea la oferta en base de datos
     * @param listaOfertas - Lista de ofertas
     * @param proyectoDTO - Bean de guardado de proyecto
     * @return - Devuelve la lista de Ofertas
     */
    @Override
    public ResponseEntity<Ofertas> crearOfertas(List<Ofertas> listaOfertas, PanelProyectoDTO proyectoDTO) throws Exception {
        HttpHeaders responseHeaders = new HttpHeaders();
        String uri = "/ofertasProyecto";
        responseHeaders.setLocation(new URI(uri));
        responseHeaders.add("Crear_ofertas", "Creando ofertas");

        ResponseEntity<Ofertas> resultado = new ResponseEntity<>(HttpStatus.CHECKPOINT);

        String user = SecurityUtils.getCurrentUserLogin();
        if(user == null){
            log.debug(IntranetGlobalDefinitions.OFERTASRESOURCE_ERROR_LOGIN_DEFAULT);
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        log.debug("REST request to create Oferta's list: {} by {}", listaOfertas.size(), user);
        String rootDirectory = "";
        boolean origin = env.getProperty("spring.datasource.url").equals("jdbc:mysql://192.168.10.19:3306/INTRANET_DES?useSSL=false");

        if (env.getActiveProfiles()[0].equals("pre") && origin) {
            rootDirectory = "C:";
        }

        for (Ofertas oferta : listaOfertas) {
            log.debug("Oferta a crearse: {}", oferta.getNOferta());
            if (oferta.getIdProyecto() == null || oferta.getNOferta() == null || oferta.getNVersion() == null
                    || oferta.getNRevision() == null || oferta.getIdResponsableComercial() == null) {
                log.debug("No se ha podido crear la oferta con ID: {}", oferta.getIdOferta());
                return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(IntranetGlobalDefinitions.OFERTASRESOURCE_ENTITY_NAME, IntranetGlobalDefinitions.OFERTASRESOURCE_ERROR_KEY_REQUIRED_FIELD_MISSING_DEFAULT, IntranetGlobalDefinitions.OFERTASRESOURCE_ERROR_MESSAGE_REQUIRED_FIELD_MISSING_DEFAULT)).body(null);
            }

            oferta.setIdProyecto(proyectoDTO.getProyecto());
            oferta.setNOferta(1);
            oferta.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            oferta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            String urlFinal = parseUrl(oferta,proyectoDTO);
            oferta.setURL(rootDirectory + urlFinal);
//            log.debug("Guardada la URL {} por el usuario {} en la bd", oferta.getURL(), user.getLogin());
            try {
                ofertasRepository.save(oferta);
                resultado = new ResponseEntity<>(oferta, responseHeaders, HttpStatus.OK);
            } catch (DataAccessException e) {
                log.error("No se ha podido encontrar la oferta {}: \t{}", oferta.getIdOferta(), e.getMessage());
                resultado = new ResponseEntity<>(oferta, responseHeaders, HttpStatus.BAD_GATEWAY);
            }
        }
        return resultado;
    }

    /**
     * Da de baja la oferta de bbdd
     * @param listaIdOfertas - lista con los ids de oferta
     * @return devuelve el id de la oferta
     * @throws Exception
     */
    @Override
    public ResponseEntity<Integer> bajaOfertas(List<Integer> listaIdOfertas) throws Exception {
        List<Ofertas> ofertaList = new ArrayList<>();

        HttpHeaders responseHeaders = new HttpHeaders();
        String uri = "/oferta";
        responseHeaders.setLocation(new URI(uri));
        responseHeaders.add("Borrado de ofertas", "Borrando ofertas");

        ResponseEntity<Integer> resultado = new ResponseEntity<>(HttpStatus.CHECKPOINT);

        log.debug("REST request to ususcribe Oferta's list: {}", listaIdOfertas.size());
        // Itero sobre la lista de ofertas las cuales se hará set su fecha de baja
        for (Integer ofertaId : listaIdOfertas) {
            // Recuperamos una oferta
            Ofertas oferta = ofertasRepository.getOne(ofertaId);
            // Asignamos su fecha de baja
            oferta.setFechaBaja(Date.valueOf(LocalDate.now()));

            log.debug("\n\tId Oferta: {}\n\tFechaBaja: {}", ofertaId, oferta.getFechaBaja());

            // Extraemos que usuario le da de baja y se lo asignamos
            String user = SecurityUtils.getCurrentUserLogin();
            if(user == null){
                throw new IntranetException("Error durante el borrado de la oferta, Se ha encontrado un error durante el guardado.No tiene los permisos adecuados." +
                        " Debe ser administrador, director o el responsable comercial del proyecto"); //401
            }
            oferta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            // Estraemos la ruta del sistema de ficheros
            String ruta = oferta.getURL();

            // Desde aqui no vamos a usar la llamada a GuardarFicheroOfertaResource ya que al almacenarlo en la misma maquina
            // se puede borrar aqui directamente
            try {
                Files.delete(Paths.get(ruta));
                log.info("\n{} va a borrar la oferta {}", user, oferta.getURL());
                resultado = new ResponseEntity<>(ofertaId, responseHeaders, HttpStatus.OK);//200
                log.info("\n{} Oferta {} borrada correctamente", user, oferta.getURL());
                ofertaList.add(oferta);
            } catch (IOException e) {
                String msg = "No se ha podido encontrar la oferta " + oferta.getIdOferta() + " : \n\t" + e.getMessage();
                log.error(msg);
                logError.error(msg);
                throw new IntranetException("Error durante el guardado, No se ha podido encontrar la oferta"); //404
            } catch (Exception e) {
                log.error("No se ha podido borrar la oferta {}: \n\t{}", oferta.getIdOferta(), e.getMessage());
                logError.error("No se ha podido borrar la oferta {}: \n\t{}", oferta.getIdOferta(), e.getMessage());
                throw new IntranetException("Error durante el guardado, No se ha podido borrar la oferta. Error Interno");
            }
        }

        //Eliminamos la oferta de la bbdd
        ofertasRepository.deleteAll(ofertaList);

        return resultado;
    }

    /**
     * Edita la oferta en base de datos
     * @param listaOfertas - Lista de Ofertas a editar
     * @return respuesta
     * @throws Exception
     */
    @Override
    public ResponseEntity<Void> editarOfertas(List<Ofertas> listaOfertas) throws Exception {
        String user = SecurityUtils.getCurrentUserLogin();
        if(user == null){
            log.debug(IntranetGlobalDefinitions.OFERTASRESOURCE_ERROR_LOGIN_DEFAULT);
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String rootDirectory = "";
        boolean origin = env.getProperty("spring.datasource.url").equals("jdbc:mysql://192.168.10.19:3306/INTRANET_DES?useSSL=false");

        if (env.getActiveProfiles()[0].equals("pre") && origin) {
            rootDirectory = "C:";
        }

        log.debug("REST request to update Oferta's list: {}", listaOfertas.size());

        for (Ofertas oferta : listaOfertas) {
            log.debug("Oferta a actualizar: {}", oferta.getIdOferta());
            if (oferta.getIdProyecto() == null || oferta.getNOferta() == null || oferta.getNVersion() == null
                    || oferta.getNRevision() == null || oferta.getIdResponsableComercial() == null) {

                log.debug("No se ha podido actualizar la oferta con ID: {}", oferta.getIdOferta());
                throw new IntranetException("Error durante la edicion de la oferta, Faltan datos obligatorios de la oferta");//401
            }

            oferta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            String urlFinal = parseUrl(oferta, null);
            oferta.setURL(rootDirectory + urlFinal);
            log.debug("Oferta actualizada en URL {} por el usuario {}", urlFinal, user);
            ofertasRepository.save(oferta);
        }
        return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("Ofertas actualizadas")).build();
    }

    /**
     * Devuelve el path adaptado al entorno de ejecución donde de encuentre la oferta.
     * @param oferta archivo del que hay que extraer la URL
     * @return String con el path absoluto donde se encuentra la oferta.
     */
    @Override
    public String parseUrl(Ofertas oferta, PanelProyectoDTO proyectoDTO) {
        String createUrl = oferta.getURL(); //.replaceAll("[Ñ|ñ|á|é|í|ó|ú|Á|É|Í|Ó|Ú]", "_")
        String[] pathsURL = createUrl.split("@@@");
        if (null!=proyectoDTO){
            pathsURL[0]= proyectoDTO.getProyecto().getId().toString();
        }
        String projectID = pathsURL[0];
        String nombreCliente = pathsURL[1];
        String projectDescription = pathsURL[2];
        String fileName = pathsURL[3];
        Character firstCharRoot = nombreCliente.charAt(0);
        if(projectDescription.contains("/")){
            Integer index = projectDescription.indexOf('/');
            String projectDescriptionCut = projectDescription.substring(0, index);
            return BARRA + OFERTAS + BARRA + firstCharRoot + BARRA + nombreCliente + BARRA + projectID + "-" +
                    projectDescriptionCut + BARRA + "20 Confección de la Oferta" + BARRA + "21 Propuesta Técnica-Oferta" + BARRA + fileName;
        }
        return BARRA + OFERTAS + BARRA + firstCharRoot + BARRA + nombreCliente + BARRA + projectID + "-" +
                projectDescription + BARRA + "20 Confección de la Oferta" + BARRA + "21 Propuesta Técnica-Oferta" + BARRA + fileName;
    }





}

package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static es.futurespace.intranet.utils.constants.Constants.*;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;

@Service
@Log4j2
public class PedidosProyectoServiceImpl implements PedidosProyectoService {

    private static final String LOG_ERROR_RESPONSE = LogConstants.LOG_ERROR_RESPONSE;
    private Path ficheroEncontrado;

    //Recoge el tipo de slash dependiendo del entono (Unix o Win).
    private static final String BARRA = System.getProperty(Constants.BARRA);
    private static final String PEDIDOS = OFERTAS;
    @Value("${project.files.folder}")
    private String rootDirectory;
    private String urlPedidoNew;

    private final ClienteRepository clienteRepository;

    private final PedidoRepository pedidoRepository;

    private final ProyectoRepository proyectoRepository;

    @Autowired
    public PedidosProyectoServiceImpl(ClienteRepository clienteRepository, PedidoRepository pedidoRepository, ProyectoRepository proyectoRepository) {
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Crea el pedido en base de datos
     *
     * @param pedido - Lista de pedidos
     * @return el pedido creado
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrPedidos createPedido(PedidoDTO pedido, MultipartFile file, String userLoggedIn) throws IntranetException {
        PrPedidos nuevoPedido = new PrPedidos();

        log.debug(LogConstants.LOG_PEDIDO, userLoggedIn);

        nuevoPedido.setIdProyecto(pedido.getIdProyecto());

        Path path = parseUrl(nuevoPedido, file.getOriginalFilename());
        nuevoPedido.setUri(path.toString());

        validateSpecialCharactersFilename(nuevoPedido.getUri(), userLoggedIn);
        validateReservedFilenames(nuevoPedido.getUri(), userLoggedIn);
        validateFilenameLength(nuevoPedido.getUri(), userLoggedIn);
        validateFileExtension(nuevoPedido.getUri(), userLoggedIn);

        try {
            nuevoPedido.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            PrPedidos pedidoGuardado = pedidoRepository.save(nuevoPedido);

            this.guardadoFicheroPedido(path,file,userLoggedIn);

            return pedidoGuardado;
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    private PrPedidos guardarNuevoPedido(PrPedidos pedido) throws IntranetException {
        PrPedidos nuevoPedido;
        try {
            nuevoPedido = new PrPedidos();
            nuevoPedido.setIdProyecto(pedido.getIdProyecto());
            nuevoPedido.setUri(pedido.getUri());
            nuevoPedido.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            nuevoPedido.setFechaAlta(new Date(System.currentTimeMillis()));

            nuevoPedido = pedidoRepository.save(nuevoPedido);
        } catch (DataAccessException e) {
            log.error(LogConstants.LOG_NOPEDIDO, pedido.getId(), e.getMessage());
            throw new IntranetException(LogConstants.LOG_NOPEDIDO);
        }
        return nuevoPedido;
    }

    /**
     * Método que guarda en un directorio un pedido y que devuelve el nombre del fichero guardado
     *
     * @param multipartFile
     * @return
     * @throws IOException
     */
    @Override
    public String subidaNombreFicheroGuardado(MultipartFile multipartFile) throws IOException {
        //El fichero se va a guardar en este directorio
        Path path = Paths.get(rootDirectory, urlPedidoNew);

        if (!Files.exists(path)) {
            log.info(LogConstants.LOG_DIRECTORIO);
            String nuevo = urlPedidoNew.replaceAll(multipartFile.getOriginalFilename(), "");
            Path fileDirectory = Paths.get(rootDirectory, nuevo);

            log.info("PATH: {}", path);
            log.info("PATH2: {}", fileDirectory);

            Files.createDirectories(fileDirectory);
            Files.createFile(path);

        }

        // Se escribe en ese directorio el contenido del fichero enviado.
        try(FileOutputStream output = new FileOutputStream(path.toFile())){
            output.write(multipartFile.getBytes());
        }
        return multipartFile.getOriginalFilename();
    }

    /**
     * Se descarga el pedido desde el directorio correspondiente.
     *
     * @param idPedido id del pedido
     * @param userLoggedIn usuario que se descarga el pedido
     * @return Resource con el fichero
     */
    @Override
    public Resource descargaFicheroPedido(Integer idPedido,  String userLoggedIn) throws IntranetException{
        Optional<PrPedidos> pedido = pedidoRepository.findById(idPedido);

        if(!pedido.isPresent()){
            throw new IntranetException(ORDER_NOT_FOUND);
        }

        try{
            Path uploadDirectory = Paths.get(rootDirectory, pedido.get().getUri());

            if (Files.exists(uploadDirectory)) {
                return new UrlResource(uploadDirectory.toUri());
            }else{
                throw new IntranetException(FILE_NOT_FOUND);
            }
        }catch (Exception e){

            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(FILE_READ_ERROR);
        }
    }


    /**
     * Crea múltiples pedidos en base de datos
     *
     * @param pedidosList
     * @param userLoggedIn
     * @return List<Pedidos>
     * @throws Exception
     */
    public List<PrPedidos> createPedidos(List<PrPedidos> pedidosList, String userLoggedIn) throws IntranetException {
        try {
            List<PrPedidos> nuevosPedidos = new ArrayList<>();
            for (PrPedidos pedido : pedidosList) {
                log.debug(LogConstants.LOG_ORDER, userLoggedIn);
                if (pedido != null) {

                    validateSpecialCharactersFilename(pedido.getUri(), userLoggedIn);
                    validateReservedFilenames(pedido.getUri(), userLoggedIn);
                    validateFilenameLength(pedido.getUri(), userLoggedIn);
                    validateFileExtension(pedido.getUri(), userLoggedIn);

                    if (pedido.getProyecto() != null) {
                        //Añado el objeto Cliente al pedido para cuando se actualiza una oferta
                        Optional<ClClientes> clienteOptional = Optional.ofNullable(clienteRepository.findByIdCliente(pedido.getProyecto().getIdCliente()));
                        if (clienteOptional.isPresent()) {
                            ClClientes cliente = clienteOptional.get();
                            PrProyectos proyecto = pedido.getProyecto();
                            proyecto.setCliente(cliente);
                            pedido.setProyecto(proyecto);
                        }

                    } else {
                        //Añado el objeto proyecto al pedido para cuando se actualiza un pedido
                        Optional<PrProyectos> proyectoOptional = Optional.ofNullable(proyectoRepository.findProyectoById(pedido.getIdProyecto()));
                        if (proyectoOptional.isPresent()) {
                            PrProyectos proyecto = proyectoOptional.get();
                            pedido.setProyecto(proyecto);
                        }
                    }

                    String urlPedido = parseUrl(pedido);
                    if (!urlPedido.equals("")) {
                        pedido.setUri(urlPedido);
                    }

                    nuevosPedidos.add(guardarNuevoPedido(pedido));
                }
            }
            return nuevosPedidos;
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para actualizar los pedidos relativos a un proyecto
     *
     * @param pedido       lista de pedidos a actualizar
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción relativa a los errores que puede dar
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePedido(PedidoDTO pedido, MultipartFile file, String userLoggedIn) throws IntranetException {
        log.info(LogConstants.LOG_PEDIDO3, userLoggedIn);
        PrPedidos pedido2Update = pedidoRepository.getOne(pedido.getIdPedido());

        Path path = null;
        if(file != null){
            path = parseUrl(pedido2Update,file.getOriginalFilename());
            pedido2Update.setUri(path.toString());
        }

        validateSpecialCharactersFilename(pedido2Update.getUri(), userLoggedIn);
        validateReservedFilenames(pedido2Update.getUri(), userLoggedIn);
        validateFilenameLength(pedido2Update.getUri(), userLoggedIn);
        validateFileExtension(pedido2Update.getUri(), userLoggedIn);

        try {

            pedidoRepository.editOrder(pedido2Update.getId(), pedido2Update.getUri());

            if (file != null){
                this.guardadoFicheroPedido(path,file,userLoggedIn);
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para activar un pedido
     *
     * @param idPedido     identificador del pedido a activar
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción relativa a errores
     */
    @Override
    public void activarPedido(int idPedido, String userLoggedIn) throws IntranetException {
        log.info(LogConstants.LOG_PEDIDO9, userLoggedIn, idPedido);
        try {
            pedidoRepository.activeOrder(idPedido, null,null);
        } catch (NullPointerException e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_GENERAL_ERROR);
        }
    }
    /**
     * Método para eliminar un pedido
     *
     * @param idPedido     identificador del pedido a eliminar
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción relativa a errores
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePedido(Integer idPedido, String userLoggedIn) throws IntranetException {
        log.info(LogConstants.LOG_PEDIDO6, userLoggedIn, idPedido);

        Optional<PrPedidos> pedidosOptional = pedidoRepository.findById(idPedido);

        if (!pedidosOptional.isPresent()){
            throw new IntranetException(ORDER_NOT_FOUND);
        }

        PrPedidos pedidos = pedidosOptional.get();

        try {
            pedidoRepository.deleteOrder(idPedido, new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());
        } catch (NullPointerException e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_GENERAL_ERROR);
        }

        // Al dar de baja el pedido en BBDD, se elimina también el fichero guardado en la URL de la ruta determinada
        try {
            Path file2delete = Paths.get(rootDirectory, pedidos.getUri());
            Files.deleteIfExists(file2delete);

            log.info(LogConstants.LOG_BORRAR_PEDIDO5, userLoggedIn, pedidos.getUri());

        } catch (Exception e) {
            log.error(LogConstants.LOG_BORRAR_PEDIDO6, e.getMessage());
        }


    }

    /**
     * Método para eliminar múltiples pedidos
     *
     * @param idPedidosList
     * @param userLoggedIn
     * @throws Exception
     */
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public void deletePedidos(List<Integer> idPedidosList, String userLoggedIn) throws IntranetException {
        for (Integer idPedido : idPedidosList) {
            log.info(LogConstants.LOG_PEDIDO6, userLoggedIn, idPedido);
            try {
                pedidoRepository.deleteById(idPedido);
            } catch (NullPointerException e) {
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_GENERAL_ERROR);
            }
        }
    }

    /**
     * Método que devuelve el pedido para un proyecto
     *
     * @param id - id del proyecto
     * @return - Devuelve un bean PedidoDTO
     */
    @Override
    public PrPedidos getPedido(Integer id, String userLoggedIn) {
        try {
            log.info(LogConstants.LOG_PEDIDO7, userLoggedIn);
            PrPedidos prPedidos = pedidoRepository.getOne(id);
            return prPedidos;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Devuelve todos los pedidos de un proyecto
     *
     * @param idProyecto   - id del proyecto
     * @param userLoggedIn usuario logeado
     * @return Lista de PedidoDTO
     */
    @Override
    public List<PrPedidos> getAllPedidos(Integer idProyecto, String userLoggedIn) {
        try {
            log.info(LogConstants.LOG_PEDIDO8, userLoggedIn);
            return pedidoRepository.findActiveByIdPro(idProyecto);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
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
     * Devuelve el path adaptado al entorno de ejecución donde de encuentre el pedido.
     *
     * @param pedido archivo del que hay que extraer la URL
     * @return String con el path absoluto donde se encuentra la pedido.
     */
    @Override
    public String parseUrl(PrPedidos pedido) {
        String projectID = pedido.getProyecto().getIdProyecto().toString();
        String nombreCliente = pedido.getProyecto().getCliente().getNombre();
        String projectDescription = pedido.getProyecto().getNombre();
        String fileName = pedido.getUri();
        Character firstCharRoot = nombreCliente.charAt(0);
        if (projectDescription.contains("/")) {
            Integer index = projectDescription.indexOf('/');
            String projectDescriptionCut = projectDescription.substring(0, index);
            return PEDIDOS + BARRA + firstCharRoot + BARRA + nombreCliente + BARRA + projectID + "-" +
                    projectDescriptionCut + BARRA + Constants.BARRA1 + BARRA + Constants.BARRA3 + BARRA + fileName;
        }
        // Se obtiene el nombre del documento
        if (!pedido.getUri().contains(PEDIDOS)) {
            return PEDIDOS + BARRA + firstCharRoot + BARRA + nombreCliente + BARRA + projectID + "-" +
                    projectDescription + BARRA + Constants.BARRA1 + BARRA + Constants.BARRA3 + BARRA + fileName;
        }

        return "";
    }

    /**
     * Devuelve el path adaptado al entorno de ejecución donde se encuentre el pedido.
     *
     * @param pedido objeto que contiene los datos para generar el path
     * @param filename nombre del fichero
     * @return Path donde está la oferta o donde se debe guardar
     */

    private Path parseUrl(PrPedidos pedido, String filename) {
        PrProyectos proyecto = proyectoRepository.getProyectoById(pedido.getIdProyecto());

        // Se obtiene el nombre del documento

        return Paths.get(OFERTAS, proyecto.getCliente().getNombre().substring(0,1), proyecto.getCliente().getNombre(), proyecto.getIdProyecto() + "-" + proyecto.getNombre(),
                Constants.BARRA1, Constants.BARRA3, filename);

    }

    /**
     * Método que guarda en un directorio una oferta y que devuelve el nombre del fichero guardado
     *
     * @param newFilePath path en el que se guarda el fichero
     * @param multipartFile fichero a guardar
     */

    private void guardadoFicheroPedido(Path newFilePath, MultipartFile multipartFile, String userLoggedIn){
        //El fichero se va a guardar en este directorio
        try{
            Path path = Paths.get(rootDirectory,newFilePath.toString());
            Files.createDirectories(path.getParent());
            Files.createFile(path);

            escribirSobreFichero(path,multipartFile,userLoggedIn);

        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    /**
     * Método para sobreescribir un fichero existente
     * @param path ruta del fichero
     * @param multipartFile fichero con el nuevo contenido que se va a aguardar
     * @param userLoggedIn usuario que está haciendo la operación
     */
    private void escribirSobreFichero(Path path, MultipartFile multipartFile, String userLoggedIn){
        try(FileOutputStream output = new FileOutputStream(path.toFile())){
            output.write(multipartFile.getBytes());
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    /////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////

    private void validateSpecialCharactersFilename(String nombre, String userLoggedIn) throws IntranetException {
        final String REGEX = "^[\\w-]+\\.{1}[\\w-]+$";
        String fileName = nombre;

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

    private void validateReservedFilenames(String nombre, String userLoggedIn) throws IntranetException {
        final String REGEX = "^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*$|^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*\\.+.*$";
        String fileName = nombre;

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

    private void validateFilenameLength(String nombre, String userLoggedIn) throws IntranetException {
        String fileName = nombre;

        if (nombre.contains("\\")) {
            fileName = nombre.substring(nombre.lastIndexOf('\\') + 1);
        } else if (nombre.contains("/")) {
            fileName = nombre.substring(nombre.lastIndexOf('/') + 1);
        }

        if (fileName != null && fileName.length() > 100) {
            log.error(LogConstants.LOG_CARACTER2,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    private void validateFileExtension(String nombre, String userLoggedIn) throws IntranetException {
        final String REGEX = "^.*\\s*\\.+(?:XLSX|DOCX|PDF){1}$";
        String fileName = nombre;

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
}

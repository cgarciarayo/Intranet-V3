package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.proyectos.ProyectosFilesUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

    @Value("${project.files.folder}")
    private String rootDirectory;

    private final PedidoRepository pedidoRepository;

    private final ProyectoRepository proyectoRepository;

    public PedidosProyectoServiceImpl(PedidoRepository pedidoRepository, ProyectoRepository proyectoRepository) {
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
        try {
            /***
             * MODIFICACIÓN:
             * Se corrigió la inicialización del campo proyecto en createPedido, asegurando que se obtenga correctamente antes de crear la entidad PrPedidos,
             * cumpliendo con la restricción @NotNull de PrPedidos y facilitando la persistencia sin errores.
             */
            PrProyectos proyecto = proyectoRepository.findById(pedido.getIdProyecto())
                    .orElseThrow(() -> new IntranetException(NOT_PROJECTS_FOUNDS));


            PrPedidos nuevoPedido = new PrPedidos();

            log.debug(LogConstants.LOG_PEDIDO, userLoggedIn);

            nuevoPedido.setIdProyecto(pedido.getIdProyecto());

            // Obtener la ruta relativa y absoluta  donde se almacenará el archivo
            Path path = parseUrl(nuevoPedido, file.getOriginalFilename());
            log.info("-------------> PATH PEDIDO: ", path.toString());
            Path pathAbsoluto = Paths.get(rootDirectory,path.toString());
            log.info("-------------> PATH ABSOLUTO PEDIDO: ", pathAbsoluto.toString());

            // Obtener la ruta relativa donde se almacenará el archivo
            ProyectosFilesUtils.checkIfFileExists(pathAbsoluto);
            nuevoPedido.setUri(path.toString());

            validateSpecialCharactersFilename(nuevoPedido.getUri(), userLoggedIn);
            validateReservedFilenames(nuevoPedido.getUri(), userLoggedIn);
            validateFilenameLength(nuevoPedido.getUri(), userLoggedIn);
            validateFileExtension(nuevoPedido.getUri(), userLoggedIn);

            nuevoPedido.setProyecto(proyecto);
            nuevoPedido.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            //nuevoPedido.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

            // Guardar el nuevo pedido en la base de datos
            PrPedidos pedidoGuardado = pedidoRepository.save(nuevoPedido);
           // Guardar el archivo físico en el sistema de archivos
            ProyectosFilesUtils.guardadoFichero(pathAbsoluto,file,userLoggedIn);

            return pedidoGuardado;
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Se descarga el pedido desde el directorio correspondiente.
     *
     * @param idPedido id del pedido
     * @param userLoggedIn usuario que se descarga el pedido
     * @return Resource con el fichero
     * @exception IntranetException si ocurre algun error
     */
    @Override
    public Resource descargaFicheroPedido(Integer idPedido,  String userLoggedIn) throws IntranetException{
        Optional<PrPedidos> pedido = pedidoRepository.findById(idPedido);

        if(pedido.isEmpty()){
            throw new IntranetException(ORDER_NOT_FOUND);
        }

        try{
            log.info("-------------> URL PARA DESCARGAR EL PEDIDO: " + pedido.get().getUri());
            Path uploadDirectory = Paths.get(rootDirectory, pedido.get().getUri());
            log.info("Buscando fichero -------------> URL RESOURCE PEDIDO: " + uploadDirectory);

            if (Files.exists(uploadDirectory)) {
                log.info("Fichero de pedido encontrado");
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
     * Método para actualizar los pedidos relativos a un proyecto
     *
     * @param pedido       lista de pedidos a actualizar
     * @param userLoggedIn usuario logeado
     * @throws IntranetException excepción relativa a los errores que puede dar
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePedido(PedidoDTO pedido, MultipartFile file, String userLoggedIn) throws IntranetException {
        log.info(LogConstants.LOG_PEDIDO3, userLoggedIn, pedido.getIdPedido());

        //EXPLICACION DE LA SOLUCION DEL BUG:
        //APUNTE: Se entiende que el usuario va a adjuntar siempre documentos PDF, por lo que no se tiene en cuenta la extensión.
        /*******************************************************************************
         * En actualizar el documento de pedido se ha realizado esta modificacion del  *
         * "if" de la línea 159. En el caso concreto de añadir un documento de pedido  *
         * tras haber intentado añadir uno ya existente (salta el error de que ya      *
         * existe correctamente), el programa pasa de crear pedido a editar pedido,    *
         * y saltaba un error genérico al intentar guardar el nuevo documento. Para    *
         * solventarlo se ha utilizado este bucle "if" con la comprobación de si       *
         * "pedido" viene con "idPedido" o solo con "idProyecto". El caso a tratar     *
         * solo trae "idProyecto", por lo que para obtener "idPedido" se consiguen     *
         * todos los pedidos del proyecto (línea 168), y mediante "split" se           *
         * consigue el nombre del fichero que hay guardado en BBDD, se recorren        *
         * dichos ficheros comprobando con "equalsIgnoreCase" si el fichero nuevo      *
         * es igual al de la BBDD (SE TIENE EN CUENTA QUE VAN A TENER EL MISMO         *
         * NOMBRE) y una vez encontrado, se consigue el "idPedido" para "pedido".      *
         * El usuario por tanto recibe el aviso de que el documento ya existe, y si    *
         * trata de subir de nuevo el mismo, se entenderá como una edición de este.    *
         *******************************************************************************/

        if (pedido.getIdPedido() == null)
        {
            Integer idPedido = 0;
            String[] partes1;
            String partes2;
            String[] partesFile;
            String url;
            List<PrPedidos> pedidos = getAllPedidos(pedido.getIdProyecto(), userLoggedIn);

            for (PrPedidos p : pedidos)
            {
                url = p.getUri();
                partes1 = url.split("\\\\");
                partes2 = partes1[6];
                String[] l = partes2.split("\\.");
                partesFile = file.getOriginalFilename().split("\\.");

                if(partesFile[0].equalsIgnoreCase(l[0]) == true)
                {
                    idPedido = p.getId();
                }
            }
            pedido.setIdPedido(idPedido);
        }

        Optional<PrPedidos> pedidosOptional = pedidoRepository.findById(pedido.getIdPedido());

        if (pedidosOptional.isEmpty()){
            throw new IntranetException(ORDER_NOT_FOUND);
        }

        PrPedidos pedido2Update = pedidosOptional.get();

        Path path = null;
        Path oldPath = Paths.get(pedido2Update.getUri());
        Path pathAbsoluto = null;
        if(file != null){
            path = parseUrl(pedido2Update,file.getOriginalFilename());
            pathAbsoluto = Paths.get(rootDirectory,path.toString());
            if (!path.getFileName().toString().equals(oldPath.getFileName().toString())){
                ProyectosFilesUtils.checkIfFileExists(pathAbsoluto);
            }
            pedido2Update.setUri(path.toString());
            pedido2Update.setFechaModi(new Date());
            pedido2Update.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
        }

        validateSpecialCharactersFilename(pedido2Update.getUri(), userLoggedIn);
        validateReservedFilenames(pedido2Update.getUri(), userLoggedIn);
        validateFilenameLength(pedido2Update.getUri(), userLoggedIn);
        validateFileExtension(pedido2Update.getUri(), userLoggedIn);

        try {

            //pedidoRepository.editOrder(pedido2Update.getId(), pedido2Update.getUri(), SecurityUtils.getCurrentUserUidCia());

            if (file != null){
                ProyectosFilesUtils.guardadoFichero(pathAbsoluto,file,userLoggedIn);
                if (!path.getFileName().toString().equals(oldPath.getFileName().toString())){
                    //Se eliminar el fichero antiguo en caso de que se haya generado un fichero nuevo
                    ProyectosFilesUtils.deleteFichero(Paths.get(rootDirectory,oldPath.toString()),userLoggedIn);
                }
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
     * @throws IntranetException excepción relativa a errores
     */
    @Override
    public void activarPedido(int idPedido, String userLoggedIn) throws IntranetException {
        log.info(LogConstants.LOG_PEDIDO9, userLoggedIn, idPedido);
        try {
            pedidoRepository.activeOrder(idPedido, null,null);
        } catch (NullPointerException e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.PROJEC_PEDIDO_SAVE_GENERAL_ERROR);
        }
    }
    /**
     * Método para eliminar un pedido
     *
     * @param idPedido     identificador del pedido a eliminar
     * @param userLoggedIn usuario logeado
     * @throws IntranetException excepción relativa a errores
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bajaPedido(Integer idPedido, String userLoggedIn) throws IntranetException {
        log.info(LogConstants.LOG_PEDIDO6, userLoggedIn, idPedido);

        Optional<PrPedidos> pedidosOptional = pedidoRepository.findById(idPedido);

        if (pedidosOptional.isEmpty()){
            throw new IntranetException(ORDER_NOT_FOUND);
        }

        try {
            pedidoRepository.bajaOrder(idPedido/*, new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia()*/);



            /***********************************************************************************************
             * Modificación: ya no se requiere que el archivo del documento antiguo que se ha borrado de   *
             * la BBDD, permanezca guardado en el sistema de archivos, por lo que se consigue el path      *
             * y se elimina con "deleteFichero"                                                            *
             ***********************************************************************************************/

            PrPedidos pedido = pedidosOptional.get();
            Path oldPath = Paths.get(pedido.getUri());
            ProyectosFilesUtils.deleteFichero(Paths.get(rootDirectory,oldPath.toString()),userLoggedIn);



        } catch (NullPointerException e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_GENERAL_ERROR);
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
            log.info(LogConstants.LOG_PEDIDO7, userLoggedIn,id);
            PrPedidos prPedidos = pedidoRepository.getById(id);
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
            log.info(LogConstants.LOG_PEDIDO8, userLoggedIn,idProyecto);
            return pedidoRepository.findActiveByIdPro(idProyecto);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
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


    /////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////

    private void validateSpecialCharactersFilename(String nombre, String userLoggedIn) throws IntranetException {
        final String REGEX = "^[\\w- ]+\\.{1}[\\w-]+$";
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
        final String REGEX = ".*\\.[^.]+$";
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

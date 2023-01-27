package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.GenericServiceImpl;
import es.futurespace.intranet.utils.PathCreator;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import javax.persistence.EntityManager;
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

import static es.futurespace.intranet.utils.enums.ErroresEnum.*;


@Service
public class PedidosProyectoServiceImpl extends GenericServiceImpl<PrPedidos, PedidoRepository> implements PedidosProyectoService {


    private static final Logger log = FsLogManager.getLogger(PedidosProyectoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = LogConstants.LOG_ERROR_RESPONSE;
    private static final String ERROR_LOG_RESPONSE = LogConstants.ERROR_LOG;
    private Path ficheroEncontrado;

    //Recoge el tipo de slash dependiendo del entono (Unix o Win).
    private static final String BARRA = System.getProperty(Constants.BARRA);
    private static final String PEDIDOS = Constants.OFERTAS;
    private static final String rootDirectory = (BARRA.equals("\\")) ? "C:\\" : "/";
    private static String urlPedidoNew;

    private final EntityManager entityManager;

    private final ClienteRepository clienteRepository;

    private final PedidoRepository pedidoRepository;

    private final ProyectoRepository proyectoRepository;

    @Autowired
    public PedidosProyectoServiceImpl(EntityManager entityManager, ClienteRepository clienteRepository, PedidoRepository pedidoRepository, ProyectoRepository proyectoRepository) {

        super(pedidoRepository, entityManager);
        this.entityManager = entityManager;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Método que realiza el control de pedidos de un proyecto para guardar, modificar y/o eliminar
     *
     * @param pedidosNuevos      lista de nuevos pedidos asociados a un proyecto
     * @param pedidosModificados lista de pedidos modificados asociados a un proyecto
     * @param pedidosEliminados  lista de pedidos a eliminar asociados a un proyecto
     * @param idProyecto         identificador del proyecto cuyos pedidos se van a guardar, modificar y/o eliminar
     * @throws Exception excepción si ha habido algún problema en el proceso
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void controlPedidos(List<PedidoDTO> pedidosNuevos, List<PedidoDTO> pedidosModificados,
                               List<Integer> pedidosEliminados, Integer idProyecto) throws Exception {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_PEDIDOS, userLoggedIn);
            if (!pedidosNuevos.isEmpty()) {
                savePedido(pedidosNuevos, idProyecto, userLoggedIn);
            }
            if (!pedidosEliminados.isEmpty()) {
                deleteAllPedidos(pedidosEliminados, userLoggedIn);
            }
//            if(!pedidosModificados.isEmpty()){
//                updatePedido(pedidosModificados, userLoggedIn);
//            }
            log.info(LogConstants.LOG_PEDIDOS2, userLoggedIn);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método para guardar los pedidos correspondientes a un proyecto
     *
     * @param pedidosNuevos lista de nuevos pedidos
     * @param idProyecto    identificador del proyecto al cual pertenecen los pedidos
     * @param userLoggedIn  usuario logeado
     * @throws Exception excepción al producirse algún error
     */
    @Override
    public void savePedido(List<PedidoDTO> pedidosNuevos, Integer idProyecto, String userLoggedIn) throws Exception {
        try {
            final EmEmpleados empleadoLogado;
            empleadoLogado = validarUsuario();

            log.info(LogConstants.LOG_PEDIDO, userLoggedIn);
            InputStream input;

            for (PedidoDTO pedido : pedidosNuevos) {

                MultipartFile multipartFile = pedido.getFile();
                String fileName = multipartFile.getOriginalFilename();
                log.debug(LogConstants.LOG_PEDIDO2, userLoggedIn, fileName);
                validateSpecialCharactersFilename(fileName, userLoggedIn);
                validateReservedFilenames(fileName, userLoggedIn);
                validateFilenameLength(fileName, userLoggedIn);
                validateFileExtension(fileName, userLoggedIn);

                if (empleadoLogado != null) {
                    //if (tieneAutorizacionParaSubirPedido(empleadoLogado, idProyecto)) {

                    PrPedidos prPedidosAGuardar = new PrPedidos();

                    //Obteción de los datos del proyecto
                    PrProyectos proyecto = proyectoRepository.findByIdProAndIsActive(idProyecto);

                    //Si el poryecto no está activo o no está en estado pedido, se abortará el guradado
                    EmEmpleados empleado = SecurityUtils.getCurrentUser();
                    PrProyectos proyectoFinalizadoSinEstadoFinalizado =
                            ((JpaRepository<PrProyectos, Integer>) proyectoRepository).findById(idProyecto).orElse(null);

                    // si el proyecto no esta activo pero es admin si tiene que poder guardar la pedido
                    if (proyecto == null && (empleado.getRoles().contains(new CtRoles(AuthoritiesConstants.ADMIN)))) {
                        proyecto = ((JpaRepository<PrProyectos, Integer>) proyectoRepository).findById(idProyecto).orElse(null);
                    }

                    //Si el proyecto no está activo pero su estado no se ha actualizado a FINALIZADO,
                    // si no que sigue en PEDIDO, se permite el guardado
                    else if (proyectoFinalizadoSinEstadoFinalizado != null) {
                        //proyectoFinalizadoSinEstadoFinalizado.getEstadoproyecto().getidEstadoProyecto()== 6 ){
                        proyecto =
                                ((JpaRepository<PrProyectos, Integer>) proyectoRepository).findById(idProyecto).orElse(null);
                    } else {
                        //Si el proyecto no está activo o no está en estado pedido, se abortará el guradado
                        //if ((proyecto == null || proyecto.getEstadoproyecto().getidEstadoProyecto() != 6L)) {
                        //    throw new IntranetInvalidParamException("El Estado del proyecto No admite Pedidos");
                        //}
                    }

                    //String nombreCliente = proyecto.getCliente().getNombre();
                    String nombreCliente = null;
                    prPedidosAGuardar.setProyecto(proyecto);
                    prPedidosAGuardar.setFechaAlta(new Date(System.currentTimeMillis()));
                    prPedidosAGuardar.setIdCiaUsuarioAlta(empleadoLogado.getIdCiaEmpleado());
                    prPedidosAGuardar.setUri(fileName);

                    //Guardado del documento del pedido
                    input = multipartFile.getInputStream();
                    String filePath = PathCreator.guardarFichero(prPedidosAGuardar, nombreCliente, getBytes(input));
                    input.close();
                    log.info(LogConstants.LOG_FICHERO);
                    prPedidosAGuardar.setUri(Paths.get(filePath).toString());
                    saveAndFlush(prPedidosAGuardar);
                } else {
                    controlErrores(userLoggedIn, idProyecto);
                    //}
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Crea el pedido en base de datos
     *
     * @param pedido - Lista de pedidos
     * @return el pedido creado
     */
    @Override
    public PrPedidos createPedido(PrPedidos pedido, String userLoggedIn) throws Exception {
        try {

            PrPedidos nuevoPedido = null;
            log.debug(LogConstants.LOG_ORDER, userLoggedIn);
            if (pedido != null) {

                validateSpecialCharactersFilename(pedido.getUri(), userLoggedIn);
                validateReservedFilenames(pedido.getUri(), userLoggedIn);
                validateFilenameLength(pedido.getUri(), userLoggedIn);
                validateFileExtension(pedido.getUri(), userLoggedIn);

                if (pedido.getProyecto() != null) {

                    //Añado el objeto Cliente al pedido para cuando se actualiza una oferta
                    ClClientes cliente = clienteRepository.findByIdCliente(pedido.getProyecto().getIdCliente());
                    PrProyectos proyecto = pedido.getProyecto();
                    proyecto.setCliente(cliente);
                    pedido.setProyecto(proyecto);
                } else {
                    //Añado el objeto proyecto al pedido para cuando se actualiza un pedido
                    PrProyectos proyecto = proyectoRepository.findProyectoById(pedido.getIdProyecto());
                    pedido.setProyecto(proyecto);
                }

                // Se obtiene el directorio donde se almacenara el fichero del pedido
                String urlPedido = parseUrl(pedido);
                if (!urlPedido.equals("")) {
                    pedido.setUri(urlPedido);
                }
                urlPedidoNew = pedido.getUri();
                try {
                    nuevoPedido = new PrPedidos();
                    nuevoPedido.setIdProyecto(pedido.getIdProyecto());
                    nuevoPedido.setUri(pedido.getUri());
                    nuevoPedido.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    nuevoPedido.setFechaAlta(new Date(System.currentTimeMillis()));

                    pedidoRepository.save(nuevoPedido);
                } catch (DataAccessException e) {
                    log.error(LogConstants.LOG_NOPEDIDO, pedido.getId(), e.getMessage());
                    throw new IntranetException(LogConstants.LOG_NOPEDIDO);
                }
            }
            return nuevoPedido;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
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
        File path = new File(rootDirectory + urlPedidoNew);   // Pruebas en DEV/PRE
        if (!path.exists()) {
            log.info(LogConstants.LOG_DIRECTORIO);
            String nuevo = urlPedidoNew.replaceAll(multipartFile.getOriginalFilename(), "");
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
     * Se descarga el pedido desde el directorio correspondiente.
     *
     * @param urlFichero
     * @return Resource
     * @throws IOException
     */
    @Override
    public Resource descargaFicheroGuardadPorNombre(String urlFichero) throws IOException {
        String fileName = null;

        if (urlFichero.contains("\\")) {
            fileName = urlFichero.substring(urlFichero.lastIndexOf('\\') + 1);
        } else if (urlFichero.contains("/")) {
            fileName = urlFichero.substring(urlFichero.lastIndexOf('/') + 1);
        }
        //fileName = urlFichero.substring(urlFichero.lastIndexOf('\\')+1);

        String urlFicheroSinNombre = urlFichero.replace(fileName, "");
        Path uploadDirectory = Paths.get(rootDirectory + urlFicheroSinNombre);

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


    /**
     * Crea múltiples pedidos en base de datos
     *
     * @param pedidosList
     * @param userLoggedIn
     * @return List<Pedidos>
     * @throws Exception
     */
    public List<PrPedidos> createPedidos(List<PrPedidos> pedidosList, String userLoggedIn) throws Exception {
        try {
            List<PrPedidos> nuevosPedidos = new ArrayList<>();
            for (PrPedidos pedido : pedidosList) {
                PrPedidos pedidoNuevo = null;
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
                    try {
                        PrPedidos pedidoRepo = new PrPedidos();
                        pedidoNuevo = new PrPedidos();
                        pedidoNuevo.setIdProyecto(pedido.getIdProyecto());
                        pedidoNuevo.setUri(urlPedido);
                        pedidoNuevo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                        pedidoNuevo.setFechaAlta(new Date(System.currentTimeMillis()));
                        nuevosPedidos.add((PrPedidos) super.saveNewObject(pedidoRepo, pedidoNuevo));
                    } catch (DataAccessException e) {
                        log.error(LogConstants.LOG_NOPEDIDO, pedido.getId(), e.getMessage());
                        throw new IntranetException(LogConstants.LOG_NOPEDIDO2);
                    }
                }
            }
            return nuevosPedidos;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para controlar los errores producidos en los métodos relativos a Pedidos
     *
     * @param userLoggedIn usuario logeado
     * @param idProyecto   identificador del proyecto
     * @throws Exception Excepción relativa a los errores que puede dar
     */
    @Override
    public void controlErrores(String userLoggedIn, Integer idProyecto) throws Exception {
        try {
            if (userLoggedIn != null) {
                log.error(LogConstants.LOG_EMPLEADO +
                        LogConstants.LOG_EMPLEADO2, userLoggedIn, idProyecto);

                if (!proyectoRepository.isProyectActive(idProyecto)) {
                    throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_DATES_ERROR);
                }
                throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_PERMITS_ERROR);
            } else {
                throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_LOGGED_USER_VALIDATION);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
    public PrPedidos updatePedido(PrPedidos pedido, String userLoggedIn) throws Exception {
        try {
            log.info(LogConstants.LOG_PEDIDO3, userLoggedIn);
            //Extraemos los datos recibidos
            log.debug(LogConstants.LOG_PEDIDO4, pedido.getId());
            //Guardado del documento del prPedidos
            if (pedido != null) {

                validateSpecialCharactersFilename(pedido.getUri(), userLoggedIn);
                validateReservedFilenames(pedido.getUri(), userLoggedIn);
                validateFilenameLength(pedido.getUri(), userLoggedIn);
                validateFileExtension(pedido.getUri(), userLoggedIn);

                Integer idPedido = pedido.getId();

                //Añado el objeto Cliente al pedido
                PrProyectos proyecto = proyectoRepository.findProyectoById(pedido.getIdProyecto());
                pedido.setProyecto(proyecto);
                ClClientes cliente = clienteRepository.findByIdCliente(pedido.getProyecto().getIdCliente());
                proyecto.setCliente(cliente);
                pedido.setProyecto(proyecto);

                String uriPedido = parseUrl(pedido);
                if (!uriPedido.equals("")) {
                    pedido.setUri(uriPedido);
                }
                urlPedidoNew = pedido.getUri();
                pedidoRepository.editOrder(idPedido, pedido.getUri());
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return pedido;
    }

    /**
     * Método para borrar los pedidos a eliminar
     *
     * @param listaIds     lista con los identificadores correspondientes a cada pedido
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción relativa a errores
     */
    @Override
    public void deleteAllPedidos(List<Integer> listaIds, String userLoggedIn) throws Exception {
        try {
            log.info(LogConstants.LOG_PEDIDO5, userLoggedIn);
            if (!listaIds.isEmpty()) {
                for (Integer listaId : listaIds) {
                    deletePedido(listaId, userLoggedIn);
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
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
    public void deletePedido(int idPedido, String userLoggedIn) throws Exception {
        try {
            log.info(LogConstants.LOG_PEDIDO6, userLoggedIn, idPedido);
            try {
                pedidoRepository.deleteOrder(idPedido, new Date(System.currentTimeMillis()));

            } catch (NullPointerException npe) {
                throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_GENERAL_ERROR);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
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
    public void deletePedidos(List<Integer> idPedidosList, String userLoggedIn) throws Exception {
        try {
            for (Integer idPedido : idPedidosList) {
                log.info(LogConstants.LOG_PEDIDO6, userLoggedIn, idPedido);
                try {
                    super.deleteById(idPedido);
                } catch (NullPointerException npe) {
                    throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_GENERAL_ERROR);
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Generalización de guardar un pedido
     *
     * @param prPedidosGuardado PrPedidos que se desee guardar
     * @return 200, si se ha guardado correctamente
     * 409, si se ha encontrado algun error durante el guardado
     */
    @Override
    public void saveAndFlush(PrPedidos prPedidosGuardado) throws Exception {
        try {
            log.info(LogConstants.LOG_PRPEDIDOS);
        } catch (Exception e) {
            log.warn(LogConstants.LOG_PRPEDIDO2, e.getMessage(), e);
            throw new IntranetException(ErroresEnum.PROJEC_PEDIDO_SAVE_GENERAL_ERROR);
        }
    }

    /**
     * Método para validar si el usuario está conectado
     *
     * @return el empleado logeado o null si no está conectado
     */
    public EmEmpleados validarUsuario() {
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        return empleado;
    }

    /**
     * Método para comprobar que el usuario logeado tiene autorización para subir pedidos
     *
     * @param empleadoPeticion empleado logeado que intenta subir pedidos
     * @param idProyecto       identificador del proyecto del pedido
     * @return devuelve true si tiene autorización y false si no la tiene
     */
    @Override
    public boolean tieneAutorizacionParaSubirPedido(EmEmpleados empleadoPeticion, Integer idProyecto) {

        if (empleadoPeticion != null) {
            if (empleadoPeticion.getRoles().contains(new CtRoles(AuthoritiesConstants.ADMIN))
                    || empleadoPeticion.getRoles().contains(new CtRoles(AuthoritiesConstants.DIRECTOR))) {
                //Siempre que es admin se le deja subir pedidos
                return true;
                //Sino, el empleado ha de tener el role de RESP_COMERCIAL y ser el de ese proyecto
            } else if (empleadoPeticion.getRoles().contains(new CtRoles(AuthoritiesConstants.COMERCIAL)))
                return proyectoRepository.isRespComercialProyecto(empleadoPeticion.getIdEmpleado(), idProyecto);
        }
        return false;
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
            PrPedidos prPedidos;

            prPedidos = pedidoRepository.getOne(id);
            return prPedidos;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
            List<PrPedidos> prPedidosList = pedidoRepository.findActiveByIdPro(idProyecto);
            return prPedidosList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
   /*     return BARRA + PEDIDOS + BARRA + firstCharRoot + BARRA + nombreCliente + BARRA + projectID + "-" +
                projectDescription + BARRA + "20 Confeccion de la Oferta" + BARRA + "25 Pedido de Cliente" + BARRA + fileName;
 */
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

    @Override
    public Page<PrPedidos> findAllBySpecification(String search, Pageable page) {
        return null;
    }
}

package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.PathCreator;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import javax.persistence.Column;
import javax.persistence.EntityManager;
import javax.persistence.Id;
import javax.persistence.criteria.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Paths;
import java.util.*;



@Service
public class PedidosProyectoServiceImpl implements PedidosProyectoService {


    private static final Logger log = FsLogManager.getLogger(PedidosProyectoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";
    private static final String PEDIDOS = "PrPedidos";

    private final EntityManager entityManager;

    private final ClienteRepository clienteRepository;

    private final PedidoRepository pedidoRepository;

    private final ProyectoRepository proyectoRepository;

    @Autowired
    public PedidosProyectoServiceImpl(EntityManager entityManager, ClienteRepository clienteRepository, PedidoRepository pedidoRepository, ProyectoRepository proyectoRepository) {
        this.entityManager = entityManager;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Método que realiza el control de pedidos de un proyecto para guardar, modificar y/o eliminar
     * @param pedidosNuevos lista de nuevos pedidos asociados a un proyecto
     * @param pedidosModificados lista de pedidos modificados asociados a un proyecto
     * @param pedidosEliminados lista de pedidos a eliminar asociados a un proyecto
     * @param idProyecto identificador del proyecto cuyos pedidos se van a guardar, modificar y/o eliminar
     * @throws Exception excepción si ha habido algún problema en el proceso
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void controlPedidos(List<PedidoDTO> pedidosNuevos, List<PedidoDTO> pedidosModificados,
                               List<Integer> pedidosEliminados, Integer idProyecto) throws Exception{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            log.info("[{}] - controlPedidos", userLoggedIn);
            if (!pedidosNuevos.isEmpty()){
                savePedido(pedidosNuevos, idProyecto, userLoggedIn);
            }
            if (!pedidosEliminados.isEmpty()){
                deleteAllPedidos(pedidosEliminados, userLoggedIn);
            }
//            if(!pedidosModificados.isEmpty()){
//                updatePedido(pedidosModificados, userLoggedIn);
//            }
            log.info("[{}] - controlPedidos - Fin Control de Pedidos", userLoggedIn);
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método para guardar los pedidos correspondientes a un proyecto
     * @param pedidosNuevos lista de nuevos pedidos
     * @param idProyecto identificador del proyecto al cual pertenecen los pedidos
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción al producirse algún error
     */
    @Override
    public void savePedido(List<PedidoDTO> pedidosNuevos, Integer idProyecto, String userLoggedIn) throws Exception {
        try {
            final EmEmpleados empleadoLogado;
            empleadoLogado = validarUsuario();

            log.info("[{}] - savePedido", userLoggedIn);
            InputStream input;

            for (PedidoDTO pedido : pedidosNuevos){

                MultipartFile multipartFile = pedido.getFile();
                String fileName = multipartFile.getOriginalFilename();
                log.debug("[{}] - savePedido. Intento de guardado del fichero:\t{}", userLoggedIn, fileName);


                if (empleadoLogado != null) {
                    if (tieneAutorizacionParaSubirPedido(empleadoLogado, idProyecto)) {

                        PrPedidos prPedidosAGuardar = new PrPedidos();

                        //Obteción de los datos del proyecto
                        PrProyectos proyecto = proyectoRepository.findByIdProAndIsActive(idProyecto);

                        //Si el poryecto no está activo o no está en estado pedido, se abortará el guradado
                        EmEmpleados empleado = SecurityUtils.getCurrentUser();
                        PrProyectos proyectoFinalizadoSinEstadoFinalizado = proyectoRepository.findById(idProyecto).orElse(null);

                        // si el proyecto no esta activo pero es admin si tiene que poder guardar la pedido
                        if(proyecto == null && (empleado.getRoles().contains(new CtRoles(AuthoritiesConstants.ADMIN)))){
                            proyecto = proyectoRepository.findById(idProyecto).orElse(null);
                        }

                        //Si el proyecto no está activo pero su estado no se ha actualizado a FINALIZADO,
                        // si no que sigue en PEDIDO, se permite el guardado
                        else if (proyectoFinalizadoSinEstadoFinalizado!=null ){
                          //proyectoFinalizadoSinEstadoFinalizado.getEstadoproyecto().getidEstadoProyecto()== 6 ){
                            proyecto = proyectoRepository.findById(idProyecto).orElse(null);
                        }

                        else {
                            //Si el proyecto no está activo o no está en estado pedido, se abortará el guradado
                            //if ((proyecto == null || proyecto.getEstadoproyecto().getidEstadoProyecto() != 6L)) {
                            //    throw new IntranetInvalidParamException("El Estado del proyecto No admite Pedidos");
                            //}
                        }

                        //String nombreCliente = proyecto.getCliente().getNombre();
                        String nombreCliente=null;
                        prPedidosAGuardar.setProyecto(proyecto);
                        prPedidosAGuardar.setFechaAlta(new Date(System.currentTimeMillis()));
                        prPedidosAGuardar.setIdCiaUsuarioAlta(empleadoLogado.getIdCiaEmpleado());
                        prPedidosAGuardar.setUri(fileName);

                        //Guardado del documento del pedido
                        input = multipartFile.getInputStream();
                        String filePath = PathCreator.guardarFichero(prPedidosAGuardar,nombreCliente, getBytes(input));
                        input.close();
                        log.info("Fichero creado correctamente.");
                        prPedidosAGuardar.setUri(Paths.get(filePath).toString());
                        saveAndFlush(prPedidosAGuardar);
                    } else {
                        controlErrores(userLoggedIn, idProyecto);
                    }
                }
            }
        } catch (Exception e){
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
            log.debug("REST request to create new order by {}", userLoggedIn);
            if(pedido!=null) {

                if (pedido.getProyecto() != null) {

                    //Añado el objeto Cliente al pedido para cuando se actualiza una oferta
                    ClClientes cliente = clienteRepository.findByIdCliente(pedido.getProyecto().getIdCliente());
                    PrProyectos proyecto = pedido.getProyecto();
                    proyecto.setCliente(cliente);
                    pedido.setProyecto(proyecto);
                }
                else{
                    //Añado el objeto proyecto al pedido para cuando se actualiza un pedido
                    PrProyectos proyecto = proyectoRepository.findProyectoById(pedido.getIdProyecto());
                    pedido.setProyecto(proyecto);
                }


                String urlPedido = parseUrl(pedido);
                try {
                    nuevoPedido = new PrPedidos(pedido.getIdProyecto(), urlPedido, SecurityUtils.getCurrentUserUidCia(), new Date(System.currentTimeMillis()));
                    pedidoRepository.save(nuevoPedido);
                } catch (DataAccessException e) {
                    log.error("No se ha podido crear el pedido {}: \t{}", pedido.getId(), e.getMessage());
                    throw new IntranetException("Error durante el guardado, No se ha podido crear el pedido. Error Interno");
                }
            }
            return nuevoPedido;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Crea múltiples pedidos en base de datos
     * @param pedidosList
     * @param userLoggedIn
     * @return List<Pedidos>
     * @throws Exception
     */
    /*public List<PrPedidos> createPedidos(List<PrPedidos> pedidosList, String userLoggedIn) throws Exception {
        try {
            List<PrPedidos> nuevosPedidos = new ArrayList<>();
            for(PrPedidos pedido: pedidosList){
                PrPedidos nuevoPedido = null;
                log.debug("REST request to create new order by {}", userLoggedIn);
                if(pedido!=null) {
                    if (pedido.getProyecto() != null) {
                        //Añado el objeto Cliente al pedido para cuando se actualiza una oferta
                        ClClientes cliente = clienteRepository.findByIdCliente(pedido.getProyecto().getIdCliente());
                        PrProyectos proyecto = pedido.getProyecto();
                        proyecto.setCliente(cliente);
                        pedido.setProyecto(proyecto);
                    }
                    else{
                        //Añado el objeto proyecto al pedido para cuando se actualiza un pedido
                        PrProyectos proyecto = proyectoRepository.findProyectoById(pedido.getIdProyecto());
                        pedido.setProyecto(proyecto);
                    }

                    String urlPedido = parseUrl(pedido);
                    try {
                        nuevoPedido = new PrPedidos(pedido.getIdProyecto(), urlPedido, SecurityUtils.getCurrentUserUidCia(), new Date(System.currentTimeMillis()));
                        //pedidoRepository.save(nuevoPedido);
                        nuevosPedidos.add(nuevoPedido);

                    } catch (DataAccessException e) {
                        log.error("No se ha podido crear el pedido {}: \t{}", pedido.getId(), e.getMessage());
                        throw new IntranetException("Error durante el guardado, No se ha podido crear el pedido. Error Interno");
                    }
                }
                pedidoRepository.saveAll(nuevosPedidos);
            }
            return nuevosPedidos;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }*/
    public List<PrPedidos> createPedidos(List<PrPedidos> pedidosList, String userLoggedIn) throws Exception {
        try {
            List<PrPedidos> nuevosPedidos = new ArrayList<>();
            for(PrPedidos pedido: pedidosList){
                PrPedidos pedidoNuevo = null;
                log.debug("REST request to create new order by {}", userLoggedIn);
                if(pedido!=null) {
                    if (pedido.getProyecto() != null) {
                        //Añado el objeto Cliente al pedido para cuando se actualiza una oferta
                        Optional<ClClientes> clienteOptional = Optional.ofNullable(clienteRepository.findByIdCliente(pedido.getProyecto().getIdCliente()));
                        if(clienteOptional.isPresent()){
                            ClClientes cliente = clienteOptional.get();
                            PrProyectos proyecto = pedido.getProyecto();
                            proyecto.setCliente(cliente);
                            pedido.setProyecto(proyecto);
                        }

                    }
                    else{
                        //Añado el objeto proyecto al pedido para cuando se actualiza un pedido
                        Optional<PrProyectos> proyectoOptional= Optional.ofNullable(proyectoRepository.findProyectoById(pedido.getIdProyecto()));
                        if(proyectoOptional.isPresent()){
                            PrProyectos proyecto = proyectoOptional.get();
                            pedido.setProyecto(proyecto);
                        }
                    }

                    String urlPedido = parseUrl(pedido);
                    try {
                        PrPedidos pedidoRepo = new PrPedidos();
                        pedidoNuevo = new PrPedidos(pedido.getIdProyecto(), urlPedido, SecurityUtils.getCurrentUserUidCia(), new Date(System.currentTimeMillis()));
                        nuevosPedidos.add(saveNewObject(pedidoRepo, pedidoNuevo));
                    } catch (DataAccessException e) {
                        log.error("No se ha podido crear el pedido {}: \t{}", pedido.getId(), e.getMessage());
                        throw new IntranetException("Error durante el guardado, No se ha podido crear el pedido. Error Interno");
                    }
                }
            }
            return nuevosPedidos;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que comprueba que un objeto tiene campos requeridos para crear otro objeto no nulos
     * @param pedido Objeto PrPedidos
     * @return PrPedidos
     */
    private PrPedidos saveNewObject(PrPedidos pedidoRepo, PrPedidos pedidoNuevo) throws InvocationTargetException, IllegalAccessException {
         // 1- Se comprueba que campos son nullable = false e insertable = true de la entidad del repositorio y se guardan sus nombres
         HashMap<Field, Object> objectToMap = new HashMap<Field, Object>();
         Field[] fields = pedidoRepo.getClass().getDeclaredFields();
         Object result;
        for (Field field : fields) {
            field.setAccessible(true);
            Column col = field.getAnnotation(Column.class);
            if ((col != null)) {
                result = runGetter(field, pedidoNuevo);
                if((!col.nullable()) || (col.insertable())){
                    objectToMap.put(field, result);
                }
            }
        }
        /* for (Field key: objectToMap.keySet()) {
            System.out.println("Clave " + key + " Valor: " + objectToMap.get(key));
        }*/
        // 2- Se lanzan los setters asociados al objeto del repositorio de todos los campos no nulos del nuevo objeto
        pedidoRepo = (PrPedidos) runSetter(pedidoRepo, objectToMap);
        // 3- Se llama al método save del repositorio asociado a la entidad que se pasa como primer parametro
        pedidoRepository.save(pedidoRepo);
        return pedidoRepo;
    }

    /**
     * Método que modifica los campos que se pueden modificar del objeto
     * @param objectRepo
     * @param objectHashMap
     * @return El objeto modificado.
     */
    private Object runSetter(Object objectRepo, HashMap<Field, Object> objectHashMap) throws InvocationTargetException, IllegalAccessException {
        for(Field field : objectHashMap.keySet()){
            field.setAccessible(true);
            for(Method method : objectRepo.getClass().getMethods()){
                if ((method.getName().startsWith("set")) && (method.getName().length() == (field.getName().length() + 3)))
                {
                    if (method.getName().toLowerCase().endsWith(field.getName().toLowerCase()))
                    {
                        if(method.getName().toLowerCase().contains(field.getName().toLowerCase())){
                            method.invoke(objectRepo, objectHashMap.get(field));
                        }
                    }
                }
            }
        }
        return objectRepo;
    }

    /**
     * Método que ejecuta los métodos get de un Objeto
     * @param field Método que esta siendo evaluado
     * @param o  Objeto del que se van a obtener los metodos get
     * @return Object - Valor del objeto devuelto ejecutando los getters correspondientes
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public static Object runGetter(Field field, Object  o) throws InvocationTargetException, IllegalAccessException {
        for(Method method : o.getClass().getMethods()){
            if ((method.getName().startsWith("get")) && (method.getName().length() == (field.getName().length() + 3)))
            {
                if (method.getName().toLowerCase().endsWith(field.getName().toLowerCase()))
                {
                    if(method.getName().toLowerCase().contains(field.getName().toLowerCase())){
                        return method.invoke(o);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Método para controlar los errores producidos en los métodos relativos a Pedidos
     * @param userLoggedIn usuario logeado
     * @param idProyecto identificador del proyecto
     * @throws Exception Excepción relativa a los errores que puede dar
     */
    @Override
    public void controlErrores(String userLoggedIn, Integer idProyecto) throws Exception{
        try {
            if(userLoggedIn != null){
                log.error("El empleado {}, o no tiene los roles necesarios\n " +
                  "o está subiendo un pedido fuera de fecha al proyecto {}", userLoggedIn, idProyecto);

                if(!proyectoRepository.isProyectActive(idProyecto)) {
                    throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_DATES_ERROR);
                }
                throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_PERMITS_ERROR);
            } else{
                throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_LOGGED_USER_VALIDATION);
            }
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los pedidos relativos a un proyecto
     * @param pedido lista de pedidos a actualizar
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción relativa a los errores que puede dar
     */
    @Override
    public PrPedidos updatePedido(PrPedidos pedido, String userLoggedIn) throws Exception {
        try{
            log.info("[{}] - updatePedido", userLoggedIn);
            //Extraemos los datos recibidos
            log.debug("Intento de guardado del pedido:\t{}", pedido.getId());
            //Guardado del documento del prPedidos
            if(pedido!=null){
                Integer idPedido = pedido.getId();

                //Añado el objeto Cliente al pedido
                PrProyectos proyecto = proyectoRepository.findProyectoById(pedido.getIdProyecto());
                pedido.setProyecto(proyecto);
                ClClientes cliente = clienteRepository.findByIdCliente(pedido.getProyecto().getIdCliente());
                proyecto.setCliente(cliente);
                pedido.setProyecto(proyecto);

                String uri = parseUrl(pedido);
                pedidoRepository.editOrder(idPedido, uri);
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return pedido;
    }

    /**
     * Método para borrar los pedidos a eliminar
     * @param listaIds lista con los identificadores correspondientes a cada pedido
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción relativa a errores
     */
    @Override
    public void deleteAllPedidos(List<Integer> listaIds, String userLoggedIn) throws Exception{
        try{
            log.info("[{}] - deleteAllPedidos", userLoggedIn);
            if (!listaIds.isEmpty()){
                for (Integer listaId : listaIds) {
                    deletePedido(listaId, userLoggedIn);
                }
            }
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para eliminar un pedido
     * @param idPedido identificador del pedido a eliminar
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción relativa a errores
     */
    @Override
    public void deletePedido(int idPedido, String userLoggedIn) throws Exception {
        try {
            log.info("[{}] - deletePedido {}", userLoggedIn, idPedido);
            try {
                pedidoRepository.deleteOrder(idPedido, new Date(System.currentTimeMillis()));

            } catch (NullPointerException npe) {
                throw  new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_GENERAL_ERROR);
            }
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para eliminar múltiples pedidos
     * @param idPedidosList
     * @param userLoggedIn
     * @throws Exception
     */
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public void deletePedidos(List<Integer> idPedidosList, String userLoggedIn) throws Exception {
        try {
            for(Integer idPedido : idPedidosList){
                log.info("[{}] - deletePedido {}", userLoggedIn, idPedido);
                try {
                   // pedidoRepository.deleteOrder(idPedido, new Date(System.currentTimeMillis()));
                    deletePedidoById(idPedido);
                } catch (NullPointerException npe) {
                    throw  new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_GENERAL_ERROR);
                }
            }
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Actualiza la fecha de Baja del Objeto a partir de su id
     * @param idPedidoDel
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    private void deletePedidoById(Integer idPedidoDel) throws InvocationTargetException, IllegalAccessException {
        Optional<PrPedidos> pedidoDel = pedidoRepository.findById(idPedidoDel);
        if(pedidoDel.isPresent()){
            PrPedidos pedido = pedidoDel.get();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaUpdate<PrPedidos> deletePedidos = cb.createCriteriaUpdate(PrPedidos.class);
            Root<PrPedidos> root = deletePedidos.from(PrPedidos.class);
            // Se ejecutan los set en BBDD de los campos no nulos
            HashMap<String, Object> objectToMap = getNombreMetodoMapAll(pedido);
            Iterator<String> it = objectToMap.keySet().iterator();
            while (it.hasNext()){
                String clave = it.next();
                if(clave.equals("fechaBaja")){
                    deletePedidos.set(root.get(clave),new Date(System.currentTimeMillis()));
                }
            }

            // Se obtiene el Id del objeto
            Field[] field = pedido.getClass().getDeclaredFields();
            Object idClassValue = null;
            for(Field f : field){
                f.setAccessible(true);
                idClassValue = runOneGetById(f,pedido);
                if(idClassValue != null){
                    deletePedidos.where(cb.equal(root.get(f.getName()), idClassValue));
                    break;
                }
            }
            entityManager.createQuery(deletePedidos).executeUpdate();
        }
    }

    /**
     * Método que asocia el nombre del atributo con el valor de su metodo get asociado
     * @param object
     * @return HashMap<String,Object>
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    private HashMap<String, Object> getNombreMetodoMapAll(Object object) throws InvocationTargetException, IllegalAccessException {
        HashMap<String, Object> objectToMap = new HashMap<String, Object>();
        String key,value;
        Field[] field = object.getClass().getDeclaredFields();
        Object result;
        for(Field f : field){
            f.setAccessible(true);
            result = runGetter(f,object);
            objectToMap.put(f.getName(), result);
        }
        return objectToMap;
    }

    /**
     * Método que obtiene el Id de un Objeto a partir de las anotaciones de su atributos
     * @param field
     * @param o
     * @return Object
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public static Object runOneGetById(Field field, Object  o) throws InvocationTargetException, IllegalAccessException {
        String idFind = null;
        Annotation[] as = field.getAnnotations();
        for(Annotation anot : as){
            if(anot.annotationType() == Id.class){
                idFind = field.getName();
            }
        }

        for(Method method : o.getClass().getMethods()){
            if ((method.getName().startsWith("get")) && (method.getName().length() == (idFind.length() + 3)))
            {
                if (method.getName().toLowerCase().endsWith(idFind.toLowerCase()))
                {
                    if(method.getName().toLowerCase().contains(idFind.toLowerCase())){
                        return method.invoke(o);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Generalización de guardar un pedido
     * @param prPedidosGuardado PrPedidos que se desee guardar
     * @return 200, si se ha guardado correctamente
     * 409, si se ha encontrado algun error durante el guardado
     */
    @Override
    public void saveAndFlush(PrPedidos prPedidosGuardado) throws Exception {
        try {
            log.info("PrPedidos guardado correctamente.");
        } catch (Exception e) {
            log.warn("Se ha encontrado un error durante el guardado.\n\t{}", e.getMessage(), e);
            throw new IntranetException(ErroresEnum.PROJEC_PEDIDO_SAVE_GENERAL_ERROR);
        }
    }

    /**
     * Método para validar si el usuario está conectado
     * @return el empleado logeado o null si no está conectado
     */
    public EmEmpleados validarUsuario() {
       EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if (empleado != null) {
            return empleado;
        }
        return null;
    }

    /**
     * Método para comprobar que el usuario logeado tiene autorización para subir pedidos
     * @param empleadoPeticion empleado logeado que intenta subir pedidos
     * @param idProyecto identificador del proyecto del pedido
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
     * @param id - id del proyecto
     * @return - Devuelve un bean PedidoDTO
     */
    @Override
    public PrPedidos getPedido(Integer id, String userLoggedIn) {
        try {
            log.info("[{}] - getPedido", userLoggedIn);
            PrPedidos prPedidos;

            prPedidos = pedidoRepository.getOne(id);
            return prPedidos;
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    /**
     * Devuelve todos los pedidos de un proyecto
     * @param idProyecto - id del proyecto
     * @param userLoggedIn usuario logeado
     * @return Lista de PedidoDTO
     */
    @Override
    public List<PrPedidos> getAllPedidos(Integer idProyecto, String userLoggedIn) {
        try {
            log.info("[{}] - getAllPedidos", userLoggedIn);
            List<PrPedidos> prPedidosList = pedidoRepository.findActiveByIdPro(idProyecto);
            return prPedidosList;
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para extraer el contenido de los ficheros
     * */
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
            return "/" + PEDIDOS + "/" + firstCharRoot + "/" + nombreCliente + "/" + projectID + "-" +
                    projectDescriptionCut + "/" + "20 Confección de la Pedido" + "/" + "21 Propuesta Técnica-Pedido" + "/" + fileName;
        }
        return "/" + PEDIDOS + "/" + firstCharRoot + "/" + nombreCliente + "/" + projectID + "-" +
                projectDescription + "/" + "20 Confección de la Pedido" + "/" + "21 Propuesta Técnica-Pedido" + "/" + fileName;
    }

}

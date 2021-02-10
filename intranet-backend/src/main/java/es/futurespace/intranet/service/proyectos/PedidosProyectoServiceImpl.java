package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrPedido;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.PathCreator;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.inject.Inject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;


@Service
public class PedidosProyectoServiceImpl implements PedidosProyectoService {


    private static final Logger log = FsLogManager.getLogger(PedidosProyectoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";


    @Inject
    private PedidoRepository pedidoRepository;

    @Inject
    private ProyectoRepository proyectoRepository;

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
            if(!pedidosModificados.isEmpty()){
                updatePedido(pedidosModificados, userLoggedIn);
            }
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

                        PrPedido prPedidoAGuardar = new PrPedido();

                        //Obteción de los datos del proyecto
                        PrProyectos proyecto = proyectoRepository.findByIdProAndIsActive(idProyecto);

                        //Si el poryecto no está activo o no está en estado pedido, se abortará el guradado
                        EmEmpleados empleado = SecurityUtils.getCurrentUser();
                        PrProyectos proyectoFinalizadoSinEstadoFinalizado = proyectoRepository.findById(idProyecto).orElse(null);

                        // si el proyecto no esta activo pero es admin si tiene que poder guardar la oferta
                        if(proyecto == null && (empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.ADMIN)))){
                            proyecto = proyectoRepository.findById(idProyecto).orElse(null);
                        }

                        //Si el proyecto no está activo pero su estado no se ha actualizado a FINALIZADO,
                        // si no que sigue en PEDIDO, se permite el guardado
                        else if (proyectoFinalizadoSinEstadoFinalizado!=null ){
                          //proyectoFinalizadoSinEstadoFinalizado.getEstadoproyecto().getIdEstadosProyecto()== 6 ){
                            proyecto = proyectoRepository.findById(idProyecto).orElse(null);
                        }

                        else {
                            //Si el proyecto no está activo o no está en estado pedido, se abortará el guradado
                            //if ((proyecto == null || proyecto.getEstadoproyecto().getIdEstadosProyecto() != 6L)) {
                            //    throw new IntranetInvalidParamException("El Estado del proyecto No admite Pedidos");
                            //}
                        }

                        //String nombreCliente = proyecto.getCliente().getNombre();
                        String nombreCliente=null;
                        prPedidoAGuardar.setProyecto(proyecto);
                        prPedidoAGuardar.setFechaAlta(new Date(System.currentTimeMillis()));
                        prPedidoAGuardar.setIdCiaUsuarioAlta(empleadoLogado.getIdCiaEmpleado());
                        prPedidoAGuardar.setUri(fileName);

                        //Guardado del documento del pedido
                        input = multipartFile.getInputStream();
                        String filePath = PathCreator.guardarFichero(prPedidoAGuardar,nombreCliente, getBytes(input));
                        input.close();
                        log.info("Fichero creado correctamente.");
                        prPedidoAGuardar.setUri(Paths.get(filePath).toString());
                        saveAndFlush(prPedidoAGuardar);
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
     * @param pedidoDTOList lista de pedidos a actualizar
     * @param userLoggedIn usuario logeado
     * @throws Exception excepción relativa a los errores que puede dar
     */
    @Override
    public void updatePedido(List<PedidoDTO> pedidoDTOList, String userLoggedIn) throws Exception {
        try{
            log.info("[{}] - updatePedido", userLoggedIn);
            EmEmpleados empleadoLogado;
            PrPedido prPedido;

            //Extraemos los datos recibidos
            for (PedidoDTO pedidoDTO: pedidoDTOList) {
                InputStream input;
                prPedido = pedidoRepository.findById(pedidoDTO.getPedido().getId()).orElse(null);

                MultipartFile multipartFile = pedidoDTO.getFile();
                String fileName = multipartFile.getOriginalFilename();
                log.debug("Intento de guardado del fichero:\t{}", fileName);


                if ((empleadoLogado = validarUsuario()) != null) {
                    if (tieneAutorizacionParaSubirPedido(empleadoLogado, prPedido.getProyecto().getIdProyecto())) {

                        //Guardado del documento del prPedido

                        input = multipartFile.getInputStream();
                        String filePath = PathCreator.updateFile(prPedido.getUri(),fileName, getBytes(input));
                        input.close();
                        log.info("Fichero creado correctamente.");
                        prPedido.setUri(Paths.get(filePath).toString());
                        prPedido.setFechaModi(new Date(System.currentTimeMillis()));
                        prPedido.setIdCiaUsuarioModi(empleadoLogado.getIdCiaEmpleado());

                        saveAndFlush(prPedido);

                    } else {
                        if(!proyectoRepository.isProyectActive(prPedido.getProyecto().getIdProyecto())) {//412
                            throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_DATES_ERROR);
                        }
                        throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_PERMITS_VALIDATION);
                    }
                } else
                    throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_LOGGED_USER_VALIDATION);
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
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
            log.info("[{}] - deletePedido", userLoggedIn);
            EmEmpleados empleadoLogado;
            try {
                if ((empleadoLogado = validarUsuario()) != null) {
                    if (tieneAutorizacionParaSubirPedido(empleadoLogado,
                      pedidoRepository.getOne(idPedido).getProyecto().getIdProyecto())) {
                        PrPedido prPedidoBorrado = pedidoRepository.getOne(idPedido);
                        prPedidoBorrado.setFechaBaja(new Date(System.currentTimeMillis()));
                        prPedidoBorrado.setIdCiaUsuarioBaja(empleadoLogado.getIdCiaEmpleado());
                        saveAndFlush(prPedidoBorrado);
                    } else {
                        throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_PERMITS_VALIDATION);
                    }
                } else
                    throw new IntranetException(ErroresEnum.PROJEC_DELETE_PEDIDO_LOGGED_USER_VALIDATION);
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
     * Generalización de guardar un pedido
     * @param prPedidoGuardado PrPedido que se desee guardar
     * @return 200, si se ha guardado correctamente
     * 409, si se ha encontrado algun error durante el guardado
     */
    @Override
    public void saveAndFlush(PrPedido prPedidoGuardado) throws Exception {
        try {
            log.info("PrPedido guardado correctamente.");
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
            if (empleadoPeticion.getAuthorities().contains(new Authority(AuthoritiesConstants.ADMIN))
                    || empleadoPeticion.getAuthorities().contains(new Authority(AuthoritiesConstants.DIRECTOR))) {
                //Siempre que es admin se le deja subir pedidos
                return true;
                //Sino, el empleado ha de tener el role de RESP_COMERCIAL y ser el de ese proyecto
            } else if (empleadoPeticion.getAuthorities().contains(new Authority(AuthoritiesConstants.COMERCIAL)))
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
    public PrPedido getPedido(Integer id, String userLoggedIn) {
        try {
            log.info("[{}] - getPedido", userLoggedIn);
            PrPedido prPedido;

            prPedido = pedidoRepository.getOne(id);
            return prPedido;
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
    public List<PrPedido> getAllPedidos(Integer idProyecto, String userLoggedIn) {
        try {
            log.info("[{}] - getAllPedidos", userLoggedIn);
            List<PrPedido> prPedidoList = pedidoRepository.findActiveByIdPro(idProyecto);
            return prPedidoList;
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

}

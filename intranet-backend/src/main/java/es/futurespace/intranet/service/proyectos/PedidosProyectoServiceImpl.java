package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.dto.proyectos.SavePedidoDTO;
import es.futurespace.intranet.dto.proyectos.UpdatePedidoDTO;
import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.Pedido;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepositoryNOVALE;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.PathCreator;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.http.impl.execchain.RequestAbortedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;


@Service
public class PedidosProyectoServiceImpl implements PedidosProyectoService {


    private static final Logger log = LogManager.getLogger(PedidosProyectoServiceImpl.class);
    private final Logger logError = FsLogManager.getErrorLog();
    private static final String USER_DIR = System.getProperty("user.dir");

    @Inject
    private PedidoRepository pedidoRepository;

    @Inject
    private EmpleadoRepositoryNOVALE empleadoRepositoryNOVALE;

    @Inject
    private ProyectoRepository proyectoRepository;

    /** Crea, elimina y modifica los pedidos de un proyecto
     * @param proyectoDTO DTO con los pedidos
     * @return ResponseEntity con la respuesta
     * @throws IOException Excepcvión por la creación de ficheros
     */
    @Transactional(rollbackFor = Exception.class)
    public void controlPedidos(PanelProyectoDTO proyectoDTO) throws Exception{
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - controlPedidos", trid);
        log.info(" {} - saveAllProyecto - controlPedidos - Iniciando Control de Pedidos", RequestMethod.POST);
        if (!proyectoDTO.getPedidosNuevos().isEmpty()){
            savePedido(proyectoDTO.getPedidosNuevos(), proyectoDTO.getProyecto().getId());
        }
        if (!proyectoDTO.getPedidosAEliminar().isEmpty()){
            deleteAllPedidos(proyectoDTO.getPedidosAEliminar());
        }
        if(!proyectoDTO.getPedidosEditados().isEmpty()){
            updatePedido(proyectoDTO.getPedidosEditados());
        }
        log.info(" {} - saveAllProyecto - controlPedidos - Respuesta Control de Pedidos - Control de pedidos correcto",trid);
        log.info(" {} - saveAllProyecto - controlPedidos - Fin Control de Pedidos", trid);
    }

    /**
     *  Guarda la lista de pedidos de un proyecto
     * */
    private void savePedido(List<SavePedidoDTO> savePedidosDTO, Integer idProyecto) throws Exception {

        final EmEmpleados empleadoLogado;
        empleadoLogado = validarUsuario();

        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.savePedido");
        InputStream input;

        for (SavePedidoDTO savePedidoDTO : savePedidosDTO){

            MultipartFile multipartFile = savePedidoDTO.getFile();
            String fileName = multipartFile.getOriginalFilename();
            log.debug("Intento de guardado del fichero:\t{}", fileName);


            if (empleadoLogado != null) {
                if (tieneAutorizacionParaSubirPedido(empleadoLogado, idProyecto)) {

                    Pedido pedidoAGuardar = new Pedido();
                    pedidoAGuardar.setAutor(empleadoRepositoryNOVALE.findByIdCiaEmpleado(SecurityUtils.getCurrentUserUidCia()));

                    //Obteción de los datos del proyecto
                    Proyecto proyecto = proyectoRepository.findByIdProAndIsActive(idProyecto);

                    //Si el poryecto no está activo o no está en estado pedido, se abortará el guradado
                    EmEmpleados empleado = SecurityUtils.getCurrentUser();
                    Proyecto proyectoFinalizadoSinEstadoFinalizado = proyectoRepository.findById(idProyecto).orElse(null);

                    // si el proyecto no esta activo pero es admin si tiene que poder guardar la oferta
                    if(proyecto == null && (empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.ADMIN)))){
                        proyecto = proyectoRepository.findById(idProyecto).orElse(null);
                    }

                    //Si el proyecto no está activo pero su estado no se ha actualizado a FINALIZADO,
                    // si no que sigue en PEDIDO, se permite el guardado
                    else if (proyectoFinalizadoSinEstadoFinalizado!=null &&
                            proyectoFinalizadoSinEstadoFinalizado.getEstadopro().getIdEstadosProyecto()== 6 ){
                        proyecto = proyectoRepository.findById(idProyecto).orElse(null);
                    }

                    else {
                        //Si el proyecto no está activo o no está en estado pedido, se abortará el guradado
                        if ((proyecto == null || proyecto.getEstadopro().getIdEstadosProyecto() != 6L)) {
                            String msg = "El proyecto recibido, no admite pedidos";
                            throw new IntranetInvalidParamException("El Estado del proyecto No admite Pedidos");
                        }
                    }

                    String nombreCliente = proyecto.getCliente().getNombre();
                    pedidoAGuardar.setProyecto(proyecto);
                    pedidoAGuardar.setfAlta(Calendar.getInstance().getTimeInMillis());
                    pedidoAGuardar.setIdCiaUsuarioAlta(empleadoLogado.getIdCiaEmpleado());
                    PedidoDTO pedidoDTO = pedidoAGuardar.getPedidoDTO();
                    pedidoDTO.setUri(fileName);

                    //Guardado del documento del pedido
                    input = multipartFile.getInputStream();
                    String filePath = PathCreator.guardarFichero(pedidoDTO,nombreCliente, getBytes(input));
                    input.close();
                    log.info("Fichero creado correctamente.");
                    pedidoAGuardar.setUrl(Paths.get(filePath).toString());
                    saveAndFlush(pedidoAGuardar);
                } else {
                    controlErrores(empleadoLogado, idProyecto);
                }
            }
        }
    }

    /**
     * Metodo para devolver al front los diversos errores en el guardado de pedido
     * */
    private void controlErrores(EmEmpleados empleadoLogado, Integer idProyecto) throws Exception{

        if(empleadoLogado != null){
            log.error("El empleado {}, o no tiene los roles necesarios\n " +
                    "o está subiendo un pedido fuera de fecha al proyecto {}", empleadoLogado.getIdCiaEmpleado(), idProyecto);

            if(!proyectoRepository.isProyectActive(idProyecto)) {
                throw new IntranetException(ErroresEnum.projecDeletePedidoDatesError);
            }
            throw new IntranetException(ErroresEnum.projecDeletePedidoPermitsError);
        } else{
            throw new IntranetException(ErroresEnum.projecDeletePedidoLoggedUserValidation);
        }
    }

    /** Metodo para actualizar un pedido */
    private void updatePedido(List<UpdatePedidoDTO> pedidoDTOList) throws Exception {
        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.updatePedido");
        EmEmpleados empleadoLogado;
        Pedido pedido;

        //Extraemos los datos recibidos

        for (UpdatePedidoDTO pedidoDTO: pedidoDTOList) {
            InputStream input;
            pedido = pedidoRepository.findById(pedidoDTO.getPedido().getId()).orElse(null);

            MultipartFile multipartFile = pedidoDTO.getFile();
            String fileName = multipartFile.getOriginalFilename();
            log.debug("Intento de guardado del fichero:\t{}", fileName);


            if ((empleadoLogado = validarUsuario()) != null) {
                if (tieneAutorizacionParaSubirPedido(empleadoLogado, pedido.getProyecto().getId())) {

                    //Guardado del documento del pedido

                    input = multipartFile.getInputStream();
                    String filePath = PathCreator.updateFile(pedido.getUrl(),fileName, getBytes(input));
                    input.close();
                    log.info("Fichero creado correctamente.");
                    pedido.setUrl(Paths.get(filePath).toString());
                    pedido.setfModi(Calendar.getInstance().getTimeInMillis());
                    pedido.setIdCiaUsuarioModi(empleadoLogado.getIdCiaEmpleado());

                    saveAndFlush(pedido);

                } else {
                    if(!proyectoRepository.isProyectActive(pedido.getProyecto().getId())) {//412
                        throw new IntranetException(ErroresEnum.projecDeletePedidoDatesError);
                    }
                    throw new IntranetException(ErroresEnum.projecDeletePedidoPermitsValidation);
                }
            } else
                throw new IntranetException(ErroresEnum.projecDeletePedidoLoggedUserValidation);
        }
    }

    /**
     *  Metodo para elimnar todos los pedidos de un proyecto
     * */
    private void deleteAllPedidos(List<Long> listaIds) throws Exception{
        if (!listaIds.isEmpty()){
            for (Long listaId : listaIds) {
                deletePedido(listaId);
            }
        }
    }

    /**
     * Borrar el pedido de un proyecto
     * */
    public void deletePedido(@NotNull @RequestBody long idPedido) throws Exception {
        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.deletePedido");
        EmEmpleados empleadoLogado;
        try {
            if ((empleadoLogado = validarUsuario()) != null) {
                if (tieneAutorizacionParaSubirPedido(empleadoLogado,
                        pedidoRepository.getOne(idPedido).getProyecto().getId())) {
                    Pedido pedido_a_borrar = pedidoRepository.getOne(idPedido);
                    pedido_a_borrar.setfBaja(Calendar.getInstance().getTimeInMillis());
                    pedido_a_borrar.setIdCiaUsuarioBaja(empleadoLogado.getIdCiaEmpleado());
                    saveAndFlush(pedido_a_borrar);
                } else {
                    throw new IntranetException(ErroresEnum.projecDeletePedidoPermitsValidation);
                }
            } else
                throw new IntranetException(ErroresEnum.projecDeletePedidoLoggedUserValidation);
        } catch (NullPointerException npe) {
            throw  new IntranetException(ErroresEnum.projecDeletePedidoGeneralError);
        }
    }

    /**
     * Generalización de guardar un pedido.
     * @param pedidoGuardado Pedido que se desee guardar
     * @return 200, si se ha guardado correctamente
     * 409, si se ha encontrado algun error durante el guardado
     */
    public void saveAndFlush(Pedido pedidoGuardado) throws Exception {
        try {
            log.info(PedidoDTO.getPedidoDTO(pedidoRepository.saveAndFlush(pedidoGuardado)));
            log.info("Pedido guardado correctamente.");
        } catch (Exception e) {
            log.warn("Se ha encontrado un error durante el guardado.\n\t{}", e.getMessage(), e);
            throw new IntranetException(ErroresEnum.projecPedidoSaveGeneralError);
        }
    }

    public EmEmpleados validarUsuario() {
       EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if (empleado != null) {
            return empleado;
        }
        return null;
    }


    public boolean tieneAutorizacionParaSubirPedido(EmEmpleados empleadoPeticion, Integer idProyecto) {

        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if (empleado != null) {
            if (empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.ADMIN))
                    || empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.DIRECTOR))) {
                //Siempre que es admin se le deja subir pedidos
                return true;
                //Sino, el empleado ha de tener el role de RESP_COMERCIAL y ser el de ese proyecto
            } else if (empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.COMERCIAL)))
                return proyectoRepository.isRespComercialProyecto(empleadoPeticion.getIdEmpleado(), idProyecto);
        }
        return false;
    }

    /**
     *  Meotodo que comprueba si el usuario logeado puede subir pedido
     * @param idProyecto - id del proyecto
     * @return - devuelve si tiene permisos o no
     */
    public Boolean puedeSubirPedido(Integer idProyecto) {
        EmEmpleados empleadoPeticion = SecurityUtils.getCurrentUser();
        Boolean puedeAdjuntarPedido = false;
        if (empleadoPeticion != null) {
            Long hoy = new Date().getTime();
            Proyecto proyectoPeticion = proyectoRepository.findByIdProAndIsActive(idProyecto);
            Proyecto proyectoFinalizadoSinEstadoFinalizado = proyectoRepository.findById(idProyecto).orElse(null);
            if (proyectoFinalizadoSinEstadoFinalizado.getFfin().getTime()<hoy &&
                    proyectoFinalizadoSinEstadoFinalizado.getEstadopro().getIdEstadosProyecto()== 6 ){
                puedeAdjuntarPedido = true;
            }
            if (empleadoPeticion.getAuthorities().contains(new Authority(AuthoritiesConstants.ADMIN))
                    || empleadoPeticion.getAuthorities().contains(new Authority(AuthoritiesConstants.DIRECTOR))) {
                //Siempre que es admin se le deja subir pedidos
                return true;
                //Sino, el empleado ha de tener el role de RESP_COMERCIAL y ser el de ese proyecto
            } else if (empleadoPeticion.getAuthorities().contains(new Authority(AuthoritiesConstants.COMERCIAL)) && proyectoPeticion != null) {
                return proyectoPeticion.getEmpcomercial().equals(empleadoPeticion);
            }else if(empleadoPeticion.getAuthorities().contains(new Authority(AuthoritiesConstants.COMERCIAL)) && puedeAdjuntarPedido){
                return proyectoFinalizadoSinEstadoFinalizado.getEmpcomercial().equals(empleadoPeticion);
            }

        }
        return false;
    }

    /**
     * Metodo que devuelve el pedido para un proyecto
     * @param id - id del proyecto
     * @return - Devuelve un bean PedidoDTO
     */
    public ResponseEntity<PedidoDTO> getPedido(Long id) {
        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.getPedido");
        PedidoDTO pedidoDTO;

        pedidoDTO = new PedidoDTO(pedidoRepository.getOne(id));
        return new ResponseEntity<>(pedidoDTO, HttpStatus.OK);
    }

    /**
     * Devuelve todos los pedidos de un proyecto
     * @param idPro - id del proyecto
     * @return Lista de de PedidoDTO
     */
    public ResponseEntity<List<PedidoDTO>> getAllPedidos(Long idPro) {
        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.getAllPedidos");

        List<Pedido> pedidoList = pedidoRepository.findActiveByIdPro(idPro);

        List<PedidoDTO> pedidoDTOList = PedidoDTO.getPedidoDTOList(pedidoList);

        return (pedidoList.size() == pedidoDTOList.size())
                ? new ResponseEntity<>(pedidoDTOList, HttpStatus.OK)
                : new ResponseEntity<>(pedidoDTOList, HttpStatus.PARTIAL_CONTENT);//206
    }

    /**
     * Devuelve una lista de ids de proyectos que contienen pedidos
     * */
    public List<Long> tienePedidos() {
        return pedidoRepository.tienePedidos();
    }


    /**
     * Guardar el fichero del pedido en la maquina
     * */
    public ResponseEntity<Void> savePedido(HttpServletRequest request, HttpServletResponse response) {
        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.savePedido");

        EmEmpleados empleadoLogado;
        Integer idProyecto;

        try {
            MultipartHttpServletRequest multiPartRequest = (MultipartHttpServletRequest) request;
            InputStream input;

            Iterator<String> requestItr = multiPartRequest.getFileNames();
            while (requestItr.hasNext()) {
                String idFile = requestItr.next();
                idProyecto = Integer.parseInt(idFile);

                MultipartFile multipartFile = multiPartRequest.getFile(idFile);
                String fileName = multipartFile.getOriginalFilename();
                log.debug("Intento de guardado del fichero:\t{}", fileName);


                if ((empleadoLogado = validarUsuario()) != null) {
                    if (tieneAutorizacionParaSubirPedido(empleadoLogado, idProyecto)) {

                        Pedido pedido_a_guardar = new Pedido();
                        pedido_a_guardar.setAutor(empleadoLogado);
                        //Obteción de los datos del proyecto
                        Proyecto proyecto = proyectoRepository.findByIdProAndIsActive(idProyecto);
                        //Si el poryecto no está activo o no está en estado pedido, se abortará el guradado
                        if(proyecto == null || proyecto.getEstadopro().getIdEstadosProyecto() != 6L){
                            String msg = "El proyecto recibido, no admite pedidos";
                            throw new RequestAbortedException(msg);
                        }
                        String nombreCliente = proyecto.getCliente().getNombre();
                        pedido_a_guardar.setProyecto(proyecto);
                        pedido_a_guardar.setfAlta(Calendar.getInstance().getTimeInMillis());
                        pedido_a_guardar.setIdCiaUsuarioAlta(empleadoLogado.getIdCiaEmpleado());
                        PedidoDTO pedidoDTO = pedido_a_guardar.getPedidoDTO();
                        pedidoDTO.setUri(fileName);

                        //Guardado del documento del pedido
                        input = multipartFile.getInputStream();
                        String filePath = PathCreator.guardarFichero(pedidoDTO,nombreCliente, getBytes(input));
                        input.close();
                        log.info("Fichero creado correctamente.");
                        pedido_a_guardar.setUrl(Paths.get(filePath).toString());

                        //Comprobar que no se guarda el mismo documento

                        if(!pedidoRepository.findUrlsByIdPro(pedido_a_guardar.getProyecto().getId()).contains(pedido_a_guardar.getUrl())){
                           saveAndFlush(pedido_a_guardar);
                        } else {
                            return new ResponseEntity<>(HttpStatus.ALREADY_REPORTED);
                        }

                    } else {
                        log.error("El empleado {}, o no tiene los roles necesarios\n " +
                                "o está subiendo un pedido fuera de fecha al proyecto {}", empleadoLogado.getIdCiaEmpleado(), idProyecto);
                        if(!proyectoRepository.isProyectActive(idProyecto)) {

                            return new ResponseEntity<>(HttpStatus.PRECONDITION_FAILED);//412
                        }
                        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);//401
                    }
                } else
                    return new ResponseEntity<>(HttpStatus.FORBIDDEN);//403
            }
        } catch (NullPointerException npe) {
            log.error(npe.getMessage(), npe.getCause());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);//400
        } catch (RequestAbortedException rrde) {
            log.error(rrde.getMessage(), rrde.getCause());
            return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);//406
        } catch (Exception e) {
            log.error(e.getMessage(), e.getCause());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);//500
        }
        return new ResponseEntity<>(HttpStatus.CREATED);//101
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
     * Metodo para actualizar el fichero de pedido en la maquina
     * */
    public ResponseEntity<Void> updatePedido(HttpServletRequest request, HttpServletResponse response) {
        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.updatePedido");
        EmEmpleados empleadoLogado;
        Pedido pedido;

        try {
            MultipartHttpServletRequest multiPartRequest = (MultipartHttpServletRequest) request;
            InputStream input;

            Iterator<String> requestItr = multiPartRequest.getFileNames();
            while (requestItr.hasNext()) {
                String idFile = requestItr.next();
                pedido = pedidoRepository.findById(Long.valueOf(idFile)).orElse(null);

                MultipartFile multipartFile = multiPartRequest.getFile(idFile);
                String fileName = multipartFile.getOriginalFilename();
                log.debug("Intento de guardado del fichero:\t{}", fileName);


                if ((empleadoLogado = validarUsuario()) != null) {
                    if (tieneAutorizacionParaSubirPedido(empleadoLogado, pedido.getProyecto().getId())) {

                        //Guardado del documento del pedido
                        input = multipartFile.getInputStream();
                        String filePath = PathCreator.updateFile(pedido.getUrl(),fileName, getBytes(input));
                        input.close();
                        log.info("Fichero creado correctamente.");
                        pedido.setUrl(Paths.get(filePath).toString());
                        pedido.setfModi(Calendar.getInstance().getTimeInMillis());
                        pedido.setIdCiaUsuarioModi(empleadoLogado.getIdCiaEmpleado());

                         saveAndFlush(pedido);

                    } else {
                        if(!proyectoRepository.isProyectActive(pedido.getProyecto().getId())) {
                            return new ResponseEntity<>(HttpStatus.PRECONDITION_FAILED);//412
                        }
                        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);//401
                    }
                } else
                    return new ResponseEntity<>(HttpStatus.FORBIDDEN);//403
            }
        } catch (NullPointerException npe) {
            log.error(npe.getMessage(), npe.getCause());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);//400
        } catch (RequestAbortedException rrde) {
            log.error(rrde.getMessage(), rrde.getCause());
            return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);//406
        } catch (Exception e) {
            log.error(e.getMessage(), e.getCause());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);//500
        }
        return new ResponseEntity<>(HttpStatus.CREATED);//101
    }
}

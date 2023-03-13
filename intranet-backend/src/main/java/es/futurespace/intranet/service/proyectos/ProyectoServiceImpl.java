package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.FichaProyectoDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.DateUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import javax.persistence.EntityManager;
import javax.validation.constraints.NotNull;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
@Log4j2
@EnableScheduling
public class ProyectoServiceImpl implements ProyectoService {

    private static final Integer PEDIDO = Constants.PEDIDO;
    private static final Integer PROPUESTA = Constants.INICIOS_FALLIDOS_PERMITIDOS;
    private static final Integer ACUERDO = Constants.FILTER_OPTION_ALL;
    private static final Integer PERDIDA = Constants.PERDIDA;
    private static final Integer CIERRE = Constants.CIERRE;
    private static final Integer FINALIZADA = Constants.FINALIZADA;

    private final EquiposTrabajoRepository equiposTrabajoRepository;

    private final EmpleadosRepository empleadosRepository;

    private final ProyectoRepository proyectoRepository;

    private final EquiposTrabajoService equiposTrabajoService;

    private final OfertasRepository ofertasRepository;

    private final ValidadoresService validadoresService;

    private final ClienteRepository clienteRepository;

    private final PedidoRepository pedidoRepository;

    private final EmailService emailService;

    private final RolesEmpleadoRepository rolesEmpleadoRepository;

    private final RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    @Autowired
    public ProyectoServiceImpl(EntityManager entityManager, EquiposTrabajoRepository equiposTrabajoRepository,
                               EmpleadosRepository empleadosRepository, ProyectoRepository proyectoRepository,
                               EquiposTrabajoService equiposTrabajoService,
                               OfertasRepository ofertasRepository,
                               ValidadoresService validadoresService, ClienteRepository clienteRepository,
                               PedidoRepository pedidoRepository,
                               EmailService emailService, RolesEmpleadoRepository rolesEmpleadoRepository, RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository) {
        super();
        this.proyectoRepository = proyectoRepository;
        this.equiposTrabajoRepository = equiposTrabajoRepository;
        this.equiposTrabajoService = equiposTrabajoService;
        this.empleadosRepository = empleadosRepository;
        this.ofertasRepository = ofertasRepository;
        this.validadoresService = validadoresService;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.emailService = emailService;
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;

        this.rtEstadosRentabilidadRepository = rtEstadosRentabilidadRepository;
    }


    /**
     * Método para inicializar y obtener un ProyectosDTO, si se indica un idProyecto se incluye la información del
     * proyecto y si el campo se indica a null, se devuelve un objeto inicializado pero sin información para ser
     * utilizado en el formulario de alta de proyecto
     *
     * @param idProyecto  id del proyecto
     * @param usserLogged usuario que esta realizando la operación
     * @return el objeto ProyectosDTO generado
     */
    public ProyectosDTO getProyectoDTO(Integer idProyecto, String usserLogged) throws IntranetException {

        if (idProyecto == null) {
            throw new IntranetException(PROJECT_ID_IS_NULL);
        }
        log.info(LogConstants.LOG_PROYECTO_CODE, usserLogged,
                idProyecto);

        ProyectosDTO proyectosDTO = new ProyectosDTO();

        //Datos del proyecto
        PrProyectos pr = proyectoRepository.findProyectoById(idProyecto);
        //setProjectFinalState();
        List<Integer> rolesUser = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(SecurityUtils.getCurrentUserUidCia());

        if (rolesUser.contains(ROLE_ADMIN.getIdRol()) || rolesUser.contains(ROLE_DIRECTOR.getIdRol()) || rolesUser.contains(ROLE_USER.getIdRol())
                || SecurityUtils.getCurrentUserUidCia().equals(pr.getIdCiaRT()) || SecurityUtils.getCurrentUserUidCia().equals(pr.getIdCiaRC()) ||
                SecurityUtils.getCurrentUserUidCia().equals(pr.getUnidadEjecucion().getIdCiaPM())) {


            String nombreCliente = pr.getCliente() != null ? pr.getCliente().getNombre() : null;
            String nombreCompania = pr.getCompania() != null ? pr.getCompania().getNombre() : null;
            String nombreProyectoPadre = pr.getIdProyectoPadre() != null ? pr.getProyectoPadre().getNombre() : null;
            proyectosDTO.setProyecto(new FichaProyectoDTO(pr.getIdProyecto(), pr.getNombre(), pr.getFechaInicio(),
                    pr.getFechaFin(), pr.getFechaGarantia(), pr.getLugar(), pr.getObservaciones(), pr.getIdTipoProyecto(),
                    pr.getIdProyectoPadre(), nombreProyectoPadre, pr.getIdCliente(), nombreCliente, pr.getIdUnidadEjecucion(),
                    pr.getIdCiaRT(), pr.getIdCiaRC(), pr.getIdEstadoProyecto(), pr.getIdTipoDesarrollo(),
                    pr.getIdTipoGestorDocumental(), pr.getIdCompania(), nombreCompania, pr.getFechaKickOff()));


            //Responsables y validadores
            List<PrValidadores> validadoresList = validadoresService.getValidadoresByIdProyecto(idProyecto, usserLogged);
            proyectosDTO.setValidadores(new ArrayList<>());
            if (!validadoresList.isEmpty()) {
                for (PrValidadores validador : validadoresList) {
                    proyectosDTO.getValidadores().add(empleadosRepository.findByIdCiaEmpleadoLimited(
                            validador.getIdCiaEmpleado()));
                }
            }

            // Empleados equipo de trabajo
            List<EmpleadoEquipoDTO> empleadosEquipo = new ArrayList<>();
            List<PrEquiposTrabajo> result = equiposTrabajoRepository.getEquiposTrabajoById(pr.getIdProyecto());
            for (PrEquiposTrabajo et : result) {
                EmpleadoEquipoDTO empleado = new EmpleadoEquipoDTO();
                empleado.setIdCiaEmpleado(et.getIdCiaEmpleado());
                empleado.setNombre(et.getEmpleado().getNombre());
                empleado.setPrimerApellido(et.getEmpleado().getPrimerApellido());
                empleado.setSegundoApellido(et.getEmpleado().getSegundoApellido());
                empleado.setOficina(et.getEmpleado().getOficina());
                empleado.setPuesto(et.getEmpleado().getPuesto());
                empleado.setFechaInicio(et.getFechaInicio() != null ? DateUtil.formatDate(et.getFechaInicio()) : "");
                empleado.setFechaFin(et.getFechaFin() != null ? DateUtil.formatDate(et.getFechaFin()) : "");
                empleado.setDedicacion(et.getDedicacion());
                if (et.getEmpleado().getFechaBajaCia() == null) {//Comprobación de que el empleado no ha sido dado de baja
                    empleadosEquipo.add(empleado);
                }

            }
            proyectosDTO.setEmpleadosEquipo(empleadosEquipo);

            //Rentabilidad

            //Documentación
            List<PrOfertas> ofertas = ofertasRepository.findByProyectoLimited(pr.getIdProyecto());

            proyectosDTO.setOfertas(ofertas);
            proyectosDTO.setPedidos(pedidoRepository.findActiveByIdProLimited(pr.getIdProyecto()));

            return proyectosDTO;
        } else {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }

    /**
     * Método para inicializar y obtener un ProyectosDTO, si se indica un idProyecto se incluye la información del
     * proyecto y si el campo se indica a null, se devuelve un objeto inicializado pero sin información para ser
     * utilizado en el formulario de alta de proyecto
     *
     * @param idProyecto  id del proyecto
     * @param usserLogged usuario que esta realizando la operación
     * @return el objeto ProyectosDTO generado
     */
    public PrProyectos getProyectoInfoIA(Integer idProyecto, String usserLogged) throws IntranetException {
        if (idProyecto == null)
            throw new IntranetException(PROJECT_ID_IS_NULL);
        log.info(LogConstants.LOG_PROYECTO_CODE, usserLogged, idProyecto);
        //setProjectFinalState();
        return proyectoRepository.findProyectoInfoIAById(idProyecto);
    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public ProyectosDTO createProyectoDTO(ProyectosDTO proyectosDTO) throws IntranetException, MessagingException {

            //Datos del proyecto
            validateProject(proyectosDTO);
            FichaProyectoDTO fpro = proyectosDTO.getProyecto();
            PrProyectos proyecto = new PrProyectos();
            proyecto.setIdProyecto(fpro.getIdProyecto());
            proyecto.setNombre(fpro.getNombre().toUpperCase());
            proyecto.setFechaInicio(fpro.getFechaInicio());
            proyecto.setFechaFin(fpro.getFechaFin());
            proyecto.setFechaGarantia(fpro.getFechaGarantia());
            proyecto.setLugar(fpro.getLugar());
            proyecto.setObservaciones(fpro.getObservaciones());
            proyecto.setIdTipoProyecto(fpro.getIdTipoProyecto());
            proyecto.setIdProyectoPadre(fpro.getIdProyectoPadre());
            proyecto.setIdCliente(fpro.getIdCliente());
            proyecto.setIdUnidadEjecucion(fpro.getIdUnidadEjecucion());
            proyecto.setIdCiaRT(fpro.getIdCiaRT());
            proyecto.setIdCiaRC(fpro.getIdCiaRC());
            proyecto.setIdEstadoProyecto(fpro.getIdEstadoProyecto());
            proyecto.setIdTipoDesarrollo(fpro.getIdTipoDesarrollo());
            proyecto.setIdTipoGestorDocumental(fpro.getIdTipoGestorDocumental());
            proyecto.setIdCompania(fpro.getIdCompania());
            proyecto.setFechaKickOff(fpro.getFechaKickOff());
            proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            //Validar responsables y validadores
            this.validateResponsableComercial(proyecto);
            if (proyectosDTO.getValidadores() != null) {
                this.validateResponsableTecnico(proyecto);
                validadoresService.validateValidadores(proyectosDTO.getValidadores(), proyectosDTO.getProyecto().getIdProyecto());
                equiposTrabajoService.validateEquiposTrabajo(proyectosDTO.getEmpleadosEquipo(), proyecto);
            }

            // Guardar proyecto
           // setProjectFinalState();
            PrProyectos proyectoCreado = proyectoRepository.saveAndFlush(proyecto);


            //Guardar Responsables y validadores
            validadoresService.saveValidadoresForNewProject(proyectosDTO.getValidadores(),
                    proyectoCreado.getIdProyecto());

            //Guardad equipo de trabajo
            equiposTrabajoService.saveEquipoTrabajo(proyectosDTO.getEmpleadosEquipo(), proyectoCreado.getIdProyecto());


            proyectosDTO.setValidadores(new ArrayList<>());
            proyectosDTO.setPedidos(new ArrayList<>());
            proyectosDTO.setOfertas(new ArrayList<>());
            proyectosDTO.setEmpleadosEquipo(new ArrayList<>());


            return proyectosDTO;

    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public List<ProyectosDTO> createProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_PROYECTOS_CREADOS, userLoggedIn);

        for (ProyectosDTO proyectosDTO : proyectosDTOList) {
            try {
                //Datos del proyecto
                validateProject(proyectosDTO);
                FichaProyectoDTO fpro = proyectosDTO.getProyecto();
                PrProyectos proyecto = new PrProyectos();
                proyecto.setIdProyecto(fpro.getIdProyecto());
                proyecto.setNombre(fpro.getNombre().toUpperCase());
                proyecto.setFechaInicio(fpro.getFechaInicio());
                proyecto.setFechaFin(fpro.getFechaFin());
                proyecto.setFechaGarantia(fpro.getFechaGarantia());
                proyecto.setLugar(fpro.getLugar());
                proyecto.setObservaciones(fpro.getObservaciones());
                proyecto.setIdTipoProyecto(fpro.getIdTipoProyecto());
                proyecto.setIdProyectoPadre(fpro.getIdProyectoPadre());
                proyecto.setIdCliente(fpro.getIdCliente());
                proyecto.setIdUnidadEjecucion(fpro.getIdUnidadEjecucion());
                proyecto.setIdCiaRT(fpro.getIdCiaRT());
                proyecto.setIdCiaRC(fpro.getIdCiaRC());
                proyecto.setIdEstadoProyecto(fpro.getIdEstadoProyecto());
                proyecto.setIdTipoDesarrollo(fpro.getIdTipoDesarrollo());
                proyecto.setIdTipoGestorDocumental(fpro.getIdTipoGestorDocumental());
                proyecto.setIdCompania(fpro.getIdCompania());
                proyecto.setFechaKickOff(fpro.getFechaKickOff());
                proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());


                //Validar responsables y validadores
                this.validateResponsableComercial(proyecto);
                if (proyectosDTO.getValidadores() != null) {
                    this.validateResponsableTecnico(proyecto);
                    validadoresService.validateValidadores(proyectosDTO.getValidadores(), proyectosDTO.getProyecto().getIdProyecto());

                } else {
                    log.error(LogConstants.LOG_VALIDAR_LIST, userLoggedIn);
                    throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
                }

                // Guardar proyecto
                //setProjectFinalState();
                PrProyectos proyectoCreado = proyectoRepository.saveAndFlush(proyecto);


                //Guardar Responsables y validadores
                validadoresService.saveValidadoresForNewProject(proyectosDTO.getValidadores(),
                        proyectoCreado.getIdProyecto());

                //Guardad equipo de trabajo
                equiposTrabajoService.saveEquipoTrabajo(proyectosDTO.getEmpleadosEquipo(), proyectoCreado.getIdProyecto());

                proyectosDTO.setValidadores(new ArrayList<>());
                proyectosDTO.setPedidos(new ArrayList<>());
                proyectosDTO.setOfertas(new ArrayList<>());
                proyectosDTO.setEquiposTrabajo(new ArrayList<>());

                // Enviar correo a RT y RC
                Optional<EmEmpleados> responsableTecnicoOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                if (responsableTecnicoOptional.isPresent()) {
                    emailService.avisoRT(userLoggedIn, responsableTecnicoOptional.get(), proyectoCreado);
                }
                Optional<EmEmpleados> responsableComercialOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                if (responsableComercialOptional.isPresent()) {
                    emailService.avisoRT(userLoggedIn, responsableComercialOptional.get(), proyectoCreado);
                }
            } catch (Exception e) {
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                throw new IntranetException(e);
            }
        }
        return proyectosDTOList;
    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public ProyectosDTO updateProyectoDTO(Integer idProyecto, ProyectosDTO proyectosDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        //Lista de roles del empleado
        List<Integer> rolesUser = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(SecurityUtils.getCurrentUserUidCia());

        log.info(LogConstants.LOG_UPDATEPROYECTO, userLoggedIn);
        try {
            validateProject(proyectosDTO);
            if (idProyecto == null) {
                throw new IntranetException(PROJECT_ID_IS_NULL);
            }

            FichaProyectoDTO fpro = proyectosDTO.getProyecto();
            PrProyectos proyecto = new PrProyectos();
            proyecto.setIdProyecto(fpro.getIdProyecto());
            proyecto.setNombre(fpro.getNombre().toUpperCase());
            proyecto.setFechaInicio(fpro.getFechaInicio());
            proyecto.setFechaFin(fpro.getFechaFin());
            proyecto.setFechaGarantia(fpro.getFechaGarantia());
            proyecto.setLugar(fpro.getLugar());
            proyecto.setObservaciones(fpro.getObservaciones());
            proyecto.setIdTipoProyecto(fpro.getIdTipoProyecto());
            proyecto.setIdProyectoPadre(fpro.getIdProyectoPadre());
            proyecto.setIdCliente(fpro.getIdCliente());
            proyecto.setIdUnidadEjecucion(fpro.getIdUnidadEjecucion());
            proyecto.setIdCiaRT(fpro.getIdCiaRT());
            proyecto.setIdCiaRC(fpro.getIdCiaRC());
            proyecto.setIdEstadoProyecto(fpro.getIdEstadoProyecto());
            proyecto.setIdTipoDesarrollo(fpro.getIdTipoDesarrollo());
            proyecto.setIdTipoGestorDocumental(fpro.getIdTipoGestorDocumental());
            proyecto.setIdCompania(fpro.getIdCompania());
            proyecto.setFechaKickOff(fpro.getFechaKickOff());
            proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            PrProyectos proyectoBeforeUpdate = proyectoRepository.getProyectoById(fpro.getIdProyecto());

            //Validar responsables y validadores

            Integer idCiaCurrentRt = proyectoRepository.getProyectoById(idProyecto).getIdCiaRT();
            Integer idCiaCurrentRc = proyectoRepository.getProyectoById(idProyecto).getIdCiaRC();

            this.validateResponsableComercial(proyecto);
            if (proyectosDTO.getValidadores() != null) {
                this.validateResponsableTecnico(proyecto);
                validadoresService.validateValidadores(proyectosDTO.getValidadores(), idProyecto);
                equiposTrabajoService.validateEquiposTrabajo(proyectosDTO.getEmpleadosEquipo(), proyecto);
            } else {
                log.error(LogConstants.LOG_VALIDAR_LIST2, userLoggedIn, idProyecto);
                throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
            }

            RtEstadosRentabilidad estadoRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(proyectosDTO.getProyecto().getIdProyecto());

            // Si el estado del proyecto se cambia a acuerdo compruebo si el valor de la oferta es nulo
            if (estadoRentabilidad == null) {
                if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO)  && proyectosDTO.getOfertas().size()==0) {
                    log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                    throw new IntranetException(OFFER_VALUE_IS_NULL);
                }
            } else if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO) && proyectosDTO.getOfertas()==null) {
                log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                throw new IntranetException(OFFER_VALUE_IS_NULL);
            }

            if (estadoRentabilidad == null) {
                if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(PEDIDO)  && (proyectosDTO.getOfertas().size()==0 || proyectosDTO.getPedidos().size()==0)) {
                    log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                    throw new IntranetException(OFFER_VALUE_IS_NULL);
                }
            } else if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(PEDIDO) && (proyectosDTO.getOfertas()==null || proyectosDTO.getPedidos()==null)) {
                log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                throw new IntranetException(OFFER_VALUE_IS_NULL);
            }


            //Verificación de que el proyecto no lo puede mover a un estado anterior un empleado que no sea Admin
            if (!rolesUser.contains(ROLE_ADMIN.getIdRol())) {//En el caso de que no sea Admin
                if (proyectoBeforeUpdate.getIdEstadoProyecto() > proyecto.getIdEstadoProyecto()) {
                    log.error(LogConstants.LOG_VALIDAR_PROYECTO2, userLoggedIn, idProyecto);
                    throw new IntranetException(USER_HAVE_NOT_PERMISSION);
                }
                if (//Validación de posibles cambios de estado anterior y actual
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PROPUESTA) && proyecto.getIdEstadoProyecto().equals(FINALIZADA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PROPUESTA) && proyecto.getIdEstadoProyecto().equals(PERDIDA) ||

                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(ACUERDO) && proyecto.getIdEstadoProyecto().equals(FINALIZADA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(ACUERDO) && proyecto.getIdEstadoProyecto().equals(PROPUESTA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(ACUERDO) && proyecto.getIdEstadoProyecto().equals(CIERRE) ||

                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PEDIDO) && proyecto.getIdEstadoProyecto().equals(PERDIDA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PEDIDO) && proyecto.getIdEstadoProyecto().equals(CIERRE) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PEDIDO) && proyecto.getIdEstadoProyecto().equals(ACUERDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PEDIDO) && proyecto.getIdEstadoProyecto().equals(PROPUESTA) ||

                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(FINALIZADA) && proyecto.getIdEstadoProyecto().equals(CIERRE) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(FINALIZADA) && proyecto.getIdEstadoProyecto().equals(PERDIDA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(FINALIZADA) && proyecto.getIdEstadoProyecto().equals(PEDIDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(FINALIZADA) && proyecto.getIdEstadoProyecto().equals(ACUERDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(FINALIZADA) && proyecto.getIdEstadoProyecto().equals(PROPUESTA) ||

                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(CIERRE) && proyecto.getIdEstadoProyecto().equals(FINALIZADA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(CIERRE) && proyecto.getIdEstadoProyecto().equals(PERDIDA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(CIERRE) && proyecto.getIdEstadoProyecto().equals(PEDIDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(CIERRE) && proyecto.getIdEstadoProyecto().equals(ACUERDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(CIERRE) && proyecto.getIdEstadoProyecto().equals(PROPUESTA) ||

                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PERDIDA) && proyecto.getIdEstadoProyecto().equals(FINALIZADA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PERDIDA) && proyecto.getIdEstadoProyecto().equals(CIERRE) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PERDIDA) && proyecto.getIdEstadoProyecto().equals(PEDIDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PERDIDA) && proyecto.getIdEstadoProyecto().equals(ACUERDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PERDIDA) && proyecto.getIdEstadoProyecto().equals(PROPUESTA)) {

                    log.error(LogConstants.LOG_VALIDAR_PROYECTO3, userLoggedIn, idProyecto);
                    throw new IntranetException(RESPECT_FLOW_STATE_DIAGRAM);
                }
            }


            //Guardar Proyecto
            //si el usuario no tiene rol de administración, debemos comprobar que documentación se ha subido
            if (!rolesUser.contains(ROLE_ADMIN.getIdRol())) {
                comprobarDocumentacion(proyectosDTO, proyecto);
            }

            proyectoRepository.updateProject(proyecto.getIdProyecto(), proyecto.getNombre(),
                    proyecto.getIdCliente(), proyecto.getIdEstadoProyecto(), proyecto.getLugar(),
                    proyecto.getIdTipoProyecto(), proyecto.getIdTipoDesarrollo(), proyecto.getIdUnidadEjecucion(),
                    proyecto.getIdProyectoPadre(), proyecto.getFechaInicio(), proyecto.getFechaFin(),
                    proyecto.getFechaGarantia(), proyecto.getIdTipoGestorDocumental(), proyecto.getObservaciones(),
                    proyecto.getIdCiaRT(), proyecto.getIdCiaRC(), proyecto.getIdCompania(), proyecto.getFechaKickOff());
            //Guardar Responsables y validadores
            validadoresService.updateValidadoresProyecto(proyectosDTO.getValidadores(), idProyecto);

            //Empleados equipo de trabajo
            equiposTrabajoService.updateEquipoTrabajo(proyectosDTO.getEmpleadosEquipo(), proyectosDTO.getProyecto().getIdProyecto());

            //Gestionar Documentación


            //Enviar correos a los responsables si corresponde
            if (!idCiaCurrentRt.equals(proyectosDTO.getProyecto().getIdCiaRT())) {
                Optional<EmEmpleados> rtOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                if (rtOptional.isPresent()) {
                    emailService.avisoRT(userLoggedIn, rtOptional.get(), proyecto);
                }
            }
            if (!idCiaCurrentRc.equals(proyectosDTO.getProyecto().getIdCiaRC())) {
                Optional<EmEmpleados> rcOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRC());
                if (rcOptional.isPresent()) {
                    emailService.avisoRC(userLoggedIn, rcOptional.get(), proyecto);
                }
            }
            return proyectosDTO;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }


    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public List<ProyectosDTO> updateProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_UPDATEPROYECTO, userLoggedIn);
        for (ProyectosDTO proyectosDTO : proyectosDTOList) {
            try {
                Integer idProyecto = proyectosDTO.getProyecto().getIdProyecto();
                validateProject(proyectosDTO);

                if (idProyecto == null) {
                    throw new IntranetException(PROJECT_ID_IS_NULL);
                }

                FichaProyectoDTO fpro = proyectosDTO.getProyecto();
                PrProyectos proyecto = new PrProyectos();
                proyecto.setIdProyecto(fpro.getIdProyecto());
                proyecto.setNombre(fpro.getNombre().toUpperCase());
                proyecto.setFechaInicio(fpro.getFechaInicio());
                proyecto.setFechaFin(fpro.getFechaFin());
                proyecto.setFechaGarantia(fpro.getFechaGarantia());
                proyecto.setLugar(fpro.getLugar());
                proyecto.setObservaciones(fpro.getObservaciones());
                proyecto.setIdTipoProyecto(fpro.getIdTipoProyecto());
                proyecto.setIdProyectoPadre(fpro.getIdProyectoPadre());
                proyecto.setIdCliente(fpro.getIdCliente());
                proyecto.setIdUnidadEjecucion(fpro.getIdUnidadEjecucion());
                proyecto.setIdCiaRT(fpro.getIdCiaRT());
                proyecto.setIdCiaRC(fpro.getIdCiaRC());
                proyecto.setIdEstadoProyecto(fpro.getIdEstadoProyecto());
                proyecto.setIdTipoDesarrollo(fpro.getIdTipoDesarrollo());
                proyecto.setIdTipoGestorDocumental(fpro.getIdTipoGestorDocumental());
                proyecto.setIdCompania(fpro.getIdCompania());
                proyecto.setFechaKickOff(fpro.getFechaKickOff());

                proyecto.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                //Validar responsables y validadores

                Integer idCiaCurrentRt = proyectoRepository.getProyectoById(idProyecto).getIdCiaRT();
                Integer idCiaCurrentRc = proyectoRepository.getProyectoById(idProyecto).getIdCiaRC();
                //setProjectFinalState();
                this.validateResponsableComercial(proyecto);
                if (proyectosDTO.getValidadores() != null) {
                    this.validateResponsableTecnico(proyecto);
                    validadoresService.validateValidadores(proyectosDTO.getValidadores(), idProyecto);
                    equiposTrabajoService.validateEquiposTrabajo(proyectosDTO.getEmpleadosEquipo(), proyecto);
                } else {
                    log.error(LogConstants.LOG_VALIDAR_LIST2, userLoggedIn, idProyecto);
                    throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
                }

                RtEstadosRentabilidad estadoRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(proyectosDTO.getProyecto().getIdProyecto());

                // Si el estado del proyecto se cambia a acuerdo compruebo si el valor de la oferta es nulo
                if (estadoRentabilidad == null) {
                    if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO)) {
                        log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                        throw new IntranetException(OFFER_VALUE_IS_NULL);
                    }
                } else if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO) && estadoRentabilidad.getValorOferta() == null) {
                    log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                    throw new IntranetException(OFFER_VALUE_IS_NULL);
                }

                //Guardar Responsables y validadores
                validadoresService.updateValidadoresProyecto(proyectosDTO.getValidadores(), idProyecto);

                //Empleados equipo de trabajo
                equiposTrabajoService.updateEquipoTrabajo(proyectosDTO.getEmpleadosEquipo(), proyectosDTO.getProyecto().getIdProyecto());

                //Enviar correos a los responsables si corresponde
                if (!idCiaCurrentRt.equals(proyectosDTO.getProyecto().getIdCiaRT())) {
                    Optional<EmEmpleados> rtOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                    if (rtOptional.isPresent()) {
                        emailService.avisoRT(userLoggedIn, rtOptional.get(), proyecto);
                    }
                }
                if (!idCiaCurrentRc.equals(proyectosDTO.getProyecto().getIdCiaRC())) {
                    Optional<EmEmpleados> rcOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRC());
                    if (rcOptional.isPresent()) {
                        emailService.avisoRC(userLoggedIn, rcOptional.get(), proyecto);
                    }
                }
            } catch (Exception e) {
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                throw new IntranetException(e);
            }
        }

        return proyectosDTOList;
    }
    /**
     * Método que comprueba si existe documentación en un proyecto y cambia el estado del mismo, si procede
     *
     * @return proyecto con el estado actualizado
     */
    public PrProyectos comprobarDocumentacion(ProyectosDTO pr,PrProyectos proyecto){
        CtEstadosProyecto estado= new CtEstadosProyecto();
        if(proyecto.getIdEstadoProyecto().equals(PROPUESTA)) {
            if (pr.getOfertas().size() != 0) {
                if (pr.getPedidos().size() != 0) {
                    estado.setIdEstadoProyecto(PEDIDO);
                    proyecto.setIdEstadoProyecto(PEDIDO);
                } else {
                    estado.setIdEstadoProyecto(ACUERDO);
                    proyecto.setIdEstadoProyecto(ACUERDO);
                }
            }
        }
        if(proyecto.getIdEstadoProyecto().equals(ACUERDO)) {
            if (pr.getPedidos().size() != 0) {
                estado.setIdEstadoProyecto(PEDIDO);
                proyecto.setIdEstadoProyecto(PEDIDO);
            }
        }
        proyecto.setEstadoProyecto(estado);
        return proyecto;
    }



    /**
     * Método para obtener la lista de empleados que pueden ser validadores en un proyecto
     *
     * @return lista con los empleados
     */
    public List<EmEmpleados> getEmpleadosCanBeValidators() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_VALIDAR_LIST_EMPLOYEE, userLoggedIn);
        try {
            return empleadosRepository.findEmpleadosCanBeValidators();
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de ids de los proyectos asociados a un RT
     *
     * @return lista con los ids de los proyectos
     */
    public List<Integer> getProjectsIdsByIdRT(Integer idCiaRT) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS, userLoggedIn, idCiaRT);
        this.checkRTPermissions();
        try {
            return proyectoRepository.findIdsProyectoByRT(idCiaRT);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de ids de los empleados asociados a unos proyectos determinados
     *
     * @return lista con los ids de los empleados
     */
    public List<Integer> getAllEmployeesIdsByProjectsIds(List<Integer> projectsIds) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS2, userLoggedIn, projectsIds);
        this.checkRTPermissions();
        try {
            return equiposTrabajoRepository.getEmpleadosByIdProyectos(projectsIds);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de ids de los empleados asociados a unos proyectos determinados
     *
     * @return lista con los ids de los empleados
     */
    public List<EmEmpleados> getAllEmployeesByProjectsIds(List<Integer> projectsIds) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS2, userLoggedIn, projectsIds);
        this.checkRTPermissions();
        try {
            return equiposTrabajoRepository.getEmployeesByProjectsIds(projectsIds);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de los proyectos asociados a un determinado RT
     *
     * @param idCiaRT id del responsable técnico
     * @return lista con los proyectos
     */
    public List<SelectorProyectosDTO> getAllProjectsByIdRT(Integer idCiaRT) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS4, userLoggedIn, idCiaRT);
        this.checkRTPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectoByRT(idCiaRT);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de los proyectos asociados a un determinado RC
     *
     * @param idCiaRC id del responsable técnico
     * @return lista con los proyectos
     */
    public List<SelectorProyectosDTO> getAllProjectsByIdRC(Integer idCiaRC) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS5, userLoggedIn, idCiaRC);
        this.checkRCPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProjectByRC(idCiaRC);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de los proyectos pertenecientes a una UE
     *
     * @param idsUE lista con los ids de las UE
     * @return lista con los proyectos
     */
    public List<SelectorProyectosDTO> getAllProjectsByIdsUE(List<Integer> idsUE) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS6, userLoggedIn, idsUE);
        this.checkDirectorPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectoByUE(idsUE);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Método para obtener la lista de los proyectos asociados a un determinado RC
     *
     * @param idCiaValidador id del validador
     * @return lista con los proyectos
     */
    public List<SelectorProyectosDTO> getAllProjectsByIdValidador(Integer idCiaValidador) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS7, userLoggedIn, idCiaValidador);
        this.checkValidatorPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectosByValidator(idCiaValidador);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<SelectorProyectosDTO> getAllProjectsByIdManager(Integer idCiaManager) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS8, userLoggedIn, idCiaManager);
        this.checkManagerPermissions();

        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectosByManager(idCiaManager);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////

    /**
     * Método para validar al empleado elegido como responsable técnico, debe tener rol de PL y no estar dado de baja
     *
     * @param proyecto el objeto del proyecto al que se va a asignar el empleado, con el idCiaRT del nuevo RT asignado
     * @throws IntranetException si no cumple con alguna de las validaciones
     */
    private void validateResponsableTecnico(@NotNull PrProyectos proyecto)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_VALIDAR_LISTA, userLoggedIn, proyecto.getIdProyecto());
        Date currentDate = Date.valueOf(LocalDate.now());

        if (proyecto.getIdCiaRT() != null) {
            EmEmpleados responsableTecnico = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRT())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            if (responsableTecnico.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null) {
                log.error(LogConstants.LOG_EMPLOYEE_CODE, userLoggedIn,
                        responsableTecnico.getIdCiaEmpleado());
                throw new IntranetException(PROJECT_RT_HAS_NO_ROLE);
            } else if (responsableTecnico.getFechaBajaCia() != null && responsableTecnico.getFechaBajaCia().getTime()
                    < currentDate.getTime()) {
                log.error(LogConstants.LOG_EMPLOYEE_CODE2,
                        userLoggedIn, responsableTecnico.getIdCiaEmpleado(), proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_RT_IS_DISCHARGED);
            }
        } else {
            log.error(LogConstants.LOG_RT_NULL, userLoggedIn);
            throw new IntranetException(PROJECT_RT_IS_NULL);
        }
    }

    /**
     * Método para validar al empleado elegido como responsable comercial, debe tener rol de RC y no estar dado de baja
     *
     * @param proyecto el objeto del proyecto al que se va a asignar el empleado, con el idCiaRC del nuevo RT asignado
     * @throws IntranetException si no cumple con alguna de las validaciones
     */
    private void validateResponsableComercial(@NotNull PrProyectos proyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_VALIDAR_RC, userLoggedIn, proyecto.getIdProyecto());
        Date currentDate = Date.valueOf(LocalDate.now());

        if (proyecto.getIdCiaRC() != null) {
            EmEmpleados responsableComercial = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRC())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            if (responsableComercial.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null) {
                log.error(LogConstants.LOG_VALIDAR_RC2, userLoggedIn,
                        responsableComercial.getIdCiaEmpleado());
                throw new IntranetException(PROJECT_RC_HAS_NO_ROLE);
            } else if (responsableComercial.getFechaBajaCia() != null && responsableComercial.getFechaBajaCia().getTime()
                    < currentDate.getTime()) {
                log.error(LogConstants.LOG_VALIDAR_RC3,
                        userLoggedIn, responsableComercial.getIdCiaEmpleado(), proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_RC_IS_DISCHARGED);
            }
        } else {
            log.error(LogConstants.LOG_RC_NULL, userLoggedIn);
            throw new IntranetException(PROJECT_RC_IS_NULL);
        }
    }

    private void validateProject(ProyectosDTO proyectosDTO) throws IntranetException {

        Integer idProyecto = proyectosDTO.getProyecto().getIdProyecto();
        String nombre = proyectosDTO.getProyecto().getNombre();
        Date fechaInicio = proyectosDTO.getProyecto().getFechaInicio();
        Date fechaFin = proyectosDTO.getProyecto().getFechaFin();
        Date fechaGarantia = proyectosDTO.getProyecto().getFechaGarantia();
        Integer idProyectoPadre = proyectosDTO.getProyecto().getIdProyectoPadre();
        Calendar date = Calendar.getInstance();
        Calendar dateAux = Calendar.getInstance();
        dateAux.set(date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DATE), 0, 0, 0);
        java.util.Date now = dateAux.getTime();
        PrProyectos proyectoAux;

        if (idProyecto == null) {
            if (nombre == null) {
                log.error(LogConstants.LOG_NOMBRE_NULL,
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(NAME_NULL);
            } else {   // Check project not exist already
                proyectoAux = proyectoRepository.findProyectoByNombre(nombre);
                if (proyectoAux != null) {
                    log.error(LogConstants.LOG_NOMBRE_PROYECTO,
                            SecurityUtils.getCurrentUserLogin(), proyectoAux.getNombre(), IntranetException.class.getSimpleName());
                    throw new IntranetException(PROJECT_ALREADY_EXISTS);
                }
            }
        }

        if (proyectosDTO.getProyecto().getIdCliente() == null) {
            log.error(LogConstants.LOG_IDCLIENTE_NULL,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(CLIENT_NULL);
        }
        if (idProyecto != null && idProyecto.equals(idProyectoPadre)) {
            log.error(LogConstants.LOG_FATHER_PROJECT,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FATHER_PROJECT_NULL);
        }
        if (clienteRepository.findByIdCliente(proyectosDTO.getProyecto().getIdCliente()) == null) {
            log.error(LogConstants.LOG_IDCLIENTE_NOTVALIDE,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(INVALID_ID_CLIENT);
        }
        if (proyectosDTO.getProyecto().getIdEstadoProyecto() == null) {
            log.error(LogConstants.LOG_STATEPROYECTO_NULL,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ESTADOS_PROYECTO_NOT_FOUND);
        }
        if (proyectosDTO.getProyecto().getLugar() == null) {
            log.error(LogConstants.LOG_PLACE_NULL,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(PLACE_NULL);
        }
        if (proyectosDTO.getProyecto().getIdTipoProyecto() == null) {
            log.error(LogConstants.LOG_VALID_IDPROJECT,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(INVALID_ID_PROJECT_TYPE);
        }
        if (proyectosDTO.getProyecto().getIdTipoDesarrollo() == null) {
            log.error(LogConstants.LOG_IDDEVELOP,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ID_TIPO_DESARROLLO_NULL);
        }
        if (proyectosDTO.getProyecto().getIdUnidadEjecucion() == null) {
            log.error(LogConstants.LOG_VALID_EJECUTION,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(INVALID_EXECUTION_UNIT);
        }
        if (proyectosDTO.getProyecto().getIdTipoGestorDocumental() == null) {
            log.error(LogConstants.LOG_VALID_DOCUMENTATION,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(DOCUMENTAL_GESTOR_TYPE_NULL);
        }

        //Validación fechas
        if (fechaFin != null) {
            if ((fechaFin.before(now)) && (fechaInicio.getTime() >= now.getTime())) {
                log.error(LogConstants.LOG_VALID_FECHAFIN,
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(INVALID_END_DATENOW);
            }
            if (fechaFin.before(fechaInicio)) {
                log.error(LogConstants.LOG_VALID_FECHAFIN2,
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(INVALID_END_DATE);
            }
        }
        if ((fechaInicio != null && idProyecto == null && fechaFin != null) && fechaInicio.after(fechaFin)) {
            log.error(LogConstants.LOG_VALID_FECHAINICIO,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_INITIAL_DATE);


        }
        if (fechaGarantia != null && fechaFin != null && fechaGarantia.before(fechaFin)) {
            log.error(LogConstants.LOG_VALID_FECHAGARANTIA,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_FINAL_DATE);
        }

        validateParamLength(proyectosDTO);
        validateSpecialCharacters(proyectosDTO);
        validateReservedNames(proyectosDTO);
    }

    private void validateParamLength(ProyectosDTO proyectosDTO) throws IntranetException {

        if (proyectosDTO.getProyecto().getNombre() != null && proyectosDTO.getProyecto().getNombre().length() > 125) {
            log.error(LogConstants.LOG_VALID_NOMBRE,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
        if (proyectosDTO.getProyecto().getObservaciones() != null && proyectosDTO.getProyecto().getObservaciones().length() > 300) {
            log.error(LogConstants.LOG_VALID_OBSERVACIONES,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    private void validateSpecialCharacters(ProyectosDTO proyectosDTO) throws IntranetException {
        final String REGEX = "^[^\\s\\/\\\\?%*:|\"<>.,;=\\xe5\\xff\\x00-\\x1f\\x7f][^\\/\\\\?%*:|\"<>\\x00-\\x1f\\x7f]*[^\\s\\/\\\\?%*:|\"<>.,;=\\x00-\\x1f\\x7f]+$";
        String nombre = proyectosDTO.getProyecto().getNombre();

        final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher MATCHER = PATTERN.matcher(nombre);

        if (!MATCHER.find()) {
            log.error(LogConstants.LOG_VALID_NOMBRE2,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(SPECIAL_CHARACTERS);
        }
    }

    private void validateReservedNames(ProyectosDTO proyectosDTO) throws IntranetException {
        final String regex = "^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*$|^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*\\.+.*$";
        String nombre = proyectosDTO.getProyecto().getNombre();

        final Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        final Matcher matcher = pattern.matcher(nombre);

        if (matcher.find()) {
            log.error(LogConstants.LOG_VALID_NOMBRE3,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(RESERVED_NAMES);
        }
    }

    /**
     * Método para obtener los proyectos hijos de un proyecto
     */
    @Override
    public List<PrProyectos> getHijos(Integer idProyecto) throws IntranetException {
        log.info(LogConstants.LOG_VALID_PROYECTOSHIJOS, SecurityUtils.getCurrentUserLogin(), idProyecto);
        return proyectoRepository.getProyectosHijosCompletos(idProyecto);
    }

    /**
     * Método para comprobar si el empleado tiene rol de RT o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de RT ni de administrador
     */
    private void checkRTPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_JEFE_PROYECTO.getNombre()))
                && SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_ADMIN.getNombre()))) {
            log.error(LogConstants.LOG_NOT_RT_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el usuario tiene rol de responsable comercial
     **/
    private void checkRCPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_RESP_COMERCIAL.getNombre()))) {
            log.error(LogConstants.LOG_NOT_RC_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de director o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkDirectorPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (SecurityUtils.getCurrentUser().getAuthorities().stream().filter(
                rol -> rol.getAuthority().equals(ROLE_DIRECTOR.getNombre())).findAny().orElse(null) == null
                && SecurityUtils.getCurrentUser().getAuthorities().stream().filter(
                rol -> rol.getAuthority().equals(ROLE_ADMIN.getNombre())).findAny().orElse(null) == null) {
            log.error(LogConstants.LOG_NOT_ADMIN_MAN_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    private void checkValidatorPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_VALIDADOR.getNombre()))
                && SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_ADMIN.getNombre()))) {
            log.error(LogConstants.LOG_NOT_PL_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de manager
     *
     * @throws IntranetException cuando no tiene permisos de manager
     */
    private void checkManagerPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_MANAGER.getNombre()))
                && SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_ADMIN.getNombre()))) {
            log.error(LogConstants.LOG_WITHOUT_MANAGER_OR_ADMIN_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Establece un proyecto como finalizado una vez haya pasado la fecha fin del mismo
     */

    @Scheduled(cron = "${proyectos.comprobar.fechaFin}")
   public void setProjectFinalState() {
        log.info(LogConstants.LOG_CRON2, Constants.USER_LOGGED);

        try { //Acceder a todos los proyectos y actualizar
            LocalDate today = LocalDate.now();
            Date sqlToday = Date.valueOf(today);

            List<PrProyectos> listaProyectos = proyectoRepository.getAllActiveProjects();

            for (PrProyectos proyecto : listaProyectos) {
                if (proyecto.getFechaFin() != null && proyecto.getFechaFin().before(sqlToday)) {
                    proyectoRepository.projectFinished(proyecto.getIdProyecto(), Constants.FINALIZADA);
                    log.info(LogConstants.LOG_CRON, Constants.USER_LOGGED);
                }
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, ProyectosCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
        }
    }

}

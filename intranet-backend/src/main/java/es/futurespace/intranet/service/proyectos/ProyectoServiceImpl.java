package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.FichaProyectoDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.ErroresEnum;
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
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.GenericServiceImpl;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import javax.persistence.EntityManager;
import javax.validation.constraints.NotNull;
import java.lang.reflect.InvocationTargetException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static es.futurespace.intranet.exception.ErroresEnum.*;
import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
public class ProyectoServiceImpl extends GenericServiceImpl<PrProyectos, ProyectoRepository>
        implements ProyectoService {

    // Constant class
    private static final Logger log = LogManager.getLogger(ProyectoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final Integer PEDIDO = 6;
    private static final Integer PROPUESTA = 3;
    private static final Integer ACUERDO = 4;
    private static final Integer PERDIDA = 5;
    private static final Integer CIERRE = 7;
    private static final Integer FINALIZADA = 351;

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
        super(proyectoRepository, entityManager);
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
        log.info("[{}] - Getting proyecto with code {}", usserLogged,
                idProyecto);

        ProyectosDTO proyectosDTO = new ProyectosDTO();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();

        //Datos del proyecto
        PrProyectos pr = proyectoRepository.findProyectoById(idProyecto);

        List<Integer> rolesUser = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(empleadoLogged.getIdCiaEmpleado());

        if (rolesUser.contains(ROLE_ADMIN.getIdRol()) || rolesUser.contains(ROLE_DIRECTOR.getIdRol()) || rolesUser.contains(ROLE_USER.getIdRol())
                || empleadoLogged.getIdCiaEmpleado().equals(pr.getIdCiaRT()) || empleadoLogged.getIdCiaEmpleado().equals(pr.getIdCiaRC()) ||
                empleadoLogged.getIdCiaEmpleado().equals(pr.getUnidadEjecucion().getIdCiaPM())) {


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
                empleado.setFechaInicio(et.getFechaInicio() != null ? this.formatDate(et.getFechaInicio()) : "");
                empleado.setFechaFin(et.getFechaFin() != null ? this.formatDate(et.getFechaFin()) : "");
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
        log.info("[{}] - Getting proyecto with code {}", usserLogged, idProyecto);
        return proyectoRepository.findProyectoInfoIAById(idProyecto);
    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public ProyectosDTO createProyectoDTO(ProyectosDTO proyectosDTO) throws IntranetException, MessagingException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] createProyecto", userLoggedIn);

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
                equiposTrabajoService.validateEquiposTrabajo(proyectosDTO.getEmpleadosEquipo(), proyecto);
            } else {
                log.error("[{}] - Validators list can not be null for new project", userLoggedIn);
                throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
            }

            // Guardar proyecto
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

            // Obtener datos de RT y RC
            EmEmpleados responsableTecnico = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
            EmEmpleados responsableComercial = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRC());

            //Enviar correo a los responsables
            emailService.avisoRT(userLoggedIn, responsableTecnico, proyectoCreado);
            emailService.avisoRC(userLoggedIn, responsableComercial, proyectoCreado);
            return proyectosDTO;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public List<ProyectosDTO> createProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException, MessagingException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Crea Proyectos", userLoggedIn);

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
                    log.error("[{}] - Validators list can not be null for new project", userLoggedIn);
                    throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
                }

                // Guardar proyecto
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

                // Obtener datos de RT y RC
                EmEmpleados responsableTecnico = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                EmEmpleados responsableComercial = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRC());

                //Enviar correo a los responsables
                emailService.avisoRT(userLoggedIn, responsableTecnico, proyectoCreado);
                emailService.avisoRC(userLoggedIn, responsableComercial, proyectoCreado);

            } catch (Exception e) {
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
                throw e;
            }
        }
        return proyectosDTOList;
    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public ProyectosDTO updateProyectoDTO(Integer idProyecto, ProyectosDTO proyectosDTO) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        //Empleado logueado
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        //Lista de roles del empleado
        List<Integer> rolesUser = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(empleadoLogged.getIdCiaEmpleado());

        log.info("[{}] updateProyecto", userLoggedIn);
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
                log.error("[{}] - Validators list can not be null for project with code {}", userLoggedIn, idProyecto);
                throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
            }

            RtEstadosRentabilidad estadoRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(proyectosDTO.getProyecto().getIdProyecto());

            // Si el estado del proyecto se cambia a acuerdo compruebo si el valor de la oferta es nulo
            if (estadoRentabilidad == null) {
                if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO)) {
                    log.error("[{}] - Project state can not be agreement if offer value is null {}", userLoggedIn, idProyecto);
                    throw new IntranetException(OFFER_VALUE_IS_NULL);
                }
            } else if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO) && estadoRentabilidad.getValorOferta() == null) {
                log.error("[{}] - Project state can not be agreement if offer value is null {}", userLoggedIn, idProyecto);
                throw new IntranetException(OFFER_VALUE_IS_NULL);
            }

            //Verificación de que el proyecto no lo puede mover a un estado anterior un empleado que no sea Admin
            if (!rolesUser.contains(ROLE_ADMIN.getIdRol())) {//En el caso de que no sea Admin
                if (proyectoBeforeUpdate.getIdEstadoProyecto() > proyecto.getIdEstadoProyecto()) {
                    log.error("[{}] - Project state can not move back if the user logged is not an admin {}", userLoggedIn, idProyecto);
                    throw new IntranetException(USER_HAVE_NOT_PERMISSION);
                }
                if (//Validación de posibles cambios de estado anterior y actual
                        proyectoBeforeUpdate.getIdEstadoProyecto().equals(PROPUESTA) && proyecto.getIdEstadoProyecto().equals(FINALIZADA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(ACUERDO) && proyecto.getIdEstadoProyecto().equals(FINALIZADA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(ACUERDO) && proyecto.getIdEstadoProyecto().equals(PERDIDA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(ACUERDO) && proyecto.getIdEstadoProyecto().equals(CIERRE) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PEDIDO) && proyecto.getIdEstadoProyecto().equals(PERDIDA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PEDIDO) && proyecto.getIdEstadoProyecto().equals(CIERRE) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(FINALIZADA) && proyecto.getIdEstadoProyecto().equals(CIERRE) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(FINALIZADA) && proyecto.getIdEstadoProyecto().equals(PERDIDA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(CIERRE) && proyecto.getIdEstadoProyecto().equals(FINALIZADA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PERDIDA) && proyecto.getIdEstadoProyecto().equals(FINALIZADA) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(CIERRE) && proyecto.getIdEstadoProyecto().equals(PEDIDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PERDIDA) && proyecto.getIdEstadoProyecto().equals(PEDIDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(CIERRE) && proyecto.getIdEstadoProyecto().equals(ACUERDO) ||
                                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PERDIDA) && proyecto.getIdEstadoProyecto().equals(ACUERDO)) {

                    log.error("[{}] - Project state can not move without respecting the flow project states diagram {}", userLoggedIn, idProyecto);

                    throw new IntranetException(RESPECT_FLOW_STATE_DIAGRAM);
                }
            }


            //Guardar Proyecto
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
                EmEmpleados rt = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                emailService.avisoRT(userLoggedIn, rt, proyecto);
            }
            if (!idCiaCurrentRc.equals(proyectosDTO.getProyecto().getIdCiaRC())) {
                EmEmpleados rc = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRC());
                emailService.avisoRC(userLoggedIn, rc, proyecto);
            }
            return proyectosDTO;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public List<ProyectosDTO> updateProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException, MessagingException, InvocationTargetException, IllegalAccessException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] updateProyectos", userLoggedIn);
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

                this.validateResponsableComercial(proyecto);
                if (proyectosDTO.getValidadores() != null) {
                    this.validateResponsableTecnico(proyecto);
                    validadoresService.validateValidadores(proyectosDTO.getValidadores(), idProyecto);
                    equiposTrabajoService.validateEquiposTrabajo(proyectosDTO.getEmpleadosEquipo(), proyecto);
                } else {
                    log.error("[{}] - Validators list can not be null for project with code {}", userLoggedIn, idProyecto);
                    throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
                }

                RtEstadosRentabilidad estadoRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(proyectosDTO.getProyecto().getIdProyecto());

                // Si el estado del proyecto se cambia a acuerdo compruebo si el valor de la oferta es nulo
                if (estadoRentabilidad == null) {
                    if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO)) {
                        log.error("[{}] - Project state can not be agreement if offer value is null {}", userLoggedIn, idProyecto);
                        throw new IntranetException(OFFER_VALUE_IS_NULL);
                    }
                } else if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO) && estadoRentabilidad.getValorOferta() == null) {
                    log.error("[{}] - Project state can not be agreement if offer value is null {}", userLoggedIn, idProyecto);
                    throw new IntranetException(OFFER_VALUE_IS_NULL);
                }

                //Guardar Proyecto
                super.updateObject(proyecto);

                //Guardar Responsables y validadores
                validadoresService.updateValidadoresProyecto(proyectosDTO.getValidadores(), idProyecto);

                //Equipos de trabajo
                //equiposTrabajoService.updateEquipoTrabajo(proyectosDTO.getEquiposTrabajo(), proyectosDTO.getProyecto().getIdProyecto());

                //Empleados equipo de trabajo
                equiposTrabajoService.updateEquipoTrabajo(proyectosDTO.getEmpleadosEquipo(), proyectosDTO.getProyecto().getIdProyecto());

                //Gestionar Documentación


                //Enviar correos a los responsables si corresponde
                if (!idCiaCurrentRt.equals(proyectosDTO.getProyecto().getIdCiaRT())) {
                    EmEmpleados rt = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                    emailService.avisoRT(userLoggedIn, rt, proyecto);
                }
                if (!idCiaCurrentRc.equals(proyectosDTO.getProyecto().getIdCiaRC())) {
                    EmEmpleados rc = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRC());
                    emailService.avisoRC(userLoggedIn, rc, proyecto);
                }
            } catch (Exception e) {
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
                throw e;
            }
        }
        return proyectosDTOList;
    }

    /**
     * Método para obtener la lista de empleados que pueden ser validadores en un proyecto
     *
     * @return lista con los empleados
     */
    public List<EmEmpleados> getEmpleadosCanBeValidators() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Getting list of employees that can be validators", userLoggedIn);
        try {
            return empleadosRepository.findEmpleadosCanBeValidators();
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para saber si el usuario tiene el rol de ADMIN
     *
     * @return un empleado
     */
    public EmEmpleados getAdminUser() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            //Guarda el usuario si es ADMIN o DIRECTOR
            List<Integer> rolesUser = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(SecurityUtils.getCurrentUser().getIdCiaEmpleado());
            if (rolesUser.contains(ROLE_ADMIN.getIdRol())) {
                return empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getIdCiaEmpleado());

            } else {
                return null;
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] - Getting list of projects ids where idCiaRT is: {}", userLoggedIn, idCiaRT);
        this.checkRTPermissions();
        try {
            return proyectoRepository.findIdsProyectoByRT(idCiaRT);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] - Getting list of employees ids assigned to projects: {}", userLoggedIn, projectsIds);
        this.checkRTPermissions();
        try {
            return equiposTrabajoRepository.getEmployeesIdsByProjectsIds(projectsIds);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] - Getting list of employees ids assigned to projects: {}", userLoggedIn, projectsIds);
        this.checkRTPermissions();
        try {
            return equiposTrabajoRepository.getEmployeesByProjectsIds(projectsIds);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para obtener los RTs de los proyectos identificados por su id.
     *
     * @return lista con los RTs.
     */
    public List<EmEmpleados> getRTsByIdProjects(List<Integer> projectsIds) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Getting list of RTs assigned to projects: {}", userLoggedIn, projectsIds);
        this.checkDirectorPermissions();
        try {
            return proyectoRepository.getRTsByIdProjectsLimited(projectsIds);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para obtener los RCs de los proyectos identificados por su id.
     *
     * @return lista con los RTs.
     */
    public List<EmEmpleados> getRCsByIdProjects(List<Integer> projectsIds) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Getting list of RTs assigned to projects: {}", userLoggedIn, projectsIds);
        this.checkDirectorPermissions();
        try {
            return proyectoRepository.getRCsByIdProjectsLimited(projectsIds);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] - Getting list of projects where idCiaRT is: {}", userLoggedIn, idCiaRT);
        this.checkRTPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectoByRT(idCiaRT);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] - Getting list of projects where idCiaRC is: {}", userLoggedIn, idCiaRC);
        this.checkRCPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProjectByRC(idCiaRC);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] - Getting list of projects where idUEs are: {}", userLoggedIn, idsUE);
        this.checkDirectorPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectoByUE(idsUE);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] - Getting list of projects where idCiaValidador is: {}", userLoggedIn, idCiaValidador);
        this.checkValidatorPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectosByValidator(idCiaValidador);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<SelectorProyectosDTO> getAllProjectsByIdManager(Integer idCiaManager) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Getting list of projects where idCiaManager is: {}", userLoggedIn, idCiaManager);
        this.checkManagerPermissions();

        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectosByManager(idCiaManager);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] - Started validation of RT for project with code {}", userLoggedIn, proyecto.getIdProyecto());
        EmEmpleados responsableTecnico;
        Date currentDate = Date.valueOf(LocalDate.now());

        if (proyecto.getIdCiaRT() != null) {
            responsableTecnico = empleadosRepository.findByIdCiaEmpleado(
                    proyecto.getIdCiaRT());
            if (responsableTecnico.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null) {
                log.error("[{}] - Employee with code {} assigned as RT has not project leader role", userLoggedIn,
                        responsableTecnico.getIdCiaEmpleado());
                throw new IntranetException(PROJECT_RT_HAS_NO_ROLE);
            } else if (responsableTecnico.getFechaBajaCia() != null && responsableTecnico.getFechaBajaCia().getTime()
                    < currentDate.getTime()) {
                log.error("[{}] - Employee with code {} has been discharged an can not be RT for project {}",
                        userLoggedIn, responsableTecnico.getIdCiaEmpleado(), proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_RT_IS_DISCHARGED);
            }
        } else {
            log.error("[{}] - RT can not be null", userLoggedIn);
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
        log.info("[{}] - Started validation of RC for project with code {}", userLoggedIn, proyecto.getIdProyecto());
        EmEmpleados responsableComercial;
        Date currentDate = Date.valueOf(LocalDate.now());

        if (proyecto.getIdCiaRC() != null) {
            responsableComercial = empleadosRepository.findByIdCiaEmpleado(
                    proyecto.getIdCiaRC());
            if (responsableComercial.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null) {
                log.error("[{}] - Employee with code {} assigned as RC has not commercial manager role", userLoggedIn,
                        responsableComercial.getIdCiaEmpleado());
                throw new IntranetException(PROJECT_RC_HAS_NO_ROLE);
            } else if (responsableComercial.getFechaBajaCia() != null && responsableComercial.getFechaBajaCia().getTime()
                    < currentDate.getTime()) {
                log.error("[{}] - Employee with code {} has been discharged an can not be RC for project {}",
                        userLoggedIn, responsableComercial.getIdCiaEmpleado(), proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_RC_IS_DISCHARGED);
            }
        } else {
            log.error("[{}] - RC can not be null", userLoggedIn);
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
                log.error("[{}] El campo nombre no puede ser null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(NAME_NULL);
            } else {   // Check project not exist already
                proyectoAux = proyectoRepository.findProyectoByNombre(nombre);
                if (proyectoAux != null) {
                    log.error("[{}] Proyecto con nombre {} ya existe. Lanzando {}",
                            SecurityUtils.getCurrentUserLogin(), proyectoAux.getNombre(), IntranetException.class.getSimpleName());
                    throw new IntranetException(PROJECT_ALREADY_EXISTS);
                }
            }
        }

        if (proyectosDTO.getProyecto().getIdCliente() == null) {
            log.error("[{}] idClient null. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(CLIENT_NULL);
        }
        if (idProyecto != null && idProyecto.equals(idProyectoPadre)) {
            log.error("[{}] Father project cannot be itself. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FATHER_PROJECT_NULL);
        }
        if (clienteRepository.findByIdCliente(proyectosDTO.getProyecto().getIdCliente()) == null) {
            log.error("[{}] idCliente not valid. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(INVALID_ID_CLIENT);
        }
        if (proyectosDTO.getProyecto().getIdEstadoProyecto() == null) {
            log.error("[{}] StateProyect null. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ESTADOS_PROYECTO_NOT_FOUND);
        }
        if (proyectosDTO.getProyecto().getLugar() == null) {
            log.error("[{}]  Place null. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(PLACE_NULL);
        }
        if (proyectosDTO.getProyecto().getIdTipoProyecto() == null) {
            log.error("[{}] Id project not valid. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(INVALID_ID_PROJECT_TYPE);
        }
        if (proyectosDTO.getProyecto().getIdTipoDesarrollo() == null) {
            log.error("[{}] Id Develop type null. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ID_TIPO_DESARROLLO_NULL);
        }
        if (proyectosDTO.getProyecto().getIdUnidadEjecucion() == null) {
            log.error("[{}] Invalid ejecution unit. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(INVALID_EXECUTION_UNIT);
        }
        if (proyectosDTO.getProyecto().getIdTipoGestorDocumental() == null) {
            log.error("[{}] Documentation null. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(DOCUMENTAL_GESTOR_TYPE_NULL);
        }

        //Validación fechas
        if (fechaFin != null) {
            if ((fechaFin.before(now)) && (fechaInicio.getTime() >= now.getTime())) {
                log.error("[{}] La fecha fin no puede ser anterior a la fecha actual. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(INVALID_END_DATENOW);
            }
            if (fechaFin.before(fechaInicio)) {
                log.error("[{}] La fecha fin no puede ser anterior a la fecha de inicio. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(INVALID_END_DATE);
            }
        }
        if ((fechaInicio != null && idProyecto == null && fechaFin != null) && fechaInicio.after(fechaFin)) {
            log.error("[{}] La fecha de inicio no puede ser posterior a la fecha fin. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_INITIAL_DATE);


        }
        if (fechaGarantia != null && fechaFin != null && fechaGarantia.before(fechaFin)) {
            log.error("[{}] La fecha de garantía no puede ser anterior a la fecha fin. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_FINAL_DATE);
        }

        validateParamLength(proyectosDTO);
        validateSpecialCharacters(proyectosDTO);
        validateReservedNames(proyectosDTO);
    }

    private void validateParamLength(ProyectosDTO proyectosDTO) throws IntranetException {

        if (proyectosDTO.getProyecto().getNombre() != null && proyectosDTO.getProyecto().getNombre().length() > 125) {
            log.error("[{}] El campo nombre del proyecto no puede exceder 125 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
        if (proyectosDTO.getProyecto().getObservaciones() != null && proyectosDTO.getProyecto().getObservaciones().length() > 300) {
            log.error("[{}] El campo observaciones del proyecto no puede exceder 300 caracteres. Lanzando {}",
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
            log.error("[{}] El campo nombre del proyecto no puede contener caracteres especiales. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(SPECIAL_CHARACTERS);
        }
    }

    private void validateReservedNames(ProyectosDTO proyectosDTO) throws IntranetException {
        final String REGEX = "^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*$|^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*\\.+.*$";
        String nombre = proyectosDTO.getProyecto().getNombre();

        final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);
        final Matcher MATCHER = PATTERN.matcher(nombre);

        if (MATCHER.find()) {
            log.error("[{}] El campo nombre del proyecto no puede tener un nombre reservado. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(RESERVED_NAMES);
        }
    }

    /**
     * Método para obtener los proyectos hijos de un proyecto
     */
    @Override
    public List<PrProyectos> getHijos(Integer idProyecto) {
        log.info("[{}] se están obteniendo los proyectos hijos del proyecto ({})", SecurityUtils.getCurrentUserLogin(), idProyecto);
        return proyectoRepository.getProyectosHijosCompletos(idProyecto);
    }

    /**
     * Método para comprobar si el empleado tiene rol de RT o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de RT ni de administrador
     */
    private void checkRTPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not RT role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el usuario tiene rol de responsable comercial
     **/
    private void checkRCPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not RC role", userLoggedIn);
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
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not manager role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    private void checkValidatorPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_VALIDADOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not PL role or validator role or admin role", userLoggedIn);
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
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_MANAGER.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not manager role or admin role ", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para formatear las fechas
     **/
    private String formatDate(Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        String result = formato.format(fecha);
        return result;
    }

    /**
     * Método para llamar a búsqueda por especificaciones
     **/
    public Page<PrProyectos> findAllBySpecification(String search, Pageable page) {
        return super.findAllBySpecification(search, page);
    }
}

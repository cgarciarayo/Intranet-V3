package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.excel.EmpleadosPorManagerExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.fichajes.AcTipoProcedenciaRepository;
import es.futurespace.intranet.repository.fichajes.GestionTarjetasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.repository.solicitudes.SolicitudesSobreesfuerzoRepository;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.service.vacaciones.VacacionesService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.EmpleadoConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.constants.TarjetasConstants;
import es.futurespace.intranet.utils.empleados.EmpleadosUtil;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.ModelAndView;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.Constants.USER_LOGGED;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;
import static es.futurespace.intranet.utils.enums.EstadoVacacionesEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
@Log4j2
public class EmpleadosServiceImpl implements EmpleadosService {

    private final AuthenticationFacade principal;
    private final EmpleadosRepository empleadosRepository;
    private final ProyectoRepository proyectoRepository;
    private final CalendarioVacacionesRepository calendarioVacacionesRepository;
    private final RolesService rolesService;
    private final EmpleadosPorManagerExcelView empleadosDeManagerExcelView;
    private final ValidadoresRepository validadoresRepository;
    private final SolicitudesVacacionesRepository solicitudesVacacionesRepository;
    private final EquiposTrabajoRepository equiposTrabajoRepository;
    private final GestionTarjetasService gestionTarjetasService;
    private final RolesEmpleadoRepository rolesEmpleadoRepository;
    private final VacacionesService vacacionesService;
    private final EmailService emailService;
    private final ProyectoService proyectoService;
    private final PeriodosVacacionesRepository periodosVacacionesRepository;
    private final AcTipoProcedenciaRepository acTipoProcedenciaRepository;
    private final GestionTarjetasRepository gestionTarjetasRepository;
    private final SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository;

    public EmpleadosServiceImpl(
            AuthenticationFacade principal,
            EmpleadosRepository empleadosRepository,
            EmailService emailService,
            RolesService rolesService,
            EmpleadosPorManagerExcelView empleadosDeManagerExcelView,
            SolicitudesVacacionesRepository solicitudesVacacionesRepository,
            GestionTarjetasService gestionTarjetasService,
            RolesEmpleadoRepository rolesEmpleadoRepository,
            @Lazy ProyectoService proyectoService,
            ProyectoRepository proyectoRepository,
            CalendarioVacacionesRepository calendarioVacacionesRepository,
            ValidadoresRepository validadoresRepository,
            EquiposTrabajoRepository equiposTrabajoRepository,
            @Lazy VacacionesService vacacionesService,
            PeriodosVacacionesRepository periodosVacacionesRepository,
            AcTipoProcedenciaRepository acTipoProcedenciaRepository, GestionTarjetasRepository gestionTarjetasRepository,
            SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository) {
        this.principal = principal;
        this.empleadosRepository = empleadosRepository;
        this.rolesService = rolesService;
        this.empleadosDeManagerExcelView = empleadosDeManagerExcelView;
        this.solicitudesVacacionesRepository = solicitudesVacacionesRepository;
        this.gestionTarjetasService = gestionTarjetasService;
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;
        this.proyectoService = proyectoService;
        this.proyectoRepository = proyectoRepository;
        this.calendarioVacacionesRepository = calendarioVacacionesRepository;
        this.validadoresRepository = validadoresRepository;
        this.equiposTrabajoRepository = equiposTrabajoRepository;
        this.emailService=emailService;
        this.vacacionesService=vacacionesService;
        this.periodosVacacionesRepository = periodosVacacionesRepository;
        this.acTipoProcedenciaRepository = acTipoProcedenciaRepository;
        this.gestionTarjetasRepository = gestionTarjetasRepository;
        this.solicitudesSobreesfuerzoRepository = solicitudesSobreesfuerzoRepository;
    }

    /**
     * Método que obtiene la lista de empleados activos o no activos dependiendo se la vista*
     * (*) En caso de que la llamada se haga desde una vista diferente al panel de "mantenimiento de empleados",
     * los datos que se mandan de un empleado son: idCia, nombre, apellidos e email
     *
     * @param active     indica si se deben mostrar solo los activos
     * @param originView indica desde que vista se realiza la petición para, en función de esta, mandar los datos
     *                   de los empleados capados o no.
     * @return devuelve una lista de empleados según las condiciones de la petición
     */
    public List<EmEmpleados> getAllEmployees(boolean active, String originView) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<EmEmpleados> empleados;

        try {
            // Obtiene los empleados activos desde la vista de mantenimiento "Empleados"
            if (active && originView.equals(Constants.EMPLEADOS)) {
                empleados = empleadosRepository.getAllActiveEmployeesLimitedViewEmpleados();

                // Obtiene los empleados activos con campos campados desde cualquier otra vista
            } else if (active) {
                empleados = empleadosRepository.getAllActiveEmployeesLimited();

                // Obtiene todos los empleados, activos y no activos
            } else {
                empleados = empleadosRepository.getAllEmployeesLimited();
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
        return empleados;
    }

    /**
     * Método para obtener un empleado a partir de su idCia
     *
     * @param idCiaEmpleado idCia del empleado que se quieres obtener
     * @return devuelve el empleado solicitado
     */
    public EmEmpleados findEmpleadoByIdCia(Integer idCiaEmpleado) throws IntranetException {
        return empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
    }

    /**
     * Método para obtener un listado de empleados a partir de sus idCia
     *
     * @param empleadosIds lista de idsCia de los empleados que se quieren obtener
     * @return devuelve el listado de empleados solicitado
     */
    public List<EmEmpleados> findEmpleadosByIdsCia(List<Integer> empleadosIds) {

        List<EmEmpleados> empleados = new ArrayList<>();

        try {
            if (empleadosIds != null) {
                empleados = empleadosRepository.getAllEmployeesByIdCia(empleadosIds);
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_LIST,USER_LOGGED,e.getMessage());
            throw e;
        }
        return empleados;
    }

    public EmEmpleados obtenerEmpleadoAutenticado() throws IntranetException {
        return empleadosRepository.findByIdCiaEmpleado(principal.getLoggedIdCia())
                .orElseThrow(() -> new IntranetException(ErroresEnum.UNAUTHORIZED));
    }

    /**
     * Método para crear un nuevo empleado.
     *
     * Este método sigue los pasos necesarios para registrar un nuevo empleado en la base de datos,
     * configurar sus datos, asignarle roles por defecto, gestionar su tarjeta de acceso y enviar notificaciones.
     *
     * @param empleado     Objeto con los datos del empleado a crear.
     * @param userUidCia   ID del usuario que realiza la operación.
     * @param userLoggedIn Nombre del usuario que realiza la operación.
     * @return El empleado creado, o `null` si ya existe un empleado con el mismo ID.
     * @throws IntranetException Si ocurre algún error durante el proceso.
     */
    @Transactional
    public EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException {
        try {
            // Validar y preparar el empleado
            boolean isPrepared = validateAndPrepareEmployee(empleado, userUidCia, userLoggedIn);

            if (!isPrepared) {
                String errorMessage = String.format("No se pudo preparar al empleado con ID: %s. Verifique los datos ingresados.", empleado.getIdCiaEmpleado());
                log.warn(errorMessage);
                throw new IntranetException(ErroresEnum.EMPLOYEE_PREPARATION_FAILED);
            }

            if (empleado.getTarjeta() != null) {
                try {
                    // Manejar la sincronización de la tarjeta (si aplica)

                    boolean isCardSynchronized = handleCardSynchronization(empleado, userLoggedIn);

                    if (!isCardSynchronized) {
                        log.warn("Sincronización de tarjeta fallida para el empleado con ID: {}. Continuando con el registro del empleado.", empleado.getIdCiaEmpleado());
                    }
                    gestionTarjetasService.createEmployeeCard(empleado);
                } catch (Exception e) {
                    log.error("Error al sincronizar con Raspberry Pi para el empleado con ID: {}. Detalles: {}", empleado.getIdCiaEmpleado(), e.getMessage());
                }
            } else {
                try {
                    AcTarjetas tarjeta = gestionTarjetasRepository.obtenerTarjetaPorIdCiaEmpleado(empleado.getIdCiaEmpleado());
                    if (tarjeta != null) {
                        gestionTarjetasRepository.delete(tarjeta);
                        log.info("Registro de tarjeta eliminado para el empleado con ID: {}", empleado.getIdCiaEmpleado());
                    }
                } catch (Exception e) {
                    log.error("Error al eliminar el registro de la tarjeta para el empleado con ID: {}", empleado.getIdCiaEmpleado(), e);
                }
            }

            // Calcular los días de vacaciones totales
            calculateVacationDays(empleado);

            // Guardar el empleado en la base de datos
            empleadosRepository.save(empleado);

            // Asignar el rol por defecto
            assignDefaultRoleToEmployee(empleado, userLoggedIn);

            // Notificar eventos relacionados con el empleado
            notifyEmployeeEvents(empleado, userLoggedIn);

            log.info("Empleado creado exitosamente. ID: {}, Usuario: {}", empleado.getIdCiaEmpleado(), userLoggedIn);
            return empleado;

        } catch (IntranetException e) {
            // Relanzar excepciones controladas
            log.error("Error controlado al crear empleado: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            // Capturar errores inesperados
            log.error("Error inesperado al crear empleado: {}", e.getMessage(), e);
            throw new IntranetException(ErroresEnum.UNKNOWN_INTERNAL_ERROR);
        }
    }

    public Integer existsByEmail(String email){
        if (empleadosRepository.existsByEmail(email)){
            return 1;
        }
        return 2;
    }
    /**
     * Valida y prepara los datos del empleado para su creación.
     */
    private boolean validateAndPrepareEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException {
        Integer idCiaNuevoEmpleado = empleado.getIdCiaEmpleado();

        // Validar si el empleado ya existe
        if (empleadosRepository.existsByIdCiaEmpleado(idCiaNuevoEmpleado)) {
            log.warn("El empleado con idCia {} ya existe. No se guardará.", idCiaNuevoEmpleado);
            throw new IntranetException(ErroresEnum.ID_CIA_ALREADY_EXISTS);
        }

        try {
            // Validar y configurar los datos del empleado
            prepareEmployeeForCreation(empleado, userUidCia, userLoggedIn);
            log.info("Empleado validado y preparado exitosamente. ID: {}", idCiaNuevoEmpleado);
            return true;
        } catch (Exception e) {
            log.error("Error al preparar empleado: {}", e.getMessage(), e);
            throw new IntranetException(ErroresEnum.EMPLOYEE_PREPARATION_FAILED);
        }
    }

    /**
     * Maneja la sincronización de la tarjeta del empleado con Raspberry Pi (si aplica).
     *
     * @param empleado      Objeto empleado.
     * @param userLoggedIn  Usuario que realiza la operación.
     * @return `true` si la sincronización fue exitosa, `false` si no había tarjeta.
     * @throws IntranetException Si ocurre un error durante el proceso.
     */
    private boolean handleCardSynchronization(EmEmpleados empleado, String userLoggedIn) throws IntranetException {
        if (empleado.getTarjeta() == null) {
            log.warn("El empleado no tiene una tarjeta asignada. Saltando sincronización. Empleado: {}", empleado.getIdCiaEmpleado());
            return false;
        }

        if (gestionTarjetasService.isCardInUse(empleado.getTarjeta())) {
            log.warn("La tarjeta {} ya está en uso. No se puede asignar al empleado {}", empleado.getTarjeta(), empleado.getIdCiaEmpleado());
            throw new IntranetException(ErroresEnum.CARD_ALREADY_IN_USE);
        }

        String procedenciaNombre = getProcedenciaNombre(empleado.getIdOficina());
        AcTarjetas tarjeta = getAcTarjetas(empleado, empleado.getIdCiaEmpleado(), procedenciaNombre, SecurityUtils.getCurrentUserUidCia());

        try {
            // Crear la tarjeta externa
            AcTarjetas externalUserCard = gestionTarjetasService.createExternalUserCard(tarjeta);
            if (externalUserCard == null || externalUserCard.getTarjeta() == null) {
                log.error("Tarjeta externa inválida para sincronización: {}", externalUserCard);
                throw new IntranetException(ErroresEnum.INVALID_CARD_DATA);
            }
            log.info("Tarjeta externa creada exitosamente: {}", externalUserCard);

            // Sincronizar con Raspberry Pi
            ResponseEntity<String> raspberryResponse = gestionTarjetasService.addCard2RaspBerry(
                    empleado.getIdCiaEmpleado().toString(),
                    externalUserCard.getTarjeta(),
                    externalUserCard.getProcedencia(),
                    userLoggedIn
            );

            if (!raspberryResponse.getStatusCode().is2xxSuccessful()) {
                log.error("Error al sincronizar tarjeta con Raspberry Pi. Respuesta: {}", raspberryResponse);
                throw new IntranetException(ErroresEnum.ACCESS_CONTROL_FAILED_REQUEST);
            }

            log.info("Sincronización con Raspberry Pi completada exitosamente para el empleado: {}", empleado.getIdCiaEmpleado());
            return true;

        } catch (HttpClientErrorException e) {
            log.error("Error HTTP al sincronizar tarjeta con Raspberry Pi. Código: {}, Cuerpo: {}",
                    e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new IntranetException(ErroresEnum.ACCESS_CONTROL_FAILED_REQUEST);
        } catch (Exception e) {
            log.error("Error inesperado durante la sincronización de la tarjeta: {}", e.getMessage(), e);
            throw new IntranetException(ErroresEnum.UNKNOWN_INTERNAL_ERROR);
        }
    }

    /**
     * Notifica eventos relacionados con el empleado, como la asignación de roles o las vacaciones.
     */
    private void notifyEmployeeEvents(EmEmpleados empleado, String userLoggedIn) throws IntranetException, MessagingException {
        // Enviar notificación si las vacaciones pasadas no caducan
        if (empleado.isVacacionesPasadoNoCaducan()) {
            EmEmpleados managerEmpleado = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaManager())
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
            emailService.avisoVacacionesNoCaducan(userLoggedIn, empleado, managerEmpleado);
        }
    }

    private void prepareEmployeeForCreation(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException {
        validateEmployee(empleado, EmpleadoConstants.CREATE, userLoggedIn);
        empleado.setIdCiaUsuarioAlta(userUidCia);
        validateExistingManager(empleado.getIdCiaManager());
        checkMangerOfManager(empleado);
        comprobarCorreo(empleado, userLoggedIn);
        isValidMail(empleado);
    }

    private void calculateVacationDays(EmEmpleados empleado) {
        Integer diasVacacionesPresente = empleado.getDiasVacacionesPresente() != null ? empleado.getDiasVacacionesPresente() : 0;
        Integer diasVacacionesPasado = empleado.getDiasVacacionesPasado() != null ? empleado.getDiasVacacionesPasado() : 0;
        empleado.setDiasVacacionesTotal(diasVacacionesPresente + diasVacacionesPasado);
    }

    private void assignDefaultRoleToEmployee(EmEmpleados empleado, String userLoggedIn) throws IntranetException {
        Integer idRoleRoleUser = 8;
        List<Integer> listaNuevoEmpleado = Collections.singletonList(empleado.getIdCiaEmpleado());
        rolesService.addRoleToEmpleados(idRoleRoleUser, listaNuevoEmpleado, userLoggedIn);
    }

    private static AcTarjetas getAcTarjetas(EmEmpleados empleado, Integer idCiaNuevoEmpleado, String procedenciaNombre, Integer idCiaUsuarioAlta) {
        AcTarjetas acTarjetas = new AcTarjetas();
        acTarjetas.setIdCiaEmpleado(idCiaNuevoEmpleado);
        acTarjetas.setDescripcion("");
        acTarjetas.setProcedencia(procedenciaNombre);
        acTarjetas.setTarjeta(empleado.getTarjeta());
        acTarjetas.setTipoTarjeta(TarjetasConstants.TIPO_TARJETA_1);
        acTarjetas.setAccesoCPD(empleado.isAccesoCPD());
        acTarjetas.setAccesoAlmacen(empleado.isAccesoAlmacen());
        acTarjetas.setFechaAltaTarjeta(empleado.getFechaAltaCia());
        acTarjetas.setIdCiaUsuarioAlta(idCiaUsuarioAlta);
        return acTarjetas;
    }

    /**
     * Método que actualiza el manager de un empleado
     *
     * @param idCiaEmpleado idCia del empleado a actualizar
     * @param idCiaManager  idCia del manager que se le va a asginar al empleado
     * @param userUidCia    idCia del usuario que realiza la petición
     * @param userLoggedIn  nombre de usuario que realiza la petición
     * @return empleado con el manager actualizado
     * @throws IntranetException excepción que salta si el empleado no existe
     */
    public EmEmpleados updateIdCiaManagerEmployee(Integer idCiaEmpleado, Integer idCiaManager, Integer userUidCia, String userLoggedIn) throws IntranetException {
        try {
            if (empleadosRepository.existsByIdCiaEmpleado(idCiaEmpleado) && empleadosRepository.existsByIdCiaEmpleado(idCiaManager)) {

                EmEmpleados managerEmpleado=empleadosRepository.findByIdCiaEmpleado(idCiaManager)
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
                EmEmpleados empleado=empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
                // Comprueba que el empleado no sea el manager de su manager
                checkMangerOfManager(empleado);

                EmEmpleados empleadoSinActualizar = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado())
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

                empleadosRepository.updateIdCiaManagerEmpleado(idCiaManager, userUidCia, new Timestamp(System.currentTimeMillis()), idCiaEmpleado);
                //Se comprueba que se haya modificado el manager
                if(!empleadoSinActualizar.getIdCiaManager().equals(idCiaManager)){
                    //Enviar correo a Empleado y Mánager
                    emailService.avisoManager(userLoggedIn,empleado,managerEmpleado);
                }
                log.info(EmpleadoConstants.EMPLEADOS_INFO);
            }
            return empleadosRepository.findByIdCiaEmpleadoLimited(idCiaEmpleado);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * Método para actualizar los datos de un empleado existente.
     *
     * @param empleado     Objeto con los datos actualizados del empleado.
     * @param userUidCia   ID del usuario que realiza la operación.
     * @param userLoggedIn Nombre del usuario que realiza la operación.
     * @return El empleado actualizado.
     * @throws IntranetException Si ocurre algún error durante el proceso, como un empleado inexistente
     *                           o fallos en la sincronización de tarjetas.
     */
    public EmEmpleados updateEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException {
        try {
            Integer idCiaEmpleadoActualizado = empleado.getIdCiaEmpleado();

            // Validar existencia del empleado
            EmEmpleados empleadoSinActualizar = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleadoActualizado)
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

            validateEmployee(empleado, EmpleadoConstants.UPDATE, userLoggedIn);
            validateExistingManager(empleado.getIdCiaManager());
            checkMangerOfManager(empleado);
            comprobarCorreo(empleado, userLoggedIn);
            isValidMail(empleado);

            // Obtener datos de procedencia
            String procedenciaNombre = getProcedenciaNombre(empleado.getIdOficina());
            /***************************************************************************
             * Modificación: la fecha fin del empleado en todos los equipos de trabajo *
             * se reseteaba a null porque  se estaba asignando la fecha de baja,       *
             * que en caso de ser null, hacía también null a la fecha fin.             *
             * Esto sucedía tanto al modificar como al no modificar campos             *
             * en el formulario del empleado.                                          *
             ***************************************************************************/
            List<PrEquiposTrabajo> equiposTrabajo = equiposTrabajoRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado());
            for(PrEquiposTrabajo e: equiposTrabajo){
                //NOTA:
                //Si la fecha de baja no es null, y es anterior a la fecha de fin, que la edite. En el resto de casos, no,
                //porque no queremos que la fecha de fin del equipo de trabajo se actualice a la fecha de baja, debe
                //mantenerse la que estuviera puesta como fecha fin.
                if((empleado.getFechaBajaCia() != null) && (empleado.getFechaBajaCia().before(e.getFechaFin())))
                {
                    e.setFechaFin(empleado.getFechaBajaCia());
                }
            }
            // Actualizar datos principales del empleado
            updateEmployeeMainData(empleado, userUidCia);
            if (empleadoSinActualizar.getTarjeta()== null){
                if(empleado.getTarjeta()!= null){
                    updateCard(empleado, procedenciaNombre, userLoggedIn, userUidCia);
                }
            }
            else{
                if(!empleadoSinActualizar.getTarjeta().equals(empleado.getTarjeta())) {
                    updateCard(empleado, procedenciaNombre, userLoggedIn, userUidCia);
                }
            }
            // Enviar notificaciones si aplica
            sendNotificationsIfNeeded(empleado, empleadoSinActualizar, userLoggedIn);

            return empleado;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    private String getProcedenciaNombre(Integer procedenciaId) throws IntranetException {
        AcTipoProcedencia procedenciaEntity = acTipoProcedenciaRepository.findByIdProcedencia(procedenciaId);
        if (procedenciaEntity == null) {
            throw new IntranetException("Procedencia no encontrada para el ID: " + procedenciaId);
        }
        return procedenciaEntity.getNombre();
    }

    private void updateEmployeeMainData(EmEmpleados empleado, Integer userUidCia) throws IntranetException {

        //Fechas para recuento de vacaciones totales
        LocalDate now = LocalDate.now();
        ZoneId zone = ZoneId.systemDefault();

        java.util.Date startOfYear = Date.from(now.withDayOfYear(1)
                .atStartOfDay(zone).toInstant());

        java.util.Date endOfYear = Date.from(now.withMonth(12).withDayOfMonth(31)
                .atTime(23, 59, 59).atZone(zone).toInstant());

        // Recuento de vacaciones totales:
        List<Integer> diasPresenteConsumidos = solicitudesVacacionesRepository.findDiasPresenteConsumidosPorRango(startOfYear, endOfYear, empleado.getIdCiaEmpleado());
        List<Integer> diasPasadoConsumidos = solicitudesVacacionesRepository.findDiasPasadoConsumidosPorRango(startOfYear, endOfYear, empleado.getIdCiaEmpleado());
        List<Integer> diasSobreesfuerzoConsumidos = solicitudesVacacionesRepository.findDiasSobreesfuerzoConsumidosPorRango(startOfYear, endOfYear, empleado.getIdCiaEmpleado());


        int totalDiasPresenteConsumidos = diasPresenteConsumidos.stream()
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();

        int totalDiasPasadoConsumidos = diasPasadoConsumidos.stream()
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();

        int totalDiasSobreesfuerzoConsumidos = diasSobreesfuerzoConsumidos.stream()
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();


        Integer diasVacacionesPasado = empleado.getDiasVacacionesPasado() != null ? empleado.getDiasVacacionesPasado() : 0;
        Integer diasVacacionesPresente = empleado.getDiasVacacionesPresente() != null ? empleado.getDiasVacacionesPresente() : 0;
        Integer diasSobreesfuerzo = empleado.getDiasSobreesfuerzo() != null ? empleado.getDiasSobreesfuerzo() : 0;
        Integer diasVacacionesFuturo = empleado.getDiasVacacionesFuturo() != null ? empleado.getDiasVacacionesFuturo() : 0;

        Integer diasVacacionesTotales = diasVacacionesPresente + diasVacacionesPasado +
                diasSobreesfuerzo + totalDiasSobreesfuerzoConsumidos + totalDiasPasadoConsumidos +
                totalDiasPresenteConsumidos;


        empleadosRepository.updateEmployeeEsManager(
                empleado.getIdCiaEmpleado(),
                empleado.getTarjeta(),
                empleado.isAccesoCPD(),
                empleado.isAccesoAlmacen(),
                empleado.getHorasSemanales(),
                empleado.getFechaAltaCia(),
                empleado.getFechaBajaCia(),
                empleado.getNombre(),
                empleado.getPrimerApellido(),
                empleado.getSegundoApellido(),
                empleado.getIdUnidadEjecucion(),
                empleado.getEmail(),
                empleado.getIdPuesto(),
                empleado.getIdOficina(),
                empleado.isExcluidoNotificaciones(),
                empleado.isEsManager(),
                empleado.getIdCiaManager(),
                diasVacacionesPasado,
                empleado.isVacacionesPasadoNoCaducan(),
                diasVacacionesPresente,
                diasSobreesfuerzo,
                diasVacacionesFuturo,
                diasVacacionesTotales,
                userUidCia
        );
    }

    private void updateCard(EmEmpleados empleado, String procedenciaNombre, String userLoggedIn, Integer userUidCia) throws IntranetException {
        AcTarjetas tarjetaExistente = gestionTarjetasRepository.obtenerTarjetaPorIdCiaEmpleado(empleado.getIdCiaEmpleado());

        if (tarjetaExistente == null && (empleado.getTarjeta() == null || empleado.getTarjeta().trim().isEmpty())) {
            AcTarjetas nuevaTarjeta = getAcTarjetas(empleado, empleado.getIdCiaEmpleado(), procedenciaNombre, userUidCia);

            /**************************************************************************************************************
             * Modificación: se comprueba que la tarjeta no sea null, de ser así, no se hará el guardado y así se         *
             * evita el error genérico que se estaba mostrando al intentar guardar el formulario de edición del empleado. *
             **************************************************************************************************************/

            if(nuevaTarjeta.getTarjeta() != null)
            {
                gestionTarjetasRepository.save(nuevaTarjeta);
            }
        } else {
            AcTarjetas tarjetaEditada = new AcTarjetas();
            tarjetaEditada.setTarjeta(empleado.getTarjeta());
            tarjetaEditada.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
            tarjetaEditada.setTipoTarjeta(1);
            tarjetaEditada.setFechaAltaTarjeta(new java.util.Date());
            tarjetaEditada.setProcedencia(procedenciaNombre);
            tarjetaEditada.setAccesoCPD(empleado.isAccesoCPD());
            tarjetaEditada.setAccesoAlmacen(empleado.isAccesoAlmacen());
            tarjetaEditada.setIdCiaUsuarioAlta(userUidCia);
            if(tarjetaExistente != null){
                gestionTarjetasRepository.delete(tarjetaExistente);
            }
            gestionTarjetasRepository.save(tarjetaEditada);

            try {
                // Intentar sincronizar con Raspberry Pi
                gestionTarjetasService.modifyCardFromRaspBerry(
                        empleado.getIdCiaEmpleado().toString(),
                        empleado.getTarjeta(),
                        procedenciaNombre,
                        userLoggedIn
                );
            } catch (Exception e) {
                log.error("No se pudo conectar con el servidor Raspberry Pi. Continuando con la actualización del empleado. Error: {}", e.getMessage());
            }
        }
    }

    private void sendNotificationsIfNeeded(EmEmpleados empleado, EmEmpleados empleadoSinActualizar, String userLoggedIn) throws IntranetException, MessagingException {

        EmEmpleados managerEmpleado = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaManager())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        Integer diasVacacionesPasado =empleado.getDiasVacacionesPasado();
        boolean vacacionesPasadoNoCaducan = empleado.isVacacionesPasadoNoCaducan();
        Integer oldDiasVacacionesPasado = empleadoSinActualizar.getDiasVacacionesPasado();

        //Se comprueba que se haya modificado el manager
        if (!empleadoSinActualizar.getIdCiaManager().equals(empleado.getIdCiaManager())) {
            //Enviar correo a Empleado y Mánager
            emailService.avisoManager(userLoggedIn, empleado, managerEmpleado);
        }

        //Enviar mail si se modifican las vaciones del año anterior y estaban a 0
        if (oldDiasVacacionesPasado == 0 && diasVacacionesPasado > 0 && vacacionesPasadoNoCaducan){
            //Enviar correo a Empleado y Mánager
            emailService.avisoVacacionesNoCaducan(userLoggedIn, empleado, managerEmpleado);
        }

    }

    private int[] calculoVacacionesPagarEmpleadoBaja(EmEmpleados empleado,Date fechaBajaCia) throws MessagingException, IntranetException {
        log.info("EmpleadoResource - calculoVacacionesPagarEmpleadoBaja -Empleado {} - Se comienza el calculo de los dias de vaciones a pagar", empleado.getIdCiaEmpleado());

        // ACTUALMENTE IMPLEMENTADO EN V2
        Year year = Year.now();

        int diasVacacionesPasado = 0;
        int diasConsumidos = 0;

        Integer userIdCia = SecurityUtils.getCurrentUserUidCia();


        List<VcSolicitudesVacaciones> solicitudesVacaciones = solicitudesVacacionesRepository.findSolicitudesByIdCiaEmpleado(empleado.getIdCiaEmpleado());

        for(VcSolicitudesVacaciones vcSolicitudesVacaciones: solicitudesVacaciones) {
            List<VcPeriodosVacaciones> vcPeriodosVacacionesList = periodosVacacionesRepository.findByIdSolicitudVacaciones(vcSolicitudesVacaciones.getIdSolicitudVacaciones());
            if (vcSolicitudesVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_PL.getIdEstadoVacaciones()) || vcSolicitudesVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_MANAGER.getIdEstadoVacaciones()) ||
                    vcSolicitudesVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_RRHH.getIdEstadoVacaciones()) || vcSolicitudesVacaciones.getIdEstadoVacaciones().equals(VALIDADA.getIdEstadoVacaciones())) {
                for(VcPeriodosVacaciones vcPeriodosVacaciones: vcPeriodosVacacionesList) {
                    if (vcPeriodosVacaciones.getFechaInicio().after(fechaBajaCia)) {
                        int consumedPresentDays = Optional.ofNullable(vcSolicitudesVacaciones.getDiasPresenteConsumidos()).orElse(0);
                        int consumedOverexertionDays = Optional.ofNullable(vcSolicitudesVacaciones.getDiasSobreEsfuerzoConsumidos()).orElse(0);
                        Integer pendingPresentDays = Optional.ofNullable(empleadosRepository.findPresentVacationDaysEmployee(empleado.getIdCiaEmpleado())).orElse(0);
                        Integer pendingOverexertionDays = Optional.ofNullable(empleadosRepository.findOverexertionVacationDaysEmployee(empleado.getIdCiaEmpleado())).orElse(0);
                        Integer updatedPresentDays = pendingPresentDays + consumedPresentDays;
                        Integer diasVacacionesTotales = empleado.getDiasVacacionesTotal();
                        Integer updatedOverexertionDays = pendingOverexertionDays - consumedOverexertionDays;
                        diasConsumidos = diasVacacionesTotales - (updatedPresentDays + updatedOverexertionDays);
                        vacacionesService.cancelAllRequestVacaciones(empleado.getIdCiaEmpleado());
                        empleado.setFechaBajaCia(fechaBajaCia);
                        empleadosRepository.save(empleado);
                        empleadosRepository.updatePresentVacationDaysEmployee(empleado.getIdCiaEmpleado(), updatedPresentDays, userIdCia);
                        empleadosRepository.updateOverexertionDaysEmployee(empleado.getIdCiaEmpleado(), updatedOverexertionDays, userIdCia);
                    }
                }
            }
            else{
                Integer diasVacacionesTotales = empleado.getDiasVacacionesTotal();
                Integer diasSobreesfuerzo = empleado.getDiasSobreesfuerzo();
                Integer diasPresentes = empleado.getDiasVacacionesPresente();
                diasConsumidos = diasVacacionesTotales - (diasSobreesfuerzo + diasPresentes);
                empleado.setFechaBajaCia(fechaBajaCia);
                empleadosRepository.save(empleado);
            }
        }

        //Si la fecha de caducidad es posterior a la fecha actual no se tendran en cuenta los dias de vacaciones del año anterior
        if (empleado.isVacacionesPasadoNoCaducan()) {
            diasVacacionesPasado = empleado.getDiasVacacionesPasado();
        } else {
            Date fechaCaducidadVacaciones = calendarioVacacionesRepository.getFechaCaducidadVacaciones(year.getValue());
            if (fechaCaducidadVacaciones != null && fechaCaducidadVacaciones.after(new Date(System.currentTimeMillis()))) {
                diasVacacionesPasado = Optional.ofNullable(empleado.getDiasVacacionesPasado()).orElse(0);
            }
        }


        log.info("""
                        -Empleado {}, \
                         diasConsumidos=[{}]   \
                        """,
                empleado.getIdCiaEmpleado()
                ,diasConsumidos);

        int[] resultado = new int[2];
        resultado[0] = diasVacacionesPasado;
        resultado[1] = diasConsumidos;
        return resultado;
    }

    //////////////////////////////////////////////// Puestos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener los empleados con un puesto determinado
     *
     * @param idPuesto id del puesto por el que se ha filtrado
     * @return devuelve una lista con los empleados que tienen ese puesto
     */
    public List<EmEmpleados> findEmpleadoByIdPuesto(Integer idPuesto) {

        List<EmEmpleados> empleados;

        try {
            empleados = empleadosRepository.findEmpleadoByIdPuesto(idPuesto);

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_LIST2, idPuesto, e);
            throw e;
        }

        return empleados;
    }

    /**
     * Método para obtener los empleados con los puestos de TAM y SDM
     *
     * @return devuelve una lista con los empleados que tienen esos puestos
     */
    public List<EmEmpleados> findEmpleadoByIdPuestoTamSdm() {

        List<EmEmpleados> empleados;

        try {
            empleados = empleadosRepository.findEmpleadoByIdPuestoTamSdm();

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_LIST2, e.getMessage());
            throw e;
        }

        return empleados;
    }

    //////////////////////////////////////////////// Roles \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Metodo para obtener un listado de empleados con el idRol indicado
     *
     * @param idRol id del rol del que obtener el listado de empleados que lo contengan
     * @return listado de EmEmpleados con el idRol solicitado
     */
    @Override
    public List<EmEmpleados> findEmpleadosWithIdRol(Integer idRol) {
        List<EmEmpleados> empleados;

        try {
            empleados = empleadosRepository.findListEmpleadosWithIdRol(idRol);

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_LIST3, idRol, e);
            throw e;
        }

        return empleados;
    }


    /////////////////////////////////////////// Empleados de manager \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Metodo para obtener todos los managers
     *
     * @param managersActive Si está a true devuelve solo los managers en activo, si está a false devuelve tambien los
     *                       managers dados de baja que tienen asignados empleados
     * @return lista de managers con los empleados encontrados que cumplen las condiciones
     */
    public List<EmpleadosDTO> getAllManager(boolean managersActive) throws IntranetException {
        try {
            List<EmEmpleados> managers = !managersActive ? empleadosRepository.findAllManagers() : empleadosRepository.findAllActiveManagers();
            return managers.stream().map(m -> EmpleadosUtil.generarEmpleadosDTO(m)).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Metodo para obtener el número de empleados asignados a los managers
     *
     * @param empleados Lista con los managers de los que hay que ver el número de empleados asignados
     * @return lista de enteros que indica el número de empleados
     * @throws IntranetException si el id de algún manager no existe
     */
    public List<Integer> getCountEmployeesAssigned2Managers(List<Integer> empleados) throws IntranetException {
        try {
            List<EmEmpleados> auxManagers = empleadosRepository.findAllManagers();
            List<Integer> countEmployees = new ArrayList<>();

            for (Integer idCia : empleados) {
                if (auxManagers.stream().filter(manager -> manager.getIdCiaEmpleado().equals(idCia)).findAny().orElse(null) == null) {
                    System.out.println(idCia);
                    throw new IntranetException(ErroresEnum.MANAGER_NOT_EXIST);
                }

                countEmployees.add(empleadosRepository.countEmployeesAssigned2Manager(idCia));
            }

            return countEmployees;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * devuelve todos los empleados de los manager seleccionados, y en caso de no seleccionar niguno, de vuelve
     * los empleados de todos los managers activos
     *
     * @param idCiaManagers lista de los ids de los managers, si está vacio devuelve las listas para todos los managers,
     *                      si el parámetro es null, salta una excepcion
     * @return lista de todos los empleados de esos managers
     * @throws IntranetException cuando el id de alguno de los managers no coincide con ningún manager existente
     */
    @Override
    public List<List<EmEmpleados>> getAllEmpleadoPorManager(List<Integer> idCiaManagers) throws IntranetException {
        try {
            List<EmEmpleados> empleados;
            List<Integer> idCiaMan = new ArrayList<>();
            List<EmEmpleados> auxManagers;
            //Map to separate the employees for managers
            List<List<EmEmpleados>> mapEmpleados = new ArrayList<>();
            List<EmEmpleados> aux = new ArrayList<>();

            auxManagers = empleadosRepository.findAllManagers();

            if (idCiaManagers == null || idCiaManagers.isEmpty()) {
                for (EmEmpleados e : auxManagers) {
                    idCiaMan.add(e.getIdCiaEmpleado());
                }
            } else {
                idCiaMan = idCiaManagers;
            }
            for (Integer idCia : idCiaMan) {
                if (auxManagers.stream().filter(manager -> manager.getIdCiaEmpleado().equals(idCia)).findAny().orElse(null) == null)
                    throw new IntranetException(ErroresEnum.MANAGER_NOT_EXIST);
            }
            empleados = empleadosRepository.findEmpleadoByIdCiaManagerLimited(idCiaMan);
            //Carga el Mapa clave (Id- IdCia del manager) valor : (lista de empleados a su cargo)
            for (Integer id : idCiaMan) {
                for (EmEmpleados emp : empleados) {
                    if (emp.getIdCiaManager().equals(id)) {
                        aux.add(emp);
                    }
                }
                mapEmpleados.add(aux);
                aux = new ArrayList<>();
            }
            return mapEmpleados;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * devuelve todos los empleados de los rts seleccionados
     *
     * @param idCiaRts lista de los ids de los rts, si está vacio devuelve las listas para todos los rts,
     *                 si el parámetro es null, salta una excepcion
     * @return lista de todos los empleados de esos rts
     * @throws IntranetException cuando el id de alguno de los rts no coincide con ningún rts existente
     */
    @Override
    public List<EmEmpleados> getAllEmpleadoPorRt(List<Integer> idCiaRts) throws IntranetException {
        try {
            List<List<Integer>> idProyectos = new ArrayList<>();
            List<List<EmEmpleados>> empleados = new ArrayList<>();
            List<EmEmpleados> empleadosFinal = new ArrayList<>();
            for (Integer idCiaRt : idCiaRts) {
                idProyectos.add(proyectoService.getProjectsIdsByIdRT(idCiaRt));
            }
            for (List<Integer> idProyecto : idProyectos) {
                empleados.add(proyectoService.getAllEmployeesByProjectsIds(idProyecto));
            }
            for (List<EmEmpleados> empleadosList : empleados) {
                empleadosFinal.addAll(empleadosList);
            }
            return empleadosFinal;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve una lista de empleados según los responsables técnicos seleccionados
     *
     * @param idRTList una lista con los id de los responsable técnicos
     * @return Lista de empleados con el mismo idCiaManager
     */
    @Override
    public List<EmEmpleados> getEmployeesByRTList(List<Integer> idRTList) throws IntranetException {

        try {
            return empleadosRepository.getEmployeesByRTList(idRTList);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que crea el excel para descargar con todos los empleados por manager
     *
     * @param idsEmpleadosManager Lista con los IdCia de lo managers que queremos obtener la información
     * @param response            respuesta del servidor al crear el excel
     * @return Excel con una lista de los empleados por manager
     * @throws IntranetException si el id de algún manager no existe
     */
    public ModelAndView getEmpleadosIdDeManagerExcelView(List<Integer> idsEmpleadosManager, HttpServletResponse response) throws IntranetException {
        try {
            List<Integer> idMan;
            List<EmEmpleados> listaEmpleados;
            List<EmEmpleados> auxManagers = empleadosRepository.findAllManagers();

            if (!idsEmpleadosManager.isEmpty()) { //Si se ha filtrado por algún manager
                for (Integer idCia : idsEmpleadosManager) {
                    if (auxManagers.stream().filter(manager -> manager.getIdCiaEmpleado().equals(idCia)).findAny().orElse(null) == null)
                        throw new IntranetException(ErroresEnum.MANAGER_NOT_EXIST);
                }
                idMan = idsEmpleadosManager;
            } else { //En el caso de no filtrar por ningún manager, se devuelven todos.
                idMan = empleadosRepository.findAllIdCiaManagersActive();
            }
            listaEmpleados = empleadosRepository.findEmpleadoByIdCiaManager(idMan);

            Map<String, Object> mapa = new HashMap<>();
            mapa.put(Constants.MANAGER, idMan);
            mapa.put(Constants.EMPLEADOS, listaEmpleados);

            response.setHeader(Constants.CONTENT_DISPOSITION, "attachment; filename=\"empleadosPorManager.xlsx\"");
            return new ModelAndView(empleadosDeManagerExcelView, mapa);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    ////////////////////////////////////////////// Vacaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Actualiza los campos de diasVacacionesPasado y diasVacacionesPresente del empleado dado por su idCiaEmpleado
     * Los parametros consumedPastDays y ConsumedPresentDays pueden tomar valores negativos, y positivos pero no nulos
     *
     * @param idCiaEmpleado            idCia del empleado a modificar dias de vacaciones
     * @param consumedPastDays         dias pasado que se quieren RESTAR del contador de dias a pasad
     * @param consumedPresentDays      dias presente que se quieren RESTAR del contador de dias presente
     * @param consumedOverexertionDays dias de sobreesfuerzo que se quieren RESTAR del contador de dias de sobreesfuerzo
     * @param idCiaUsuarioModi         idCia del usuarioQ que va a modificar los registros
     * @return EmEmpleado empleado con los campos actualizados si la operacion es correcta
     * @throws IntranetException Si fallan las validaciones
     */
    @Transactional
    @Override
    public EmEmpleados updateVacationDaysEmployee(Integer idCiaEmpleado, int consumedPastDays, int consumedPresentDays, int consumedOverexertionDays, int consumedFutureDays, Integer idCiaUsuarioModi) throws IntranetException {
        String userLoggedIn = idCiaUsuarioModi == 0 ? empleadosRepository.findByIdCiaEmpleado(idCiaUsuarioModi)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND)).getNombre() : SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_VACATION_DAYS_IDCIA, userLoggedIn, idCiaEmpleado, consumedPastDays, consumedPresentDays, consumedOverexertionDays);

        try {
            /* Validate input params */
            EmEmpleados employee = findEmpleadoByIdCia(idCiaEmpleado);
            if (employee == null) {
                log.error(LogConstants.LOG_NOT_FOUND_IDCIA, userLoggedIn, idCiaEmpleado,consumedPastDays,consumedPresentDays,consumedOverexertionDays);
                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
            }

            Integer pendingPastDays = Optional.ofNullable(empleadosRepository.findPastVacationDaysEmployee(idCiaEmpleado)).orElse(0);
            Integer pendingPresentDays = Optional.ofNullable(empleadosRepository.findPresentVacationDaysEmployee(idCiaEmpleado)).orElse(0);
            Integer pendingOverexertionDays = Optional.ofNullable(empleadosRepository.findOverexertionVacationDaysEmployee(idCiaEmpleado)).orElse(0);
            Integer pendingFutureDays = Optional.ofNullable(empleadosRepository.findFutureVacationDaysEmployee(idCiaEmpleado)).orElse(0);
            Integer totalDays = Optional.ofNullable(employee.getDiasVacacionesTotal()).orElse(0);

            /* Check the update calling is valid */
            validateVacationDaysUpdate(consumedPastDays, pendingPastDays, consumedPresentDays, pendingPresentDays, consumedOverexertionDays, pendingOverexertionDays, totalDays);

            /* Calculate new value for past and present vacation days */
            Integer updatedPastDays = pendingPastDays - consumedPastDays;
            Integer updatedPresentDays = pendingPresentDays - consumedPresentDays;
            Integer updatedOverexertionDays = pendingOverexertionDays - consumedOverexertionDays;
            Integer updatedFutureDays = pendingFutureDays - consumedFutureDays ;

            /* Saving new values in the employee*/
            empleadosRepository.updatePastVacationDaysEmployee(idCiaEmpleado, updatedPastDays, idCiaUsuarioModi);
            empleadosRepository.updatePresentVacationDaysEmployee(idCiaEmpleado, updatedPresentDays, idCiaUsuarioModi);
            empleadosRepository.updateFutureVacationDaysEmployee(idCiaEmpleado, updatedFutureDays, idCiaUsuarioModi);

            Integer sumaDiasSobreesfuerzoValidados = solicitudesSobreesfuerzoRepository.sumaDiasSobreesfuerzoValidados(idCiaEmpleado);
            if(sumaDiasSobreesfuerzoValidados==null) sumaDiasSobreesfuerzoValidados = 0;


            //Para comprobar los casos en los que el empleado tiene días de sobreesfuerzo,
            // pero no registros en la tabla EM_DIAS_SOBREESFUERZO (de becarios a empleado, principalmente)
            List<EmDiasSobreesfuerzo> solicitudesSobreesfuerzo = solicitudesSobreesfuerzoRepository.getSolicitudesSEByIdCiaEmpleado(idCiaEmpleado);

            //Se comprueba si hay días de sobreesfuerzo caducados.
            if(!solicitudesSobreesfuerzo.isEmpty()){
                if(!Objects.equals(updatedOverexertionDays, sumaDiasSobreesfuerzoValidados)){
                    empleadosRepository.updateOverexertionDaysEmployee(idCiaEmpleado, sumaDiasSobreesfuerzoValidados, idCiaUsuarioModi);
                }else{
                    empleadosRepository.updateOverexertionDaysEmployee(idCiaEmpleado, updatedOverexertionDays, idCiaUsuarioModi);
                }
            }else{
                empleadosRepository.updateOverexertionDaysEmployee(idCiaEmpleado, updatedOverexertionDays, idCiaUsuarioModi);
            }

            return empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    ////////////////////////////////////////////// Validaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    /**
     * Método para comprobar que los campos obligatorios para dar de alta o actualizar un empleado no llegan nulos y
     * que el email no esté siendo utilizado  en un empleado activo
     *
     * @param empleado     objeto con los datos del empleado
     * @param operation    indica si es la validación de un alta o una modificación
     * @param userLoggedIn nombre de usuario que realiza la petición
     * @throws IntranetException excepción lanzada cuando un campo llega nulo
     */
    private void validateEmployee(EmEmpleados empleado, String operation, String userLoggedIn) throws IntranetException {

        Integer idCiaEmpleado = empleado.getIdCiaEmpleado();
        BigDecimal horasSemanales = empleado.getHorasSemanales();
        Date fechaAltaCia = empleado.getFechaAltaCia();
        Date fechaBajaCia = empleado.getFechaBajaCia();
        String nombre = empleado.getNombre();
        String primerApellido = empleado.getPrimerApellido();
        String email = empleado.getEmail();
        Integer idPuesto = empleado.getIdPuesto();
        Integer idOficina = empleado.getIdOficina();
        Integer idCiaManager = empleado.getIdCiaManager();

        if (idCiaEmpleado == null) {
            log.error(LogConstants.LOG_EMPLOYEE_ID_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }

        if (idCiaEmpleado.equals(idCiaManager)) {
            log.error(LogConstants.LOG_EMPLOYEE_NOT_MANAGER, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EMPLOYEE_EQUALS_MANAGER);
        }

        if (horasSemanales == null) {
            log.error(LogConstants.LOG_HOURS_PER_WEEK_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.HOURS_PER_WEEK_NULL);
        }

        if (fechaAltaCia == null) {
            log.error(LogConstants.LOG_JOIN_DATE_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EMPLOYEE_JOINING_DATE_NULL);
        }

        if (fechaBajaCia != null) {
            LocalDate fechaBaja = fechaBajaCia.toLocalDate();
            LocalDate fechaAlta = fechaAltaCia.toLocalDate();

            if (fechaBaja.isBefore(fechaAlta)) {
                log.error(LogConstants.LOG_LEAVED_BEFORE_JOIND, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_COMPANY_LEAVING_DATE);
            }
        }

        if (nombre == null) {
            log.error(LogConstants.LOG_NAME_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if (primerApellido == null) {
            log.error(LogConstants.LOG_SURNAME_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.SURNAME_NULL);
        }

        if (email == null) {
            log.error(LogConstants.LOG_EMAIL_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EMAIL_NULL);
        }

        if (idPuesto == null) {
            log.error(LogConstants.LOG_ID_POSITION_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.POSITION_ID_NULL);
        }

        if (idOficina == null) {
            log.error(LogConstants.LOG_ID_OFFICE_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }

        if (idCiaManager == null) {
            log.error(LogConstants.LOG_ID_MANAGER_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_MANAGER_NULL);
        }
    }

    /**
     * Método para comprobar que no se solicitan más días de vacaciones de los disponibles
     *
     * @param consumedPastDays         entero con los días de vacaciones consumidos antes de la nueva petición
     * @param pendingPastDays          entero con los días de vacaciones pendientes antes de la nueva petición
     * @param consumedPresentDays      entero con los días de vacaciones consumidos después de la nueva petición
     * @param pendingPresentDays       entero con los días de vacaciones pendientes antes de la nueva petición
     * @param consumedOverexertionDays entero con los dias de sobreesfuerzo consumidos antes de la nueva petición
     * @param pendingOverexertionDays  entero con los días de sobreesfuerzo pendientes antes de la nueva petición
     * @param totalDays                entero con el número total de días de vacaciones disponibles
     * @throws IntranetException excepción lanzada cuando el número de días solicitado excede el disponible
     */
    private void validateVacationDaysUpdate(int consumedPastDays, Integer pendingPastDays, int consumedPresentDays, Integer pendingPresentDays, int consumedOverexertionDays, Integer pendingOverexertionDays, Integer totalDays) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        int newPastDays = pendingPastDays - consumedPastDays;
        int newPresentDays = pendingPresentDays - consumedPresentDays;
        int newOverexertionDays = pendingOverexertionDays - consumedOverexertionDays;

        if (newPastDays < 0
                || newPastDays > totalDays
                || newPresentDays < 0
                || newPresentDays > totalDays
                || newOverexertionDays < 0
        )
        {
            log.error(LogConstants.LOG_CALCULE_VD, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EXCEEDED_NUMBER_VACATION_DAYS_REQUESTED);
        }
    }

    ///////////////////////////////////////////////Responsables////////////////////////////////////////////////////////

    /**
     * Busca los empleados que tienen el rol Responsable Técnico
     *
     * @return una lista con los rts encontrados
     * @throws IntranetException si el usuario no tiene los roles necesarios
     */
    public List<EmEmpleados> getRts() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (empleado.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null && empleado.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null && empleado.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null && empleado.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null && (empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto() || empleado.getIdPuesto() == PuestosEnum.SDM.getIdPuesto())) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        try {
            log.info(LogConstants.LOG_GET_RT, userLoggedIn);
            List<Integer> idCiaRtsByRol = rolesEmpleadoRepository.findIdCiaRtsByRol();
            return empleadosRepository.getAllRts(idCiaRtsByRol);

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Busca los empleados que tienen el rol Responsable Comercial
     *
     * @return una lista con los rcs encontrados
     * @throws IntranetException si el usuario no tiene los roles necesarios
     */
    public List<EmEmpleados> getRcs() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (empleado.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null && empleado.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null && empleado.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null && empleado.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null && (empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto() || empleado.getIdPuesto() == PuestosEnum.SDM.getIdPuesto())) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        try {
            log.info(LogConstants.LOG_GET_RC, userLoggedIn);
            List<Integer> idCiaRcsByRol = rolesEmpleadoRepository.findIdCiaRcsByRol();
            return empleadosRepository.getAllRcs(idCiaRcsByRol);

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public Page<EmpleadoManagerSelectorDTO> getEmpleados(Boolean activos, String originView, Pageable page, String userTextFilter, Integer idCiaEmpleado) throws IntranetException {

        Integer idCiaEmpleadoLogueado = SecurityUtils.getCurrentUserUidCia();
        List<String> listRoles = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND))
                .getRoles().stream().map(CtRoles::getNombre).collect(Collectors.toList());

        Page<EmEmpleados> emEmpleados;

        if (originView == null) {
            originView = StringUtils.EMPTY;
        }

        //Solo Rol de Jefe de proyecto
        if (listRoles.contains(ROLE_JEFE_PROYECTO.getNombre()) && (originView.equals(Constants.RT)) ||
                (originView.isEmpty() && listRoles.contains(ROLE_JEFE_PROYECTO.getNombre()))) {

            emEmpleados = this.getEmpleadosPorRT(userTextFilter, page, idCiaEmpleadoLogueado, activos);

            if (emEmpleados.getContent().isEmpty()) {
                throw new IntranetException(ErroresEnum.PL_DOES_NOT_EXIST_EMPLOYEES);
            }

            //Rol de Manager
        } else if (listRoles.contains(ROLE_MANAGER.getNombre()) && (originView.equals(Constants.MANAGER) ||
                originView.equals(Constants.SOLICITUD_SOBREESFUERZO))) {

            emEmpleados = this.getEmpleadosPorManager(userTextFilter, page, idCiaEmpleadoLogueado, activos);

            if (emEmpleados.getContent().isEmpty() && userTextFilter.isEmpty()) {
                throw new IntranetException(ErroresEnum.MANAGER_DOES_NOT_EXIST_EMPLOYEES);
            }

            //Rol de Validador
        } else if (listRoles.contains(ROLE_VALIDADOR.getNombre()) && (originView.equals(Constants.VALIDADOR))) {
            emEmpleados = this.getEmpleadosPorValidador(userTextFilter, page, idCiaEmpleadoLogueado, activos);

            //Rol de Resp comercial
        } else if (listRoles.contains(ROLE_RESP_COMERCIAL.getNombre()) && originView.equals(Constants.RC)) {

            emEmpleados = this.getEmpleadosPorRC(userTextFilter, page, idCiaEmpleadoLogueado, activos);

            //Selector de responsables comerciales
        } else if (originView.equals(EmpleadoConstants.SELECTOR_RESPONSABLES_COMERCIALES)) {
            emEmpleados = this.getResponsablesComerciales(userTextFilter, page, activos);

            //Selector de responsables tecnicos
        } else if (originView.equals(EmpleadoConstants.SELECTOR_RESPONSABLES_COMERCIALESS_TECNICOS)) {
            emEmpleados = this.getResponsablesTecnicos(userTextFilter, page, activos);

            //Selector de managers
        } else if (originView.equals(EmpleadoConstants.SELECTOR_MANAGERS)) {
            emEmpleados = this.getManagers(userTextFilter, page, activos);

            //Obtener los empleados que pueden ser asignados al manager seleccionado
        } else if (originView.equals(EmpleadoConstants.EMPLEADOS_MANAGER) && idCiaEmpleado != null) {
            List<EmEmpleados> empleadosQuePuedenSerManager = getEmpleadosQuePuedenSerManager(idCiaEmpleado, activos, userTextFilter);
            final int start = (int) page.getOffset();
            final int end = Math.min((start + page.getPageSize()), empleadosQuePuedenSerManager.size());
            emEmpleados = new PageImpl<>(empleadosQuePuedenSerManager.subList(start, end), page, empleadosQuePuedenSerManager.size());
        }
        //En caso de combinación de roles todos los empleados
        else {
            emEmpleados = this.getEmpleadosPorAdmin(userTextFilter, page, activos);
        }

        return new PageImpl<>(emEmpleados.getContent().stream().map(EmpleadosUtil::generarEmpleadoManagerSelectorDTO).collect(Collectors.toList()), page, emEmpleados.getTotalElements());
    }

    public Page<EmEmpleados> getEmpleadosPorRT(String userTextFilter, Pageable page, Integer idCiaEmpleadoLogueado, boolean activos) {
        Page<EmEmpleados> emEmpleados;
        if (activos) {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosActivosByRT(page, idCiaEmpleadoLogueado);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosActivosByRTAndNombreAndIdCiaEmpleadoAndApellidos(page, idCiaEmpleadoLogueado, userTextFilter);
            }
        } else {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosByRT(page, idCiaEmpleadoLogueado);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosByRTAndNombreAndIdCiaEmpleadoAndApellidos(page, idCiaEmpleadoLogueado, userTextFilter);
            }
        }
        return emEmpleados;
    }

    public Page<EmEmpleados> getEmpleadosPorManager(String userTextFilter, Pageable page, Integer idCiaEmpleadoLogueado, boolean activos) {
        Page<EmEmpleados> emEmpleados;
        if (activos) {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosActivosByManager(page, idCiaEmpleadoLogueado);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosActivosByNombreAndIdCiaEmpleadoAndManagerAndApellidos(page, userTextFilter, idCiaEmpleadoLogueado);
            }
        } else {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmEmpleadosByManager(page, idCiaEmpleadoLogueado);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosByNombreAndIdCiaEmpleadoAndManagerAndApellidos(page, userTextFilter, idCiaEmpleadoLogueado);
            }
        }
        return emEmpleados;
    }

    public Page<EmEmpleados> getEmpleadosPorRC(String userTextFilter, Pageable page, Integer idCiaEmpleadoLogueado, boolean activos) {
        Page<EmEmpleados> emEmpleados;
        if (activos) {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosActivosByRC(page, idCiaEmpleadoLogueado);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosActivosByRCAndNombreAndIdCiaEmpleadoAndApellidos(page, idCiaEmpleadoLogueado, userTextFilter);
            }
        } else {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosByRC(page, idCiaEmpleadoLogueado);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosByRCAndNombreAndIdCiaEmpleadoAndApellidos(page, idCiaEmpleadoLogueado, userTextFilter);
            }
        }
        return emEmpleados;
    }

    public Page<EmEmpleados> getEmpleadosPorValidador(String userTextFilter, Pageable page, Integer idCiaEmpleadoLogueado, boolean activos) {
        Page<EmEmpleados> emEmpleados;
        List<Integer> proyectosComoValidador = validadoresRepository.findProjectsByValidador(idCiaEmpleadoLogueado);
        List<Integer> idCiaEmpleadosEnEquipoDeTrabajo = equiposTrabajoRepository.getEmpleadosByIdProyectos(proyectosComoValidador);
        if (activos) {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosActivosByIdCiaList(page, idCiaEmpleadosEnEquipoDeTrabajo);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosActivosByNombreAndIdCiaEmpleadoByIdCiaList(page, userTextFilter, idCiaEmpleadosEnEquipoDeTrabajo);
            }
        } else {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosByIdCiaList(page, idCiaEmpleadosEnEquipoDeTrabajo);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosByNombreAndIdCiaEmpleadoByIdCiaList(page, userTextFilter, idCiaEmpleadosEnEquipoDeTrabajo);
            }
        }
        return emEmpleados;
    }

    public Page<EmEmpleados> getEmpleadosPorAdmin(String userTextFilter, Pageable page, boolean activos) {
        Page<EmEmpleados> emEmpleados;
        if (activos) {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosActivos(page);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosActivosByNombreAndIdCiaEmpleado(page, userTextFilter);
            }
        } else {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleados(page);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosByNombreAndIdCiaEmpleado(page, userTextFilter);
            }
        }
        return emEmpleados;
    }

    public Page<EmEmpleados> getResponsablesComerciales(String userTextFilter, Pageable page, boolean activos) {
        Page<EmEmpleados> emEmpleados;
        if (activos) {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getResponsablesComercialesActivos(page);
            } else {
                emEmpleados = empleadosRepository.getResponsablesComercialesActivosAndNombreAndIdCiaEmpleadoAndApellidos(page, userTextFilter);
            }
        } else {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getResponsablesComerciales(page);
            } else {
                emEmpleados = empleadosRepository.getResponsablesComercialesAndNombreAndIdCiaEmpleadoAndApellidos(page, userTextFilter);
            }
        }
        return emEmpleados;
    }

    public Page<EmEmpleados> getResponsablesTecnicos(String userTextFilter, Pageable page, boolean activos) {
        Page<EmEmpleados> emEmpleados;
        if (activos) {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getResponsablesTecnicosActivos(page);
            } else {
                emEmpleados = empleadosRepository.getResponsablesTecnicosActivosAndNombreAndIdCiaEmpleadoAndApellidos(page, userTextFilter);
            }
        } else {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getResponsablesTecnicos(page);
            } else {
                emEmpleados = empleadosRepository.getResponsablesTecnicosAndNombreAndIdCiaEmpleadoAndApellidos(page, userTextFilter);
            }
        }
        return emEmpleados;
    }

    public Page<EmEmpleados> getManagers(String userTextFilter, Pageable page, boolean activos) {
        Page<EmEmpleados> emEmpleados;
        if (activos) {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getManagersActivos(page);
            } else {
                emEmpleados = empleadosRepository.getManagersActivosAndNombreAndIdCiaEmpleadoAndApellidos(page, userTextFilter);
            }
        } else {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getAllManagers(page);
            } else {
                emEmpleados = empleadosRepository.getManagersAndNombreAndIdCiaEmpleadoAndApellidos(page, userTextFilter);
            }
        }
        return emEmpleados;
    }

    @Override
    public int[] calculaDiasAPagarAEmpleadoDadoDeBaja(Integer idEmpleado, java.sql.Date fechaBajaCia) throws IntranetException {
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(idEmpleado)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        //Obtener días de vacaciones a pagar
        try {
            return calculoVacacionesPagarEmpleadoBaja(empleado,fechaBajaCia);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Page<EmEmpleados> getEmpleados(Pageable pageable, Boolean activos, String userTextFilter) {
        Page<EmEmpleados> empleadosPage;
        if (Boolean.TRUE.equals(activos)) {
            empleadosPage = empleadosRepository.getEmpleadosActivosByNombreAndIdCiaEmpleado(pageable, userTextFilter);
        } else {
            empleadosPage = empleadosRepository.getEmpleadosByNombreAndIdCiaEmpleado(pageable, userTextFilter);
        }
        return empleadosPage;
    }

    public Page<EmEmpleados> findEmployeesPlMngDir(Pageable pageable, Boolean activos, String userTextFilter){
        Page<EmEmpleados> empleadosPage;
        if (Boolean.TRUE.equals(activos)) {
            empleadosPage = empleadosRepository.findActiveEmployeesPlMngDir(pageable, userTextFilter);
        } else {
            empleadosPage = empleadosRepository.findEmployeesPlMngDir(pageable, userTextFilter);
        }
        return empleadosPage;
    }

    public List<EmEmpleados> getEmpleadosQuePuedenSerManager(Integer idCiaManager, Boolean activos, String userTextFilter) throws IntranetException {
        List<EmEmpleados> auxManagers = empleadosRepository.findAllManagers();
        List<EmEmpleados> empleadosList;
        EmEmpleados manager2Check;

        if (auxManagers.stream().filter(manager -> manager.getIdCiaEmpleado().equals(idCiaManager)).findAny().orElse(null) == null) {
            throw new IntranetException(ErroresEnum.MANAGER_NOT_EXIST);
        }

        try {
            if (Boolean.TRUE.equals(activos)) {
                if (userTextFilter.isEmpty()) {
                    empleadosList = empleadosRepository.getEmpleadosActivosQuePuedenSerAsignadosAEsteManager(idCiaManager);
                } else {
                    empleadosList = empleadosRepository.getEmpleadosActivosQuePuedenSerAsignadosAEsteManagerPorNombreOIdCia(idCiaManager, userTextFilter);
                }
            } else {
                if (userTextFilter.isEmpty()) {
                    empleadosList = empleadosRepository.getEmpleadosQuePuedenSerAsignadosAEsteManager(idCiaManager);
                } else {
                    empleadosList = empleadosRepository.getEmpleadosQuePuedenSerAsignadosAEsteManagerPorNombreOIdCia(idCiaManager, userTextFilter);
                }
            }

            try {
                manager2Check = empleadosRepository.findByIdCiaEmpleado(idCiaManager)
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
                //This line is to check if there is a StackOverFlowError
                manager2Check.toString();
            } catch (StackOverflowError e) {
                log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
                throw new IntranetException(ErroresEnum.MANAGER_STACK_OVERFLOW);

            }
            while (true) {
                if (manager2Check.getIdCiaManager() != null) {
                    empleadosList.remove(manager2Check);
                    manager2Check = empleadosRepository.findByIdCiaEmpleado(manager2Check.getIdCiaManager())
                            .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

                } else {
                    break;
                }
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

        return empleadosList;
    }

    ///////////////////////////////////////////////Selectores////////////////////////////////////////////////////////

    /**
     * Busca todos los ids de proyectos en los que el empleado es validador y obtiene los empleados
     * asignados a esos proyectos.
     *
     * @param idCiaValidador id cia del empleado validador
     * @return una lista con los empleados encontrados
     * @throws IntranetException si el usuario no tiene los roles necesarios
     */
    public List<EmpleadosDTO> findEmpleadosByIdCiaValidador(Integer idCiaValidador) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        this.checkValidatorPermissions();
        try {
            List<Integer> idsProyectos = proyectoRepository.findIdsProyectosByValidator(idCiaValidador);
            List<EmEmpleados> empleados = empleadosRepository.findEmpleadosfromWorkTeamByIdProject(idsProyectos);
            return empleados.stream().map(e -> EmpleadosUtil.generarEmpleadosDTO(e)).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    ///////////////////////////////////////////////CHECKS DE MANAGERS ////////////////////////////////////////////////////////
    /**
     * Comprueba que un empleado no se asigne de manager de su manager
     *
     * @param empleado empleado que se va a crear o modificar
     * @throws IntranetException si el usuario intenta asignarse de manager de su manager
     */
    private void checkMangerOfManager(EmEmpleados empleado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados manager = this.findEmpleadoByIdCia(empleado.getIdCiaManager());
        if (manager.getIdCiaManager() != null && manager.getIdCiaManager().equals(empleado.getIdCiaEmpleado())) {
            log.error(LogConstants.LOG_NOT_M_OF_M, userLoggedIn);
            throw new IntranetException(ErroresEnum.EMPLOYEE_IS_MANAGER_OF_HIS_MANAGER);
        }
    }

    /**
     * Método que comprueba que un manager exista
     *
     * @param idCiaManager idCia del manager a comprobar
     * @throws IntranetException si el manager no existe
     */
    private void validateExistingManager(Integer idCiaManager) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<EmEmpleados> todosManagers = empleadosRepository.findListEmpleadosWithIdRol(6);
        List<Integer> managers = new ArrayList<>();
        for (EmEmpleados e : todosManagers) {
            managers.add(e.getIdCiaEmpleado());
        }

        if (!managers.contains(idCiaManager)) {
            log.error(LogConstants.LOG_MANID_NOT_VALID, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_MANAGER);
        }

    }

    ///////////////////////////////////////////////CHECKS DE PERMISOS ////////////////////////////////////////////////////////
    /**
     * Método para comprobar si el usuario tiene rol de validador
     **/
    private void checkValidatorPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (empleadoLogged.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_VALIDADOR.getIdRol())).findAny().orElse(null) == null && empleadoLogged.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error(LogConstants.LOG_NOT_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    private void comprobarCorreo(EmEmpleados empleados, String userLoggedIn) throws IntranetException {
        final String regex = Constants.CORREO_FUTURE;
        String correo = empleados.getEmail();

        final Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher matcher = pattern.matcher(correo);

        if (!matcher.find()) {
            log.error(LogConstants.LOG_EXT_CORREO_FUTURE,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(RESERVED_NAMES);
        }
    }

    public void activarEmpleado(Integer idCiaEmpleado)  throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            empleadosRepository.activeEmpleado(idCiaEmpleado);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    public void isValidMail (EmEmpleados empleado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        // Buscar empleados con el mismo email, excluyendo el que se está actualizando
        List<EmEmpleados> empleadosMailExiste = empleadosRepository.findAllByEmailAndIdCiaEmpleadoNot(empleado.getEmail(), empleado.getIdCiaEmpleado());

        // Si hay empleados con ese email, iterar sobre ellos
        if(!empleadosMailExiste.isEmpty()){
            for(EmEmpleados empleadoMail : empleadosMailExiste){
                // Comprobar la fecha de baja y la fecha de alta
                if(empleadoMail.getFechaBajaCia() == null || !empleado.getFechaAltaCia().after(empleadoMail.getFechaBajaCia())) {
                    log.error(LogConstants.LOG_MAIL_EXIST, userLoggedIn);
                    throw new IntranetException(EMAIL_ALREADY_EXISTS);
                }
            }
        }
    }
}
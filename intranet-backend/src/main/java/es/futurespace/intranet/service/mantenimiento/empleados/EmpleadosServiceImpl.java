package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.excel.EmpleadosPorManagerExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
import es.futurespace.intranet.service.fichajes.ProcedenciaEnum;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.empleados.EmpleadosUtil;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.*;
import static es.futurespace.intranet.utils.enums.ErroresEnum.RESERVED_NAMES;
import static es.futurespace.intranet.utils.enums.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;
import static java.time.temporal.ChronoUnit.DAYS;


@Service
public class EmpleadosServiceImpl implements EmpleadosService {

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(EmpleadosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final AuthenticationFacade principal;
    private final EmpleadosRepository empleadosRepository;

    private final ProyectoRepository proyectoRepository;
    private final CalendarioVacacionesRepository calendarioVacacionesRepository;

    private final RolesService rolesService;

    private final EmpleadosPorManagerExcelView empleadosDeManagerExcelView;

    private final GestionTarjetasService gestionTarjetasService;

    private final RolesEmpleadoRepository rolesEmpleadoRepository;

    private final ProyectoService proyectoService;

    @Autowired
    public EmpleadosServiceImpl(AuthenticationFacade principal, EmpleadosRepository empleadosRepository, RolesService rolesService, EmpleadosPorManagerExcelView empleadosDeManagerExcelView, GestionTarjetasService gestionTarjetasService, RolesEmpleadoRepository rolesEmpleadoRepository, @Lazy ProyectoService proyectoService, ProyectoRepository proyectoRepository, CalendarioVacacionesRepository calendarioVacacionesRepository) {
        this.principal = principal;
        this.empleadosRepository = empleadosRepository;
        this.rolesService = rolesService;
        this.empleadosDeManagerExcelView = empleadosDeManagerExcelView;
        this.gestionTarjetasService = gestionTarjetasService;
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;
        this.proyectoService = proyectoService;
        this.proyectoRepository = proyectoRepository;
        this.calendarioVacacionesRepository = calendarioVacacionesRepository;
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
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return empleados;
    }


    /**
     * Metodo que obtiene los empleados activas en un período de tiempo
     *
     * @param userLoggedIn String con el usuario logado
     * @param fechaInicio  Date con la fecha de inicio que selecciona el usuario
     * @param fechaFin     Date con la fecha de final que selecciona el usuario
     * @return listado de objetos EmEmpleados con los emepleados activas en el período seleccionado
     */
    public List<EmEmpleados> getAllActiveEmployeesOnDateRange(Date fechaInicio, Date fechaFin, String userLoggedIn) {
        List<EmEmpleados> empleados;

        try {
            empleados = empleadosRepository.getAllActiveEmployeesOnDateRangeLimited(fechaInicio, fechaFin);
            log.debug(LOG_EJECUACION_SIZE, userLoggedIn, empleados.size());

            return empleados;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }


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
            log.error(LogConstants.LOG_ERROR_GET_LIST, e);
            throw e;
        }
        return empleados;
    }

    public EmEmpleados obtenerEmpleadoAutenticado() throws IntranetException {
        return empleadosRepository.findByIdCiaEmpleado(principal.getLoggedIdCia())
                .orElseThrow(() -> new IntranetException(ErroresEnum.UNAUTHORIZED));
    }

    /**
     * Método para dar de alta un nuevo empleado y asignarle el rol por defecto "ROLE_USER"
     *
     * @param empleado     objeto con los datos del empleado
     * @param userUidCia   idCia del usuario que realiza la petición
     * @param userLoggedIn nombre de usuario que realiza la petición
     * @return devuelve el empleado guardado
     * @throws IntranetException excepción que salta cuando se validan los campos del empleado
     */
    @Transactional
    public EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException {
        try {
            Integer idCiaNuevoEmpleado = empleado.getIdCiaEmpleado();
            // Comprueba que no exista previamente un empleado con ese idCia
            boolean empleadoExiste = employeeExists(idCiaNuevoEmpleado, Constants.CREATE);

            // Realiza la operación de guardado si el empleado no existe previamente
            if (!empleadoExiste) {
                // Valida que no haya nulos en los campos obligatorios
                validateEmployee(empleado, Constants.CREATE, userLoggedIn);

                // Añade el idCia del usuario que realiza el alta
                empleado.setIdCiaUsuarioAlta(userUidCia);

                // Comprueba que el manager existe
                validateExistingManager(empleado.getIdCiaManager());

                // Comprueba que el empleado no sea el manager de su manager
                checkMangerOfManager(empleado);

                //Comprueba que el correo sea extensión @futurespace.com/es
                comprobarCorreo(empleado, userLoggedIn);

                /* Comprueba si al nuevo empleado se le han incluido días de vacaciones y
                 de ser así, se suman al contador "diasVacacionesTotal"
                 */
                Integer diasVacacionesPresente = empleado.getDiasVacacionesPresente();
                Integer diasVacacionesPasado = empleado.getDiasVacacionesPasado();
                Integer diasVacacionesTotales = diasVacacionesPresente + diasVacacionesPasado;
                if (diasVacacionesTotales > 0) {
                    empleado.setDiasVacacionesTotal(diasVacacionesTotales);
                } else {
                    empleado.setDiasVacacionesTotal(0);
                }
                empleadosRepository.save(empleado);

                if (empleado.getTarjeta() != null) {

                    gestionTarjetasService.registerPermanentCardForEmployee(empleado, userLoggedIn, userUidCia);

                    if (empleado.getIdOficina() == 1) {

                        gestionTarjetasService.addCard2RaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), Constants.CONTROL_LOCALIZACION2, userLoggedIn);
                    } else {
                        gestionTarjetasService.addCard2RaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), Constants.CONTROL_LOCALIZACION, userLoggedIn);
                    }

                    if (empleado.isAccesoCPD()) {
                        gestionTarjetasService.addCard2RaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), ProcedenciaEnum.CPD.getNombreOficina(), userLoggedIn);
                    }
                    if (empleado.isAccesoAlmacen()) {
                        gestionTarjetasService.addCard2RaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), ProcedenciaEnum.ALMACEN.getNombreOficina(), userLoggedIn);
                    }
                }

                log.info(LogConstants.LOG_INFO_CREATE_EMPLOYEE);
            }
            // Comprueba que el nuevo empleado ya se ha guardado
            boolean empleadoCreado = employeeExists(idCiaNuevoEmpleado, Constants.CONFIRM);

            if (empleadoCreado) {
                // Parámetros necesarios para asignarle el rol por defecto
                Integer idRoleRoleUser = 8;
                List<Integer> listaNuevoEmpleado = new ArrayList<>();
                listaNuevoEmpleado.add(idCiaNuevoEmpleado);

                // Le asigna el rol por defecto "ROLE_USER"
                rolesService.addRoleToEmpleados(idRoleRoleUser, listaNuevoEmpleado, userLoggedIn);
            }

            return empleado;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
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
            if (employeeExists(idCiaEmpleado, Constants.UPDATE) && employeeExists(idCiaManager, Constants.UPDATE)) {
                empleadosRepository.updateIdCiaManagerEmpleado(idCiaManager, userUidCia, new Timestamp(System.currentTimeMillis()), idCiaEmpleado);
                log.info(Constants.EMPLEADOS_INFO);
            }
            return empleadosRepository.findByIdCiaEmpleadoLimited(idCiaEmpleado);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un empleado
     *
     * @param empleado     Objeto con los datos a actualizar
     * @param userUidCia   idCia del usuario que realiza la petición
     * @param userLoggedIn nombre de usuario que realiza la petición
     * @return devuelve el empleado actualizado
     * @throws IntranetException excepción que se lanza en las validaciones de los campos de empleado
     */
    public EmEmpleados updateEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException {
        try {
            // idCia del empleado que se va a actualizar
            Integer idCiaEmpleadoActualizado = empleado.getIdCiaEmpleado();
            // Comprueba que el empleado a actualizar exista
            boolean empleadoExiste = employeeExists(idCiaEmpleadoActualizado, Constants.UPDATE);

            if (empleadoExiste) {
                // Valida que no haya nulos en los campos obligatorios
                validateEmployee(empleado, Constants.UPDATE, userLoggedIn);

                // Comprueba que el manager existe
                validateExistingManager(empleado.getIdCiaManager());

                // Comprueba que el empleado no sea el manager de su manager
                checkMangerOfManager(empleado);

                //Comprueba que el correo sea extension @futurespace.com/es
                comprobarCorreo(empleado, userLoggedIn);

                String tarjeta = empleado.getTarjeta();
                BigDecimal horasSemanales = empleado.getHorasSemanales();
                Date fechaAltaCia = empleado.getFechaAltaCia();
                Date fechaBajaCia = empleado.getFechaBajaCia();
                String nombre = empleado.getNombre();
                String primerApellido = empleado.getPrimerApellido();
                String segundoApellido = empleado.getSegundoApellido();
                String email = empleado.getEmail();
                Integer idPuesto = empleado.getIdPuesto();
                Integer idOficina = empleado.getIdOficina();
                boolean excluidoNotificaciones = empleado.isExcluidoNotificaciones();
                Integer idCiaManager = empleado.getIdCiaManager();
                Integer diasVacacionesPasado = empleado.getDiasVacacionesPasado();
                boolean vacacionesPasadoNoCaducan = empleado.isVacacionesPasadoNoCaducan();
                Integer diasVacacionesPresente = empleado.getDiasVacacionesPresente();
                Integer diasVacacionesFuturo = empleado.getDiasVacacionesFuturo();
                Integer diasVacacionesTotales = diasVacacionesPresente + diasVacacionesPasado;
                boolean accesoCPD = empleado.isAccesoCPD();
                boolean accesoAlmacen = empleado.isAccesoAlmacen();

                EmEmpleados empleadoSinActualizar = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado())
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));


                if (empleadoSinActualizar.getTarjeta() != null) {
                    try {
                        gestionTarjetasService.deleteCardForEmployee(empleadoSinActualizar.getIdCiaEmpleado(), userLoggedIn);

                        if (empleado.getIdOficina() == 1) {

                            gestionTarjetasService.deleteCardFromRaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), Constants.CONTROL_LOCALIZACION2, userLoggedIn);
                        } else {
                            gestionTarjetasService.deleteCardFromRaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), Constants.CONTROL_LOCALIZACION, userLoggedIn);
                        }

                    } catch (Exception e) {
                        log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                        errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
                    }
                }

                empleadosRepository.updateEmployee(idCiaEmpleadoActualizado, tarjeta, accesoCPD, accesoAlmacen, horasSemanales, fechaAltaCia, fechaBajaCia, nombre, primerApellido, segundoApellido, email, idPuesto, idOficina, excluidoNotificaciones, idCiaManager, diasVacacionesPasado, vacacionesPasadoNoCaducan, diasVacacionesPresente, diasVacacionesFuturo, diasVacacionesTotales, userUidCia);

                if (empleado.getTarjeta() != null) {

                    if (empleado.getIdOficina() == 1) {

                        gestionTarjetasService.addCard2RaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), Constants.CONTROL_LOCALIZACION2, userLoggedIn);
                    } else {
                        gestionTarjetasService.addCard2RaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), Constants.CONTROL_LOCALIZACION, userLoggedIn);
                    }

                    gestionTarjetasService.registerPermanentCardForEmployee(empleado, userLoggedIn, userUidCia);

                    if (empleado.isAccesoCPD()) {
                        gestionTarjetasService.addCard2RaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), ProcedenciaEnum.CPD.getNombreOficina(), userLoggedIn);
                    }
                    if (empleado.isAccesoAlmacen()) {
                        gestionTarjetasService.addCard2RaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), ProcedenciaEnum.ALMACEN.getNombreOficina(), userLoggedIn);
                    }
                }


                log.info(Constants.EMPLEADOS_INFO);
            }
            return empleado;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que comprueba si un empleado ya existe y dependiendo de la operación, realiza una acción.
     * Operación de alta: Si el idCia ya existe, lanza una excepción. Si no existe, devuelve "false" y continúa
     * el proceso de alta
     * Operación de actualización: Si el idCia ya existe, devuelve "true" y continúa con el proceso de actualización.
     * En caso de que el idCia no exista, salta una excepción
     *
     * @param idCiaEmpleado idCia del Empleado que se da de alta o actualiza
     * @param operation     operación que se está realizando en la comprobación: alta o actualización de un empleado
     * @return devuelve true o false en función del resultado y de la operación
     * @throws IntranetException excepción que salta cuando no se encuentra
     */
    private boolean employeeExists(Integer idCiaEmpleado, String operation) throws IntranetException {
        EmEmpleados empleadoExistente;
        boolean empleadoExiste = false;
        try {
            empleadoExistente = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
            if (empleadoExistente != null && (operation.equals(Constants.UPDATE) || operation.equals(Constants.CONFIRM))) {
                empleadoExiste = true;
                log.info(Constants.EMPLEADOS_INFO2);
            } else if (empleadoExistente == null && operation.equals(Constants.CREATE)) {
                log.info(LogConstants.LOG_ERROR_COMPANY_ID_FREE, idCiaEmpleado);
            } else if (empleadoExistente != null && operation.equals(Constants.CREATE)) {
                throw new IntranetException(ErroresEnum.ID_CIA_ALREADY_EXISTS);
            } else {
                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
            }
        } catch (Exception e) {
            if (operation.equals(Constants.UPDATE)) {
                log.error(LogConstants.LOG_ERROR_EMPLOYEE_NOT_FOUND, idCiaEmpleado, e);
            } else {
                log.error(LogConstants.LOG_ERROR_COMPANY_EXIST, idCiaEmpleado, e);
            }
            throw e;
        }
        return empleadoExiste;
    }

    public Integer bajaEmpleado(Integer id, Integer userUidCia, String userLoggedIn) throws IntranetException {
        try {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(id)
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
            if (empleado == null) {
                log.error(LOG_EMPLEADO_IDCIA_NOT_FOUND, userLoggedIn, id, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
            }
            empleado.setFechaBajaCia(new Date(System.currentTimeMillis()));
            empleadosRepository.save(empleado);
            log.debug(LogConstants.LOG_EMPLOYEE_BAJA, userLoggedIn, id, empleado.getFechaBajaCia());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return 0;
    }

    private int calculoVacacionesPagarEmpleadoBaja(EmEmpleados empleado, Integer diasPendientes) {
        log.info("EmpleadoResource - calculoVacacionesPagarEmpleadoBaja -Empleado {} - Se comienza el calculo de los dias de vaciones a pagar", empleado.getIdCiaEmpleado());

        // ACTUALMENTE IMPLEMENTADO EN V2
        Year year = Year.now();

        float diasVacacionesPasado = 0;

        //Días de vacaciones correspondientes a un periodo anual
        Integer diasVacacionesPeriodo = (calendarioVacacionesRepository.getDiasVacacionesAnualTotal(year.getValue()));

        //Fecha de inicio para contabilizar el periodo, 1 de Enero si lleva trabajando desde antes de esta fecha
        LocalDate fechaInicioCalculo = empleado.getFechaAltaCia().toLocalDate().getYear() >= LocalDate.now().getYear() ?
                empleado.getFechaAltaCia().toLocalDate() : LocalDate.ofYearDay(LocalDate.now().getYear(), 1).minusDays(1);

        LocalDate fechaBaja;

        if (empleado.getFechaBajaCia() != null) {
            fechaBaja = empleado.getFechaBajaCia().toLocalDate();
        } else {
            Date fechaBajaDate = new Date(System.currentTimeMillis());
            fechaBaja = fechaBajaDate.toLocalDate();
        }

        //Días trabajados entre la fecha de inicio y la fecha de baja
        float diasTrabajados = DAYS.between(fechaInicioCalculo, fechaBaja);
        //Días entre la fecha de inicio y el fin de año
        float diasFAltaAFinAnio = DAYS.between(fechaInicioCalculo, LocalDate.of(LocalDate.now().getYear(), Month.DECEMBER, 31)) + 1;
        //Dias de vacaciones que corresponden al empleado según los días trabajados comparados con un periodo desde la fecha de inicio a la fecha de fin de año
        float diasCorrespondientes = (diasFAltaAFinAnio * diasVacacionesPeriodo) / 365;

        //Si la fecha de caducidad es posterior a la fecha actual no se tendran en cuenta los dias de vacaciones del año anterior
        if (calendarioVacacionesRepository.getFechaCaducidadVacaciones(year.getValue()).after(new Date(System.currentTimeMillis()))) {
            diasVacacionesPasado = empleado.getDiasVacacionesPasado();
        }

        //Dias de vacaciones que corresponden al empleado según los días trabajados comparados con un periodo desde la fecha de inicio a fecha de baja
        float diasVacacionesCorrespondientes = ((diasTrabajados * diasCorrespondientes) / diasFAltaAFinAnio) + diasVacacionesPasado;

        //Días de vacaciones disfrutados
        float diasDisfrutados = diasCorrespondientes - diasPendientes;

        //Días a pagar según los cálculos anteriores
        long roundedDAP = (long) Math.ceil(diasVacacionesCorrespondientes);

        // OTRAS FORMAS DE HACERLO
        // Obtener mediante una regla de tres cuántos días de vacaciones le corresponden al empleado por sus días trabajados sabiendo que
        // cada X días trabajados corresponden Y días de vacaciones. Luego se eliminan los días ya disfrutados o se suman días si hubiese vacaciones pasadas no disfrutadas

        // Obtener los días de vacaciones del empleado al inicio del año (o los que le dan en el mes que entra a la empresa),
        // obtener los días que le darían al empleado si entrase el día que abandona la empresa. Se restan los días y se obtienen
        // los que corresponden a ese periodo de tiempo. Luego se eliminan los días ya disfrutados o se suman días si hubiese vacaciones pasadas no disfrutadas
        log.info("-Empleado {} - diasVacacionesPeriodo=[{}],  diasPendientes=[{}],  fechaInicioCalculo=[{}], " +
                        "fechaBaja=[{}], diasTrabajados=[{}],  diasFAltaAFinAnio=[{}], diasVacacionesCorrespondientes=[{}], " +
                        "diasCorrespondientes=[{}],  " + "diasDisfrutados=[{}],  diasAPagar=[{}],   ",
                empleado.getIdCiaEmpleado(), diasVacacionesPeriodo, diasPendientes,
                fechaInicioCalculo, fechaBaja, diasTrabajados, diasFAltaAFinAnio, diasVacacionesCorrespondientes,
                diasCorrespondientes, diasDisfrutados, diasCorrespondientes);

        return Math.toIntExact(roundedDAP);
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
            log.error(LogConstants.LOG_ERROR_GET_LIST2, e);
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
            empleados = empleadosRepository.findEmpleadosWithIdRol(idRol);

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
            return managers.stream().map(m -> new EmpleadosDTO(m.getIdCiaEmpleado(), m.getNombre(), m.getPrimerApellido(), m.getSegundoApellido(), m.getEmail(), m.getRoles(), m.getOficina(), m.getPuesto())).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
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
                if (auxManagers.stream().filter(manager -> manager.getIdCiaEmpleado().equals(idCia)).findAny().orElse(null) == null)
                    throw new IntranetException(ErroresEnum.MANAGER_NOT_EXIST);
            }
            for (Integer idEmpleado : empleados) {
                countEmployees.add(empleadosRepository.countEmployeesAssigned2Manager(idEmpleado));
            }

            return countEmployees;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para obtener los empleados activos que se pueden asignar a un determinado manager, se excluyen a los que
     * estan dados de baja y al propio manager. Despues de obtener la lista de la base de datos se eliminan de ella, en
     * caso necesario los managers que estén por encima en la jerarquia de este manager. Para evitar por ejemplo que se
     * asigne como manager de su propio manager.
     *
     * @param idCiaManager idCia del manager al que no deben tener los empleados
     * @return empleadosDeManager listado con los empleados del manager
     * @throws IntranetException si el id de algún manager no existe
     */
    public List<EmpleadoManagerSelectorDTO> getAllActiveEmpleadosCanBeAssigned2ThisManager(Integer idCiaManager) throws IntranetException {
        List<EmEmpleados> auxManagers = empleadosRepository.findAllManagers();
        List<EmEmpleados> empleadosList;
        EmEmpleados manager2Check;

        if (auxManagers.stream().filter(manager -> manager.getIdCiaEmpleado().equals(idCiaManager)).findAny().orElse(null) == null) {
            throw new IntranetException(ErroresEnum.MANAGER_NOT_EXIST);
        }

        try {
            empleadosList = empleadosRepository.findActiveEmpleadosCanBeAssigned2ThisManager(idCiaManager);
            try {
                manager2Check = empleadosRepository.findByIdCiaEmpleado(idCiaManager)
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
                //This line is to check if there is a StackOverFlowError
                manager2Check.toString();
            } catch (StackOverflowError e) {
                log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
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
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

        return empleadosList.stream().map(e -> EmpleadosUtil.generarEmpleadoManagerSelectorDTO(e)).collect(Collectors.toList());
    }

    /**
     * Metodo para obtener los empleados activos en un rango de fechas buscando por su manager
     *
     * @param fechaInicio    Date con la fecha de inicio que selecciona el usuario
     * @param fechaFin       Date con la fecha de final que selecciona el usuario
     * @param idsCiaManagers Lista de enteros con las ids de los managers en la compañía
     * @return empleadosDeManager listado con los empleados del manager
     */
    public List<EmEmpleados> getAllActiveEmployeesOnDateRangeByManager(Date fechaInicio, Date fechaFin, List<Integer> idsCiaManagers) {

        List<EmEmpleados> empleadosDeManager;

        empleadosDeManager = empleadosRepository.findEmployeesByIdCiaManagerOnDateRange(fechaInicio, fechaFin, idsCiaManagers);


        return empleadosDeManager;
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

            if (idCiaManagers == null) {
                throw new IntranetException(ErroresEnum.ID_CIA_MANAGER_LIST_NULL);
            }
            if (idCiaManagers.isEmpty()) {
                auxManagers = empleadosRepository.findAllManagers();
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
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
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
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que devuelve una lista de empleados según el idCiaManager
     *
     * @param idCiaManager id del manager
     * @return Lista de empleados con el mismo idCiaManager
     */
    @Override
    public List<EmEmpleados> getEmployeeByIdCiaManager(Integer idCiaManager) throws IntranetException {

        try {
            return empleadosRepository.getEmployeeByIdCiaManager(idCiaManager);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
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
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método para saber si el usuario tiene el rol de MANAGER
     *
     * @return un empleado
     */
    public EmEmpleados getManagerUser() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            //Guarda el usuario si es MANAGER
            List<Integer> rolesUser = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid());
            if (rolesUser.contains(ROLE_MANAGER.getIdRol())) {
                EmEmpleados a = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
                log.info(a);
                return a;

            } else {
                return null;
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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
                listaEmpleados = empleadosRepository.findEmpleadoByIdCiaManager(idsEmpleadosManager);
            } else { //En el caso de no filtrar por ningún manager, se devuelven todos.
                idMan = empleadosRepository.findAllIdCiaManagersActive();
                listaEmpleados = empleadosRepository.findEmpleadoByIdCiaManager(idMan);
            }

            Map<String, Object> mapa = new HashMap<>();
            mapa.put(Constants.MANAGER, idMan);
            mapa.put(Constants.EMPLEADOS, listaEmpleados);

            response.setHeader(Constants.CONTENT_DISPOSITION, "attachment; filename=\"empleadosPorManager.xlsx\"");
            return new ModelAndView(empleadosDeManagerExcelView, mapa);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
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
    public EmEmpleados updateVacationDaysEmployee(Integer idCiaEmpleado, int consumedPastDays, int consumedPresentDays, int consumedOverexertionDays, Integer idCiaUsuarioModi) throws IntranetException {
        String userLoggedIn = idCiaUsuarioModi == 0 ? empleadosRepository.findByIdCiaEmpleado(idCiaUsuarioModi)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND)).getNombre() : SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_VACATION_DAYS_IDCIA, userLoggedIn, idCiaEmpleado, consumedPastDays, consumedPresentDays, consumedOverexertionDays);

        try {
            /* Validate input params */
            EmEmpleados employee = findEmpleadoByIdCia(idCiaEmpleado);
            if (employee == null) {
                log.error(LogConstants.LOG_NOT_FOUND_IDCIA, userLoggedIn, idCiaEmpleado, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
            }

            Integer pendingPastDays = Optional.ofNullable(empleadosRepository.findPastVacationDaysEmployee(idCiaEmpleado)).orElse(0);
            Integer pendingPresentDays = Optional.ofNullable(empleadosRepository.findPresentVacationDaysEmployee(idCiaEmpleado)).orElse(0);
            Integer pendingOverexertionDays = Optional.ofNullable(empleadosRepository.findOverexertionVacationDaysEmployee(idCiaEmpleado)).orElse(0);
            Integer totalDays = Optional.ofNullable(employee.getDiasVacacionesTotal()).orElse(0);

            /* Check the update calling is valid */
            validateVacationDaysUpdate(consumedPastDays, pendingPastDays, consumedPresentDays, pendingPresentDays, consumedOverexertionDays, pendingOverexertionDays, totalDays);

            /* Calculate new value for past and present vacation days */
            Integer updatedPastDays = pendingPastDays - consumedPastDays;
            Integer updatedPresentDays = pendingPresentDays - consumedPresentDays;
            Integer updatedOverexertionDays = pendingOverexertionDays - consumedOverexertionDays;

            /* Saving new values in the employee*/
            empleadosRepository.updatePastVacationDaysEmployee(idCiaEmpleado, updatedPastDays, idCiaUsuarioModi);
            empleadosRepository.updatePresentVacationDaysEmployee(idCiaEmpleado, updatedPresentDays, idCiaUsuarioModi);
            empleadosRepository.updateOverexertionDaysEmployee(idCiaEmpleado, updatedOverexertionDays, idCiaUsuarioModi);


            return empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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
            log.error(LogConstants.LOG_HOURS_PER_WEER_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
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
        // Valida que el email no esté siendo utilizado en un empleado activo
        else {
            List<Object> listaEmailsEmpleadosActivos = new ArrayList<>();

            // Obtiene la lista de emails de empleados activos para el alta
            if (operation.equals(Constants.CREATE)) {
                listaEmailsEmpleadosActivos = empleadosRepository.getEmailsListOfActivesEmployees();
            }
            /* Obtiene la lista de emails de empleados activos para la actualización, excluyendo el que
            hay  guardado previamente antes de la actualización.

            Esto evita que se dé un falso positivo cuando se va a actualizar un empleado
             */
            else if (operation.equals(Constants.UPDATE)) {
                listaEmailsEmpleadosActivos = empleadosRepository.getEmailsListOfActivesEmployeesExceptIdCiaEmpleado(idCiaEmpleado);
            }

            boolean emailExiste = listaEmailsEmpleadosActivos.contains(email);

            if (emailExiste) {
                log.error(LogConstants.LOG_EMAIL_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EMAIL_ALREADY_EXISTS);
            }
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

        if (newPastDays < 0 || newPastDays > totalDays || newPresentDays < 0 || newPresentDays > totalDays || newOverexertionDays < 0 || newOverexertionDays > totalDays || (newPastDays + newPresentDays + newOverexertionDays) > totalDays) {
            log.error(LogConstants.LOG_CALCULE_VD, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EXCEEDED_NUMBER_VACATION_DAYS_REQUESTED);
        }
    }

    ////////////////////////////// Fichajes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método que busca a un empleado por su tarjeta, si no lo encuentra devuelve -1
     *
     * @param tarjeta La tarjeta del empleado
     * @return El id cia del empleado, o -1
     */
    @Override
    public Integer getIdEmpleadoByTarjeta(String tarjeta) {
        List<EmEmpleados> empleadoPorTarjeta = empleadosRepository.findEmpleadoByTarjeta(tarjeta);
        if (empleadoPorTarjeta.isEmpty()) return -1;
        else return empleadoPorTarjeta.get(0).getIdCiaEmpleado();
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
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public Page<EmpleadoManagerSelectorDTO> getEmpleados(Boolean activos, String originView, Pageable page, String userTextFilter, Integer idCiaEmpleado) throws IntranetException {

        Integer idCiaEmpleadoLogueado = SecurityUtils.getCurrentUserUidCia();
        List<String> listRoles = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND))
                .getRoles().stream().map(CtRoles::getNombre).collect(Collectors.toList());
        Page<EmEmpleados> emEmpleados = null;

        if(originView == null){
            originView = "";
        }

        //Solo Rol de Jefe de proyecto
        if (listRoles.contains(ROLE_JEFE_PROYECTO.getNombre()) && (originView.equals(Constants.RT)) || (originView.isEmpty() & listRoles.contains(ROLE_JEFE_PROYECTO))) {

            emEmpleados = this.getEmpleadosPorRT(userTextFilter, page, idCiaEmpleadoLogueado, activos);

            if (emEmpleados.getContent().isEmpty()) {
                throw new IntranetException(ErroresEnum.PL_DOES_NOT_EXIST_EMPLOYEES);
            }

            //Rol de Manager
        } else if (listRoles.contains(ROLE_MANAGER.getNombre()) && (originView.equals(Constants.MANAGER) ||
                originView.equals(Constants.SOLICITUD_SOBREESFUERZO))) {

            emEmpleados = this.getEmpleadosPorManager(userTextFilter, page, idCiaEmpleadoLogueado, activos);

            if (emEmpleados.getContent().isEmpty()) {
                throw new IntranetException(ErroresEnum.MANAGER_DOES_NOT_EXIST_EMPLOYEES);
            }

            //Rol de Validador
        } else if (listRoles.contains(ROLE_VALIDADOR.getNombre()) && (originView.equals(Constants.VALIDADOR))) {
            emEmpleados = this.getEmpleadosPorValidador(userTextFilter, page, activos);

            //Rol de Resp comercial
        } else if (listRoles.contains(ROLE_RESP_COMERCIAL.getNombre()) && originView.equals(Constants.RC)) {

            emEmpleados = this.getEmpleadosPorRC(userTextFilter, page, idCiaEmpleadoLogueado, activos);

            //Selector de responsables comerciales
        } else if (originView.equals(Constants.SELECTOR_RESPONSABLES_COMERCIALES)) {
            emEmpleados = this.getResponsablesComerciales(userTextFilter, page, activos);

            //Selector de responsables tecnicos
        } else if (originView.equals(Constants.SELECTOR_RESPONSABLES_COMERCIALESS_TECNICOS)) {
            emEmpleados = this.getResponsablesTecnicos(userTextFilter, page, activos);

            //Selector de managers
        } else if (originView.equals(Constants.SELECTOR_MANAGERS)) {
            emEmpleados = this.getManagers(userTextFilter, page, activos);

            //Obtener los empleados que pueden ser asignados al manager seleccionado
        } else if (originView.equals(Constants.EMPLEADOS_MANAGER) && idCiaEmpleado != null) {

            List<EmEmpleados> empleadosQuePuedenSerManager = getEmpleadosQuePuedenSerManager(idCiaEmpleado, activos, userTextFilter);
            final int start = (int) page.getOffset();
            final int end = Math.min((start + page.getPageSize()), empleadosQuePuedenSerManager.size());
            emEmpleados = new PageImpl<>(empleadosQuePuedenSerManager.subList(start, end), page, empleadosQuePuedenSerManager.size());

        }
        //En caso de combinación de roles todos los empleados
        else {
            emEmpleados = this.getEmpleadosPorAdmin(userTextFilter, page, activos);
        }

        if (emEmpleados != null) {
            return new PageImpl<>(emEmpleados.getContent().stream().map(EmpleadosUtil::generarEmpleadoManagerSelectorDTO).collect(Collectors.toList()), page, emEmpleados.getTotalElements());
        } else {
            throw new IntranetException(ErroresEnum.THERE_ARE_NOT_EMPLOYEES);
        }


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

    public Page<EmEmpleados> getEmpleadosPorValidador(String userTextFilter, Pageable page, boolean activos) {
        Page<EmEmpleados> emEmpleados;
        if (activos) {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosValidadoresActivos(page);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosValidadoresActivosByNombreAndIdCiaEmpleadoAndApellidos(page, userTextFilter);
            }
        } else {
            if (userTextFilter.isEmpty()) {
                emEmpleados = empleadosRepository.getEmpleadosValidadores(page);
            } else {
                emEmpleados = empleadosRepository.getEmpleadosValidadoresByNombreAndIdCiaEmpleadoAndApellidos(page, userTextFilter);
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
            if (!userTextFilter.isEmpty()) {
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
                emEmpleados = empleadosRepository.getManagers(page);
            } else {
                emEmpleados = empleadosRepository.getManagersAndNombreAndIdCiaEmpleadoAndApellidos(page, userTextFilter);
            }
        }
        return emEmpleados;
    }


    @Override
    public Integer calculaDiasAPagarAEmpleadoDadoDeBaja(Integer idEmpleado) throws IntranetException {
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(idEmpleado)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        //Obtener días de vacaciones a pagar
        return calculoVacacionesPagarEmpleadoBaja(empleado, empleado.getDiasVacacionesTotal());
    }


    public List<EmEmpleados> getEmpleadosQuePuedenSerManager(Integer idCiaManager, Boolean activos, String userTextFilter) throws IntranetException {
        List<EmEmpleados> auxManagers = empleadosRepository.findAllManagers();
        List<EmEmpleados> empleadosList;
        EmEmpleados manager2Check;

        if (auxManagers.stream().filter(manager -> manager.getIdCiaEmpleado().equals(idCiaManager)).findAny().orElse(null) == null) {
            throw new IntranetException(ErroresEnum.MANAGER_NOT_EXIST);
        }

        try {
            if (activos) {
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
                log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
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
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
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
            return empleados.stream().map(e -> new EmpleadosDTO(e.getIdCiaEmpleado(), e.getNombre(), e.getPrimerApellido(), e.getSegundoApellido(), e.getEmail(), e.getRoles(), e.getOficina(), e.getPuesto())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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
        if (manager.getIdCiaManager().equals(empleado.getIdCiaEmpleado())) {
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
        List<EmEmpleados> todosManagers = empleadosRepository.findEmpleadosWithIdRol(6);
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

        final Pattern PATTERN = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher MATCHER = PATTERN.matcher(correo);

        if (!MATCHER.find()) {
            log.error(LogConstants.LOG_EXT_CORREO_FUTURE,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(RESERVED_NAMES);
        }
    }

}
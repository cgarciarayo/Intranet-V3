package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.excel.EmpleadosPorManagerExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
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
import es.futurespace.intranet.utils.empleados.EmpleadosUtil;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.ProcedenciaEnum;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.Year;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.Constants.USER_LOGGED;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_EMPLEADO_IDCIA_NOT_FOUND;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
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


    public EmpleadosServiceImpl(AuthenticationFacade principal, EmpleadosRepository empleadosRepository, EmailService emailService, RolesService rolesService, EmpleadosPorManagerExcelView empleadosDeManagerExcelView, SolicitudesVacacionesRepository solicitudesVacacionesRepository, GestionTarjetasService gestionTarjetasService, RolesEmpleadoRepository rolesEmpleadoRepository, @Lazy ProyectoService proyectoService, ProyectoRepository proyectoRepository, CalendarioVacacionesRepository calendarioVacacionesRepository, ValidadoresRepository validadoresRepository, EquiposTrabajoRepository equiposTrabajoRepository, @Lazy VacacionesService vacacionesService, PeriodosVacacionesRepository periodosVacacionesRepository) {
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
            boolean empleadoExiste = empleadosRepository.existsByIdCiaEmpleado(empleado.getIdCiaEmpleado());

            // Realiza la operación de guardado si el empleado no existe previamente
            if (!empleadoExiste) {
                // Valida que no haya nulos en los campos obligatorios
                validateEmployee(empleado, EmpleadoConstants.CREATE, userLoggedIn);

                // Añade el idCia del usuario que realiza el alta
                empleado.setIdCiaUsuarioAlta(userUidCia);

                // Comprueba que el manager existe
                validateExistingManager(empleado.getIdCiaManager());

                // Comprueba que el empleado no sea el manager de su manager
                checkMangerOfManager(empleado);

                //Comprueba que el correo sea extensión @futurespace.com/es
                comprobarCorreo(empleado, userLoggedIn);

                //Comprueba que no exista empleado con el mismo email que esté activo. Puede haber dos con mismo email si uno no está activo
                isValidMail(empleado);

                /* Comprueba si al nuevo empleado se le han incluido días de vacaciones y
                 de ser así, se suman al contador "diasVacacionesTotal"
                 */
                Integer diasVacacionesPresente = empleado.getDiasVacacionesPresente() != null ? empleado.getDiasVacacionesPresente() : 0;
                Integer diasVacacionesPasado = empleado.getDiasVacacionesPasado() != null ? empleado.getDiasVacacionesPasado() : 0;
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
                boolean empleadoCreado = empleadosRepository.existsByIdCiaEmpleado(idCiaNuevoEmpleado);

                //Comprueba que el empleado se ha guardado.
                if (empleadoCreado) {
                    // Parámetros necesarios para asignarle el rol por defecto
                    Integer idRoleRoleUser = 8;
                    List<Integer> listaNuevoEmpleado = new ArrayList<>();
                    listaNuevoEmpleado.add(idCiaNuevoEmpleado);

                    // Le asigna el rol por defecto "ROLE_USER"
                    rolesService.addRoleToEmpleados(idRoleRoleUser, listaNuevoEmpleado, userLoggedIn);
                }
                EmEmpleados managerEmpleado=empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaManager())
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
                boolean vacacionesPasadoNoCaducan = empleado.isVacacionesPasadoNoCaducan();
                if (diasVacacionesPasado > 0 && vacacionesPasadoNoCaducan){
                    //Enviar correo a Empleado y Mánager
                    emailService.avisoVacacionesNoCaducan(userLoggedIn,empleado,managerEmpleado);
                }
                log.info(LogConstants.LOG_INFO_CREATE_EMPLOYEE,USER_LOGGED);
            }
            if(empleadoExiste == true) //Cuando el codigo introducido en el formulario ya existe para otro empleado, no se guardará en BBDD...
            {
                empleado = null; //...y se devolverá "null".
            }
            return empleado;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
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
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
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
            boolean empleadoExiste = empleadosRepository.existsByIdCiaEmpleado(empleado.getIdCiaEmpleado());

            if (empleadoExiste) {
                // Valida que no haya nulos en los campos obligatorios
                validateEmployee(empleado, EmpleadoConstants.UPDATE, userLoggedIn);

                // Comprueba que el manager existe
                validateExistingManager(empleado.getIdCiaManager());

                // Comprueba que el empleado no sea el manager de su manager
                checkMangerOfManager(empleado);

                //Comprueba que el correo sea extension @futurespace.com/es
                comprobarCorreo(empleado, userLoggedIn);

                //Comprueba si el email del empleado ya existe
                isValidMail(empleado);

                //Obtener el empleado sin actualizar para después conseguir el valor que tienen los días de vacaciones a pasado
                EmEmpleados empleadoAntesDeActualizar = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado())
                        .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
                // Guarda el valor actual de `diasVacacionesPasado`
                Integer oldDiasVacacionesPasado = empleadoAntesDeActualizar.getDiasVacacionesPasado() != null
                        ? empleadoAntesDeActualizar.getDiasVacacionesPasado() : 0;

                /*************************************************************************************************
                 * Modificación: variable con la que se comprueba si la tarjeta se ha cambiado en el formulario. *
                 *************************************************************************************************/
                Boolean actualizarTarjetaRaspberry = false;

                String tarjeta = empleado.getTarjeta();
                BigDecimal horasSemanales = empleado.getHorasSemanales();
                Date fechaAltaCia = empleado.getFechaAltaCia();
                Date fechaBajaCia = empleado.getFechaBajaCia();
                String nombre = empleado.getNombre();
                String primerApellido = empleado.getPrimerApellido();
                String segundoApellido = empleado.getSegundoApellido();
                String email = empleado.getEmail();
                Integer idUnidadEjecucion = empleado.getIdUnidadEjecucion();
                Integer idPuesto = empleado.getIdPuesto();
                Integer idOficina = empleado.getIdOficina();
                boolean excluidoNotificaciones = empleado.isExcluidoNotificaciones();
                boolean esManager = empleado.isEsManager();
                Integer idCiaManager = empleado.getIdCiaManager();
                Integer diasVacacionesPasado = empleado.getDiasVacacionesPasado();
                if(diasVacacionesPasado == null){
                    diasVacacionesPasado = 0;
                }
                boolean vacacionesPasadoNoCaducan = empleado.isVacacionesPasadoNoCaducan();
                Integer diasVacacionesPresente = empleado.getDiasVacacionesPresente();
                if(diasVacacionesPresente == null){
                    diasVacacionesPresente = 0;
                }
                Integer diasSobreesfuerzo = empleado.getDiasSobreesfuerzo();
                if(diasSobreesfuerzo == null){
                    diasSobreesfuerzo = 0;
                }
                Integer diasVacacionesFuturo = empleado.getDiasVacacionesFuturo();
                if(diasVacacionesFuturo == null){
                    diasVacacionesFuturo = 0;
                }
                boolean accesoCPD = empleado.isAccesoCPD();
                boolean accesoAlmacen = empleado.isAccesoAlmacen();

                EmEmpleados empleadoSinActualizar = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado())
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

                Integer diasVacacionesTotales;

                Integer diasVacionesPresentesSinActualizar = empleadoSinActualizar.getDiasVacacionesPresente() != null ? empleadoSinActualizar.getDiasVacacionesPresente() : 0;

                if(diasVacionesPresentesSinActualizar.equals(diasVacacionesPresente)){
                    diasVacacionesTotales  = 22;
                }
                else{
                    diasVacacionesTotales = diasVacacionesPresente + diasVacacionesPasado;

                }

                /******************************************************************************
                 * Modificación: se comprueba si el número de la tarjeta para las RaspBerry   *
                 * se ha cambiado en el formulario, y por tanto hay que actualizarla en       *
                 * BBDD (if línea 399 e if línea 434). Se ha realizado esta modificación      *
                 * porque siempre borraba y actualizaba los números de las tarjetas.          *
                 ******************************************************************************/
                if(empleadoSinActualizar.getTarjeta() != null) {
                    if (!empleadoSinActualizar.getTarjeta().equals(empleado.getTarjeta())) //Solo borrará si se ha cambiado el número de la tarjeta.
                    {
                        actualizarTarjetaRaspberry = true;

                        try {
                            gestionTarjetasService.deleteCardForEmployee(empleadoSinActualizar.getIdCiaEmpleado(), userLoggedIn);

                            if (empleado.getIdOficina() == 1) {
                                gestionTarjetasService.deleteCardFromRaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), Constants.CONTROL_LOCALIZACION2, userLoggedIn);
                            } else {
                                gestionTarjetasService.deleteCardFromRaspBerry(empleado.getIdCiaEmpleado().toString(), empleado.getTarjeta(), Constants.CONTROL_LOCALIZACION, userLoggedIn);
                            }

                        } catch (Exception e) {
                            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                        }

                    }
                }
                List<PrEquiposTrabajo> equiposTrabajo = equiposTrabajoRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado());
                for(PrEquiposTrabajo e: equiposTrabajo){
                    e.setFechaFin(fechaBajaCia);
                }


                empleadosRepository.updateEmployeeEsManager(idCiaEmpleadoActualizado, tarjeta, accesoCPD, accesoAlmacen, horasSemanales,
                        fechaAltaCia, fechaBajaCia, nombre, primerApellido, segundoApellido, idUnidadEjecucion, email, idPuesto, idOficina,
                        excluidoNotificaciones, esManager, idCiaManager, diasVacacionesPasado, vacacionesPasadoNoCaducan, diasVacacionesPresente,
                        diasSobreesfuerzo, diasVacacionesFuturo, diasVacacionesTotales, userUidCia);
                EmEmpleados managerEmpleado=empleadosRepository.findByIdCiaEmpleado(idCiaManager)
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
                //Se comprueba que se haya modificado el manager
                if(!empleadoSinActualizar.getIdCiaManager().equals(idCiaManager)){
                    //Enviar correo a Empleado y Mánager
                    emailService.avisoManager(userLoggedIn,empleado,managerEmpleado);
                }
                //Enviar mail si se modifican las vaciones del año anterior y estaban a 0
                if (oldDiasVacacionesPasado == 0 && diasVacacionesPasado > 0 && vacacionesPasadoNoCaducan){
                    //Enviar correo a Empleado y Mánager
                    emailService.avisoVacacionesNoCaducan(userLoggedIn,empleado,managerEmpleado);
                }

                if(actualizarTarjetaRaspberry == true) /*Solo actualizará si se ha borrado la antigua previamente.*/
                {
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
                }

                log.info(EmpleadoConstants.EMPLEADOS_INFO);
            }
            return empleado;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

//
//    public Integer bajaEmpleado(Integer id, Integer userUidCia, String userLoggedIn) throws IntranetException {
//        try {
//            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(id)
//                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
//            if (empleado == null) {
//                log.error(LOG_EMPLEADO_IDCIA_NOT_FOUND, userLoggedIn, id, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
//            }
//            empleado.setFechaBajaCia(new Date(System.currentTimeMillis()));
//            empleado.setFechaBaja(new Date(System.currentTimeMillis()));
//            empleadosRepository.save(empleado);
//            log.debug(LogConstants.LOG_EMPLOYEE_BAJA, userLoggedIn, id, empleado.getFechaBajaCia());
//
//
//        } catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            throw e;
//        }
//        return 0;
//    }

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
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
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
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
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
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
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
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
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
                log.error(LogConstants.LOG_NOT_FOUND_IDCIA, userLoggedIn, idCiaEmpleado,consumedPastDays,consumedPresentDays,consumedOverexertionDays);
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
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
                log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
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
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
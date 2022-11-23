package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.validation.constraints.NotNull;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static es.futurespace.intranet.exception.ErroresEnum.*;
import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_VALIDADOR;

@Service
public class ValidadoresServiceImpl implements ValidadoresService {

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(ValidadoresServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String PROJECT_NOT_EXIST = "[{}] - Project with code {} does not exist. Can not get " +
            "its validators";
    private static final String VALIDATION_NOT_PASSED_CORRECTLY = "[{}] - Validation of validators for project {} " +
            "has not been passed correctly";

    private final ValidadoresRepository validadoresRepository;

    private final ProyectoRepository proyectoRepository;

    private final EmpleadosRepository empleadosRepository;

    private final RolesEmpleadoRepository rolesEmpleadoRepository;


    private final EmailService emailService;

    @Autowired
    public ValidadoresServiceImpl(ValidadoresRepository validadoresRepository, ProyectoRepository proyectoRepository,
                                  EmpleadosRepository empleadosRepository,
                                  RolesEmpleadoRepository rolesEmpleadoRepository,
                                  EmailService emailService) {
        this.validadoresRepository = validadoresRepository;
        this.proyectoRepository = proyectoRepository;
        this.empleadosRepository = empleadosRepository;
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;
        this.emailService = emailService;
    }


    /**
     * Método para obtener una lista de validadores a partir del id del proyecto
     *
     * @param idProyecto id del proyecto del que se quieren obtener los validadores
     * @param userLogged usuario que está realizando la operación
     * @return una lista con los validadores, si no los hay devolverá una lista vacia
     * @throws IntranetException cuando el proyecto no existe en la tabla PR_PROYECTOS
     */
    public List<PrValidadores> getValidadoresByIdProyecto(@NotNull Integer idProyecto, String userLogged) throws IntranetException {
        if (proyectoRepository.getProyectoById(idProyecto) == null) {
            log.error(PROJECT_NOT_EXIST, userLogged, idProyecto);
            throw new IntranetException(PROJECT_NOT_EXIST_WHEN_SEARCH_FOR_VALIDATORS);
        }
        log.info("[{}] - Getting validators for project {}", userLogged, idProyecto);
        List<PrValidadores> validadoresList;
        try {
            validadoresList = validadoresRepository.findActiveValidadoresByIdProyecto(idProyecto);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged, Utilities.printStackTrace(e));
            throw e;
        }
        log.info("[{}] - Validators gotten correctly for project {}", userLogged, idProyecto);
        return validadoresList;
    }

    /**
     * Añadir los registros de validadores para un proyecto, añade los empleados que están en la lista
     *
     * @param empleadosList lista con los empleados que deben ser validadores del proyecto
     * @param idProyecto    id del proyecto al que hay que asignar los validadores
     * @throws IntranetException si no se encuentra el proyecto en cuestión en la base de datos
     */
    public void saveValidadoresForNewProject(@NotNull List<EmEmpleados> empleadosList, @NotNull Integer idProyecto) throws IntranetException, MessagingException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();
        java.sql.Date currentDate = Date.valueOf(LocalDate.now());

        if (proyectoRepository.getProyectoById(idProyecto) == null) {
            log.error(PROJECT_NOT_EXIST, userLogged, idProyecto);
            throw new IntranetException(PROJECT_NOT_EXIST_WHEN_SEARCH_FOR_VALIDATORS);
        }
        if (empleadosList.isEmpty()) {
            log.info("[{}] - List of validators to save for project {} is empty, any validator will be register",
                    userLogged, idProyecto);
            return;
        }
        PrValidadores validador;
        try {
            log.info("[{}] - Saving list of employees assigned as validators in project {}", userLogged, idProyecto);
            for (EmEmpleados empleado : empleadosList) {
                validador = new PrValidadores();
                validador.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
                validador.setIdProyecto(idProyecto);
                validador.setIdCiaUsuarioAlta(userLoggedIdCia);
                validador.setFechaInicio(currentDate);
                validadoresRepository.save(validador);
                PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
                emailService.avisoAsignacionValidador(userLogged, empleado, proyecto);
                log.info("[{}] - Register employee with code {} as validator for project with code {}", userLogged, empleado.getIdCiaEmpleado(), idProyecto);
            }

            log.info("[{}] - List of validators saved for project {}", userLogged, idProyecto);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Actualiza a los validadores de un proyecto, eliminando aquellos no incluidos en la lista
     *
     * @param empleadosList lista con los empleados que deben ser validadores del proyecto
     * @param idProyecto    id del proyecto al que hay que asignar los validadores
     * @throws IntranetException si no se encuentra el proyecto en cuestión en la base de datos
     */
    public void updateValidadoresProyecto(@NotNull List<EmEmpleados> empleadosList, @NotNull Integer idProyecto) throws IntranetException, MessagingException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();
        java.sql.Date currentDate = Date.valueOf(LocalDate.now());

        if (proyectoRepository.getProyectoById(idProyecto) == null) {
            log.error(PROJECT_NOT_EXIST, userLogged,
                    idProyecto);
            throw new IntranetException(PROJECT_NOT_EXIST_WHEN_SEARCH_FOR_VALIDATORS);
        }
        if (empleadosList.isEmpty()) {
            log.info("[{}] - List of validators to save for project {} is empty, all validator will be removed",
                    userLogged, idProyecto);
        }
        //Se obtienen los validadores actualmente asignados a este proyecto
        List<PrValidadores> validadoresAssigned2Project = validadoresRepository.findActiveValidadoresByIdProyecto(
                idProyecto);
        PrValidadores validador;

        try {
            log.info("[{}] - Saving list of employees assigned as validators in project {}", userLogged, idProyecto);

            for (EmEmpleados empleado : empleadosList) {
                validador = validadoresAssigned2Project.stream().filter(
                                validador2Search -> validador2Search.getIdCiaEmpleado().equals(empleado.getIdCiaEmpleado())).
                        findAny().orElse(null);
                //Se comprueba si el validador ya está asignado y si lo está se le elimina de la lista y se procede a
                //revisar el siguiente empleado, si no está en la lista, se registra al nuevo
                if (validador != null) {
                    validadoresAssigned2Project.remove(validador);
                    continue;
                }
                validador = new PrValidadores();
                validador.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
                validador.setIdProyecto(idProyecto);
                validador.setIdCiaUsuarioAlta(userLoggedIdCia);
                validador.setFechaInicio(currentDate);
                validadoresRepository.save(validador);
                PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
                emailService.avisoAsignacionValidador(userLogged, empleado, proyecto);
                log.info("[{}] - Register employee with code {} as validator for project with code {}", userLogged, empleado.getIdCiaEmpleado(), idProyecto);
            }
            //Los validadores restantes que han quedado en esta lista, son los que estaban antes de la operación de
            //guardado, pero se han eliminado o no han sido seleccionados en el nuevo guardado de los datos del proyecto
            //Por lo tanto se dan de baja poniéndoles una fecha fin
            for (PrValidadores validador2Delete : validadoresAssigned2Project) {
                validadoresRepository.dischargeValidadorByIdProyectoAndIdCia(idProyecto,
                        validador2Delete.getIdCiaEmpleado());
                log.info("[{}] - Discharged employee with code {} from project {}", userLogged,
                        validador2Delete.getIdCiaEmpleado(), idProyecto);
            }

            log.info("[{}] - List of validators saved for project {}", userLogged, idProyecto);
        } catch (MessagingException e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método para validar que los empleados que se han asignado como validadores son válidos
     *
     * @param empleadosList lista de empleados que se han elegido para ser validadores de un proyecto
     * @param idProyecto    el proyecto al que se van a asignar como validadores
     * @throws IntranetException si no se cumple alguna de las validaciones
     */
    public void validateValidadores(@NotNull List<EmEmpleados> empleadosList, Integer idProyecto)
            throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoAValidar;
        Date currentDate = Date.valueOf(LocalDate.now());
        List<Integer> puestosAcceptedToBeValidator = new ArrayList<>();
        EmRolesEmpleado newRol;

        puestosAcceptedToBeValidator.add(PuestosEnum.CONSULTANT.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.DESIGNER.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.DIRECTOR_RRHH.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.DIRECTOR_UNIDAD_NEGOCIO.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.PRODUCT_MANAGER.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.PROJECT_LEADER.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.SPECIALIST.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.TAM.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.VICEPRESIDENTE.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.PRESIDENTE.getIdPuesto());
        puestosAcceptedToBeValidator.add(PuestosEnum.SDM.getIdPuesto());
        //Flags para decidir al final cual excepción se debe lanzar
        boolean empleadoDischarged = false;
        boolean empleadoHasNoValidPuesto = false;
        boolean empleadoNotFound = false;
        log.info("[{}] - Validation of validators for project {} has been started", userLogged, idProyecto);
        //Como solo se envían y reciben los datos de los empleados justos y necesarios hay que buscarlos todos para hacer
        //las comprobaciones
        for (EmEmpleados empleado : empleadosList) {
            empleadoAValidar = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado());

            if (empleadoAValidar == null) {
                log.error("[{}] - Employee with code {} not found", userLogged, empleado.getIdCiaEmpleado());
                empleadoNotFound = true;
            } else if (empleadoAValidar.getFechaBajaCia() != null && empleadoAValidar.getFechaBajaCia().getTime() < currentDate.getTime()) {
                log.info("[{}] - Employee with code {} has been discharged an can not be validator for project {}",
                        userLogged, empleadoAValidar.getIdCiaEmpleado(), idProyecto);
                empleadoDischarged = true;

            } else if (empleadoAValidar.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_VALIDADOR.getIdRol())).findAny().orElse(null) == null
                    && !puestosAcceptedToBeValidator.contains(empleadoAValidar.getIdPuesto())) {
                log.info("[{}] - Employee with code {} has no validator role an can not be validator for project {}",
                        userLogged, empleadoAValidar.getIdCiaEmpleado(), idProyecto);
                empleadoHasNoValidPuesto = true;
            } else if (empleadoAValidar.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_VALIDADOR.getIdRol())).findAny().orElse(null) == null
                    && puestosAcceptedToBeValidator.contains(empleadoAValidar.getIdPuesto())) {
                //Si el empleado tiene un puesto valido, pero no tiene el rol de validador, se le asigna rol de validador
                log.info("[{}] - Setting role validator to employee with code {}", userLogged,
                        empleadoAValidar.getIdCiaEmpleado());
                newRol = new EmRolesEmpleado();
                newRol.setIdCiaEmpleado(empleadoAValidar.getIdCiaEmpleado());
                newRol.setIdRol(ROLE_VALIDADOR.getIdRol());
                newRol.setIdCiaUsuarioAlta(empleadoAValidar.getIdCiaEmpleado());
                rolesEmpleadoRepository.save(newRol);
                log.info("[{}] - Role validator set correctly to employee with code {}", userLogged,
                        empleadoAValidar.getIdCiaEmpleado());
            }
        }
        if (empleadoNotFound) {
            log.error(VALIDATION_NOT_PASSED_CORRECTLY, userLogged,
                    idProyecto);
            throw new IntranetException(EMPLOYEE_NOT_FOUND);
        } else if (empleadoDischarged) {
            log.error(VALIDATION_NOT_PASSED_CORRECTLY, userLogged,
                    idProyecto);
            throw new IntranetException(PROJECT_VALIDATOR_IS_DISCHARGED);
        } else if (empleadoHasNoValidPuesto) {
            log.error(VALIDATION_NOT_PASSED_CORRECTLY, userLogged,
                    idProyecto);
            throw new IntranetException(PROJECT_VALIDATOR_HAS_NO_ROLE);
        } else {
            log.info("[{}] - Validation of validators for project {} has been passed correctly", userLogged, idProyecto);
        }
    }
}

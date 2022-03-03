package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static es.futurespace.intranet.exception.ErroresEnum.*;
import static es.futurespace.intranet.utils.Constants.*;
import static es.futurespace.intranet.utils.enums.EstadosProyectoEnum.*;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
public class EjecucionesServiceImpl implements EjecucionesService {

    private static final Logger log = LogManager.getLogger(EjecucionesServiceImpl.class);
    private final Logger errorLog = FsLogManager.getErrorLog();

    private final EjecucionesRepository ejecucionesRepository;


    private final ProyectoRepository proyectoRepository;


    private static final String CRON_VOLCADO_DATOS_IAS = "[CRON VOLCADO DE DATOS IAS] ";

    @Autowired
    public EjecucionesServiceImpl(EjecucionesRepository ejecucionesRepository,
                                  ProyectoRepository proyectoRepository) {
        this.ejecucionesRepository = ejecucionesRepository;
        this.proyectoRepository = proyectoRepository;
    }


    ////////////////////////////////////////////////Obtención de datos//////////////////////////////////////////////

    /**
     * Método para obtener los datos de ejecución de un proyecto
     * @param idProyecto el id del proyecto del que se quieren los datos
     * @return un DTO con las ejecuciones divididas en Maps para cada tipo de dato y el map en formato <String,Float>
     *     Con la fecha y el valor
     * @throws IntranetException si el usuario no tiene permiso para ver los datos de ejecución
     */
    @Override
    @Transactional(readOnly=true)
    public EjecucionesProyectoDTO getEjecucionesByIdProyecto(Integer idProyecto) throws IntranetException{

        Integer userPermissions = this.checkPermissions2ReadData(idProyecto);
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userPermissions.equals(-1)){
            log.error("[{}] - Employee is not allowed to see execution data for project {}", userLoggedIn,
                    idProyecto);
            throw new IntranetException(EMPLOYEE_NOT_ALLOWED_TO_SEE_EXECUTION_DATA);
        }

        EjecucionesProyectoDTO ejecucionesProyectoDTO = new EjecucionesProyectoDTO();
        ejecucionesProyectoDTO.setIdProyecto(idProyecto);

        List<RtEjecuciones> ejecucionesList;

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_ANALISTA_DATOS.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaDatos(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_ANALISTA_JR_DATOS.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaDatosJunior(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaInteligencia(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaJuniorInteligencia(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_BECARIO.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasBecario(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_DESIGNER.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasDesigner(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_DEVELOPER.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasDeveloper(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_PL.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasPl(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_OTROS.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasOtros(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,OTROS_COSTES.getIdTipoCal());
        ejecucionesProyectoDTO.setOtrosCostes(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,GRADO_AVANCE.getIdTipoCal());
        ejecucionesProyectoDTO.setGradoAvance(this.createEjecucionesMap(ejecucionesList));

        return ejecucionesProyectoDTO;

    }

    /**
     * Método para construir un Map a partir de los datos de ejecución de un determinado tipo. En formato <String,Float>
     * con la fecha y el valor respectivamente
     * @param ejecucionesList la lista de ejecuciones
     * @return un Map con las fechas y valores de las ejecuciones
     */
    private Map<String,Float> createEjecucionesMap(List<RtEjecuciones> ejecucionesList){
        Map<String,Float> ejecucionesMap = new HashMap<>();
        for (RtEjecuciones ejecucion: ejecucionesList) {
            ejecucionesMap.put(ejecucion.getMes().toString(),ejecucion.getValor());
        }
        return ejecucionesMap;
    }

    ////////////////////////////////////////////////Guardado de datos//////////////////////////////////////////////

    /**
     * Método para revisar los datos de ejecución y guardarlos si su valor ha cambiado. Ademas se hacen unas validaciones
     * simples y se calcula la distribución de ingresos, el margen bruto y % de rentabilidad
     * @param ejecucionesProyectoDTO un DTO con los valores de las ejecuciones
     * @throws IntranetException si el empleado no tiene permisos para guardar algún dato o si intenta guardar datos a
     *                           pasado sin ser administrador
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEjecuciones(EjecucionesProyectoDTO ejecucionesProyectoDTO) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userPermissions = this.checkPermissions2SaveData(ejecucionesProyectoDTO.getIdProyecto());

        if (userPermissions.equals(-1)){
            log.error("[{}] - Employee is not allowed to edit execution data for project {}", userLoggedIn,
                    ejecucionesProyectoDTO.getIdProyecto());
            throw new IntranetException(EMPLOYEE_NOT_ALLOWED_TO_EDIT_EXECUTION_DATA);
        }

        PrProyectos proyecto = proyectoRepository.getProyectoById(ejecucionesProyectoDTO.getIdProyecto());

        if (!proyecto.getIdEstadoProyecto().equals(ACUERDO.getIdEstadoProyecto())
                &&!proyecto.getIdEstadoProyecto().equals(PEDIDO.getIdEstadoProyecto())
                && !userPermissions.equals(ROLE_ADMIN.getIdRol())){
            log.error("[{}] - Trying to modify execution data but state is not 'agreement' or 'order' and user is not admin." +
                    " Project {}, state {}",userLoggedIn,proyecto.getIdProyecto(),proyecto.getEstadoProyecto().getNombre());
            throw new IntranetException(STATE_OF_PROJECT_NOT_ALLOW_EXECUTION_MODIFICATION);
        }

        log.info("[{}] - Started update of executions for project {}", userLoggedIn,
                ejecucionesProyectoDTO.getIdProyecto());

        this.validateGradoAvance(ejecucionesProyectoDTO.getGradoAvance());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getGradoAvance(),
                GRADO_AVANCE.getIdTipoCal(),userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasAnalistaDatos(),
                HORAS_ANALISTA_DATOS.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasAnalistaDatos(),
                HORAS_ANALISTA_DATOS.getIdTipoCal(),userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasAnalistaDatosJunior(),
                HORAS_ANALISTA_JR_DATOS.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasAnalistaDatosJunior(),
                HORAS_ANALISTA_JR_DATOS.getIdTipoCal(),userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasAnalistaInteligencia(),
                HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasAnalistaInteligencia(),
                HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal(),userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasAnalistaJuniorInteligencia(),
                HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasAnalistaJuniorInteligencia(),
                HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal(),userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasBecario(), HORAS_BECARIO.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasBecario(),
                HORAS_BECARIO.getIdTipoCal(),userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasDeveloper(), HORAS_DEVELOPER.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasDeveloper(),
                HORAS_DEVELOPER.getIdTipoCal(),userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasDesigner(), HORAS_DESIGNER.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasDesigner(),
                HORAS_DESIGNER.getIdTipoCal(),userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasOtros(), HORAS_OTROS.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasOtros(),
                HORAS_OTROS.getIdTipoCal(),userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasPl(),
                HORAS_PL.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasPl(),
                HORAS_PL.getIdTipoCal(),userPermissions);

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getOtrosCostes(),
                OTROS_COSTES.getIdTipoCal(),userPermissions);


    }

    private void saveOrUpdateEjecuciones(Integer idProyecto, Map<String,Float> ejecuciones, Integer idTipoRentabilidad,
                                         Integer userPermissions)
            throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (Map.Entry<String,Float> ejecucion: ejecuciones.entrySet()) {
            java.sql.Date dateEjecucion = Date.valueOf(LocalDate.parse(ejecucion.getKey(), dateTimeFormatter));

            try{
                RtEjecuciones ejecucion2Update = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidadAndMes(
                        idProyecto,idTipoRentabilidad,dateEjecucion);

                //Si el registro ya existe en base de datos y el valor es diferente, se comprueba si se puede editar
                if (ejecucion2Update !=null){
                    if (ejecucion2Update.isEditable() || userPermissions.equals(ROLE_ADMIN.getIdRol())){
                        //Si la columna se puede editar o el usuario tiene rol de administrador se permite la edicion
                        ejecucionesRepository.updateValorRtEjecucion(ejecucion2Update.getIdEjecucion(),
                                ejecucion.getValue(), userLoggedIdCia);
                        log.info("[{}] - Updated execution data for project {}, tipe {}, month {} and new value {}",
                                userLoggedIn,idProyecto,idTipoRentabilidad,dateEjecucion,ejecucion.getValue());
                    }else {
                        //Si se intenta editar a pasado sin rol de administrador se lanza una excepción
                        log.error("[{}] - Trying to modify past execution data but employee is not admin. Project {} and " +
                                "date {}",userLoggedIdCia,idProyecto,ejecucion.getKey());
                        throw new IntranetException(EXECUTION_PAST_DATA_MODIFICATION_DENIED);
                    }
                }
                // Si no existe el registro y la fecha actual es anterior al mes que se quiere imputar se guarda un nuevo
                // registro o tiene rol de administrador
                else if (LocalDate.now().isAfter(dateEjecucion.toLocalDate().plusMonths(1)) || userPermissions.equals(ROLE_ADMIN.getIdRol())){
                    //Si el registro no existe en base de datos se crea uno nuevo
                    RtEjecuciones newEjecucion = new RtEjecuciones();
                    newEjecucion.setIdTipoCalculoRentabilidad(idTipoRentabilidad);
                    newEjecucion.setIdProyecto(idProyecto);
                    newEjecucion.setMes(dateEjecucion);
                    newEjecucion.setValor(ejecucion.getValue());
                    newEjecucion.setIdCiaUsuarioAlta(userLoggedIdCia);
                    ejecucionesRepository.save(newEjecucion);
                    log.info("[{}] - New execution data saved for project {}, tipe {}, month {} and value {}",
                            userLoggedIn,idProyecto,idTipoRentabilidad,dateEjecucion,ejecucion.getValue());
                }else{
                    //Si se intenta guardar a pasado sin rol de administrador se lanza una excepción
                    log.error("[{}] - Trying to save past execution data but employee is not admin. Project {} and " +
                            "date {}",userLoggedIdCia,idProyecto,ejecucion.getKey());
                    throw new IntranetException(EXECUTION_PAST_DATA_MODIFICATION_DENIED);
                }
            }catch (Exception e){
                log.error("[{}] - Error when try to save execution data for project {}, tipe {}, month {} and value {}",
                        userLoggedIn,idProyecto,idTipoRentabilidad,dateEjecucion,ejecucion.getValue());
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
                throw new IntranetException(EXECUTION_DATA_SAVE_ERROR);
            }


        }

    }

    ///////////////////////////////////////////////////Validaciones///////////////////////////////////////////////////

    /**
     * Método para comprobar si el grado de avance total es igual a 100
     * @param gradoAvance un Map con los valores de grado de avance que se quieren guardar
     * @throws IntranetException si el resultado no es igual a 100
     */
    private void validateGradoAvance(Map<String,Float> gradoAvance) throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Float gradoAvanceTotal = (float) 0;

        for (Map.Entry<String,Float> ejecucion: gradoAvance.entrySet()){
            gradoAvanceTotal=+ejecucion.getValue();
        }
        if (!gradoAvanceTotal.equals((float)100)){
            log.error("[{}] - The total sum of the percentage of progress is not equal to 100, total progress = {}",
                    userLoggedIn,gradoAvanceTotal);
            throw new IntranetException(TOTAL_PERCENTAGE_OF_PROGRESS_NOT_100);
        }
    }

    private void checkNotNegativeHours(Map<String,Float> ejecuciones, Integer idTipoRentabilidad)
            throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        for (Map.Entry<String,Float> ejecucion: ejecuciones.entrySet()){
            if (ejecucion.getValue()<0){
                log.error("[{}] - An execution data for hours is negative. Type {}, date {}, value {}",
                        userLoggedIn,idTipoRentabilidad,ejecucion.getKey(),ejecucion.getValue());
                throw new IntranetException(EXECUTION_VALUE_FOR_HOURS_CAN_NOT_BE_NEGATIVE);
            }
        }
    }

    ////////////////////////////////////////////////Revisión de permisos//////////////////////////////////////////////

    /**
     * Método para comprobar si el empleado que intenta acceder a los datos de ejecución tiene permiso para leerlos
     * @param idProyecto el id del proyecto cuya ejecución se quiere ver
     * @return el código del rol con el que el empleado tiene permiso para ver los datos o un -1 si no tiene permisos
     */
    private Integer checkPermissions2ReadData(Integer idProyecto){
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null){
            log.info("[{}] - Employee has admin role and can see all execution data", userLoggedIn);
            return ROLE_ADMIN.getIdRol();
        }else if (proyecto.getIdCiaRT().equals(empleadoLogged.getIdCiaEmpleado())){
            log.info("[{}] - Employee is RT of the project and can see all execution data", userLoggedIn);
            return ROLE_JEFE_PROYECTO.getIdRol();
        }else if (proyecto.getUnidadEjecucion().getIdCiaDirector().equals(empleadoLogged.getIdCiaEmpleado())){
            log.info("[{}] - Employee is director of execution unit of the project and can see all execution data",
                    userLoggedIn);
            return ROLE_DIRECTOR.getIdRol();
        }

        return -1;
    }

    /**
     * Método para comprobar si el empleado que intenta editar los datos de ejecución tiene permiso para hacerlo
     * @param idProyecto el id del proyecto cuya ejecución se quiere editar
     * @return el código del rol con el que el empleado tiene permiso para editar los datos o un -1 si no tiene autorización
     */
    private Integer checkPermissions2SaveData(Integer idProyecto){
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null){
            log.info("[{}] - Employee has admin role and can see all execution data", userLoggedIn);
            return ROLE_ADMIN.getIdRol();
        }else if (proyecto.getIdCiaRT().equals(empleadoLogged.getIdCiaEmpleado())){
            log.info("[{}] - Employee is RT of the project and can see all execution data", userLoggedIn);
            return ROLE_JEFE_PROYECTO.getIdRol();
        }
        return -1;
    }

    public Calendar primerViernesMes(){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - primerViernesMes", trid);

        //Obtenemos el primer viernes del mes en curso
        Calendar cActual = Calendar.getInstance();
        int anioActual = cActual.get(Calendar.YEAR);
        int mesActual = cActual.get(Calendar.MONTH);
        Calendar primerViernesMes = Calendar.getInstance();
        primerViernesMes.set(Calendar.YEAR,anioActual);
        primerViernesMes.set(Calendar.MONTH,mesActual);
        primerViernesMes.set(Calendar.DAY_OF_WEEK,Calendar.FRIDAY);
        primerViernesMes.set(Calendar.DAY_OF_WEEK_IN_MONTH, 1);
        return primerViernesMes;
    }
}

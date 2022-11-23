package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.cache.onstartup.TiposCalculoRentabilidadOnStartUpCache;
import es.futurespace.intranet.dto.rentabilidad.CostePuestosDTO;
import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.dto.rentabilidad.MesEjecucionDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

import static es.futurespace.intranet.exception.ErroresEnum.*;
import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.EstadosProyectoEnum.ACUERDO;
import static es.futurespace.intranet.utils.enums.EstadosProyectoEnum.PEDIDO;
import static es.futurespace.intranet.utils.enums.PuestosEnum.*;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
public class EjecucionesServiceImpl implements EjecucionesService {

    private static final String IA_CRON = "CRON VOLCADO DE DATOS IAS";

    private final Logger logError = FsLogManager.getErrorLog();

    private final Logger log = FsLogManager.getLogger(EjecucionesServiceImpl.class);
    private final Logger errorLog = FsLogManager.getErrorLog();

    private final EjecucionesRepository ejecucionesRepository;

    private final ProyectoRepository proyectoRepository;

    private final RtEstadosRentabilidadRepository estadosRentabilidadRepository;

    private final IaImputacionesHorasRepository iaImputacionesHorasRepository;

    private final EmpleadosRepository empleadosRepository;

    private final PuestosRepository puestosRepository;


    @Autowired
    public EjecucionesServiceImpl(EjecucionesRepository ejecucionesRepository,
                                  ProyectoRepository proyectoRepository,
                                  RtEstadosRentabilidadRepository estadosRentabilidadRepository,
                                  IaImputacionesHorasRepository iaImputacionesHorasRepository,
                                  EmpleadosRepository empleadosRepository,
                                  PuestosRepository puestosRepository) {
        this.ejecucionesRepository = ejecucionesRepository;
        this.proyectoRepository = proyectoRepository;
        this.estadosRentabilidadRepository = estadosRentabilidadRepository;
        this.iaImputacionesHorasRepository = iaImputacionesHorasRepository;
        this.empleadosRepository = empleadosRepository;
        this.puestosRepository = puestosRepository;
    }


    ////////////////////////////////////////////////Obtención de datos//////////////////////////////////////////////

    /**
     * Método para obtener los datos de ejecución de un proyecto
     *
     * @param idProyecto el id del proyecto del que se quieren los datos
     * @return un DTO con las ejecuciones divididas en Maps para cada tipo de dato y el map en formato <String,Double>
     * Con la fecha y el valor
     * @throws IntranetException si el usuario no tiene permiso para ver los datos de ejecución
     */
    @Override
    @Transactional(readOnly = true)
    public EjecucionesProyectoDTO getEjecucionesByIdProyecto(Integer idProyecto) throws IntranetException {

        Integer userPermissions = this.checkPermissions2ReadData(idProyecto);
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userPermissions.equals(-1)) {
            log.error("[{}] - Employee is not allowed to see execution data for project {}", userLoggedIn,
                    idProyecto);
            throw new IntranetException(EMPLOYEE_NOT_ALLOWED_TO_SEE_EXECUTION_DATA);
        }

        EjecucionesProyectoDTO ejecucionesProyectoDTO = new EjecucionesProyectoDTO();
        ejecucionesProyectoDTO.setIdProyecto(idProyecto);

        List<RtEjecuciones> ejecucionesList;

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_ANALISTA_DATOS.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaDatos(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_ANALISTA_JR_DATOS.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaDatosJunior(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaInteligencia(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaJuniorInteligencia(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_BECARIO.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasBecario(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_DESIGNER.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasDesigner(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_DEVELOPER.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasDeveloper(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_PL.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasPl(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_OTROS.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasOtros(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, OTROS_COSTES.getIdTipoCal());
        ejecucionesProyectoDTO.setOtrosCostes(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, GRADO_AVANCE.getIdTipoCal());
        ejecucionesProyectoDTO.setGradoAvance(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, COSTES_TOTAL.getIdTipoCal());
        ejecucionesProyectoDTO.setCosteTotal(this.createEjecucionesMap(ejecucionesList));

        return ejecucionesProyectoDTO;

    }

    /**
     * Método para construir un Map a partir de los datos de ejecución de un determinado tipo. En formato <String,Double>
     * con la fecha y el valor respectivamente
     *
     * @param ejecucionesList la lista de ejecuciones
     * @return un Map con las fechas y valores de las ejecuciones
     */
    private Map<String, Double> createEjecucionesMap(List<RtEjecuciones> ejecucionesList) {
        Map<String, Double> ejecucionesMap = new HashMap<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");

        for (RtEjecuciones ejecucion : ejecucionesList) {
            ejecucionesMap.put(dateFormat.format(ejecucion.getMes()), ejecucion.getValor());
        }
        return ejecucionesMap;
    }

    ////////////////////////////////////////////////Guardado de datos//////////////////////////////////////////////

    /**
     * Método para revisar los datos de ejecución y guardarlos si su valor ha cambiado. Ademas se hacen unas validaciones
     * simples y se calcula la distribución de ingresos, el margen bruto y % de rentabilidad
     *
     * @param ejecucionesProyectoDTO un DTO con los valores de las ejecuciones
     * @throws IntranetException si el empleado no tiene permisos para guardar algún dato o si intenta guardar datos a
     *                           pasado sin ser administrador
     */
    @Override
    public void saveEjecuciones(EjecucionesProyectoDTO ejecucionesProyectoDTO) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userPermissions = this.checkPermissions2SaveData(ejecucionesProyectoDTO.getIdProyecto());

        if (userPermissions.equals(-1)) {
            log.error("[{}] - Employee is not allowed to edit execution data for project {}", userLoggedIn,
                    ejecucionesProyectoDTO.getIdProyecto());
            throw new IntranetException(EMPLOYEE_NOT_ALLOWED_TO_EDIT_EXECUTION_DATA);
        }


        PrProyectos proyecto = proyectoRepository.getProyectoById(ejecucionesProyectoDTO.getIdProyecto());

        //Se comprueba si el estado del proyecto es distinto de acuerdo o pedido y además el usuario no tiene rol de admin
        if (!proyecto.getIdEstadoProyecto().equals(ACUERDO.getIdEstadoProyecto())
                && !proyecto.getIdEstadoProyecto().equals(PEDIDO.getIdEstadoProyecto())
                && !userPermissions.equals(ROLE_ADMIN.getIdRol())) {
            log.error("[{}] - Trying to modify execution data but state is not 'agreement' or 'order' and user is not admin." +
                    " Project {}, state {}", userLoggedIn, proyecto.getIdProyecto(), proyecto.getEstadoProyecto().getNombre());
            throw new IntranetException(STATE_OF_PROJECT_NOT_ALLOW_EXECUTION_MODIFICATION);
        }

        log.info("[{}] - Started update of executions for project {}", userLoggedIn,
                ejecucionesProyectoDTO.getIdProyecto());

        this.validateGradoAvance(ejecucionesProyectoDTO.getGradoAvance());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getGradoAvance(),
                GRADO_AVANCE.getIdTipoCal(), userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasAnalistaDatos(),
                HORAS_ANALISTA_DATOS.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getHorasAnalistaDatos(),
                HORAS_ANALISTA_DATOS.getIdTipoCal(), userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasAnalistaDatosJunior(),
                HORAS_ANALISTA_JR_DATOS.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getHorasAnalistaDatosJunior(),
                HORAS_ANALISTA_JR_DATOS.getIdTipoCal(), userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasAnalistaInteligencia(),
                HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getHorasAnalistaInteligencia(),
                HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal(), userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasAnalistaJuniorInteligencia(),
                HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getHorasAnalistaJuniorInteligencia(),
                HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal(), userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasBecario(), HORAS_BECARIO.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getHorasBecario(),
                HORAS_BECARIO.getIdTipoCal(), userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasDeveloper(), HORAS_DEVELOPER.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getHorasDeveloper(),
                HORAS_DEVELOPER.getIdTipoCal(), userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasDesigner(), HORAS_DESIGNER.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getHorasDesigner(),
                HORAS_DESIGNER.getIdTipoCal(), userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasOtros(), HORAS_OTROS.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getHorasOtros(),
                HORAS_OTROS.getIdTipoCal(), userPermissions);

        this.checkNotNegativeHours(ejecucionesProyectoDTO.getHorasPl(),
                HORAS_PL.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getHorasPl(),
                HORAS_PL.getIdTipoCal(), userPermissions);

        this.checkNotNegativeCosts(ejecucionesProyectoDTO.getOtrosCostes(), OTROS_COSTES.getIdTipoCal());
        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(), ejecucionesProyectoDTO.getOtrosCostes(),
                OTROS_COSTES.getIdTipoCal(), userPermissions);

        this.updateDistribucionIngresos(ejecucionesProyectoDTO.getIdProyecto());
        this.updateCostesTotales(ejecucionesProyectoDTO.getIdProyecto());


    }

    /**
     * Método para guardar o actualizar una lista de ejecuciones para un proyecto y un determinado tipo de rentabilidad
     *
     * @param idProyecto         el id del proyecto al que se quieren guardar las ejecuciones
     * @param ejecuciones        la lista de ejecuciones a guardar
     * @param idTipoRentabilidad el id del tipo de rentabilidad al que pertenecen las ejecuciones
     * @param userPermissions    un Integer para comprobar si el usuario tiene permisos o no para modificar los registros
     * @throws IntranetException si hay fallo o si se intenta modificar un registro sin permisos
     */

    private void saveOrUpdateEjecuciones(Integer idProyecto, Map<String, Double> ejecuciones, Integer idTipoRentabilidad,
                                         Integer userPermissions)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();

        TiposCalculoRentabilidadOnStartUpCache tiposRentabilidadCache = TiposCalculoRentabilidadOnStartUpCache.getInstance();

        //Se establece como fecha limite de modificación la que corresponda al tipo de dato
        LocalDate limitDate2Update = this.getLimitDate2Update(idTipoRentabilidad);

        //Se comprueba tambien si un registro se puede editar a pasado por el admin, las horas no se editan a pasado nunca
        boolean isEditableAPasadoPorAdmin = this.isEditableAPasadoByAdmin(idTipoRentabilidad);

        //Se van a obtener las ejecuciones relativas a lo que se quiere guardar, cada vez que se actualice una
        //ejecución está se elimina de la lista para que al final, si hay ejecuciones en la lista saber cuales hay que
        //borrar por haberlas dejado en blanco en front
        List<RtEjecuciones> ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, idTipoRentabilidad);

        for (Map.Entry<String, Double> ejecucion : ejecuciones.entrySet()) {
            java.sql.Date dateEjecucion;
            try {
                //La fecha tiene que estar en formato yyyy-MM-dd o si no utilizar un DateTimeFormatter
                //Como la fecha viene en formato yyyy-MM le añado un -01
                dateEjecucion = Date.valueOf(LocalDate.parse(ejecucion.getKey() + "-01"));
                RtEjecuciones ejecucion2Update = ejecucionesList.stream()
                        .filter(rte -> rte.getMes().equals(dateEjecucion)).findAny().orElse(null);

                //Si el registro ya existe en base de datos y tiene el mismo valor no se hace nada
                if (ejecucion2Update != null && ejecucion.getValue() != null && ejecucion2Update.getValor().equals(ejecucion.getValue())) {
                    log.info("[{}] - Just exits execution data for project {}, type {}, month {} and value {}, " +
                                    "register not updated",
                            userLoggedIn, idProyecto,
                            tiposRentabilidadCache.getTipoRentabilidadById(idTipoRentabilidad).getDescripcion(),
                            dateEjecucion, ejecucion.getValue());
                    //Se elimina de la lista para saber que no se tiene que eliminar este registro
                    ejecucionesList.remove(ejecucion2Update);
                }
                //Si el registro ya existe en base de datos y el valor es diferente y si la fecha del registro es anterior
                // a la fecha limite o el usuario tiene rol de administrador y se permite al administrador
                // editar a pasado se permite la edición
                else if (ejecucion2Update != null && ejecucion.getValue() != null &&
                        (!ejecucion2Update.getMes().toLocalDate().isBefore(limitDate2Update) ||
                                (userPermissions.equals(ROLE_ADMIN.getIdRol()) && isEditableAPasadoPorAdmin))) {

                    ejecucionesRepository.updateValorRtEjecucion(ejecucion2Update.getIdEjecucion(),
                            ejecucion.getValue(), userLoggedIdCia);
                    //Se elimina de la lista para saber que no se tiene que eliminar este registro
                    ejecucionesList.remove(ejecucion2Update);
                    log.info("[{}] - Updated execution data for project {}, type {}, month {} and new value {}",
                            userLoggedIn, idProyecto,
                            tiposRentabilidadCache.getTipoRentabilidadById(idTipoRentabilidad).getDescripcion(),
                            dateEjecucion, ejecucion.getValue());

                }
                //Si se intenta editar a pasado cuando no está permitido se lanza una excepcion
                else if (ejecucion2Update != null && ejecucion.getValue() != null) {
                    log.error("[{}] - Not allowed to modify past execution data. Project {}, type {} and date {}",
                            userLoggedIn, idProyecto,
                            tiposRentabilidadCache.getTipoRentabilidadById(idTipoRentabilidad).getDescripcion(),
                            ejecucion.getKey());
                    throw new IntranetException(EXECUTION_PAST_DATA_MODIFICATION_DENIED);
                }
                //Si no existe el registro y la fecha del registro no es anterior a la fecha actual o tiene
                //rol de administrador se guarda un nuevo registro
                else if (ejecucion.getValue() != null ||
                        (userPermissions.equals(ROLE_ADMIN.getIdRol()) && isEditableAPasadoPorAdmin)) {

                    //Si el registro no existe en base de datos se crea uno nuevo
                    RtEjecuciones newEjecucion = new RtEjecuciones();
                    newEjecucion.setIdTipoCalculoRentabilidad(idTipoRentabilidad);
                    newEjecucion.setIdProyecto(idProyecto);
                    newEjecucion.setMes(dateEjecucion);
                    newEjecucion.setValor(ejecucion.getValue());
                    newEjecucion.setIdCiaUsuarioAlta(userLoggedIdCia);
                    ejecucionesRepository.save(newEjecucion);
                    log.info("[{}] - New execution data saved for project {}, type {}, month {} and value {}",
                            userLoggedIn, idProyecto, tiposRentabilidadCache.getTipoRentabilidadById(idTipoRentabilidad).getDescripcion(),
                            dateEjecucion, ejecucion.getValue());
                }
                //Si se intenta guardar a pasado sin rol de administrador se lanza una excepción
                else if (ejecucion.getValue() == null && (!dateEjecucion.toLocalDate().isBefore(limitDate2Update) ||
                        (userPermissions.equals(ROLE_ADMIN.getIdRol()) && isEditableAPasadoPorAdmin))) {
                    log.info("[{}] - Null execution data for project {}, type {} and month {} will be deleted",
                            userLoggedIn, idProyecto, tiposRentabilidadCache.getTipoRentabilidadById(idTipoRentabilidad).getDescripcion(),
                            dateEjecucion);
                } else {
                    log.error("[{}] - Not allowed to save past execution data. Project {}, type {} and " +
                                    "date {}", userLoggedIdCia, idProyecto,
                            tiposRentabilidadCache.getTipoRentabilidadById(idTipoRentabilidad).getDescripcion(),
                            ejecucion.getKey());
                    throw new IntranetException(EXECUTION_PAST_DATA_MODIFICATION_DENIED);
                }
            } catch (Exception e) {
                log.error("[{}] - Error when try to save execution data for project {}, type {}, month {} and value {}",
                        userLoggedIn, idProyecto, tiposRentabilidadCache.getTipoRentabilidadById(idTipoRentabilidad).getDescripcion()
                        , ejecucion.getKey(), ejecucion.getValue());
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
                throw new IntranetException(EXECUTION_DATA_SAVE_ERROR);
            }

        }

        this.deleteEjecucionesList(ejecucionesList, userPermissions);

    }

    /**
     * Método para consultar el coste por hora de cada puesto
     */
    @Override
    public CostePuestosDTO getCostePuestos() {
        PuestosOnStartupCache puestosCache = PuestosOnStartupCache.getInstance();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        CostePuestosDTO costePuestosDTO = new CostePuestosDTO();


        try {

            costePuestosDTO.setHorasPl(puestosCache.getCosteHoraByIdAux(PROJECT_LEADER.getIdPuesto()).doubleValue());
            costePuestosDTO.setHorasDesigner(puestosCache.getCosteHoraByIdAux(DESIGNER.getIdPuesto()).doubleValue());
            costePuestosDTO.setHorasDeveloper(puestosCache.getCosteHoraByIdAux(DEVELOPER.getIdPuesto()).doubleValue());
            costePuestosDTO.setHorasBecario(puestosCache.getCosteHoraByIdAux(BECARIO.getIdPuesto()).doubleValue());
            costePuestosDTO.setHorasAnalistaInteligencia(puestosCache.getCosteHoraByIdAux(ANALISTA_INTELIGENCIA.getIdPuesto()).doubleValue());
            costePuestosDTO.setHorasAnalistaJuniorInteligencia(puestosCache.getCosteHoraByIdAux(ANALISTA_JUNIOR.getIdPuesto()).doubleValue());
            costePuestosDTO.setHorasAnalistaDatos(puestosCache.getCosteHoraByIdAux(ANALISTA_DATOS.getIdPuesto()).doubleValue());
            costePuestosDTO.setHorasAnalistaDatosJunior(puestosCache.getCosteHoraByIdAux(ANALISTA_JUNIOR_DATOS.getIdPuesto()).doubleValue());

        } catch (NullPointerException e) {
            log.error("[{}] - Position can not be found or its cost is null",
                    userLoggedIn);
            throw e;
        }
        return costePuestosDTO;
    }

    /**
     * Método que devuelve los costes medios por puesto en función de la fecha inicio del proyecto que lo solicita
     * y la fecha de modificación de los costes, de tal manera que aunque varíe el coste de los puestos, se tenga en cuenta
     * el coste establecido en cada periodo.
     *
     * @param idProyecto id del proyecto que solicita información
     * @return lista de costes medios por puesto
     */
    @GetMapping(value = "/rentabilidad/getCosteHora/{idProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<BigDecimal> getCostePuestosMedio(@PathVariable Integer idProyecto) {
        Date fInicioProyecto = proyectoRepository.findFechaInicio(idProyecto);
        BigDecimal specialist;
        BigDecimal specialistMaster;
        BigDecimal specialistHistorico;
        specialistMaster = puestosRepository.costeHoraByCategoria(SPECIALIST.getIdPuesto());
        specialistHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, SPECIALIST.getIdPuesto());
        if (specialistHistorico != null) {
            specialist = specialistHistorico;
        } else {
            specialist = specialistMaster;
        }

        BigDecimal pl;
        BigDecimal plMaster;
        BigDecimal plHistorico;
        plMaster = puestosRepository.costeHoraByCategoria(PROJECT_LEADER.getIdPuesto());
        plHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PROJECT_LEADER.getIdPuesto());
        if (plHistorico != null) {
            pl = plHistorico;
        } else {
            pl = plMaster;
        }

        BigDecimal designer;
        BigDecimal designerMaster;
        BigDecimal designerHistorico;
        designerMaster = puestosRepository.costeHoraByCategoria(DESIGNER.getIdPuesto());
        designerHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, DESIGNER.getIdPuesto());
        if (designerHistorico != null) {
            designer = designerHistorico;
        } else {
            designer = designerMaster;
        }

        BigDecimal developer;
        BigDecimal developerMaster;
        BigDecimal developerHistorico;
        developerMaster = puestosRepository.costeHoraByCategoria(DEVELOPER.getIdPuesto());
        developerHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, DEVELOPER.getIdPuesto());
        if (developerHistorico != null) {
            developer = developerHistorico;
        } else {
            developer = developerMaster;
        }

        BigDecimal becario;
        BigDecimal becarioMaster;
        BigDecimal becarioHistorico;
        becarioMaster = puestosRepository.costeHoraByCategoria(BECARIO.getIdPuesto());
        becarioHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, BECARIO.getIdPuesto());
        if (becarioHistorico != null) {
            becario = becarioHistorico;
        } else {
            becario = becarioMaster;
        }

        BigDecimal analistaInteligencia;
        BigDecimal analistaInteligenciaMaster;
        BigDecimal analistaInteligenciaHistorico;
        analistaInteligenciaMaster = puestosRepository.costeHoraByCategoria(ANALISTA_INTELIGENCIA.getIdPuesto());
        analistaInteligenciaHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, ANALISTA_INTELIGENCIA.getIdPuesto());
        if (analistaInteligenciaHistorico != null) {
            analistaInteligencia = analistaInteligenciaHistorico;
        } else {
            analistaInteligencia = analistaInteligenciaMaster;
        }

        BigDecimal analistaJuniorInteligencia;
        BigDecimal analistaJuniorInteligenciaMaster;
        BigDecimal analistaJuniorInteligenciaHistorico;
        analistaJuniorInteligenciaMaster = puestosRepository.costeHoraByCategoria(ANALISTA_JUNIOR.getIdPuesto());
        analistaJuniorInteligenciaHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, ANALISTA_JUNIOR.getIdPuesto());
        if (analistaJuniorInteligenciaHistorico != null) {
            analistaJuniorInteligencia = analistaJuniorInteligenciaHistorico;
        } else {
            analistaJuniorInteligencia = analistaJuniorInteligenciaMaster;
        }

        BigDecimal analistaDatos;
        BigDecimal analistaDatosMaster;
        BigDecimal analistaDatosHistorico;
        analistaDatosMaster = puestosRepository.costeHoraByCategoria(ANALISTA_DATOS.getIdPuesto());
        analistaDatosHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, ANALISTA_DATOS.getIdPuesto());
        if (analistaJuniorInteligenciaHistorico != null) {
            analistaDatos = analistaDatosHistorico;
        } else {
            analistaDatos = analistaDatosMaster;
        }

        BigDecimal analistaJuniorDatos;
        BigDecimal analistaJuniorDatosMaster;
        BigDecimal analistaJuniorDatosHistorico;
        analistaJuniorDatosMaster = puestosRepository.costeHoraByCategoria(ANALISTA_JUNIOR_DATOS.getIdPuesto());
        analistaJuniorDatosHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, ANALISTA_JUNIOR_DATOS.getIdPuesto());
        if (analistaJuniorInteligenciaHistorico != null) {
            analistaJuniorDatos = analistaJuniorDatosHistorico;
        } else {
            analistaJuniorDatos = analistaJuniorDatosMaster;
        }

        List<BigDecimal> costesMedio = new ArrayList<>();
        costesMedio.add(specialist);
        costesMedio.add(pl);
        costesMedio.add(designer);
        costesMedio.add(developer);
        costesMedio.add(becario);
        costesMedio.add(analistaInteligencia);
        costesMedio.add(analistaJuniorInteligencia);
        costesMedio.add(analistaDatos);
        costesMedio.add(analistaJuniorDatos);

        return costesMedio;

    }

    /**
     * Método para revisar cual es la fecha límite para guardar un determinado registro de ejecución
     * Por norma general no se puede editar ejecuciones del mes actual ni anteriores salvo 2 casos:
     * - Grado de avance: se permite editar el mes actual y el anterior
     * - Otros costes: se pueden editar todos los registros de cualquier mes
     *
     * @param idTipoRentabilidad el id del tipo de rentabilidad de la que se quiere saber la fechaa limite
     * @return la fecha limite para actualizar un registro, la cual no se debe alcanzar ni sobrepasar
     */
    private LocalDate getLimitDate2Update(@NotNull Integer idTipoRentabilidad) {

        LocalDate limitDate2Update = LocalDate.now().withDayOfMonth(1);

        if (idTipoRentabilidad.equals(GRADO_AVANCE.getIdTipoCal())) {
            //Al grado de avance se le da un mes de margen
            limitDate2Update = limitDate2Update.plusMonths(1);
        } else if (idTipoRentabilidad.equals(OTROS_COSTES.getIdTipoCal())) {
            //Otros costes se pueden actualizar siempre, por ello se usa la fecha maxima
            limitDate2Update = LocalDate.MAX;
        }

        return limitDate2Update;
    }

    private boolean isEditableAPasadoByAdmin(@NotNull Integer idTipoRentabilidad) {
        boolean isEditable;

        isEditable = idTipoRentabilidad.equals(GRADO_AVANCE.getIdTipoCal()) || idTipoRentabilidad.equals(OTROS_COSTES.getIdTipoCal());

        return isEditable;
    }

    /**
     * Método para eliminar una lista de ejecuciones, está pensado para funcionar junto a los métodos de actualización
     * de ejecuciones, por lo que como parámetro se pide un entero con el rol del usuario para saber que permisos tiene
     *
     * @param ejecucionesList la lista de ejecuciones a eliminar
     * @param userPermissions el idRol del usuario
     * @throws IntranetException si se intenta eliminar una ejecución a pasado sin ser admin
     */
    private void deleteEjecucionesList(List<RtEjecuciones> ejecucionesList, Integer userPermissions) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();

        if (ejecucionesList.isEmpty()) {
            return;
        }

        for (RtEjecuciones ejecucion2Delete : ejecucionesList) {
            //Se establece como fecha limite de modificación la que corresponda al tipo de dato
            LocalDate limitDate2Update = this.getLimitDate2Update(ejecucion2Delete.getIdTipoCalculoRentabilidad());

            //Se comprueba tambien si un registro se puede editar a pasado por el admin, las horas no se editan a pasado nunca
            boolean isEditableAPasadoPorAdmin = this.isEditableAPasadoByAdmin(ejecucion2Delete.getIdTipoCalculoRentabilidad());

            try {
                if (!ejecucion2Delete.getMes().toLocalDate().isBefore(limitDate2Update) ||
                        (userPermissions.equals(ROLE_ADMIN.getIdRol()) && isEditableAPasadoPorAdmin)) {
                    ejecucionesRepository.deleteById(ejecucion2Delete.getIdEjecucion());
                    log.info("[{}] - Deleted execution data for project {}, type {}, month {} and value {}",
                            userLoggedIn, ejecucion2Delete.getIdProyecto(), ejecucion2Delete.getTipoCalculoRentabilidad().getDescripcion(),
                            ejecucion2Delete.getMes(), ejecucion2Delete.getValor());
                } else {
                    //Si se intenta guardar a pasado sin rol de administrador se lanza una excepción
                    log.error("[{}] - Not allowed to delete past execution data. Project {}, type {} and " +
                                    "date {}", userLoggedIdCia, ejecucion2Delete.getIdProyecto(),
                            ejecucion2Delete.getTipoCalculoRentabilidad().getDescripcion(),
                            ejecucion2Delete.getMes());
                    throw new IntranetException(EXECUTION_PAST_DATA_MODIFICATION_DENIED);
                }

            } catch (Exception e) {
                log.error("[{}] - Error when try to delete execution data for project {}, type {}, month {} and value {}",
                        userLoggedIn, ejecucion2Delete.getIdProyecto(), ejecucion2Delete.getTipoCalculoRentabilidad().getDescripcion(),
                        ejecucion2Delete.getMes(), ejecucion2Delete.getValor());
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
                throw new IntranetException(EXECUTION_DATA_SAVE_ERROR);
            }

        }
    }


    ///////////////////////////////////////////////////Validaciones///////////////////////////////////////////////////

    /**
     * Método para comprobar si el grado de avance total es igual a 100
     *
     * @param gradoAvance un Map con los valores de grado de avance que se quieren guardar
     * @throws IntranetException si el resultado no es igual a 100
     */
    private void validateGradoAvance(Map<String, Double> gradoAvance) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Double gradoAvanceTotal = (double) 0;

        for (Map.Entry<String, Double> ejecucion : gradoAvance.entrySet()) {
            gradoAvanceTotal += ejecucion.getValue();
        }
        if (!gradoAvanceTotal.equals((double) 100)) {
            log.error("[{}] - The total sum of the percentage of progress is not equal to 100, total progress = {}",
                    userLoggedIn, gradoAvanceTotal);
            throw new IntranetException(TOTAL_PERCENTAGE_OF_PROGRESS_NOT_100);
        }
    }

    /**
     * Método para comprobar si las horas indicadas en los diferentes campos son positivas y no se meten valores negativos
     *
     * @param ejecuciones        un map con fechas y valores de ejecuciones
     * @param idTipoRentabilidad el id del tipo de rentabilidad que contiene la lista
     * @throws IntranetException si se detecta un valor negativo
     */
    private void checkNotNegativeHours(Map<String, Double> ejecuciones, Integer idTipoRentabilidad)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        TiposCalculoRentabilidadOnStartUpCache tiposRentabilidadCache = TiposCalculoRentabilidadOnStartUpCache.getInstance();

        for (Map.Entry<String, Double> ejecucion : ejecuciones.entrySet()) {
            if (ejecucion.getValue() != null && ejecucion.getValue() < 0) {
                log.error("[{}] - An execution data for hours is negative. Type {}, date {}, value {}",
                        userLoggedIn, tiposRentabilidadCache.getTipoRentabilidadById(idTipoRentabilidad).getDescripcion(),
                        ejecucion.getKey(), ejecucion.getValue());
                throw new IntranetException(EXECUTION_VALUE_FOR_HOURS_CAN_NOT_BE_NEGATIVE);
            }
        }
    }

    /**
     * Método para comprobar si los costes indicados en los diferentes campos son positivas y no se meten valores negativos
     *
     * @param ejecuciones        un map con fechas y valores de ejecuciones
     * @param idTipoRentabilidad el id del tipo de rentabilidad que contiene la lista
     * @throws IntranetException si se detecta un valor negativo
     */
    private void checkNotNegativeCosts(Map<String, Double> ejecuciones, Integer idTipoRentabilidad)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        TiposCalculoRentabilidadOnStartUpCache tiposRentabilidadCache = TiposCalculoRentabilidadOnStartUpCache.getInstance();

        for (Map.Entry<String, Double> ejecucion : ejecuciones.entrySet()) {
            if (ejecucion.getValue() < 0) {
                log.error("[{}] - An execution data for costs is negative. Type {}, date {}, value {}",
                        userLoggedIn, tiposRentabilidadCache.getTipoRentabilidadById(idTipoRentabilidad).getDescripcion(),
                        ejecucion.getKey(), ejecucion.getValue());
                throw new IntranetException(EXECUTION_VALUE_FOR_COSTS_CAN_NOT_BE_NEGATIVE);
            }
        }
    }

    //////////////////////////////////////////////////////Cálculos////////////////////////////////////////////////////

    /**
     * Método para actualizar la distribución de ingresos de un proyecto en cada mes. Se saca de base de datos el
     * grado de avance y el valor de oferta y se actualizan los registros
     *
     * @param idProyecto el id del proyecto en cuestión
     */
    @Override
    public void updateDistribucionIngresos(Integer idProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();

        try {
            PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);

            if (proyecto.getFechaInicio() == null) {
                log.error("[{}] - Start date for project {} is null", userLoggedIn, idProyecto);
                throw new IntranetException(FECHA_INICIO_NULL);
            }

            //El mes fin es la fecha de garantia si hay y si no es la fecha fin
            LocalDate mesFin;
            if (proyecto.getFechaGarantia() != null) {
                mesFin = proyecto.getFechaGarantia().toLocalDate().withDayOfMonth(1);
            } else if (proyecto.getFechaFin() != null) {
                mesFin = proyecto.getFechaFin().toLocalDate().withDayOfMonth(1);
            } else {
                log.error("[{}] - End date for project {} is null", userLoggedIn, idProyecto);
                throw new IntranetException(FECHA_FIN_NULL);
            }

            LocalDate mesActualRevision = proyecto.getFechaInicio().toLocalDate().withDayOfMonth(1);

            List<RtEjecuciones> gradoAvanceList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                    idProyecto, GRADO_AVANCE.getIdTipoCal());

            List<RtEjecuciones> distribucionIngresosList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                    idProyecto, DISTRIBUCION_INGRESOS.getIdTipoCal());

            BigDecimal valorOfertaAux = estadosRentabilidadRepository.getValorOferta(idProyecto);
            if (valorOfertaAux == null) {
                log.error("[{}] - Offer value for project {} is null", userLoggedIn, idProyecto);
                throw new IntranetException(OFFER_VALUE_NOT_FOUND);
            }
            double valorOferta = valorOfertaAux.doubleValue();

            //Se revisa mes a mes los datos de grado de avance y distribución de ingresos
            while (!mesActualRevision.isAfter(mesFin)) {
                //Variable para poder utilizar una expresion lambda sin que de error
                LocalDate lambdaMesActualRevision = mesActualRevision;
                RtEjecuciones gradoAvanceMes = gradoAvanceList.stream().filter(
                        rtE -> rtE.getMes().equals(Date.valueOf(lambdaMesActualRevision))).findAny().orElse(null);
                RtEjecuciones distribucionMes = distribucionIngresosList.stream().filter(
                        rtE -> rtE.getMes().equals(Date.valueOf(lambdaMesActualRevision))).findAny().orElse(null);

                if (gradoAvanceMes != null && distribucionMes == null) {
                    //Si hay grado de avance pero no distribución de ingresos antigua se guarda una nueva
                    RtEjecuciones nuevaDistribucion = new RtEjecuciones();
                    nuevaDistribucion.setIdProyecto(idProyecto);
                    nuevaDistribucion.setIdTipoCalculoRentabilidad(DISTRIBUCION_INGRESOS.getIdTipoCal());
                    nuevaDistribucion.setMes(gradoAvanceMes.getMes());
                    nuevaDistribucion.setIdCiaUsuarioAlta(userLoggedIdCia);
                    nuevaDistribucion.setValor(valorOferta * (gradoAvanceMes.getValor() / 100));
                    ejecucionesRepository.save(nuevaDistribucion);
                    log.info("[{}] - New distribution data saved for project {}, month {} and value {}",
                            userLoggedIn, idProyecto, nuevaDistribucion.getMes(), nuevaDistribucion.getValor());

                } else if (gradoAvanceMes != null && gradoAvanceMes.getValor() == (valorOferta * (gradoAvanceMes.getValor() / 100))) {
                    //Si el grado de avance existe para el mes y ya hay distribución, se actualiza la distribución
                    ejecucionesRepository.updateValorRtEjecucion(distribucionMes.getIdEjecucion(),
                            valorOferta * (gradoAvanceMes.getValor() / 100), userLoggedIdCia);
                    log.info("[{}] - Updated distribution data for project {}, month {} and value {}",
                            userLoggedIn, idProyecto, distribucionMes.getMes(), distribucionMes.getValor());

                } else if (distribucionMes != null && gradoAvanceMes == null) {
                    //Si ya no hay grado de avance pero si distribución de ingresos, se elimina la antigua distribución
                    ejecucionesRepository.deleteById(distribucionMes.getIdEjecucion());
                    log.info("[{}] - Deleted distribution data for project {}, month {} and value {}",
                            userLoggedIn, idProyecto, distribucionMes.getMes(), distribucionMes.getValor());
                }
                mesActualRevision = mesActualRevision.plusMonths(1);
            }
        } catch (IntranetException e) {
            throw e;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }


    }


    /**
     * Método para actualizar la distribución de ingresos de un proyecto
     *
     * @param idProyecto el id del proyecto en cuestión
     */
    public void updateCostesTotales(Integer idProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();
        try {
            PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);

            if (proyecto.getFechaInicio() == null) {
                log.error("[{}] - Start date for project {} is null", userLoggedIn, idProyecto);
                throw new IntranetException(FECHA_INICIO_NULL);
            }

            //El mes fin el la fecha de garantia si hay y si no es la fecha fin
            LocalDate mesFin;
            LocalDate mesActualRevision = proyecto.getFechaInicio().toLocalDate().withDayOfMonth(1);

            if (proyecto.getFechaGarantia() != null) {
                mesFin = proyecto.getFechaGarantia().toLocalDate().withDayOfMonth(1);
            } else if (proyecto.getFechaFin() != null) {
                mesFin = proyecto.getFechaFin().toLocalDate().withDayOfMonth(1);
            } else {
                log.error("[{}] - End date for project {} is null ", userLoggedIn, idProyecto);
                throw new IntranetException(FECHA_FIN_NULL);
            }

            List<Integer> tiposRentabilidadConsulta = new ArrayList<>();

            tiposRentabilidadConsulta.add(HORAS_ANALISTA_DATOS.getIdTipoCal());
            tiposRentabilidadConsulta.add(HORAS_ANALISTA_JR_DATOS.getIdTipoCal());
            tiposRentabilidadConsulta.add(HORAS_DEVELOPER.getIdTipoCal());
            tiposRentabilidadConsulta.add(HORAS_DESIGNER.getIdTipoCal());
            tiposRentabilidadConsulta.add(HORAS_BECARIO.getIdTipoCal());
            tiposRentabilidadConsulta.add(HORAS_PL.getIdTipoCal());
            tiposRentabilidadConsulta.add(HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());
            tiposRentabilidadConsulta.add(HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());
            tiposRentabilidadConsulta.add(HORAS_OTROS.getIdTipoCal());
            tiposRentabilidadConsulta.add(OTROS_COSTES.getIdTipoCal());

            List<RtEjecuciones> ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndInIdTipoRentabilidadList(
                    idProyecto, tiposRentabilidadConsulta);

            while (!mesActualRevision.isAfter(mesFin)) {
                //Variable para poder utilizar una expresión lambda sin que de error
                LocalDate lambdaMesActualRevision = mesActualRevision;
                List<RtEjecuciones> ejecucionesMesList = ejecucionesList.stream().filter(
                        rtE -> rtE.getMes().equals(Date.valueOf(lambdaMesActualRevision))).collect(Collectors.toList());

                RtEjecuciones costes2Update = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidadAndMes(
                        idProyecto, COSTES_TOTAL.getIdTipoCal(), Date.valueOf(mesActualRevision));
                double nuevosCostesCalculados = this.calcularCostes(ejecucionesMesList);

                if (nuevosCostesCalculados == 0 && costes2Update != null) {
                    //Si los costes del mes actual son 0 pero hay un registro antiguo, se elimina
                    ejecucionesRepository.deleteById(costes2Update.getIdEjecucion());
                    log.info("[{}] - Deleted total cost data for project {}, month {} and new value {}",
                            userLoggedIn, idProyecto, costes2Update.getMes(), costes2Update.getValor());

                } else if (costes2Update != null && (costes2Update.getValor() != nuevosCostesCalculados)) {
                    //Si el registro ya existe en base de datos y el valor es diferente, se actualiza
                    ejecucionesRepository.updateValorRtEjecucion(costes2Update.getIdEjecucion(),
                            nuevosCostesCalculados, userLoggedIdCia);
                    log.info("[{}] - Updated total cost data for project {}, month {} and new value {}",
                            userLoggedIn, idProyecto, costes2Update.getMes(), nuevosCostesCalculados);
                } else if (costes2Update == null && nuevosCostesCalculados > 0) {
                    //Si el registro no existe en base de datos y los costes son mayor que 0 se crea uno nuevo
                    RtEjecuciones costesMes = new RtEjecuciones();
                    costesMes.setMes(Date.valueOf(mesActualRevision));
                    costesMes.setIdProyecto(idProyecto);
                    costesMes.setIdTipoCalculoRentabilidad(COSTES_TOTAL.getIdTipoCal());
                    costesMes.setValor(nuevosCostesCalculados);
                    costesMes.setIdCiaUsuarioAlta(userLoggedIdCia);
                    ejecucionesRepository.save(costesMes);
                    log.info("[{}] - New total cost data saved for project {}, month {} and value {}",
                            userLoggedIn, idProyecto, costesMes.getMes(), nuevosCostesCalculados);
                }
                mesActualRevision = mesActualRevision.plusMonths(1);
            }
        } catch (IntranetException e) {
            throw e;
        } catch (IncorrectResultSizeDataAccessException e) {
            log.error("[{}] - There is duplicated total cost register in one month for the project {}, it must be revised",
                    userLoggedIn, idProyecto);
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método para calcular la distribución de una lista de ejecuciones, para cada ejecucion, si lo que guarda son
     * horas, se obtiene el coste del puesto, se calcula el coste total y se suma a los costes.
     *
     * @param ejecucionesList lista de ejecuciones para calcular los costes
     * @return el coste total de las ejecuciones
     */
    private double calcularCostes(List<RtEjecuciones> ejecucionesList) {
        PuestosOnStartupCache puestosCache = PuestosOnStartupCache.getInstance();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        double costes = 0;

        for (RtEjecuciones ejecucion : ejecucionesList) {
            try {
                if (ejecucion.getIdTipoCalculoRentabilidad().equals(HORAS_DEVELOPER.getIdTipoCal())) {
                    costes += ejecucion.getValor() * puestosCache.getCosteHoraByIdAux(
                            DEVELOPER.getIdPuesto()).doubleValue();
                } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(HORAS_BECARIO.getIdTipoCal())) {
                    costes += ejecucion.getValor() * puestosCache.getCosteHoraByIdAux(
                            BECARIO.getIdPuesto()).doubleValue();
                } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(HORAS_DESIGNER.getIdTipoCal())) {
                    costes += ejecucion.getValor() * puestosCache.getCosteHoraByIdAux(
                            DESIGNER.getIdPuesto()).doubleValue();
                } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(HORAS_PL.getIdTipoCal())) {
                    costes += ejecucion.getValor() * puestosCache.getCosteHoraByIdAux(
                            PROJECT_LEADER.getIdPuesto()).doubleValue();
                } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(OTROS_COSTES.getIdTipoCal())) {
                    costes += ejecucion.getValor();
                } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal())) {
                    costes += ejecucion.getValor() * puestosCache.getCosteHoraByIdAux(
                            ANALISTA_INTELIGENCIA.getIdPuesto()).doubleValue();
                } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal())) {
                    costes += ejecucion.getValor() * puestosCache.getCosteHoraByIdAux(
                            ANALISTA_JUNIOR.getIdPuesto()).doubleValue();
                } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(HORAS_OTROS.getIdTipoCal())) {
                    costes += ejecucion.getValor() * puestosCache.getCosteHoraByIdAux(
                            SPECIALIST.getIdPuesto()).doubleValue();
                } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(HORAS_ANALISTA_JR_DATOS.getIdTipoCal())) {
                    costes += ejecucion.getValor() * puestosCache.getCosteHoraByIdAux(
                            ANALISTA_JUNIOR_DATOS.getIdPuesto()).doubleValue();
                } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(HORAS_ANALISTA_DATOS.getIdTipoCal())) {
                    costes += ejecucion.getValor() * puestosCache.getCosteHoraByIdAux(
                            ANALISTA_DATOS.getIdPuesto()).doubleValue();
                }
            } catch (NullPointerException e) {
                log.error("[{}] - CtPuesto for rentability type {} can not be found or its cost is null",
                        userLoggedIn, ejecucion.getTipoCalculoRentabilidad().getDescripcion());
                throw e;
            }
        }
        return costes;
    }

    ////////////////////////////////////////////////Revisión de permisos//////////////////////////////////////////////

    /**
     * Método para comprobar si el empleado que intenta acceder a los datos de ejecución tiene permiso para leerlos
     *
     * @param idProyecto el id del proyecto cuya ejecución se quiere ver
     * @return el código del rol con el que el empleado tiene permiso para ver los datos o un -1 si no tiene permisos
     */
    private Integer checkPermissions2ReadData(Integer idProyecto) {
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null) {
            log.info("[{}] - Employee has admin role and can see all execution data", userLoggedIn);
            return ROLE_ADMIN.getIdRol();
        } else if (proyecto.getIdCiaRT().equals(empleadoLogged.getIdCiaEmpleado())) {
            log.info("[{}] - Employee is RT of the project and can see all execution data", userLoggedIn);
            return ROLE_JEFE_PROYECTO.getIdRol();
        } else if (proyecto.getUnidadEjecucion().getIdCiaDirector().equals(empleadoLogged.getIdCiaEmpleado())) {
            log.info("[{}] - Employee is director of execution unit of the project and can see all execution data",
                    userLoggedIn);
            return ROLE_DIRECTOR.getIdRol();
        } else if (proyecto.getIdCiaRC().equals(empleadoLogged.getIdCiaEmpleado())) {
            log.info("[{}] - Employee is RC of the project and can see all execution data",
                    userLoggedIn);
            return ROLE_RESP_COMERCIAL.getIdRol();
        }

        return -1;
    }

    /**
     * Método para comprobar si el empleado que intenta editar los datos de ejecución tiene permiso para hacerlo
     *
     * @param idProyecto el id del proyecto cuya ejecución se quiere editar
     * @return el código del rol con el que el empleado tiene permiso para editar los datos o un -1 si no tiene autorización
     */
    private Integer checkPermissions2SaveData(Integer idProyecto) {
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer idCiaRT = proyectoRepository.findIdCiaRTByidProyecto(idProyecto);
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null) {
            log.info("[{}] - Employee has admin role and can update all execution data", userLoggedIn);
            return ROLE_ADMIN.getIdRol();
        } else if (idCiaRT.equals(empleadoLogged.getIdCiaEmpleado())) {
            log.info("[{}] - Employee is RT of the project and can update all execution data", userLoggedIn);
            return ROLE_JEFE_PROYECTO.getIdRol();
        }
        return -1;
    }

    public Calendar primerViernesMes() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - primerViernesMes", userLoggedIn);

        //Obtenemos el primer viernes del mes en curso
        Calendar cActual = Calendar.getInstance();
        int anioActual = cActual.get(Calendar.YEAR);
        int mesActual = cActual.get(Calendar.MONTH);
        Calendar primerViernesMes = Calendar.getInstance();
        primerViernesMes.set(Calendar.YEAR, anioActual);
        primerViernesMes.set(Calendar.MONTH, mesActual);
        primerViernesMes.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
        primerViernesMes.set(Calendar.DAY_OF_WEEK_IN_MONTH, 1);
        return primerViernesMes;
    }
    /////////////////////////////////// DISTRIBUCIÓN MENSUAL DE INGRESOS //////////////////////////

    /**
     * Método que devuelve una lista de DTO de la distribucion de ingresos por mes
     *
     * @param fechaInicio  fecha donde comienza la búsqueda
     * @param fechaFin     fecha donde acaba la búsqueda
     * @param idsProjects  lista de ids de los Proyectos
     * @param idsUnit      lista de ids de las Unidades de Ejecución
     * @param idsCostumers lista de ids de los clientes
     * @return una lista de DTO de la distribución de mensual de ingresos
     **/
    @Override
    public List<DistribucionRentabilidadDTO> getAllProjectsExecution(Date fechaInicio, Date fechaFin, List<Integer> idsProjects,
                                                                     List<Integer> idsUnit, List<Integer> idsCostumers) {

        List<DistribucionRentabilidadDTO> result = new ArrayList<>();
        List<RtEjecuciones> projects = ejecucionesRepository.getAllEjecuciones(fechaInicio, fechaFin, idsProjects, idsUnit, idsCostumers);

        for (RtEjecuciones element : projects) {
            DistribucionRentabilidadDTO project = new DistribucionRentabilidadDTO();

            project.setCode(element.getIdProyecto());
            project.setName(element.getProyecto().getNombre());
            project.setUnitExecution(element.getProyecto().getUnidadEjecucion() != null ? element.getProyecto().getUnidadEjecucion().getNombre() : "");
            project.setDevelopmentType(element.getProyecto().getTipoDesarrollo().getNombre());
            project.setClient(element.getProyecto().getCliente().getNombre());
            project.setFechaInicio(this.formatFullDate(element.getProyecto().getFechaInicio()));
            project.setFechaFin(this.formatFullDate(element.getProyecto().getFechaFin()));
            project.setFechaGarantia(element.getProyecto().getFechaGarantia() != null ? this.formatFullDate(element.getProyecto().getFechaGarantia()) : "");
            //consultamos uno a uno los proyectos para tener sus ejecuciones
            List<RtEjecuciones> list = ejecucionesRepository.getExecutionProject(fechaInicio, fechaFin, element.getIdProyecto());
            List<MesEjecucionDTO> listMesDTO = new ArrayList<>();
            //rellenamos la lista de meses con su estado de avance e ingreso mensual
            for (RtEjecuciones meses : list) {

                MesEjecucionDTO mes = new MesEjecucionDTO();
                mes.setMonth(this.formatDate(meses.getMes()));

                if (meses.getIdTipoCalculoRentabilidad() == 1) {
                    mes.setProgress(meses.getValor().floatValue());
                }
                if (meses.getIdTipoCalculoRentabilidad() == 2) {
                    mes.setEarnings(meses.getValor().floatValue());
                }
                listMesDTO.add(mes);
            }
            project.setMonths(listMesDTO);
            if (!result.contains(project)) result.add(project);

        }
        return result;
    }

    /**
     * Método para formatear las fechas a nombre de mes y año
     **/
    private String formatDate(Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat("MMMM-yyyy");
        return formato.format(fecha);
    }

    private String formatFullDate(Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        return formato.format(fecha);
    }

    /**
     * Método para actualizar el grado de avance y la distribución de ingresos mensual a 0 del mes
     *
     * @param idProyecto id del proyecto a actualizar
     * @param mes        mes a actualizar
     */
    public void resetGradoAvance(int idProyecto, Date mes) {
        List<Integer> idsTipoCalToReset = new ArrayList<>();
        Collections.addAll(idsTipoCalToReset, 4, 5, 6, 7, 13);

        RtEjecuciones ejecucion = new RtEjecuciones();

        // Reiniciamos los valores de la tabla por defecto
        for (Integer idTipoCal : idsTipoCalToReset) {
            if (ejecucionesRepository.ejecucionesCount(idProyecto, idTipoCal, mes) > 0) {
                ejecucionesRepository.updateEjecucionesByidProyectoAndidTipoCal(idProyecto, idTipoCal, mes, (double) 0, 0);
            } else {
                ejecucion.setIdProyecto(idProyecto);
                ejecucion.setMes(mes);
                ejecucion.setIdTipoCalculoRentabilidad(idTipoCal);
                ejecucion.setValor((double) 0);
                ejecucion.setIdCiaUsuarioAlta(0);
                ejecucionesRepository.save(ejecucion);
            }
        }
    }

    /**
     * Método para consultar el puesto de un empleado en una fecha determinada
     *
     * @param idCiaEmpleado  id cia del empleado por el que se consulta el cambio de categoría
     * @param fechaActividad fecha por la que se consulta
     * @return devuelve el puesto del empleado para la fecha consultada
     */
    public Integer getCategoriaEnFechaIAS(Integer idCiaEmpleado, Date fechaActividad) {

        Integer puestoActual = empleadosRepository.findTipoCategoria(idCiaEmpleado);

        //Buscar en histórico cambio en tipo categoria con fecha modificación menor a la fecha de la ia
        Integer categoriaHistorico = empleadosRepository.findTipoCategoriaHistorico(idCiaEmpleado, puestoActual, fechaActividad);

        if (categoriaHistorico != null) {
            return categoriaHistorico;
        } else {
            return puestoActual;
        }
    }


    /**
     * Método para recalcular los estados de rentabilidad de los proyectos indicados
     *
     * @param idProyectos los id de los proyectos cuyos estados de rentabilidad hay que recalcular
     */
    private void recalcularEstadosRentabilidad(List<Integer> idProyectos) {


        String userLogged = SecurityUtils.getCurrentUserLogin();

        for (Integer idProyecto2Update : idProyectos) {
            List<RtEjecuciones> ejecucionesList;
            double sumatorioAuxHorasPuesto = 0.0;
            double costeTotalProyecto = 0.0;
            double costePuesto = 0.0;
            double distribucionIngresos = 0.0;
            double rentabilidadActualFinal = 0.0;
            try {
                log.info("[{}] - Calcular rentabilidad actual-final para el proyecto {}",
                        userLogged, idProyecto2Update);
                // Revisar horas otros y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, HORAS_OTROS.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(SPECIALIST.getIdPuesto()).getCosteHora().doubleValue();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info("[{}] - Proyecto {}, costes de horas otros total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas PL y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, HORAS_PL.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PROJECT_LEADER.getIdPuesto()).getCosteHora().doubleValue();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info("[{}] - Proyecto {}, costes de project leader total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Designer y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, HORAS_DESIGNER.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(DESIGNER.getIdPuesto()).getCosteHora().doubleValue();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info("[{}] - Proyecto {}, costes de designer total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Developer y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, HORAS_DEVELOPER.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(DEVELOPER.getIdPuesto()).getCosteHora().doubleValue();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info("[{}] - Proyecto {}, costes de developer total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Becario y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, HORAS_BECARIO.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(BECARIO.getIdPuesto()).getCosteHora().doubleValue();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info("[{}] - Proyecto {}, costes de becarios total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Analista de inteligencia y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(ANALISTA_INTELIGENCIA.getIdPuesto()).getCosteHora().doubleValue();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info("[{}] - Proyecto {}, costes de analistas de inteligencia total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Analista junior de inteligencia y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(ANALISTA_JUNIOR.getIdPuesto()).getCosteHora().doubleValue();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info("[{}] - Proyecto {}, costes de analistas junior de inteligencia total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Analista de datos y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, HORAS_ANALISTA_DATOS.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(ANALISTA_DATOS.getIdPuesto()).getCosteHora().doubleValue();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info("[{}] - Proyecto {}, costes de analistas de datos total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Analista junior de datos y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, HORAS_ANALISTA_JR_DATOS.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(ANALISTA_JUNIOR_DATOS.getIdPuesto()).getCosteHora().doubleValue();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info("[{}] - Proyecto {}, costes de analistas junior de datos total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar costes otros
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, OTROS_COSTES.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto;
                log.info("[{}] - Proyecto {}, costes otros total = {} €", userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto);

                // Distribución de ingresos
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, DISTRIBUCION_INGRESOS.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    distribucionIngresos = distribucionIngresos + ejecucion.getValor();
                }
                log.info("[{}] - Proyecto {}, distribución de ingresos total = {} €", userLogged, idProyecto2Update,
                        distribucionIngresos);
                if (distribucionIngresos == 0.0) {
                    log.info("[{}] - Distribución de ingresos es igual a 0 en el proyecto {}, no se puede calcular " +
                            "la rentabilidad actual-final", userLogged, idProyecto2Update);
                    continue;
                }
                rentabilidadActualFinal = ((distribucionIngresos - costeTotalProyecto) / distribucionIngresos) * 100;

                log.info("[{}] - Proyecto {}, rentabilidad Actual-Final = {} %", userLogged, idProyecto2Update,
                        rentabilidadActualFinal);

                if (rentabilidadActualFinal < -900.0 || rentabilidadActualFinal > 900.0) {
                    log.info("[{}] - Rentabilidad es igual a {} en el proyecto {}, no se puede guardar", userLogged,
                            rentabilidadActualFinal, idProyecto2Update);
                    continue;
                }

                ejecucionesRepository.updateEstadosRentabilidadRentActualFinal(idProyecto2Update,
                        BigDecimal.valueOf(rentabilidadActualFinal), SecurityUtils.getCurrentUserUidCia());

                log.info("[{}] - Rentabilidad actual-final calculada correctamente para el proyecto {}",
                        userLogged, idProyecto2Update);

            } catch (Exception e) {
                log.error("[{}] {} : {}", userLogged, e.getClass().getSimpleName(), e.getMessage());
                logError.error("[{}] - {}", userLogged, Utilities.printStackTrace(e));
                throw e;
            }


        }
    }


    /////////////////////////////////// DISTRIBUCIÓN MENSUAL DE INGRESOS //////////////////////////

    @Transactional(rollbackFor = Exception.class)
    @Scheduled(cron = "${integracion.rentabilidad.ias.semanal}")
    public void integrarIAsRentabilidadCron() {

        log.info("[CRON] RENTABILIDAD - Inicio del volcado de IAs en Rentabilidad");
        try {
            LocalDateTime fechaInicioIAs = LocalDateTime.now().minusWeeks(1).minusDays(4);
            LocalDateTime fechaFinIAs = LocalDateTime.now().minusWeeks(1);

            LocalDate inicioMesAnterior = LocalDate.now().minusMonths(1).withDayOfMonth(1);
            LocalDate inicioMesActual = LocalDate.now().withDayOfMonth(1);
            LocalDate inicioMesSiguiente = LocalDate.now().plusMonths(1).withDayOfMonth(1);

            List<Integer> idsPadres = proyectoRepository.getIdsPadres();
            idsPadres.removeIf(Objects::isNull);
//            List<ImputacionHoras> ias = imputacionHorasRepository.imputacionesUltimaSemana(
//                    Timestamp.valueOf(fechaInicioIAs), Timestamp.valueOf(fechaFinIAs), idsPadres);

            //Si es primer viernes del mes actual, borramos las horas volcadas en rentabilidad
            LocalDate primerViernesMes = LocalDate.now().with(TemporalAdjusters.firstInMonth(DayOfWeek.FRIDAY));
            if (LocalDate.now().equals(primerViernesMes)) {
                log.info("[CRON] RENTABILIDAD - Hoy es primer viernes de mes, se procede a reiniciar campos de horas de la tabla ejecución");
                List<Integer> idsProyectos = ejecucionesRepository.findIds();
                for (int idProject : idsProyectos) {
                    this.resetGradoAvance(idProject, Date.valueOf(inicioMesActual));
                    log.info("[CRON] RENTABILIDAD - Horas de la tabla de ejecución del proyecto {} para el mes de {} reiniciadas",
                            idProject, inicioMesActual.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es")));
                }
            }

            this.integrarIAsRentabilidad(Date.valueOf(inicioMesAnterior).toString(), Date.valueOf(fechaFinIAs.toLocalDate()).toString(), null);

            // COMENTADOS METODOS DEBIDO A QUE SE USARA EL REST DE VOLCADO, SI EL VOLCADO NORMAL SE ARREGLA
            // VOLVER A LA CONFIGURACION ORIGINAL

            //Actualizamos rentabilidad con las ias de la semana anterior
            // actualizarRentabilidadProyectosIAs(ias);

            /* Comprobamos si hay descuadre en la rentabilidad de los proyectos */
            // Comprobamos si hay descuadre de rentabilidad en el mes anterior en semanas con cambio de mes
//            if(fechaInicioIAs.getMonth() != fechaFinIAs.getMonth()){
//                actualizarRentabilidadMes(Date.valueOf(inicioMesAnterior), Date.valueOf(inicioMesActual));
//            }
            //Comprobamos si hay descuadre en el mes actual
            //actualizarRentabilidadMes(Date.valueOf(inicioMesActual), Date.valueOf(inicioMesSiguiente));

            // Comprobar si se han modificado IAs a pasado
            //actualizarRentabilidadIAModificadaPasado(fechaInicioIAs, fechaFinIAs);

        } catch (Exception e) {
            log.error("[CRON] RENTABILIDAD - Error durante el volcado de IAs en rentabilidad {}", e.getMessage());
            logError.error("[CRON] RENTABILIDAD - Error: {}", Utilities.printStackTrace(e));
        }
    }

    //@Scheduled(cron = "${integracion.rentabilidad.ias.semanal}")
    // Ejemplo de petición sin idsProyectos: http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01
    // Ejemplo de petición con idsProyectos: http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01&idsProyecto=5154
    @Transactional(rollbackFor = Exception.class)
    public void integrarIAsRentabilidad(@RequestParam String fechaInicioRango,
                                        @RequestParam String fechaFinRango,
                                        @RequestParam(required = false) List<Integer> idsProyecto) throws ParseException {
        //ID del usuario de alta o modificadión: 0
        int idCiaSistema = 0;
        log.info("[{}] HA COMENZADO EL CRON DE LA INTEGRACION DE IA'S CON RENTABILIDAD", IA_CRON);
        log.info("[{}] Fecha Inicio Rango: {}, Fecha Fin Rango: {}", IA_CRON, fechaInicioRango, fechaFinRango);
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        List<Integer> idProyectosActualizados = new ArrayList<>();
        try {
            // Fecha a partir de la cual entra en Producción Rentabilidad
            String fRent = "2020-08-05";
            Date fInicioRent = null;
            fInicioRent = new Date((formato.parse(fRent)).getTime());
            List<RtEjecuciones> ejecuciones;
            //Si hubiese datos de horas habría que eliminarlos para actualizarlos a las IAs
            java.sql.Date fActual = new java.sql.Date(Calendar.getInstance().getTime().getTime());
            Date inicioRango = new Date((formato.parse(fechaInicioRango)).getTime());
            Date finRango = new Date((formato.parse(fechaFinRango)).getTime());
            List<Integer> idsProyectoInt = new ArrayList<>();

            if (idsProyecto != null) {
                for (Integer idP : idsProyecto) {
                    Integer id = (int) (long) idP;
                    idsProyectoInt.add(id);
                }
                ejecuciones = ejecucionesRepository.findHorasToUpdateByProyectos(fActual, inicioRango, finRango, idsProyectoInt);
            } else {
                ejecuciones = ejecucionesRepository.findHorasToUpdate(fActual, inicioRango, finRango);
            }

            if (ejecuciones != null || ejecuciones.size() != 0) {
                for (RtEjecuciones ejecucion : ejecuciones) {
                    ejecucionesRepository.delete(ejecucion);
                }
            }
            // Fecha actual
            Calendar cActual = java.util.Calendar.getInstance();
            //Obtenemos el primer viernes del mes en curso
            Calendar primerViernesMes = primerViernesMes();
            log.info("[{}] PRIMER VIERNES MES: [{}]", IA_CRON, primerViernesMes.get(Calendar.DATE));
            //Si es el primer viernes de mes debemos eliminar los datos de esta columna de mes para horas total, horas pl...
            if (primerViernesMes.get(Calendar.YEAR) == cActual.get(Calendar.YEAR) && primerViernesMes.get(Calendar.MONTH) == cActual.get(Calendar.MONTH)
                    && primerViernesMes.get(Calendar.DAY_OF_MONTH) == cActual.get(Calendar.DAY_OF_MONTH)) {
                cActual.set(Calendar.DAY_OF_MONTH, 1);
                java.sql.Date mesActual = new Date(cActual.getTimeInMillis());
                List<Integer> idsProyectos = ejecucionesRepository.findIds();
                for (int idProyecto : idsProyectos) {
                    this.resetGradoAvance(idProyecto, mesActual);
                }
            }
            List<Integer> idsPadres;
            idsPadres = proyectoRepository.getIdsPadres();
            idsPadres.removeIf(Objects::isNull);
            //Para la subida excepcional del 18/09/2020 (cuando se haga la subida se elimina)
            Calendar c = Calendar.getInstance();
            java.sql.Timestamp fechaInicioIAs = new Timestamp(c.getTimeInMillis());

            List<IaImputacionesHoras> ias = new ArrayList<>();
            //Se obtienen todas las IAs de proyectos activos a partir de Enero de 2019, cuyo tipo de actividad sea 21
            //(Desarrollo del proyecto)
            try {
                if (idsProyecto != null) {
                    ias = iaImputacionesHorasRepository.imputacionesProyectoActivoByFechaInicioAndIdsProyectos(fInicioRent, idsPadres,
                            fechaInicioIAs, inicioRango, finRango, idsProyecto);
                } else {
                    ias = iaImputacionesHorasRepository.imputacionesProyectoActivoByFechaInicio(fInicioRent, idsPadres, fechaInicioIAs, inicioRango, finRango);
                }

                log.info("[CRON VOLCADO DE DATOS IAS] FIN OBTENCION IAS");
                log.info("[CRON VOLCADO DE DATOS IAS] NUMERO IAS A ANALIZAR: [{}]", ias.size());
            } catch (Exception e) {
                log.error("[{}] Error al obtener las IA's a analizar [{}]", IA_CRON, e);
            }

            for (IaImputacionesHoras ia : ias) {
                try {

                    int idProyectoImputacion = ia.getImputacionProyecto().getIdProyecto();
                    if (!idProyectosActualizados.contains(idProyectoImputacion)) {
                        idProyectosActualizados.add(idProyectoImputacion);
                    }
                    Integer idCiaEmpleado = ia.getImputacionProyecto().getPeriodoImputacion().getIdCiaEmpleado();
                    double valorIA = Double.parseDouble(ia.getHorasImputadas().toString());
                    Date fechaIA = ia.getFechaImputacion();
                    Calendar fechaIACalendar = Calendar.getInstance();
                    fechaIACalendar.setTime(fechaIA);
                    fechaIACalendar.set(Calendar.DAY_OF_MONTH, 1);
                    java.sql.Date mes = new Date(fechaIACalendar.getTimeInMillis());
                    int idTipocal;
                    Integer puesto = this.getCategoriaEnFechaIAS(idCiaEmpleado, fechaIA);
                    log.info("[{}] IA numero: [{}] idCiaEmpleado: [{}] idProyecto: [{}] Fecha Imputacion: [{}]", IA_CRON,
                            ias.indexOf(ia), ia.getImputacionProyecto().getPeriodoImputacion().getIdCiaEmpleado(), idProyectoImputacion, fechaIA);

                    if (puesto == PROJECT_LEADER.getIdPuesto()) {
                        idTipocal = HORAS_PL.getIdTipoCal();
                    } else if (puesto == DESIGNER.getIdPuesto()) {
                        idTipocal = HORAS_DESIGNER.getIdTipoCal();
                    } else if (puesto == DEVELOPER.getIdPuesto()) {
                        idTipocal = HORAS_DEVELOPER.getIdTipoCal();
                    } else if (puesto == BECARIO.getIdPuesto()) {
                        idTipocal = HORAS_BECARIO.getIdTipoCal();
                    } else if (puesto == ANALISTA_INTELIGENCIA.getIdPuesto()) {
                        idTipocal = HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal();
                    } else if (puesto == ANALISTA_JUNIOR.getIdPuesto()) {
                        idTipocal = HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal();
                    } else if (puesto == ANALISTA_DATOS.getIdPuesto()) {
                        idTipocal = HORAS_ANALISTA_DATOS.getIdTipoCal();
                    } else if (puesto == ANALISTA_JUNIOR_DATOS.getIdPuesto()) {
                        idTipocal = HORAS_ANALISTA_JR_DATOS.getIdTipoCal();
                    } else {
                        idTipocal = 4;
                    }
                    boolean ejecucionesCount = ejecucionesRepository.ejecucionesCount(idProyectoImputacion, idTipocal, mes) <= 0;
                    if (ejecucionesCount) {
                        try {
                            RtEjecuciones ejecucion = new RtEjecuciones();
                            ejecucion.setIdProyecto(idProyectoImputacion);
                            ejecucion.setIdTipoCalculoRentabilidad(idTipocal);
                            ejecucion.setMes(mes);
                            ejecucion.setValor(valorIA);
                            ejecucion.setIdCiaUsuarioAlta(idCiaSistema);

                            log.info(ejecucion);

                            ejecucionesRepository.save(ejecucion);
                        } catch (Exception e) {
                            log.error("[{}] Error al insertar la IA [{}]", IA_CRON, ias.indexOf(ia));
                            logError.error("[{}] [{}]", IA_CRON, Utilities.printStackTrace(e));
                            throw e;
                        }
                    } else {
                        BigDecimal valorAux = ejecucionesRepository.findValorByidProyectoAndidTipoCal(idProyectoImputacion, idTipocal, mes);
                        valorAux = valorAux.add(BigDecimal.valueOf(valorIA));
                        Double valorAuxDouble = Double.parseDouble(valorAux.toString());
                        try {
                            ejecucionesRepository.updateEjecucionesByidProyectoAndidTipoCal(idProyectoImputacion, idTipocal, mes, valorAuxDouble, idCiaSistema);
                        } catch (Exception e) {
                            log.error("[{}] Error al hacer update de la IA [{}]", IA_CRON, ias.indexOf(ia));
                            logError.error("[{}] [{}]", IA_CRON, Utilities.printStackTrace(e));
                            throw e;
                        }

                    }
                } catch (Exception e) {
                    log.error("[{}] Error al obtener los datos de la IA [{}]", IA_CRON, e);
                    logError.error("[CRON VOLCADO DE DATOS IAS] [{}]", Utilities.printStackTrace(e));
                    throw e;
                }

            }

        } catch (Exception e) {
            log.error("[{}] Error en cron Integración IA's con Rentabilidad {}", IA_CRON, e);
            logError.error("[{}] {} ", IA_CRON, Utilities.printStackTrace(e));
            throw e;
        }

        this.recalcularEstadosRentabilidad(idProyectosActualizados);

        log.info("[{}] HA FINALIZADO EL CRON DE LA INTEGRACION DE IA'S CON RENTABILIDAD", IA_CRON);
    }


}

package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.ia.ImputacionHorasDTO;
import es.futurespace.intranet.dto.rentabilidad.EstadoRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoEjecucionDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoEstadoRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoRentabilidadDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.*;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.TipoCalculoRentabilidadRepository;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.*;
import es.futurespace.intranet.service.mantenimiento.PuestosHistoricoService;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
import es.futurespace.intranet.utils.DateUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.PersistenceContext;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import static es.futurespace.intranet.utils.enums.ErroresEnum.EMPLOYEE_NOT_ALLOWED_TO_SEE_RENTABILITY_STATE_ES;

/**
 * Servicio de rentabilidad.
 */
@Service
@Log4j2
public class RentabilidadServiceImpl implements RentabilidadService {


    private final EstadosRentabilidadService estadosRentabilidadService;

    private final EquiposTrabajoRepository equiposTrabajoRepository;

    private final EjecucionesRepository ejecucionesRepository;

    private final EjecucionesRentRepository ejecucionesRentRepository;
    private final PlanningRepository planningRepository;

    private final TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository;

    private final RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;
    private final RtEstadosRentabilidadRentRepository rtEstadosRentabilidadRentRepository;

    private final IaImputacionesHorasRepository iaImputacionesHorasRepository;
    private final ProyectoRepository proyectoRepository;

    private final PuestosService puestosService;

    private final PuestosHistoricoService puestosHistoricoService;
    private final EmpleadosRepository empleadosRepository;

    /**
     * Instancia un nuevo servicio de rentabilidad
     * @param estadosRentabilidadService        Servicio de estados de rentabilidad
     * @param equiposTrabajoRepository
     * @param ejecucionesRepository             Repositorio de ejecuciones
     * @param tipoCalculoRentabilidadRepository Repositorio de tipo cálculo rentabilidad
     * @param rtEstadosRentabilidadRepository   Repositorio de estados de rentabilidad
     */
    public RentabilidadServiceImpl(EstadosRentabilidadService estadosRentabilidadService,
                                   EquiposTrabajoRepository equiposTrabajoRepository, EjecucionesRepository ejecucionesRepository,
                                   EjecucionesRentRepository ejecucionesRentRepository,
                                   PlanningRepository planningRepository,
                                   TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository,
                                   RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository,
                                   RtEstadosRentabilidadRentRepository rtEstadosRentabilidadRentRepository,
                                   IaImputacionesHorasRepository iaImputacionesHorasRepository,
                                   ProyectoRepository proyectoRepository,
                                   PuestosService puestosService,
                                   PuestosHistoricoService puestosHistoricoService,
                                   EmpleadosRepository empleadosRepository) {

        this.estadosRentabilidadService = estadosRentabilidadService;
        this.equiposTrabajoRepository = equiposTrabajoRepository;
        this.ejecucionesRepository = ejecucionesRepository;
        this.ejecucionesRentRepository = ejecucionesRentRepository;
        this.planningRepository = planningRepository;
        this.tipoCalculoRentabilidadRepository = tipoCalculoRentabilidadRepository;
        this.rtEstadosRentabilidadRepository = rtEstadosRentabilidadRepository;
        this.rtEstadosRentabilidadRentRepository = rtEstadosRentabilidadRentRepository;
        this.iaImputacionesHorasRepository = iaImputacionesHorasRepository;
        this.proyectoRepository = proyectoRepository;
        this.puestosService = puestosService;
        this.puestosHistoricoService = puestosHistoricoService;
        this.empleadosRepository = empleadosRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO obtenerRentabilidad(Integer idProyecto) throws IntranetException {

        /********************************************************************************************************
         * Modificación: se actúa sobre RT_EJECUCIONES haciendo que dicha tabla se inicialice con todos         *
         * sus campos a cero, pero luego se lee de RT_EJECUCIONES_RENT que es dónde actúa el script de Phyton.  *
         ********************************************************************************************************/

        Integer userPermissions = estadosRentabilidadService.checkPermissions2ReadEstadosRentailidad(idProyecto);
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userPermissions.equals(-1)) {
            log.error(LogConstants.LOG_EMPLOYEE_NOT_ALLOWED_RENTABILITY, userLoggedIn,
                    idProyecto);
            throw new IntranetException(EMPLOYEE_NOT_ALLOWED_TO_SEE_RENTABILITY_STATE_ES);
        }

        if(calcularRentabilidad(idProyecto) == null){
            return null;
        }
        return generarDTORentabilidadRent(idProyecto);
    }

    /**
     * Mëtodo que obtiene la rentabilidad para la planning de un proyecto
     * @param idProyecto
     * @return
     * @throws IntranetException
     */
    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO obtenerRentabilidadPlanning(Integer idProyecto) throws IntranetException {

        /*******************************************************************************
         * Modificación: para mostrar la tabla actualizada en la pestaña de Planning,  *
         * se deben utilizar los nuevos métodos para planning.                         *
         *******************************************************************************/

        if(calcularRentabilidadPlanning(idProyecto) == null) {
            return null;
        }
        return generarDTORentabilidadPlanning(idProyecto);
    }

    //@PersistenceContext
    //private EntityManager entityManager;

    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO generarDTORentabilidad(Integer idProyecto) throws IntranetException {
        // obtener los datos de rentabilidad y ejecuciones
        EstadoRentabilidadDTO estadosRentabilidad = estadosRentabilidadService.getEstadosRentabilidadByIdProyecto(idProyecto);

        //entityManager.flush();
        //entityManager.clear();
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
        // obtener las ejecuciones y transformarlas en DTOs
        Map<Date, List<ProyectoEjecucionDTO>> ejecucionesDTO = ejecuciones.stream()
                .filter(ej -> ej.getTipoCalculoRentabilidad().getPrioridad() != null)
                .map(ej -> {
                    boolean isEditable = ej.getTipoCalculoRentabilidad().getEditable() != null && ej.getTipoCalculoRentabilidad().getEditable() && ej.getMes().getTime() > new Date().getTime();
                    ProyectoEjecucionDTO ejecucion = new ProyectoEjecucionDTO();
                    ejecucion.setIdEjecucion(ej.getIdEjecucion());
                    ejecucion.setIdTipoCalculoRentabilidad(ej.getIdTipoCalculoRentabilidad());
                    ejecucion.setDescripcion(ej.getTipoCalculoRentabilidad().getDescripcion());
                    ejecucion.setValor(ej.getValor());
                    ejecucion.setEditable(isEditable);
                    ejecucion.setMes(new java.util.Date(ej.getMes().getTime()));
                    return ejecucion;
                })
                .collect(Collectors.groupingBy(ProyectoEjecucionDTO::getMes));

        return getProyectoRentabilidadDTO(estadosRentabilidad, ejecucionesDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO generarDTORentabilidadRent(Integer idProyecto) throws IntranetException {
        // obtener los datos de rentabilidad y ejecuciones
        EstadoRentabilidadDTO rtEstadosRentabilidad = estadosRentabilidadService.getEstadosRentabilidadByIdProyecto(idProyecto);
        EstadoRentabilidadDTO rtEstadosRentabilidadRent = estadosRentabilidadService.getEstadosRentabilidadByIDProyectoRent(idProyecto);

        /******************************************************************************************
         * Modificación: para las cajas de Seguimiento se muestra Valor de Oferta.                *
         * Rent Inicial y Rent Min Objetivo desde RT_ESTADOS_RENTABILIDAD, mientras que las cajas *
         * restantes, se leen de RT_ESTADOS_RENTABILIDAD_RENT.                                    *
         ******************************************************************************************/

        EstadoRentabilidadDTO estadosRentabilidad = new EstadoRentabilidadDTO();
        estadosRentabilidad.setValorOferta(rtEstadosRentabilidad.getValorOferta());
        estadosRentabilidad.setRentabilidadInicial(rtEstadosRentabilidad.getRentabilidadInicial());
        estadosRentabilidad.setRentabilidadMinimaObjetivo(rtEstadosRentabilidad.getRentabilidadMinimaObjetivo());
        estadosRentabilidad.setRentabilidadActualFinal(rtEstadosRentabilidadRent.getRentabilidadActualFinal());
        estadosRentabilidad.setRentabilidadFechaFin(rtEstadosRentabilidadRent.getRentabilidadFechaFin());

        /*****************************************************************************************
         * Modificación: se invoca el método para generar las ejecuciones vacías en la tabla     *
         * RT_EJECUCIONES_RENT, así se logra que los 25 tipos de cálculo tengan valor, en        *
         * el caso de que no lo tengan, estarán a cero. Esto es muy importante porque            *
         * en el front deben llegar los 25 con un valor, de no ser así, no se mostrará           *
         * la tabla en la pestaña de Seguimiento.                                                *
         *****************************************************************************************/

        generarEjecucionesVaciasRent(idProyecto);

        List<RtEjecucionesRent> ejecuciones = ejecucionesRentRepository.getEjecucionesByIdProyectoRent(idProyecto);
        // obtener las ejecuciones y transformarlas en DTOs
        Map<Date, List<ProyectoEjecucionDTO>> ejecucionesDTO = ejecuciones.stream()
                .filter(ej -> ej.getTipoCalculoRentabilidad().getPrioridad() != null)
                .map(ej -> {
                    boolean isEditable = ej.getTipoCalculoRentabilidad().getEditable() != null && ej.getTipoCalculoRentabilidad().getEditable() && ej.getMes().getTime() > new Date().getTime();
                    ProyectoEjecucionDTO ejecucion = new ProyectoEjecucionDTO();
                    ejecucion.setIdEjecucion(ej.getIdEjecucion());
                    ejecucion.setIdTipoCalculoRentabilidad(ej.getIdTipoCalculoRentabilidad());
                    ejecucion.setDescripcion(ej.getTipoCalculoRentabilidad().getDescripcion());
                    ejecucion.setValor(ej.getValor());
                    ejecucion.setEditable(isEditable);
                    ejecucion.setMes(new java.util.Date(ej.getMes().getTime()));
                    return ejecucion;
                })
                .collect(Collectors.groupingBy(ProyectoEjecucionDTO::getMes));

        return getProyectoRentabilidadDTO(estadosRentabilidad, ejecucionesDTO);
    }

    private static ProyectoRentabilidadDTO getProyectoRentabilidadDTO(EstadoRentabilidadDTO estadosRentabilidad, Map<Date, List<ProyectoEjecucionDTO>> ejecucionesDTO) {
        ProyectoEstadoRentabilidadDTO estadoRentabilidadDTO = new ProyectoEstadoRentabilidadDTO();
        if (estadosRentabilidad.getRentabilidadInicial() != null) {
            estadoRentabilidadDTO.setRentabilidadInicial(estadosRentabilidad.getRentabilidadInicial());
        }
        if (estadosRentabilidad.getRentabilidadMinimaObjetivo() != null) {
            estadoRentabilidadDTO.setRentabilidadMinimaObjetivo(estadosRentabilidad.getRentabilidadMinimaObjetivo());
        }
        if (estadosRentabilidad.getValorOferta() != null) {
            //estadoRentabilidadDTO.setValorOferta(estadosRentabilidad.getValorOferta().doubleValue());
            estadoRentabilidadDTO.setValorOferta(estadosRentabilidad.getValorOferta());
        }
        if (estadosRentabilidad.getRentabilidadActualFinal() != null) {
            estadoRentabilidadDTO.setRentabilidadActualFinal(estadosRentabilidad.getRentabilidadActualFinal());
        }
        if (estadosRentabilidad.getRentabilidadFechaFin() != null) {
            estadoRentabilidadDTO.setRentabilidadFechaFin(estadosRentabilidad.getRentabilidadFechaFin());
        }
        ProyectoRentabilidadDTO rentabilidad = new ProyectoRentabilidadDTO();
        rentabilidad.setEstadoRentabilidad(estadoRentabilidadDTO);
        rentabilidad.setEjecuciones(ejecucionesDTO);
        return rentabilidad;
    }

    /**
     * Mëtodo que genera el DTO de rentabilidad para la planning de un proyecto.
     * @param idProyecto
     * @return
     * @throws IntranetException
     */
    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO generarDTORentabilidadPlanning(Integer idProyecto) throws IntranetException {
        // obtener los datos de rentabilidad y ejecuciones
        EstadoRentabilidadDTO estadosRentabilidad = estadosRentabilidadService.getEstadosRentabilidadByIdProyecto(idProyecto);
        List<RtPlanning> ejecuciones = planningRepository.getEjecucionesByIdProyecto(idProyecto);
        // obtener las ejecuciones y transformarlas en DTOs
        Map<Date, List<ProyectoEjecucionDTO>> ejecucionesDTO = ejecuciones.stream()
                .filter(ej -> ej.getTipoCalculoRentabilidad().getPrioridad() != null)
                .map(ej -> {
                    boolean isEditable = ej.getTipoCalculoRentabilidad().getEditable() != null && ej.getTipoCalculoRentabilidad().getEditable() && ej.getMes().getTime() > new Date().getTime();
                    ProyectoEjecucionDTO ejecucion = new ProyectoEjecucionDTO();
                    ejecucion.setIdEjecucion(ej.getIdEjecucion());
                    ejecucion.setIdTipoCalculoRentabilidad(ej.getIdTipoCalculoRentabilidad());
                    ejecucion.setDescripcion(ej.getTipoCalculoRentabilidad().getDescripcion());
                    ejecucion.setValor(ej.getValor());
                    ejecucion.setEditable(isEditable);
                    ejecucion.setMes(new java.util.Date(ej.getMes().getTime()));
                    return ejecucion;
                })
                .collect(Collectors.groupingBy(ProyectoEjecucionDTO::getMes));

        /*************************************************
         * Modificación: se invocan aquí los cálculos    *
         * para la Distribución de Ingresos y            *
         * las Horas Totales para que en la tabla        *
         * RT_EJECUCIONES se actualicen a la vez         *
         * que en RT_PLANNING.                           *
         *************************************************/

        calcularDistribucionIngresos(idProyecto);
        calcularTotalHoras(idProyecto);

        return getProyectoRentabilidadDTO(estadosRentabilidad, ejecucionesDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO actualizarRentabilidad(Integer idProyecto, ProyectoRentabilidadDTO rentabilidad) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            // obtener ejecuciones guardadas en BBDD
            List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);

            if(!ejecuciones.isEmpty()){
                for (List<ProyectoEjecucionDTO> proyectoEjecucionDTOS : rentabilidad.getEjecuciones().values()) {
                    List<RtEjecuciones> ejecucionesActualizadas = proyectoEjecucionDTOS
                            .stream()
                            .sorted(Comparator.comparing(
                                    ej -> ej.getIdTipoCalculoRentabilidad() == 3 ? 1 : 0
                            ))
                            //.filter(ProyectoEjecucionDTO::isEditable)
                            .map(ej -> {

                                /*****************************************************************************
                                 * Modificación: se ha modificado que las ejecuciones se busquen por mes     *
                                 * y por su tipo de cálculo de rentabilidad, ya que los idEjecucion de las   *
                                 * tablas RT_PLANNING y RT_EJECUCIONES no concuerdan en la numeración, lo    *
                                 * que provocaba que creara nuevas imputaciones con campos a null y          *
                                 * diera un error al actualizar las imputaciones en RT_EJECUCIONES para      *
                                 * la pestaña de Seguimiento.                                                *
                                 *****************************************************************************/

                                Optional<RtEjecuciones> rtEjecucionesOpt = ejecuciones.stream()
                                        //.filter(ejecucion -> Objects.equals(ejecucion.getIdEjecucion(), ej.getIdEjecucion()))
                                        .filter(ejecucion -> Objects.equals(ejecucion.getMes(), ej.getMes()))
                                        .filter(ejecucion -> Objects.equals(ejecucion.getIdTipoCalculoRentabilidad(), ej.getIdTipoCalculoRentabilidad()))
                                        .findAny();
                                RtEjecuciones ejecucion = rtEjecucionesOpt.orElseGet(RtEjecuciones::new);
                                if (rtEjecucionesOpt.isEmpty()) {
                                    ejecucion.setIdProyecto(idProyecto);
                                    ejecucion.setIdTipoCalculoRentabilidad(ej.getIdTipoCalculoRentabilidad());
                                    ejecucion.setMes(new java.sql.Date(ej.getMes().getTime()));
                                    ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                                    ejecucion.setEditable(false);
                                } else {
                                    if(BigDecimal.valueOf(ej.getValor()).setScale(2, RoundingMode.HALF_UP).doubleValue() != ejecucion.getValor()){

                                        boolean noTipo23 = ejecucion.getIdTipoCalculoRentabilidad()!=2
                                                && ejecucion.getIdTipoCalculoRentabilidad()!=3;

                                        if(noTipo23){
                                            ejecucion.setValor(BigDecimal.valueOf(ej.getValor()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                                            ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                                            ejecucion.setFechaModi(new Date());
                                        }
                                    }
                                }

                                DecimalFormat df = new DecimalFormat("0.00");
                                return ejecucion;
                            })
                            .collect(Collectors.toList());
                    // guardar ejecuciones en BBDD
                    ejecucionesRepository.saveAll(ejecucionesActualizadas);
                }
            }
            // actualizar estados de rentabilidad
            RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);

            boolean modificadoValorORentInicial = false;
            if(estadosRentabilidad != null){
                if (!Objects.equals(rentabilidad.getEstadoRentabilidad().getValorOferta(), estadosRentabilidad.getValorOferta().doubleValue())) {
                    BigDecimal valorDeOfertaBD = new BigDecimal(rentabilidad.getEstadoRentabilidad().getValorOferta());
                    BigDecimal valorDeOfertaRound = valorDeOfertaBD.setScale(2, RoundingMode.HALF_UP);
                    estadosRentabilidad.setValorOferta(valorDeOfertaRound);
                    modificadoValorORentInicial = true;
                }
                if (!Objects.equals(rentabilidad.getEstadoRentabilidad().getRentabilidadInicial(), estadosRentabilidad.getRentabilidadInicial().doubleValue())) {
                    estadosRentabilidad.setRentabilidadInicial(BigDecimal.valueOf(rentabilidad.getEstadoRentabilidad().getRentabilidadInicial()));
                    modificadoValorORentInicial = true;
                }
                if (!Objects.equals(rentabilidad.getEstadoRentabilidad().getRentabilidadMinimaObjetivo(), estadosRentabilidad.getRentabilidadMinimaObjetivo().doubleValue())) {
                    estadosRentabilidad.setRentabilidadMinimaObjetivo(BigDecimal.valueOf(rentabilidad.getEstadoRentabilidad().getRentabilidadMinimaObjetivo()));
                }
                if(modificadoValorORentInicial){
                    estadosRentabilidad.setFechaModi(new Date());
                    estadosRentabilidad.setIdCiaUsuarioModi(loggedUserIdCia);
                }
                // guardar estados de rentabilidad en BBDD
                rtEstadosRentabilidadRepository.save(estadosRentabilidad);
            }else{
                RtEstadosRentabilidad estadosRentabilidadNuevo = this.creaEstadoRentabilidad(rentabilidad.getEstadoRentabilidad(), idProyecto);
                rtEstadosRentabilidadRepository.save(estadosRentabilidadNuevo);
            }

            return generarDTORentabilidad(idProyecto);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE,userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Mëtodo que actualiza la planning de un proyecto.
     * @param idProyecto
     * @param rentabilidad
     * @return
     * @throws IntranetException
     */
    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO actualizarPlanning(Integer idProyecto, ProyectoRentabilidadDTO rentabilidad) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            // obtener ejecuciones guardadas en BBDD
            List<RtPlanning> ejecuciones = planningRepository.getEjecucionesByIdProyecto(idProyecto);
            if(!ejecuciones.isEmpty()){
                for (List<ProyectoEjecucionDTO> proyectoEjecucionDTOS : rentabilidad.getEjecuciones().values()) {
                    List<RtPlanning> ejecucionesActualizadas = proyectoEjecucionDTOS
                            .stream()
                            .sorted(Comparator.comparing(
                                    ej -> ej.getIdTipoCalculoRentabilidad() == 3 ? 1 : 0
                            ))
                            //.filter(ProyectoEjecucionDTO::isEditable)
                            .map(ej -> {
                                Optional<RtPlanning> rtPlanningOpt = ejecuciones.stream()
                                        .filter(ejecucion -> Objects.equals(ejecucion.getIdEjecucion(), ej.getIdEjecucion()))
                                        .findAny();
                                RtPlanning ejecucion = rtPlanningOpt.orElseGet(RtPlanning::new);
                                if (!rtPlanningOpt.isPresent()) {
                                    ejecucion.setIdProyecto(idProyecto);
                                    ejecucion.setIdTipoCalculoRentabilidad(ej.getIdTipoCalculoRentabilidad());
                                    ejecucion.setMes(new java.sql.Date(ej.getMes().getTime()));
                                    ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                                    ejecucion.setIdCiaUsuarioModi(null);
                                    ejecucion.setEditable(false);
                                } else {
                                    if(BigDecimal.valueOf(ej.getValor()).setScale(2, RoundingMode.HALF_UP).doubleValue() != ejecucion.getValor()){

                                        boolean noTipo23 = ejecucion.getIdTipoCalculoRentabilidad()!=2
                                                && ejecucion.getIdTipoCalculoRentabilidad()!=3;

                                        if(noTipo23){
                                            ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                                            ejecucion.setFechaModi(new Date());
                                            ejecucion.setValor(BigDecimal.valueOf(ej.getValor()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                                        }

                                    }

                                }

                                DecimalFormat df = new DecimalFormat("0.00");

                                return ejecucion;
                            })
                            .collect(Collectors.toList());
                    // guardar ejecuciones en BBDD
                    planningRepository.saveAll(ejecucionesActualizadas);
                }
                actualizarRentabilidad(idProyecto, rentabilidad); // ----> NOTA: ¡SE ACTUALIZA LA RENTABILIDAD UNA VEZ SE ACTUALIZA LA PLANNING!
            }
            return generarDTORentabilidadPlanning(idProyecto);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE,userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    private RtEstadosRentabilidad creaEstadoRentabilidad(ProyectoEstadoRentabilidadDTO proyectoEstadoRentabilidadDTO, Integer idProyecto) throws IntranetException {
        RtEstadosRentabilidad rtEstadosRentabilidad = new RtEstadosRentabilidad();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        try {
            rtEstadosRentabilidad.setRentabilidadInicial(BigDecimal.valueOf(proyectoEstadoRentabilidadDTO.getRentabilidadInicial()));
            rtEstadosRentabilidad.setRentabilidadMinimaObjetivo(BigDecimal.valueOf(proyectoEstadoRentabilidadDTO.getRentabilidadMinimaObjetivo()));
            rtEstadosRentabilidad.setValorOferta(BigDecimal.valueOf(proyectoEstadoRentabilidadDTO.getValorOferta()));
            rtEstadosRentabilidad.setIdProyecto(idProyecto);
            rtEstadosRentabilidad.setFechaAlta(new java.sql.Date(System.currentTimeMillis()));
            rtEstadosRentabilidad.setIdCiaUsuarioAlta(loggedUserIdCia);

            return rtEstadosRentabilidad;
        }catch (Exception  e){
            log.error(LogConstants.LOG_ERROR_RESPONSE,userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }


    @Transactional(rollbackFor = Exception.class)
    public void borrarEjecucionesDespuesFechaFinOGarantia(Integer idProyecto) throws IntranetException{

        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));

        //LocalDate fechaFinOGarantia = proyectoRepository.obtenerFecha(idProyecto);

        if(proyecto.getFechaGarantia()!=null){
            java.sql.Date fechaDiaUno = java.sql.Date.valueOf(proyecto.getFechaGarantia().toLocalDate().withDayOfMonth(1));
            ejecucionesRepository.deleteEjecucionesGarantiaRowsOutOfNewDate(idProyecto,fechaDiaUno);
            ejecucionesRepository.deleteEjecucionesRentGarantiaRowsOutOfNewDate(idProyecto, fechaDiaUno);
            planningRepository.deletePlanningGarantiaRowsOutOfNewDate(idProyecto, fechaDiaUno);
        }

    }



    @Transactional(rollbackFor = Exception.class)
    public void borrarEjecucionesDespuesDeFechaFin(Integer idProyecto) throws IntranetException{
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        LocalDate fechaFin = proyecto.getFechaFin() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1);

        List<PrEquiposTrabajo> equipoTrabajo = equiposTrabajoRepository.getEquiposTrabajoById(idProyecto);
        //TODO get fecha fin de los componentes del equipo de trabajo. Si alguna de las fechas es mayor que
        //la variable "fechaFin", convertir fechaFin en la mayor fecha fin del equipo de trabajo.
        // Se almacena la fechaFin más grande de los trabajadores del proyecto
        LocalDate fechaFinImputada = null;
        for(PrEquiposTrabajo trabajador: equipoTrabajo){
            if(trabajador.getFechaFin() != null){
                if(fechaFinImputada == null){
                    fechaFinImputada = DateUtil.convertToLocalDate(new java.sql.Date(trabajador.getFechaFin().getTime()));
                }
                else{
                    int compare = fechaFinImputada.compareTo(DateUtil.convertToLocalDate(new java.sql.Date(trabajador.getFechaFin().getTime())));
                    if(compare < 0){
                        fechaFinImputada = DateUtil.convertToLocalDate(new java.sql.Date(trabajador.getFechaFin().getTime()));
                    }
                }
            }
        }
        // Si la fechaFin más grande de los trabajadores del proyecto es mayor que la nueva fechaFin elegida,
        // la fecha fin elegida se modifica con la del trabajador
        if(fechaFinImputada != null){
            int compare = fechaFinImputada.compareTo(fechaFin);
            if(compare>0){
                fechaFin = fechaFinImputada;
            }
        }
        ejecucionesRepository.deleteAllAfterDate(idProyecto, java.sql.Date.valueOf(fechaFin));
    }

    @Transactional(rollbackFor = Exception.class)
    public void borrarEjecucionesDespuesDeFechaFinPlanning(Integer idProyecto) throws IntranetException{
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        LocalDate fechaFin = proyecto.getFechaFin() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1);

        List<PrEquiposTrabajo> equipoTrabajo = equiposTrabajoRepository.getEquiposTrabajoById(idProyecto);
        //TODO get fecha fin de los componentes del equipo de trabajo. Si alguna de las fechas es mayor que
        //la variable "fechaFin", convertir fechaFin en la mayor fecha fin del equipo de trabajo.
        // Se almacena la fechaFin más grande de los trabajadores del proyecto
        LocalDate fechaFinImputada = null;
        for(PrEquiposTrabajo trabajador: equipoTrabajo){
            if(trabajador.getFechaFin() != null){
                if(fechaFinImputada == null){
                    fechaFinImputada = DateUtil.convertToLocalDate(new java.sql.Date(trabajador.getFechaFin().getTime()));
                }
                else{
                    int compare = fechaFinImputada.compareTo(DateUtil.convertToLocalDate(new java.sql.Date(trabajador.getFechaFin().getTime())));
                    if(compare < 0){
                        fechaFinImputada = DateUtil.convertToLocalDate(new java.sql.Date(trabajador.getFechaFin().getTime()));
                    }
                }
            }
        }
        // Si la fechaFin más grande de los trabajadores del proyecto es mayor que la nueva fechaFin elegida,
        // la fecha fin elegida se modifica con la del trabajador
        if(fechaFinImputada != null){
            int compare = fechaFinImputada.compareTo(fechaFin);
            if(compare>0){
                fechaFin = fechaFinImputada;
            }
        }
        planningRepository.deleteAllAfterDate(idProyecto, java.sql.Date.valueOf(fechaFin));
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> generarEjecucionesVacias(Integer idProyecto) throws IntranetException {
        // obtener el usuario loggeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        // obtener ejecuciones del proyecto
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone();
        // generar ejecuciones que faltan
        LocalDate fechaFin;

        /*************************************************************************************************************
         * Modificación: se ha modificado que siempre se coja la fecha de inicio del proyecto y no la de arranque    *
         * por problemas al mostrar las tablas.                                                                      *
         *************************************************************************************************************/
        //LocalDate fechaArranque = proyecto.getFechaArranqueProyecto() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaArranqueProyecto().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaInicio().getTime())).withDayOfMonth(1) ;
        LocalDate fechaArranque = DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaInicio().getTime())).withDayOfMonth(1) ;
        if (proyecto.getFechaGarantia() != null){
            fechaFin = proyecto.getFechaGarantia() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaGarantia().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaGarantia().getTime())).withDayOfMonth(1);

        }
        else {
            fechaFin = proyecto.getFechaFin() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1);
        }
        //Se comprueba que nos encontremos dentro de la fecha de garantía. En caso afirmativo, modificar la fechafin = fechaGarantía.
        long meses = ChronoUnit.MONTHS.between(fechaArranque, fechaFin);

        for (int i = 0; i <= meses; i++) {
            LocalDate mes = fechaArranque.plusMonths(i);

            for (CtTipoCalculoRentabilidad tipoRentabilidad : tiposRentabilidad) {
                boolean existe = ejecuciones
                        .stream()
                        .anyMatch(ejecucion -> DateUtil.isSameMonth(ejecucion.getMes(), DateUtil.convertToDate(mes)) && Objects.equals(ejecucion.getIdTipoCalculoRentabilidad(), tipoRentabilidad.getIdTipoCalculoRent()));
                if (!existe) {
                    RtEjecuciones ejecucion = new RtEjecuciones();
                    ejecucion.setIdProyecto(idProyecto);
                    ejecucion.setProyecto(proyecto);
                    ejecucion.setIdTipoCalculoRentabilidad(tipoRentabilidad.getIdTipoCalculoRent());
                    ejecucion.setTipoCalculoRentabilidad(tipoRentabilidad);
                    ejecucion.setMes(DateUtil.convertToDate(mes));
                    ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                    ejecucion.setValor(0.0);
                    ejecucion.setEditable(tipoRentabilidad.getEditable() && DateUtil.convertToDate(mes).after(new Date()));
                    ejecuciones.add(ejecucion);
                }
            }
        }

        // actualizar datos en BBDD
        return ejecucionesRepository.saveAll(ejecuciones);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecucionesRent> generarEjecucionesVaciasRent(Integer idProyecto) throws IntranetException {
        // obtener el usuario loggeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        // obtener ejecuciones del proyecto
        List<RtEjecucionesRent> ejecuciones = ejecucionesRentRepository.getEjecucionesByIdProyectoRent(idProyecto);
        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone();
        // generar ejecuciones que faltan
        LocalDate fechaFin;

        /*************************************************************************************************************
         * Modificación: se ha modificado que siempre se coja la fecha de inicio del proyecto y no la de arranque    *
         * por problemas al mostrar las tablas.                                                                      *
         *************************************************************************************************************/
        //LocalDate fechaArranque = proyecto.getFechaArranqueProyecto() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaArranqueProyecto().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaInicio().getTime())).withDayOfMonth(1) ;
        LocalDate fechaArranque = DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaInicio().getTime())).withDayOfMonth(1) ;
        if (proyecto.getFechaGarantia() != null){
            fechaFin = proyecto.getFechaGarantia() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaGarantia().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaGarantia().getTime())).withDayOfMonth(1);

        }
        else {
            fechaFin = proyecto.getFechaFin() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1);
        }
        //Se comprueba que nos encontremos dentro de la fecha de garantía. En caso afirmativo, modificar la fechafin = fechaGarantía.
        long meses = ChronoUnit.MONTHS.between(fechaArranque, fechaFin);

        for (int i = 0; i <= meses; i++) {
            LocalDate mes = fechaArranque.plusMonths(i);

            for (CtTipoCalculoRentabilidad tipoRentabilidad : tiposRentabilidad) {
                boolean existe = ejecuciones
                        .stream()
                        .anyMatch(ejecucion -> DateUtil.isSameMonth(ejecucion.getMes(), DateUtil.convertToDate(mes)) && Objects.equals(ejecucion.getIdTipoCalculoRentabilidad(), tipoRentabilidad.getIdTipoCalculoRent()));
                if (!existe) {
                    RtEjecucionesRent ejecucion = new RtEjecucionesRent();
                    ejecucion.setIdProyecto(idProyecto);
                    ejecucion.setProyecto(proyecto);
                    ejecucion.setIdTipoCalculoRentabilidad(tipoRentabilidad.getIdTipoCalculoRent());
                    ejecucion.setTipoCalculoRentabilidad(tipoRentabilidad);
                    ejecucion.setMes(DateUtil.convertToDate(mes));
                    ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                    ejecucion.setValor(0.0);
                    ejecucion.setEditable(tipoRentabilidad.getEditable() && DateUtil.convertToDate(mes).after(new Date()));
                    ejecuciones.add(ejecucion);
                }
            }
        }

        // actualizar datos en BBDD
        return ejecucionesRentRepository.saveAll(ejecuciones);
    }

    /**
     * Método para guardar inicialmente las ejecuciones vacías en la tabla RT_PLANNING de la BBDD.
     * @param idProyecto
     * @return
     * @throws IntranetException
     */
    @Transactional(rollbackFor = Exception.class)
    public List<RtPlanning> generarEjecucionesVaciasPlanning(Integer idProyecto) throws IntranetException {
        // obtener el usuario loggeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        // obtener ejecuciones del proyecto
        List<RtPlanning> ejecuciones = planningRepository.getEjecucionesByIdProyecto(idProyecto);

        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone();
        // generar ejecuciones que faltan
        LocalDate fechaFin;

        /*************************************************************************************************************
         * Modificación: se ha modificado que siempre se coja la fecha de inicio del proyecto y no la de arranque    *
         * por problemas al mostrar las tablas.                                                                      *
         *************************************************************************************************************/
        //LocalDate fechaArranque = proyecto.getFechaArranqueProyecto() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaArranqueProyecto().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaInicio().getTime())).withDayOfMonth(1);
        LocalDate fechaArranque = DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaInicio().getTime())).withDayOfMonth(1);
        if (proyecto.getFechaGarantia() != null) {
            fechaFin = proyecto.getFechaGarantia() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaGarantia().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaGarantia().getTime())).withDayOfMonth(1);

        } else {
            fechaFin = proyecto.getFechaFin() != null ? DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1) : DateUtil.convertToLocalDate(new java.sql.Date(proyecto.getFechaFin().getTime())).withDayOfMonth(1);
        }
        //Se comprueba que nos encontremos dentro de la fecha de garantía. En caso afirmativo, modificar la fechafin = fechaGarantía.
        long meses = ChronoUnit.MONTHS.between(fechaArranque, fechaFin);

        for (int i = 0; i <= meses; i++) {
            LocalDate mes = fechaArranque.plusMonths(i);

            for (CtTipoCalculoRentabilidad tipoRentabilidad : tiposRentabilidad) {
                boolean existe = ejecuciones
                        .stream()
                        .anyMatch(ejecucion -> DateUtil.isSameMonth(ejecucion.getMes(), DateUtil.convertToDate(mes)) && Objects.equals(ejecucion.getIdTipoCalculoRentabilidad(), tipoRentabilidad.getIdTipoCalculoRent()));
                if (!existe) {
                    RtPlanning ejecucion = new RtPlanning();
                    ejecucion.setIdProyecto(idProyecto);
                    ejecucion.setProyecto(proyecto);
                    ejecucion.setIdTipoCalculoRentabilidad(tipoRentabilidad.getIdTipoCalculoRent());
                    ejecucion.setTipoCalculoRentabilidad(tipoRentabilidad);
                    ejecucion.setMes(DateUtil.convertToDate(mes));
                    ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                    ejecucion.setValor(0.0);
                    ejecucion.setEditable(tipoRentabilidad.getEditable() && DateUtil.convertToDate(mes).after(new Date()));
                    ejecuciones.add(ejecucion);
                }
            }
        }
        // actualizar datos en BBDD
        return planningRepository.saveAll(ejecuciones);
    }

    public RtEstadosRentabilidad obtenerValorDeOferta(Integer idProyecto){
        return rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO calcularRentabilidad(Integer idProyecto) throws IntranetException {

        if(rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto) == null){
            //throw new IntranetException(ErroresEnum.RENTABILITY_OFFER_VALUE_DOESNOT_EXIST);
            return null;
        }
        //ejecucionesRepository.deleteAllBeforeDate(idProyecto, new java.sql.Date(new Date().getTime()));

        // Se eliminan los registros sobrantes
        borrarEjecucionesDespuesFechaFinOGarantia(idProyecto);
        //borrarEjecucionesDespuesDeFechaFin(idProyecto);
        // inicializar matriz si fuera necesario
        generarEjecucionesVacias(idProyecto);
        // calcular la lista de ejecuciones de distribución de ingresos
        calcularDistribucionIngresos(idProyecto);
        // obtener horas imputadas
        obtenerHorasImputadasPorPuesto(idProyecto);
        // calcular total de horas por mes
        calcularTotalHoras(idProyecto);
        // obtener coste total por mes
        //calcularCosteTotal(idProyecto);
        // obtener margen bruto por mes
        //calcularMargenBruto(idProyecto);
        // calcular % rentabilidad por mes
        //calcularRentabilidadMes(idProyecto);
        // calcular los valores de la rentabilidad hasta la fecha fin
        //calcularRentabilidadFechaFin(idProyecto);
        // calcular los valores de la rentabilidad para fecha fin + fecha garantia
        //calcularRentabilidadTotal(idProyecto);

        // generar DTO
        return generarDTORentabilidad(idProyecto);
    }

    /*@Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO calcularRentabilidadRent(Integer idProyecto) throws IntranetException {

        if(rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto) == null){
            //throw new IntranetException(ErroresEnum.RENTABILITY_OFFER_VALUE_DOESNOT_EXIST);
            return null;
        }
        ejecucionesRepository.deleteAllBeforeDate(idProyecto, new java.sql.Date(new Date().getTime()));

        // Se eliminan los registros sobrantes
        borrarEjecucionesDespuesDeFechaFin(idProyecto);
        // inicializar matriz si fuera necesario
        generarEjecucionesVaciasRent(idProyecto);
        // calcular la lista de ejecuciones de distribución de ingresos
        calcularDistribucionIngresosRent(idProyecto);
        // obtener horas imputadas
        obtenerHorasImputadasPorPuestoRent(idProyecto);
        // calcular total de horas por mes
        calcularTotalHorasRent(idProyecto);
        // obtener coste total por mes
        calcularCosteTotalRent(idProyecto);
        // obtener margen bruto por mes
        calcularMargenBrutoRent(idProyecto);
        // calcular % rentabilidad por mes
        calcularRentabilidadMesRent(idProyecto);
        // calcular los valores de la rentabilidad hasta la fecha fin
        calcularRentabilidadFechaFin(idProyecto);
        // calcular los valores de la rentabilidad para fecha fin + fecha garantia
        calcularRentabilidadTotal(idProyecto);

        // generar DTO
        return generarDTORentabilidadRent(idProyecto);
    }*/

    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO calcularRentabilidadPlanning(Integer idProyecto) throws IntranetException {

        if(rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto) == null){
            //throw new IntranetException(ErroresEnum.RENTABILITY_OFFER_VALUE_DOESNOT_EXIST);
            return null;
        }
        //planningRepository.deleteAllBeforeDate(idProyecto, new java.sql.Date(new Date().getTime()));

        // Se eliminan los registros sobrantes
        //borrarEjecucionesDespuesDeFechaFinPlanning(idProyecto);
        // inicializar matriz si fuera necesario
        generarEjecucionesVaciasPlanning(idProyecto);
        // calcular la lista de ejecuciones de distribución de ingresos
        calcularDistribucionIngresosPlanning(idProyecto);
        // obtener horas imputadas --> EN LA PLANNING NO HACE FALTA SUMAR LAS HORAS DE LOS EMPLEADOS, ES SOLO EN SEGUIMIENTO.
        //obtenerHorasImputadasPorPuestoPlanning(idProyecto);
        // calcular total de horas por mes
        calcularTotalHorasPlanning(idProyecto);
        // obtener coste total por mes
        //calcularCosteTotalPlanning(idProyecto);
        // obtener margen bruto por mes
        //calcularMargenBrutoPlanning(idProyecto);
        // calcular % rentabilidad por mes
        //calcularRentabilidadMesPlanning(idProyecto);
        // calcular los valores de la rentabilidad hasta la fecha fin
        //calcularRentabilidadFechaFin(idProyecto);
        // calcular los valores de la rentabilidad para fecha fin + fecha garantia
        //calcularRentabilidadTotal(idProyecto);

        // generar DTO
        return generarDTORentabilidadPlanning(idProyecto);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> calcularDistribucionIngresos(Integer idProyecto) throws IntranetException {
        // obtener el usuario loggeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            // obtener estados de rentabilidad y ejecuciones
            RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
            List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
            // obtener el valor de la oferta
            double oferta = estadosRentabilidad.getValorOferta() != null ? estadosRentabilidad.getValorOferta().doubleValue() : 0;
            // obtener tanto el grado de avance como la distribución de ingresos si ya se había guardado una
            List<RtEjecuciones> gradoAvance = ejecuciones.stream().filter(ej -> ej.getIdTipoCalculoRentabilidad() == 1).collect(Collectors.toList());
            List<RtEjecuciones> distribucionIngresos = ejecuciones.stream().filter(ej -> ej.getIdTipoCalculoRentabilidad() == 2).collect(Collectors.toList());
            // TODO: Comprobar que la suma del grado de avance sea del 100%
            // por cada grado de avance, calcular una distribución de ingresos (grados de avance a cero también)
            List<RtEjecuciones> distribucionIngresosActualizada = gradoAvance
                    .stream()
                    .map(gradoAvanceMes -> {
                        log.info(LogConstants.LOG_CALCULAR_RENTABILIDAD,userLoggedIn,idProyecto);
                        Optional<RtEjecuciones> distribucionIngresosMesOpt = distribucionIngresos
                                .stream()
                                .filter(di -> Objects.equals(di.getMes(), gradoAvanceMes.getMes()))
                                .findFirst();

                        RtEjecuciones distribucionIngresosMes = distribucionIngresosMesOpt.orElseGet(RtEjecuciones::new);
                        if (distribucionIngresosMesOpt.isEmpty()) {
                            distribucionIngresosMes.setIdProyecto(gradoAvanceMes.getIdProyecto());
                            distribucionIngresosMes.setIdTipoCalculoRentabilidad(2);
                            distribucionIngresosMes.setMes(gradoAvanceMes.getMes());
                            distribucionIngresosMes.setIdCiaUsuarioAlta(loggedUserIdCia);
                            distribucionIngresosMes.setEditable(false);
                        } else {
                            double valor = gradoAvanceMes.getValor();
                            double valorIngresos = (valor / 100.0) * oferta;
                            if(distribucionIngresosMes.getValor()!=valorIngresos){
                                distribucionIngresosMes.setValor(valorIngresos);
                                distribucionIngresosMes.setIdCiaUsuarioModi(loggedUserIdCia);
                                distribucionIngresosMes.setFechaModi(new Date());
                            }
                        }
                        return distribucionIngresosMes;
                    })
                    .collect(Collectors.toList());
            // guardar distribucion de ingresos en BBDD
            return ejecucionesRepository.saveAll(distribucionIngresosActualizada);
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE,userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /*@Transactional(rollbackFor = Exception.class)
    public List<RtEjecucionesRent> calcularDistribucionIngresosRent(Integer idProyecto) throws IntranetException {
        // obtener el usuario loggeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            // obtener estados de rentabilidad y ejecuciones
            RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
            List<RtEjecucionesRent> ejecuciones = ejecucionesRentRepository.getEjecucionesByIdProyectoRent(idProyecto);
            // obtener el valor de la oferta
            double oferta = estadosRentabilidad.getValorOferta() != null ? estadosRentabilidad.getValorOferta().doubleValue() : 0;
            // obtener tanto el grado de avance como la distribución de ingresos si ya se había guardado una
            List<RtEjecucionesRent> gradoAvance = ejecuciones.stream().filter(ej -> ej.getIdTipoCalculoRentabilidad() == 1).collect(Collectors.toList());
            List<RtEjecucionesRent> distribucionIngresos = ejecuciones.stream().filter(ej -> ej.getIdTipoCalculoRentabilidad() == 2).collect(Collectors.toList());
            // TODO: Comprobar que la suma del grado de avance sea del 100%
            // por cada grado de avance, calcular una distribución de ingresos (grados de avance a cero también)
            List<RtEjecucionesRent> distribucionIngresosActualizada = gradoAvance
                    .stream()
                    .map(gradoAvanceMes -> {
                        log.info(LogConstants.LOG_CALCULAR_RENTABILIDAD,userLoggedIn,idProyecto);
                        Optional<RtEjecucionesRent> distribucionIngresosMesOpt = distribucionIngresos
                                .stream()
                                .filter(di -> Objects.equals(di.getMes(), gradoAvanceMes.getMes()))
                                .findFirst();

                        RtEjecucionesRent distribucionIngresosMes = distribucionIngresosMesOpt.orElseGet(RtEjecucionesRent::new);
                        if (distribucionIngresosMesOpt.isEmpty()) {
                            distribucionIngresosMes.setIdProyecto(gradoAvanceMes.getIdProyecto());
                            distribucionIngresosMes.setIdTipoCalculoRentabilidad(2);
                            distribucionIngresosMes.setMes(gradoAvanceMes.getMes());
                            distribucionIngresosMes.setIdCiaUsuarioAlta(loggedUserIdCia);
                            distribucionIngresosMes.setEditable(false);
                        } else {
                            distribucionIngresosMes.setIdCiaUsuarioModi(loggedUserIdCia);
                        }

                        distribucionIngresosMes.setValor((gradoAvanceMes.getValor() / 100.0) * oferta);
                        return distribucionIngresosMes;
                    })
                    .collect(Collectors.toList());
            // guardar distribucion de ingresos en BBDD
            return ejecucionesRentRepository.saveAll(distribucionIngresosActualizada);
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE,userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }*/

    @Transactional(rollbackFor = Exception.class)
    public List<RtPlanning> calcularDistribucionIngresosPlanning(Integer idProyecto) throws IntranetException {
        // obtener el usuario loggeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            // obtener estados de rentabilidad y ejecuciones
            RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
            List<RtPlanning> ejecuciones = planningRepository.getEjecucionesByIdProyecto(idProyecto);
            // obtener el valor de la oferta
            double oferta = estadosRentabilidad.getValorOferta() != null ? estadosRentabilidad.getValorOferta().doubleValue() : 0;
            // obtener tanto el grado de avance como la distribución de ingresos si ya se había guardado una
            List<RtPlanning> gradoAvance = ejecuciones.stream().filter(ej -> ej.getIdTipoCalculoRentabilidad() == 1).collect(Collectors.toList());
            List<RtPlanning> distribucionIngresos = ejecuciones.stream().filter(ej -> ej.getIdTipoCalculoRentabilidad() == 2).collect(Collectors.toList());
            // TODO: Comprobar que la suma del grado de avance sea del 100%
            // por cada grado de avance, calcular una distribución de ingresos (grados de avance a cero también)
            List<RtPlanning> distribucionIngresosActualizada = gradoAvance
                    .stream()
                    .map(gradoAvanceMes -> {
                        log.info(LogConstants.LOG_CALCULAR_RENTABILIDAD,userLoggedIn,idProyecto);
                        Optional<RtPlanning> distribucionIngresosMesOpt = distribucionIngresos
                                .stream()
                                .filter(di -> Objects.equals(di.getMes(), gradoAvanceMes.getMes()))
                                .findFirst();

                        RtPlanning distribucionIngresosMes = distribucionIngresosMesOpt.orElseGet(RtPlanning::new);
                        if (distribucionIngresosMesOpt.isEmpty()) {
                            distribucionIngresosMes.setIdProyecto(gradoAvanceMes.getIdProyecto());
                            distribucionIngresosMes.setIdTipoCalculoRentabilidad(2);
                            distribucionIngresosMes.setMes(gradoAvanceMes.getMes());
                            distribucionIngresosMes.setIdCiaUsuarioAlta(loggedUserIdCia);
                            distribucionIngresosMes.setEditable(false);
                        } else {
                            //distribucionIngresosMes.setIdCiaUsuarioModi(loggedUserIdCia);
                            if(distribucionIngresosMes.getIdTipoCalculoRentabilidad() == 2){
                                double porcentaje = planningRepository.getValorTipo1(distribucionIngresosMes.getIdProyecto(), distribucionIngresosMes.getMes());
                                double porcentajeOferta = (oferta*porcentaje)/100;
                                if(distribucionIngresosMes.getValor() != porcentajeOferta){
                                    distribucionIngresosMes.setValor(porcentajeOferta);
                                    distribucionIngresosMes.setIdCiaUsuarioModi(loggedUserIdCia);
                                    distribucionIngresosMes.setFechaModi(new Date());
                                }

                            }

                        }
                        return distribucionIngresosMes;
                    })
                    .collect(Collectors.toList());
            // guardar distribucion de ingresos en BBDD
            return planningRepository.saveAll(distribucionIngresosActualizada);
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE,userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> obtenerHorasImputadasPorPuesto(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener datos de proyecto y rentabilidad
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
        List<IaImputacionesHoras> imputaciones = iaImputacionesHorasRepository.obtenerHorasImputadasRentabilidad(idProyecto);
        // por cada imputación
        List<ImputacionHorasDTO> imputacionesHoras = new ArrayList<>();
        for (IaImputacionesHoras imputacion : imputaciones) {
            // obtener empleado que ha realizado la imputación
            Integer idCiaEmpleado = imputacion.getImputacionProyecto().getPeriodoImputacion().getIdCiaEmpleado();
            // obtener puesto del empleado cuando realizó la imputación
            Integer idCategoriaActual = empleadosRepository.findTipoCategoria(idCiaEmpleado);
            Integer idCategoria = empleadosRepository.findTipoCategoriaHistorico(idCiaEmpleado, idCategoriaActual, imputacion.getFechaImputacion());
            idCategoria = idCategoria != null ? idCategoria : idCategoriaActual;
            // buscar el tipo de cálculo de rentabilidad
            CtTipoCalculoRentabilidad tipoRentabilidad = tipoCalculoRentabilidadRepository.findByPuesto(idCategoria)
                    .orElse(tipoCalculoRentabilidadRepository.findById(4)
                            .orElseThrow(() -> new IntranetException(ErroresEnum.RENTABILITY_CALCULATION_TYPE_NOT_FOUND)));
            // obtengo el mes al que pertenece
            Date mes = DateUtil.convertToDate(DateUtil.convertToLocalDate(new java.sql.Date(imputacion.getFechaImputacion().getTime())).withDayOfMonth(1));

            ImputacionHorasDTO imputacionHoras = new ImputacionHorasDTO();
            imputacionHoras.setIdTipoCalculoRentabilidad(tipoRentabilidad.getIdTipoCalculoRent());
            imputacionHoras.setMes(mes);
            imputacionHoras.setHorasImputadas(imputacion.getHorasImputadas());
            imputacionesHoras.add(imputacionHoras);
        }
        // obtener horas imputadas por tipo de rentabilidad actualizando aquellas que ya existen en BBDD
        List<RtEjecuciones> ejecucionesActualizadas = imputacionesHoras.stream()
                .collect(Collectors.groupingBy(ImputacionHorasDTO::getIdTipoCalculoRentabilidad, Collectors.groupingBy(ImputacionHorasDTO::getMes, Collectors.summingDouble(ImputacionHorasDTO::getHorasImputadas))))
                .entrySet()
                .stream()
                .map(tipoRentabilidad -> tipoRentabilidad.getValue().entrySet()
                        .stream()
                        .map(mes -> {
                            Optional<RtEjecuciones> ejecucionAntiguaOpt = ejecuciones.stream()
                                    .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipoRentabilidad.getKey()))
                                    .filter(ej -> Objects.equals(DateUtil.convertToDate(DateUtil.convertToLocalDate(ej.getMes()).withDayOfMonth(1)), mes.getKey()))
                                    .findFirst();

                            RtEjecuciones ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecuciones::new);
                            if (ejecucionAntiguaOpt.isEmpty()) {
                                ejecucion.setIdProyecto(idProyecto);
                                ejecucion.setIdTipoCalculoRentabilidad(tipoRentabilidad.getKey());
                                ejecucion.setMes(new java.sql.Date(mes.getKey().getTime()));
                                ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                                ejecucion.setValor(mes.getValue());
                                ejecucion.setEditable(false);
                            } else {
                                if(!Objects.equals(ejecucion.getValor(), mes.getValue())){
                                    ejecucion.setValor(mes.getValue());
                                    ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                                    ejecucion.setFechaModi(new Date());
                                }
                            }
                            return ejecucion;
                        })
                        .collect(Collectors.toList()))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        // guardar ejecuciones actualizadas en BBDD
        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
    }

    /*@Transactional(rollbackFor = Exception.class)
    public List<RtEjecucionesRent> obtenerHorasImputadasPorPuestoRent(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener datos de proyecto y rentabilidad
        List<RtEjecucionesRent> ejecuciones = ejecucionesRentRepository.getEjecucionesByIdProyectoRent(idProyecto);
        List<IaImputacionesHoras> imputaciones = iaImputacionesHorasRepository.obtenerHorasImputadasRentabilidad(idProyecto);
        // por cada imputación
        List<ImputacionHorasDTO> imputacionesHoras = new ArrayList<>();
        for (IaImputacionesHoras imputacion : imputaciones) {
            // obtener empleado que ha realizado la imputación
            Integer idCiaEmpleado = imputacion.getImputacionProyecto().getPeriodoImputacion().getIdCiaEmpleado();
            // obtener puesto del empleado cuando realizó la imputación
            Integer idCategoriaActual = empleadosRepository.findTipoCategoria(idCiaEmpleado);
            Integer idCategoria = empleadosRepository.findTipoCategoriaHistorico(idCiaEmpleado, idCategoriaActual, imputacion.getFechaImputacion());
            idCategoria = idCategoria != null ? idCategoria : idCategoriaActual;
            // buscar el tipo de cálculo de rentabilidad
            CtTipoCalculoRentabilidad tipoRentabilidad = tipoCalculoRentabilidadRepository.findByPuesto(idCategoria)
                    .orElse(tipoCalculoRentabilidadRepository.findById(4)
                            .orElseThrow(() -> new IntranetException(ErroresEnum.RENTABILITY_CALCULATION_TYPE_NOT_FOUND)));
            // obtengo el mes al que pertenece
            Date mes = DateUtil.convertToDate(DateUtil.convertToLocalDate(new java.sql.Date(imputacion.getFechaImputacion().getTime())).withDayOfMonth(1));

            ImputacionHorasDTO imputacionHoras = new ImputacionHorasDTO();
            imputacionHoras.setIdTipoCalculoRentabilidad(tipoRentabilidad.getIdTipoCalculoRent());
            imputacionHoras.setMes(mes);
            imputacionHoras.setHorasImputadas(imputacion.getHorasImputadas());
            imputacionesHoras.add(imputacionHoras);
        }
        // obtener horas imputadas por tipo de rentabilidad actualizando aquellas que ya existen en BBDD
        List<RtEjecucionesRent> ejecucionesActualizadas = imputacionesHoras.stream()
                .collect(Collectors.groupingBy(ImputacionHorasDTO::getIdTipoCalculoRentabilidad, Collectors.groupingBy(ImputacionHorasDTO::getMes, Collectors.summingDouble(ImputacionHorasDTO::getHorasImputadas))))
                .entrySet()
                .stream()
                .map(tipoRentabilidad -> tipoRentabilidad.getValue().entrySet()
                        .stream()
                        .map(mes -> {
                            Optional<RtEjecucionesRent> ejecucionAntiguaOpt = ejecuciones.stream()
                                    .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipoRentabilidad.getKey()))
                                    .filter(ej -> Objects.equals(DateUtil.convertToDate(DateUtil.convertToLocalDate(ej.getMes()).withDayOfMonth(1)), mes.getKey()))
                                    .findFirst();

                            RtEjecucionesRent ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecucionesRent::new);
                            if (ejecucionAntiguaOpt.isEmpty()) {
                                ejecucion.setIdProyecto(idProyecto);
                                ejecucion.setIdTipoCalculoRentabilidad(tipoRentabilidad.getKey());
                                ejecucion.setMes(new java.sql.Date(mes.getKey().getTime()));
                                ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                                ejecucion.setValor(mes.getValue());
                                ejecucion.setEditable(false);
                            } else {
                                ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                            }
                            ejecucion.setValor(mes.getValue());
                            return ejecucion;
                        })
                        .collect(Collectors.toList()))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        // guardar ejecuciones actualizadas en BBDD
        return ejecucionesRentRepository.saveAll(ejecucionesActualizadas);
    }*/

    @Transactional(rollbackFor = Exception.class)
    public List<RtPlanning> obtenerHorasImputadasPorPuestoPlanning(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener datos de proyecto y rentabilidad
        List<RtPlanning> ejecuciones = planningRepository.getEjecucionesByIdProyecto(idProyecto);
        List<IaImputacionesHoras> imputaciones = iaImputacionesHorasRepository.obtenerHorasImputadasRentabilidad(idProyecto);
        // por cada imputación
        List<ImputacionHorasDTO> imputacionesHoras = new ArrayList<>();
        for (IaImputacionesHoras imputacion : imputaciones) {
            // obtener empleado que ha realizado la imputación
            Integer idCiaEmpleado = imputacion.getImputacionProyecto().getPeriodoImputacion().getIdCiaEmpleado();
            // obtener puesto del empleado cuando realizó la imputación
            Integer idCategoriaActual = empleadosRepository.findTipoCategoria(idCiaEmpleado);
            Integer idCategoria = empleadosRepository.findTipoCategoriaHistorico(idCiaEmpleado, idCategoriaActual, imputacion.getFechaImputacion());
            idCategoria = idCategoria != null ? idCategoria : idCategoriaActual;
            // buscar el tipo de cálculo de rentabilidad
            CtTipoCalculoRentabilidad tipoRentabilidad = tipoCalculoRentabilidadRepository.findByPuesto(idCategoria)
                    .orElse(tipoCalculoRentabilidadRepository.findById(4)
                            .orElseThrow(() -> new IntranetException(ErroresEnum.RENTABILITY_CALCULATION_TYPE_NOT_FOUND)));
            // obtengo el mes al que pertenece
            Date mes = DateUtil.convertToDate(DateUtil.convertToLocalDate(new java.sql.Date(imputacion.getFechaImputacion().getTime())).withDayOfMonth(1));

            ImputacionHorasDTO imputacionHoras = new ImputacionHorasDTO();
            imputacionHoras.setIdTipoCalculoRentabilidad(tipoRentabilidad.getIdTipoCalculoRent());
            imputacionHoras.setMes(mes);
            imputacionHoras.setHorasImputadas(imputacion.getHorasImputadas());
            imputacionesHoras.add(imputacionHoras);
        }
        // obtener horas imputadas por tipo de rentabilidad actualizando aquellas que ya existen en BBDD
        List<RtPlanning> ejecucionesActualizadas = imputacionesHoras.stream()
                .collect(Collectors.groupingBy(ImputacionHorasDTO::getIdTipoCalculoRentabilidad, Collectors.groupingBy(ImputacionHorasDTO::getMes, Collectors.summingDouble(ImputacionHorasDTO::getHorasImputadas))))
                .entrySet()
                .stream()
                .map(tipoRentabilidad -> tipoRentabilidad.getValue().entrySet()
                        .stream()
                        .map(mes -> {
                            Optional<RtPlanning> ejecucionAntiguaOpt = ejecuciones.stream()
                                    .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipoRentabilidad.getKey()))
                                    .filter(ej -> Objects.equals(DateUtil.convertToDate(DateUtil.convertToLocalDate(ej.getMes()).withDayOfMonth(1)), mes.getKey()))
                                    .findFirst();

                            RtPlanning ejecucion = ejecucionAntiguaOpt.orElseGet(RtPlanning::new);
                            if (ejecucionAntiguaOpt.isEmpty()) {
                                ejecucion.setIdProyecto(idProyecto);
                                ejecucion.setIdTipoCalculoRentabilidad(tipoRentabilidad.getKey());
                                ejecucion.setMes(new java.sql.Date(mes.getKey().getTime()));
                                ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                                ejecucion.setValor(mes.getValue());
                                ejecucion.setEditable(false);
                            } else {
                                //ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                            }
                            ejecucion.setValor(mes.getValue());
                            return ejecucion;
                        })
                        .collect(Collectors.toList()))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        // guardar ejecuciones actualizadas en BBDD
        return planningRepository.saveAll(ejecucionesActualizadas);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> calcularTotalHoras(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
        // obtener tipos de rentabilidad
        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone()
                .stream()
                .filter(tipo -> tipo.getPuesto() != null)
                .collect(Collectors.toList());

        List<RtEjecuciones> ejecucionesActualizadas = ejecuciones.stream()
                .collect(Collectors.groupingBy(RtEjecuciones::getMes))
                .entrySet()
                .stream()
                .map(entry -> {
                    Optional<RtEjecuciones> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 3))
                            .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                            .findFirst();

                    double horas = tiposRentabilidad
                            .stream()
                            .mapToDouble(tipo -> entry.getValue()
                                    .stream()
                                    .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipo.getIdTipoCalculoRent()))
                                    .mapToDouble(RtEjecuciones::getValor)
                                    .reduce(0, Double::sum))
                            .reduce(0, Double::sum);

                    RtEjecuciones ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecuciones::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(3);
                        ejecucion.setMes(entry.getKey());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        if(ejecucion.getValor()!=horas){
                            ejecucion.setValor(horas);
                            ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                            ejecucion.setFechaModi(new Date());
                        }
                    }

                    return ejecucion;
                })
                .collect(Collectors.toList());
        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
    }

    /*@Transactional(rollbackFor = Exception.class)
    public List<RtEjecucionesRent> calcularTotalHorasRent(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtEjecucionesRent> ejecuciones = ejecucionesRentRepository.getEjecucionesByIdProyectoRent(idProyecto);
        // obtener tipos de rentabilidad
        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone()
                .stream()
                .filter(tipo -> tipo.getPuesto() != null)
                .collect(Collectors.toList());

        List<RtEjecucionesRent> ejecucionesActualizadas = ejecuciones.stream()
                .collect(Collectors.groupingBy(RtEjecucionesRent::getMes))
                .entrySet()
                .stream()
                .map(entry -> {
                    Optional<RtEjecucionesRent> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 3))
                            .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                            .findFirst();

                    double horas = tiposRentabilidad
                            .stream()
                            .mapToDouble(tipo -> entry.getValue()
                                    .stream()
                                    .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipo.getIdTipoCalculoRent()))
                                    .mapToDouble(RtEjecucionesRent::getValor)
                                    .reduce(0, Double::sum))
                            .reduce(0, Double::sum);

                    RtEjecucionesRent ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecucionesRent::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(3);
                        ejecucion.setMes(entry.getKey());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }
                    ejecucion.setValor(horas);
                    return ejecucion;
                })
                .collect(Collectors.toList());
        return ejecucionesRentRepository.saveAll(ejecucionesActualizadas);
    }*/

    @Transactional(rollbackFor = Exception.class)
    public List<RtPlanning> calcularTotalHorasPlanning(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtPlanning> ejecuciones = planningRepository.getEjecucionesByIdProyecto(idProyecto);
        // obtener tipos de rentabilidad
        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone()
                .stream()
                .filter(tipo -> tipo.getPuesto() != null)
                .collect(Collectors.toList());

        List<RtPlanning> ejecucionesActualizadas = ejecuciones.stream()
                .collect(Collectors.groupingBy(RtPlanning::getMes))
                .entrySet()
                .stream()
                .map(entry -> {
                    Optional<RtPlanning> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 3))
                            .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                            .findFirst();

                    double horas = tiposRentabilidad
                            .stream()
                            .mapToDouble(tipo -> entry.getValue()
                                    .stream()
                                    .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipo.getIdTipoCalculoRent()))
                                    .mapToDouble(RtPlanning::getValor)
                                    .reduce(0, Double::sum))
                            .reduce(0, Double::sum);

                    RtPlanning ejecucion = ejecucionAntiguaOpt.orElseGet(RtPlanning::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(3);
                        ejecucion.setMes(entry.getKey());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        if(ejecucion.getValor()!=horas){
                            ejecucion.setValor(horas);
                            ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                            ejecucion.setFechaModi(new Date());
                        }
                    }
                    return ejecucion;
                })
                .collect(Collectors.toList());
        return planningRepository.saveAll(ejecucionesActualizadas);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> calcularCosteTotal(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        // obtener ejecuciones de proyecto
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
        // obtener tipos de rentabilidad
        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone()
                .stream()
                .filter(tipo -> tipo.getPuesto() != null)
                .collect(Collectors.toList());

        List<RtEjecuciones> ejecucionesActualizadas = ejecuciones.stream()
                .collect(Collectors.groupingBy(RtEjecuciones::getMes))
                .entrySet()
                .stream()
                .map(entry -> {
                    Optional<RtEjecuciones> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 9))
                            .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                            .findFirst();
                    Optional<RtEjecuciones> ejecucionOtrosCostes = ejecuciones.stream()
                            .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 8))
                            .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                            .findFirst();

                    double costeTotal = tiposRentabilidad
                            .stream()
                            .mapToDouble(tipo -> {
                                // obtener el coste/hora del puesto cuando se inició el proyecto
                                java.sql.Date fecha = proyecto.getFechaArranqueProyecto() != null ? proyecto.getFechaArranqueProyecto() :
                                        proyecto.getFechaInicio();
                                double costehora = puestosHistoricoService.obtenerCosteHora(tipo.getPuesto().getIdPuesto(), fecha);
                                // obtener las ejecuciones de un mes y tipo concreto
                                double horas = entry.getValue()
                                        .stream()
                                        .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipo.getIdTipoCalculoRent()))
                                        .mapToDouble(RtEjecuciones::getValor)
                                        .reduce(0, Double::sum);
                                // calcular el coste total del mes para la categoría correspondiente
                                return costehora * horas;
                            })
                            .reduce(0, Double::sum);

                    RtEjecuciones ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecuciones::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(9);
                        ejecucion.setMes(entry.getKey());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        //ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    if (ejecucionOtrosCostes.isPresent()) {
                        double otrosCostes = ejecucionOtrosCostes.get().getValor();
                        ejecucion.setValor(costeTotal + otrosCostes);
                    } else {
                        ejecucion.setValor(costeTotal);
                    }

                    return ejecucion;
                })
                .collect(Collectors.toList());

        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
    }

    /*@Transactional(rollbackFor = Exception.class)
    public List<RtEjecucionesRent> calcularCosteTotalRent(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        // obtener ejecuciones de proyecto
        List<RtEjecucionesRent> ejecuciones = ejecucionesRentRepository.getEjecucionesByIdProyectoRent(idProyecto);
        // obtener tipos de rentabilidad
        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone()
                .stream()
                .filter(tipo -> tipo.getPuesto() != null)
                .collect(Collectors.toList());

        List<RtEjecucionesRent> ejecucionesActualizadas = ejecuciones.stream()
                .collect(Collectors.groupingBy(RtEjecucionesRent::getMes))
                .entrySet()
                .stream()
                .map(entry -> {
                    Optional<RtEjecucionesRent> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 9))
                            .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                            .findFirst();
                    Optional<RtEjecucionesRent> ejecucionOtrosCostes = ejecuciones.stream()
                            .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 8))
                            .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                            .findFirst();

                    double costeTotal = tiposRentabilidad
                            .stream()
                            .mapToDouble(tipo -> {
                                // obtener el coste/hora del puesto cuando se inició el proyecto
                                java.sql.Date fecha = proyecto.getFechaArranqueProyecto() != null ? proyecto.getFechaArranqueProyecto() :
                                        proyecto.getFechaInicio();
                                double costehora = puestosHistoricoService.obtenerCosteHora(tipo.getPuesto().getIdPuesto(), fecha);
                                // obtener las ejecuciones de un mes y tipo concreto
                                double horas = entry.getValue()
                                        .stream()
                                        .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipo.getIdTipoCalculoRent()))
                                        .mapToDouble(RtEjecucionesRent::getValor)
                                        .reduce(0, Double::sum);
                                // calcular el coste total del mes para la categoría correspondiente
                                return costehora * horas;
                            })
                            .reduce(0, Double::sum);

                    RtEjecucionesRent ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecucionesRent::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(9);
                        ejecucion.setMes(entry.getKey());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    if (ejecucionOtrosCostes.isPresent()) {
                        double otrosCostes = ejecucionOtrosCostes.get().getValor();
                        ejecucion.setValor(costeTotal + otrosCostes);
                    } else {
                        ejecucion.setValor(costeTotal);
                    }

                    return ejecucion;
                })
                .collect(Collectors.toList());

        return ejecucionesRentRepository.saveAll(ejecucionesActualizadas);
    }*/

    @Transactional(rollbackFor = Exception.class)
    public List<RtPlanning> calcularCosteTotalPlanning(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        // obtener ejecuciones de proyecto
        List<RtPlanning> ejecuciones = planningRepository.getEjecucionesByIdProyecto(idProyecto);
        // obtener tipos de rentabilidad
        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone()
                .stream()
                .filter(tipo -> tipo.getPuesto() != null)
                .collect(Collectors.toList());

        List<RtPlanning> ejecucionesActualizadas = ejecuciones.stream()
                .collect(Collectors.groupingBy(RtPlanning::getMes))
                .entrySet()
                .stream()
                .map(entry -> {
                    Optional<RtPlanning> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 9))
                            .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                            .findFirst();
                    Optional<RtPlanning> ejecucionOtrosCostes = ejecuciones.stream()
                            .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 8))
                            .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                            .findFirst();

                    double costeTotal = tiposRentabilidad
                            .stream()
                            .mapToDouble(tipo -> {
                                // obtener el coste/hora del puesto cuando se inició el proyecto
                                java.sql.Date fecha = proyecto.getFechaArranqueProyecto() != null ? proyecto.getFechaArranqueProyecto() :
                                        proyecto.getFechaInicio();
                                double costehora = puestosHistoricoService.obtenerCosteHora(tipo.getPuesto().getIdPuesto(), fecha);
                                // obtener las ejecuciones de un mes y tipo concreto
                                double horas = entry.getValue()
                                        .stream()
                                        .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipo.getIdTipoCalculoRent()))
                                        .mapToDouble(RtPlanning::getValor)
                                        .reduce(0, Double::sum);
                                // calcular el coste total del mes para la categoría correspondiente
                                return costehora * horas;
                            })
                            .reduce(0, Double::sum);

                    RtPlanning ejecucion = ejecucionAntiguaOpt.orElseGet(RtPlanning::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(9);
                        ejecucion.setMes(entry.getKey());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        //ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    if (ejecucionOtrosCostes.isPresent()) {
                        double otrosCostes = ejecucionOtrosCostes.get().getValor();
                        ejecucion.setValor(costeTotal + otrosCostes);
                    } else {
                        ejecucion.setValor(costeTotal);
                    }

                    return ejecucion;
                })
                .collect(Collectors.toList());

        return planningRepository.saveAll(ejecucionesActualizadas);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> calcularMargenBruto(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);

        List<RtEjecuciones> ejecucionesActualizadas = ejecuciones.stream()
                .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 9))
                .map(ej -> {
                    Optional<RtEjecuciones> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 10))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    Optional<RtEjecuciones> ejecucionDistribucionIngresos = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 2))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    RtEjecuciones ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecuciones::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(10);
                        ejecucion.setMes(ej.getMes());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        //ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    double ingresos = ejecucionDistribucionIngresos.isPresent() ? ejecucionDistribucionIngresos.get().getValor() : 0;
                    ejecucion.setValor(BigDecimal.valueOf(ingresos - ej.getValor()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                    return ejecucion;
                })
                .collect(Collectors.toList());

        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
    }

    /*@Transactional(rollbackFor = Exception.class)
    public List<RtEjecucionesRent> calcularMargenBrutoRent(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtEjecucionesRent> ejecuciones = ejecucionesRentRepository.getEjecucionesByIdProyectoRent(idProyecto);

        List<RtEjecucionesRent> ejecucionesActualizadas = ejecuciones.stream()
                .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 9))
                .map(ej -> {
                    Optional<RtEjecucionesRent> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 10))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    Optional<RtEjecucionesRent> ejecucionDistribucionIngresos = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 2))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    RtEjecucionesRent ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecucionesRent::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(10);
                        ejecucion.setMes(ej.getMes());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    double ingresos = ejecucionDistribucionIngresos.isPresent() ? ejecucionDistribucionIngresos.get().getValor() : 0;
                    ejecucion.setValor(BigDecimal.valueOf(ingresos - ej.getValor()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                    return ejecucion;
                })
                .collect(Collectors.toList());

        return ejecucionesRentRepository.saveAll(ejecucionesActualizadas);
    }*/

    @Transactional(rollbackFor = Exception.class)
    public List<RtPlanning> calcularMargenBrutoPlanning(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtPlanning> ejecuciones = planningRepository.getEjecucionesByIdProyecto(idProyecto);

        List<RtPlanning> ejecucionesActualizadas = ejecuciones.stream()
                .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 9))
                .map(ej -> {
                    Optional<RtPlanning> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 10))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    Optional<RtPlanning> ejecucionDistribucionIngresos = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 2))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    RtPlanning ejecucion = ejecucionAntiguaOpt.orElseGet(RtPlanning::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(10);
                        ejecucion.setMes(ej.getMes());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        //ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    double ingresos = ejecucionDistribucionIngresos.isPresent() ? ejecucionDistribucionIngresos.get().getValor() : 0;
                    ejecucion.setValor(BigDecimal.valueOf(ingresos - ej.getValor()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                    return ejecucion;
                })
                .collect(Collectors.toList());

        return planningRepository.saveAll(ejecucionesActualizadas);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> calcularRentabilidadMes(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);

        List<RtEjecuciones> ejecucionesActualizadas = ejecuciones.stream()
                .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 10))
                .map(ej -> {
                    Optional<RtEjecuciones> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 11))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    Optional<RtEjecuciones> ejecucionMargenBruto = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 10))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    Optional<RtEjecuciones> ejecucionDistribucionIngresos = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 2))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    RtEjecuciones ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecuciones::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(11);
                        ejecucion.setMes(ej.getMes());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        //ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    double margenBruto = ejecucionMargenBruto.isPresent() ? ejecucionMargenBruto.get().getValor() : 0;
                    double distribucionIngresos = ejecucionDistribucionIngresos.isPresent() ? ejecucionDistribucionIngresos.get().getValor() : 0;
                    ejecucion.setValor(distribucionIngresos > 0 ? 100 * margenBruto / distribucionIngresos : 0);
                    return ejecucion;
                })
                .collect(Collectors.toList());

        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
    }

    /*@Transactional(rollbackFor = Exception.class)
    public List<RtEjecucionesRent> calcularRentabilidadMesRent(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtEjecucionesRent> ejecuciones = ejecucionesRentRepository.getEjecucionesByIdProyectoRent(idProyecto);

        List<RtEjecucionesRent> ejecucionesActualizadas = ejecuciones.stream()
                .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 10))
                .map(ej -> {
                    Optional<RtEjecucionesRent> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 11))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    Optional<RtEjecucionesRent> ejecucionMargenBruto = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 10))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    Optional<RtEjecucionesRent> ejecucionDistribucionIngresos = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 2))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    RtEjecucionesRent ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecucionesRent::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(11);
                        ejecucion.setMes(ej.getMes());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    double margenBruto = ejecucionMargenBruto.isPresent() ? ejecucionMargenBruto.get().getValor() : 0;
                    double distribucionIngresos = ejecucionDistribucionIngresos.isPresent() ? ejecucionDistribucionIngresos.get().getValor() : 0;
                    ejecucion.setValor(distribucionIngresos > 0 ? 100 * margenBruto / distribucionIngresos : 0);
                    return ejecucion;
                })
                .collect(Collectors.toList());

        return ejecucionesRentRepository.saveAll(ejecucionesActualizadas);
    }*/

    @Transactional(rollbackFor = Exception.class)
    public List<RtPlanning> calcularRentabilidadMesPlanning(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtPlanning> ejecuciones = planningRepository.getEjecucionesByIdProyecto(idProyecto);

        List<RtPlanning> ejecucionesActualizadas = ejecuciones.stream()
                .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 10))
                .map(ej -> {
                    Optional<RtPlanning> ejecucionAntiguaOpt = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 11))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    Optional<RtPlanning> ejecucionMargenBruto = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 10))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    Optional<RtPlanning> ejecucionDistribucionIngresos = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 2))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    RtPlanning ejecucion = ejecucionAntiguaOpt.orElseGet(RtPlanning::new);
                    if (ejecucionAntiguaOpt.isEmpty()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(11);
                        ejecucion.setMes(ej.getMes());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    double margenBruto = ejecucionMargenBruto.isPresent() ? ejecucionMargenBruto.get().getValor() : 0;
                    double distribucionIngresos = ejecucionDistribucionIngresos.isPresent() ? ejecucionDistribucionIngresos.get().getValor() : 0;
                    ejecucion.setValor(distribucionIngresos > 0 ? 100 * margenBruto / distribucionIngresos : 0);
                    return ejecucion;
                })
                .collect(Collectors.toList());

        return planningRepository.saveAll(ejecucionesActualizadas);
    }

    @Transactional(rollbackFor = Exception.class)
    public RtEstadosRentabilidad calcularRentabilidadTotal(Integer idProyecto) {
        // obtener los estados de rentabilidad
        RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);

        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
        // obtener ejecuciones de proyecto
        Date fechaArranque = proyecto.getFechaArranqueProyecto() != null? proyecto.getFechaArranqueProyecto():proyecto.getFechaInicio();
        Date fechaGarantia = proyecto.getFechaGarantia() !=null? proyecto.getFechaGarantia():proyecto.getFechaFin();
        // obtener ejecuciones de proyecto
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getExecutionProject(new java.sql.Date(fechaArranque.getTime()), new java.sql.Date(fechaGarantia.getTime()),idProyecto);

        double costeTotal = ejecuciones.stream()
                .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 9))
                .mapToDouble(RtEjecuciones::getValor)
                .sum();
        double valorOferta = estadosRentabilidad.getValorOferta().doubleValue();

        //Esta rentabilidad es recalculada en el front
        double rentabilidadActualFinal = 100 * (valorOferta - costeTotal) / valorOferta;

        compruebaRentabilidadActualEstaDentroDeRango(estadosRentabilidad, costeTotal, valorOferta, rentabilidadActualFinal);

        return rtEstadosRentabilidadRepository.save(estadosRentabilidad);
    }

    /**
     * Este método comprueba que la rentabilidad no supere cierto límite para cuadrar con el tipo de BBDD (Big Decimal)
     * @param estadosRentabilidad
     * @param costeTotal
     * @param valorOferta
     * @param rentabilidadActualFinal
     */
    private static void compruebaRentabilidadActualEstaDentroDeRango(RtEstadosRentabilidad estadosRentabilidad, double costeTotal, double valorOferta, double rentabilidadActualFinal) {
        if(rentabilidadActualFinal < -999.9 || rentabilidadActualFinal > 999.9){
            if(rentabilidadActualFinal < 0){
                estadosRentabilidad.setRentabilidadActualFinal(BigDecimal.valueOf(-999.99));
            }else{
                estadosRentabilidad.setRentabilidadActualFinal(BigDecimal.valueOf(999.99));
            }
        }else{
            estadosRentabilidad.setRentabilidadActualFinal(BigDecimal.valueOf(100 * (valorOferta - costeTotal) / valorOferta));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public RtEstadosRentabilidad calcularRentabilidadFechaFin(Integer idProyecto) {
        // obtener los estados de rentabilidad
        RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);

        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);

        Date fechaArranque = proyecto.getFechaArranqueProyecto() != null? proyecto.getFechaArranqueProyecto():proyecto.getFechaInicio();
        Date fechaFin = proyecto.getFechaFin();
        // obtener ejecuciones de proyecto
        Calendar fechaInicioCalendar = Calendar.getInstance();
        fechaInicioCalendar.setTime(fechaArranque);
        fechaInicioCalendar.set(Calendar.DAY_OF_MONTH, 1);
        Date fechaInicioQuery = fechaInicioCalendar.getTime();

        Calendar fechaFinCalendar = Calendar.getInstance();
        fechaFinCalendar.setTime(fechaFin);
        fechaFinCalendar.set(Calendar.DAY_OF_MONTH, 1);
        Date fechaFinQuery = fechaFinCalendar.getTime();

        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getExecutionProject(new java.sql.Date(fechaInicioQuery.getTime()), new java.sql.Date(fechaFinQuery.getTime()),idProyecto);

        double sumRentabilidad = ejecuciones.stream()
                .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(),11))
                .mapToDouble(RtEjecuciones::getValor)
                .sum();

        double meses= ejecuciones.stream()
                .filter(x->Objects.equals(x.getIdTipoCalculoRentabilidad(),11))
                .filter(x->x.getValor()!=0)
                .count();



        double rentabilidadFechaFinal = sumRentabilidad/meses;

        compruebaRentabilidadFechaFinEstaDentroDeRango(estadosRentabilidad, sumRentabilidad, meses, rentabilidadFechaFinal);

        return rtEstadosRentabilidadRepository.save(estadosRentabilidad);
    }

    private static void compruebaRentabilidadFechaFinEstaDentroDeRango(RtEstadosRentabilidad estadosRentabilidad, double sumRentabilidad, double meses, double rentabilidadFechaFinal) {
        if(rentabilidadFechaFinal < -999.9 || rentabilidadFechaFinal > 999.9){
            if(rentabilidadFechaFinal < 0){
                estadosRentabilidad.setRentabilidadFechaFin(BigDecimal.valueOf(-999.99));
            }else{
                estadosRentabilidad.setRentabilidadFechaFin(BigDecimal.valueOf(999.99));
            }
        }else{
            if(Double.isNaN(rentabilidadFechaFinal)){
                rentabilidadFechaFinal = 0;
            }
            estadosRentabilidad.setRentabilidadFechaFin(BigDecimal.valueOf(rentabilidadFechaFinal));
            //estadosRentabilidad.setRentabilidadFechaFin(BigDecimal.valueOf(sumRentabilidad/meses));
        }
    }

    public boolean planningVacia(Integer idProyecto){
        boolean pVacia = false;
        //List<RtPlanning> listaPlanning = planningRepository.getEjecucionesByIdProyecto(idProyecto);
        List<RtEjecuciones> listaEjecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
        if(listaEjecuciones.isEmpty()){
            pVacia = true;
        }
        return pVacia;
    }


}
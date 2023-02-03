package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.CostePuestosDTO;
import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.dto.rentabilidad.MesEjecucionDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.IAuthenticationFacade;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.EstadosProyectoEnum;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import es.futurespace.intranet.utils.enums.RentabilidadEnum;
import es.futurespace.intranet.utils.rentabilidad.RentabilidadUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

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


@Service
public class EjecucionesServiceImpl implements EjecucionesService {

    private static final String IA_CRON = "CRON VOLCADO DE DATOS IAS";

    private static final Logger log = LoggerFactory.getLogger(EjecucionesServiceImpl.class);

    private final IAuthenticationFacade principal;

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
                                  PuestosRepository puestosRepository,
                                  IAuthenticationFacade principal) {
        this.ejecucionesRepository = ejecucionesRepository;
        this.proyectoRepository = proyectoRepository;
        this.estadosRentabilidadRepository = estadosRentabilidadRepository;
        this.iaImputacionesHorasRepository = iaImputacionesHorasRepository;
        this.empleadosRepository = empleadosRepository;
        this.puestosRepository = puestosRepository;
        this.principal = principal;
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
        // comprobar si el proyecto existe
        if (!proyectoRepository.existsById(idProyecto)) {
            // TODO: Revisar si el error es el correcto o es necesario crear uno adicional
            throw new IntranetException(ErroresEnum.INVALID_ID_PROJECT);
        }
        // generar un DTO para transferir los datos al frontal
        EjecucionesProyectoDTO ejecucionesProyectoDTO = new EjecucionesProyectoDTO();
        ejecucionesProyectoDTO.setIdProyecto(idProyecto);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");
        Map<Integer, Map<String, Double>> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto)
                .stream()
                .collect(
                        Collectors.groupingBy(RtEjecuciones::getIdTipoCalculoRentabilidad,
                                Collectors.groupingBy(e -> dateFormat.format(e.getMes()),
                                        Collectors.summingDouble(RtEjecuciones::getValor))));

        // asignamos los valores para cada uno de los meses a cada una de las posiciones
        ejecucionesProyectoDTO.setHorasAnalistaDatos(ejecuciones.get(RentabilidadEnum.HORAS_ANALISTA_DATOS.getIdTipoCal()));
        ejecucionesProyectoDTO.setHorasAnalistaDatosJunior(ejecuciones.get(RentabilidadEnum.HORAS_ANALISTA_JR_DATOS.getIdTipoCal()));
        ejecucionesProyectoDTO.setHorasAnalistaInteligencia(ejecuciones.get(RentabilidadEnum.HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal()));
        ejecucionesProyectoDTO.setHorasAnalistaJuniorInteligencia(ejecuciones.get(RentabilidadEnum.HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal()));
        ejecucionesProyectoDTO.setHorasBecario(ejecuciones.get(RentabilidadEnum.HORAS_BECARIO.getIdTipoCal()));
        ejecucionesProyectoDTO.setHorasDesigner(ejecuciones.get(RentabilidadEnum.HORAS_DESIGNER.getIdTipoCal()));
        ejecucionesProyectoDTO.setHorasDeveloper(ejecuciones.get(RentabilidadEnum.HORAS_DEVELOPER.getIdTipoCal()));
        ejecucionesProyectoDTO.setHorasPl(ejecuciones.get(RentabilidadEnum.HORAS_PL.getIdTipoCal()));
        ejecucionesProyectoDTO.setHorasOtros(ejecuciones.get(RentabilidadEnum.HORAS_OTROS.getIdTipoCal()));
        ejecucionesProyectoDTO.setOtrosCostes(ejecuciones.get(RentabilidadEnum.OTROS_COSTES.getIdTipoCal()));
        ejecucionesProyectoDTO.setGradoAvance(ejecuciones.get(RentabilidadEnum.GRADO_AVANCE.getIdTipoCal()));
        ejecucionesProyectoDTO.setCosteTotal(ejecuciones.get(RentabilidadEnum.COSTES_TOTAL.getIdTipoCal()));

        return ejecucionesProyectoDTO;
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
    public void revisarGuardarEjecuciones(EjecucionesProyectoDTO ejecucionesProyectoDTO) throws IntranetException {
        // TODO: Revisar si el error es el correcto o es necesario crear uno adicional
        PrProyectos proyecto = proyectoRepository.findById(ejecucionesProyectoDTO.getIdProyecto())
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        // si el proyecto no está en estado ACUERDO o PEDIDO, no se pueden modificar las ejecuciones
        if (EstadosProyectoEnum.ESTADOS_CON_RENTABILIDAD.stream().noneMatch(e -> Objects.equals(e.getIdEstadoProyecto(), proyecto.getIdEstadoProyecto()))) {
            throw new IntranetException(ErroresEnum.STATE_OF_PROJECT_NOT_ALLOW_EXECUTION_MODIFICATION);
        }
        // el sumatorio del porcentaje del grado de avance de todos los meses debe sumar 100%
        if (ejecucionesProyectoDTO.getGradoAvance().values().stream().mapToDouble(Double::doubleValue).sum() != 100) {
            throw new IntranetException(ErroresEnum.TOTAL_PERCENTAGE_OF_PROGRESS_NOT_100);
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");
        Map<Integer, Map<String, List<RtEjecuciones>>> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(ejecucionesProyectoDTO.getIdProyecto())
                .stream()
                .collect(
                        Collectors.groupingBy(RtEjecuciones::getIdTipoCalculoRentabilidad,
                                Collectors.groupingBy(e -> dateFormat.format(e.getMes()), Collectors.toList())));

        List<RtEjecuciones> ejecucionesAGuardar = new ArrayList<>();
        // TODO: Se debe buscar otra forma de modificar y guardar las ejecuciones que no implique mapas dentro de mapas
        // por cada fila editable que existe en el documento, obtener solo aquellas ejecuciones nuevas o modificadas
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.GRADO_AVANCE, ejecucionesProyectoDTO.getGradoAvance(), ejecuciones.getOrDefault(RentabilidadEnum.GRADO_AVANCE.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.HORAS_ANALISTA_DATOS, ejecucionesProyectoDTO.getHorasAnalistaDatos(), ejecuciones.getOrDefault(RentabilidadEnum.HORAS_ANALISTA_DATOS.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.HORAS_ANALISTA_JR_DATOS, ejecucionesProyectoDTO.getHorasAnalistaDatosJunior(), ejecuciones.getOrDefault(RentabilidadEnum.HORAS_ANALISTA_JR_DATOS.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.HORAS_ANALISTA_INTELIGENCIA, ejecucionesProyectoDTO.getHorasAnalistaInteligencia(), ejecuciones.getOrDefault(RentabilidadEnum.HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.HORAS_ANALISTA_JR_INTELIGENCIA, ejecucionesProyectoDTO.getHorasAnalistaJuniorInteligencia(), ejecuciones.getOrDefault(RentabilidadEnum.HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.HORAS_BECARIO, ejecucionesProyectoDTO.getHorasBecario(), ejecuciones.getOrDefault(RentabilidadEnum.HORAS_BECARIO.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.HORAS_DEVELOPER, ejecucionesProyectoDTO.getHorasDeveloper(), ejecuciones.getOrDefault(RentabilidadEnum.HORAS_DEVELOPER.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.HORAS_DESIGNER, ejecucionesProyectoDTO.getHorasDesigner(), ejecuciones.getOrDefault(RentabilidadEnum.HORAS_DESIGNER.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.HORAS_OTROS, ejecucionesProyectoDTO.getHorasOtros(), ejecuciones.getOrDefault(RentabilidadEnum.HORAS_OTROS.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.HORAS_PL, ejecucionesProyectoDTO.getHorasPl(), ejecuciones.getOrDefault(RentabilidadEnum.HORAS_PL.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(obtenerSoloEjecucionesModificadas(ejecucionesProyectoDTO.getIdProyecto(), RentabilidadEnum.OTROS_COSTES, ejecucionesProyectoDTO.getOtrosCostes(), ejecuciones.getOrDefault(RentabilidadEnum.OTROS_COSTES.getIdTipoCal(), Collections.emptyMap())));
        ejecucionesAGuardar.addAll(actualizarDistribucionIngresos(ejecucionesProyectoDTO.getIdProyecto()));

        ejecucionesRepository.saveAll(ejecucionesAGuardar);

        this.updateCostesTotales(ejecucionesProyectoDTO.getIdProyecto());
    }

    private List<RtEjecuciones> obtenerSoloEjecucionesModificadas(Integer idProyecto, RentabilidadEnum rentabilidadEnum, Map<String, Double> modificadas, Map<String, List<RtEjecuciones>> guardadas) throws IntranetException {
        final Integer idCiaUsuarioAlta = principal.getLoggedIdCia();
        List<RtEjecuciones> ejecucionesAGuardar = new ArrayList<>();
        // comprobamos si no existe ninguna ejecución y la creamos
        // TODO: Implementar un DTO mapper
        modificadas.entrySet()
                .stream()
                .filter(e -> !guardadas.containsKey(e.getKey()))
                .map(e -> {
                    RtEjecuciones created = new RtEjecuciones();
                    created.setIdTipoCalculoRentabilidad(rentabilidadEnum.getIdTipoCal());
                    created.setIdProyecto(idProyecto);
                    created.setMes(Date.valueOf(LocalDate.parse(e.getKey() + "-01")));
                    created.setValor(e.getValue());
                    created.setIdCiaUsuarioAlta(idCiaUsuarioAlta);
                    return created;
                })
                .forEach(ejecucionesAGuardar::add);
        // o comprobamos si existe la ejecución y su valor es distinto para actualizarlo
        modificadas.entrySet()
                .stream()
                .filter(e -> guardadas.containsKey(e.getKey()))
                .filter(e -> !Objects.equals(e.getValue(), guardadas.get(e.getKey()).get(0).getValor()))
                .map(e -> {
                    RtEjecuciones guardado = guardadas.get(e.getKey()).get(0);
                    guardado.setValor(e.getValue());
                    return guardado;
                })
                .forEach(ejecucionesAGuardar::add);

        return ejecucionesAGuardar;
    }

    /**
     * Método para consultar el coste por hora de cada puesto
     */
    @Override
    public CostePuestosDTO getCostePuestos() {
        // obtener los puestos -> coste hora en un mapa
        Map<Integer, Double> puestoCoste = puestosRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(CtPuestos::getIdPuesto, Collectors.summingDouble(CtPuestos::getCosteHora)));
        // asignar los valores correspondientes al DTO
        CostePuestosDTO costePuestosDTO = new CostePuestosDTO();
        costePuestosDTO.setHorasPl(puestoCoste.get(PuestosEnum.PROJECT_LEADER.getIdPuesto()));
        costePuestosDTO.setHorasDesigner(puestoCoste.get(PuestosEnum.DESIGNER.getIdPuesto()));
        costePuestosDTO.setHorasDeveloper(puestoCoste.get(PuestosEnum.DEVELOPER.getIdPuesto()));
        costePuestosDTO.setHorasBecario(puestoCoste.get(PuestosEnum.BECARIO.getIdPuesto()));
        costePuestosDTO.setHorasAnalistaInteligencia(puestoCoste.get(PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto()));
        costePuestosDTO.setHorasAnalistaJuniorInteligencia(puestoCoste.get(PuestosEnum.ANALISTA_JUNIOR_INTELIGENCIA.getIdPuesto()));
        costePuestosDTO.setHorasAnalistaDatos(puestoCoste.get(PuestosEnum.ANALISTA_DATOS.getIdPuesto()));
        costePuestosDTO.setHorasAnalistaDatosJunior(puestoCoste.get(PuestosEnum.ANALISTA_JUNIOR_DATOS.getIdPuesto()));

        return costePuestosDTO;
    }

    /**
     * Método que devuelve los costes medios por puesto en función de la fecha inicio del proyecto que lo solicita
     * y la fecha de modificación de los costes, de tal manera que aunque varíe el coste de los puestos, se tenga en cuenta
     * el coste establecido en cada periodo.
     *
     * @param idProyecto id del proyecto que solicita información
     * @return lista de costes medios por puesto
     * @throws IntranetException
     */
    public List<BigDecimal> getCostePuestosMedio(Integer idProyecto) throws IntranetException {
        // TODO: Revisar si el error es el correcto o es necesario crear uno adicional
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));

        Date fInicioProyecto = proyecto.getFechaInicio();
        BigDecimal specialist;
        BigDecimal specialistMaster;
        BigDecimal specialistHistorico;
        specialistMaster = puestosRepository.costeHoraByCategoria(PuestosEnum.SPECIALIST.getIdPuesto());
        specialistHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PuestosEnum.SPECIALIST.getIdPuesto());
        if (specialistHistorico != null) {
            specialist = specialistHistorico;
        } else {
            specialist = specialistMaster;
        }

        BigDecimal pl;
        BigDecimal plMaster;
        BigDecimal plHistorico;
        plMaster = puestosRepository.costeHoraByCategoria(PuestosEnum.PROJECT_LEADER.getIdPuesto());
        plHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PuestosEnum.PROJECT_LEADER.getIdPuesto());
        if (plHistorico != null) {
            pl = plHistorico;
        } else {
            pl = plMaster;
        }

        BigDecimal designer;
        BigDecimal designerMaster;
        BigDecimal designerHistorico;
        designerMaster = puestosRepository.costeHoraByCategoria(PuestosEnum.DESIGNER.getIdPuesto());
        designerHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PuestosEnum.DESIGNER.getIdPuesto());
        if (designerHistorico != null) {
            designer = designerHistorico;
        } else {
            designer = designerMaster;
        }

        BigDecimal developer;
        BigDecimal developerMaster;
        BigDecimal developerHistorico;
        developerMaster = puestosRepository.costeHoraByCategoria(PuestosEnum.DEVELOPER.getIdPuesto());
        developerHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PuestosEnum.DEVELOPER.getIdPuesto());
        if (developerHistorico != null) {
            developer = developerHistorico;
        } else {
            developer = developerMaster;
        }

        BigDecimal becario;
        BigDecimal becarioMaster;
        BigDecimal becarioHistorico;
        becarioMaster = puestosRepository.costeHoraByCategoria(PuestosEnum.BECARIO.getIdPuesto());
        becarioHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PuestosEnum.BECARIO.getIdPuesto());
        if (becarioHistorico != null) {
            becario = becarioHistorico;
        } else {
            becario = becarioMaster;
        }

        BigDecimal analistaInteligencia;
        BigDecimal analistaInteligenciaMaster;
        BigDecimal analistaInteligenciaHistorico;
        analistaInteligenciaMaster = puestosRepository.costeHoraByCategoria(PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto());
        analistaInteligenciaHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto());
        if (analistaInteligenciaHistorico != null) {
            analistaInteligencia = analistaInteligenciaHistorico;
        } else {
            analistaInteligencia = analistaInteligenciaMaster;
        }

        BigDecimal analistaJuniorInteligencia;
        BigDecimal analistaJuniorInteligenciaMaster;
        BigDecimal analistaJuniorInteligenciaHistorico;
        analistaJuniorInteligenciaMaster = puestosRepository.costeHoraByCategoria(PuestosEnum.ANALISTA_JUNIOR_INTELIGENCIA.getIdPuesto());
        analistaJuniorInteligenciaHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PuestosEnum.ANALISTA_JUNIOR_INTELIGENCIA.getIdPuesto());
        if (analistaJuniorInteligenciaHistorico != null) {
            analistaJuniorInteligencia = analistaJuniorInteligenciaHistorico;
        } else {
            analistaJuniorInteligencia = analistaJuniorInteligenciaMaster;
        }

        BigDecimal analistaDatos;
        BigDecimal analistaDatosMaster;
        BigDecimal analistaDatosHistorico;
        analistaDatosMaster = puestosRepository.costeHoraByCategoria(PuestosEnum.ANALISTA_DATOS.getIdPuesto());
        analistaDatosHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PuestosEnum.ANALISTA_DATOS.getIdPuesto());
        if (analistaJuniorInteligenciaHistorico != null) {
            analistaDatos = analistaDatosHistorico;
        } else {
            analistaDatos = analistaDatosMaster;
        }

        BigDecimal analistaJuniorDatos;
        BigDecimal analistaJuniorDatosMaster;
        BigDecimal analistaJuniorDatosHistorico;
        analistaJuniorDatosMaster = puestosRepository.costeHoraByCategoria(PuestosEnum.ANALISTA_JUNIOR_DATOS.getIdPuesto());
        analistaJuniorDatosHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, PuestosEnum.ANALISTA_JUNIOR_DATOS.getIdPuesto());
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
     * Método para actualizar la distribución de ingresos de un proyecto en cada mes. Se saca de base de datos el
     * grado de avance y el valor de oferta y se actualizan los registros
     *
     * @param idProyecto el id del proyecto en cuestión
     */
    @Override
    public List<RtEjecuciones> actualizarDistribucionIngresos(Integer idProyecto) throws IntranetException {
        // TODO: Modificar error para que sea de proyecto no encontrado
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        // formatear último mes y primer mes
        LocalDate mesFin = proyecto.getFechaGarantia() != null ? proyecto.getFechaGarantia().toLocalDate().withDayOfMonth(1) : proyecto.getFechaFin().toLocalDate().withDayOfMonth(1);
        LocalDate mesActualRevision = proyecto.getFechaInicio().toLocalDate().withDayOfMonth(1);
        // obtener las ejecuciones correspondientes a grado de avance y distribución de ingresos
        Map<Integer, List<RtEjecuciones>> ejecuciones = ejecucionesRepository.getDatosEjecucionByIdProyectoAndTipos(idProyecto,
                        RentabilidadEnum.GRADO_AVANCE.getIdTipoCal(), RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal())
                .stream()
                .collect(Collectors.groupingBy(RtEjecuciones::getIdTipoCalculoRentabilidad, Collectors.toList()));
        // separar en dos listas
        List<RtEjecuciones> gradoAvanceList = ejecuciones.get(RentabilidadEnum.GRADO_AVANCE.getIdTipoCal());
        List<RtEjecuciones> distribucionIngresosList = ejecuciones.get(RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal());
        List<RtEjecuciones> ejecucionesAGuardar = new ArrayList<>();
        // obtener el valor de la oferta
        double valorOferta = estadosRentabilidadRepository.getValorOferta(idProyecto);
        // mientras el mes actual no sea el último mes
        while (!mesActualRevision.isAfter(mesFin)) {
            Date mesActual = Date.valueOf(mesActualRevision);
            // obtenemos el grado de avance y la distribución de ingresos para el mes actual
            Optional<RtEjecuciones> gradoAvanceOptional = gradoAvanceList
                    .stream()
                    .filter(e -> e.getMes().equals(mesActual))
                    .findAny();
            Optional<RtEjecuciones> distribucionIngresosOptional = distribucionIngresosList
                    .stream()
                    .filter(e -> e.getMes().equals(mesActual))
                    .findAny();

            if (gradoAvanceOptional.isPresent() && !distribucionIngresosOptional.isPresent()) {
                // si hay grado de avance pero no distribución de ingresos antigua, se guarda una nueva
                RtEjecuciones distribucion = new RtEjecuciones();
                distribucion.setIdProyecto(idProyecto);
                distribucion.setIdTipoCalculoRentabilidad(RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal());
                distribucion.setMes(gradoAvanceOptional.get().getMes());
                distribucion.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
                distribucion.setValor(valorOferta * (gradoAvanceOptional.get().getValor() / 100));
                ejecucionesAGuardar.add(distribucion);

            } else if (gradoAvanceOptional.isPresent() && distribucionIngresosOptional.get().getValor() == (valorOferta * (gradoAvanceOptional.get().getValor() / 100))) {
                // si el grado de avance existe para el mes y ya hay distribución, se actualiza la distribución
                RtEjecuciones distribucion = distribucionIngresosOptional.get();
                distribucion.setIdCiaUsuarioModi(principal.getLoggedIdCia());
                ejecucionesAGuardar.add(distribucion);
            } else if (!gradoAvanceOptional.isPresent() && distribucionIngresosOptional.isPresent()) {
                // si ya no hay grado de avance pero si distribución de ingresos, se elimina la antigua distribución
                ejecucionesRepository.deleteById(distribucionIngresosOptional.get().getIdEjecucion());
            }
            mesActualRevision = mesActualRevision.plusMonths(1);
        }

        return ejecucionesAGuardar;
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
                log.error(LogConstants.LOG_START_DATE_NULL, userLoggedIn, idProyecto);
                throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
            }

            //El mes fin el la fecha de garantia si hay y si no es la fecha fin
            LocalDate mesFin;
            LocalDate mesActualRevision = proyecto.getFechaInicio().toLocalDate().withDayOfMonth(1);

            if (proyecto.getFechaGarantia() != null) {
                mesFin = proyecto.getFechaGarantia().toLocalDate().withDayOfMonth(1);
            } else if (proyecto.getFechaFin() != null) {
                mesFin = proyecto.getFechaFin().toLocalDate().withDayOfMonth(1);
            } else {
                log.error(LogConstants.LOG_END_DATE_NULL, userLoggedIn, idProyecto);
                throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
            }

            List<Integer> tiposRentabilidadConsulta = new ArrayList<>();

            tiposRentabilidadConsulta.add(RentabilidadEnum.HORAS_ANALISTA_DATOS.getIdTipoCal());
            tiposRentabilidadConsulta.add(RentabilidadEnum.HORAS_ANALISTA_JR_DATOS.getIdTipoCal());
            tiposRentabilidadConsulta.add(RentabilidadEnum.HORAS_DEVELOPER.getIdTipoCal());
            tiposRentabilidadConsulta.add(RentabilidadEnum.HORAS_DESIGNER.getIdTipoCal());
            tiposRentabilidadConsulta.add(RentabilidadEnum.HORAS_BECARIO.getIdTipoCal());
            tiposRentabilidadConsulta.add(RentabilidadEnum.HORAS_PL.getIdTipoCal());
            tiposRentabilidadConsulta.add(RentabilidadEnum.HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());
            tiposRentabilidadConsulta.add(RentabilidadEnum.HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());
            tiposRentabilidadConsulta.add(RentabilidadEnum.HORAS_OTROS.getIdTipoCal());
            tiposRentabilidadConsulta.add(RentabilidadEnum.OTROS_COSTES.getIdTipoCal());

            List<RtEjecuciones> ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndInIdTipoRentabilidadList(
                    idProyecto, tiposRentabilidadConsulta);

            while (!mesActualRevision.isAfter(mesFin)) {
                //Variable para poder utilizar una expresión lambda sin que de error
                LocalDate lambdaMesActualRevision = mesActualRevision;
                List<RtEjecuciones> ejecucionesMesList = ejecucionesList.stream().filter(
                        rtE -> rtE.getMes().equals(Date.valueOf(lambdaMesActualRevision))).collect(Collectors.toList());

                RtEjecuciones costes2Update = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidadAndMes(
                        idProyecto, RentabilidadEnum.COSTES_TOTAL.getIdTipoCal(), Date.valueOf(mesActualRevision));
                double nuevosCostesCalculados = this.calcularCostes(ejecucionesMesList);

                if (nuevosCostesCalculados == 0 && costes2Update != null) {
                    //Si los costes del mes actual son 0 pero hay un registro antiguo, se elimina
                    ejecucionesRepository.deleteById(costes2Update.getIdEjecucion());
                    log.info(LogConstants.LOG_DELETED_COST,
                            userLoggedIn, idProyecto, costes2Update.getMes(), costes2Update.getValor());

                } else if (costes2Update != null && (costes2Update.getValor() != nuevosCostesCalculados)) {
                    //Si el registro ya existe en base de datos y el valor es diferente, se actualiza
                    ejecucionesRepository.updateValorRtEjecucion(costes2Update.getIdEjecucion(),
                            nuevosCostesCalculados, userLoggedIdCia);
                    log.info(LogConstants.LOG_UPDATED_COST,
                            userLoggedIn, idProyecto, costes2Update.getMes(), nuevosCostesCalculados);
                } else if (costes2Update == null && nuevosCostesCalculados > 0) {
                    //Si el registro no existe en base de datos y los costes son mayor que 0 se crea uno nuevo
                    RtEjecuciones costesMes = new RtEjecuciones();
                    costesMes.setMes(Date.valueOf(mesActualRevision));
                    costesMes.setIdProyecto(idProyecto);
                    costesMes.setIdTipoCalculoRentabilidad(RentabilidadEnum.COSTES_TOTAL.getIdTipoCal());
                    costesMes.setValor(nuevosCostesCalculados);
                    costesMes.setIdCiaUsuarioAlta(userLoggedIdCia);
                    ejecucionesRepository.save(costesMes);
                    log.info(LogConstants.LOG_NEW_COST,
                            userLoggedIn, idProyecto, costesMes.getMes(), nuevosCostesCalculados);
                }
                mesActualRevision = mesActualRevision.plusMonths(1);
            }
        } catch (IntranetException e) {
            throw e;
        } catch (IncorrectResultSizeDataAccessException e) {
            log.error(LogConstants.LOG_DUPLICATED_COST,
                    userLoggedIn, idProyecto);
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
        Map<Integer, Double> puestoCoste = puestosRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(CtPuestos::getIdPuesto, Collectors.summingDouble(CtPuestos::getCosteHora)));
        double costes = 0;

        for (RtEjecuciones ejecucion : ejecucionesList) {
            if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.HORAS_DEVELOPER.getIdTipoCal())) {
                costes += ejecucion.getValor() * puestoCoste.get(
                        PuestosEnum.DEVELOPER.getIdPuesto());
            } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.HORAS_BECARIO.getIdTipoCal())) {
                costes += ejecucion.getValor() * puestoCoste.get(
                        PuestosEnum.BECARIO.getIdPuesto());
            } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.HORAS_DESIGNER.getIdTipoCal())) {
                costes += ejecucion.getValor() * puestoCoste.get(
                        PuestosEnum.DESIGNER.getIdPuesto());
            } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.HORAS_PL.getIdTipoCal())) {
                costes += ejecucion.getValor() * puestoCoste.get(
                        PuestosEnum.PROJECT_LEADER.getIdPuesto());
            } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.OTROS_COSTES.getIdTipoCal())) {
                costes += ejecucion.getValor();
            } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal())) {
                costes += ejecucion.getValor() * puestoCoste.get(
                        PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto());
            } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal())) {
                costes += ejecucion.getValor() * puestoCoste.get(
                        PuestosEnum.ANALISTA_JUNIOR_INTELIGENCIA.getIdPuesto());
            } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.HORAS_OTROS.getIdTipoCal())) {
                costes += ejecucion.getValor() * puestoCoste.get(
                        PuestosEnum.SPECIALIST.getIdPuesto());
            } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.HORAS_ANALISTA_JR_DATOS.getIdTipoCal())) {
                costes += ejecucion.getValor() * puestoCoste.get(
                        PuestosEnum.ANALISTA_JUNIOR_DATOS.getIdPuesto());
            } else if (ejecucion.getIdTipoCalculoRentabilidad().equals(RentabilidadEnum.HORAS_ANALISTA_DATOS.getIdTipoCal())) {
                costes += ejecucion.getValor() * puestoCoste.get(
                        PuestosEnum.ANALISTA_DATOS.getIdPuesto());
            }

        }
        return costes;
    }

    ////////////////////////////////////////////////Revisión de permisos//////////////////////////////////////////////

    public Calendar primerViernesMes() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_PRIMER_VIERNES, userLoggedIn);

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
        SimpleDateFormat formato = new SimpleDateFormat(Constants.MONTH_FORMAT_MMMMYYYY);
        return formato.format(fecha);
    }

    private String formatFullDate(Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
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
    private void recalcularEstadosRentabilidad(List<Integer> idProyectos) throws IntranetException {


        String userLogged = SecurityUtils.getCurrentUserLogin();

        for (Integer idProyecto2Update : idProyectos) {

            List<RtEjecuciones> ejecucionesList;
            double sumatorioAuxHorasPuesto = 0.0;
            double costeTotalProyecto = 0.0;
            double costePuesto;
            double distribucionIngresos = 0.0;
            double rentabilidadActualFinal;

            try {
                log.info(LogConstants.LOG_CALCULAR_RENTABILIDAD,
                        userLogged, idProyecto2Update);
                // Revisar horas otros y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.HORAS_OTROS.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PuestosEnum.SPECIALIST.getIdPuesto()).getCosteHora();

                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info(LogConstants.LOG_COSTES_HORAS, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas PL y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.HORAS_PL.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PuestosEnum.PROJECT_LEADER.getIdPuesto()).getCosteHora();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info(LogConstants.LOG_COSTES_HORAS_PL, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Designer y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.HORAS_DESIGNER.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PuestosEnum.DESIGNER.getIdPuesto()).getCosteHora();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info(LogConstants.LOG_COSTES_HORAS_DESIGNER, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Developer y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.HORAS_DEVELOPER.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PuestosEnum.DEVELOPER.getIdPuesto()).getCosteHora();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info(LogConstants.LOG_COSTES_HORAS_DEVELOPER, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Becario y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.HORAS_BECARIO.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PuestosEnum.BECARIO.getIdPuesto()).getCosteHora();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info(LogConstants.LOG_COSTES_HORAS_BECARIOS, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Analista de inteligencia y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto()).getCosteHora();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info(LogConstants.LOG_COSTES_HORAS_ANALISTAS, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Analista junior de inteligencia y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PuestosEnum.ANALISTA_JUNIOR_INTELIGENCIA.getIdPuesto()).getCosteHora();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info(LogConstants.LOG_COSTES_HORAS_ANALISTAS_JUNIOR, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Analista de datos y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.HORAS_ANALISTA_DATOS.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PuestosEnum.ANALISTA_DATOS.getIdPuesto()).getCosteHora();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info(LogConstants.LOG_COSTES_HORAS_ANALISTAS_DATOS, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar horas Analista junior de datos y calcular el coste
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.HORAS_ANALISTA_JR_DATOS.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costePuesto = puestosRepository.getOne(PuestosEnum.ANALISTA_JUNIOR_DATOS.getIdPuesto()).getCosteHora();
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto * costePuesto;
                log.info(LogConstants.LOG_COSTES_HORAS_ANALISTAS_DATOS_JUNIOR, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto * costePuesto);
                sumatorioAuxHorasPuesto = 0.0;

                // Revisar costes otros
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.OTROS_COSTES.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    sumatorioAuxHorasPuesto = sumatorioAuxHorasPuesto + ejecucion.getValor();
                }
                costeTotalProyecto = costeTotalProyecto + sumatorioAuxHorasPuesto;
                log.info(LogConstants.LOG_COSTES_HORAS, userLogged, idProyecto2Update,
                        sumatorioAuxHorasPuesto);

                // Distribución de ingresos
                ejecucionesList = ejecucionesRepository.getDatosEjecucionByIdProyectoAndIdTipoCal(idProyecto2Update, RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal());

                for (RtEjecuciones ejecucion : ejecucionesList) {
                    distribucionIngresos = distribucionIngresos + ejecucion.getValor();
                }
                log.info(LogConstants.LOG_DISTRIBUCION_INGRESOS, userLogged, idProyecto2Update,
                        distribucionIngresos);
                if (distribucionIngresos == 0.0) {
                    log.info(LogConstants.LOG_DISTRIBUCION_INGRESOS_CERO, userLogged, idProyecto2Update);
                    continue;
                }
                rentabilidadActualFinal = ((distribucionIngresos - costeTotalProyecto) / distribucionIngresos) * 100;

                log.info(LogConstants.LOG_RENTABILIDAD_PROYECTO, userLogged, idProyecto2Update,
                        rentabilidadActualFinal);

                if (rentabilidadActualFinal < -900.0 || rentabilidadActualFinal > 900.0) {
                    log.info(LogConstants.LOG_RENTABILIDAD_NO_GUARDAR, userLogged,
                            rentabilidadActualFinal, idProyecto2Update);
                    continue;
                }

                ejecucionesRepository.updateEstadosRentabilidadRentActualFinal(idProyecto2Update,
                        BigDecimal.valueOf(rentabilidadActualFinal), SecurityUtils.getCurrentUserUidCia());

                log.info(LogConstants.LOG_RENTABILIDAD_CORRECTA,
                        userLogged, idProyecto2Update);

            } catch (Exception e) {
                log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
                throw e;
            }
        }
    }

    /////////////////////////////////// DISTRIBUCIÓN MENSUAL DE INGRESOS //////////////////////////

    @Transactional(rollbackFor = Exception.class)
    public void integrarIAsRentabilidadCron() {
        log.info(LogConstants.LOG_VOLCADO);
        try {
            LocalDate inicioMesAnterior = LocalDate.now().minusMonths(1).withDayOfMonth(1);
            LocalDate inicioMesActual = LocalDate.now().withDayOfMonth(1);
            LocalDateTime fechaFinIAs = LocalDateTime.now().minusWeeks(1);

            List<Integer> idsPadres = proyectoRepository.getIdsPadres();
            idsPadres.removeIf(Objects::isNull);

            //Si es primer viernes del mes actual, borramos las horas volcadas en rentabilidad
            LocalDate primerViernesMes = LocalDate.now().with(TemporalAdjusters.firstInMonth(DayOfWeek.FRIDAY));
            if (LocalDate.now().equals(primerViernesMes)) {
                log.info(LogConstants.LOG_REINICIAR_CAMPOS);
                List<Integer> idsProyectos = ejecucionesRepository.findIds();
                for (int idProject : idsProyectos) {
                    this.resetGradoAvance(idProject, Date.valueOf(inicioMesActual));
                    log.info(LogConstants.LOG_HORAS_TABLA,
                            idProject, inicioMesActual.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es")));
                }
            }

            this.integrarIAsRentabilidad(Date.valueOf(inicioMesAnterior).toString(), Date.valueOf(fechaFinIAs.toLocalDate()).toString(), null);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_VOLCADO, e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void integrarIAsRentabilidad(@RequestParam String fechaInicioRango,
                                        @RequestParam String fechaFinRango,
                                        @RequestParam(required = false) List<Integer> idsProyecto) throws ParseException, IntranetException {

        //ID del usuario de alta o modificadión: 0
        int idCiaSistema = 0;
        log.info(LogConstants.LOG_INICIO_CRON, IA_CRON);
        log.info(LogConstants.LOG_INICIO_RANGO, IA_CRON, fechaInicioRango, fechaFinRango);
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        List<Integer> idProyectosActualizados = new ArrayList<>();

        try {
            // Fecha a partir de la cual entra en Producción Rentabilidad
            String fRent = "2020-08-05";
            Date fInicioRent;
            fInicioRent = new Date((formato.parse(fRent)).getTime());

            List<RtEjecuciones> ejecuciones;

            //Si hubiese datos de horas habría que eliminarlos para actualizarlos a las IAs
            java.sql.Date fActual = new java.sql.Date(Calendar.getInstance().getTime().getTime());
            Date inicioRango = new Date((formato.parse(fechaInicioRango)).getTime());
            Date finRango = new Date((formato.parse(fechaFinRango)).getTime());
            List<Integer> idsProyectoInt = new ArrayList<>();

            //Se obtienen los datos de ejecución para calcular la rentabilidad
            if (idsProyecto != null) {
                for (Integer idP : idsProyecto) {
                    idsProyectoInt.add(idP);
                }
                ejecuciones = ejecucionesRepository.findHorasToUpdateByProyectos(fActual, inicioRango, finRango, idsProyectoInt);
            } else {
                ejecuciones = ejecucionesRepository.findHorasToUpdate(fActual, inicioRango, finRango);
            }

            //
            if (ejecuciones != null) {
                for (RtEjecuciones ejecucion : ejecuciones) {
                    ejecucionesRepository.delete(ejecucion);
                }
            }

            // Fecha actual
            Calendar cActual = java.util.Calendar.getInstance();

            //Obtenemos el primer viernes del mes en curso
            Calendar primerViernesMes = primerViernesMes();
            log.info(LogConstants.LOG_PRIMER_VIERNES, IA_CRON, primerViernesMes.get(Calendar.DATE));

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

            //Se obtienen los proyectos padre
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
                    ias = iaImputacionesHorasRepository.obtenerImputacionesProyectoActivoPorFechaInicioIdsProyectos( idsPadres,
                            fechaInicioIAs, inicioRango, finRango, idsProyecto);
                } else {
                    ias = iaImputacionesHorasRepository.obtenerImputacionesProyectoActivoPorFechaInicio( idsPadres, fechaInicioIAs, inicioRango, finRango);
                }
                log.info(LogConstants.LOG_CRON_FIN);
                log.info(LogConstants.LOG_CRON_ANALIZAR, ias.size());
            } catch (Exception e) {
                log.error(LogConstants.LOG_ERROR_IAS, IA_CRON, e);
            }

            for (IaImputacionesHoras ia : ias) {
                try {
                    int idProyectoImputacion = ia.getImputacionProyecto().getIdProyecto();

                    if (!idProyectosActualizados.contains(idProyectoImputacion)) {
                        idProyectosActualizados.add(idProyectoImputacion);
                    }

                    //Datos relacionados con la IA de ese dia
                    Integer idCiaEmpleado = ia.getImputacionProyecto().getPeriodoImputacion().getIdCiaEmpleado();
                    double valorIA = Double.parseDouble(ia.getHorasImputadas().toString());
                    Date fechaIA = ia.getFechaImputacion();
                    Calendar fechaIACalendar = Calendar.getInstance();
                    fechaIACalendar.setTime(fechaIA);
                    fechaIACalendar.set(Calendar.DAY_OF_MONTH, 1);
                    java.sql.Date mes = new Date(fechaIACalendar.getTimeInMillis());

                    Integer puesto = this.getCategoriaEnFechaIAS(idCiaEmpleado, fechaIA);
                    log.info(LogConstants.LOG_NUMERO_IA, IA_CRON,
                            ias.indexOf(ia), ia.getImputacionProyecto().getPeriodoImputacion().getIdCiaEmpleado(), idProyectoImputacion, fechaIA);

                    //Se obtiene el tipo de calculo en base al puesto del empleado
                    int idTipocal = RentabilidadUtil.obtenerTipoCalPorPuesto(puesto);

                    boolean ejecucionesCount = ejecucionesRepository.ejecucionesCount(idProyectoImputacion, idTipocal, mes) <= 0;

                    if (ejecucionesCount) {
                        try {
                            RtEjecuciones ejecucion = new RtEjecuciones();
                            ejecucion.setIdProyecto(idProyectoImputacion);
                            ejecucion.setIdTipoCalculoRentabilidad(idTipocal);
                            ejecucion.setMes(mes);
                            ejecucion.setValor(valorIA);
                            ejecucion.setIdCiaUsuarioAlta(idCiaSistema);
                            ejecucionesRepository.save(ejecucion);
                        } catch (Exception e) {
                            log.error(LogConstants.LOG_ERROR_INSERTAR_IA, IA_CRON, ias.indexOf(ia));
                            throw e;
                        }
                    } else {
                        BigDecimal valorAux = ejecucionesRepository.findValorByidProyectoAndidTipoCal(idProyectoImputacion, idTipocal, mes);
                        valorAux = valorAux.add(BigDecimal.valueOf(valorIA));
                        Double valorAuxDouble = Double.parseDouble(valorAux.toString());
                        try {
                            ejecucionesRepository.updateEjecucionesByidProyectoAndidTipoCal(idProyectoImputacion, idTipocal, mes, valorAuxDouble, idCiaSistema);
                        } catch (Exception e) {
                            log.error(LogConstants.LOG_ERROR_DEBUG_UPDATE, IA_CRON, ias.indexOf(ia));
                            throw e;
                        }
                    }
                } catch (Exception e) {
                    log.error(LogConstants.LOG_ERROR_DATOS_IA, IA_CRON, e);
                    throw e;
                }
            }

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_CRON, IA_CRON, e);
            throw e;
        }

        this.recalcularEstadosRentabilidad(idProyectosActualizados);

        log.info(LogConstants.LOG_CRON_FIN2, IA_CRON);
    }
}

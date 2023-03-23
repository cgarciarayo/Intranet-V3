package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.ia.ImputacionHorasDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoEjecucionDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoEstadoRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoRentabilidadDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.TipoCalculoRentabilidadRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
import es.futurespace.intranet.utils.DateUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMethod;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio de rentabilidad.
 */
@Service
public class RentabilidadServiceImpl implements RentabilidadService {

    private static final Logger log = LoggerFactory.getLogger(RentabilidadServiceImpl.class);

    private final EstadosRentabilidadService estadosRentabilidadService;

    private final EjecucionesService ejecucionesService;

    private final EjecucionesRepository ejecucionesRepository;

    private final TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository;

    private final RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    private final IaImputacionesHorasRepository iaImputacionesHorasRepository;
    private final ProyectoRepository proyectoRepository;

    private final PuestosService puestosService;
    private final EmpleadosRepository empleadosRepository;

    /**
     * Instancia un nuevo servicio de rentabilidad
     *
     * @param estadosRentabilidadService        Servicio de estados de rentabilidad
     * @param ejecucionesService                Servicio de ejecuciones
     * @param ejecucionesRepository             Repositorio de ejecuciones
     * @param tipoCalculoRentabilidadRepository Repositorio de tipo cálculo rentabilidad
     * @param rtEstadosRentabilidadRepository   Repositorio de estados de rentabilidad
     */
    @Autowired
    public RentabilidadServiceImpl(EstadosRentabilidadService estadosRentabilidadService,
                                   EjecucionesService ejecucionesService,
                                   EjecucionesRepository ejecucionesRepository,
                                   TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository,
                                   RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository,
                                   IaImputacionesHorasRepository iaImputacionesHorasRepository,
                                   ProyectoRepository proyectoRepository,
                                   PuestosService puestosService,
                                   EmpleadosRepository empleadosRepository) {

        this.estadosRentabilidadService = estadosRentabilidadService;
        this.ejecucionesService = ejecucionesService;
        this.ejecucionesRepository = ejecucionesRepository;
        this.tipoCalculoRentabilidadRepository = tipoCalculoRentabilidadRepository;
        this.rtEstadosRentabilidadRepository = rtEstadosRentabilidadRepository;
        this.iaImputacionesHorasRepository = iaImputacionesHorasRepository;
        this.proyectoRepository = proyectoRepository;
        this.puestosService = puestosService;
        this.empleadosRepository = empleadosRepository;
    }

    public ProyectoRentabilidadDTO obtenerRentabilidad(Integer idProyecto) throws IntranetException {
        calcularRentabilidad(idProyecto);
        return generarDTORentabilidad(idProyecto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO generarDTORentabilidad(Integer idProyecto) {
        // obtener los datos de rentabilidad y ejecuciones
        RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);

        return generarDTORentabilidad(estadosRentabilidad, ejecuciones);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO generarDTORentabilidad(RtEstadosRentabilidad estadosRentabilidad, List<RtEjecuciones> ejecuciones) {
        // definir el parseo para las fechas
        SimpleDateFormat simpleformat = new SimpleDateFormat("yyyy MMMM");
        // obtener las ejecuciones y transformarlas en DTOs
        Map<String, List<ProyectoEjecucionDTO>> ejecucionesDTO = ejecuciones.stream()
                .map(ej -> {
                    ProyectoEjecucionDTO ejecucion = new ProyectoEjecucionDTO();
                    ejecucion.setIdEjecucion(ej.getIdEjecucion());
                    ejecucion.setIdTipoCalculoRentabilidad(ej.getIdTipoCalculoRentabilidad());
                    ejecucion.setDescripcion(ej.getTipoCalculoRentabilidad().getDescripcion());
                    ejecucion.setValor(ej.getValor());
                    ejecucion.setEditable(ej.getEditable());
                    ejecucion.setMes(simpleformat.format(ej.getMes()));
                    return ejecucion;
                })
                .collect(Collectors.groupingBy(ProyectoEjecucionDTO::getMes));

        ProyectoEstadoRentabilidadDTO estadoRentabilidadDTO = new ProyectoEstadoRentabilidadDTO();
        if (estadosRentabilidad.getRentabilidadInicial() != null) {
            estadoRentabilidadDTO.setRentabilidadInicial(estadosRentabilidad.getRentabilidadInicial().doubleValue());
        }
        if (estadosRentabilidad.getRentabilidadMinimaObjetivo() != null) {
            estadoRentabilidadDTO.setRentabilidadMinimaObjetivo(estadosRentabilidad.getRentabilidadMinimaObjetivo().doubleValue());
        }
        if (estadosRentabilidad.getValorOferta() != null) {
            estadoRentabilidadDTO.setValorOferta(estadosRentabilidad.getValorOferta().doubleValue());
        }
        if (estadosRentabilidad.getRentabilidadActualFinal() != null) {
            estadoRentabilidadDTO.setRentabilidadActualFinal(estadosRentabilidad.getRentabilidadActualFinal().doubleValue());
        }

        ProyectoRentabilidadDTO rentabilidad = new ProyectoRentabilidadDTO();
        rentabilidad.setEstadoRentabilidad(estadoRentabilidadDTO);
        rentabilidad.setEjecuciones(ejecucionesDTO);

        return rentabilidad;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProyectoRentabilidadDTO actualizarRentabilidad(Integer idProyecto, ProyectoRentabilidadDTO rentabilidad) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones guardadas en BBDD
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
        // guardar ejecuciones editables que vienen de front
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy MMMM");
        // actualizar ejecuciones
        List<RtEjecuciones> ejecucionesActualizadas = rentabilidad.getEjecuciones()
                .values()
                .stream()
                .map(proyectoEjecucionDTOS -> proyectoEjecucionDTOS
                        .stream()
                        .filter(ProyectoEjecucionDTO::isEditable)
                        .map(ej -> {
                            try {
                                Date mes = DateUtil.convertToDate(DateUtil.convertToLocalDate(formatter.parse(ej.getMes())).withDayOfMonth(1));
                                Optional<RtEjecuciones> rtEjecucionesOpt = ejecuciones.stream()
                                        .filter(ejecucion -> Objects.equals(ejecucion.getIdEjecucion(), ej.getIdEjecucion()))
                                        .findFirst();

                                RtEjecuciones ejecucion = rtEjecucionesOpt.orElseGet(RtEjecuciones::new);
                                if (!rtEjecucionesOpt.isPresent()) {
                                    ejecucion.setIdProyecto(idProyecto);
                                    ejecucion.setIdTipoCalculoRentabilidad(ej.getIdTipoCalculoRentabilidad());
                                    ejecucion.setMes(mes);
                                    ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                                    ejecucion.setEditable(false);
                                } else {
                                    ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                                }

                                ejecucion.setValor(ej.getValor());
                                return ejecucion;
                            } catch (ParseException e) {
                                log.error("Error al parsear mes a Date", e);
                            }

                            return null;
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList())
                )
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        // guardar ejecuciones en BBDD
        List<RtEjecuciones> ejecucionesGuardadas = ejecucionesRepository.saveAll(ejecucionesActualizadas);
        // actualizar estados de rentabilidad
        RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
        if (!Objects.equals(rentabilidad.getEstadoRentabilidad().getValorOferta(), estadosRentabilidad.getValorOferta().doubleValue())) {
            estadosRentabilidad.setValorOferta(BigDecimal.valueOf(rentabilidad.getEstadoRentabilidad().getValorOferta()));
        }
        if (!Objects.equals(rentabilidad.getEstadoRentabilidad().getRentabilidadInicial(), estadosRentabilidad.getRentabilidadInicial().doubleValue())) {
            estadosRentabilidad.setRentabilidadInicial(BigDecimal.valueOf(rentabilidad.getEstadoRentabilidad().getRentabilidadInicial()));
        }
        if (!Objects.equals(rentabilidad.getEstadoRentabilidad().getRentabilidadMinimaObjetivo(), estadosRentabilidad.getRentabilidadMinimaObjetivo().doubleValue())) {
            estadosRentabilidad.setRentabilidadMinimaObjetivo(BigDecimal.valueOf(rentabilidad.getEstadoRentabilidad().getRentabilidadMinimaObjetivo()));
        }
        // guardar estados de rentabilidad en BBDD
        RtEstadosRentabilidad estadosRentabilidadGuardados = rtEstadosRentabilidadRepository.save(estadosRentabilidad);

        return generarDTORentabilidad(idProyecto);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> generarEjecucionesVacias(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener información del proyecto
        PrProyectos proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.INVALID_ID_PROJECT));
        // obtener ejecuciones del proyecto
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
        List<CtTipoCalculoRentabilidad> tiposRentabilidad = tipoCalculoRentabilidadRepository.findAllExceptNone();
        // generar ejecuciones que faltan
        LocalDate fechaInicio = DateUtil.convertToLocalDate(proyecto.getFechaInicio()).withDayOfMonth(1);
        LocalDate fechaFin = proyecto.getFechaGarantia() != null ? DateUtil.convertToLocalDate(proyecto.getFechaGarantia()).withDayOfMonth(1) : DateUtil.convertToLocalDate(proyecto.getFechaFin()).withDayOfMonth(1);
        long meses = ChronoUnit.MONTHS.between(fechaInicio, fechaFin);

        for (int i = 0; i <= meses; i++) {
            LocalDate mes = fechaInicio.plusMonths(i);

            for (CtTipoCalculoRentabilidad tipoRentabilidad : tiposRentabilidad) {
                boolean existe = ejecuciones
                        .stream()
                        .anyMatch(ejecucion -> DateUtil.isSameMonth(ejecucion.getMes(), DateUtil.convertToDate(mes)) && Objects.equals(ejecucion.getIdTipoCalculoRentabilidad(), tipoRentabilidad.getIdTipoCalculoRent()));
                if (!existe) {
                    RtEjecuciones ejecucion = new RtEjecuciones();
                    ejecucion.setIdProyecto(idProyecto);
                    ejecucion.setIdTipoCalculoRentabilidad(tipoRentabilidad.getIdTipoCalculoRent());
                    ejecucion.setMes(DateUtil.convertToDate(mes));
                    ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                    ejecucion.setValor(0.0);
                    ejecucion.setEditable(tipoRentabilidad.getIdTipoCalculoRent() != 2
                            && tipoRentabilidad.getIdTipoCalculoRent() != 3
                            && tipoRentabilidad.getIdTipoCalculoRent() != 9
                            && tipoRentabilidad.getIdTipoCalculoRent() != 10
                            && tipoRentabilidad.getIdTipoCalculoRent() != 11
                            && tipoRentabilidad.getIdTipoCalculoRent() != 12
                            && DateUtil.convertToDate(mes).after(new Date()));
                    ejecuciones.add(ejecucion);
                }
            }
        }
        // actualizar datos en BBDD
        return ejecucionesRepository.saveAll(ejecuciones);
    }

    public ProyectoRentabilidadDTO calcularRentabilidad(Integer idProyecto) throws IntranetException {
        // inicializar matriz si fuera necesario
        generarEjecucionesVacias(idProyecto);
        // calcular la lista de ejecuciones de distribución de ingresos
        calcularDistribucionIngresos(idProyecto);
        // obtener horas imputadas
        obtenerHorasImputadasPorPuesto(idProyecto);
        // calcular total de horas por mes
        calcularTotalHoras(idProyecto);
        // obtener coste total por mes
        calcularCosteTotal(idProyecto);
        // obtener margen bruto por mes
        calcularMargenBruto(idProyecto);
        // calcular % rentabilidad por mes
        calcularRentabilidadMes(idProyecto);
        // calcular los valores de la rentabilidad
        calcularRentabilidadTotal(idProyecto);
        // generar DTO
        return generarDTORentabilidad(idProyecto);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> calcularDistribucionIngresos(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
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
                    Optional<RtEjecuciones> distribucionIngresosMesOpt = distribucionIngresos
                            .stream()
                            .filter(di -> Objects.equals(di.getMes(), gradoAvanceMes.getMes()))
                            .findFirst();

                    RtEjecuciones distribucionIngresosMes = distribucionIngresosMesOpt.orElseGet(RtEjecuciones::new);
                    if (!distribucionIngresosMesOpt.isPresent()) {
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
        return ejecucionesRepository.saveAll(distribucionIngresosActualizada);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> obtenerHorasImputadasPorPuesto(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener datos de proyecto y rentabilidad
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);
        List<IaImputacionesHoras> imputaciones = iaImputacionesHorasRepository.obtenerHorasImputadasValidadas(idProyecto);
        // por cada imputación
        List<ImputacionHorasDTO> imputacionesHoras = new ArrayList<>();
        for (IaImputacionesHoras imputacion : imputaciones) {
            // TODO: No se encuentra empleado para inferir el tipo cálculo rentabilidad
            // obtener empleado que ha realizado la imputación
            Integer idCiaEmpleado = imputacion.getImputacionProyecto().getPeriodoImputacion().getIdCiaEmpleado();
            EmEmpleados imputador = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
            // obtener puesto del empleado cuando realizó la imputación
            Integer idCategoriaActual = empleadosRepository.findTipoCategoria(idCiaEmpleado);
            Integer idCategoria = empleadosRepository.findTipoCategoriaHistorico(idCiaEmpleado, idCategoriaActual, imputacion.getFechaImputacion());
            idCategoria = idCategoria != null ? idCategoria : idCategoriaActual;
            // buscar el tipo de cálculo de rentabilidad
            CtTipoCalculoRentabilidad tipoRentabilidad = tipoCalculoRentabilidadRepository.findByPuesto(idCategoria)
                    .orElse(tipoCalculoRentabilidadRepository.findById(4)
                            .orElseThrow(() -> new IntranetException(ErroresEnum.RENTABILITY_CALCULATION_TYPE_NOT_FOUND)));
            // obtengo el mes al que pertenece
            Date mes = DateUtil.convertToDate(DateUtil.convertToLocalDate(imputacion.getFechaImputacion()).withDayOfMonth(1));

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
                            if (!ejecucionAntiguaOpt.isPresent()) {
                                ejecucion.setIdProyecto(idProyecto);
                                ejecucion.setIdTipoCalculoRentabilidad(tipoRentabilidad.getKey());
                                ejecucion.setMes(mes.getKey());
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
        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<RtEjecuciones> calcularTotalHoras(Integer idProyecto) throws IntranetException {
        // obtener el usuario logeado para la trazabilidad
        final Integer loggedUserIdCia = SecurityUtils.getCurrentUserUidCia();
        // obtener ejecuciones de proyecto
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);

        List<RtEjecuciones> ejecucionesActualizadas = tipoCalculoRentabilidadRepository.findAll()
                .stream()
                .filter(tipo -> tipo.getPuesto() != null)
                .map(tipoRentabilidad -> ejecuciones
                        .stream()
                        .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipoRentabilidad.getIdTipoCalculoRent()))
                        .collect(Collectors.groupingBy(RtEjecuciones::getMes, Collectors.summingDouble(RtEjecuciones::getValor)))
                        .entrySet()
                        .stream()
                        .map(entry -> {
                            Optional<RtEjecuciones> ejecucionAntiguaOpt = ejecuciones.stream()
                                    .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), 3))
                                    .filter(ej -> DateUtil.isSameMonth(ej.getMes(), entry.getKey()))
                                    .findFirst();

                            RtEjecuciones ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecuciones::new);
                            if (!ejecucionAntiguaOpt.isPresent()) {
                                ejecucion.setIdProyecto(idProyecto);
                                ejecucion.setIdTipoCalculoRentabilidad(3);
                                ejecucion.setMes(entry.getKey());
                                ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                                ejecucion.setEditable(false);
                            } else {
                                ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                            }
                            ejecucion.setValor(entry.getValue());
                            return ejecucion;
                        })
                        .collect(Collectors.toList())
                )
                .flatMap(Collection::stream)
                .collect(Collectors.toList());

        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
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

        List<RtEjecuciones> ejecucionesActualizadas = tipoCalculoRentabilidadRepository.findAllExceptNone()
                .stream()
                .filter(tipo -> tipo.getPuesto() != null)
                .map(tipoRentabilidad -> ejecuciones
                        .stream()
                        .filter(ej -> Objects.equals(ej.getIdTipoCalculoRentabilidad(), tipoRentabilidad.getIdTipoCalculoRent()))
                        .collect(Collectors.groupingBy(RtEjecuciones::getMes, Collectors.summingDouble(RtEjecuciones::getValor)))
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
                            // obtener el coste/hora del puesto cuando se inició el proyecto
                            CtPuestos puesto = puestosService.obtenerPuestoAplicableAProyecto(tipoRentabilidad.getPuesto().getIdPuesto(), proyecto.getFechaInicio());

                            RtEjecuciones ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecuciones::new);
                            if (!ejecucionAntiguaOpt.isPresent()) {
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
                                ejecucion.setValor((entry.getValue() * puesto.getCosteHora()) + otrosCostes);
                            } else {
                                ejecucion.setValor(entry.getValue() * puesto.getCosteHora());
                            }

                            return ejecucion;
                        })
                        .reduce(null, (acc, current) -> {
                            if (acc == null) acc = current;
                            acc.setValor(acc.getValor() + current.getValor());
                            return acc;
                        })
                )
                .collect(Collectors.toList());

        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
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
                    if (!ejecucionAntiguaOpt.isPresent()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(10);
                        ejecucion.setMes(ej.getMes());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    double ingresos = ejecucionDistribucionIngresos.isPresent() ? ejecucionDistribucionIngresos.get().getValor() : 0;
                    ejecucion.setValor(ingresos - ej.getValor());
                    return ejecucion;
                })
                .collect(Collectors.toList());

        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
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

                    Optional<RtEjecuciones> ejecucionDistribucionIngresos = ejecuciones.stream()
                            .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 2))
                            .filter(x -> DateUtil.isSameMonth(x.getMes(), ej.getMes()))
                            .findFirst();

                    RtEjecuciones ejecucion = ejecucionAntiguaOpt.orElseGet(RtEjecuciones::new);
                    if (!ejecucionAntiguaOpt.isPresent()) {
                        ejecucion.setIdProyecto(idProyecto);
                        ejecucion.setIdTipoCalculoRentabilidad(11);
                        ejecucion.setMes(ej.getMes());
                        ejecucion.setIdCiaUsuarioAlta(loggedUserIdCia);
                        ejecucion.setEditable(false);
                    } else {
                        ejecucion.setIdCiaUsuarioModi(loggedUserIdCia);
                    }

                    double ingresos = ejecucionDistribucionIngresos.isPresent() ? ejecucionDistribucionIngresos.get().getValor() : 0;
                    ejecucion.setValor(ingresos > 0 ? 100 * ej.getValor() / ejecucionDistribucionIngresos.get().getValor() : 0);
                    return ejecucion;
                })
                .collect(Collectors.toList());

        return ejecucionesRepository.saveAll(ejecucionesActualizadas);
    }

    @Transactional(rollbackFor = Exception.class)
    public RtEstadosRentabilidad calcularRentabilidadTotal(Integer idProyecto) {
        // obtener los estados de rentabilidad
        RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
        // obtener ejecuciones de proyecto
        List<RtEjecuciones> ejecuciones = ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);

        double costeTotal = ejecuciones.stream()
                .filter(x -> Objects.equals(x.getIdTipoCalculoRentabilidad(), 9))
                .mapToDouble(RtEjecuciones::getValor)
                .sum();
        double valorOferta = estadosRentabilidad.getValorOferta().doubleValue();
        estadosRentabilidad.setRentabilidadActualFinal(BigDecimal.valueOf(100 * (valorOferta - costeTotal) / valorOferta));

        return rtEstadosRentabilidadRepository.save(estadosRentabilidad);
    }
}

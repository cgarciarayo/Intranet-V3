package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.excel.ConsultaFichajesExcelView;
import es.futurespace.intranet.excel.ConsultaHorasTotalesExcelView;
import es.futurespace.intranet.excel.ConsultaHorasTotalesMesCompletoExcelView;
import es.futurespace.intranet.excel.DesgloseMensualExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.AcFichajesErroneosRepository;
import es.futurespace.intranet.repository.fichajes.AcFichajesHRepository;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.oficinas.OficinasRepository;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.FichajesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.ProcedenciaEnum;
import es.futurespace.intranet.utils.enums.TipoFichajesEnum;
import jakarta.persistence.Tuple;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

/**
 * Esta clase contiene los métodos para la gestión de las operaciones relacionadas con los fichajes
 * online. Implementa la interfaz FichajeOnlineService.
 */

@Service
@Log4j2
public class FichajeOnlineServiceImpl implements FichajeOnlineService {

    private final AcFichajesRepository acFichajesRepository;
    private final AcFichajesErroneosRepository acFichajesErroneosRepository;
    private final AcHorasTotalesRepository acHorasTotalesRepository;
    private final ConsultaFichajesExcelView consultaFichajesExcelView;
    private final ConsultaHorasTotalesExcelView consultaHorasTotalesExcelView;
    private final DesgloseMensualExcelView desgloseMensualExcelView;
    private final EmpleadosService empleadosService;
    private final EmpleadosRepository empleadosRepository;
    private final ConsultaHorasTotalesMesCompletoExcelView consultaHorasTotalesMesCompletoExcelView;
    private final IaImputacionesHorasRepository iaImputacionesHorasRepository;

    private final OficinasRepository oficinasRepository;

    private final AcHorasTotalesRepository horasTotalesRepository;

    private final AcFichajesHRepository acFichajesHRepository;

    private final FichajesCron fichajesCron;

    public FichajeOnlineServiceImpl(AcFichajesRepository acFichajesRepository,
                                    AcFichajesErroneosRepository acFichajesErroneosRepository, AcHorasTotalesRepository acHorasTotalesRepository,
                                    ConsultaFichajesExcelView consultaFichajesExcelView, ConsultaHorasTotalesExcelView consultaHorasTotalesExcelView,
                                    DesgloseMensualExcelView desgloseMensualExcelView, EmpleadosService empleadosService,
                                    EmpleadosRepository empleadosRepository,
                                    ConsultaHorasTotalesMesCompletoExcelView consultaHorasTotalesMesCompletoExcelView,
                                    IaImputacionesHorasRepository iaImputacionesHorasRepository,
                                    OficinasRepository oficinasRepository, AcHorasTotalesRepository horasTotalesRepository, AcFichajesHRepository acFichajesHRepository, FichajesCron fichajesCron) {
        this.acFichajesRepository = acFichajesRepository;
        this.acFichajesErroneosRepository = acFichajesErroneosRepository;
        this.acHorasTotalesRepository = acHorasTotalesRepository;
        this.consultaFichajesExcelView = consultaFichajesExcelView;
        this.consultaHorasTotalesExcelView = consultaHorasTotalesExcelView;
        this.desgloseMensualExcelView = desgloseMensualExcelView;
        this.empleadosService = empleadosService;
        this.empleadosRepository = empleadosRepository;
        this.consultaHorasTotalesMesCompletoExcelView = consultaHorasTotalesMesCompletoExcelView;
        this.iaImputacionesHorasRepository = iaImputacionesHorasRepository;
        this.oficinasRepository = oficinasRepository;
        this.horasTotalesRepository = horasTotalesRepository;
        this.acFichajesHRepository = acFichajesHRepository;
        this.fichajesCron = fichajesCron;
    }


    /**
     * Método para dar de alta una fichaje de cualquiera de los 3 tipos (conexión 0, desconexión 1 y pausa 2)
     *
     * @param connectionType tipo de fichaje
     * @return el accessFichaje que se da de alta
     * @throws IntranetException cuando se intenta hacer un fichaje con el mismo estado que el del último registro
     */
    public AcFichajes setNewFichajeOnline(Integer idCiaEmpleado, String connectionType) throws IntranetException {

        //Datos para el objeto de fichajes
        AcFichajes acFichajes = new AcFichajes();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        acFichajes.setIdCiaEmpleado(idCiaEmpleado);

        AcTipoProcedencia acTipoProcedencia = new AcTipoProcedencia();
        acTipoProcedencia.setIdProcedencia(ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia());
        acFichajes.setAcTipoProcedencia(acTipoProcedencia);
        acFichajes.setHoraFichaje(new Date());


        AcTipoFichaje acTipoFichaje = new AcTipoFichaje();
        if (connectionType.equals(TipoFichajesEnum.CONEXION.getNombreTipoFichajes())) {
            acTipoFichaje.setTipoFichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje());
        } else if (connectionType.equals(TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes())) {
            acTipoFichaje.setTipoFichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje());
        } else if (connectionType.equals(TipoFichajesEnum.PAUSA.getNombreTipoFichajes())) {
            acTipoFichaje.setTipoFichaje(TipoFichajesEnum.PAUSA.getIdTipoFichaje());
        } else {
            log.error(LogConstants.LOG_ERROR_UNRECOGNIZED,userLoggedIn,connectionType);
            throw new IntranetException(ErroresEnum.CHECK_OUT_UNRECOGNIZED);
        }
        acFichajes.setAcTipoFichaje(acTipoFichaje);

        try {
            Pageable primerElemento = PageRequest.of(0, 1);
            AcFichajes ultimoFichajeOnline;
            List <AcFichajes> ultimosFichajesOnline = acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                    idCiaEmpleado, ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia(), primerElemento);
            ultimoFichajeOnline = ultimosFichajesOnline.isEmpty() ? null : ultimosFichajesOnline.get(0);
            if (ultimoFichajeOnline == null) {
                return acFichajesRepository.save(acFichajes);
            }
            //Si el último fichaje también es de conexión, se considera que ha habido un error, no se pueden realizar
            //2 conexiones consecutivas
            if (connectionType.equals(TipoFichajesEnum.CONEXION.getNombreTipoFichajes()) &&
                ultimoFichajeOnline.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()) {
                log.error(LogConstants.LOG_EMPLOYEE_IDCIA_CONNECT,
                        userLoggedIn, idCiaEmpleado);
                throw new IntranetException(ErroresEnum.ALREADY_CONNECTED_ERROR);

            } else if (connectionType.equals(TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes()) &&
                       ultimoFichajeOnline.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()) {
                log.error(LogConstants.LOG_EMPLOYEE_IDCIA_DISCONNECT,
                        userLoggedIn, idCiaEmpleado);
                throw new IntranetException(ErroresEnum.ALREADY_DISCONNECTED_ERROR);

            } else if (connectionType.equals(TipoFichajesEnum.PAUSA.getNombreTipoFichajes()) &&
                       ultimoFichajeOnline.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.PAUSA.getIdTipoFichaje()) {
                log.error(LogConstants.LOG_EMPLOYEE_IDCIA_PAUSED,
                        userLoggedIn, idCiaEmpleado);
                throw new IntranetException(ErroresEnum.ALREADY_PAUSED_ERROR);

            } else {
                acFichajes = acFichajesRepository.save(acFichajes);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, idCiaEmpleado, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

        return acFichajes;
    }


    /**
     * Método para obtener la ultima conexión del empleado
     *
     * @return el accessFichaje que se necesita para obtener el tiempo de la ultima conexion
     */

    public AcFichajes getLastConnexion(Integer idCiaEmpleado, Integer idProcedencia) throws IntranetException {
        AcFichajes lastFichaje;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        log.info(LogConstants.LOG_IDCIA_LAST_CHECK, userLoggedIn, idCiaEmpleado);
        try {
            Pageable primerElemento = PageRequest.of(0, 1);

            List<AcFichajes> lastFichajes = acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(idCiaEmpleado,
                    idProcedencia, primerElemento);

            if (lastFichajes.isEmpty()) { // primera conexión
                String user = empleado.getEmail();
                user = user.substring(0, empleado.getEmail().indexOf('@'));
                log.info(LogConstants.LOG_IDCIA_FIRST_CONNECT, user);
                return null;
            } else {
                lastFichaje = lastFichajes.get(0);
                log.info("Último fichaje encontrado: {}", lastFichaje);
                return lastFichaje;
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener el último registro de fichajes en función del empleado, el idProcedencia y el tipo
     * de fichaje
     *
     * @param idProcedencia  id del lugar en el que se ha hecho el fichaje
     * @param idCheckOutType id del tipo de fichaje
     * @return String en formato YYYY-MM-DD hh:mm:ss con la fecha y hora del registro mas reciente que cumple los
     * criterios de búsqueda
     */
    public Date getLastConnectionDateByType(Integer idCiaEmpleado, Integer idProcedencia, Integer idCheckOutType) throws IntranetException {
        AcFichajes lastFichaje;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_IDCIA_CHECKOUT
                , userLoggedIn, idCiaEmpleado);
        try {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
            lastFichaje = acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaIdProcedenciaIdTipoFichaje(
                    idCiaEmpleado, idProcedencia, idCheckOutType);

            if (lastFichaje == null) {
                String user = empleado.getEmail();
                user = user.substring(0, empleado.getEmail().indexOf('@'));
                log.info(LogConstants.LOG_IDCIA_FIRST_CONNECT, user);
                return null;
            }
            if (lastFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()) {
                Page<AcFichajes> fichajeConexionAfterDesconexion = acFichajesRepository.obtenerPrimerFichajeDePeriodo(
                        PageRequest.of(0, 1),idCiaEmpleado, idProcedencia);
                if (fichajeConexionAfterDesconexion.getTotalElements()>0 && fichajeConexionAfterDesconexion.getContent().get(0) != null) {
                    lastFichaje = fichajeConexionAfterDesconexion.getContent().get(0);
                }
            }
            return lastFichaje.getHoraFichaje();
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public Long getConnectionTimestamp(Integer idCiaEmpleado) throws IntranetException {

        Date now = new Date();
        log.info("[getConnectionTimestamp] idCiaEmpleado={} now={}", idCiaEmpleado, now);

        // 1) Último fichaje "válido" (ignora futuros)
        AcFichajes ultimo = acFichajesRepository.findUltimoFichajeGlobalHastaAhora(idCiaEmpleado);
        if (ultimo == null || ultimo.getAcTipoFichaje() == null) {
            log.info("[getConnectionTimestamp] ultimo=null -> 0");
            return 0L;
        }

        int tipoUltimo = ultimo.getAcTipoFichaje().getTipoFichaje();
        log.info("[getConnectionTimestamp] ultimo idFichaje={} proc={} tipo={} hora={}",
                ultimo.getIdFichaje(),
                ultimo.getAcTipoProcedencia() != null ? ultimo.getAcTipoProcedencia().getIdProcedencia() : null,
                tipoUltimo,
                ultimo.getHoraFichaje()
        );

        // 2) Activo si: conectado (0/6) o en pausa (2)
        boolean activo = (tipoUltimo == 0 || tipoUltimo == 6 || tipoUltimo == 2);
        log.info("[getConnectionTimestamp] activo={}", activo);

        if (!activo) return 0L;

        // 3) ¿Hay entradas hoy? (solo fichajes hasta ahora, pero tu query ya filtra por CURRENT_DATE)
        List<AcFichajes> fichajesHoy = acFichajesRepository.findFichajesDelDia(idCiaEmpleado);
        if (fichajesHoy == null) fichajesHoy = List.of();
        fichajesHoy.sort(Comparator.comparing(AcFichajes::getHoraFichaje));

        log.info("[getConnectionTimestamp] fichajesHoy size={}", fichajesHoy.size());

        boolean hayEntradaHoy = fichajesHoy.stream().anyMatch(f -> {
            if (f.getAcTipoFichaje() == null) return false;
            int t = f.getAcTipoFichaje().getTipoFichaje();
            return t == 0 || t == 6;
        });
        log.info("[getConnectionTimestamp] hayEntradaHoy={}", hayEntradaHoy);

        // 4) Si hay entrada hoy: calculamos solo con los eventos de hoy
        if (hayEntradaHoy) {
            Long ms = calcularTiempoConectado(fichajesHoy, now);
            log.info("[getConnectionTimestamp] ms(hoy)={}", ms);
            return ms;
        }

        // 5) Si NO hay entrada hoy pero está activo:
        //    Eso implica entrada abierta de ayer (no cerrada por cron aún).
        //    Usamos la entrada abierta online (más robusto que "primera entrada ayer").
        AcFichajes entradaAbierta = acFichajesRepository.findEntradaAbiertaOnline(
                idCiaEmpleado,
                ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia()
        );

        log.info("[getConnectionTimestamp] entradaAbiertaOnline={}",
                entradaAbierta != null ? entradaAbierta.getHoraFichaje() : null
        );

        if (entradaAbierta == null) {
            // fallback: primera entrada ayer (por si la entrada no es "online" o por datos raros)
            AcFichajes primeraEntradaAyer = acFichajesRepository.findPrimeraEntradaAyer(idCiaEmpleado);
            log.info("[getConnectionTimestamp] fallback primeraEntradaAyer={}",
                    primeraEntradaAyer != null ? primeraEntradaAyer.getHoraFichaje() : null
            );
            if (primeraEntradaAyer == null) return 0L;
            entradaAbierta = primeraEntradaAyer;
        }

        Date inicioCalculo = entradaAbierta.getHoraFichaje();

        List<AcFichajes> eventos = acFichajesRepository.cogerFichajesAPartirHoraFichaje(idCiaEmpleado, inicioCalculo);
        if (eventos == null) eventos = List.of();

        // IMPORTANTE: ignora eventos a futuro también aquí (por si el repositorio no filtra)
        List<AcFichajes> eventosFiltrados = eventos.stream()
                .filter(e -> e.getHoraFichaje() != null && !e.getHoraFichaje().after(now))
                .sorted(Comparator.comparing(AcFichajes::getHoraFichaje))
                .toList();

        log.info("[getConnectionTimestamp] eventos desde {} size={} (filtrados={})",
                inicioCalculo, eventos.size(), eventosFiltrados.size());

        Long ms = calcularTiempoConectado(eventosFiltrados, now);
        log.info("[getConnectionTimestamp] ms(eventos)={}", ms);
        return ms;
    }

    /**
     * Calcula el tiempo conectado en base a una secuencia de fichajes ordenados por hora.
     *
     * Reglas:
     * - Cuenta tiempo SOLO en estado "conectado" (0 o 6 o 0 reanudación).
     * - No cuenta tiempo en pausa (2).
     * - Cuando llega una desconexión (1/3/7) se considera fin del periodo.
     * - Si termina en conectado, suma hasta 'now'.
     * - Si termina en pausa, NO suma desde el inicio de la pausa hasta 'now'.
     */
    private Long calcularTiempoConectado(List<AcFichajes> eventosOrdenados, Date now) {

        if (eventosOrdenados == null || eventosOrdenados.isEmpty()) return 0L;

        long totalMs = 0L;

        boolean enConexion = false;
        Date inicioTramo = null;

        for (AcFichajes e : eventosOrdenados) {
            if (e == null || e.getAcTipoFichaje() == null || e.getHoraFichaje() == null) continue;

            int tipo = e.getAcTipoFichaje().getTipoFichaje();
            Date hora = e.getHoraFichaje();

            // Seguridad: nunca contar futuros
            if (hora.after(now)) continue;

            // CONEXIÓN (0/6) -> empieza tramo si no estamos ya conectados
            if (tipo == 0 || tipo == 6) {
                if (!enConexion) {
                    enConexion = true;
                    inicioTramo = hora;
                }
                continue;
            }

            // PAUSA (2) -> si estábamos conectados, cerramos tramo en la hora de pausa
            if (tipo == 2) {
                if (enConexion && inicioTramo != null) {
                    totalMs += (hora.getTime() - inicioTramo.getTime());
                    enConexion = false;
                    inicioTramo = null;
                }
                continue;
            }

            // DESCONEXIÓN (1/3/7) -> si estábamos conectados cerramos tramo
            if (tipo == 1 || tipo == 3 || tipo == 7) {
                if (enConexion && inicioTramo != null) {
                    totalMs += (hora.getTime() - inicioTramo.getTime());
                }
                enConexion = false;
                inicioTramo = null;
            }
        }

        // Si al final seguimos conectados, sumamos hasta now
        if (enConexion && inicioTramo != null) {
            totalMs += (now.getTime() - inicioTramo.getTime());
        }

        return Math.max(totalMs, 0L);
    }



    /**
     * Consulta para obtener la hora y fecha actual del servidor de la base de datos como un String (al usar un string
     * no se ve afectado por los datos de zonas horarias)
     *
     * @return String en formato YYYY-MM-DD hh:mm:ss
     */

    /*public Date getDatabaseCurrentTimestamp() {
        log.info(LogConstants.LOG_GETTIN_BBDD_TS);
        return acFichajesRepository.obtenerFechaActualServidor();
    }*/

    /*public Long getConnectionTimestamp(Integer idCiaEmpleado) {
        List<AcFichajes> horasConexionDelDia = acFichajesRepository.obtenerPrimerFichajeConexionHoy(idCiaEmpleado);
        Date primeraHoraConexion = null;

        if(!horasConexionDelDia.isEmpty()) {
            primeraHoraConexion = horasConexionDelDia.get(0).getHoraFichaje();
        }

        // Si hay una desconexión, la nueva hora de conexión será la última hora de desconexión
        List<AcFichajes> horasDesconexionDelDia = acFichajesRepository.obtenerUltimoFichajeDesconexionHoy(idCiaEmpleado);
        Date ultimaHoraDesconexion = null;

        if(!horasDesconexionDelDia.isEmpty()){
            ultimaHoraDesconexion = horasDesconexionDelDia.get(0).getHoraFichaje();
        }

        Date inicioConexion = primeraHoraConexion;*/

    // En el caso de que se haya desconectado en el día
    /*if(!horasDesconexionDelDia.isEmpty() && primeraHoraConexion != null){*/
    /* En el caso de que la primera conexión sea posterior a la última desconexión se devolverá un valor mayor que 0
     * en caso contrario, menos. En caso de que sean igual, un 0.*/

            /*Integer comparacion = primeraHoraConexion.compareTo(ultimaHoraDesconexion);
            if (comparacion < 0) {
                inicioConexion = ultimaHoraDesconexion;
            }else {
                inicioConexion = primeraHoraConexion;
            }
        } else {
            inicioConexion = ultimaHoraDesconexion;
        }

        Long total = 0L;

        // En el caso de que se haya quedado conectado desde el día de ayer, este parámetro será nulo y no entrará en el if
        if(inicioConexion != null){
            // Se recogen todos los fichajes posteriores al inicio de conexión para el empleado
            List<AcFichajes> listaFichajes = acFichajesRepository.cogerFichajesAPartirHoraFichaje(idCiaEmpleado, inicioConexion);

            for(int i = 0; i < listaFichajes.size(); i++){
                if(listaFichajes.get(i).getAcTipoFichaje().getTipoFichaje().equals(TipoFichajesEnum.CONEXION.getIdTipoFichaje()) && listaFichajes.size() != i + 1){
                    Long conexion = listaFichajes.get(i + 1).getHoraFichaje().getTime() - listaFichajes.get(i).getHoraFichaje().getTime();
                    total += conexion;
                }
            }

            if(listaFichajes.get(listaFichajes.size() - 1).getAcTipoFichaje().getTipoFichaje().equals(TipoFichajesEnum.CONEXION.getIdTipoFichaje())){
                Long conexion = new Date().getTime() - listaFichajes.get(listaFichajes.size() - 1).getHoraFichaje().getTime();
                total += conexion;
            }
        }

        return inicioConexion != null ? total : null;
    }*/

    /*SERVICIOS DE CONSULTA FICHAJES*/

    /**
     * Metodo que recibidos una fecha de inicio, de fin y una lista de ids de empleados, devuelve un mapa que relaciona
     * empleados con sus fichajes en ese rango de fechas
     *
     * @param fechaInicio Fecha de Inicio en el intervalo
     * @param fechaFin    Fecha de Fin en el intervalo
     * @param idList      Lista de los ids
     * @param userLogin   El usuario loggeado
     * @return Un mapa que relaciona ids con su lista de fichajes
     * @throws IntranetException Si Alguna de las validaciones falla
     */
    @Override
    public List<Pair<Pair<Integer, String>, List<AcFichajes>>> getAllFichajesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException {
        List<Pair<Pair<Integer, String>, List<AcFichajes>>> result = new ArrayList<>();
        Pair<Integer, String> key;
        validateList(idList);
        validateDatesParameters(fechaInicio, fechaFin);
        if (!idList.isEmpty()) {
            for (Integer id : idList) {
                log.info(LogConstants.LOG_FICHAJES_ID, userLogin, id);
                EmEmpleados emp = empleadosService.findEmpleadoByIdCia(id);
                key = Pair.of(emp.getIdCiaEmpleado(), emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido());
                result.add(Pair.of(key, acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(fechaInicio, fechaFin, id)));
            }
        } else {
            List<EmEmpleados> empleadosList = empleadosService.getAllEmployees(true, FichajesConstants.FICHAJES_LITERAL);

            for (EmEmpleados e : empleadosList) {
                log.info(LogConstants.LOG_FICHAJES_ID, userLogin, e.getIdCiaEmpleado());
                key = Pair.of(e.getIdCiaEmpleado(), e.getNombre() + " " + e.getPrimerApellido() + " " + e.getSegundoApellido());
                result.add(Pair.of(key, acFichajesRepository.obtenerFichajesPorFechasIdCiaEmpleado(fechaInicio, fechaFin, e.getIdCiaEmpleado())));
            }

        }

        return result;
    }

    /**
     * Metodo que recibidos una fecha de inicio y de fin devuelve una lista con todos los fichajes erróneos de ese periodo de tiempo
     *
     * @param fechaInicio Fecha de Inicio en el intervalo
     * @param fechaFin    Fecha de Fin en el intervalo
     * @param userLogin   El usuario loggeado
     * @return Una lista con los fichajes erróneos
     * @throws IntranetException Si Alguna de las validaciones falla
     */
    @Override
    @Transactional
    public List<AcFichajesErroneos> getAllFichajesErroneosByFechas(Date fechaInicio, Date fechaFin, String userLogin) throws IntranetException {
        List<AcFichajesErroneos> list;
        validateDatesParameters(fechaInicio, fechaFin);
        list = acFichajesErroneosRepository.obtenerFichajesErroneosEntreFechas(fechaInicio, fechaFin);

        return list;
    }

    @Override
    public List<AcFichajesHorasTotalesDTO> getAllHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, Boolean desglose, String userLogin) throws IntranetException {
        validateList(idList);
        validateDatesParameters(fechaInicio, fechaFin);
        List<AcFichajesHorasTotalesDTO> result = new ArrayList<>();
        List<AcFichajesHorasTotales> acFichajesHorasTotalesList;

        List<EmEmpleados> empleadosList = idList.isEmpty() ? empleadosService.getAllEmployees(true, FichajesConstants.FICHAJES_LITERAL) : empleadosService.findEmpleadosByIdsCia(idList);
        for (EmEmpleados e : empleadosList) {

            Integer idCiaEmpleado = e.getIdCiaEmpleado();
            String fullName = e.getNombre() + " " + e.getPrimerApellido() + " " + e.getSegundoApellido();
            log.info(LogConstants.LOG_PUT_HORAS_TOTALES, userLogin, idCiaEmpleado);

            if (Boolean.FALSE.equals(desglose)) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(fechaInicio);
                cal.set(Calendar.DATE, cal.getActualMinimum(Calendar.DATE));
                fechaInicio = cal.getTime();
                cal.setTime(fechaFin);
                cal.set(Calendar.DATE, cal.getActualMaximum(Calendar.DATE));
                fechaFin = cal.getTime();
                acFichajesHorasTotalesList = acHorasTotalesRepository.obtenerHorasTotalesPorFechasIdCiaEmpleado(fechaInicio, fechaFin, idCiaEmpleado);
                AcFichajesHorasTotalesDTO acFichajesHorasTotalesDTO = new AcFichajesHorasTotalesDTO();
                acFichajesHorasTotalesDTO.setIdCiaEmpleado(idCiaEmpleado);
                acFichajesHorasTotalesDTO.setTiempoTotal(calculateTiempoTotal(acFichajesHorasTotalesList));
                acFichajesHorasTotalesDTO.setTiempoMes(calculateTiempoMes(fechaInicio, fechaFin, acFichajesHorasTotalesList));
                acFichajesHorasTotalesDTO.setFechaInicio(fechaInicio);
                acFichajesHorasTotalesDTO.setFechaFin(fechaFin);
                acFichajesHorasTotalesDTO.setNombreCompleto(fullName);
                result.add(acFichajesHorasTotalesDTO);
            } else {
                acFichajesHorasTotalesList = acHorasTotalesRepository.obtenerHorasTotalesPorFechasIdCiaEmpleado(fechaInicio, fechaFin, idCiaEmpleado);
                AcFichajesHorasTotalesDTO acFichajesHorasTotalesDTO = new AcFichajesHorasTotalesDTO();
                acFichajesHorasTotalesDTO.setIdCiaEmpleado(idCiaEmpleado);
                acFichajesHorasTotalesDTO.setTiempoTotal(calculateTiempoTotal(acFichajesHorasTotalesList));
                acFichajesHorasTotalesDTO.setTiempoDia(acFichajesHorasTotalesList);
                acFichajesHorasTotalesDTO.setFechaInicio(fechaInicio);
                acFichajesHorasTotalesDTO.setFechaFin(fechaFin);
                acFichajesHorasTotalesDTO.setNombreCompleto(fullName);
                result.add(acFichajesHorasTotalesDTO);
            }
        }
        return result;
    }

    private Integer calculateTiempoTotal(List<AcFichajesHorasTotales> tiemposDia) {
        return tiemposDia.stream().mapToInt(AcFichajesHorasTotales::getTiempoTotal).sum();
    }

    private List<Pair<String, Integer>> calculateTiempoMes(Date fechaInicio, Date fechaFin, List<AcFichajesHorasTotales> fichajesHorasList) {
        List<Pair<String, Integer>> result = new ArrayList<>();
        SimpleDateFormat format = new SimpleDateFormat(FichajesConstants.PATRON_FECHA);
        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaInicio);
        cal.set(Calendar.DATE, cal.getActualMaximum(Calendar.DATE));
        Date fechaFinAux = cal.getTime();
        do {
            Date finalFechaInicio = fechaInicio;
            Date finalFechaFinAux = fechaFinAux;
            Integer horasDiasAlMes = fichajesHorasList.stream().filter(d -> !d.getFechaJornada().before(finalFechaInicio) && !d.getFechaJornada().after(finalFechaFinAux)).mapToInt(AcFichajesHorasTotales::getTiempoTotal).sum();
            result.add(Pair.of(format.format(cal.getTime()).toUpperCase(), horasDiasAlMes));
            cal.add(Calendar.MONTH, 1);
            cal.set(Calendar.DATE, cal.getActualMinimum(Calendar.DATE));
            fechaInicio = cal.getTime();
            cal.set(Calendar.DATE, cal.getActualMaximum(Calendar.DATE));
            fechaFinAux = cal.getTime();
        } while (fechaInicio.before(fechaFin));

        return result;
    }

    @Override
    public ModelAndView getHorasTotalesExcel(List<Integer> idList, Date fechaInicio, Date fechaFin, Boolean desglose, HttpServletResponse response, String userLogged) throws IntranetException {
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        List<Integer> auxIdList = new ArrayList<>();

        if (idList == null || idList.isEmpty()) {
            List<EmEmpleados> empleadosList = empleadosService.getAllEmployees(true, FichajesConstants.FICHAJES_LITERAL);
            for (EmEmpleados e : empleadosList) {
                auxIdList.add(e.getIdCiaEmpleado());
            }
            idList = auxIdList;
        }
        try {
            List<AcFichajesHorasTotalesDTO> listaHorasTotales = getAllHorasTotalesByFechasAndId(fechaInicio, fechaFin, idList, desglose, userLogged);

            for (AcFichajesHorasTotalesDTO acFichajesHorasTotalesDTO : listaHorasTotales) {
                acFichajesHorasTotalesDTO.setFechaInicio(fechaInicio);
                acFichajesHorasTotalesDTO.setFechaFin(fechaFin);
                EmEmpleados e = empleadosService.findEmpleadoByIdCia(acFichajesHorasTotalesDTO.getIdCiaEmpleado());
                acFichajesHorasTotalesDTO.setNombreCompleto(e.getNombre() + " " + e.getPrimerApellido() + " " + e.getSegundoApellido());
            }
            mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, listaHorasTotales);
        } catch (IntranetException e) {
            e.printStackTrace();
        }
        if (Boolean.TRUE.equals(desglose)) {
            response.setHeader(Constants.CONTENT_DISPOSITION, "attachment; filename=\"ConsultaHorasTotales.xlsx\"");
            return new ModelAndView(consultaHorasTotalesExcelView, mapaAuxiliar);
        } else {
            response.setHeader(Constants.CONTENT_DISPOSITION, "attachment; filename=\"DesgloseMensual.xlsx\"");
            return new ModelAndView(desgloseMensualExcelView, mapaAuxiliar);
        }
    }

    public ModelAndView getHorasMesCompleto(Date fechaInicio, String ambito, HttpServletResponse response, String userLogged) throws IntranetException{
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        Integer currentUserUidCia = SecurityUtils.getCurrentUserUidCia();
        //Manejo de fechas
        LocalDate fechaInicioLocal = null;
        if(fechaInicio != null){
            fechaInicioLocal = ((java.sql.Date) fechaInicio).toLocalDate();
        }

        Date fechaFin = null;
        LocalDate fechaFinLocal = null;
        if(fechaInicioLocal != null){
            fechaFinLocal = fechaInicioLocal.with(TemporalAdjusters.lastDayOfMonth());
            fechaFin = Date.from(fechaFinLocal.atStartOfDay(ZoneId.systemDefault()).toInstant());
        }

        List<Integer> listaIdsCia = new ArrayList<>();
        if(ambito.equals("TODOS")){
            listaIdsCia = empleadosRepository.getAllIdCiaEmpleadosConFichaje(fechaInicioLocal, fechaFinLocal);
        }else{
            listaIdsCia.add(currentUserUidCia);
        }
//        List<Integer> listaIdsCia = empleadosRepository.getAllIdCiaEmpleadosConFichaje(fechaInicioLocal, fechaFinLocal);
        Map<Integer, Integer> empleadoYOficina = new HashMap<>();
        boolean desglose = true;

        try {
            List<AcFichajesHorasTotalesDTO> listaHorasTotales = getAllHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIdsCia, desglose, userLogged);
            Map<Integer, List<Date>> vacacionesPorEmpleado = new HashMap<>();
            List<Tuple> tuplaFechas;
            List<Tuple> tuplaObservacion;
            List<Tuple> tuplaDescansoObservacion;
            List<Tuple> tuplaHistorico;
            Set<Integer> tiposOficina = new HashSet<>();

            Map<Integer, Map<LocalDate, String>> observacionesPorEmpleado = new HashMap<>();
            Map<Integer, Map<LocalDate, Integer>> historicoPorEmpleado = new HashMap<>();
            Map<Integer, Map<LocalDate, String>> descansoObservacionesPorEmpleado = new HashMap<>();

            for (AcFichajesHorasTotalesDTO acFichajesHorasTotalesDTO : listaHorasTotales) {
                acFichajesHorasTotalesDTO.setFechaInicio(fechaInicio);
                acFichajesHorasTotalesDTO.setFechaFin(fechaFin);
                EmEmpleados e = empleadosService.findEmpleadoByIdCia(acFichajesHorasTotalesDTO.getIdCiaEmpleado());
                acFichajesHorasTotalesDTO.setNombreCompleto(e.getNombre() + " " + e.getPrimerApellido() + " " + e.getSegundoApellido() + " - " + e.getEmail());
                empleadoYOficina.put(e.getIdCiaEmpleado(), e.getIdOficina());
                tiposOficina.add(e.getIdOficina());

                //OPCIÓN TUPLA - Para extraer fecha de inicio y fin de cada período de vacaciones y poder comprobar los días
                // correspondientes del mes desglosado.
                tuplaFechas = iaImputacionesHorasRepository.fechasPeriodoVacaciones(fechaInicio, fechaFin, acFichajesHorasTotalesDTO.getIdCiaEmpleado());
                tuplaObservacion = acFichajesRepository.obtenerObservacionesPorEmpleadosYRangoTupla(acFichajesHorasTotalesDTO.getIdCiaEmpleado(), fechaInicio, fechaFin);

                tuplaHistorico = acHorasTotalesRepository.obtenerRegistroHistrico(acFichajesHorasTotalesDTO.getIdCiaEmpleado(), fechaInicio, fechaFin);
                tuplaDescansoObservacion = acHorasTotalesRepository.obtenerDescansoObservacionesPorEmpleadoYRango(acFichajesHorasTotalesDTO.getIdCiaEmpleado(), fechaInicio, fechaFin);
                Map<LocalDate, String> observacionesMap = new HashMap<>();
                for (Tuple t : tuplaObservacion) {
                    LocalDate fechaTupla = LocalDate.ofInstant(t.get(0, Date.class).toInstant(),  ZoneId.systemDefault());
                    observacionesMap.put(fechaTupla, t.get(1, String.class));
                }

                Map<LocalDate, String> descansoObservacionesMap = new HashMap<>();
                for (Tuple t : tuplaDescansoObservacion) {
                    LocalDate fechaTupla = LocalDate.ofInstant(t.get(0, Date.class).toInstant(), ZoneId.systemDefault());
                    descansoObservacionesMap.put(fechaTupla, t.get(1, String.class));
                }

                Map<LocalDate, Integer> historicoFechasMap = new HashMap<>();
                for (Tuple t : tuplaHistorico) {
                    LocalDate fechaLocal = ((java.sql.Date) t.get(0, Date.class)).toLocalDate();
                    historicoFechasMap.put(fechaLocal, t.get(1, Integer.class));
                }

                List<Date> listaVacacionesDesdeTupla = new ArrayList<>();

                if (!observacionesMap.isEmpty()) {
                    observacionesPorEmpleado.put(acFichajesHorasTotalesDTO.getIdCiaEmpleado(), observacionesMap);
                }

                if (!historicoFechasMap.isEmpty()) {
                    historicoPorEmpleado.put(acFichajesHorasTotalesDTO.getIdCiaEmpleado(), historicoFechasMap);
                }

                if (!descansoObservacionesMap.isEmpty()) {
                    descansoObservacionesPorEmpleado.put(acFichajesHorasTotalesDTO.getIdCiaEmpleado(), descansoObservacionesMap);
                }

                for(Tuple t: tuplaFechas){
                    LocalDate inicio = ((java.sql.Date) t.get(0, Date.class)).toLocalDate();
                    LocalDate rectificarInicio = inicio.isBefore(fechaInicioLocal) ? fechaInicioLocal: inicio;
                    LocalDate fin = ((java.sql.Date) t.get(1, Date.class)).toLocalDate();
                    LocalDate rectificarFin = fin.isAfter(fechaFinLocal) ? fechaFinLocal: fin;

                    for(LocalDate d = rectificarInicio; !d.isAfter(rectificarFin); d = d.plusDays(1)){
                        listaVacacionesDesdeTupla.add(java.sql.Date.valueOf(d));
                    }
                }
                vacacionesPorEmpleado.put(acFichajesHorasTotalesDTO.getIdCiaEmpleado(), listaVacacionesDesdeTupla);
            }

            List<java.sql.Date> diasMesCompleto = new ArrayList<>();
            for(LocalDate d = fechaInicioLocal; !d.isAfter(fechaFinLocal); d = d.plusDays(1)){
                diasMesCompleto.add(java.sql.Date.valueOf(d));
            }

            List<CtOficinas> oficinas = oficinasRepository.getEmployeesOffices();
            Map<Integer, Map<LocalDate, Integer>> oficinaFechasPorId = new HashMap<>();

            for (CtOficinas oficina : oficinas) {
                Map<LocalDate, Integer> oficinaFecha = new HashMap<>();

                for (java.sql.Date dia : diasMesCompleto) {
                    LocalDate fecha = dia.toLocalDate();
                    Integer tipoDia = empleadosRepository.getIdTipoDiaNativa(dia, oficina.getIdOficina());
                    if (tipoDia != null) {
                        oficinaFecha.put(fecha, tipoDia);
                    }
                }
                oficinaFechasPorId.put(oficina.getIdOficina(), oficinaFecha);
            }

            mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, listaHorasTotales);
            mapaAuxiliar.put("vacaciones", vacacionesPorEmpleado);
            mapaAuxiliar.put("empleadoYOficina", empleadoYOficina);
            mapaAuxiliar.put("oficinas", oficinaFechasPorId);
            mapaAuxiliar.put("observaciones", observacionesPorEmpleado);
            mapaAuxiliar.put("descansoObservaciones", descansoObservacionesPorEmpleado);
            mapaAuxiliar.put("historico", historicoPorEmpleado);

        } catch (IntranetException e) {
            e.printStackTrace();
        }

        // MMMM en DateTimeFormatter devuelve el nombre completo del mes.
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMMM", new Locale("es", "ES"));
        String mesMayus = "";
        if(fechaInicioLocal!=null){
            String mes = fechaInicioLocal.format(dtf);
            mesMayus = mes.substring(0,1).toUpperCase() + mes.substring(1);
        }


        response.setHeader(Constants.CONTENT_DISPOSITION, "attachment; filename=\"DesgloseMensualFichajes_" + mesMayus + "_" + fechaInicioLocal.getYear() + ".xlsx\"");
        return new ModelAndView(consultaHorasTotalesMesCompletoExcelView, mapaAuxiliar);

    }

    /**
     * Metodo que devuelve un Excel de las tablas vistas en front
     *
     * @param fichajesPorEmpleado El mapa de fichajes por empleado que convertir a excel
     * @param fechaInicio         Fecha de inicio para la busqueda
     * @param fechaFin            Fecha de fin para la busqueda
     * @param response            El response donde se metera el excel
     * @return El ModelAndView del excel
     */
    @Override
    public ModelAndView getConsultaExcel(List<Pair<Pair<Integer, String>, List<AcFichajes>>> fichajesPorEmpleado, Date fechaInicio, Date fechaFin, HttpServletResponse response) throws IntranetException {
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        List<Date> listaFechas = new ArrayList<>();
        listaFechas.add(fechaInicio);
        listaFechas.add(fechaFin);
        if (fichajesPorEmpleado.isEmpty()) {
            List<EmEmpleados> empleadosList = empleadosService.getAllEmployees(true, FichajesConstants.FICHAJES_LITERAL);

            mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, empleadosList);
        } else {
            mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, fichajesPorEmpleado);
        }
        mapaAuxiliar.put(FichajesConstants.FECHA_INPUT, listaFechas);
        response.setHeader(Constants.CONTENT_DISPOSITION, "attachment; filename=\"fichajesPorEmpleado.xlsx\"");
        return new ModelAndView(consultaFichajesExcelView, mapaAuxiliar);
    }

    private void validateList(List<Integer> idList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (idList != null && ValidationUtils.hasRepeatedElements(idList)) {
            log.error(LogConstants.LOG_LIST_REPEAT_ITEMS,userLoggedIn,IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.REPEATED_EMPLOYEES_IDS);
        }
    }

    private void validateDatesParameters(Date fechaInicio, Date fechaFin) throws IntranetException {

        String user = SecurityUtils.getCurrentUserLogin();

        if (fechaInicio == null || fechaFin == null) {
            log.error(LogConstants.LOG_DATE_NOT_NULL, user,
                    fechaInicio, fechaFin, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_SERCH_PARAMETERS);
        }

        ZoneId zone = ZoneId.systemDefault();

        LocalDate start = (fechaInicio instanceof java.sql.Date)
                ? ((java.sql.Date) fechaInicio).toLocalDate()
                : fechaInicio.toInstant().atZone(zone).toLocalDate();

        LocalDate end = (fechaFin instanceof java.sql.Date)
                ? ((java.sql.Date) fechaFin).toLocalDate()
                : fechaFin.toInstant().atZone(zone).toLocalDate();

        LocalDate today = LocalDate.now(zone);

        if (start.isAfter(today)) {
            log.error(LogConstants.LOG_START_DATE, user,
                    fechaInicio, fechaFin, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_ACTUAL);
        }

        if (start.isAfter(end)) {
            log.error(LogConstants.LOG_START_DATE2, user,
                    fechaInicio, fechaFin, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL);
        }
    }

//    @Override
//    public AcFichajes getLastConnectionByType(Integer idCiaEmpleado, Integer connectionType) throws IntranetException {
//        List<AcFichajes> fichajes;
//
//        if (connectionType == 1 || connectionType == 2) {
//            fichajes = acFichajesRepository.obtenerUltimaHoraDelDia(idCiaEmpleado);
//        } else {
//            fichajes = acFichajesRepository.obtenerPrimerFichajeDelDia(idCiaEmpleado, connectionType);
//        }
//
//        if (fichajes != null && !fichajes.isEmpty()) {
//            return fichajes.get(0);
//        } else {
//            return null;
//        }
//    }


    @Override
    public AcFichajes getLastConnectionByType(Integer idCiaEmpleado, Integer connectionType) throws IntranetException {
        List<AcFichajes> fichajes;

        if (connectionType == 1 || connectionType == 2) {
            fichajes = acFichajesRepository.obtenerUltimaHoraDelDia(idCiaEmpleado);
        } else {
            // Para 0 (conexión), devuelve la PRIMERA del día
            fichajes = acFichajesRepository.obtenerPrimerFichajeDelDia(idCiaEmpleado, connectionType);
        }

        return (fichajes != null && !fichajes.isEmpty()) ? fichajes.get(0) : null;
    }

    @Override
    public List<Object[]> getEntradasSalidasSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado)
            throws IntranetException {

        validateDatesParameters(fechaInicio, fechaFin);
        empleadosService.findEmpleadoByIdCia(idCiaEmpleado);

        return acFichajesRepository.findEntradasSalidasSemana(
                idCiaEmpleado,
                new java.sql.Date(fechaInicio.getTime()),
                new java.sql.Date(fechaFin.getTime())
        );
    }


    @Override
    public List<Object[]> getHorasTotalesSemana(java.sql.Date fechaInicio,
                                                java.sql.Date fechaFin,
                                                Integer idCiaEmpleado) throws IntranetException {
        try {
            return horasTotalesRepository.findHorasTotalesSemana(idCiaEmpleado, fechaInicio, fechaFin);
        } catch (Exception e) {
            throw new IntranetException(ErroresEnum.UNKNOWN_INTERNAL_ERROR, e);
        }
    }

    @Override
    @Transactional
    public void guardarFichajesSemanaMisFichajes(Integer idCiaEmpleado,
                                                 List<AcFichajesDTO> diasSemana) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        Integer idUsuarioActual = SecurityUtils.getCurrentUser().getUid();

        log.info("MIS_FICHAJES - guardarFichajesSemana - empleado {}, dias {}",
                idCiaEmpleado, diasSemana.size());

        Set<LocalDate> diasConCambios = new HashSet<>();

        for (AcFichajesDTO dia : diasSemana) {

            log.info("DIA {} entrada={} salida={} descansoManual={} obs='{}'",
                    dia.getFecha(), dia.getHoraEntrada(), dia.getHoraSalida(),
                    dia.getDescansoManual(), dia.getObservaciones());

            java.sql.Date fecha = dia.getFecha();

            // Traemos fichajes del día para comparar extremos
            List<AcFichajes> existentes = acFichajesRepository
                    .findFichajesDiaMisFichajes(idCiaEmpleado, fecha);

            AcFichajes baseEntrada = getPrimeraEntradaDia(existentes);
            AcFichajes baseSalida  = getUltimaSalidaDia(existentes);

            boolean entradaCambiada = haCambiadoHoraRespectoExtremo(dia.getHoraEntrada(), baseEntrada);
            boolean salidaCambiada  = haCambiadoHoraRespectoExtremo(dia.getHoraSalida(), baseSalida);

            // ==========================
            // DESCANSO: validar rango y detectar cambio real comparando contra BBDD
            // ==========================
            Long descansoSec = dia.getDescansoManual(); // viene en segundos
            boolean descansoCambiado = false;

            if (descansoSec != null && (descansoSec < 0 || descansoSec > 86400L)) {
                log.error("MIS_FICHAJES - descanso manual inválido para empleado {} fecha {} valor={}",
                        idCiaEmpleado, fecha, descansoSec);
                throw new IntranetException(ErroresEnum.INVALID_REST_TIME);
            }

            AcFichajesHorasTotales htExistente = acHorasTotalesRepository
                    .findByIdCiaEmpleadoAndFechaJornada(idCiaEmpleado, fecha)
                    .orElse(null);

            Integer descansoAnterior = (htExistente != null) ? htExistente.getDescansoManual() : null;
            Integer descansoNuevo = (descansoSec != null) ? Math.toIntExact(descansoSec) : null;

            if (descansoSec != null) {
                descansoCambiado = !Objects.equals(descansoAnterior, descansoNuevo);
            }

            // ==========================
            // Justificación obligatoria si modificas algo EXISTENTE
            // ==========================
            boolean requiereJustificacion =
                    entradaCambiada ||
                    salidaCambiada ||
                    (descansoCambiado && descansoAnterior != null);

            if (requiereJustificacion &&
                (dia.getObservaciones() == null || dia.getObservaciones().isBlank())) {

                log.error("MIS_FICHAJES - falta justificación para fecha {} empleado {}",
                        fecha, idCiaEmpleado);
                throw new IntranetException(ErroresEnum.MISSING_JUSTIFICATION);
            }

            boolean huboOperacionEnDia = false;

            // ==========================
            // ENTRADA
            // ==========================
            if (dia.getHoraEntrada() != null && !dia.getHoraEntrada().isBlank()) {

                Date nuevaEntrada = combinarFechaYHora(fecha, dia.getHoraEntrada());

                if (baseEntrada != null && entradaCambiada) {
                    log.info("MIS_FICHAJES - modificando ENTRADA extrema - idFichaje {}",
                            baseEntrada.getIdFichaje());

                    guardarEnHistoricoYActualizar(
                            baseEntrada,
                            nuevaEntrada,
                            dia.getObservaciones(),
                            idUsuarioActual,
                            6
                    );
                    huboOperacionEnDia = true;

                } else if (baseEntrada == null) {
                    log.info("MIS_FICHAJES - alta manual ENTRADA (no existía extrema para el día)");

                    upsertFichajeManualDia(
                            idCiaEmpleado,
                            fecha,
                            dia.getHoraEntrada(),
                            dia.getObservaciones(),
                            6,
                            null
                    );
                    huboOperacionEnDia = true;
                }
            }

            // ==========================
            // SALIDA
            // ==========================
            if (dia.getHoraSalida() != null && !dia.getHoraSalida().isBlank()) {

                Date nuevaSalida = combinarFechaYHora(fecha, dia.getHoraSalida());

                if (baseSalida != null && salidaCambiada) {
                    log.info("MIS_FICHAJES - modificando SALIDA extrema - idFichaje {}",
                            baseSalida.getIdFichaje());

                    guardarEnHistoricoYActualizar(
                            baseSalida,
                            nuevaSalida,
                            dia.getObservaciones(),
                            idUsuarioActual,
                            7
                    );
                    huboOperacionEnDia = true;

                } else if (baseSalida == null) {
                    log.info("MIS_FICHAJES - alta manual SALIDA (no existía extrema para el día)");

                    upsertFichajeManualDia(
                            idCiaEmpleado,
                            fecha,
                            dia.getHoraSalida(),
                            dia.getObservaciones(),
                            7,
                            null
                    );
                    huboOperacionEnDia = true;
                }
            }

            // ==========================
            // DESCANSO MANUAL
            // ==========================
            if (descansoSec != null) {
                Optional<AcFichajesHorasTotales> htOpt =
                        acHorasTotalesRepository.findByIdCiaEmpleadoAndFechaJornada(idCiaEmpleado, fecha);

                AcFichajesHorasTotales ht;
                Integer descansoActualBD = null;

                if (htOpt.isPresent()) {
                    ht = htOpt.get();
                    descansoActualBD = ht.getDescansoManual();
                } else {
                    ht = new AcFichajesHorasTotales();
                    ht.setIdCiaEmpleado(idCiaEmpleado);
                    ht.setFechaJornada(fecha);
                    ht.setTiempoTotal(0);
                }

                Integer nuevoDescanso = Math.toIntExact(descansoSec);

                if (!Objects.equals(descansoActualBD, nuevoDescanso)) {
                    log.info("MIS_FICHAJES - guardando descanso manual para empleado {} fecha {}. Anterior={}, Nuevo={}",
                            idCiaEmpleado, fecha, descansoActualBD, nuevoDescanso);

                    // SOLO si ya existía: es modificación -> guardar estado anterior en histórico
                    if (htOpt.isPresent()) {
                        fichajesCron.guardarHorasTotalesEnHistorico(ht);
                    }

                    ht.setDescansoManual(nuevoDescanso);

                    if (dia.getObservaciones() != null && !dia.getObservaciones().isBlank()) {
                        ht.setDescansoObservaciones(dia.getObservaciones());
                    }

                    acHorasTotalesRepository.save(ht);
                    huboOperacionEnDia = true;
                }
            }

            // Si para este día hemos dado de alta o modificado algo, lo añadimos al set
            if (huboOperacionEnDia) {
                diasConCambios.add(fecha.toLocalDate());
            }
        }

        // ==========================
        // RECÁLCULO DE HORAS TOTALES
        // ==========================
        for (LocalDate fecha : diasConCambios) {
            try {
                log.info("MIS_FICHAJES - recalculando horas totales para empleado {} día {}",
                        idCiaEmpleado, fecha);
                fichajesCron.recalcularHorasTotalesDiaManual(idCiaEmpleado, fecha);
            } catch (Exception e) {
                log.error("MIS_FICHAJES - error recalculando horas totales para empleado {} día {}: {}",
                        idCiaEmpleado, fecha, e.getMessage(), e);
                throw new IntranetException(ErroresEnum.UNKNOWN_INTERNAL_ERROR, e);
            }
        }

        log.info("MIS_FICHAJES - guardarFichajesSemana OK - empleado {}", idCiaEmpleado);
    }
    /**
     * Devuelve el primer fichaje de ENTRADA del día:
     * tipoFichaje ∈ {0, 6}, mínimo horaFichaje.
     */
    private AcFichajes getPrimeraEntradaDia(List<AcFichajes> fichajesDia) {
        return fichajesDia.stream()
                .filter(f -> {
                    int t = f.getAcTipoFichaje().getTipoFichaje();
                    return t == 0 || t == 6;
                })
                .min(Comparator.comparing(AcFichajes::getHoraFichaje))
                .orElse(null);
    }

    /**
     * Devuelve el último fichaje de SALIDA del día:
     * tipoFichaje ∈ {1, 3, 7}, máximo horaFichaje.
     */
    private AcFichajes getUltimaSalidaDia(List<AcFichajes> fichajesDia) {
        return fichajesDia.stream()
                .filter(f -> {
                    int t = f.getAcTipoFichaje().getTipoFichaje();
                    return t == 1 || t == 3 || t == 7;
                })
                .max(Comparator.comparing(AcFichajes::getHoraFichaje))
                .orElse(null);
    }


    /**
     * Determina si, para este día, estamos modificando fichajes ya existentes
     * (y por tanto debemos exigir observaciones).
     */
    private boolean requiereObservaciones(AcFichajesDTO dia,
                                          java.sql.Date fecha,
                                          AcFichajes baseEntrada,
                                          AcFichajes baseSalida) {

        // Si la entrada que el usuario envía no coincide con la que se mostraba antes
        // (primer 0/6 del día), es una modificación y requiere observaciones.
        if (haCambiadoHora(dia.getHoraEntrada(), baseEntrada, fecha)) {
            return true;
        }

        // Si la salida que el usuario envía no coincide con la que se mostraba antes
        // (último 1/3/7 del día), también requiere observaciones.
        if (haCambiadoHora(dia.getHoraSalida(), baseSalida, fecha)) {
            return true;
        }

        // Si no está cambiando nada que ya existiera, no requiere justificación
        return false;
    }


    /**
     * Devuelve true si para una hora (entrada o salida) se está modificando
     * algo que ya había guardado.
     *
     * Casos:
     *  - No había fichaje manual y ahora se informa → alta manual → NO requiere obs.
     *  - Había fichaje manual y ahora se cambia la hora → modificación → SÍ requiere obs.
     *  - Había fichaje manual y ahora se deja vacío → lo consideramos modificación → SÍ requiere obs.
     *  - Había fichaje manual y se manda la misma hora → sin cambios → NO requiere obs.
     */
    private boolean haCambiadoHora(String nuevaHoraStr,
                                   AcFichajes existente,
                                   java.sql.Date fecha) {

        if (existente == null) {
            return false;
        }

        if (nuevaHoraStr == null || nuevaHoraStr.isBlank()) {
            return true;
        }

        Date nuevaFechaHora = combinarFechaYHora(fecha, nuevaHoraStr);

        return !nuevaFechaHora.equals(existente.getHoraFichaje());
    }

    /**
     * Inserta o actualiza un fichaje manual (procedencia 5, tipo 6 o 7).
     * - Si no existe fichaje de ese tipo para ese día → INSERT (alta manual).
     *      Rellenamos: FechaAltaUsuario, IdCiaUsuarioAlta.
     * - Si existe → UPDATE (modificación).
     *      Rellenamos: FechaModiUsuario, IdCiaUsuarioModi.
     * En ambos casos guardamos Observaciones (si viene informada).
     * Los triggers seguirán funcionando, pero ya no dependemos de ellos.
     */
    private void upsertFichajeManualDia(Integer idCiaEmpleado,
                                        java.sql.Date fecha,
                                        String horaStr,
                                        String observaciones,
                                        int tipoFichaje,
                                        AcFichajes existente) throws IntranetException {

        Date fechaHora = combinarFechaYHora(fecha, horaStr);
        Integer idCiaUsuarioActual = SecurityUtils.getCurrentUser().getUid();

        if (existente == null) {
            AcFichajes nuevo = new AcFichajes();
            nuevo.setIdCiaEmpleado(idCiaEmpleado);

            AcTipoProcedencia procedencia = new AcTipoProcedencia();
            procedencia.setIdProcedencia(5);
            nuevo.setAcTipoProcedencia(procedencia);

            AcTipoFichaje tipo = new AcTipoFichaje();
            tipo.setTipoFichaje(tipoFichaje);
            nuevo.setAcTipoFichaje(tipo);

            nuevo.setHoraFichaje(fechaHora);
            nuevo.setObservaciones(observaciones);

            nuevo.setFechaAltaUsuario(new Date());
            nuevo.setIdCiaUsuarioAlta(idCiaUsuarioActual);

            acFichajesRepository.save(nuevo);
        } else {
            existente.setHoraFichaje(fechaHora);
            if (observaciones != null && !observaciones.isBlank()) {
                existente.setObservaciones(observaciones);
            }

            existente.setFechaModiUsuario(new Date());
            existente.setIdCiaUsuarioModi(idCiaUsuarioActual);

            acFichajesRepository.save(existente);
        }
    }



    /**
     * Convierte (fecha, "HH:mm") a java.util.Date en la zona horaria del servidor.
     */
    private Date combinarFechaYHora(java.sql.Date fecha, String horaStr) {
        LocalDate ld = fecha.toLocalDate();
        LocalTime lt = LocalTime.parse(horaStr);
        ZonedDateTime zdt = ZonedDateTime.of(ld, lt, ZoneId.systemDefault());
        return Date.from(zdt.toInstant());
    }

    /**
     * Devuelve true si debemos guardar (INSERT o UPDATE) este fichaje:
     *  - No existía fichaje de ese tipo y ahora sí hay hora → INSERT.
     *  - Existía fichaje y la hora ha cambiado → UPDATE.
     *  - Si existía y la hora es la misma → NO guardar.
     *  - Si no hay hora informada → NO guardar (no tratamos borrados aquí).
     */
    private boolean debeGuardarHora(String nuevaHoraStr,
                                    AcFichajes existente,
                                    java.sql.Date fecha) {

        if (nuevaHoraStr == null || nuevaHoraStr.isBlank()) {
            return false;
        }

        if (existente == null) {
            return true;
        }

        Date nuevaFechaHora = combinarFechaYHora(fecha, nuevaHoraStr);
        return !nuevaFechaHora.equals(existente.getHoraFichaje());
    }

    /**
     * Guarda el estado anterior de un fichaje en AC_FICHAJES_H
     * y ACTUALIZA el propio registro en AC_FICHAJES:
     *
     *  - En AC_FICHAJES_H se guarda SIEMPRE una nueva fila con los valores antiguos
     *    (procedencia y tipo originales, hora original, etc.), manteniendo el idFichaje original.
     *  - En AC_FICHAJES el registro pasa a ser manual: idProcedencia = 5 y
     *    tipoFichaje = nuevoTipoFichaje (6 entrada manual, 7 salida manual),
     *    con la nueva hora y, si viene, nuevas observaciones.
     */
    private void guardarEnHistoricoYActualizar(AcFichajes existente,
                                               Date nuevaHora,
                                               String observacionesNueva,
                                               Integer idUsuarioActual,
                                               int nuevoTipoFichaje) {

        // 1) Insertar SIEMPRE una nueva fila en histórico con el estado ANTERIOR
        AcFichajesH hist = new AcFichajesH();

        // idHistorico se autogenera, NO se toca
        hist.setIdFichaje(existente.getIdFichaje());  // referencia al registro original de AC_FICHAJES

        hist.setIdCiaEmpleado(existente.getIdCiaEmpleado());
        hist.setTipoFichaje(existente.getAcTipoFichaje().getTipoFichaje());
        hist.setIdProcedencia(existente.getAcTipoProcedencia().getIdProcedencia());
        hist.setHoraFichaje(existente.getHoraFichaje());
        hist.setTarjeta(existente.getTarjeta());
        hist.setObservaciones(existente.getObservaciones());
        hist.setFechaAltaUsuario(existente.getFechaAltaUsuario());
        hist.setIdCiaUsuarioAlta(existente.getIdCiaUsuarioAlta());
        hist.setFechaModiUsuario(existente.getFechaModiUsuario());
        hist.setIdCiaUsuarioModi(existente.getIdCiaUsuarioModi());

        acFichajesHRepository.save(hist);

        // 2) Actualizar el registro actual en AC_FICHAJES (pasa a ser manual)
        AcTipoProcedencia nuevaProc = new AcTipoProcedencia();
        nuevaProc.setIdProcedencia(5);            // procedencia: fichaje manual
        existente.setAcTipoProcedencia(nuevaProc);

        AcTipoFichaje nuevoTipo = new AcTipoFichaje();
        nuevoTipo.setTipoFichaje(nuevoTipoFichaje);  // 6 = entrada manual, 7 = salida manual
        existente.setAcTipoFichaje(nuevoTipo);

        existente.setHoraFichaje(nuevaHora);

        if (observacionesNueva != null && !observacionesNueva.isBlank()) {
            existente.setObservaciones(observacionesNueva);
        }

        existente.setFechaModiUsuario(new Date());
        existente.setIdCiaUsuarioModi(idUsuarioActual);

        acFichajesRepository.save(existente);
    }



    /**
     * Devuelve true si la hora enviada desde el front es distinta
     * de la que se mostraba como extremo en ese día (baseEntrada/baseSalida).
     *
     * - Si no había fichaje extremo (base == null) → es alta nueva → NO se considera "cambio".
     * - Si había fichaje y ahora la hora viene vacía → lo consideramos cambio.
     * - Si había fichaje y la hora cambia (comparando solo HH:mm, ignorando segundos) → cambio.
     */
    private boolean haCambiadoHoraRespectoExtremo(String nuevaHoraStr,
                                                  AcFichajes extremoDia) {

        // No había fichaje que se mostrara en el front → lo que ponga el usuario es alta nueva, no "modificación"
        if (extremoDia == null) {
            return false;
        }

        // Antes había hora, ahora la borran → lo consideramos cambio
        if (nuevaHoraStr == null || nuevaHoraStr.isBlank()) {
            return true;
        }

        // Comparamos solo por HH:mm, ignorando segundos de la hora almacenada
        LocalTime nueva = LocalTime.parse(nuevaHoraStr); // formato "HH:mm"
        LocalTime actual = extremoDia.getHoraFichaje().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
                .withSecond(0)
                .withNano(0);

        return !nueva.equals(actual);
    }

    @Override
    public List<Object[]> getDescansosManualesSemana(java.sql.Date fechaInicio,
                                                     java.sql.Date fechaFin,
                                                     Integer idCiaEmpleado) throws IntranetException {
        try {
            // (Opcional pero recomendable) validar rango y existencia empleado
            validateDatesParameters(fechaInicio, fechaFin);
            empleadosService.findEmpleadoByIdCia(idCiaEmpleado);

            // Llamada al repo NUEVO
            return horasTotalesRepository.findDescansosManualesSemana(
                    idCiaEmpleado,
                    fechaInicio,
                    fechaFin
            );

            // Si usas el native:
            // return horasTotalesRepository.findDescansosManualesSemanaNative(idCiaEmpleado, fechaInicio, fechaFin);

        } catch (IntranetException e) {
            throw e;
        } catch (Exception e) {
            throw new IntranetException(ErroresEnum.UNKNOWN_INTERNAL_ERROR, e);
        }
    }


}

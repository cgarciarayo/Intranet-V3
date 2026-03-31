package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.FichaProyectoDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.entity.rentabilidad.RtPlanning;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.*;
import es.futurespace.intranet.repository.rentabilidad.PlanningRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.empleados.EmpleadosUtil;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.proyectos.ProyectosUtil;
import lombok.Data;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.mail.MessagingException;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.Constants.USER_LOGGED;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;
import static es.futurespace.intranet.utils.enums.EstadosProyectoEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Data
@Service
@Log4j2
@EnableScheduling
public class ProyectoServiceImpl implements ProyectoService {

    private final Integer PlActivo = 1;
    private final Integer PlAntiguo = 2;
    private final Integer empleado = 0;

    private final EquiposTrabajoRepository equiposTrabajoRepository;

    private final EmpleadosRepository empleadosRepository;

    private final ProyectoRepository proyectoRepository;

    private final EquiposTrabajoService equiposTrabajoService;

    private final OfertasRepository ofertasRepository;

    private final ValidadoresService validadoresService;

    private final ValidadoresRepository validadoresRepository;

    private final ClienteRepository clienteRepository;

    private final PedidoRepository pedidoRepository;

    private final EmailService emailService;

    private final RolesEmpleadoRepository rolesEmpleadoRepository;

    private final RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    private final IaImputacionesProyectosRepository imputacionesProyectosRepository;

    private final IaImputacionesHorasRepository imputacionesHorasRepository;

    private final PlanningRepository planningRepository;

    private final UnidadEjecucionRepository unidadEjecucionRepository;


    @Autowired
    public ProyectoServiceImpl(EquiposTrabajoRepository equiposTrabajoRepository,
                               EmpleadosRepository empleadosRepository, ProyectoRepository proyectoRepository,
                               EquiposTrabajoService equiposTrabajoService,
                               OfertasRepository ofertasRepository,
                               ValidadoresService validadoresService, ValidadoresRepository validadoresRepository, ClienteRepository clienteRepository,
                               PedidoRepository pedidoRepository,
                               EmailService emailService, RolesEmpleadoRepository rolesEmpleadoRepository, RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository,
                               IaImputacionesProyectosRepository imputacionesProyectosRepository, IaImputacionesHorasRepository imputacionesHorasRepository,
                               PlanningRepository planningRepository, UnidadEjecucionRepository unidadEjecucionRepository) {
        super();
        this.proyectoRepository = proyectoRepository;
        this.equiposTrabajoRepository = equiposTrabajoRepository;
        this.equiposTrabajoService = equiposTrabajoService;
        this.empleadosRepository = empleadosRepository;
        this.ofertasRepository = ofertasRepository;
        this.validadoresService = validadoresService;
        this.validadoresRepository = validadoresRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.emailService = emailService;
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;

        this.rtEstadosRentabilidadRepository = rtEstadosRentabilidadRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.planningRepository = planningRepository;
        this.unidadEjecucionRepository = unidadEjecucionRepository;
    }

    /**
     * Método para inicializar y obtener un ProyectosDTO, si se indica un idProyecto se incluye la información del
     * proyecto y si el campo se indica a null, se devuelve un objeto inicializado pero sin información para ser
     * utilizado en el formulario de alta de proyecto
     *
     * @param idProyecto  id del proyecto
     * @param usserLogged usuario que esta realizando la operación
     * @return el objeto ProyectosDTO generado
     */
    public ProyectosDTO getProyectoDTO(Integer idProyecto, String usserLogged) throws IntranetException {

        if (idProyecto == null) {
            throw new IntranetException(PROJECT_ID_IS_NULL);
        }
        log.info(LogConstants.LOG_PROYECTO_CODE, usserLogged, idProyecto);

        ProyectosDTO proyectosDTO = new ProyectosDTO();

        //Datos del proyecto
        PrProyectos pr = proyectoRepository.findProyectoById(idProyecto);
        proyectosDTO.setProyecto(ProyectosUtil.generarFichaProyectoDTODesdePrProyectos(pr));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String fechaFormateada = sdf.format(pr.getFechaAlta());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate fecha = LocalDate.parse(fechaFormateada, formatter);

        Date fechaDate = Date.valueOf(fecha);

        proyectosDTO.setFechaAlta(fechaDate);
        //Responsables y validadores
        List<PrValidadores> validadoresList = validadoresService.getValidadoresByIdProyecto(idProyecto, usserLogged);
        proyectosDTO.setValidadores(new ArrayList<>());
        for (PrValidadores validador : validadoresList) {
            proyectosDTO.getValidadores().add(empleadosRepository.findByIdCiaEmpleadoLimited(
                    validador.getIdCiaEmpleado()));
        }

        // Empleados equipo de trabajo
        List<EmpleadoEquipoDTO> empleadosEquipo = new ArrayList<>();
        List<PrEquiposTrabajo> result = equiposTrabajoRepository.getEquiposTrabajoById(pr.getIdProyecto());
        for (PrEquiposTrabajo et : result) {
            //if (et.getEmpleado().getFechaBajaCia() == null) {//Comprobación de que el empleado no ha sido dado de baja
            empleadosEquipo.add(EmpleadosUtil.generarEmpleadoEquipoDTODesdePrEquiposTrabajo(et));
            //}
        }

        /****************************************************************************************************
         * Modificación: Se comprueba si el RT está en el Equipo de Trabajo, ya que existía                 *
         * una casuística en la que al cambiar el PL y asignar el nuevo PL como RT, este se quedaba vacio.  *
         * Si se guardó el Proyecto así, Equipos de Trabajo llegará vacío.                                  *
         ****************************************************************************************************/

        if(empleadosEquipo.isEmpty() && pr.getIdCiaRT() != null)
        {
            List<EmEmpleados> rt = empleadosRepository.findByIdCiaEmpl(pr.getIdCiaRT());
            EmpleadoEquipoDTO em_rt2 = EmpleadosUtil.generarEmpleadoEquipoDTODesdeEmEmpleados(rt.get(0));
            empleadosEquipo.add(em_rt2);
        }

        proyectosDTO.setEmpleadosEquipo(empleadosEquipo);

        //Documentación
        List<PrOfertas> ofertas = ofertasRepository.findByProyecto(pr.getIdProyecto());

        proyectosDTO.setOfertas(ofertas);
        proyectosDTO.setPedidos(pedidoRepository.findActiveByIdProLimited(pr.getIdProyecto()));

        return proyectosDTO;
    }

    public List<PrEquiposTrabajo> getEquipoDeTrabajoProyecto( Integer idProyecto) throws IntranetException{
        if (idProyecto == null) {
            throw new IntranetException(PROJECT_ID_IS_NULL);
        }
        log.info(LogConstants.LOG_PROYECTO_CODE, SecurityUtils.getCurrentUserUidCia(), idProyecto);
        PrProyectos pr = proyectoRepository.findProyectoById(idProyecto);

        List<EmpleadoEquipoDTO> empleadosEquipo = new ArrayList<>();
        List<PrEquiposTrabajo> result = equiposTrabajoRepository.getEquiposTrabajoById(pr.getIdProyecto());
        for (PrEquiposTrabajo et : result) {
            if (et.getEmpleado().getFechaBajaCia() == null) {//Comprobación de que el empleado no ha sido dado de baja
                empleadosEquipo.add(EmpleadosUtil.generarEmpleadoEquipoDTODesdePrEquiposTrabajo(et));
            }
        }
        return result;
    }

    /**
     * Método para inicializar y obtener un ProyectosDTO, si se indica un idProyecto se incluye la información del
     * proyecto y si el campo se indica a null, se devuelve un objeto inicializado pero sin información para ser
     * utilizado en el formulario de alta de proyecto
     *
     * @param idProyecto  id del proyecto
     * @param usserLogged usuario que esta realizando la operación
     * @return el objeto ProyectosDTO generado
     */
    public PrProyectos getProyectoInfoIA(Integer idProyecto, String usserLogged) throws IntranetException {
        if (idProyecto == null)
            throw new IntranetException(PROJECT_ID_IS_NULL);
        log.info(LogConstants.LOG_PROYECTO_CODE, usserLogged, idProyecto);
        return proyectoRepository.findProyectoInfoIAById(idProyecto);
    }

    @Override
    public PrProyectos updateFechaBaja(Integer idProyecto) throws IntranetException {

        if (idProyecto == null) {
            throw new IntranetException(PROJECT_ID_IS_NULL);
        }else{
            PrProyectos proyecto = proyectoRepository.findByIDProyecto(idProyecto);
            Date fechaBaja = Date.valueOf(LocalDate.now());
            proyecto.setFechaBaja(fechaBaja);
            // Añadir usuario cia
            proyecto = proyectoRepository.save(proyecto);
            return proyecto;
        }
    }

    @Override
    public PrProyectos borrarFechaBaja(Integer idProyecto) throws IntranetException {

        if (idProyecto == null) {
            throw new IntranetException(PROJECT_ID_IS_NULL);
        }else{
            PrProyectos proyecto = proyectoRepository.findByIDProyecto(idProyecto);
            proyecto.setFechaBaja(null);
            // Añadir usuario cia
            proyecto = proyectoRepository.save(proyecto);
            return proyecto;
        }
    }

    /**
     * Método que realiza un guardado previo en la tabla PR_PROYECTOS necesario para
     * las pestañas de Planning y Seguimiento, para conseguir después el "idProyecto".
     * @param proyectosDTO
     * @param pasarActivdad
     * @param migrarImputaciones
     * @return
     * @throws IntranetException
     */
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class, isolation = Isolation.SERIALIZABLE)
    @Override
    public Integer transparentSave(ProyectosDTO proyectosDTO, Boolean pasarActivdad, Boolean migrarImputaciones) throws IntranetException {
        if (proyectosDTO == null || proyectosDTO.getProyecto() == null) {
            log.error("ProyectosDTO o su contenido proyecto está nulo");
            //throw new IntranetException("ProyectoDTO o su proyecto contenido está nulo");
        }

        if(proyectosDTO.getProyecto().getIdProyectoPadre()==0){
            proyectosDTO.getProyecto().setNombreProyectoPadre("FUTURESPACE");
        }

        //String nombreProyectoPadre = proyectosDTO.getProyecto().getIdProyectoPadre() + " - " + proyectosDTO.getProyecto().getNombreProyectoPadre();


        Integer currentUserId = SecurityUtils.getCurrentUserUidCia();
        PrProyectos proyecto = ProyectosUtil.generarPrProyectoDesdeFichaProyectoDTO(proyectosDTO.getProyecto());
        proyecto.setIdCiaUsuarioAlta(currentUserId);

        //Trim para eliminar espacios delante o detrás en el nombre del proyecto durante la creación
        proyectosDTO.getProyecto().setNombre(proyectosDTO.getProyecto().getNombre().trim());
        proyecto.setNombre(proyecto.getNombre().trim());

        Integer idProyectoComprobacionExiste = 0;
        Integer idProyecto;
        Integer idP;
        idProyectoComprobacionExiste = proyectoRepository.findIdsProyectoByNombre(proyectosDTO.getProyecto().getNombre());

        if(idProyectoComprobacionExiste == null){
            proyectoRepository.saveAndFlush(proyecto);
            idProyecto = proyectoRepository.findIdsProyectoByNombre(proyectosDTO.getProyecto().getNombre());
            idP = idProyecto;
        }
        else{
            idProyecto = idProyectoComprobacionExiste;
        }

        return idProyecto;
    }

    public boolean comprobarSumaOferta(Integer idProyectoPadre, Integer idProyecto, BigDecimal valorOferta){

        boolean sumaValida = false;

        if(idProyecto==0){
            idProyectoPadre = 0;
        }

        if(valorOferta == null){
            valorOferta = BigDecimal.valueOf(0);
        }
        if(idProyectoPadre!=0){

            List<PrProyectos> proyectosHijo = proyectoRepository.getProyectosHijosCompletos(idProyectoPadre);
            List<Integer> idsHijos = new ArrayList<>();
            for(PrProyectos hijo : proyectosHijo){
                if(!Objects.equals(hijo.getIdProyecto(), idProyecto)){
                    idsHijos.add(hijo.getIdProyecto());
                }
            }

            BigDecimal valorOfertaPadre = BigDecimal.valueOf(0);
            if(rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyectoPadre)==null){
                valorOfertaPadre = BigDecimal.valueOf(0);
            }else{
                valorOfertaPadre = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyectoPadre).getValorOferta();
            }

            if(valorOferta.compareTo(valorOfertaPadre)<=0){
                BigDecimal sumaValoresOferta = BigDecimal.ZERO;
                sumaValoresOferta = sumaValoresOferta.add(valorOferta);

                for(Integer idHijo: idsHijos){
                    if(rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idHijo)!=null){
                        sumaValoresOferta = sumaValoresOferta.add(rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idHijo).getValorOferta());
                    }
                }

                if(sumaValoresOferta.compareTo(valorOfertaPadre)<=0){
                    sumaValida = true;
                }else{
                    sumaValida = false;
                }
            }else{
                sumaValida = false;
            }
        }

        if(idProyectoPadre==0){
            sumaValida=true;
        }

        return sumaValida;
    }

    public boolean comprobarFechaImputaciones21(Date fechaInicio, Date fechaFin, Integer idProyectoPadre){

        boolean fechaValida = false;
        List<IaImputacionesProyectos> imputacionesPadre = imputacionesProyectosRepository.
                getImputacionesActividadDesarolloProducto(idProyectoPadre);

        if(!imputacionesPadre.isEmpty()){
            fechaInicio = Date.valueOf(fechaInicio.toLocalDate());
            fechaFin = Date.valueOf(fechaFin.toLocalDate());

            Date primeraImputacion = imputacionesHorasRepository.fechaMinimaActividad21(idProyectoPadre);
            Date ultimaImputacion = imputacionesHorasRepository.fechaMaximaActividad21(idProyectoPadre);

            if((primeraImputacion.after(fechaInicio) || primeraImputacion.equals(fechaInicio)) &&
                    (ultimaImputacion.before(fechaFin) || ultimaImputacion.equals(fechaFin))){

                fechaValida=true;
            }
        }else{
            fechaValida= true;
        }

        return fechaValida;
    }

    /**
     * Crea un nuevo proyecto a partir de los datos proporcionados en el DTO de proyectos, aplicando
     * lógicas específicas para la migración de imputaciones y la gestión de actividades de desarrollo.
     * Este método asegura la correcta asignación de responsables y la validación de equipos de trabajo,
     * manteniendo la integridad y coherencia de los datos a través de transacciones controladas.
     *
     * @param proyectosDTO Contiene la información del proyecto a crear, incluyendo validadores y equipos.
     * @param pasarActivdad Indica si las actividades de desarrollo del producto del proyecto padre deben transferirse al hijo.
     * @param migrarImputaciones Indica si las imputaciones del proyecto padre deben ser migradas al nuevo proyecto.
     * @return ProyectosDTO con identificadores actualizados y listas de entidades relacionadas limpias.
     * @throws IntranetException Si el DTO del proyecto es nulo o si falta información esencial del proyecto.
     * @throws MessagingException Si ocurre un error durante el procesamiento que involucre operaciones de mensajería.
     *
     * Detalles de implementación:
     * - Valida la información del proyecto utilizando 'validateProject'.
     * - Crea y asigna responsables técnicos y comerciales al nuevo proyecto.
     * - Si 'migrarImputaciones' es verdadero, migra las imputaciones del padre al hijo y luego elimina
     *   las imputaciones originales del padre para evitar duplicidades y mantener la consistencia de los datos.
     * - Si 'pasarActivdad' es verdadero, actualiza las actividades de desarrollo del producto asociadas al proyecto.
     * - Limpia y actualiza las listas de validadores, pedidos, ofertas y equipos de trabajo en el DTO para reflejar el nuevo estado.
     *
     * Uso de transacciones:
     * - Este método utiliza @Transactional para asegurar que todas las operaciones dentro del método sean parte de una transacción coherente.
     *   Cualquier excepción resultará en un rollback, excepto las excepciones de tipo MessagingException.
     * - La transacción está configurada con un nivel de aislamiento SERIALIZABLE, asegurando la integridad de los datos en entornos concurrentes.
     */

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class, isolation = Isolation.SERIALIZABLE)
    @Override
    public ProyectosDTO createProyectoDTO(ProyectosDTO proyectosDTO, Boolean pasarActivdad, Boolean migrarImputaciones) throws IntranetException, MessagingException {
        if (proyectosDTO == null || proyectosDTO.getProyecto() == null) {
            log.error("ProyectosDTO o su contenido proyecto está nulo");
            throw new IntranetException("ProyectoDTO o su proyecto contenido está nulo");
        }

        Integer currentUserId = SecurityUtils.getCurrentUserUidCia();
        validateProject(proyectosDTO);
        PrProyectos proyecto = ProyectosUtil.generarPrProyectoDesdeFichaProyectoDTO(proyectosDTO.getProyecto());
        proyecto.setIdCiaUsuarioAlta(currentUserId);

        //Trim para eliminar espacios delante o detrás en el nombre del proyecto durante la creación
        proyectosDTO.getProyecto().setNombre(proyectosDTO.getProyecto().getNombre().trim());
        proyecto.setNombre(proyecto.getNombre().trim());

        this.validateResponsableComercial(proyecto);

        if (proyectosDTO.getValidadores() != null) {
            this.validateResponsableTecnico(proyecto);
            validadoresService.validateValidadores(proyectosDTO.getValidadores(), proyectosDTO.getProyecto().getIdProyecto());
            equiposTrabajoService.validateEquiposTrabajo(proyectosDTO.getEmpleadosEquipo(), proyecto);
        }
        PrProyectos parentProject = proyectoRepository.getProyectoById(proyecto.getIdProyectoPadre());
        /*if (parentProject.getIdProyecto() != 0 && proyectoRepository.checkIdPadre(parentProject.getIdProyecto())){
            log.error("El padre del proyecto ya tiene un hijo");
            throw new IntranetException("El padre del proyecto ya tiene un hijo, se debe asignar a éste o al proyecto 0");
        }*/

        if(proyecto.getIdProyectoPadre() == 0){
            migrarImputaciones=false;
        }
        PrProyectos proyectoCreado = proyectoRepository.saveAndFlush(proyecto);


        if(parentProject.getIdProyecto() == 0){
            proyectoCreado.setIdProyectoPadre(0);
        }
        /*else if (parentProject.getIdProyectoPadre() == 0) {
            proyectoCreado.setIdProyectoPadre(parentProject.getIdProyecto());

        }*/

        for(EmpleadoEquipoDTO empleadoEquipoDTOS : proyectosDTO.getEmpleadosEquipo()) {
            if(empleadoEquipoDTOS.getEstado()==3){
                empleadoEquipoDTOS.setEstado(1);
            }
        }

        validadoresService.saveValidadoresForNewProject(proyectosDTO.getValidadores(), proyectoCreado.getIdProyecto());
        equiposTrabajoService.saveEquipoTrabajo(proyectosDTO.getEmpleadosEquipo(), proyectoCreado.getIdProyecto());

        proyectosDTO.setValidadores(new ArrayList<>());
        proyectosDTO.setPedidos(new ArrayList<>());
        proyectosDTO.setOfertas(new ArrayList<>());
        proyectosDTO.setEmpleadosEquipo(new ArrayList<>());

        Date fechaFinNueva = proyecto.getFechaFin();
        for(EmpleadoEquipoDTO empleadoEquipoDTOS : proyectosDTO.getEmpleadosEquipo()) {
            equiposTrabajoRepository.updateEstado(PlActivo, empleadoEquipoDTOS.getIdCiaEmpleado(), proyecto.getIdProyecto());
            equiposTrabajoRepository.updateFechaFinEquipoTrabajo(fechaFinNueva, empleadoEquipoDTOS.getIdCiaEmpleado(), proyecto.getIdProyecto());
        }

        if (proyectoCreado.getIdProyectoPadre()!=0 && proyectoCreado.getIdProyectoPadre()!=null && migrarImputaciones) {
            migrateProjectImputations(proyectoCreado.getIdProyectoPadre(), proyectoCreado.getIdProyecto(), currentUserId);
            proyectoCreado.setIdProyectoPadre(proyecto.getIdProyectoPadre());
        }

        if (pasarActivdad) {
            List<IaImputacionesProyectos> ias = imputacionesProyectosRepository.getImputacionesActividadDesarolloProducto(proyectoCreado.getIdProyectoPadre());
            for (IaImputacionesProyectos ia : ias) {
                imputacionesProyectosRepository.updateActividadDesarrolloProductoProyectoPadre(ia.getIdImputacionProyecto(), proyectoCreado.getIdProyecto());
                imputacionesProyectosRepository.delete(ia);
            }
        }

        return proyectosDTO;

    }

    private void migrateProjectImputations(Integer idProyectoPadre, Integer idProyectoNuevo, Integer currentUserId) {
        List<IaImputacionesProyectos> imputacionesPadre = imputacionesProyectosRepository.
                getImputacionesActividadDesarolloProducto(idProyectoPadre);
        for (IaImputacionesProyectos imputacionPadre : imputacionesPadre) {
            IaImputacionesProyectos nuevaImputacionProyecto = createNewImputationProject(imputacionPadre, idProyectoNuevo, currentUserId);
            imputacionesProyectosRepository.save(nuevaImputacionProyecto);
            imputacionesProyectosRepository.updateObservacionesMigracion(nuevaImputacionProyecto.getIdImputacionProyecto(),
                    Constants.HORAS_MIGRADAS + idProyectoPadre);

            List<IaImputacionesHoras> horasPadre = imputacionesHorasRepository.findByImputacionProyectoId(imputacionPadre.getIdImputacionProyecto());
            for (IaImputacionesHoras horaPadre : horasPadre) {
                IaImputacionesHoras nuevaHora = createNewImputationHour(horaPadre, nuevaImputacionProyecto.getIdImputacionProyecto(), currentUserId);
                imputacionesHorasRepository.save(nuevaHora);
                imputacionesHorasRepository.delete(horaPadre);
            }

        }
    }

    private IaImputacionesHoras createNewImputationHour(IaImputacionesHoras parentHour, Integer newImputationProjectId, Integer userId) {
        IaImputacionesHoras newHour = new IaImputacionesHoras();
        newHour.setIdImputacionProyecto(newImputationProjectId);
        newHour.setFechaImputacion(parentHour.getFechaImputacion());
        newHour.setHorasImputadas(parentHour.getHorasImputadas());
        newHour.setIdCiaUsuarioAlta(userId);
        return newHour;
    }

    private IaImputacionesProyectos createNewImputationProject(IaImputacionesProyectos parentImputation, Integer newProjectId, Integer currentUserId) {
        IaImputacionesProyectos newImputationProject = new IaImputacionesProyectos();
        newImputationProject.setProyectoId(newProjectId);
        newImputationProject.setIdPeriodoImputacion(parentImputation.getIdPeriodoImputacion());
        newImputationProject.setIdTipoActividad(parentImputation.getIdTipoActividad());
        newImputationProject.setIdEstadoImputacion(parentImputation.getIdEstadoImputacion());
        newImputationProject.setObservaciones(parentImputation.getObservaciones());
        newImputationProject.setIdCiaValidador(parentImputation.getIdCiaValidador());
        newImputationProject.setIdCiaUsuarioAlta(currentUserId);
        return newImputationProject;
    }



    @Override
    public List<IaImputacionesProyectos> pasarActividadDesarrolloProyectoHijo(Integer idProyectoPadre){
        List<IaImputacionesProyectos> ias;
        ias = imputacionesProyectosRepository.getImputacionesActividadDesarolloProducto(idProyectoPadre);
        return ias;
    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public List<ProyectosDTO> createProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_PROYECTOS_CREADOS, userLoggedIn);

        for (ProyectosDTO proyectosDTO : proyectosDTOList) {
            try {
                //Datos del proyecto
                validateProject(proyectosDTO);
                PrProyectos proyecto = ProyectosUtil.generarPrProyectoDesdeFichaProyectoDTO(proyectosDTO.getProyecto());
                proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                //Validar responsables y validadores
                this.validateResponsableComercial(proyecto);
                if (proyectosDTO.getValidadores() != null) {
                    this.validateResponsableTecnico(proyecto);
                    validadoresService.validateValidadores(proyectosDTO.getValidadores(), proyectosDTO.getProyecto().getIdProyecto());

                } else {
                    log.error(LogConstants.LOG_VALIDAR_LIST, userLoggedIn);
                    throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
                }

                // Guardar proyecto
                PrProyectos proyectoCreado = proyectoRepository.saveAndFlush(proyecto);

                //Guardar Responsables y validadores
                validadoresService.saveValidadoresForNewProject(proyectosDTO.getValidadores(),
                        proyectoCreado.getIdProyecto());

                //Guardad equipo de trabajo
                equiposTrabajoService.saveEquipoTrabajo(proyectosDTO.getEmpleadosEquipo(), proyectoCreado.getIdProyecto());

                proyectosDTO.setValidadores(new ArrayList<>());
                proyectosDTO.setPedidos(new ArrayList<>());
                proyectosDTO.setOfertas(new ArrayList<>());
                proyectosDTO.setEquiposTrabajo(new ArrayList<>());

                // Enviar correo a PL(RT) y RC
                Optional<EmEmpleados> responsableTecnicoOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                if (responsableTecnicoOptional.isPresent()) {
                    emailService.avisoPL(userLoggedIn, responsableTecnicoOptional.get(), proyectoCreado);
                }
                Optional<EmEmpleados> responsableComercialOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                if (responsableComercialOptional.isPresent()) {
                    emailService.avisoPL(userLoggedIn, responsableComercialOptional.get(), proyectoCreado);
                }
            } catch (Exception e) {
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                throw new IntranetException(e);
            }
        }
        return proyectosDTOList;
    }

    /**
     * Método que devuelve una lista con las fechas de la
     * primera y la última imputación de un Proyecto.
     * @param idProyecto
     * @return fechasRangoImputaciones
     */
    public List<java.util.Date> comprobarImputacionesProyecto(Integer idProyecto) {
        try {
            List<java.util.Date> imputaciones = imputacionesHorasRepository.findFechasImputacion(idProyecto);
            List<java.util.Date> fechasRangoImputaciones = new ArrayList<>();

            if(imputaciones.size() == 0)
            {
                fechasRangoImputaciones = new ArrayList<>();
            }
            else
            {
                java.util.Date primeraImputacion = Collections.min(imputaciones);
                java.util.Date ultimaImputacion = Collections.max(imputaciones);

                fechasRangoImputaciones.add(primeraImputacion);
                fechasRangoImputaciones.add(ultimaImputacion);
            }
            return fechasRangoImputaciones; //Se devuelve una lista con la fecha de la primera y de la última imputación.

        } catch (Exception e) {
            throw e;
        }
    }

    /**
     * Método que devuelve las fechas del comienzo y del
     * final de la Planning de un Proyecto.
     * @param idProyecto
     * @return mesesRangoPlanning
     */
    public List<java.util.Date> comprobarMesesPlanning(Integer idProyecto) {
        try {
            List<Object[]> meses = planningRepository.findMesesPlanning(idProyecto);
            List<java.util.Date> mesesRangoPlanning = new ArrayList<>();

            if(meses.size() == 0)
            {
                mesesRangoPlanning = new ArrayList<>();
            }
            else
            {
                Object[] minMax = meses.get(0);

                Date fechaMasAntigua = (Date) minMax[0];
                Date fechaMasNueva = (Date) minMax[1];
                java.util.Date primerMes = fechaMasAntigua;
                java.util.Date ultimoMes = fechaMasNueva;

                mesesRangoPlanning.add(primerMes);
                mesesRangoPlanning.add(ultimoMes);
            }
            return mesesRangoPlanning; //Se devuelve una lista con el primer mes y el último.

        } catch (Exception e) {
            throw e;
        }
    }

    public boolean comprobarValoresPlanning(Integer idProyecto, Date fechaInicio, Date fechaFin){
        Date inicioProyecto = Date.valueOf(fechaInicio.toLocalDate().withDayOfMonth(1));
        Date finProyecto = Date.valueOf(fechaFin.toLocalDate().withDayOfMonth(1));
        boolean valoresSobrantes = true;

        List<Object[]> mesesSobrantes = planningRepository.findMesesPlanningSobrantes(idProyecto, inicioProyecto, finProyecto);
        log.info(mesesSobrantes);

        List<Double> valoresPlanningSobrantes = planningRepository.findValoresPlanningSobrantes(idProyecto, inicioProyecto, finProyecto);
        log.info(valoresPlanningSobrantes);

        //List<Double> valoresEjecucionesSobrantes = planningRepository.findValoresEjecucionesSobrantes(idProyecto, inicioProyecto, finProyecto);

        if(valoresPlanningSobrantes.isEmpty()){
            valoresSobrantes = false;
        }else{
            valoresSobrantes = true;
        }
        return valoresSobrantes;
    }

    public boolean comprobarValoresEjecuciones(Integer idProyecto, Date fechaInicio, Date fechaFin){
        Date inicioProyecto = Date.valueOf(fechaInicio.toLocalDate().withDayOfMonth(1));
        Date finProyecto = Date.valueOf(fechaFin.toLocalDate().withDayOfMonth(1));
        boolean valoresSobrantes = false;

        List<java.util.Date> imputaciones = imputacionesHorasRepository.findFechasImputacion(idProyecto);
        List<java.util.Date> imputaciones2 = new ArrayList<>();
        if(!imputaciones.isEmpty()){
            imputaciones2.add(Collections.min(imputaciones));
            imputaciones2.add(Collections.max(imputaciones));

            if(imputaciones2.get(0).before(fechaInicio) || imputaciones2.get(1).after(fechaFin)){
                valoresSobrantes = true;
            }
        }
        /*for(java.util.Date imputacion: imputaciones2){
            if(imputacion.before(inicioProyecto) || imputacion.after(finProyecto)){
                valoresSobrantes = false;
                break;
            }
        }/*

        /*List<Object[]> mesesSobrantes = planningRepository.findMesesPlanningSobrantes(idProyecto, inicioProyecto, finProyecto);
        log.info(mesesSobrantes);

        List<Double> valoresEjecucionesSobrantes = planningRepository.findValoresEjecucionesSobrantes(idProyecto, inicioProyecto, finProyecto);*/

        //valoresSobrantes = !valoresEjecucionesSobrantes.isEmpty();
        return valoresSobrantes;
    }

    public void eliminarRegistrosPlanningFueraFecha(Integer idProyecto, Date fechaInicio, Date fechaFin){

        Date inicioProyecto = Date.valueOf(fechaInicio.toLocalDate().withDayOfMonth(1));
        Date finProyecto = Date.valueOf(fechaFin.toLocalDate().withDayOfMonth(1));

        planningRepository.deletePlanningRowsOutOfNewDate(idProyecto, inicioProyecto, finProyecto);
        planningRepository.deleteEjecucionesRowsOutOfNewDate(idProyecto, inicioProyecto, finProyecto);
        planningRepository.deleteEjecucionesRentRowsOutOfNewDate(idProyecto, inicioProyecto, finProyecto);
    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public ProyectosDTO updateProyectoDTO(Integer idProyecto, ProyectosDTO proyectosDTO) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        //Lista de roles del empleado
        List<Integer> rolesUser = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(SecurityUtils.getCurrentUserUidCia());

        log.info(LogConstants.LOG_UPDATEPROYECTO, userLoggedIn);

        try {
            validateProject(proyectosDTO);
            if (idProyecto == null) {
                throw new IntranetException(PROJECT_ID_IS_NULL);
            }


            PrProyectos proyecto = ProyectosUtil.generarPrProyectoDesdeFichaProyectoDTO(proyectosDTO.getProyecto());
            proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            //Trim para eliminar espacios delante o detrás en el nombre del proyecto durante la edición
            //tras el Transparent Save
            proyectosDTO.getProyecto().setNombre(proyectosDTO.getProyecto().getNombre().trim());
            proyecto.setNombre(proyecto.getNombre().trim());

            PrProyectos proyectoBeforeUpdate = proyectoRepository.getProyectoById(proyecto.getIdProyecto());

            LocalDate localDateFechaFinAntigua= proyectoBeforeUpdate.getFechaFin().toLocalDate();
            LocalDate localDateFechafinNueva= proyecto.getFechaFin().toLocalDate();


            /*if(proyectoBeforeUpdate.getFechaGarantia() != null) {
                LocalDate localDateFechaGarantia = proyectoBeforeUpdate.getFechaGarantia().toLocalDate();
                Long diferenciaFechaFin = ChronoUnit.DAYS.between(localDateFechaFinAntigua, localDateFechafinNueva);
                LocalDate resultDate = localDateFechaGarantia.plusDays(diferenciaFechaFin);
                Date nuevaFechaGarantia = Date.valueOf(resultDate);

                if(diferenciaFechaFin != 0) {
                    proyectoRepository.updateFechaGarantia(proyecto.getIdProyecto(), nuevaFechaGarantia);
                }
            }*/

            //Validar responsables y validadores
            Integer idCiaCurrentRt = proyectoRepository.getProyectoById(idProyecto).getIdCiaRT();
            Integer idCiaCurrentRc = proyectoRepository.getProyectoById(idProyecto).getIdCiaRC();
            Integer idCiaCurrentSegundoRt = proyectoRepository.getProyectoById(idProyecto).getIdCiaSegundoRT();

            this.validateResponsableComercial(proyecto);
            if (proyectosDTO.getValidadores() != null) {
                this.validateResponsableTecnico(proyecto);
                validadoresService.validateValidadores(proyectosDTO.getValidadores(), idProyecto);
                equiposTrabajoService.validateEquiposTrabajo(proyectosDTO.getEmpleadosEquipo(), proyecto);
            } else {
                log.error(LogConstants.LOG_VALIDAR_LIST2, userLoggedIn, idProyecto);
                throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
            }

//            if (!proyectoBeforeUpdate.getIdEstadoProyecto().equals(proyectosDTO.getProyecto().getIdEstadoProyecto())) {
//                // Si el estado del proyecto se cambia a acuerdo compruebo si el valor de la oferta es null
//
//                if (ACUERDO.getIdEstadoProyecto() == proyectosDTO.getProyecto().getIdEstadoProyecto() && (CollectionUtils.isEmpty(proyectosDTO.getOfertas())
//                        && CollectionUtils.isEmpty(proyectosDTO.getPedidos()))) {
//                    log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
//                    throw new IntranetException(OFFER_VALUE_IS_NULL);
//                }
//                // Si el estado del proyecto se cambia a pedido compruebo si el valor de la oferta es null
//                else if (PEDIDO.getIdEstadoProyecto() == proyectosDTO.getProyecto().getIdEstadoProyecto() && (CollectionUtils.isEmpty(proyectosDTO.getOfertas())
//                        || CollectionUtils.isEmpty(proyectosDTO.getPedidos()))) {
//                    log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
//                    throw new IntranetException(OFFER_VALUE_PEDIDO_IS_NULL);
//                }
//            }

            boolean ofertaAceptada = Optional.ofNullable(proyectosDTO.getOfertas())
                    .orElse(Collections.emptyList())
                    .stream()
                    .anyMatch(oferta -> oferta.getIdEstadoOferta() == 1);

            if (!proyectoBeforeUpdate.getIdEstadoProyecto().equals(proyectosDTO.getProyecto().getIdEstadoProyecto())) {
                // Si el estado del proyecto se cambia a ACUERDO, compruebo si el valor de la oferta es null o no aceptada
                if (ACUERDO.getIdEstadoProyecto() == proyectosDTO.getProyecto().getIdEstadoProyecto()) {
                    if (CollectionUtils.isEmpty(proyectosDTO.getOfertas()) && CollectionUtils.isEmpty(proyectosDTO.getPedidos())) {
                        log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                        throw new IntranetException(OFFER_VALUE_IS_NULL);
                    } else {
                        // Verificar si hay una oferta y si el estado de la oferta es "1" (aceptada)
                        if (!CollectionUtils.isEmpty(proyectosDTO.getOfertas())) { // Comprobar si alguna oferta está aceptada
                            if (!ofertaAceptada) {
                                log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                                throw new IntranetException(OFFER_STATUS_MUST_BE_ACCEPTED);
                            }
                        }
                    }
                }             // Si el estado del proyecto se cambia a PEDIDO, compruebo si el valor de la oferta es null o no aceptada
                else if (PEDIDO.getIdEstadoProyecto() == proyectosDTO.getProyecto().getIdEstadoProyecto()) {
                    if (CollectionUtils.isEmpty(proyectosDTO.getOfertas()) || CollectionUtils.isEmpty(proyectosDTO.getPedidos())) {
                        log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                        throw new IntranetException(OFFER_VALUE_PEDIDO_IS_NULL);
                    } else {
                        // Verificar si hay una oferta y si el estado de la oferta es "1" (aceptada)
                        if (!CollectionUtils.isEmpty(proyectosDTO.getOfertas())) {
                             // Comprobar si alguna oferta está aceptada
                            if (!ofertaAceptada) {
                                log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                                throw new IntranetException(OFFER_STATUS_MUST_BE_ACCEPTED);
                            }
                        }
                    }
                }else if (PERDIDA.getIdEstadoProyecto() == proyectosDTO.getProyecto().getIdEstadoProyecto()) {
                    if (CollectionUtils.isEmpty(proyectosDTO.getOfertas())) {
                        log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                        throw new IntranetException(OFFER_VALUE_IS_NULL_CASE_PERDIDA);
                    }else{
                        if(ofertaAceptada) {
                            System.out.println(OFFER_STATUS_IS_ACCEPTED.toString());
                            log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                            throw new IntranetException(OFFER_STATUS_IS_ACCEPTED);
                        }
                    }
                }
            }

            //Verificación de que el proyecto no lo puede mover a un estado anterior un empleado que no sea Admin
            if (!rolesUser.contains(ROLE_ADMIN.getIdRol())) {//En el caso de que no sea Admin
                validarEstadosProyectoAnteriorActual(idProyecto, proyecto, proyectoBeforeUpdate);
            }


            // Inicio de comparación de los datos de entrada con los que ya estaban registrados
            LocalDate proyectoInicioLocal = pasarALocalDate(proyecto.getFechaInicio());
            LocalDate proyectoBeforeInicioLocal = pasarALocalDate(proyectoBeforeUpdate.getFechaInicio());
            boolean cambiosInicio = !Objects.equals(proyectoInicioLocal, proyectoBeforeInicioLocal);

            LocalDate proyectoFinLocal = pasarALocalDate(proyecto.getFechaFin());
            LocalDate proyectoBeforeFinLocal = pasarALocalDate(proyectoBeforeUpdate.getFechaFin());
            boolean cambiosFin = !Objects.equals(proyectoFinLocal, proyectoBeforeFinLocal);

            LocalDate proyectoArranqueLocal = pasarALocalDate(proyecto.getFechaArranqueProyecto());
            LocalDate pbuArranqueLocal = pasarALocalDate(proyectoBeforeUpdate.getFechaArranqueProyecto());
            boolean cambiosArranque = !Objects.equals(proyectoArranqueLocal, pbuArranqueLocal);

            LocalDate proyectoGarantiaLocal = pasarALocalDate(proyecto.getFechaGarantia());
            LocalDate pbuGarantiaLocal = pasarALocalDate(proyectoBeforeUpdate.getFechaGarantia());
            boolean cambiosGarantia = !Objects.equals(proyectoGarantiaLocal, pbuGarantiaLocal);

            boolean hayCambios =
                    cambiosInicio || cambiosFin || cambiosArranque || cambiosGarantia ||
                            !Objects.equals(proyecto.getNombre(), proyectoBeforeUpdate.getNombre()) ||
                            !Objects.equals(proyecto.getIdCliente(), proyectoBeforeUpdate.getIdCliente()) ||
                            !Objects.equals(proyecto.getIdEstadoProyecto(), proyectoBeforeUpdate.getIdEstadoProyecto()) ||
                            !Objects.equals(proyecto.getLugar(), proyectoBeforeUpdate.getLugar()) ||
                            !Objects.equals(proyecto.getIdTipoProyecto(), proyectoBeforeUpdate.getIdTipoProyecto()) ||
                            !Objects.equals(proyecto.getIdTipoDesarrollo(), proyectoBeforeUpdate.getIdTipoDesarrollo()) ||
                            !Objects.equals(proyecto.getIdUnidadEjecucion(), proyectoBeforeUpdate.getIdUnidadEjecucion()) ||
                            !Objects.equals(proyecto.getIdLineasNegocio(), proyectoBeforeUpdate.getIdLineasNegocio()) ||
                            !Objects.equals(proyecto.getIdProyectoPadre(), proyectoBeforeUpdate.getIdProyectoPadre()) ||
                            !Objects.equals(proyecto.getIdTipoGestorDocumental(), proyectoBeforeUpdate.getIdTipoGestorDocumental()) ||
                            !Objects.equals(proyecto.getObservaciones(), proyectoBeforeUpdate.getObservaciones()) ||
                            !Objects.equals(proyecto.getIdCiaRT(), proyectoBeforeUpdate.getIdCiaRT()) ||
                            !Objects.equals(proyecto.getIdCiaSegundoRT(), proyectoBeforeUpdate.getIdCiaSegundoRT()) ||
                            !Objects.equals(proyecto.getIdCiaRC(), proyectoBeforeUpdate.getIdCiaRC()) ||
                            !Objects.equals(proyecto.getIdCompania(), proyectoBeforeUpdate.getIdCompania());

            if(hayCambios){
                //Guardar Proyecto
                proyectoRepository.updateProjectConUsuarioModi(proyecto.getIdProyecto(), proyecto.getNombre(),
                        proyecto.getIdCliente(), proyecto.getIdEstadoProyecto(), proyecto.getLugar(),
                        proyecto.getIdTipoProyecto(), proyecto.getIdTipoDesarrollo(), proyecto.getIdUnidadEjecucion(),
                        proyecto.getIdLineasNegocio(), proyecto.getIdProyectoPadre(), proyecto.getFechaInicio(),
                        proyecto.getFechaFin(), proyecto.getFechaGarantia(), proyecto.getIdTipoGestorDocumental(),
                        proyecto.getObservaciones(), proyecto.getIdCiaRT(), proyecto.getIdCiaSegundoRT(),
                        proyecto.getIdCiaRC(), proyecto.getIdCompania(), proyecto.getFechaArranqueProyecto(),
                        SecurityUtils.getCurrentUserUidCia());

                //proyectoRepository.updateIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia(),proyecto.getIdProyecto());
            }else{
                proyectoRepository.updateProject(proyecto.getIdProyecto(), proyecto.getNombre(),
                        proyecto.getIdCliente(), proyecto.getIdEstadoProyecto(), proyecto.getLugar(),
                        proyecto.getIdTipoProyecto(), proyecto.getIdTipoDesarrollo(), proyecto.getIdUnidadEjecucion(),
                        proyecto.getIdLineasNegocio(), proyecto.getIdProyectoPadre(), proyecto.getFechaInicio(),
                        proyecto.getFechaFin(), proyecto.getFechaGarantia(), proyecto.getIdTipoGestorDocumental(),
                        proyecto.getObservaciones(), proyecto.getIdCiaRT(), proyecto.getIdCiaSegundoRT(),
                        proyecto.getIdCiaRC(), proyecto.getIdCompania(), proyecto.getFechaArranqueProyecto());
            }
            //Fin de comparación de los datos de entrada con los que ya estaban registrados

            //proyectoRepository.updateIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia(),proyecto.getIdProyecto());


//            //Verificación de que el proyecto no lo puede mover a un estado anterior un empleado que no sea Admin
//            if (!rolesUser.contains(ROLE_ADMIN.getIdRol())) {//En el caso de que no sea Admin
//                validarEstadosProyectoAnteriorActual(idProyecto, proyecto, proyectoBeforeUpdate);
//            }
//
//            //Guardar Proyecto
//            //si el usuario no tiene rol de administración, debemos comprobar que documentación se ha subido
//            if (!rolesUser.contains(ROLE_ADMIN.getIdRol())) {
//                comprobarDocumentacion(proyectosDTO, proyecto);
//            }

            //Guardar Responsables y validadores
            validadoresService.updateValidadoresProyecto(proyectosDTO.getValidadores(), idProyecto);

            //Empleados equipo de trabajo

            /******************************************************************************
             * Modificación: se han realizado las modificaciones para que se pueda        *
             * añadir un empleado que ya estaba en el equipo del proyecto pero con        *
             * un nuevo periodo de trabajo. Se comparan dos tablas (idCia antiguos con    *
             * idCia nuevos), y recorriendo la de los antiguos pero con la longitud de    *
             * la de los nuevos, se consiguen únicamente las nuevas tuplas que se han     *
             * añadido desde el formulario.                                               *
             ******************************************************************************/

            DateTimeFormatter formatoEntrada = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            //Recupero Equipo de Base de Datos
            List<PrEquiposTrabajo> equiposTrabajos = equiposTrabajoRepository.findById(idProyecto);
            List<Integer> listaIdsBBDD = new ArrayList<>();

            for(PrEquiposTrabajo p: equiposTrabajos){
                listaIdsBBDD.add(p.getIdEquipoTrabajo());
            }

            //Recupero Empleados DTO
            List<EmpleadoEquipoDTO> empleadosFront = proyectosDTO.getEmpleadosEquipo();
            List<Integer> idsEquipoFront = new ArrayList<>();
            //Formateo las fechas
            for(EmpleadoEquipoDTO e: empleadosFront){
                idsEquipoFront.add(e.getIdEquipoTrabajo());
                if(e.getFechaInicio().charAt(2)=='/'){
                    String fechaInicioFormateada = LocalDate.parse(e.getFechaInicio(), formatoEntrada).toString();
                    e.setFechaInicio(fechaInicioFormateada);
                }

                if(e.getFechaFin().charAt(2)=='/'){
                    String fechaFinFormateada = LocalDate.parse(e.getFechaFin(), formatoEntrada).toString();
                    e.setFechaFin(fechaFinFormateada);
                }
            }

            List<EmpleadoEquipoDTO> empleadosNuevosFront = new ArrayList<>();
            List<EmpleadoEquipoDTO> empleadosPresentes = new ArrayList<>();

            //INICIO ELIMINACIÓN Equipo de Trabajo. Si la lista que viene desde front no tiene un idEquipoTrabajo que sí está en
            //equiposTrabajos, éste se elimina de BBDD.
            for(PrEquiposTrabajo p: equiposTrabajos){
                Integer idIteracionEquipo = p.getIdEquipoTrabajo();
                if(!idsEquipoFront.contains(idIteracionEquipo)){
                    equiposTrabajoRepository.deleteByIdEquipoTrabajo(idIteracionEquipo);
                    
                }
            }
            //FIN ELIMINACIÓN Equipo de Trabajo.

            //INICIO INSERCIÓN Equipo de Trabajo. Creo lista de los nuevos empleados y los envío a creación de equipo de trabajo
            for(EmpleadoEquipoDTO e: empleadosFront){
                if(e.getIdEquipoTrabajo()==null ){
                    empleadosNuevosFront.add(e);
                }
                if(e.getIdEquipoTrabajo()!=null ){
                    empleadosPresentes.add(e);
                }
            }
            if(!empleadosNuevosFront.isEmpty()){
                equiposTrabajoService.saveEquipoTrabajo(empleadosNuevosFront, proyecto.getIdProyecto());
            }
            //FIN INSERCIÓN Equipo de Trabajo.

            //INICIO EDICIÓN Equipo de Trabajo
            for(PrEquiposTrabajo p: equiposTrabajos){
                for(EmpleadoEquipoDTO e: empleadosPresentes){
                    boolean equipoModificado = false;
                    if(Objects.equals(e.getIdEquipoTrabajo(), p.getIdEquipoTrabajo())){
                        if(!Objects.equals(e.getDedicacion(), p.getDedicacion())){
                            p.setDedicacion(e.getDedicacion());
                            equipoModificado = true;
                        }
                        if(!Objects.equals(Date.valueOf(e.getFechaInicio()), p.getFechaInicio())){
                            p.setFechaInicio(Date.valueOf(e.getFechaInicio()));
                            equipoModificado = true;
                        }
                        if(!Objects.equals(Date.valueOf(e.getFechaFin()), p.getFechaFin())){
                            p.setFechaFin(Date.valueOf(e.getFechaFin()));
                            equipoModificado = true;
                        }
                        if(!Objects.equals(e.getEstado(), p.getEstado())){
                            p.setEstado(e.getEstado());
                            equipoModificado = true;
                        }
                        if(equipoModificado){
                            p.setFechaModi(new java.util.Date());
                            p.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
                        }
                    }
                }
            }

            //FIN EDICIÓN Equipo de Trabajo



            //List<PrEquiposTrabajo> copiaEquiposTrabajo = new ArrayList<>();

            /*for(PrEquiposTrabajo p: equiposTrabajos){
                copiaEquiposTrabajo.add(p);
            }/

            /*for(PrEquiposTrabajo p: copiaEquiposTrabajo){
                boolean haCoincidido = false;
                for(EmpleadoEquipoDTO e: empleadosFront){
                    if(Objects.equals(p.getIdCiaEmpleado(), e.getIdCiaEmpleado()) &&
                            !haCoincidido && e.getIdEquipoTrabajo()==null && e.getFechaAlta()==null){
                        e.setIdEquipoTrabajo(p.getIdEquipoTrabajo());
                        e.setFechaAlta(p.getFechaAlta());
                        haCoincidido = true;
                        //copiaEquiposTrabajo.remove(p);
                    }
                }
            }*/

            /*for(EmpleadoEquipoDTO e: empleadosFront){
                if(e.getIdEquipoTrabajo()!=null){
                    for(PrEquiposTrabajo p: equiposTrabajos){
                        if()
                    }
                }
            }*/
            //List<PrEquiposTrabajo> empleadosEntidadFront = new ArrayList<>();

            /*for(EmpleadoEquipoDTO e: empleadosPresentes){
                for(EmpleadoEquipoDTO e2: empleadosNuevosFront){
                    if(Objects.equals(e.getIdCiaEmpleado(), e2.getIdCiaEmpleado())){
                        if(!Objects.equals(e.getDedicacion(), e2.getDedicacion())){
                            if(Date.valueOf(e2.getFechaInicio()).after(Date.valueOf(e.getFechaFin())) ){
                                empleadosEntrantes.add(e2);
                            }
                        }
                    }
                }
            }*/



            List<Integer> idCiaEmpleadosAntiguos = new ArrayList<Integer>();

            for(int i=0; i<equiposTrabajos.size(); i++) //Relleno Antiguos
            {
                idCiaEmpleadosAntiguos.add(equiposTrabajos.get(i).getIdCiaEmpleado());
            }


                /******************************************************************************
                 * Estados posibles de empleado que se reflejan en la BBDD:                   *
                 * 0 => Empleado                                                              *
                 * 1 => Es o ha sido PL                                                       *
                 ******************************************************************************/



            //Gestionar Documentación
            //si el usuario no tiene rol de administración, debemos comprobar que documentación se ha subido
            if (!rolesUser.contains(ROLE_ADMIN.getIdRol())) {
                comprobarDocumentacion(proyectosDTO, proyecto);
            }

            //Enviar correos a los responsables si corresponde,PL
            if (!idCiaCurrentRt.equals(proyectosDTO.getProyecto().getIdCiaRT())) {
                Optional<EmEmpleados> rtOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                if (rtOptional.isPresent()) {
                    emailService.avisoPL(userLoggedIn, rtOptional.get(), proyecto);
                }
            }
            //RC
            if (!idCiaCurrentRc.equals(proyectosDTO.getProyecto().getIdCiaRC())) {
                Optional<EmEmpleados> rcOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRC());
                if (rcOptional.isPresent()) {
                    emailService.avisoRC(userLoggedIn, rcOptional.get(), proyecto);
                }
            }
            //RT
            if (idCiaCurrentSegundoRt!=null && !idCiaCurrentSegundoRt.equals(proyectosDTO.getProyecto().getIdCiaSegundoRT())) {
                Optional<EmEmpleados> rcOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaSegundoRT());
                if (rcOptional.isPresent()) {
                    emailService.avisoSegundoRC(userLoggedIn, rcOptional.get(), proyecto);
                }
            }

            //INICIO MIGRACIÓN DE HORAS EN EDICIÓN

            Integer currentUserId = SecurityUtils.getCurrentUserUidCia();
            boolean pasarActivdad = false;
            List<IaImputacionesProyectos> ias = imputacionesProyectosRepository.getImputacionesActividadDesarolloProducto(proyecto.getIdProyectoPadre());

            if(!ias.isEmpty()){
                if (proyecto.getIdProyectoPadre()!=0 && proyecto.getIdProyectoPadre()!=null) {
                    migrateProjectImputations(proyecto.getIdProyectoPadre(), proyecto.getIdProyecto(), currentUserId);
                    pasarActivdad = true;
                }

                if (pasarActivdad) {
                    for (IaImputacionesProyectos ia : ias) {
                        imputacionesProyectosRepository.updateActividadDesarrolloProductoProyectoPadre(ia.getIdImputacionProyecto(), proyectosDTO.getProyecto().getIdProyecto());
                        imputacionesProyectosRepository.delete(ia);
                    }
                }
            }

            //FIN MIGRACIÓN DE HORAS EN EDICIÓN

            return proyectosDTO;
        }
        catch (IntranetException e){
            throw e;
        }
        catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    private LocalDate pasarALocalDate(java.sql.Date fecha) {
        return (fecha != null) ? fecha.toLocalDate() : null;
    }


    private Date formatString(String fecha) {
        if (fecha == null || fecha.isEmpty()) {
            return null;
        } else {
            DateFormat sourceFormat = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
            try {
                return new Date(sourceFormat.parse(fecha).getTime());
            } catch (ParseException e) {
                e.printStackTrace();
                return null;
            }
        }
    }
    /**
     * Valida que un usuario no administrador solo realice ciertos cambios de estado
     * @param idProyecto id del proyecto
     * @param proyecto proyecto actualizado
     * @param proyectoBeforeUpdate proyecto antes de actualizar
     * @throws IntranetException cuando se realiza un cambio no recogido en la sentencia if
     */
    private static void validarEstadosProyectoAnteriorActual(Integer idProyecto, PrProyectos proyecto, PrProyectos proyectoBeforeUpdate) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        // Validacion de posibles cambios de estado anterior y actual
        if (!proyectoBeforeUpdate.getIdEstadoProyecto().equals(proyecto.getIdEstadoProyecto())
                &&!(
                //Cambio de propuesta a cierre, perdida, pedido o acuerdo
                proyectoBeforeUpdate.getIdEstadoProyecto().equals(PROPUESTA.getIdEstadoProyecto()) && Arrays.asList(CIERRE.getIdEstadoProyecto(),ACUERDO.getIdEstadoProyecto(), PEDIDO.getIdEstadoProyecto(), PERDIDA.getIdEstadoProyecto()).contains(proyecto.getIdEstadoProyecto()) ||
                        // Cambio de Acuerdo a pedido o perdida
                        // La condición comentada se usará en el caso de que en el listado se vuelva a incluir más de un estado.
                        //proyectoBeforeUpdate.getIdEstadoProyecto().equals(ACUERDO.getIdEstadoProyecto()) && Arrays.asList(PEDIDO.getIdEstadoProyecto()).contains(proyecto.getIdEstadoProyecto()))) {
                        proyectoBeforeUpdate.getIdEstadoProyecto().equals(ACUERDO.getIdEstadoProyecto()) && Objects.equals(PEDIDO.getIdEstadoProyecto(), proyecto.getIdEstadoProyecto()))) {
            log.error(LogConstants.LOG_VALIDAR_PROYECTO3, userLoggedIn, idProyecto);
            throw new IntranetException(RESPECT_FLOW_STATE_DIAGRAM);
        }
    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public List<ProyectosDTO> updateProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_UPDATEPROYECTO, userLoggedIn);
        for (ProyectosDTO proyectosDTO : proyectosDTOList) {
            try {
                Integer idProyecto = Optional.ofNullable(
                        proyectosDTO.getProyecto().getIdProyecto()).orElseThrow(() -> new IntranetException(PROJECT_ID_IS_NULL));

                validateProject(proyectosDTO);

                PrProyectos proyecto = ProyectosUtil.generarPrProyectoDesdeFichaProyectoDTO(proyectosDTO.getProyecto());
                proyecto.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                //Validar responsables y validadores

                Integer idCiaCurrentRt = proyectoRepository.getProyectoById(idProyecto).getIdCiaRT();
                Integer idCiaCurrentRc = proyectoRepository.getProyectoById(idProyecto).getIdCiaRC();
                this.validateResponsableComercial(proyecto);
                if (proyectosDTO.getValidadores() != null) {
                    this.validateResponsableTecnico(proyecto);
                    validadoresService.validateValidadores(proyectosDTO.getValidadores(), idProyecto);
                    equiposTrabajoService.validateEquiposTrabajo(proyectosDTO.getEmpleadosEquipo(), proyecto);
                } else {
                    log.error(LogConstants.LOG_VALIDAR_LIST2, userLoggedIn, idProyecto);
                    throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
                }

                RtEstadosRentabilidad estadoRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(proyectosDTO.getProyecto().getIdProyecto());

                // Si el estado del proyecto se cambia a acuerdo compruebo si el valor de la oferta es nulo
                if (estadoRentabilidad == null) {
                    if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO.getIdEstadoProyecto())) {
                        log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                        throw new IntranetException(OFFER_VALUE_IS_NULL);
                    }
                } else if (proyectosDTO.getProyecto().getIdEstadoProyecto().equals(ACUERDO.getIdEstadoProyecto()) && estadoRentabilidad.getValorOferta() == null) {
                    log.error(LogConstants.LOG_VALIDAR_PROYECTO, userLoggedIn, idProyecto);
                    throw new IntranetException(OFFER_VALUE_IS_NULL);
                }

                //Guardar Responsables y validadores
                validadoresService.updateValidadoresProyecto(proyectosDTO.getValidadores(), idProyecto);

                //Empleados equipo de trabajo
                equiposTrabajoService.updateEquipoTrabajo(proyectosDTO.getEmpleadosEquipo(), proyectosDTO.getProyecto().getIdProyecto());

                //Enviar correos a los responsables si corresponde
                if (!idCiaCurrentRt.equals(proyectosDTO.getProyecto().getIdCiaRT())) {
                    Optional<EmEmpleados> rtOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRT());
                    if (rtOptional.isPresent()) {
                        emailService.avisoPL(userLoggedIn, rtOptional.get(), proyecto);
                    }
                }
                if (!idCiaCurrentRc.equals(proyectosDTO.getProyecto().getIdCiaRC())) {
                    Optional<EmEmpleados> rcOptional = empleadosRepository.findByIdCiaEmpleado(proyectosDTO.getProyecto().getIdCiaRC());
                    if (rcOptional.isPresent()) {
                        emailService.avisoRC(userLoggedIn, rcOptional.get(), proyecto);
                    }
                }
            } catch (Exception e) {
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                throw new IntranetException(e);
            }
        }

        return proyectosDTOList;
    }

    /**
     * Método que comprueba si existe documentación en un proyecto y cambia el estado del mismo, si procede
     *
     * @return proyecto con el estado actualizado
     */
    public PrProyectos comprobarDocumentacion(ProyectosDTO pr, PrProyectos proyecto) {
        CtEstadosProyecto estado = new CtEstadosProyecto();
        boolean ofertaAceptada = false;
        if (proyecto.getIdEstadoProyecto().equals(pr.getProyecto().getIdEstadoProyecto())) {

            /********************************************************************************
             * Modificación: el método "isEmpty" daba problemas en la comparación y se      *
             * tuvo que cambiar por null. Al no salir de este método, estaba provocando     *
             * que el RT no se mostrara si no se tenía el rol Admin, y que al adjuntar      *
             * Oferta saliera error. Se cubren tres casos: sin ofertas, con solo            *
             * oferta En Realización, con más de una oferta con alguna en Aceptada.         *
             ********************************************************************************/


            if(pr.getOfertas() != null)
            {
                for (int i=0; i<pr.getOfertas().size(); i++)
                {
                    if(pr.getOfertas().get(i).getIdEstadoOferta().equals(1)) //Estado 1 --> Oferta Aceptada...
                    {
                        ofertaAceptada = true; //...si hay documentos de oferta, se comprueba si hay alguno en Aceptada.
                    }
                }
            }

            if (proyecto.getIdEstadoProyecto().equals(PROPUESTA.getIdEstadoProyecto()) && (ofertaAceptada == true)) {
                if (pr.getPedidos() != null) { //Si hay Oferta Aceptada y además hay Pedido --> De Propuesta a Pedido.
                    estado.setIdEstadoProyecto(PEDIDO.getIdEstadoProyecto());
                    proyecto.setIdEstadoProyecto(PEDIDO.getIdEstadoProyecto());
                } else {                      //Si hay Oferta Aceptada pero no hay Pedido --> De Propuesta a Acuerdo.
                    estado.setIdEstadoProyecto(ACUERDO.getIdEstadoProyecto());
                    proyecto.setIdEstadoProyecto(ACUERDO.getIdEstadoProyecto());
                }
            }                                //Si desde estado Acuerdo, hay Pedido --> De Acuerdo a Pedido.
            if (proyecto.getIdEstadoProyecto().equals(ACUERDO.getIdEstadoProyecto()) && (!pr.getPedidos().isEmpty() || pr.getPedidos().size() != 0)) {
                estado.setIdEstadoProyecto(PEDIDO.getIdEstadoProyecto());
                proyecto.setIdEstadoProyecto(PEDIDO.getIdEstadoProyecto());
            }
        }
        proyecto.setEstadoProyecto(estado);
        return proyecto;
    }

    /**
     * Método para obtener la lista de empleados que pueden ser validadores en un proyecto
     *
     * @return lista con los empleados
     */
    public List<EmEmpleados> getEmpleadosCanBeValidators() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_VALIDAR_LIST_EMPLOYEE, userLoggedIn);
        try {
            return empleadosRepository.findEmpleadosCanBeValidators();
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de ids de los proyectos asociados a un RT
     *
     * @return lista con los ids de los proyectos
     */
    public List<Integer> getProjectsIdsByIdRT(Integer idCiaRT) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS, userLoggedIn, idCiaRT);
        this.checkRTPermissions();
        try {
            return proyectoRepository.findIdsProyectoByRT(idCiaRT);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    public Integer getIdProjectByName(String nombre) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            return proyectoRepository.getIdProjectByName(nombre);
        }catch(Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de ids de los empleados asociados a unos proyectos determinados
     *
     * @return lista con los ids de los empleados
     */
    public List<Integer> getAllEmployeesIdsByProjectsIds(List<Integer> projectsIds) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS2, userLoggedIn, projectsIds);
        this.checkRTPermissions();
        try {
            return equiposTrabajoRepository.getEmpleadosByIdProyectos(projectsIds);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de ids de los empleados asociados a unos proyectos determinados
     *
     * @return lista con los ids de los empleados
     */
    public List<EmEmpleados> getAllEmployeesByProjectsIds(List<Integer> projectsIds) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS2, userLoggedIn, projectsIds);
        this.checkRTPermissions();
        try {
            return equiposTrabajoRepository.getEmployeesByProjectsIds(projectsIds);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de los proyectos asociados a un determinado RT
     *
     * @param idCiaRT id del responsable técnico
     * @return lista con los proyectos
     */
    public List<SelectorProyectosDTO> getAllProjectsByIdRT(Integer idCiaRT) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS4, userLoggedIn, idCiaRT);
        this.checkRTPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectoByRT(idCiaRT);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de los proyectos asociados a un determinado RC
     *
     * @param idCiaRC id del responsable técnico
     * @return lista con los proyectos
     */
    public List<SelectorProyectosDTO> getAllProjectsByIdRC(Integer idCiaRC) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS5, userLoggedIn, idCiaRC);
        this.checkRCPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProjectByRC(idCiaRC);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener la lista de los proyectos pertenecientes a una UE
     *
     * @param idsUE lista con los ids de las UE
     * @return lista con los proyectos
     */
    public List<SelectorProyectosDTO> getAllProjectsByIdsUE(List<Integer> idsUE) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS6, userLoggedIn, idsUE);
        this.checkDirectorPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectoByUE(idsUE);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Método para obtener la lista de los proyectos asociados a un determinado RC
     *
     * @param idCiaValidador id del validador
     * @return lista con los proyectos
     */
    public List<SelectorProyectosDTO> getAllProjectsByIdValidador(Integer idCiaValidador) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS7, userLoggedIn, idCiaValidador);
        this.checkValidatorPermissions();
        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectosByValidator(idCiaValidador);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<SelectorProyectosDTO> getAllProjectsByIdManager(Integer idCiaManager) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_LIST_PROYECTOS8, userLoggedIn, idCiaManager);
        this.checkManagerPermissions();

        try {
            List<PrProyectos> proyectos = proyectoRepository.findProyectosByManager(idCiaManager);
            return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////

    /**
     * Método para validar al empleado elegido como responsable técnico, debe tener rol de PL y no estar dado de baja
     *
     * @param proyecto el objeto del proyecto al que se va a asignar el empleado, con el idCiaRT del nuevo RT asignado
     * @throws IntranetException si no cumple con alguna de las validaciones
     */
    private void validateResponsableTecnico(@NotNull PrProyectos proyecto)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_VALIDAR_LISTA, userLoggedIn, proyecto.getIdProyecto());
        Date currentDate = Date.valueOf(LocalDate.now());

        if (proyecto.getIdCiaRT() != null) {
            EmEmpleados responsableTecnico = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRT())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            if (responsableTecnico.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null) {
                log.error(LogConstants.LOG_EMPLOYEE_CODE, userLoggedIn,
                        responsableTecnico.getIdCiaEmpleado());
                throw new IntranetException(PROJECT_RT_HAS_NO_ROLE);
            } else if (responsableTecnico.getFechaBajaCia() != null && responsableTecnico.getFechaBajaCia().getTime()
                    < currentDate.getTime()) {
                log.error(LogConstants.LOG_EMPLOYEE_CODE2,
                        userLoggedIn, responsableTecnico.getIdCiaEmpleado(), proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_RT_IS_DISCHARGED);
            }
        } else {
            log.error(LogConstants.LOG_ERROR_RT_NULL, userLoggedIn);
            throw new IntranetException(PROJECT_RT_IS_NULL);
        }
    }

    /**
     * Método para validar al empleado elegido como responsable comercial, debe tener rol de RC y no estar dado de baja
     *
     * @param proyecto el objeto del proyecto al que se va a asignar el empleado, con el idCiaRC del nuevo RT asignado
     * @throws IntranetException si no cumple con alguna de las validaciones
     */
    private void validateResponsableComercial(@NotNull PrProyectos proyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_VALIDAR_RC, userLoggedIn, proyecto.getIdProyecto());
        Date currentDate = Date.valueOf(LocalDate.now());

        if (proyecto.getIdCiaRC() != null) {
            EmEmpleados responsableComercial = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRC())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            if (responsableComercial.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null) {
                log.error(LogConstants.LOG_VALIDAR_RC2, userLoggedIn,
                        responsableComercial.getIdCiaEmpleado());
                throw new IntranetException(PROJECT_RC_HAS_NO_ROLE);
            } else if (responsableComercial.getFechaBajaCia() != null && responsableComercial.getFechaBajaCia().getTime()
                    < currentDate.getTime()) {
                log.error(LogConstants.LOG_VALIDAR_RC3,
                        userLoggedIn, responsableComercial.getIdCiaEmpleado(), proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_RC_IS_DISCHARGED);
            }
        } else {
            log.error(LogConstants.LOG_RC_NULL, userLoggedIn);
            throw new IntranetException(PROJECT_RC_IS_NULL);
        }
    }

    public boolean comprobarNombre(String nombre) throws IntranetException{
        boolean nombreValido = false;
        PrProyectos proyecto = proyectoRepository.findProyectoByNombre(nombre);

        if(proyecto==null){
            nombreValido = true;
        }
        return nombreValido;
    }

    private void validateProject(ProyectosDTO proyectosDTO) throws IntranetException {

        FichaProyectoDTO fichaProyectoDTO = proyectosDTO.getProyecto();
        Integer idProyecto = fichaProyectoDTO.getIdProyecto();
        String nombre = fichaProyectoDTO.getNombre();
        Date fechaInicio = fichaProyectoDTO.getFechaInicio();
        Date fechaFin = fichaProyectoDTO.getFechaFin();
        Date fechaGarantia = fichaProyectoDTO.getFechaGarantia();
        Integer idProyectoPadre = fichaProyectoDTO.getIdProyectoPadre();
        Calendar date = Calendar.getInstance();
        Calendar dateAux = Calendar.getInstance();
        dateAux.set(date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DATE), 0, 0, 0);
        java.util.Date now = dateAux.getTime();
        PrProyectos proyectoAux;

        if (idProyecto == null) {
            // Check project not exist already
            proyectoAux = proyectoRepository.findProyectoByNombre(nombre);
            if (proyectoAux != null) {
                log.error(LogConstants.LOG_NOMBRE_PROYECTO,
                        SecurityUtils.getCurrentUserLogin(), proyectoAux.getNombre(), IntranetException.class.getSimpleName());
                throw new IntranetException(PROJECT_ALREADY_EXISTS);
            }

        }

        if (idProyecto != null && idProyecto.equals(idProyectoPadre)) {
            log.error(LogConstants.LOG_FATHER_PROJECT,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(FATHER_PROJECT_NULL);
        }
        if (clienteRepository.findByIdCliente(proyectosDTO.getProyecto().getIdCliente()) == null) {
            log.error(LogConstants.LOG_IDCLIENTE_NOTVALIDE,
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(INVALID_ID_CLIENT);
        }


        //Validación fechas
        if (fechaFin != null) {
            if ((fechaFin.before(now)) && (fechaInicio.getTime() >= now.getTime())) {
                log.error(LogConstants.LOG_VALID_FECHAFIN,
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(INVALID_END_DATENOW);
            }
            if (fechaFin.before(fechaInicio)) {
                log.error(LogConstants.LOG_VALID_FECHAFIN2,
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(INVALID_END_DATE);
            }
        }
        if ((fechaInicio != null && idProyecto == null && fechaFin != null) && fechaInicio.after(fechaFin)) {
            log.error(LogConstants.LOG_VALID_FECHAINICIO,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_INITIAL_DATE);


        }
        if (fechaGarantia != null && fechaFin != null && fechaGarantia.before(fechaFin)) {
            log.error(LogConstants.LOG_VALID_FECHAGARANTIA,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_FINAL_DATE);
        }

        //validateParamLength(proyectosDTO);
        validateReservedNames(proyectosDTO);
    }

    /*
    private void validateParamLength(ProyectosDTO proyectosDTO) throws IntranetException {

        if (proyectosDTO.getProyecto().getNombre() != null && proyectosDTO.getProyecto().getNombre().length() > 125) {
            log.error(LogConstants.LOG_VALID_NOMBRE,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
        if (proyectosDTO.getProyecto().getObservaciones() != null && proyectosDTO.getProyecto().getObservaciones().length() > 300) {
            log.error(LogConstants.LOG_VALID_OBSERVACIONES,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
    }
*/
    private void validateReservedNames(ProyectosDTO proyectosDTO) throws IntranetException {
        final String regex = "^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*$|^(?:CON|PRN|AUX|CLOCK\\$|NUL|COM\\d|LPT\\d|LST|KEYBD\\$|SCREEN\\$|\\$IDLE\\$|CONFIG\\$|\\$Mft|\\$MftMirr|\\$LogFile|\\$Volume|\\$AttrDef|\\$Bitmap|\\$Boot|\\$BadClus|\\$Secure|\\$Upcase|\\$Extend|\\$Quota|\\$ObjId|\\$Reparse|\\$Config|\\$Delete|\\$Repair|\\$Repair\\.log|\\$RmMetadata|\\$Tops|\\$Txf|\\$TxfLog|pagefile\\.sys|\\$Recycle\\.Bin)\\s*\\.+.*$";
        String nombre = proyectosDTO.getProyecto().getNombre();

        final Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        final Matcher matcher = pattern.matcher(nombre);

        if (matcher.find()) {
            log.error(LogConstants.LOG_VALID_NOMBRE3,
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(RESERVED_NAMES);
        }
    }

    /**
     * Método para obtener los proyectos hijos de un proyecto
     */
    @Override
    public List<PrProyectos> getHijos(Integer idProyecto) throws IntranetException {
        log.info(LogConstants.LOG_VALID_PROYECTOSHIJOS, SecurityUtils.getCurrentUserLogin(), idProyecto);
        return proyectoRepository.getProyectosHijosCompletos(idProyecto);
    }

    /**
     * Método para comprobar si el empleado tiene rol de RT o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de RT ni de administrador
     */
    private void checkRTPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_JEFE_PROYECTO.getNombre()))
                && SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_ADMIN.getNombre()))) {
            log.error(LogConstants.LOG_NOT_RT_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el usuario tiene rol de responsable comercial
     **/
    private void checkRCPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_RESP_COMERCIAL.getNombre()))) {
            log.error(LogConstants.LOG_NOT_RC_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de director o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkDirectorPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (SecurityUtils.getCurrentUser().getAuthorities().stream().filter(
                rol -> rol.getAuthority().equals(ROLE_DIRECTOR.getNombre())).findAny().orElse(null) == null
                && SecurityUtils.getCurrentUser().getAuthorities().stream().filter(
                rol -> rol.getAuthority().equals(ROLE_ADMIN.getNombre())).findAny().orElse(null) == null) {
            log.error(LogConstants.LOG_NOT_ADMIN_MAN_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    private void checkValidatorPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_VALIDADOR.getNombre()))
                && SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_ADMIN.getNombre()))) {
            log.error(LogConstants.LOG_NOT_PL_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de manager
     *
     * @throws IntranetException cuando no tiene permisos de manager
     */
    private void checkManagerPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_MANAGER.getNombre()))
                && SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_ADMIN.getNombre()))) {
            log.error(LogConstants.LOG_WITHOUT_MANAGER_OR_ADMIN_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método que se encarga de ver los proyectos que faltan 3 días para su fecha fin
     */
    @Scheduled(cron = "${proyectos.aviso.antesFin}")
    public void avisarProyectosCercanosAFinalizar(){

        log.info(LogConstants.LOG_CRON2, Constants.USER_LOGGED);
        try {
            final LocalDate hoy = LocalDate.now();
            int diasAviso = 3; // valor por defecto
            List<PrProyectos> proyectosActivos = proyectoRepository.getAllProjectsBeforeFinalDate();

            for (PrProyectos proyecto : proyectosActivos) {
                if (proyecto.getIdProyecto() == 0) continue;

                if (proyecto.getFechaFin() != null) {
                    LocalDate fechaFin = proyecto.getFechaFin().toLocalDate();
                    long diasRestantes = ChronoUnit.DAYS.between(hoy, fechaFin);
                    if (diasRestantes == diasAviso) {
                        enviarAvisoFinProyecto(proyecto, (int) diasRestantes);
                    }
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, ProyectosCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
        }

    }



    private void enviarAvisoFinProyecto(PrProyectos proyecto, int diasRestantes) {
        try {
            List<String> destinatarios = new ArrayList<>();
            List<String> cc = new ArrayList<>();

            if (proyecto.getIdCiaRT() != null) {
                empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRT())
                        .map(EmEmpleados::getEmail)
                        .ifPresent(email -> {
                            if(!destinatarios.contains(email)) {
                                destinatarios.add(email);
                            }
                        });
            }

            if (proyecto.getIdCiaSegundoRT() != null) {
                empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaSegundoRT())
                        .map(EmEmpleados::getEmail)
                        .ifPresent(email -> {
                            if(!destinatarios.contains(email)) {
                                destinatarios.add(email);
                            }
                        });
            }

            if (proyecto.getIdCiaRC() != null) {
                empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRC())
                        .map(EmEmpleados::getEmail)
                        .ifPresent(email -> {
                            if(!destinatarios.contains(email)) {
                                cc.add(email);
                            }
                        });
            }

            if (destinatarios.isEmpty()) {
                log.info("Proyecto {} sin destinatarios de aviso (RT/RC/2ºRT vacíos)", proyecto.getIdProyecto());
                return;
            }

            emailService.cronFinalizacionProyecto(USER_LOGGED, destinatarios, cc, proyecto);
            log.info("Enviado aviso de fin para proyecto {} a {}", proyecto.getIdProyecto(), destinatarios);
        } catch (MessagingException me) {
            log.error("Error enviando aviso de fin para proyecto {}: {}", proyecto.getIdProyecto(), me.getMessage(), me);
        } catch (Exception e) {
            log.error("Error general en aviso de fin para proyecto {}: {}", proyecto.getIdProyecto(), e.getMessage(), e);
        }
    }

    /**
     * Método Cron que se lanza todos los días a una hora establecida. El objetico es cambiar los estados a un proyecto
     * si se cumplen ciertas casuísticas. Establece un proyecto como finalizado si está en estado pedido o garantía y ha
     * pasado la fecha de  fínalización o la fecha de garantía del mismo. También lo establece en garantía, si está en
     * estado pedido y ha llegado a la fecha de fin del proyecto.
     */
    @Scheduled(cron = "${proyectos.comprobar.fechaFin}")
    public void setProjectFinalState() {
        log.info(LogConstants.LOG_CRON2, Constants.USER_LOGGED);

        try { //Acceder a todos los proyectos y actualizar
            LocalDate today = LocalDate.now();
            Date sqlToday = Date.valueOf(today);

            //Lista de proyectos activos en estado Pedido y Garantía
            List<PrProyectos> listaProyectos = proyectoRepository.getProjectsByIdEstadoProyecto();

            for (PrProyectos proyecto : listaProyectos) {

                // Se declaran las variables para las posibles casuísticas
                boolean fechaFinExiste = proyecto.getFechaFin() != null;
                boolean fechaGarantiaExiste = proyecto.getFechaGarantia() != null;
                boolean isNotProyecto0 =  proyecto.getIdProyecto() != 0;
                boolean estadoPedido = proyecto.getIdEstadoProyecto() == PEDIDO.getIdEstadoProyecto();
                boolean estadoGarantia = proyecto.getIdEstadoProyecto() == GARANTIA.getIdEstadoProyecto();
                boolean fechaFinGarantiaEquals = proyecto.getFechaFin().equals(proyecto.getFechaGarantia());

                //Finalización proyecto sin fechaGarantía o con fechaFin y garantía igual. De Pedido --> Finalizado (FINALIZADO)
                if(fechaFinExiste && (!fechaGarantiaExiste || fechaFinGarantiaEquals) && estadoPedido
                                                        && isNotProyecto0 && proyecto.getFechaFin().equals(sqlToday)){
                    proyectoRepository.projectStateChange(proyecto.getIdProyecto(), FINALIZADO.getIdEstadoProyecto());
                    log.info(LogConstants.LOG_CRON, Constants.USER_LOGGED);

                // Cambio a estado a Garantía. De Pedido --> Garantía (GARANTIA)
                }else if (fechaFinExiste && fechaGarantiaExiste && !fechaFinGarantiaEquals && estadoPedido
                                                     && isNotProyecto0 && proyecto.getFechaFin().equals(sqlToday)) {
                    proyectoRepository.projectStateChange(proyecto.getIdProyecto(), GARANTIA.getIdEstadoProyecto());
                    log.info(LogConstants.LOG_CRON_GUARANTEE, Constants.USER_LOGGED);

                //Finalización de la fecha de Garantía. De Garantía --> Finalizado (FINALIZADO)
                }else if(fechaGarantiaExiste && estadoGarantia && isNotProyecto0
                                                            && proyecto.getFechaGarantia().equals(sqlToday)){
                    proyectoRepository.projectStateChange(proyecto.getIdProyecto(), FINALIZADO.getIdEstadoProyecto());
                    log.info(LogConstants.LOG_CRON_GUARANTEE_TO_FINALIZE, Constants.USER_LOGGED);

                }
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, ProyectosCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
        }
    }

    /**
     * Método que elimina de PR_PROYECTOS el registro que guarda el "transparentSave" utilizado en
     * Rentabilidad por si se pulsa en Cancelar o Volver.
     * @param idProyecto
     * @throws IntranetException
     */
    public void deleteProyectoVolverCancelar(Integer idProyecto) throws IntranetException {
        try {

            proyectoRepository.deleteProyectoVolverCancelar(idProyecto);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que elimina un empleado del equipo de trabajo del proyecto pasado por parámetro (Eliminar).
     * @param idCiaEmpleado
     * @param idProyecto
     * @throws IntranetException
     */
    public void deleteEmployeeOfWorkteam(Integer idCiaEmpleado, Integer idProyecto) throws IntranetException {
        try {

            equiposTrabajoRepository.deleteByIdCiaEmpleadoAndIdProyecto(idCiaEmpleado, idProyecto);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un empleado del equipo de trabajo de un proyecto (Editar).
     * @param idCiaEmpleado
     * @param fechaInicioOld
     * @param fechaFinOld
     * @param fechaInicioNew
     * @param fechaFinNew
     * @param dedicationPorcentageEdit
     * @param idProyecto
     * @throws IntranetException
     */
    public void editEmployeeOfWorkteam(Integer idCiaEmpleado, Date fechaInicioOld, Date fechaFinOld,
                                       Date fechaInicioNew, Date fechaFinNew, Integer dedicationPorcentageEdit, Integer idProyecto) throws IntranetException {
        try {

            /***************************************************************************
             * Modificación: por si ocurriera el caso particular de que alguna fecha   *
             * del empleado estuviera a null, se recupera dicho empleado de BBDD y     *
             * se actualiza la fecha en cuestión, y posteriormente, se realiza         *
             * el funcionamiento normal para la edición (líneas 1410 - 1417).          *
             ***************************************************************************/

            if(fechaInicioOld == null || fechaFinOld == null)
            {
                PrEquiposTrabajo preq = equiposTrabajoRepository.findByIdCiaEmpleadoIdProyectoAndInitialDate(idCiaEmpleado, fechaInicioOld, idProyecto);

                if(fechaInicioOld == null)
                {
                    fechaInicioOld = fechaInicioNew;
                    preq.setFechaInicio(fechaInicioNew);
                }
                else if(fechaFinOld == null)
                {
                    fechaFinOld = fechaFinNew;
                    preq.setFechaFin(fechaFinNew);
                }

                equiposTrabajoRepository.save(preq);
            }

            PrEquiposTrabajo preq = equiposTrabajoRepository.findByIdCiaEmpleadoIdProyectoAndDate(idCiaEmpleado, fechaInicioOld,
                    fechaFinOld, idProyecto);

            preq.setFechaInicio(fechaInicioNew); //Tras conseguir el registro de la tabla, se actualiza...
            preq.setFechaFin(fechaFinNew);
            preq.setDedicacion(dedicationPorcentageEdit);

            equiposTrabajoRepository.save(preq); //...y se guarda en la tabla.

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que guarda en BBDD el equipo de trabajo original del proyecto al cancelar la edición y no realizar ningún cambio.
     * @param equipo
     * @param idProyecto
     * @throws IntranetException
     * @throws ParseException
     */
//    public void cancelEquipoTrabajo(List<EmpleadoEquipoDTO> equipo , Integer idProyecto) throws IntranetException, ParseException {
//
//        try {
//            for(int i=0; i<equipo.size(); i++) //Borrado del anterior equipo de trabajo.
//            {
//                equiposTrabajoRepository.deleteByIdCiaEmpleadoAndIdProyecto(equipo.get(i).getIdCiaEmpleado(), idProyecto);
//            }
//
//            for(int i=0; i<equipo.size(); i++) //Guardado del equipo de trabajo original.
//            {
//                PrEquiposTrabajo prEquiposTrabajo = new PrEquiposTrabajo();
//
//                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
//                SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
//
//                prEquiposTrabajo.setIdCiaEmpleado(equipo.get(i).getIdCiaEmpleado());
//                prEquiposTrabajo.setIdProyecto(idProyecto);
//                prEquiposTrabajo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
//                prEquiposTrabajo.setFechaAlta(Calendar.getInstance().getTime());
//                prEquiposTrabajo.setDedicacion(equipo.get(i).getDedicacion());
//
//                /**********************************************************************
//                 * Modificación: si las fechas de inicio y fin llegan con el formato  *
//                 * de DD/MM/AAAA, se convertirán al formato AAAA-MM-DD, si ocurre     *
//                 * el caso contrario, no se realizará ninguna conversión.             *
//                 **********************************************************************/
//
//                String[] parts;
//                String fechaDeInicio = null;
//                parts = equipo.get(i).getFechaInicio().split("/");
//                if(parts.length > 1)
//                {
//                    fechaDeInicio = parts[2] + "-" + parts[1] + "-" + parts[0];
//                }
//                else
//                {
//                    fechaDeInicio = equipo.get(i).getFechaInicio();
//                }
//
//                prEquiposTrabajo.setFechaInicio(Date.valueOf(fechaDeInicio/*equipo.get(i).getFechaInicio()*//*sdf2.format(sdf.parse(equipo.get(i).getFechaInicio()))*/));
//
//                if(equipo.get(i).getFechaFin().equals("")) //Para la "fechaFin" del PL.
//                {
//                    prEquiposTrabajo.setFechaFin(null);
//                }
//                else
//                {
//                    String[] parts2;
//                    String fechaDeFin = null;
//                    parts2 = equipo.get(i).getFechaFin().split("/");
//                    if(parts2.length > 1)
//                    {
//                        fechaDeFin = parts2[2] + "-" + parts2[1] + "-" + parts2[0];
//                    }
//                    else
//                    {
//                        fechaDeFin = equipo.get(i).getFechaFin();
//                    }
//
//                    prEquiposTrabajo.setFechaFin(Date.valueOf(fechaDeFin/*equipo.get(i).getFechaFin()*//*sdf2.format(sdf.parse(equipo.get(i).getFechaFin()))*/));
//                }
//                prEquiposTrabajo.setEstado(1);
//
//                equiposTrabajoRepository.save(prEquiposTrabajo);
//            }
//
//        } catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
//            throw e;
//        }
//    }

    /**
     * Mëtodo que da de baja un validador modificando su "fechaFin" a la fecha actual.
     * @param idCiaEmpleado
     * @param idProyecto
     * @throws IntranetException
     * @throws ParseException
     */
    public void deletevalidador(Integer idCiaEmpleado, Integer idProyecto) throws IntranetException, ParseException {

        try {
            Date fechaFin = Date.valueOf(LocalDate.now());
            validadoresRepository.darDeBajaValidadorByIdProyectoAndIdCia(idCiaEmpleado, idProyecto, fechaFin);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que vuelve a dar de alta un validador ("fechaFin" a Null) cuando el usuario cancela los cambios al editar un proyecto.
     * @param validadores
     * @param idProyecto
     * @throws IntranetException
     * @throws ParseException
     */
    public void addValidador(List<Integer> validadores, Integer idProyecto) throws IntranetException, ParseException {

        try {

            for(int i=0; i<validadores.size(); i++)
            {
                validadoresRepository.addValidador(idProyecto, validadores.get(i));
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    public boolean getTamSdmCliente(Integer idProyecto, Integer userLogged){
        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
        ClClientes cliente = clienteRepository.getReferenceById(proyecto.getIdCliente());
        Integer tam = cliente.getIdCiaEmpleadoTamSdm();

        Integer unidadNegocio = proyecto.getIdUnidadEjecucion();
        Integer idDirector = unidadEjecucionRepository.findDirectorUnidad(unidadNegocio);

        //Comprobamos si el TAM es el usuario que está entrando. Después, se comprueba si
        //además de ser el TAM, tiene algún otro rol relacionado con el proyecto.
        if(Objects.equals(tam, userLogged)
                && !Objects.equals(proyecto.getIdCiaRC(), userLogged)
                && !Objects.equals(proyecto.getIdCiaRT(), userLogged)
                && !Objects.equals(idDirector, userLogged)){
            return true;
        }else{
            return false;
        }
    }

    public boolean tamEntradaProyectos(Integer idCliente, Integer userLogged){
        ClClientes cliente = clienteRepository.getReferenceById(idCliente);
        Integer tam = cliente.getIdCiaEmpleadoTamSdm();

        return Objects.equals(tam, userLogged);
    }

    @Scheduled(cron = "${proyectos.sinPlanning}")
    public void avisarProyectosPedidoAcuerdoSinPlanning() {
        Date fechaInicioMinima = Date.valueOf(LocalDate.now().minusYears(2));
        List<PrProyectos> proyectosSinPlanning = proyectoRepository.getProyectosSinPlanningByEstados(
                List.of(ACUERDO.getIdEstadoProyecto(), PEDIDO.getIdEstadoProyecto()),
                fechaInicioMinima);
        if (CollectionUtils.isEmpty(proyectosSinPlanning)) {
            log.info("No hay proyectos en estado acuerdo o pedido sin planning con fecha de inicio en los ultimos dos anos.");
            return;
        }

        List<Integer> idsProyectosSinPlanning = proyectosSinPlanning.stream()
                .map(PrProyectos::getIdProyecto)
                .collect(Collectors.toList());

        log.info("Proyectos en estado acuerdo o pedido sin planning detectados desde fechaInicio {}: {}",
                fechaInicioMinima, idsProyectosSinPlanning);

        for (PrProyectos proyecto : proyectosSinPlanning) {
            Optional<EmEmpleados> plOptional = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRT());
            if (plOptional.isEmpty()) {
                log.warn("No se envía aviso de proyecto sin planning porque no existe PL. proyectoId={}, idCiaRT={}",
                        proyecto.getIdProyecto(), proyecto.getIdCiaRT());
                continue;
            }

            EmEmpleados pl = plOptional.get();
            if (pl.getEmail() == null || pl.getEmail().isBlank()) {
                log.warn("No se envía aviso de proyecto sin planning porque el PL {} no tiene email. proyectoId={}",
                        pl.getIdCiaEmpleado(), proyecto.getIdProyecto());
                continue;
            }
            EmEmpleados managerDelPl = null;
            if (pl.getIdCiaManager() != null) {
                managerDelPl = empleadosRepository.findByIdCiaEmpleado(pl.getIdCiaManager()).orElse(null);
            }

            emailService.avisoProyectoSinPlanning(pl, managerDelPl, proyecto);
        }
    }

    //@Scheduled(cron = "${proyectosPropuestaMasSeisMeses}")
    public void recuperarProyectosPropuestaMasDeSeisMsees() throws IntranetException {
        LocalDate fechaLocal = LocalDate.now().minusMonths(6);
        java.sql.Date fechaSql = java.sql.Date.valueOf(fechaLocal);
        List<PrProyectos> proyectos3SinOferta = proyectoRepository.getProyectosActivosHaceMasDeSeisMeses(fechaSql);
        if (CollectionUtils.isEmpty(proyectos3SinOferta)) {
            log.info("No hay proyectos en propuesta durante más de seis meses, sin cambios de estado y sin oferta.");
            return;
        }

        List<Integer> idsProyectosPendientesAviso = proyectos3SinOferta.stream()
                .map(PrProyectos::getIdProyecto)
                .collect(Collectors.toList());

        log.info("Proyectos en propuesta durante más de seis meses, sin cambios de estado y sin oferta detectados: {}",
                idsProyectosPendientesAviso);

        for (PrProyectos proyecto : proyectos3SinOferta) {
            EmEmpleados rc = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRC()).orElse(null);
            if (rc == null) {
                log.warn("No se ha encontrado RC para el proyecto {}. Se omite el envío de aviso para ese proyecto.",
                        proyecto.getIdProyecto());
                continue;
            }
            if (rc.getEmail() == null || rc.getEmail().isBlank()) {
                log.warn("El RC {} del proyecto {} no tiene email informado. Se omite el envío de aviso para ese proyecto.",
                        rc.getIdCiaEmpleado(), proyecto.getIdProyecto());
                continue;
            }
            EmEmpleados managerDelRc = null;

            if (rc.getIdCiaManager() != null) {
                managerDelRc = empleadosRepository.findByIdCiaEmpleado(rc.getIdCiaManager()).orElse(null);
                if (managerDelRc == null) {
                    log.warn("No se ha encontrado manager para el RC {} del proyecto {}. Se enviará el aviso sin copia.",
                            rc.getIdCiaEmpleado(), proyecto.getIdProyecto());
                }
            } else {
                log.warn("El RC {} del proyecto {} no tiene manager informado. Se enviará el aviso sin copia.",
                        rc.getIdCiaEmpleado(), proyecto.getIdProyecto());
            }

            emailService.avisoProyectosPropuestaTiempoExcesivo(rc, managerDelRc, proyecto);
        }
    }
}

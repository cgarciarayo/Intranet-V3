package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.excel.ConsultaProyectosExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.constants.ProyectosConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.ERROR_GETTING_PAGINATION_DATA;
import static es.futurespace.intranet.utils.enums.ErroresEnum.ERROR_PARSING_DATES_OF_FILTERS;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

/**
 * Clase y Servicio que implementa las operaciones descritas en la clase GestionProyectosService.
 * Los metodos que tiene este servicio son utilizados en el panel principal de Gestion de Proyectos.
 */
@Service
@Log4j2
public class GestionProyectosServiceImpl implements GestionProyectosService {

    private final EntityManager entityManager;

    private final ProyectoRepository proyectoRepository;

    private final OfertasRepository ofertasRepository;

    private final PedidoRepository pedidoRepository;

    private final EmpleadosRepository empleadosRepository;

    private final ConsultaProyectosExcelView consultaProyectosExcelView;

    private final EquiposTrabajoRepository equiposTrabajoRepository;

    private final RolesEmpleadoRepository rolesEmpleadoRepository;

    public GestionProyectosServiceImpl(EntityManager entityManager, ProyectoRepository proyectoRepository,
                                       OfertasRepository ofertasRepository, PedidoRepository pedidoRepository,
                                       ConsultaProyectosExcelView consultaProyectosExcelView,
                                       EmpleadosRepository empleadosRepository, EquiposTrabajoRepository equiposTrabajoRepository,RolesEmpleadoRepository rolesEmpleadoRepository) {
        this.entityManager = entityManager;
        this.proyectoRepository = proyectoRepository;
        this.ofertasRepository = ofertasRepository;
        this.pedidoRepository = pedidoRepository;
        this.empleadosRepository = empleadosRepository;
        this.consultaProyectosExcelView = consultaProyectosExcelView;

        this.equiposTrabajoRepository = equiposTrabajoRepository;
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;
    }

    // Constantes Para las vistas del panel de Gestión de Proyectos
    private static final String WHERE_STRING = " WHERE";
    private static final String AND_STRING = " AND";
    private static final String FECHA_INICIO = ProyectosConstants.FECHA_INICIO_PROYECTOS;
    private static final String FECHA_FIN = ProyectosConstants.FECHA_FIN_PROYECTOS;
    private static final String FECHA_GARANTIA = ProyectosConstants.FECHA_GARANTIA;
    private static final String FECHA_KICKOFF = ProyectosConstants.FECHA_KICKOFF;

    private static final String SEMANAL_IA = "semanalIA";
    private static final String CONSULTA_VACACIONES = "consultaVacaciones";
    private static final String CONSULTA_RENTABILIDAD = "consultaRentabilidad";

    private static final String SOLICITUD_SOBREESFUERZO = "solicitudSobreesfuerzo";

    private static final String PROYECTO_NEW = "proyectoNew";
    private static final String PROYECTO = "proyecto";
    private static final String CONSULTA_IAS= "consultaIAs";

    /**
     * Este método es para obtener una página con un DTO que contiene los datos del proyecto y unos flags para indicar si
     * tiene ofertas, equipo de trabajo o pedidos
     *
     * @param solicitudListaProyectosDTO dto con todos los parámetros necesarios para la búsqueda
     * @return - Un objeto Page con los elementos a mostrar en la lista
     * @throws IntranetException - Si salta un error en los métodos privados
     */
    public Page<GestionProyectosDTO> getGestionProyectosDTO(SolicitudListaProyectosDTO solicitudListaProyectosDTO, String vistaOrigen) throws IntranetException {

        if (solicitudListaProyectosDTO.getPageable() == null) {
            throw new IntranetException(ERROR_GETTING_PAGINATION_DATA);
        }
        Page<PrProyectos> proyectos = this.getProyectosPageableGestionProyectos(solicitudListaProyectosDTO, vistaOrigen);

        return this.createGestionProyectosDTO(proyectos);
    }


    /**
     * Este método del servicio obtiene de la base de datos la lista de proyectos para el Panel de gestión de proyectos.
     * Utiliza Paginación y es capaz de ordenar por cualquiera de los campos de forma ascendente o descendente.
     * las querys a base de datos están hecho a traver de querybuilder de forma dinámica y en función de la vista del
     * Front y/o Roles/Puesto del Usuario.
     *
     * @param solicitudListaProyectosDTO dto con todos los parámetros necesarios para la búsqueda
     * @return Lista de Proyectos (Page = Paginacion)
     */
    private Page<PrProyectos> getProyectosPageableGestionProyectos(
            SolicitudListaProyectosDTO solicitudListaProyectosDTO, String vistaOrigen) throws IntranetException {
        long resultsNumber = 0;// Number of results of the query. It s used for pagination.

        List<PrProyectos> proyectosList = new ArrayList<>();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        //Para controlar si la instrucción que se añade es la primera y saber si se tiene que añadir un AND a la query
        boolean isTheFirstFilter = true;
        boolean isTheFirstFilterUe = true;


        // Comprobamos el usuario en sesion
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        log.info(LogConstants.LOG_QUERYSTRING4, userLoggedIn);
        try {
            StringBuilder queryBuilder = new StringBuilder();
            StringBuilder queryBuilderUE = new StringBuilder();

            queryBuilder.append("""
                    SELECT p.* FROM PR_PROYECTOS as p INNER JOIN CL_CLIENTES as cl on \
                    p.idCliente=cl.idCliente INNER JOIN CT_ESTADOS_PROYECTO as ep on \
                    p.idEstadoProyecto=ep.idEstadoProyecto\
                    """);

            queryBuilderUE.append("""
                    SELECT p.* FROM PR_PROYECTOS as p INNER JOIN CL_CLIENTES as cl on \
                    p.idCliente=cl.idCliente INNER JOIN CT_ESTADOS_PROYECTO as ep on \
                    p.idEstadoProyecto=ep.idEstadoProyecto\
                    """);
            isTheFirstFilterUe = false;
            //////////Este primer bloque es para limitar la búsqueda en función de si es RT, RC o TAM/SDM//////////////
            String resultLimitByRole = this.queryString2LimitByRolesAndPuesto(empleado, vistaOrigen);
            queryBuilder.append(resultLimitByRole);
            if (!resultLimitByRole.equals("")) {
                isTheFirstFilter = false;
            }
            //////////////////////////////Fin de la limitación por roles y puestos//////////////////////////////////////

            ///////////////////////////////////////Filtrado por activos o no/////////////////////////////////////////
            if (solicitudListaProyectosDTO.isActivos()) {
                if (!isTheFirstFilter) {
                    queryBuilder.append(AND_STRING);
                } else {
                    isTheFirstFilter = false;
                    queryBuilder.append(WHERE_STRING);
                }
                log.info(LogConstants.LOG_FILTERACTIVE, userLoggedIn);
                queryBuilder.append(" (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6 OR p.idEstadoProyecto=352)" +
                        "AND p.fechaBaja IS NULL");
                String stringQueryUE = " WHERE(p.idUnidadEjecucion IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION " +
                        "where idCiaDirector = "+empleado.getIdCiaEmpleado()+")) " +
                        "AND (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6 OR p.idEstadoProyecto=352)" +
                        "AND p.fechaBaja IS NULL";
                queryBuilderUE.append(stringQueryUE);


            }
            ////////////////////////////////////Fin de filtrado por activos o no/////////////////////////////////////

            //////////////////////////////////Filtrado por unidades de ejecución///////////////////////////////////////
            isTheFirstFilter = this.addFilterByUnidadesEjecucion(queryBuilder,
                    solicitudListaProyectosDTO.getUnidadesEjecucion(), isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByUnidadesEjecucion(queryBuilderUE,
                    solicitudListaProyectosDTO.getUnidadesEjecucion(), isTheFirstFilterUe);

            //////////////////////////////////Filtrado por responsable técnico///////////////////////////////////////
            isTheFirstFilter = this.addFilterByRTs(queryBuilder, solicitudListaProyectosDTO.getRtsSelectedIds(),
                    isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByRTs(queryBuilderUE, solicitudListaProyectosDTO.getRtsSelectedIds(),
                    isTheFirstFilterUe);

            //////////////////////////////////Filtrado por responsable comercial///////////////////////////////////////
            isTheFirstFilter = this.addFilterByRCs(queryBuilder, solicitudListaProyectosDTO.getRcsSelectedIds(),
                    isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByRCs(queryBuilderUE, solicitudListaProyectosDTO.getRcsSelectedIds(),
                    isTheFirstFilterUe);

            ////////////////////////////////////Filtro por código de proyecto////////////////////////////////////////
            isTheFirstFilter = this.addFilterByProjectCode(queryBuilder, solicitudListaProyectosDTO.getSearchByCode(),
                    isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByProjectCode(queryBuilderUE, solicitudListaProyectosDTO.getSearchByCode(),
                    isTheFirstFilterUe);

            ////////////////////////////////////Filtro por nombre de proyecto////////////////////////////////////////
            isTheFirstFilter = this.addFilterByProjectName(queryBuilder, solicitudListaProyectosDTO.getSearchByName(),
                    isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByProjectName(queryBuilderUE, solicitudListaProyectosDTO.getSearchByName(),
                    isTheFirstFilterUe);

            //////////////////////////////////////Filtro por proyecto padre//////////////////////////////////////
            isTheFirstFilter = this.addFilterByProyectoPadre(queryBuilder,
                    solicitudListaProyectosDTO.getProyectosPadreSelectedIds(), isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByProyectoPadre(queryBuilderUE,
                    solicitudListaProyectosDTO.getProyectosPadreSelectedIds(), isTheFirstFilterUe);

            //////////////////////////////Filtro por fecha de inicio del proyecto/////////////////////////////////////
            isTheFirstFilter = this.addFilterByFecha(queryBuilder,
                    solicitudListaProyectosDTO.getFilterStartDateDesde(),
                    solicitudListaProyectosDTO.getFilterStartDateHasta(),
                    FECHA_INICIO, isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByFecha(queryBuilderUE,
                    solicitudListaProyectosDTO.getFilterStartDateDesde(),
                    solicitudListaProyectosDTO.getFilterStartDateHasta(),
                    FECHA_INICIO, isTheFirstFilterUe);

            //////////////////////////////////Filtro por fecha fin del proyecto//////////////////////////////////////
            isTheFirstFilter = this.addFilterByFecha(queryBuilder,
                    solicitudListaProyectosDTO.getFilterEndDateDesde(),
                    solicitudListaProyectosDTO.getFilterEndDateHasta(),
                    FECHA_FIN, isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByFecha(queryBuilderUE,
                    solicitudListaProyectosDTO.getFilterEndDateDesde(),
                    solicitudListaProyectosDTO.getFilterEndDateHasta(),
                    FECHA_FIN, isTheFirstFilterUe);
            ////////////////////////////////Filtro por fecha de garantia del proyecto////////////////////////////////////
            isTheFirstFilter = this.addFilterByFecha(queryBuilder,
                    solicitudListaProyectosDTO.getFilterWarrantyDateDesde(),
                    solicitudListaProyectosDTO.getFilterWarrantyDateHasta(),
                    FECHA_GARANTIA, isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByFecha(queryBuilderUE,
                    solicitudListaProyectosDTO.getFilterWarrantyDateDesde(),
                    solicitudListaProyectosDTO.getFilterWarrantyDateHasta(),
                    FECHA_GARANTIA, isTheFirstFilterUe);
            ////////////////////////////////Filtro por fecha Arranque del proyecto////////////////////////////////////
            isTheFirstFilter = this.addFilterByFecha(queryBuilder,
                    solicitudListaProyectosDTO.getFilterKickOffDate(),
                    null,
                    FECHA_KICKOFF, isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByFecha(queryBuilderUE,
                    solicitudListaProyectosDTO.getFilterKickOffDate(),
                    null,
                    FECHA_KICKOFF, isTheFirstFilterUe);

            //////////////////////////////////////Filtro por estado del proyecto//////////////////////////////////////
            isTheFirstFilter = this.addFilterByEstadoProyecto(queryBuilder,
                    solicitudListaProyectosDTO.getEstados(), isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByEstadoProyecto(queryBuilderUE,
                    solicitudListaProyectosDTO.getEstados(), isTheFirstFilterUe);

            //////////////////////////////////////Filtro por cliente del proyecto//////////////////////////////////////
            isTheFirstFilter = this.addFilterByClientes(queryBuilder,
                    solicitudListaProyectosDTO.getClientesSelectedIds(), isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByClientes(queryBuilderUE,
                    solicitudListaProyectosDTO.getClientesSelectedIds(), isTheFirstFilterUe);

            //////////////////////////////////////////Filtro si hay oferta////////////////////////////////////////////
            isTheFirstFilter = this.addFilterByOferta(queryBuilder, solicitudListaProyectosDTO.isFilterOferta(),
                    isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByOferta(queryBuilderUE, solicitudListaProyectosDTO.isFilterOferta(),
                    isTheFirstFilterUe);

            //////////////////////////////////////////Filtro si hay pedido////////////////////////////////////////////
            isTheFirstFilter = this.addFilterByPedido(queryBuilder, solicitudListaProyectosDTO.isFilterPedido(),
                    isTheFirstFilter);
            isTheFirstFilterUe = this.addFilterByPedido(queryBuilderUE, solicitudListaProyectosDTO.isFilterPedido(),
                    isTheFirstFilterUe);

            /////////////////////////////////////Filtro si hay equipo de trabajo////////////////////////////////////////
            this.addFilterByEquipoTrabajo(queryBuilder, solicitudListaProyectosDTO.isFilterEquipoTrabajo(),
                    isTheFirstFilter);
            this.addFilterByEquipoTrabajo(queryBuilderUE, solicitudListaProyectosDTO.isFilterEquipoTrabajo(),
                    isTheFirstFilterUe);


            ///////////////////////////////////////////Ordenar la lista//////////////////////////////////////////////
            this.addSortCommands(queryBuilder, solicitudListaProyectosDTO.getPageable());
            this.addSortCommands(queryBuilderUE, solicitudListaProyectosDTO.getPageable());

            /////////////////////////////////////////Ejecutar la consulta//////////////////////////////////////////////
            Query query = entityManager.createNativeQuery(queryBuilder.toString(), PrProyectos.class);
            query.setFirstResult((solicitudListaProyectosDTO.getPageable().getPageNumber()) *
                    solicitudListaProyectosDTO.getPageable().getPageSize());
            query.setMaxResults(solicitudListaProyectosDTO.getPageable().getPageSize());

            Query queryUe = entityManager.createNativeQuery(queryBuilderUE.toString(), PrProyectos.class);
            queryUe.setFirstResult((solicitudListaProyectosDTO.getPageable().getPageNumber()) *
                    solicitudListaProyectosDTO.getPageable().getPageSize());
            queryUe.setMaxResults(solicitudListaProyectosDTO.getPageable().getPageSize());

            List<PrProyectos> data = query.getResultList();
            List<PrProyectos> dataUe = queryUe.getResultList();

            List<PrProyectos> finalData = new ArrayList<>();

            if(rolesEmpleadoRepository.isAdmin(empleado.getIdCiaEmpleado())>0){
                finalData = mergeLists(data,dataUe);
             }
            else{
                finalData = data;
            }

            boolean rt = true;

            for (PrProyectos proyecto : finalData) {
                proyecto.getIdEstadoProyecto();
                proyecto.setProyectoPadre(null);
                ClClientes cliente = new ClClientes();
                cliente.setIdCliente(proyecto.getCliente().getIdCliente());
                cliente.setNombre(proyecto.getCliente().getNombre());
                proyecto.setCliente(cliente);
                proyecto.setUnidadEjecucion(null);
                proyecto.setResponsableComercial(null);
                EmEmpleados empleadoRt = new EmEmpleados();

                /********************************************************************************************
                 * Modificación: si el proyecto tiene RT nulo, se pasará al siguiente proyecto a mostrar,   *
                 * así se evita el error de no poder mostrar una página de la tabla.                        *
                 * Este error sucede con proyectos muy antiguos en los que los RT son empleados que ya no   *
                 * están en la empresa (la fecha de baja es distinta de null y además el puesto está vacío).*
                 ********************************************************************************************/

                if(proyecto.getResponsableTecnico()==null)
                {
                    rt = false;
                }
                else
                {
                    rt = true;

                    empleadoRt.setIdEmpleado(proyecto.getResponsableTecnico().getIdEmpleado());
                    empleadoRt.setNombre(proyecto.getResponsableTecnico().getNombre());
                    empleadoRt.setPrimerApellido(proyecto.getResponsableTecnico().getPrimerApellido());
                    empleadoRt.setSegundoApellido(proyecto.getResponsableTecnico().getSegundoApellido());
                    proyecto.setResponsableTecnico(empleadoRt);
                    proyecto.setTipoProyecto(null);
                    proyecto.setTipoDesarrollo(null);
                    proyecto.setTipoGestorDocumental(null);
                    proyectosList.add(proyecto);
                }
            }

            if (!proyectosList.isEmpty()) {
                resultsNumber = getResultsNumber(queryBuilder.toString());
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

        return new PageImpl<>(proyectosList, solicitudListaProyectosDTO.getPageable(), resultsNumber);
    }

    /**
     * Esté método es para generar una sección para filtrar en la búsqueda de la lista de proyectos y limitar los que
     * se pueden ver en función de si el empleado tiene rol de Admin, de RT, RC o si es TAM/SDM de algun cliente
     *
     * @param empleado empleado que hace la consulta de los proyectos
     * @return String con lo que hay que añadir a la query de la consulta
     */
    private String queryString2LimitByRolesAndPuesto(@NotNull EmEmpleados empleado, String vistaOrigen) throws IntranetException {
        //Como se van a revisar los roles para limitar los proyectos que puede ver, esto es para comprobar cada vez que
        //se miren los roles si ya tiene una limitación anterior y es necesario añadir un OR a la query
        boolean hasOneOrMoreLimitationByRol = false;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        StringBuilder queryBuilder = new StringBuilder();

        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null) {
            log.info(LogConstants.LOG_QUERYSTRING, userLoggedIn);
            return "";
        }

        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) != null && (vistaOrigen.equals("responsableComercial"))) {
            log.info(LogConstants.LOG_QUERYSTRING2, userLoggedIn);
            queryBuilder.append(" WHERE (p.idCiaRC =").append(empleado.getIdCiaEmpleado());
            hasOneOrMoreLimitationByRol = true;
        }
        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) != null && (vistaOrigen.equals("responsableTécnico"))) {
            log.info(LogConstants.LOG_QUERYSTRING3, userLoggedIn);
            if (hasOneOrMoreLimitationByRol) {
                queryBuilder.append(" OR p.idCiaRT =").append(empleado.getIdCiaEmpleado());
            } else {
                queryBuilder.append(" WHERE (p.idCiaRT =").append(empleado.getIdCiaEmpleado());
                hasOneOrMoreLimitationByRol = true;
            }
        }

        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) != null && (vistaOrigen.equals("director"))) {
            log.info(LogConstants.LOG_QUERYSTRING5 +
                    "unit", userLoggedIn);
            return StringUtils.EMPTY;
        }

        if (empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto() || empleado.getIdPuesto() == PuestosEnum.SDM.getIdPuesto()) {
            log.info(LogConstants.LOG_EMPTAMORSDM, userLoggedIn);
            if (hasOneOrMoreLimitationByRol) {
                queryBuilder.append(" OR cl.idCiaEmpleadoTamSdm =").append(empleado.getIdCiaEmpleado());
            } else {
                queryBuilder.append(" WHERE (cl.idCiaEmpleadoTamSdm =").append(empleado.getIdCiaEmpleado());
            }
        }

        queryBuilder.append(")");
        return queryBuilder.toString();
    }

    ////////////////////////////////////////Filtrar por código de proyecto //////////////////////////////////////////

    /**
     * Método para añadir las instrucciones necesarias para filtrar por el código de proyecto
     *
     * @param queryBuilder     el objeto query builder al que hay que añadir las instrucciones
     * @param codeFilter       el contenido del filtro por código
     * @param isTheFirstFilter un booleano para saber si este es el primer filtro que se añade, de ello depende que haya
     *                         que añadir al principio un WHERE o un AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     * que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByProjectCode(@NotNull StringBuilder queryBuilder, String codeFilter,
                                           @NotNull boolean isTheFirstFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (codeFilter == null || codeFilter.equals("") || codeFilter.equals("undefined")) {
            log.info(LogConstants.LOG_NOCODE, userLoggedIn);
            return isTheFirstFilter;
        }
        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        log.info(LogConstants.LOG_CODE, userLoggedIn);
        queryBuilder.append(" (p.idProyecto LIKE (CONCAT('%','").append(codeFilter).append("','%')))");

        return false;
    }
    ////////////////////////////////////////Filtrar por nombre de proyecto ///////////////////////////////////////////

    /**
     * Método para añadir las instrucciones necesarias para filtrar por el nombre del proyecto
     *
     * @param queryBuilder     el objeto query builder al que hay que añadir las instrucciones
     * @param nameFilter       el contenido del filtro por nombre
     * @param isTheFirstFilter un booleano para saber si este es el primer filtro que se añade, de ello depende que haya
     *                         que añadir al principio un WHERE o un AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     * que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByProjectName(@NotNull StringBuilder queryBuilder, String nameFilter,
                                           @NotNull boolean isTheFirstFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (nameFilter == null || nameFilter.equals("") || nameFilter.equals("undefined")) {
            log.info(LogConstants.LOG_NONAME, userLoggedIn);
            return isTheFirstFilter;
        }
        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        log.info(LogConstants.LOG_FILTER_NAME, userLoggedIn);
        queryBuilder.append(" (LOWER(p.nombre) LIKE LOWER(CONCAT('%','").append(nameFilter).append("','%')))");

        return false;
    }
    ////////////////////////////////////Filtrar por fecha de inicio del proyecto////////////////////////////////////////

    /**
     * Método para añadir las instrucciones necesarias para filtrar por la fecha indicada
     *
     * @param queryBuilder        el objeto StringBuilder al que hay que añadir las instrucciones
     * @param fechaInicioConsulta la consulta va a ser tal que fechaInicioConsulta <= fechaAFiltrar <= fechaFinConsulta
     * @param fechaFinConsulta    el otro parámetro para completar la consulta
     * @param fechaAFiltrar       la fecha a filtrar, p.fechaInicio, p.fechaFin o p.fechaGarantia
     * @param isTheFirstFilter    un booleano para saber si este es el primer filtro que se añade, de ello depende que haya
     *                            que añadir al principio un WHERE o un AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     * que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     * @throws IntranetException si ha habido algún error al intentar convertir las fechas a objetos tipo Date
     */
    private boolean addFilterByFecha(
            @NotNull StringBuilder queryBuilder, String fechaInicioConsulta, String fechaFinConsulta,
            @NotNull String fechaAFiltrar, @NotNull boolean isTheFirstFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Date dateInicioConsulta = null;
        Date dateFinConsulta = null;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.SIMPLEDATEFORMAT);
            if (fechaInicioConsulta != null && !fechaInicioConsulta.equals("")) {
                dateInicioConsulta = Date.valueOf(LocalDate.parse(fechaInicioConsulta, formatter));
            }
            if (fechaFinConsulta != null && !fechaFinConsulta.equals("")) {
                dateFinConsulta = Date.valueOf(LocalDate.parse(fechaFinConsulta, formatter));
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ERROR_PARSING_DATES_OF_FILTERS);
        }

        if (dateInicioConsulta == null && dateFinConsulta == null) {
            log.info(LogConstants.LOG_NODATES, userLoggedIn, fechaAFiltrar);
            return isTheFirstFilter;
        }

        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        log.info(LogConstants.LOG_DATES, userLoggedIn, fechaAFiltrar);
        if (dateInicioConsulta == null) {
            queryBuilder.append("(").append(fechaAFiltrar).append(" <= '").append(dateFinConsulta).append("')");
        } else if (dateFinConsulta == null) {
            queryBuilder.append("(").append(fechaAFiltrar).append(" >= '").append(dateInicioConsulta).append("')");
        } else {
            queryBuilder.append("(").append(fechaAFiltrar).append(" >= '").append(dateInicioConsulta)
                    .append("' AND ").append(fechaAFiltrar).append(" <= '").append(dateFinConsulta).append("')");
        }
        return false;
    }

    ////////////////////////////////////////Filtrar por unidades de ejecución/////////////////////////////////////////

    /**
     * Método para añadir las instrucciones para filtrar por unidades de ejecución
     *
     * @param queryBuilder      StringBuilder a editar
     * @param unidadesEjecucion Unidades de ejecución seleccionadas
     * @param isTheFirstFilter  booleano que indica si este el el primer filtrado que se añade para saber si hay que
     *                          añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     * que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByUnidadesEjecucion(@NotNull StringBuilder queryBuilder, List<Integer> unidadesEjecucion,
                                                 @NotNull boolean isTheFirstFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (unidadesEjecucion == null || unidadesEjecucion.isEmpty()) {
            log.info(LogConstants.LOG_NOEXECUTION, userLoggedIn);
            return isTheFirstFilter;
        }
        log.info(LogConstants.LOG_EXECUTION, userLoggedIn);
        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        queryBuilder.append(" p.idUnidadEjecucion IN ").append(unidadesEjecucion.toString()
                .replace("[", "(").replace("]", ")"));
        return false;

    }

    /////////////////////////////////////////Filtrar por proyecto padre//////////////////////////////////////////////

    /**
     * Método para añadir las instrucciones para filtrar por unidades de ejecución
     *
     * @param queryBuilder     StringBuilder a editar
     * @param idsProyectoPadre Proyectos padre seleccionados
     * @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade para saber si hay que
     *                         añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     * que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByProyectoPadre(@NotNull StringBuilder queryBuilder, List<Integer> idsProyectoPadre,
                                             @NotNull boolean isTheFirstFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (idsProyectoPadre == null || idsProyectoPadre.isEmpty()) {
            log.info(LogConstants.LOG_NOFATHER, userLoggedIn);
            return isTheFirstFilter;
        }
        log.info(LogConstants.LOG_FATHER, userLoggedIn);
        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        queryBuilder.append(" p.idProyectoPadre IN ").append(idsProyectoPadre.toString()
                .replace("[", "(").replace("]", ")"));
        return false;

    }
    /////////////////////////////////////////Filtrar por responsable técnico///////////////////////////////////////////

    /**
     * Método para añadir las instrucciones para filtrar por unidades de ejecución
     *
     * @param queryBuilder     StringBuilder a editar
     * @param rts              Responsables técnicos seleccionados
     * @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade para saber si hay que
     *                         añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     * que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByRTs(@NotNull StringBuilder queryBuilder, List<Integer> rts,
                                   @NotNull boolean isTheFirstFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (rts == null || rts.isEmpty()) {
            log.info(LogConstants.LOG_NORTS, userLoggedIn);
            return isTheFirstFilter;
        }
        log.info(LogConstants.LOG_RTS, userLoggedIn);
        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        queryBuilder.append(" p.idCiaRT IN ").append(rts.toString()
                .replace("[", "(").replace("]", ")"));
        return false;

    }

    /////////////////////////////////////////Filtrar por responsable comercial///////////////////////////////////////////

    /**
     * Método para añadir las instrucciones para filtrar por unidades de ejecución
     *
     * @param queryBuilder     StringBuilder a editar
     * @param rcs              Responsables comerciales seleccionados
     * @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade para saber si hay que
     *                         añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     * que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByRCs(@NotNull StringBuilder queryBuilder, List<Integer> rcs,
                                   @NotNull boolean isTheFirstFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (rcs == null || rcs.isEmpty()) {
            log.info(LogConstants.LOG_NORCS, userLoggedIn);
            return isTheFirstFilter;
        }
        log.info(LogConstants.LOG_RCS, userLoggedIn);
        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        queryBuilder.append(" p.idCiaRC IN ").append(rcs.toString()
                .replace("[", "(").replace("]", ")"));
        return false;

    }

    ////////////////////////////////////////Filtrar por estado de proyecto//////////////////////////////////////////////

    /**
     * Método para añadir las instrucciones correspondientes para filtrar por el estado seleccionado
     *
     * @param queryBuilder     StringBuilder a editar
     * @param estados          lista con los ids de los estados por los que hay que filtrar
     * @param isTheFirstFilter @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade
     *                         para saber si hay que añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     * que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByEstadoProyecto(@NotNull StringBuilder queryBuilder, List<Integer> estados,
                                              @NotNull boolean isTheFirstFilter) {
        if (estados == null || estados.isEmpty()) {
            return isTheFirstFilter;
        }
        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        queryBuilder.append(" p.idEstadoProyecto IN ").append(estados.toString()
                .replace("[", "(").replace("]", ")"));

        return false;
    }

    ////////////////////////////////////////Filtrar por clientes del proyecto//////////////////////////////////////////////

    /**
     * Método para añadir las instrucciones correspondientes para filtrar por los clientes seleccionados
     *
     * @param queryBuilder     StringBuilder a editar
     * @param clientes         lista con los ids de los clientes por los que hay que filtrar
     * @param isTheFirstFilter @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade
     *                         para saber si hay que añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     * que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByClientes(@NotNull StringBuilder queryBuilder, List<Integer> clientes,
                                        @NotNull boolean isTheFirstFilter) {
        if (clientes == null || clientes.isEmpty()) {
            return isTheFirstFilter;
        }
        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        queryBuilder.append(" p.idCliente IN ").append(clientes.toString()
                .replace("[", "(").replace("]", ")"));

        return false;
    }
    /////////////////////////////////////////Filtrar si tiene oferta////////////////////////////////////////////////////

    /**
     * Método para añadir un filtro y que solo se muestren los proyectos que tienen oferta
     *
     * @param queryBuilder     StringBuilder a editar
     * @param hasOferta        booleano para indicar si se quiere filtrar o no
     * @param isTheFirstFilter @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade
     *                         para saber si hay que añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se aplica el filtro, false si se ha añadido la
     * instrucción
     */
    private boolean addFilterByOferta(@NotNull StringBuilder queryBuilder, @NotNull boolean hasOferta,
                                      @NotNull boolean isTheFirstFilter) {
        if (!hasOferta) {
            return isTheFirstFilter;
        }

        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        queryBuilder.append(
                " idProyecto IN (SELECT idProyecto from PR_OFERTAS as o WHERE o.fechaBaja IS NULL group by idProyecto having count(*) > 0) ");

        return false;
    }

    /////////////////////////////////////////Filtrar si tiene pedido////////////////////////////////////////////////////

    /**
     * Método para añadir un filtro y que solo se muestren los proyectos que tienen oferta
     *
     * @param queryBuilder     StringBuilder a editar
     * @param hasPedido        booleano para indicar si se quiere filtrar o no
     * @param isTheFirstFilter @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade
     *                         para saber si hay que añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se aplica el filtro, false si se ha añadido la
     * instrucción
     */
    private boolean addFilterByPedido(@NotNull StringBuilder queryBuilder, @NotNull boolean hasPedido,
                                      @NotNull boolean isTheFirstFilter) {
        if (!hasPedido) {
            return isTheFirstFilter;
        }

        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        queryBuilder.append(
                " idProyecto IN (SELECT idProyecto from PR_PEDIDOS as pe WHERE pe.fechaBaja IS NULL group by idProyecto having count(*) > 0 )");

        return false;
    }

    /////////////////////////////////////Filtrar si tiene equipo de trabajo/////////////////////////////////////////////

    /**
     * Método para añadir un filtro y que solo se muestren los proyectos que tienen oferta
     *
     * @param queryBuilder     StringBuilder a editar
     * @param hasEquipo        booleano para indicar si se quiere filtrar o no
     * @param isTheFirstFilter @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade
     *                         para saber si hay que añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se aplica el filtro, false si se ha añadido la
     * instrucción
     */
    private boolean addFilterByEquipoTrabajo(@NotNull StringBuilder queryBuilder, @NotNull boolean hasEquipo,
                                             @NotNull boolean isTheFirstFilter) {
        if (!hasEquipo) {
            return isTheFirstFilter;
        }

        if (isTheFirstFilter) {
            queryBuilder.append(WHERE_STRING);
        } else {
            queryBuilder.append(AND_STRING);
        }
        queryBuilder.append(
                " idProyecto IN (SELECT idProyecto from PR_EQUIPOS_TRABAJO as eq group by idProyecto having count(*) > 1) ");

        return false;
    }

    /////////////////////////////////////////Ordenar la lista///////////////////////////////////////////////////////

    /**
     * Método para añadir a la instrucción los comandos necesarios para ordenar la lista
     *
     * @param queryBuilder el objeto query builder que hay que modificar
     * @param pageable     un objeto Pageable con los datos de como hay que ordenar
     */
    private void addSortCommands(@NotNull StringBuilder queryBuilder, @NotNull Pageable pageable) {
        String sort = "";
        String orderBy = "";
        for (Sort.Order order : pageable.getSort()) { // solo va a tener un resultado
            orderBy = order.getProperty();
            sort = order.getDirection().name();
        }
        if (!orderBy.equals("")) {
            switch (orderBy) {
                case "proyecto.nombre":
                    queryBuilder.append(" ORDER BY p.nombre");
                    break;

                case "proyecto.fechaInicio":
                    queryBuilder.append(" ORDER BY p.fechaInicio");
                    break;

                case "proyecto.fechaFin":
                    queryBuilder.append(" ORDER BY p.fechaFin");
                    break;

                case "proyecto.fechaGarantia":
                    queryBuilder.append(" ORDER BY p.fechaGarantia");
                    break;

                case "proyecto.proyectoPadre.idProyecto":
                    queryBuilder.append(" ORDER BY p.idProyectoPadre");
                    break;

                case "proyecto.cliente.nombre":
                    queryBuilder.append(" ORDER BY cl.nombre");
                    break;

                case "proyecto.estadosProyecto.nombre":
                    queryBuilder.append(" ORDER BY ep.nombre");
                    break;

                default:
                    queryBuilder.append(" ORDER BY p.idProyecto");
                    break;
            }

            queryBuilder.append(" ").append(sort);
        }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    private long getResultsNumber(String queryAux) {
        Query query = entityManager.createNativeQuery("SELECT COUNT(*) FROM (" + queryAux + ") AS total;");
        return ((Long) query.getSingleResult());
    }


    /**
     * Metodo que crea una lista de GestionProyectoDTO pasandole una lista de Proyectos.
     * Contiene un {@link es.futurespace.intranet.entity.proyectos.PrProyectos} y
     * varios boleanos que indican si tiene o equipo de trabajo
     *
     * @param listaProyectos - Lista de proyectos de la que se crea el DTO
     * @return listaGestionProyectosDTO - Lista de ya formada
     */
    public Page<GestionProyectosDTO> createGestionProyectosDTO(Page<PrProyectos> listaProyectos) {
        List<GestionProyectosDTO> listaGestionProyectosDTO = new ArrayList<>();
        Integer idProyecto;
        List<EmEmpleados> empleados;

        for (PrProyectos proyecto : listaProyectos) {
            List<Integer> idProyectos = new ArrayList<>();
            idProyecto = proyecto.getIdProyecto();
            idProyectos.add(idProyecto);


            empleados = equiposTrabajoRepository.getEmployeesByProjectsIds(idProyectos);

                listaGestionProyectosDTO.add(new GestionProyectosDTO(proyecto, checkEquipoTrabajo(proyecto),
                        checkOfertaActiva(proyecto), checkPedidoActivo(proyecto), getEstadoOferta(proyecto), getUrlUltimaOfertaActiva(proyecto),
                        getUriUltimoPedidoActivo(proyecto),getIdUltimaOferta(proyecto),getIdUltimoPedido(proyecto),empleados));

            }

            return new PageImpl<>(listaGestionProyectosDTO, listaProyectos.getPageable(), listaProyectos.getTotalElements());

    }


    /**
     * Metodo que compreba si el proyecto introducido por parametros tiene equipo de trabajo. Para tener equipo de trabajo,
     * debe tener asignado a algun empleado ademas de al Responsable Tecnico
     *
     * @param proyecto - Proyecto a comprobar si tiene equipo de trabajo
     * @return booleano que indica si tiene o no
     */
    private boolean checkEquipoTrabajo(PrProyectos proyecto) {
        boolean tieneEquipoTrabajo = false;
        Integer resultado = proyectoRepository.checkWorkTeam(proyecto.getIdProyecto());
        if ((proyecto.getIdCiaRT() != null && resultado > 1) || (proyecto.getIdCiaRT() == null && resultado > 0)) { // Si tiene algun empleado aparte del PL, se considera que tiene equipo de trabajo
            tieneEquipoTrabajo = true;
        }
        return tieneEquipoTrabajo;
    }

    /**
     * Metodo que compreba si el proyecto introducido por parametros tiene oferta subida no dada de baja.
     *
     * @param proyecto - Proyecto a comprobar si tiene oferta no dada de baja
     * @return booleano que indica si tiene o no
     */
    private boolean checkOfertaActiva(PrProyectos proyecto) {
        boolean tieneOfertaActiva = false;
        Integer idP = proyecto.getIdProyecto();
        Integer resultado = proyectoRepository.checkActiveOffers(idP);
        if (resultado > 0) {
            tieneOfertaActiva = true;
        }
        return tieneOfertaActiva;
    }

    /**
     * Metodo que compreba si el proyecto introducido por parametros tiene pedido subido no dado de baja.
     *
     * @param proyecto - Proyecto a comprobar si tiene pedido no dado de baja
     * @return booleano que indica si tiene o no
     */
    private boolean checkPedidoActivo(PrProyectos proyecto) {
        boolean tienePedidoActivo = false;
        Integer resultado = proyectoRepository.checkActiveDelivery(proyecto.getIdProyecto());
        if (resultado > 0) {
            tienePedidoActivo = true;
        }
        return tienePedidoActivo;
    }

    /**
     * Método que obtiene la URL de la última oferta activa del proyecto introducido por parámetros.
     *
     * @param proyecto - Proyecto del que obtener la última oferta activa
     * @return url de la última oferta activa
     */
    private String getUrlUltimaOfertaActiva(PrProyectos proyecto) {
        String urlUltimaOfertaActiva = null;
        if (checkOfertaActiva(proyecto)) {
            urlUltimaOfertaActiva = ofertasRepository.findLastActiveOffers(proyecto.getIdProyecto()).get(0);
        }
        return urlUltimaOfertaActiva;
    }

    /**
     * Método para obtener el id de la última oferta subida
     * @param proyecto Proyecto del que se desea obtener el id de la oferta
     * @return String con el id
     */
    private String getIdUltimaOferta(PrProyectos proyecto){
        String idUltimaOfertaActiva = null;
        if (checkOfertaActiva(proyecto)) {
            idUltimaOfertaActiva = ofertasRepository.findLastActiveOfferId(proyecto.getIdProyecto()).get(0);
        }
        return idUltimaOfertaActiva;
    }

    /**
     * Método para obtener el id del último pedido subido
     * @param proyecto Proyecto del que se desea obtener le id del pedido
     * @return String con el id
     */
    private String getIdUltimoPedido(PrProyectos proyecto){
        String idUltimoPedidoActivo = null;
        if (checkOfertaActiva(proyecto)) {
            idUltimoPedidoActivo = ofertasRepository.findLastActiveOfferId(proyecto.getIdProyecto()).get(0);
        }
        return idUltimoPedidoActivo;
    }

    /**
     * Método que obtiene los estados de las ofertas que tiene el proyecto
     *
     * @param proyecto proyecto del que se quiere buscar las ofertas
     * @return  lista de estados de ofertas del proyecto
     */
    public List<String> getEstadoOferta(PrProyectos proyecto){
        List<String> estadoOferta = null;
        if(checkOfertaActiva(proyecto)) {
            estadoOferta=ofertasRepository.findEstadoByIdProyecto(proyecto.getIdProyecto());
        }
        return estadoOferta;
    }
    /**
     * Metodo que obtiene la URI del último pedido activo del proyecto introducido por parametros.
     *
     * @param proyecto - Proyecto del que obtener el último pedido activo
     * @return url del último pedido activo
     */
    private String getUriUltimoPedidoActivo(PrProyectos proyecto) {
        String uriUltimoPedidoActivo = null;
        if (checkPedidoActivo(proyecto)) {
            uriUltimoPedidoActivo = pedidoRepository.findLastActiveOrderId(proyecto.getIdProyecto()).get(0);
        }
        return uriUltimoPedidoActivo;
    }

    /**
     * Método para obtener todos los proyectos activos
     *
     * @return lista con los proyectos activos
     */
    public List<SelectorProyectosDTO> getAllActiveProjects() {
        List<PrProyectos> proyectos = proyectoRepository.getAllActiveProjects();
        return proyectos.stream().map(p -> new SelectorProyectosDTO(p.getIdProyecto(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstadoProyecto().getNombre())).collect(Collectors.toList());
    }


    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Método para obtener los proyectos padre de los proyectos activos o de todos
     *
     * @param fromActiveProjects si es true se trae solo los proyectos padre de los proyectos activos, si es false
     *                           se traen los proyectos padre de todos ls proyectos
     * @return una lista de proyectos con los datos justos y necesarios (es decir, código, nombre y poco mas)
     */
    @Override
    public List<PrProyectos> getParentProjectsOfProjectsByCurrentUser(boolean fromActiveProjects)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null
                && empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null
                && empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && (empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto() || empleado.getIdPuesto() ==
                PuestosEnum.SDM.getIdPuesto())) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        try {
            if (empleado.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null) {
                log.info(LogConstants.LOG_QUERYSTRING, userLoggedIn);
                if (fromActiveProjects) {
                    log.info(LogConstants.LOG_PARENTPROJECTACTIVE, userLoggedIn);
                    return proyectoRepository.getAllParentProjectsLimitedFromActiveProjects();
                } else {
                    log.info(LogConstants.LOG_PARENTALLPROJECT, userLoggedIn);
                    return proyectoRepository.getAllParentProjectsLimited();
                }
            }

            if (fromActiveProjects) {
                log.info(LogConstants.LOG_PARENTPROJECTACTIVEUSER, userLoggedIn);
                return proyectoRepository.getAllParentProjectsFromActiveProjectsByUser(empleado.getIdCiaEmpleado());
            } else {
                log.info(LogConstants.LOG_PARENTPROJECTALLUSER, userLoggedIn);
                return proyectoRepository.getAllParentProjectsFromAllProjectsByUser(empleado.getIdCiaEmpleado());
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    private List<PrProyectos> getProjectsToExport(
            SolicitudListaProyectosDTO solicitudListaProyectosDTO, String vistaOrigen) throws IntranetException {
        List<PrProyectos> proyectosList = new ArrayList<>();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        //Para controlar si la instrucción que se añade es la primer y saber si se tiene que añadir un AND a la query
        boolean isTheFirstFilter = true;

        // Comprobamos el usuario en sesion
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        log.info(LogConstants.LOG_QUERYSTRING4, userLoggedIn);
        try {

            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("""
                    SELECT p.* FROM PR_PROYECTOS as p INNER JOIN CL_CLIENTES as cl on \
                    p.idCliente=cl.idCliente INNER JOIN CT_ESTADOS_PROYECTO as ep on \
                    p.idEstadoProyecto=ep.idEstadoProyecto \
                    """);

            //////////Este primer bloque es para limitar la búsqueda en función de si es RT, RC o TAM/SDM//////////////
            String resultLimitByRole = this.queryString2LimitByRolesAndPuesto(empleado, vistaOrigen);
            queryBuilder.append(resultLimitByRole);
            if (!resultLimitByRole.equals("")) {
                isTheFirstFilter = false;
            }
            //////////////////////////////Fin de la limitación por roles y puestos//////////////////////////////////////

            ///////////////////////////////////////Filtrado por activos o no/////////////////////////////////////////
            if (solicitudListaProyectosDTO.isActivos()) {
                if (!isTheFirstFilter) {
                    queryBuilder.append(AND_STRING);
                } else {
                    isTheFirstFilter = false;
                    queryBuilder.append(WHERE_STRING);
                }
                log.info(LogConstants.LOG_FILTERACTIVE, userLoggedIn);
                queryBuilder.append(" (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6 OR p.idEstadoProyecto=352)");
            }
            ////////////////////////////////////Fin de filtrado por activos o no/////////////////////////////////////

            //////////////////////////////////Filtrado por unidades de ejecución///////////////////////////////////////
            isTheFirstFilter = this.addFilterByUnidadesEjecucion(queryBuilder,
                    solicitudListaProyectosDTO.getUnidadesEjecucion(), isTheFirstFilter);

            //////////////////////////////////Filtrado por responsable técnico///////////////////////////////////////
            isTheFirstFilter = this.addFilterByRTs(queryBuilder, solicitudListaProyectosDTO.getRtsSelectedIds(),
                    isTheFirstFilter);

            //////////////////////////////////Filtrado por responsable comercial///////////////////////////////////////
            isTheFirstFilter = this.addFilterByRCs(queryBuilder, solicitudListaProyectosDTO.getRcsSelectedIds(),
                    isTheFirstFilter);

            ////////////////////////////////////Filtro por código de proyecto////////////////////////////////////////
            isTheFirstFilter = this.addFilterByProjectCode(queryBuilder, solicitudListaProyectosDTO.getSearchByCode(),
                    isTheFirstFilter);

            ////////////////////////////////////Filtro por nombre de proyecto////////////////////////////////////////
            isTheFirstFilter = this.addFilterByProjectName(queryBuilder, solicitudListaProyectosDTO.getSearchByName(),
                    isTheFirstFilter);

            //////////////////////////////////////Filtro por proyecto padre//////////////////////////////////////
            isTheFirstFilter = this.addFilterByProyectoPadre(queryBuilder,
                    solicitudListaProyectosDTO.getProyectosPadreSelectedIds(), isTheFirstFilter);

            //////////////////////////////Filtro por fecha de inicio del proyecto/////////////////////////////////////
            isTheFirstFilter = this.addFilterByFecha(queryBuilder,
                    solicitudListaProyectosDTO.getFilterStartDateDesde(),
                    solicitudListaProyectosDTO.getFilterStartDateHasta(),
                    FECHA_INICIO, isTheFirstFilter);

            //////////////////////////////////Filtro por fecha fin del proyecto//////////////////////////////////////
            isTheFirstFilter = this.addFilterByFecha(queryBuilder,
                    solicitudListaProyectosDTO.getFilterEndDateDesde(),
                    solicitudListaProyectosDTO.getFilterEndDateHasta(),
                    FECHA_FIN, isTheFirstFilter);
            ////////////////////////////////Filtro por fecha de garantia del proyecto////////////////////////////////////
            isTheFirstFilter = this.addFilterByFecha(queryBuilder,
                    solicitudListaProyectosDTO.getFilterWarrantyDateDesde(),
                    solicitudListaProyectosDTO.getFilterWarrantyDateHasta(),
                    FECHA_GARANTIA, isTheFirstFilter);
            ////////////////////////////////Filtro por fecha Arranque del proyecto////////////////////////////////////
            isTheFirstFilter = this.addFilterByFecha(queryBuilder,
                    solicitudListaProyectosDTO.getFilterKickOffDate(),
                    null,
                    FECHA_KICKOFF, isTheFirstFilter);

            //////////////////////////////////////Filtro por estado del proyecto//////////////////////////////////////
            isTheFirstFilter = this.addFilterByEstadoProyecto(queryBuilder,
                    solicitudListaProyectosDTO.getEstados(), isTheFirstFilter);

            //////////////////////////////////////Filtro por cliente del proyecto//////////////////////////////////////
            isTheFirstFilter = this.addFilterByClientes(queryBuilder,
                    solicitudListaProyectosDTO.getClientesSelectedIds(), isTheFirstFilter);

            //////////////////////////////////////////Filtro si hay oferta////////////////////////////////////////////
            isTheFirstFilter = this.addFilterByOferta(queryBuilder, solicitudListaProyectosDTO.isFilterOferta(),
                    isTheFirstFilter);

            //////////////////////////////////////////Filtro si hay pedido////////////////////////////////////////////
            isTheFirstFilter = this.addFilterByPedido(queryBuilder, solicitudListaProyectosDTO.isFilterPedido(),
                    isTheFirstFilter);

            /////////////////////////////////////Filtro si hay equipo de trabajo////////////////////////////////////////
            this.addFilterByEquipoTrabajo(queryBuilder, solicitudListaProyectosDTO.isFilterEquipoTrabajo(),
                    isTheFirstFilter);

            /////////////////////////////////////////Ejecutar la consulta//////////////////////////////////////////////
            Query query = entityManager.createNativeQuery(queryBuilder.toString(), PrProyectos.class);


            List<?> data = query.getResultList();

            for (Object object : data) {
                proyectosList.add((PrProyectos) object);
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

        return proyectosList;
    }

    public ModelAndView getProyectosExcelView(SolicitudListaProyectosDTO dto, HttpServletResponse response, String vistaOrigen) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_EXPORTPROJECTEXCEL, userLoggedIn);

        try {
            List<PrProyectos> proyectos = this.getProjectsToExport(dto, vistaOrigen);

            Map<String, Object> mapaAuxiliar = new HashMap<>();
            mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, proyectos);

            response.setHeader("Content-Disposition", "attachment; filename=\"consultaProyectos.xlsx\"");

            return new ModelAndView(consultaProyectosExcelView, mapaAuxiliar);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * @param page           pagina solicitada
     * @param userTextFilter nombre o id del proyecto
     * @param activos        Si el proyecto está activo o no
     * @return
     */
    @Override
    public Page<SelectorProyectosDTO> getSelectorProjectsPageable(Pageable page, String userTextFilter, Boolean activos, String originView, Integer idCiaEmpleadoSeleccionado) throws IntranetException {
        Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();
        Page<PrProyectos> projects = null;
        List<String> listRoles = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND))
                .getRoles().stream().map(CtRoles::getNombre).toList();

        /**
         * Se evaluará por roles y por procedencia de la petición para saber a qué query llamar
         */
        //En el caso de que se sea admin o se solicite desde la ia para imputar a algún proyecto
        if (listRoles.contains(ROLE_ADMIN.getNombre()) && Arrays.asList(SEMANAL_IA,CONSULTA_VACACIONES,CONSULTA_RENTABILIDAD,CONSULTA_IAS).contains(originView)
                || (originView.equals(CONSULTA_IAS) || originView.equals("administraciónRRHH") &&  listRoles.contains(ROLE_MANAGER.getNombre()))) {
            if (Boolean.TRUE.equals(activos)) {
                if (!userTextFilter.isEmpty()) {
                    projects = proyectoRepository.findActiveProjectsSelectorByText(page, userTextFilter);
                } else {
                    projects = proyectoRepository.findActiveProjectsSelector(page);
                }
            } else {
                if (!userTextFilter.isEmpty()) {
                    projects = proyectoRepository.findAllProjectsSelectorByText(page, userTextFilter);
                } else {
                    projects = proyectoRepository.findAllProjectsSelector(page);
                }
            }
        } else {
            //Entra desde una de RT y además tiene rol de RT
            if ((originView.equals(CONSULTA_VACACIONES) || originView.equals(CONSULTA_RENTABILIDAD) || originView.equals("responsableTécnico") || originView.equals(CONSULTA_IAS))
                         && listRoles.contains(ROLE_JEFE_PROYECTO.getNombre())) {

                if (Boolean.TRUE.equals(activos)) {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findActiveProjectsSelectorByRTByText(page, userTextFilter, idCiaEmpleado);
                    } else {
                        projects = proyectoRepository.findActiveProjectsSelectorByRT(page, idCiaEmpleado);
                    }
                } else {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findAllProjectsSelectorByRTByText(page, userTextFilter, idCiaEmpleado);
                    } else {
                        projects = proyectoRepository.findAllProjectsSelectorByRT(page, idCiaEmpleado);
                    }
                }

            } else if ((originView.equals("responsableComercial") || originView.equals(CONSULTA_IAS) || originView.equals(CONSULTA_RENTABILIDAD))
                            &&  listRoles.contains(ROLE_RESP_COMERCIAL.getNombre())) {

                if (Boolean.TRUE.equals(activos)) {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findActiveProjectsSelectorByRCByText(page, userTextFilter, idCiaEmpleado);
                    } else {
                        projects = proyectoRepository.findActiveProjectsSelectorByRC(page, idCiaEmpleado);
                    }
                } else {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findAllProjectsSelectorByRCByText(page, userTextFilter, idCiaEmpleado);
                    } else {
                        projects = proyectoRepository.findAllProjectsSelectorByRC(page, idCiaEmpleado);
                    }
                }

            } else if (originView.equals(CONSULTA_IAS) && listRoles.contains(ROLE_VALIDADOR.getNombre())) {

                if (Boolean.TRUE.equals(activos)) {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findActiveProjectsByValidadorByText(page, idCiaEmpleado, userTextFilter);
                    } else {
                        projects = proyectoRepository.findActiveProjectsByValidador(page, idCiaEmpleado);
                    }
                } else {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findAllProjectsByValidadorByText(page, idCiaEmpleado, userTextFilter);
                    } else {
                        projects = proyectoRepository.findAllProjectsByValidador(page, idCiaEmpleado);
                    }
                }

            } else if(originView.equals(SOLICITUD_SOBREESFUERZO) && idCiaEmpleadoSeleccionado != null){
                if (Boolean.TRUE.equals(activos)) {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findActiveProjectsByEmployeeOrRCByText(page, idCiaEmpleadoSeleccionado, userTextFilter);
                    } else {
                        projects = proyectoRepository.findActiveProjectsByEmployeeOrRC(page, idCiaEmpleadoSeleccionado);
                    }
                } else {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findAllProjectsByEmployeeByText(page, idCiaEmpleadoSeleccionado, userTextFilter);
                    } else {
                        projects = proyectoRepository.findAllProjectsByEmployee(page, idCiaEmpleadoSeleccionado);
                    }
                }
            }else if(originView.equals(PROYECTO_NEW) || originView.equals(PROYECTO)) {
                if (Boolean.TRUE.equals(activos)) {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findActiveProjectsPadreSelectorByText(page, userTextFilter);
                    } else {
                        projects = proyectoRepository.findActiveProjectsPadreSelector(page);
                    }
                } else {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findActiveProjectsPadreSelectorByText(page, userTextFilter);
                    } else {
                        projects = proyectoRepository.findActiveProjectsPadreSelector(page);
                    }
                }
            }
            else {
                //En el caso de que no exista ningun rol, se accederá a la misma lógica que en el caso de que se sea admin
                if (Boolean.TRUE.equals(activos)) {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findActiveProjectsSelectorByText(page, userTextFilter);
                    } else {
                        projects = proyectoRepository.findActiveProjectsSelector(page);
                    }
                } else {
                    if (!userTextFilter.isEmpty()) {
                        projects = proyectoRepository.findAllProjectsSelectorByText(page, userTextFilter);
                    } else {
                        projects = proyectoRepository.findAllProjectsSelector(page);
                    }
                }
            }
        }


        return new PageImpl<>(projects.getContent().stream().map(
                        pr -> new SelectorProyectosDTO(pr.getIdProyecto(), pr.getNombre(), pr.getFechaInicio(), pr.getFechaFin(),
                                pr.getEstadoProyecto().getNombre()))
                .collect(Collectors.toList()),
                page, projects.getTotalElements());
    }

    public List<PrProyectos> mergeLists(List<PrProyectos> proyectosList, List<PrProyectos> proyectosListUe) {
        if (proyectosListUe.isEmpty()) {
            return proyectosList;
        }

        // Lista final donde guardaremos el resultado
        List<PrProyectos> finalList = new ArrayList<>();

        // Un set para almacenar los ids de los proyectos ya agregados (para evitar duplicados)
        Set<Integer> ids = new HashSet<>();

        // Añadimos los elementos de la primera lista si no están ya en el set
        for (PrProyectos proyecto : proyectosList) {
            if (!ids.contains(proyecto.getIdProyecto())) {
                finalList.add(proyecto);
                ids.add(proyecto.getIdProyecto()); // Agregamos el id al set para controlar duplicados
            }
        }

        // Añadimos los elementos de la segunda lista (proyectosListUe) si no están ya en el set
        for (PrProyectos proyectoUe : proyectosListUe) {
            if (!ids.contains(proyectoUe.getIdProyecto())) {
                finalList.add(proyectoUe);
                ids.add(proyectoUe.getIdProyecto());
            }
        }

        return finalList;
    }
}

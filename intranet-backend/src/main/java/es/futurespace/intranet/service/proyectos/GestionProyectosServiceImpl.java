package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.validation.constraints.NotNull;
import java.math.BigInteger;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static es.futurespace.intranet.exception.ErroresEnum.*;
import static es.futurespace.intranet.utils.Constants.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

/**
 *  Clase y Servicio que implementa las operaciones descritas en la clase GestionProyectosService.
 *  Los metodos que tiene este servicio son utilizados en el panel principal de Gestion de Proyectos.
 */
@Service
public class GestionProyectosServiceImpl implements GestionProyectosService {

    private final EntityManager entityManager;

    private final ProyectoRepository proyectoRepository;

    private final ClienteRepository clienteRepository;

    private final UnidadEjecucionRepository unidadEjecucionRepository;

    @Autowired
    public GestionProyectosServiceImpl(EntityManager entityManager, ProyectoRepository proyectoRepository,
                                       ClienteRepository clienteRepository,
                                       UnidadEjecucionRepository unidadEjecucionRepository) {
        this.entityManager = entityManager;
        this.proyectoRepository = proyectoRepository;
        this.clienteRepository = clienteRepository;
        this.unidadEjecucionRepository = unidadEjecucionRepository;
    }

    // Constantes Para las vista del panel de Gestion de Proyectos
    private static final int FILTRORESPONSABLETECNICO = 1;
    private static final int FILTRORESPONSABLECOMERCIAL = 2;
    private static final int FILTROUNIDADEJECUCION = 3;
    private static final int FILTROTODOS = 4;


    // Logs
    private static final Logger log = LogManager.getLogger(GestionProyectosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();


    /**
     * Este método es para obtener una pagina con un DTO que contiene los datos del proyecto y unos flags para indicar si
     * tiene ofertas, equipo de trabajo o pedidos
     * @param pageable                  - Parámetro del tipo Pageable para la paginación. Incluye numero de Pagina, Tamaño, Parámetro por el que se ordena y sentido del orden (Ascendente/Descendente)
     * @param activos                   - Boleano que indica si son proyectos activos o no activos
     * @param filterOption              - Vista / Role  que se utiliza en el Front (RT,RC,Director, PM o TAM)
     * @param searchByCode              - String con el código de proyecto que se quiere buscar
     * @param searchByName              - String con el nombre del proyecto que se quiere buscar
     * @param estados                   - Estados que deben tener los proyectos por los que se quiere filtrar
     * @param filterStartDateStart      - El filtro para la fecha de inicio hace una búsqueda tal que
     *                                  filterStartDateStart <= fechaInicio <= filterStartDateEnd
     * @param filterStartDateEnd        - Para completar la función de filterStartDateStart
     * @param filterEndDateStart        - El filtro para la fecha de inicio hace una búsqueda tal que
     *                                  filterEndDateStart  <= fechaFin <= filterEndDateEnd
     * @param filterEndDateEnd          - Para completar la función de filterEndDateStart
     * @param unidadesEjecucionElegidas - Lista de ids de unidades de ejecución introducidos desde el Front para filtrar.
     * @param idsCliente                - no sirve para nada hasta averiguar para que narices lo querían
     * @return                          - Un objeto Page con los elementos a mostrar en la lista
     * @throws IntranetException        - Si salta un error en los métodos privados
     */
    public Page<GestionProyectosDTO> getGestionProyectosDTO(
            @NotNull Pageable pageable, @NotNull boolean activos,
            @NotNull Integer filterOption, String searchByCode, String searchByName, String filterStartDateStart,
            String filterStartDateEnd, String filterEndDateStart, String filterEndDateEnd,
            List<Integer> estados, List<Integer> unidadesEjecucionElegidas, List<Integer> idsCliente)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Page<PrProyectos> proyectos = this.getProyectosPageableGestionProyectos(pageable, activos, filterOption,
                    searchByCode, searchByName, filterStartDateStart, filterStartDateEnd, filterEndDateStart,
                    filterEndDateEnd, estados, unidadesEjecucionElegidas, idsCliente);

            return this.createGestionProyectosDTO(proyectos);
        }catch (IntranetException e){
            throw e;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(PROJECT_UNEXPECTED_ERROR_GETTING_LIST);
        }

    }
    /**
     * Este método del servicio obtiene de la base de datos la lista de proyectos para el Panel de gestión de proyectos.
     * Utiliza Paginación y es capaz de ordenar por cualquiera de los campos de forma ascendente o descendente.
     * las querys a base de datos están hecho a traver de querybuilder de forma dinámica y en función de la vista del
     * Front y/o Roles/Puesto del Usuario.
     *
     * @param pageable                  - Parametro del tipo Pageable para la paginacion. Incluye numero de Pagina, Tamaño, Parametro por el que se ordena y sentido del orden (Ascendente/Descendente)
     * @param activos                   - Boleano que indica si son proyectos activos o no activos
     * @param filterOption              - Vista / Role  que se utiliza en el Front (RT,RC,Director, PM o TAM)
     * @param searchByCode              - String con el código de proyecto que se quiere buscar
     * @param searchByName              - String con el nombre del proyecto que se quiere buscar
     * @param estados                   - Estados que deben tener los proyectos por los que se quiere filtrar
     * @param filterStartDateStart      - El filtro para la fecha de inicio hace una búsqueda tal que
     *                                  filterStartDateStart <= fechaInicio <= filterStartDateEnd
     * @param filterStartDateEnd        - Para completar la función de filterStartDateStart
     * @param filterEndDateStart        - El filtro para la fecha de inicio hace una búsqueda tal que
     *                                  filterEndDateStart  <= fechaFin <= filterEndDateEnd
     * @param filterEndDateEnd          - Para completar la función de filterEndDateStart
     * @param unidadesEjecucionElegidas - Lista de ids de unidades de ejecucion introducidos desde el Front para filtrar.
     * @return Lista de Proyectos (Page = Paginacion)
     */
    private Page<PrProyectos> getProyectosPageableGestionProyectos(
            @NotNull Pageable pageable, @NotNull boolean activos,
            @NotNull Integer filterOption, String searchByCode, String searchByName, String filterStartDateStart,
            String filterStartDateEnd, String filterEndDateStart, String filterEndDateEnd,
            List<Integer> estados, List<Integer> unidadesEjecucionElegidas, List<Integer> idsCliente
    ) throws IntranetException {
        long resultsNumber = 0;// Number of results of the query. It s used for pagination.
        List<PrProyectos> proyectosList = new ArrayList<>();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        //Para controlar si la instrucción que se añade es la primer y saber si se tiene que añadir un AND a la query
        boolean isTheFirstFilter = true;

        // Comprobamos el usuario en sesion
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if (empleado == null || empleado.getIdCiaEmpleado() == null) {
            log.error("[{}]- Unauthorized user trying to get project list", userLoggedIn);
            throw new IntranetException(FORBIDDEN);
        }
        log.info("[{}] - Getting project list", userLoggedIn);
        try {

            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT p.* FROM PR_PROYECTOS as p INNER JOIN CL_CLIENTES as cl on " +
                            "p.idCliente=cl.idCliente INNER JOIN CT_ESTADOS_PROYECTO as ep on " +
                            "p.idEstadoProyecto=ep.idEstadoProyecto ");

            //////////Este primer bloque es para limitar la búsqueda en función de si es RT, RC o TAM/SDM//////////////
            String resultLimitByRole = this.queryString2LimitByRolesAndPuesto(empleado);
            queryBuilder.append(resultLimitByRole);
            if (!resultLimitByRole.equals("")){
                isTheFirstFilter=false;
            }
            //////////////////////////////Fin de la limitación por roles y puestos//////////////////////////////////////

            ////////////////////////////Inicio del filtrado por las opciones de front//////////////////////////////////
            if (filterOption != FILTROTODOS){
                isTheFirstFilter = this.addFilterCommandsComboboxOptions(queryBuilder,filterOption,
                        unidadesEjecucionElegidas,isTheFirstFilter);
            }
            //////////////////////////////Fin del filtrado por las opciones de front//////////////////////////////////

            ///////////////////////////////////////Filtrado por activos o no/////////////////////////////////////////
            if (activos) {
                if (!isTheFirstFilter){
                    queryBuilder.append(" AND");
                }else {
                    isTheFirstFilter = false;
                    queryBuilder.append(" WHERE");
                }
                queryBuilder.append(" (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6)");
            }
            ////////////////////////////////////Fin de filtrado por activos o no/////////////////////////////////////

            ////////////////////////////////////Filtro por código de proyecto////////////////////////////////////////
            isTheFirstFilter = this.addFilterByProjectCode(queryBuilder,searchByCode,isTheFirstFilter);

            ////////////////////////////////////Filtro por nombre de proyecto////////////////////////////////////////
            isTheFirstFilter = this.addFilterByProjectName(queryBuilder,searchByName,isTheFirstFilter);

            //////////////////////////////Filtro por fecha de inicio del proyecto/////////////////////////////////////
            isTheFirstFilter = this.addFilterByFechaInicio(queryBuilder,filterStartDateStart,filterStartDateEnd,
                    isTheFirstFilter);

            //////////////////////////////////Filtro por fecha fin del proyecto//////////////////////////////////////
            isTheFirstFilter =  this.addFilterByFechaFin(queryBuilder,filterEndDateStart,filterEndDateEnd,
                    isTheFirstFilter);

            //////////////////////////////////////Filtro por estado del proyecto//////////////////////////////////////
            isTheFirstFilter =  this.addFilterByEstadoProyecto(queryBuilder,estados,isTheFirstFilter);

            //////////////////////////////////////Filtro por cliente del proyecto//////////////////////////////////////
            isTheFirstFilter =  this.addFilterByClientes(queryBuilder,idsCliente,isTheFirstFilter);

            ///////////////////////////////////////////Ordenar la lista//////////////////////////////////////////////
            this.addSortCommands(queryBuilder, pageable);

            /////////////////////////////////////////Ejecutar la consulta//////////////////////////////////////////////
            Query query = entityManager.createNativeQuery(queryBuilder.toString(),PrProyectos.class);
            query.setFirstResult((pageable.getPageNumber() ) * pageable.getPageSize());
            query.setMaxResults(pageable.getPageSize());

            List<?> data = query.getResultList();

            for (Object object : data){
                proyectosList.add((PrProyectos)object);
            }

            if (!proyectosList.isEmpty()) {
                resultsNumber = getResultsNumber(queryBuilder.toString());
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

        return new PageImpl<>(proyectosList,pageable,resultsNumber);
    }

    /**
     * Esté método es para generar una sección para filtrar en la búsqueda de la lista de proyectos y limitar los que
     * se pueden ver en función de si el empleado tiene rol de Admin, de RT, RC o si es TAM/SDM de algun cliente
     * @param empleado empleado que hace la consulta de los proyectos
     * @return String con lo que hay que añadir a la query de la consulta
     */
    private String queryString2LimitByRolesAndPuesto(@NotNull EmEmpleados empleado){
        //Como se van a revisar los roles para limitar los proyectos que puede ver, esto es para comprobar cada vez que
        //se miren los roles si ya tiene una limitación anterior y es necesario añadir un OR a la query
        boolean hasOneOrMoreLimitationByRol = false;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        StringBuilder queryBuilder = new StringBuilder();

        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null){
            log.info("[{}] - Employee has admin role and can see all projects", userLoggedIn);
            return "";
        }

        if(empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) != null) {
            log.info("[{}] - Employee has RC role, he can see projects where he is RC", userLoggedIn);
            queryBuilder.append(" WHERE (p.idCiaRC =").append(empleado.getIdCiaEmpleado());
            hasOneOrMoreLimitationByRol = true;
        }
        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) != null){
            log.info("[{}] - Employee has RT role, he can see projects where he is RT", userLoggedIn);
            if (hasOneOrMoreLimitationByRol){
                queryBuilder.append(" OR p.idCiaRT =").append(empleado.getIdCiaEmpleado());
            }else {
                queryBuilder.append(" WHERE (p.idCiaRT =").append(empleado.getIdCiaEmpleado());
                hasOneOrMoreLimitationByRol = true;
            }
        }
        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) != null){
            log.info("[{}] - Employee has Director role, he can see projects where he is Director of the execution " +
                    "unit", userLoggedIn);
            List<Integer> unidadesEjecucionList = unidadEjecucionRepository.findIdUnidadEjecucionByIdCiaDirector(
                    empleado.getIdCiaEmpleado());
            String unidadesEjecucion = unidadesEjecucionList.toString().replace("[", "(")
                    .replace("]", ")");
            if (hasOneOrMoreLimitationByRol){
                queryBuilder.append(" OR p.idUnidadEjecucion IN ").append(unidadesEjecucion);
            }else {
                queryBuilder.append(" WHERE (p.idUnidadEjecucion IN ").append(unidadesEjecucion);
                hasOneOrMoreLimitationByRol = true;
            }
        }
        if (empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto() || empleado.getIdPuesto() == PuestosEnum.SDM.getIdPuesto()){
            log.info("[{}] - Employee is TAM or SDM, he can see projects where he is TAM or SDM of client", userLoggedIn);
            if (hasOneOrMoreLimitationByRol){
                queryBuilder.append(" OR cl.idCiaEmpleadoTamSdm =").append(empleado.getIdCiaEmpleado());
            }else {
                queryBuilder.append(" WHERE (cl.idCiaEmpleadoTamSdm =").append(empleado.getIdCiaEmpleado());
                hasOneOrMoreLimitationByRol = true;
            }
        }

        queryBuilder.append(")");


        return queryBuilder.toString();
    }

    ////////////////////////////////////////Filtrar por código de proyecto //////////////////////////////////////////

    /**
     * Método para añadir las instrucciones necesarias para filtrar por el código de proyecto
     * @param queryBuilder el objeto query builder al que hay que añadir las instrucciones
     * @param codeFilter el contenido del filtro por código
     * @param isTheFirstFilter un booleano para saber si este es el primer filtro que se añade, de ello depende que haya
     *                         que añadir al principio un WHERE o un AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     *          que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByProjectCode(@NotNull StringBuilder queryBuilder, String codeFilter,
                                           @NotNull boolean isTheFirstFilter){
        if (codeFilter==null || codeFilter.equals("") || codeFilter.equals("undefined")){
            return isTheFirstFilter;
        }
        if (isTheFirstFilter){
            queryBuilder.append(" WHERE");
        }else {
            queryBuilder.append(" AND");
        }
        queryBuilder.append(" (p.idProyecto LIKE (CONCAT('%','").append(codeFilter).append("','%')))");

        return false;

    }
    ////////////////////////////////////////Filtrar por nombre de proyecto ///////////////////////////////////////////
    /**
     * Método para añadir las instrucciones necesarias para filtrar por el nombre del proyecto
     * @param queryBuilder el objeto query builder al que hay que añadir las instrucciones
     * @param nameFilter el contenido del filtro por nombre
     * @param isTheFirstFilter un booleano para saber si este es el primer filtro que se añade, de ello depende que haya
     *                         que añadir al principio un WHERE o un AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     *          que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByProjectName(@NotNull StringBuilder queryBuilder, String nameFilter,
                                           @NotNull boolean isTheFirstFilter){
        if (nameFilter==null || nameFilter.equals("") || nameFilter.equals("undefined")){
            return isTheFirstFilter;
        }
        if (isTheFirstFilter){
            queryBuilder.append(" WHERE");
        }else {
            queryBuilder.append(" AND");
        }
        queryBuilder.append(" (LOWER(p.nombre) LIKE LOWER(CONCAT('%','").append(nameFilter).append("','%')))");

        return false;

    }
    ////////////////////////////////////Filtrar por fecha de inicio del proyecto////////////////////////////////////////
    /**
     * Método para añadir las instrucciones necesarias para filtrar por la fecha de inicio del proyecto
     * @param queryBuilder el objeto StringBuilder al que hay que añadir las instrucciones
     * @param fechaInicioConsulta la consulta va a ser tal que fechaInicioConsulta <= fechaInicio <= fechaFinConsulta
     * @param fechaFinConsulta el otro parámetro para completar la consulta
     * @param isTheFirstFilter un booleano para saber si este es el primer filtro que se añade, de ello depende que haya
     *                         que añadir al principio un WHERE o un AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     *          que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     * @throws IntranetException si ha habido algún error al intentar convertir las fechas a objetos tipo Date
     */
    private boolean addFilterByFechaInicio(
            @NotNull StringBuilder queryBuilder, String fechaInicioConsulta, String fechaFinConsulta,
            @NotNull boolean isTheFirstFilter) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Date dateInicioConsulta = null;
        Date dateFinConsulta = null;
        try{
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            if (fechaInicioConsulta!=null && !fechaInicioConsulta.equals("")){
                dateInicioConsulta = Date.valueOf(LocalDate.parse(fechaInicioConsulta,formatter));
            }
            if (fechaFinConsulta!=null && !fechaFinConsulta.equals("")){
                dateFinConsulta = Date.valueOf(LocalDate.parse(fechaFinConsulta,formatter));
            }

        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(ERROR_PARSING_DATES_OF_FILTERS);
        }

        if (dateInicioConsulta==null && dateFinConsulta==null){
            return isTheFirstFilter;
        }

        if (isTheFirstFilter){
            queryBuilder.append(" WHERE");
        }else {
            queryBuilder.append(" AND");
        }

        if (dateInicioConsulta==null){
            queryBuilder.append("(p.fechaInicio <= '").append(dateFinConsulta).append("')");
        }else if (dateFinConsulta==null){
            queryBuilder.append("(p.fechaInicio >= '").append(dateInicioConsulta).append("')");
        }else {
            queryBuilder.append("(p.fechaInicio >= '").append(dateInicioConsulta).append("' AND p.fechaInicio <= '")
                    .append(dateFinConsulta).append("')");
        }

        return false;
    }
    ///////////////////////////////////////Filtrar por fecha fin del proyecto////////////////////////////////////////
    /**
     * Método para añadir las instrucciones necesarias para filtrar por la fecha fin del proyecto
     * @param queryBuilder el objeto StringBuilder al que hay que añadir las instrucciones
     * @param fechaInicioConsulta la consulta va a ser tal que fechaInicioConsulta <= fechaFin <= fechaFinConsulta
     * @param fechaFinConsulta el otro parámetro para completar la consulta
     * @param isTheFirstFilter un booleano para saber si este es el primer filtro que se añade, de ello depende que haya
     *                         que añadir al principio un WHERE o un AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     *          que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     * @throws IntranetException si ha habido algún error al intentar convertir las fechas a objetos tipo Date
     */
    private boolean addFilterByFechaFin(
            @NotNull StringBuilder queryBuilder, String fechaInicioConsulta, String fechaFinConsulta,
            @NotNull boolean isTheFirstFilter) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Date dateInicioConsulta = null;
        Date dateFinConsulta = null;
        try{
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            if (fechaInicioConsulta!=null && !fechaInicioConsulta.equals("")){
                dateInicioConsulta = Date.valueOf(LocalDate.parse(fechaInicioConsulta,formatter));
            }
            if (fechaFinConsulta!=null && !fechaFinConsulta.equals("")){
                dateFinConsulta = Date.valueOf(LocalDate.parse(fechaFinConsulta,formatter));
            }

        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(ERROR_PARSING_DATES_OF_FILTERS);
        }

        if (dateInicioConsulta==null && dateFinConsulta==null){
            return isTheFirstFilter;
        }

        if (isTheFirstFilter){
            queryBuilder.append(" WHERE");
        }else {
            queryBuilder.append(" AND");
        }

        if (dateInicioConsulta==null){
            queryBuilder.append("(p.fechaFin <= '").append(dateFinConsulta).append("')");
        }else if (dateFinConsulta==null){
            queryBuilder.append("(p.fechaFin >= '").append(dateInicioConsulta).append("')");
        }else {
            queryBuilder.append("(p.fechaFin >= '").append(dateInicioConsulta).append("' AND p.fechaFin <= '")
                    .append(dateFinConsulta).append("')");
        }

        return false;
    }
    ////////////////////////////////////////Filtrar por las opciones de front/////////////////////////////////////////

    /**
     * Método para añadir las instrucciones necesarias para filtrar los resultados por los parámetros seleccionados en el
     * desplegable principal
     * @param queryBuilder StringBuilder a editar
     * @param opcionSelecciona Numero indicando la opcion de filtrado seleccionada
     * @param unidadesEjecucionElegidas Unidades de ejecución seleccionadas si corresponde
     * @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade para saber si hay que
     *                         añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     *          que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     * @throws IntranetException si hay un fallo al validar las unidades de ejecución
     */
    private boolean addFilterCommandsComboboxOptions(@NotNull StringBuilder queryBuilder, @NotNull int opcionSelecciona,
                                                  List<Integer> unidadesEjecucionElegidas, @NotNull boolean isTheFirstFilter)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        try {
            if (opcionSelecciona == FILTRORESPONSABLETECNICO) {
                log.info("[{}] - Filter by projects where employee is RT", userLoggedIn);
                if (isTheFirstFilter){
                    queryBuilder.append(" WHERE");
                }else {
                    queryBuilder.append(" AND");
                }
                queryBuilder.append(" p.idCiaRT = ").append(empleado.getIdCiaEmpleado());
                return false;
            } else if (opcionSelecciona == FILTRORESPONSABLECOMERCIAL) {
                log.info("[{}] - Filter by projects where employee is RC", userLoggedIn);
                if (isTheFirstFilter){
                    queryBuilder.append(" WHERE");
                }else {
                    queryBuilder.append(" AND");
                }
                queryBuilder.append(" p.idCiaRC = ").append(empleado.getIdCiaEmpleado());
                return false;
            }  else if (opcionSelecciona == FILTROUNIDADEJECUCION && !unidadesEjecucionElegidas.isEmpty()) {
                log.info("[{}] - Filter by execution units", userLoggedIn);
                if (isTheFirstFilter){
                    queryBuilder.append(" WHERE");
                }else {
                    queryBuilder.append(" AND");
                }
                validExecutionUnits(unidadesEjecucionElegidas, SecurityUtils.getCurrentUserLogin());
                queryBuilder.append(" p.idUnidadEjecucion IN ").append(unidadesEjecucionElegidas.toString()
                        .replace("[", "(").replace("]", ")"));
                return false;
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return isTheFirstFilter;
    }
    ////////////////////////////////////////Filtrar por estado de proyecto//////////////////////////////////////////////
    /**
     * Método para añadir las instrucciones correspondientes para filtrar por el estado seleccionado
     * @param queryBuilder StringBuilder a editar
     * @param estados lista con los ids de los estados por los que hay que filtrar
     * @param isTheFirstFilter @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade
     *                         para saber si hay que añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     *          que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByEstadoProyecto(@NotNull StringBuilder queryBuilder, List<Integer> estados,
                                           @NotNull boolean isTheFirstFilter){
        if (estados == null || estados.isEmpty()){
            return isTheFirstFilter;
        }
        if (isTheFirstFilter){
            queryBuilder.append(" WHERE");
        }else {
            queryBuilder.append(" AND");
        }
        queryBuilder.append(" p.idEstadoProyecto IN ").append(estados.toString()
                .replace("[", "(").replace("]", ")"));

        return false;
    }

    ////////////////////////////////////////Filtrar por clientes del proyecto//////////////////////////////////////////////
    /**
     * Método para añadir las instrucciones correspondientes para filtrar por los clientes seleccionados
     * @param queryBuilder StringBuilder a editar
     * @param clientes lista con los ids de los clientes por los que hay que filtrar
     * @param isTheFirstFilter @param isTheFirstFilter booleano que indica si este el el primer filtrado que se añade
     *                         para saber si hay que añadir una sentencia AND
     * @return el valor que tenia previamente isTheFirstFilter si no se ha aplicado ninguna instrucción por el hecho de
     *          que el contenido del filtro esté vacío o no sea valido, false si se ha añadido la instrucción
     */
    private boolean addFilterByClientes(@NotNull StringBuilder queryBuilder, List<Integer> clientes,
                                              @NotNull boolean isTheFirstFilter){
        if (clientes == null || clientes.isEmpty()){
            return isTheFirstFilter;
        }
        if (isTheFirstFilter){
            queryBuilder.append(" WHERE");
        }else {
            queryBuilder.append(" AND");
        }
        queryBuilder.append(" p.idCliente IN ").append(clientes.toString()
                .replace("[", "(").replace("]", ")"));

        return false;
    }

    /////////////////////////////////////////Ordenar la lista///////////////////////////////////////////////////////

    /**
     * Método para añadir a la instrucción los comandos necesarios para ordenar la lista
     * @param queryBuilder el objeto query builder que hay que modificar
     * @param pageable un objeto Pageable con los datos de como hay que ordenar
     */
    private void addSortCommands(@NotNull StringBuilder queryBuilder, @NotNull Pageable pageable){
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
        return ((BigInteger) query.getSingleResult()).longValue();
    }

    /**
     * Metodo que valida una lista de unidades de ejecucion
     *
     * @throws IntranetException - Lanza la excepcion si no son validos
     */
    private void validExecutionUnits(List<Integer> unidadesEjecucionElegidas, String userLoggedIn) throws IntranetException {
        List<Integer> resultList = unidadEjecucionRepository.getUnidadesEjecucionValidas(unidadesEjecucionElegidas);

        if (!resultList.isEmpty()) {
            for (Integer id : unidadesEjecucionElegidas) {
                if (!resultList.contains(id)) {
                    log.error("[{}] - One execution unit Ids not valid", userLoggedIn);
                    throw new IntranetException(ErroresEnum.INVALID_EXECUTION_UNIT_PROYECTO);
                }
            }
        } else {
            log.error("[{}] - Execution unit Ids not valid", userLoggedIn);
            throw new IntranetException(ErroresEnum.INVALID_EXECUTION_UNIT_PROYECTO);
        }
    }

    /**
     * Metodo que valida una lista de ids de cliente
     *
     * @throws IntranetException - Lanza la excepcion si no son validos
     */
    public void validClients(List<Integer> idsCliente, String userLoggedIn) throws IntranetException {


        // Validamos que los ids de cliente existen:

        List<Integer> validClients = clienteRepository.getNumberValidClients(idsCliente);

        if (validClients == null || validClients.isEmpty()) {
            log.error("[{}] - Clients Ids not valid", userLoggedIn);
            throw new IntranetException(ErroresEnum.INVALID_CLIENT_ID); // Si algun id de cliente no es valido lanzamos la excepcion
        } else {
            for (Integer id : idsCliente) {
                if (validClients.contains(id)) {
                    log.error("[{}] - Execution unit Ids not valid", userLoggedIn);
                    throw new IntranetException(ErroresEnum.INVALID_EXECUTION_UNIT_PROYECTO);
                }
            }
        }

        // Comprobamos el usuario en sesion
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {

            List<Integer> clientesUsuario = clienteRepository.getNumberValidClientsfromTAM(idsCliente, empleado.getIdCiaEmpleado());
            if (clientesUsuario == null || clientesUsuario.isEmpty()) {
                log.error("[{}] - Client PM or TAM Ids not valid", userLoggedIn);
                throw new IntranetException(ErroresEnum.INVALID_CLIENT_PM_TAM);
            }

        }
    }

    /**
     * Metodo que crea una lista de GestionProyectoDTO pasandole una lista de Proyectos.
     *  Un contiene un {@link es.futurespace.intranet.entity.proyectos.PrProyectos} y
     *  varios boleanos que indican si tiene o equipo de trabajo
     * @param listaProyectos - Lista de proyectos de la que se crea el DTO
     * @return listaGestionProyectosDTO - Lista de ya formada
     */
    public Page<GestionProyectosDTO>createGestionProyectosDTO(Page<PrProyectos> listaProyectos){
        List<GestionProyectosDTO> listaGestionProyectosDTO = new ArrayList<>();
        for(PrProyectos proyecto : listaProyectos){
            listaGestionProyectosDTO.add(new GestionProyectosDTO(proyecto,checkEquipoTrabajo(proyecto),checkOferta(proyecto),checkPedido(proyecto)));
        }
        return new PageImpl<>(listaGestionProyectosDTO, listaProyectos.getPageable(), listaProyectos.getTotalElements());
    }

    /**
     * Metodo que compreba si el proyecto introducido por parametros tiene equipo de trabajo. Para tener equipo de trabajo,
     * debe tener asignado a algun empleado ademas de al Responsable Tecnico
     * @param proyecto - Proyecto a comprobar si tiene equipo de trabajo
     * @return booleano que indica si tiene o no
     */
    private boolean checkEquipoTrabajo(PrProyectos proyecto){
        boolean tieneEquipoTrabajo = false;
        Integer resultado = proyectoRepository.checkWorkTeam(proyecto.getIdProyecto());
        if((proyecto.getIdCiaRT()!=null && resultado>1)||(proyecto.getIdCiaRT()==null && resultado>0)){ // Si tiene algun empleado aparte del PL, se considera que tiene equipo de trabajo
            tieneEquipoTrabajo=true;
        }
        return tieneEquipoTrabajo;
    }

    /**
     * Metodo que compreba si el proyecto introducido por parametros tiene oferta subida.
     * @param proyecto - Proyecto a comprobar si tiene oferta
     * @return booleano que indica si tiene o no
     */
    private boolean checkOferta(PrProyectos proyecto){
        boolean tieneOferta = false;
        Integer idP=proyecto.getIdProyecto();
        Integer resultado = proyectoRepository.checkOffers(idP).get(0);
        if(resultado>0){
            tieneOferta=true;
        }
        return tieneOferta;
    }

    /**
     * Metodo que compreba si el proyecto introducido por parametros tiene pedido subido.
     * @param proyecto - Proyecto a comprobar si tiene pedido
     * @return booleano que indica si tiene o no
     */
    private boolean checkPedido(PrProyectos proyecto){
        boolean tienePedido = false;
        Integer resultado = proyectoRepository.checkDelivery(proyecto.getIdProyecto());
        if(resultado>0){
            tienePedido=true;
        }
        return tienePedido;
    }


}

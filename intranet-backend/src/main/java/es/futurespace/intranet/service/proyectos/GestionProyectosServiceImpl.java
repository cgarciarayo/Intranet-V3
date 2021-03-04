package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.controller.mantenimiento.UnidadesEjecucionController;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.EstadosProyectoRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 *  Clase y Servicio que implementa las operaciones descritas en la clase GestionProyectosService.
 *  Los metodos que tiene este servicio son utilizados en el panel principal de Gestion de Proyectos.
 */
@Service
public class GestionProyectosServiceImpl implements GestionProyectosService {
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";


    @Autowired
    private EntityManager em;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UnidadEjecucionRepository unidadEjecucionRepository;


    // Constantes Para las vista del panel de Gestion de Proyectos
    private static final int FiltroResponsableTecnico = 1;
    private static final int FiltroResponsableComercial = 2;
    private static final int FiltroUnidadEjecucion = 3;
    private static final int FiltroResponsableTecnicoyComercial = 5;
    private static final int rolTodos = 4;
    private static final int rolAdmin = 6;
    private static final int rolPM_TAM = 7;

    // Logs
    private static final Logger log = LogManager.getLogger(GestionProyectosServiceImpl.class);

    /**
     * Este metodo del servicio obtiene de la base de datos la lista de proyectos para el Pandel de gestion de proyectos. Utiliza Paginacion y es capaz de ordenar por cualquiera de los campos de forma ascendente o descentente.
     * las querys a base de datos estan hecho a traver de querybuilder de forma dinamica y en funcion de la vista del Front y/o Roles/Puesto del Usuario.
     *
     * @param pageable                  - Parametro del tipo Pageable para la paginacion. Incluye numero de Pagina, Tamaño, Parametro por el que se ordena y sentido del orden (Ascendente/Descendente)
     * @param activos                   - Boleano que indica si son proyectos activos o no activos
     * @param userTextFilter            - String que se utiliza para filtrar por Código, Nombre, Código Padre, Estado o Cliente. Input de busqueda.
     * @param rol                       - Vista / Role  que se utiliza en el Front (RT,RC,Director, PM o TAM)
     * @param unidadesEjecucionElegidas - Lista de ids de unidades de ejecucion introducidos desde el Front para filtrar.
     * @return Lista de Proyectos (Page = Paginacion)
     */
    public Page<PrProyectos> getProyectosPageableGestionProyectos(Pageable pageable, boolean activos, String userTextFilter, int rol,
                                                                  List<Integer> unidadesEjecucionElegidas, List<Integer> idsCliente) throws IntranetException {
        long resultsNumber = 0;// Number of results of the query. It s used for pagination.
        List<PrProyectos> proyectos = new ArrayList<>();

        // Comprobamos el usuario en sesion
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if (empleado == null || empleado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
        try {

            StringBuilder queryBuilder = new StringBuilder();
            queryBuilder.append("SELECT p.idProyecto,p.nombre,p.fechaInicio,p.fechaFin,c.nombre AS nombrecliente,p.idProyectoPadre," +
                    "p.fechaGarantia,ep.idEstadosProyecto," +
                    "ep.nombre AS nombreEstado,p.idResponsablePR,p.idResponsableCM")
                    .append(" FROM PR_PROYECTOS p,CLT_CLIENTES c, CT_ESTADOS_PROYECTO ep")
                    .append(" WHERE p.idCliente = c.idCliente")
                    .append(" AND p.idEstadosProyecto = ep.idEstadosProyecto ");


            if (rol == FiltroResponsableTecnico) {
                queryBuilder.append(" AND p.idResponsablePR = ").append(empleado.getIdEmpleado());
            } else if (rol == FiltroResponsableComercial) {
                queryBuilder.append(" AND p.idResponsableCM = ").append(empleado.getIdEmpleado());
            } else if (rol == FiltroResponsableTecnicoyComercial) {
                queryBuilder.append(" AND ( p.idResponsableCM = ").append(empleado.getIdEmpleado())
                        .append(" OR p.idResponsablePR = ").append(empleado.getIdEmpleado() + ")");
            } else if (rol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (rol == FiltroUnidadEjecucion || rol == rolAdmin) {
                if (!unidadesEjecucionElegidas.isEmpty()) {
                    validExecutionUnits(unidadesEjecucionElegidas, SecurityUtils.getCurrentUserLogin());
                    queryBuilder.append(" AND p.idUnidadEjecucion IN ").append(unidadesEjecucionElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
            } else if (rol == rolPM_TAM) {
                if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.idCliente IN ").append("(SELECT idCliente FROM CLT_CLIENTES WHERE idCiaEmpleadoTAM =" + empleado.getIdEmpleado() + ")");
                    } else {
                        queryBuilder.append(" AND p.idCliente IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
                    queryBuilder.append(" AND idUnidadEjecucion IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");

                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.idCliente IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }
            if (activos) {
                queryBuilder.append(" AND (p.idEstadosProyecto=3 OR p.idEstadosProyecto=4 OR p.idEstadosProyecto=6)");
                       // .append(" AND (((p.fechaGarantia IS NULL AND p.fechaFin >= CURDATE()) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= CURDATE())))");
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.idProyecto LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.nombre) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.idProyectoPadre) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.nombre) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.nombre) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }



            // sort by column
            if (pageable.getSort() != null) {
                String sort = "";
                String orderBy = "";
                Iterator<Sort.Order> i = pageable.getSort().iterator();
                while (i.hasNext()) { // solo va a tener un resultado
                    Sort.Order order = i.next();
                    orderBy = order.getProperty();
                    sort = order.getDirection().name();
                }
                if (orderBy != null && (!orderBy.equals(""))) {
                    switch (orderBy) {
                        case "proyecto.idProyecto":
                            queryBuilder.append(" ORDER BY p.idProyecto");
                            break;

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

                        case "proyecto.proyectopadre.id":
                            queryBuilder.append(" ORDER BY p.idProuyectoPadre");
                            break;

                        case "proyecto.cliente.nombre":
                            queryBuilder.append(" ORDER BY c.nombre");
                            break;

                        case "proyecto.estadosProyecto.nombre":
                            queryBuilder.append(" ORDER BY ep.nombre");
                            break;

                        default:
                            break;
                    }

                    queryBuilder.append(" ").append(sort);
                }
            }

            Query query = em.createNativeQuery(queryBuilder.toString());
            query.setFirstResult((pageable.getPageNumber()-1 ) * pageable.getPageSize());
            query.setMaxResults(pageable.getPageSize());

            List<Object[]> data = query.getResultList();

            if (!data.isEmpty()) {
                resultsNumber = getResultsNumber(queryBuilder.toString());
            }

            for (Object[] fields : data) {
                PrProyectos datosProyecto = new PrProyectos();
                PrProyectos datosProyectoPadre = new PrProyectos();
                CltClientes datosCliente = new CltClientes();
                datosProyecto.setId(Integer.valueOf(fields[0].toString()));
                datosCliente.setIdCliente(clienteRepository.findByNombreLike(fields[4].toString()).getIdCliente());
                datosCliente.setNombre(fields[4].toString());
                datosProyecto.setIdCliente(datosCliente.getIdCliente());
                datosProyecto.setCliente(datosCliente);
                if (fields[5] != null) {
                    datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
                }
                datosProyecto.setFechaInicio(new Date(((Timestamp) fields[2]).getTime()));
                datosProyecto.setNombre(fields[1].toString());
                if (fields[3] != null) {
                    datosProyecto.setFechaFin(new Date(((Timestamp) fields[3]).getTime()));
                }
                if (fields[6] != null) {
                    datosProyecto.setFechaGarantia(new Date(((Timestamp) fields[6]).getTime()));
                }
                CtEstadosProyecto estadosProyecto = new CtEstadosProyecto(Integer.valueOf(fields[7].toString()), fields[8].toString());
                datosProyecto.setIdEstadoproyecto(Integer.valueOf(fields[7].toString()));
                datosProyecto.setEstadoProyecto(estadosProyecto);
                datosProyecto.setIdProyectoPadre(datosProyectoPadre);

                EmEmpleados empleadoResponsableAux = new EmEmpleados();
                if (fields[9] != null) {
                    empleadoResponsableAux.setIdEmpleado(Integer.valueOf(fields[9].toString()));
                }
                datosProyecto.setResponsablePR(empleadoResponsableAux);
                datosProyecto.setIdResponsablePR(empleadoResponsableAux.getIdCiaEmpleado());
                EmEmpleados empleadoComercialAux = new EmEmpleados();
                if (fields[10] != null) {
                    empleadoComercialAux.setIdEmpleado(Integer.valueOf(fields[10].toString()));
                }
                datosProyecto.setResponsableCM(empleadoComercialAux);
                datosProyecto.setIdResponsableCM(empleadoComercialAux.getIdCiaEmpleado());

                proyectos.add(datosProyecto);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        return new PageImpl<>(proyectos, pageable, resultsNumber);
    }

///////////////

    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    private long getResultsNumber(String queryAux) {
        Query query = em.createNativeQuery("SELECT COUNT(*) FROM (" + queryAux + ") AS total;");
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
                    log.error(LOG_ERROR_RESPONSE + "Ejecution Units Ids not valid. Throwing {}",
                            userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.INVALID_EXECUTION_UNIT_PROYECTO);
                }
            }
        } else {
            log.error(LOG_ERROR_RESPONSE + "Ejecution Units Ids not valid. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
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

        if (validClients.isEmpty() || validClients == null) {
            log.error(LOG_ERROR_RESPONSE + "Clients Ids not valid. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_CLIENT_ID); // Si algun id de cliente no es valido lanzamos la excepcion
        } else {
            for (Integer id : idsCliente) {
                if (validClients.contains(idsCliente)) {
                    log.error(LOG_ERROR_RESPONSE + "Ejecution Units Ids not valid. Throwing {}",
                            userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.INVALID_EXECUTION_UNIT_PROYECTO);
                }
            }
        }

        // Comprobamos el usuario en sesion
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {

            List<Integer> clientesUsuario = clienteRepository.getNumberValidClientsfromTAM(idsCliente, empleado.getIdCiaEmpleado());
            if (clientesUsuario.isEmpty() || clientesUsuario == null) {
                log.error(LOG_ERROR_RESPONSE + "Ejecution Units Ids not valid. Throwing {}",
                        userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_CLIENT_PM_TAM);
            }

        } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
            //List<Integer> clientesUsuario = proyectoRepository.getAllIdCiaClientFromPM(idsCliente, empleado.getIdCiaEmpleado());

            //if (clientesUsuario.isEmpty() || clientesUsuario == null) {
            //    log.error(LOG_ERROR_RESPONSE + "Ejecution Units Ids not valid. Throwing {}",
            //            userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            //    throw new IntranetException(ErroresEnum.INVALID_CLIENT_PM_TAM);
            //}
        }
    }

    /**
     * Metodo que crea una lista de GestionProyectoDTO pasandole una lista de Proyectos.
     *  Un contiene un {@link es.futurespace.intranet.entity.proyectos.PrProyectos} y
     *  varios boleanos que indican si tiene o equipo de trabajo
     * @param listaProyectos - Lista de proyectos de la que se crea el DTO
     * @return listaGestionProyectosDTO - Lista de ya formada
     */
    public List<GestionProyectosDTO>createGestionProyectosDTO(List<PrProyectos> listaProyectos, String trid){
        List<GestionProyectosDTO> listaGestionProyectosDTO = new ArrayList<>();
        for(PrProyectos proyecto : listaProyectos){
            listaGestionProyectosDTO.add(new GestionProyectosDTO(proyecto,checkEquipoTrabajo(proyecto,trid),checkOferta(proyecto,trid),checkPedido(proyecto,trid)));
        }
        return listaGestionProyectosDTO;
    }

    /**
     * Metodo que compreba si el proyecto introducido por parametros tiene equipo de trabajo. Para tener equipo de trabajo,
     * debe tener asignado a algun empleado ademas de al Responsable Tecnico
     * @param proyecto - Proyecto a comprobar si tiene equipo de trabajo
     * @param trid - Id usuario que hace la peticion
     * @return booleano que indica si tiene o no
     */
    private boolean checkEquipoTrabajo(PrProyectos proyecto, String trid){
        boolean tieneEquipoTrabajo = false;
        Integer resultado = proyectoRepository.checkWorkTeam(proyecto.getIdProyecto());
        if(resultado>1){ // Si tiene algun empleado aparte del PL, se considera que tiene equipo de trabajo
            tieneEquipoTrabajo=true;
        }
        return tieneEquipoTrabajo;
    }

    /**
     * Metodo que compreba si el proyecto introducido por parametros tiene oferta subida.
     * @param proyecto - Proyecto a comprobar si tiene oferta
     * @param trid - Id usuario que hace la peticion
     * @return booleano que indica si tiene o no
     */
    private boolean checkOferta(PrProyectos proyecto,  String trid){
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
     * @param trid - Id usuario que hace la peticion
     * @return booleano que indica si tiene o no
     */
    private boolean checkPedido(PrProyectos proyecto, String trid){
        boolean tienePedido = false;
        Integer resultado = proyectoRepository.checkDelivery(proyecto.getIdProyecto());
        if(resultado>0){
            tienePedido=true;
        }
        return tienePedido;
    }


}

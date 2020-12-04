package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.Cliente;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.PuestosEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.math.BigInteger;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 *  Clase y Servicio que implementa las operaciones descritas en la clase GestionProyectosService.
 *  Los metodos que tiene este servicio son utilizados en el panel principal de Gestion de Proyectos.
 */
@Service
public class GestionProyectosServiceImpl implements GestionProyectosService{

    @Autowired
    private EntityManager em;

    @Autowired
    private EmpleadoRepository empleadoRepository;


    // Constantes Para las vista del panel de Gestion de Proyectos
    private static final int rolRT = 1;
    private static final int rolRC = 2;
    private static final int rolDirector = 3;
    private static final int rolRCRT = 5;
    private static final int rolTodos = 4;
    private static final int rolAdmin=6;
    private static final int rolPM_TAM = 7;

    // Logs
    private static final Logger log = LogManager.getLogger(GestionProyectosServiceImpl.class);

    /**
     *  Este metodo del servicio obtiene de la base de datos la lista de proyectos para el Pandel de gestion de proyectos. Utiliza Paginacion y es capaz de ordenar por cualquiera de los campos de forma ascendente o descentente.
     *  las querys a base de datos estan hecho a traver de querybuilder de forma dinamica y en funcion de la vista del Front y/o Roles/Puesto del Usuario.
     * @param pageable - Parametro del tipo Pageable para la paginacion. Incluye numero de Pagina, Tamaño, Parametro por el que se ordena y sentido del orden (Ascendente/Descendente)
     * @param activos - Boleano que indica si son proyectos activos o no activos
     * @param userTextFilter - String que se utiliza para filtrar por Código, Nombre, Código Padre, Estado o Cliente. Input de busqueda.
     * @param rol - Vista / Role  que se utiliza en el Front (RT,RC,Director, PM o TAM)
     * @param unidadesEjecucionElegidas - Lista de ids de unidades de ejecucion introducidos desde el Front para filtrar.
     * @param idsCliente - Lista de ids declientes introducidos desde el Front para filtrar.
     * @return Lista de Proyectos (Page = Paginacion)
     */
    @SuppressWarnings({"DuplicateExpressions", "StringConcatenationInsideStringBufferAppend", "unchecked"})
    public Page<Proyecto> getProyectosPageableGestionProyectos(Pageable pageable, boolean activos, String userTextFilter, int rol, List<Long> unidadesEjecucionElegidas, List<Long> idsCliente) throws IntranetException {
        long resultsNumber=0;// Number of results of the query. It s used for pagination.
        List<Proyecto> proyectos = new ArrayList<>();

        // Comprobamos el usuario en sesion
        Empleado empleado = SecurityUtils.getCurrentUser();
        if(empleado == null || empleado.getIdEmpleadoCia()== null ){
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        try {
            StringBuilder queryBuilder = new StringBuilder();
            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE,p.F_GARANTIA,ep.idEstadosProyecto," +
                    "ep.nombre,p.ID_RESPONSABLE_PR,p.ID_RESPONSABLE_CM")
                    .append(" FROM PR_PROYECTOS p, PR_CLIENTES c, CT_ESTADOS_PROYECTO ep")
                    .append(" WHERE p.ID_CLIENTE = c.ID_CLIENTE")
                    .append(" AND p.ID_ESTADO_PRO = ep.idEstadosProyecto ");

            if (rol == rolRT) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getId());
            } else if (rol == rolRC) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getId());
            } else if (rol == rolRCRT) {
                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getId())
                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getId() + ")");
            } else if (rol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (rol == rolDirector || rol==rolAdmin) {
                if(!unidadesEjecucionElegidas.isEmpty()) {
                    queryBuilder.append(" AND p.ID_SECCION IN ").append(unidadesEjecucionElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
            } else if (rol == rolPM_TAM) {
                if ((empleado.getPuestos().getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getId() + ")");
                    } else {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdEmpleadoCia() + ")");

                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.nombre) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos) {
                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
            }

            // sort by column
            if(pageable.getSort()!=null){
                String sort = "";
                String orderBy = "";
                Iterator<Sort.Order> i = pageable.getSort().iterator();
                while (i.hasNext()) { // solo va a tener un resultado
                    Sort.Order order = i.next();
                    orderBy = order.getProperty();
                    sort = order.getDirection().name();
                }
                if(orderBy != null && (!orderBy.equals(""))) {
                    switch (orderBy) {
                        case "proyecto.id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO");
                            break;

                        case "proyecto.descripcion":
                            queryBuilder.append(" ORDER BY p.TX_NOMBRE");
                            break;

                        case "proyecto.finicio":
                            queryBuilder.append(" ORDER BY p.F_INICIO");
                            break;

                        case "proyecto.ffin":
                            queryBuilder.append(" ORDER BY p.F_FIN");
                            break;

                        case "proyecto.fgarantia":
                            queryBuilder.append(" ORDER BY p.F_GARANTIA");
                            break;

                        case "proyecto.proyectopadre.id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO_PADRE");
                            break;

                        case "proyecto.cliente.descripcion":
                            queryBuilder.append(" ORDER BY c.TX_NOMBRE");
                            break;

                        case "proyecto.estadopro.nombre":
                            queryBuilder.append(" ORDER BY ep.nombre");
                            break;

                        default:
                            break;
                    }

                    queryBuilder.append(" ").append(sort);
                }
            }

            Query query = em.createNativeQuery(queryBuilder.toString());
            query.setFirstResult((pageable.getPageNumber()-1) * pageable.getPageSize());
            query.setMaxResults(pageable.getPageSize());

            List<Object[]> data = query.getResultList();

            if(!data.isEmpty()){
                resultsNumber = getResultsNumber(queryBuilder.toString());
            }

            for (Object[] fields : data) {
                Proyecto datosProyecto = new Proyecto();
                Proyecto datosProyectoPadre = new Proyecto();
                Cliente datosCliente = new Cliente();
                datosProyecto.setId(Long.valueOf(fields[0].toString()));
                datosCliente.setDescripcion(fields[4].toString());
                datosProyecto.setCliente(datosCliente);
                if(fields[5]!=null){
                    datosProyectoPadre.setId(Long.valueOf(fields[5].toString()));
                }
                datosProyecto.setDescripcion(fields[1].toString());
                datosProyecto.setFinicio((Date) fields[2]);
                datosProyecto.setFfin((Date) fields[3]);
                datosProyecto.setFgarantia((Date) fields[6]);
                CtEstadosProyecto estadosProyecto = new CtEstadosProyecto((Integer) fields[7],(String) fields[8]);
                datosProyecto.setEstadopro(estadosProyecto);
                datosProyecto.setProyectopadre(datosProyectoPadre);

                Empleado empleadoResponsableAux = new Empleado();
                if(fields[9]!=null) {
                    empleadoResponsableAux.setId(Long.valueOf(fields[9].toString()));
                }
                datosProyecto.setEmpresponsable(empleadoResponsableAux);
                Empleado empleadoComercialAux = new Empleado();
                if(fields[10]!=null) {
                    empleadoComercialAux.setId(Long.valueOf(fields[10].toString()));
                }
                datosProyecto.setEmpcomercial(empleadoComercialAux);

                proyectos.add(datosProyecto);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        return new PageImpl<>(proyectos,pageable,resultsNumber);
    }

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private long getResultsNumber(String queryAux){
        Query query = em.createNativeQuery("SELECT COUNT(*) FROM ("+ queryAux +") AS total;");
        return  ((BigInteger) query.getSingleResult()).longValue();
    }

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Metodo que valida una lista de unidades de ejecucion
     * @throws IntranetException - Lanza la excepcion si no son validos
     */
    public void validExecutionUnits(List<Long> unidadesEjecucionElegidas,String trid) throws IntranetException {

        log.debug("[{}] Validando Lista de Unidades de Ejecucion [{}]", trid, unidadesEjecucionElegidas);

        Query query = em.createNativeQuery("SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION ORDER BY idUnidadEjecucion ASC");
        List <Integer> resultList = query.getResultList();
        List <Long> validIds = resultList.stream().map(Long::valueOf).collect(Collectors.toList());

        if (!validIds.isEmpty()) {
            boolean notValidExecutionUnitsIds = unidadesEjecucionElegidas.stream().anyMatch(id -> !validIds.contains(id));
            if (notValidExecutionUnitsIds) {
                throw new IntranetException(ErroresEnum.INVALID_EXECUTION_UNIT_PROYECTO);
            }
        }

    }

    /**
     * Metodo que valida una lista de ids de cliente
     * @throws IntranetException - Lanza la excepcion si no son validos
     */
    public void validClients(List<Long> idsCliente,String trid) throws IntranetException {

        log.debug("[{}] Validando Lista codigos de cliente [{}]", trid, idsCliente);

        // Validamos que los ids de cliente existen:

        Query query = em.createNativeQuery("SELECT ID_CLIENTE FROM PR_CLIENTES ORDER BY ID_CLIENTE ASC");
        List <Integer> resultList = query.getResultList();
        List <Long> validIds = resultList.stream().map(Long::valueOf).collect(Collectors.toList()); // Lista codigos de cliente validos


        if (!validIds.isEmpty()) {
            boolean notValidClientIds = idsCliente.stream().anyMatch(id -> !validIds.contains(id));
            if (notValidClientIds) {
                throw new IntranetException(ErroresEnum.INVALID_CLIENT_ID); // Si algun id de cliente no es valido lanzamos la excepcion
            }
        }
        ////////////////////////////////////////////////////////////////////////////////////////////////////////////////

        // Validamos que el Id de cliente Introducido es un id al que debemos tener acceso (Somos TAM o PM de ese cliente):

        // Comprobamos el usuario en sesion
        Empleado empleado = SecurityUtils.getCurrentUser();
        if(empleado == null || empleado.getIdEmpleadoCia()== null ){
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        if ((empleado.getPuestos().getIdPuesto()  == PuestosEnum.TAM.getIdPuesto())) {
            query = em.createNativeQuery("SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getId());
            resultList = query.getResultList();
            List <Long> clientesUsuario = resultList.stream().map(Long::valueOf).collect(Collectors.toList());

            if (!clientesUsuario.isEmpty()) {
                boolean notValidClientIdsUsuario = idsCliente.stream().anyMatch(id -> !clientesUsuario.contains(id));
                if (notValidClientIdsUsuario) {
                    throw new IntranetException(ErroresEnum.INVALID_CLIENT_PM_TAM);
                }
            }

        } else if (empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
            query = em.createNativeQuery("SELECT ID_CLIENTE FROM PR_PROYECTOS p WHERE p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM = "+empleado.getIdEmpleadoCia()+")");
            resultList = query.getResultList();
            List <Long> clientesUsuario = resultList.stream().map(Long::valueOf).collect(Collectors.toList());

            if (!clientesUsuario.isEmpty()) {
                boolean notValidClientIdsUsuario = idsCliente.stream().anyMatch(id -> !clientesUsuario.contains(id));
                if (notValidClientIdsUsuario) {
                    throw new IntranetException(ErroresEnum.INVALID_CLIENT_PM_TAM); // Si algun id de cliente no es valido lanzamos la excepcion
                }
            }
        }


    }

    /**
     * Metodo que crea una lista de GestionProyectoDTO pasandole una lista de Proyectos.
     *  Un contiene un {@link Proyecto} y
     *  varios boleanos que indican si tiene o equipo de trabajo
     * @param listaProyectos - Lista de proyectos de la que se crea el DTO
     * @return listaGestionProyectosDTO - Lista de ya formada
     */
    public List<GestionProyectosDTO>createGestionProyectosDTO(List<Proyecto> listaProyectos, String trid){
        log.debug("[{}] createGestionProyectosDTO [{}]", trid, listaProyectos);
        List<GestionProyectosDTO> listaGestionProyectosDTO = new ArrayList<>();
        for(Proyecto proyecto : listaProyectos){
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
    private boolean checkEquipoTrabajo(Proyecto proyecto, String trid){
        log.debug("[{}] checkEquipoTrabajo [{}]", trid, proyecto);
        boolean tieneEquipoTrabajo = false;
        String queryAux = "SELECT * FROM CM_PROYECTO_EMPLEADO WHERE ID_PROYECTO = "+ proyecto.getId();
        Query query = em.createNativeQuery("SELECT COUNT(*) FROM ("+ queryAux +") AS total;");
        Long resultado = ((BigInteger) query.getSingleResult()).longValue();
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
    private boolean checkOferta(Proyecto proyecto,  String trid){
        log.debug("[{}]checkOferta [{}]", trid, proyecto);
        boolean tieneOferta = false;
        String queryAux = "SELECT * FROM PR_OFERTAS WHERE idProyecto = "+ proyecto.getId();
        Query query = em.createNativeQuery("SELECT COUNT(*) FROM ("+ queryAux +") AS total;");
        Long resultado = ((BigInteger) query.getSingleResult()).longValue();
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
    private boolean checkPedido(Proyecto proyecto, String trid){
        log.debug("[{}] checkPedido [{}]", trid, proyecto);
        boolean tienePedido = false;
        String queryAux = "SELECT * FROM PR_PEDIDOS WHERE ID_PROYECTO = "+ proyecto.getId();
        Query query = em.createNativeQuery("SELECT COUNT(*) FROM ("+ queryAux +") AS total;");
        Long resultado = ((BigInteger) query.getSingleResult()).longValue();
        if(resultado>0){
            tienePedido=true;
        }
        return tienePedido;
    }


}

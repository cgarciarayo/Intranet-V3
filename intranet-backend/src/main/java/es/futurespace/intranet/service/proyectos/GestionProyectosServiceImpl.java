package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.EstadosProyectoRepository;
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
import java.util.ArrayList;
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
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private EstadosProyectoRepository estadosProyectoRepository;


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
    public Page<PrProyectos> getProyectosPageableGestionProyectos(Pageable pageable, boolean activos, String userTextFilter, int rol,
                                                                  List<Integer> unidadesEjecucionElegidas, List<Integer> idsCliente) throws IntranetException {
        Integer resultsNumber=0;// Number of results of the query. It s used for pagination.
        List<PrProyectos> proyectos = new ArrayList<>();

        // Comprobamos el usuario en sesion
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if(empleado == null || empleado.getIdCiaEmpleado()== null ){
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        try {
            // Y EVITAR EL USO DE FIELDS[]
            PageRequest pageRequest= PageRequest.of(pageable.getPageNumber()-1,pageable.getPageSize());
            Page<PrProyectos> datas=proyectoRepository.findAll(pageRequest);
            List<PrProyectos> data = datas.getContent();
            //TODO ROLES NO REPRESENTA A LOS ROLES DEL EMPLEADO, SINO OPCION DE FILTRO. CAMBIAR NOMBRES DE VARIABLES Y
            // CORREGIR TRATAMIENTO DESDE EL FRONT CON LOS ROLES DE VERDAD Y OPCION DE FILTRO SELECCIONADA. REVISAR CODIGO ANTIGUO.
            /*if (rol == rolRT) {
                queryBuilder.append(" AND p.idResponsablePR = ").append(empleado.getIdEmpleado());
            } else if (rol == rolRC) {
                queryBuilder.append(" AND p.idResponsableCM = ").append(empleado.getIdEmpleado());
            } else if (rol == rolRCRT) {
                queryBuilder.append(" AND ( p.idResponsableCM = ").append(empleado.getIdEmpleado())
                        .append(" OR p.idResponsablePR = ").append(empleado.getIdEmpleado() + ")");
            } else if (rol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (rol == rolDirector || rol==rolAdmin) {
                if(!unidadesEjecucionElegidas.isEmpty()) {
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
                    queryBuilder.append(" AND p.idUnidadEjecucion  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");

                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.idCliente IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }*/

            /*if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.idProyecto LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.nombre) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.idProyectoPadre) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.nombre) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.nombre) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos) {
                queryBuilder.append(" AND (((p.fechaGarantia IS NULL AND p.fechaFin >= CURDATE()) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= CURDATE())))")
                        .append(" AND (p.idEstadosProyecto = 3 OR p.idEstadosProyecto = 4 OR p.idEstadosProyecto = 6)");
            }*/

            // sort by column
            /*if(pageable.getSort()!=null){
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

                        case "proyecto.idProyectoPadre.idProyecto":
                            queryBuilder.append(" ORDER BY p.idProyectoPadre");
                            break;

                        case "proyecto.cliente.nombre":
                            queryBuilder.append(" ORDER BY c.nombre");
                            break;

                        case "proyecto.estadoproyecto.nombre":
                            queryBuilder.append(" ORDER BY ep.nombre");
                            break;

                        default:
                            break;
                    }

                    queryBuilder.append(" ").append(sort);
                }
            }*/

            //Query query = em.createNativeQuery(queryBuilder.toString());
            //query.setFirstResult((pageable.getPageNumber()-1) * pageable.getPageSize());
            //query.setMaxResults(pageable.getPageSize());
            // TODO CAMBIAR LA QUERY PARA QUE NO DEVUELVA UN LISTADO DE OBJECT[] SINO UN OBJETO DE TIPO PROYECTO O DTO PROYECTO


            if(!data.isEmpty()){
                resultsNumber = getNumberOfProjects();
            }

            for (PrProyectos fields : data) {
                PrProyectos datosProyecto = new PrProyectos();
                PrProyectos datosProyectoPadre = new PrProyectos();
                CltClientes datosCliente = new CltClientes();
                datosProyecto.setId(fields.getIdProyecto());
                datosCliente.setNombre(clienteRepository.findByIdCliente(fields.getIdCliente()).getNombre());
                datosProyecto.setCliente(datosCliente);
                if(fields.getIdProyectoPadre()!=null){
                    datosProyectoPadre.setId(fields.getIdProyectoPadre());
                }
                datosProyecto.setNombre(fields.getNombre());
                datosProyecto.setFechaInicio(fields.getFechaInicio());
                datosProyecto.setFechaFin(fields.getFechaFin());
                datosProyecto.setFechaGarantia(fields.getFechaGarantia());
                //CtEstadosProyecto estadosProyecto = new CtEstadosProyecto(fields.getIdEstadoproyecto(),
                //        estadosProyectoRepository.getEstadoProyectoById(fields.getIdEstadoproyecto()).getNombre());
                datosProyecto.setEstadoProyecto(fields.getEstadoProyecto());
                datosProyecto.setIdProyectoPadre(datosProyectoPadre);

                EmEmpleados empleadoResponsableAux = new EmEmpleados();
                if(fields.getResponsablePR()!=null) {
                    empleadoResponsableAux.setIdEmpleado(fields.getIdResponsablePR());
                }
                datosProyecto.setResponsablePR(empleadoResponsableAux);
                EmEmpleados empleadoComercialAux = new EmEmpleados();
                if(fields.getIdResponsableCM()!=null) {
                    empleadoComercialAux.setIdEmpleado(fields.getIdResponsableCM());
                }
                datosProyecto.setResponsableCM(empleadoComercialAux);

                proyectos.add(datosProyecto);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        return new PageImpl<>(proyectos,pageable,resultsNumber);
    }

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private Integer getNumberOfProjects(){
        return proyectoRepository.getNumberOfAllProjects();
    }

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Metodo que valida una lista de unidades de ejecucion
     * @throws IntranetException - Lanza la excepcion si no son validos
     */
    public void validExecutionUnits(List<Integer> unidadesEjecucionElegidas,String trid) throws IntranetException {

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
    public void validClients(List<Integer> idsCliente,String trid) throws IntranetException {

        log.debug("[{}] Validando Lista codigos de cliente [{}]", trid, idsCliente);

        // Validamos que los ids de cliente existen:

        Query query = em.createNativeQuery("SELECT idCliente FROM CLT_CLIENTES ORDER BY idCliente ASC");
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
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if(empleado == null || empleado.getIdCiaEmpleado()== null ){
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        if ((empleado.getIdPuesto()  == PuestosEnum.TAM.getIdPuesto())) {
            query = em.createNativeQuery("SELECT idCliente FROM CLT_CLIENTES WHERE idCiaEmpleadoTAM =" + empleado.getIdEmpleado());
            resultList = query.getResultList();
            List <Long> clientesUsuario = resultList.stream().map(Long::valueOf).collect(Collectors.toList());

            if (!clientesUsuario.isEmpty()) {
                boolean notValidClientIdsUsuario = idsCliente.stream().anyMatch(id -> !clientesUsuario.contains(id));
                if (notValidClientIdsUsuario) {
                    throw new IntranetException(ErroresEnum.INVALID_CLIENT_PM_TAM);
                }
            }

        } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
            query = em.createNativeQuery("SELECT ID_CLIENTE FROM PR_PROYECTOS p WHERE p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM = "+empleado.getIdCiaEmpleado()+")");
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

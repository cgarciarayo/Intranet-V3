package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.MesEjecucionDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.TipoCalculoRentabilidadRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRentRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.DateUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.text.ParseException;
import java.util.*;

import static es.futurespace.intranet.utils.enums.RolesEnum.*;


@Service
public class EjecucionesServiceImpl implements EjecucionesService {

    private static final String IA_CRON = "CRON VOLCADO DE DATOS IAS";

    private static final Logger log = LoggerFactory.getLogger(EjecucionesServiceImpl.class);

    private final AuthenticationFacade principal;

    private final EjecucionesRepository ejecucionesRepository;

    private final RolesEmpleadoRepository rolesEmpleadoRepository;

    private final ProyectoRepository proyectoRepository;

    private final RtEstadosRentabilidadRepository estadosRentabilidadRepository;

    private final IaImputacionesHorasRepository iaImputacionesHorasRepository;

    private final EmpleadosRepository empleadosRepository;

    private final PuestosRepository puestosRepository;
    private final TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository;

    private final EjecucionesRentRepository ejecucionesRentRepository;


    public EjecucionesServiceImpl(EjecucionesRepository ejecucionesRepository, EjecucionesRentRepository ejecucionesRentRepository, RolesEmpleadoRepository rolesEmpleadoRepository,
                                  ProyectoRepository proyectoRepository,
                                  RtEstadosRentabilidadRepository estadosRentabilidadRepository,
                                  IaImputacionesHorasRepository iaImputacionesHorasRepository,
                                  EmpleadosRepository empleadosRepository,
                                  PuestosRepository puestosRepository,
                                  AuthenticationFacade principal,
                                  TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository) {
        this.ejecucionesRepository = ejecucionesRepository;
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;
        this.proyectoRepository = proyectoRepository;
        this.estadosRentabilidadRepository = estadosRentabilidadRepository;
        this.iaImputacionesHorasRepository = iaImputacionesHorasRepository;
        this.empleadosRepository = empleadosRepository;
        this.puestosRepository = puestosRepository;
        this.principal = principal;
        this.tipoCalculoRentabilidadRepository = tipoCalculoRentabilidadRepository;
        this.ejecucionesRentRepository = ejecucionesRentRepository;
    }

    @Override
    public Page<RtEjecucionesRent> obtenerEjecucionesCreadasOModificadasDesde(Date fecha, Pageable pageable) {
        return ejecucionesRentRepository.obtenerEjecucionesCreadasOModificadasDesde(fecha, pageable);
    }


    ////////////////////////////////////////////////Obtención de datos//////////////////////////////////////////////

    /**
     * Método para obtener los datos de ejecución de un proyecto
     *
     * @param idProyecto El id del proyecto del que se quieren los datos
     * @return un DTO con las ejecuciones divididas en Maps para cada tipo de dato y el map en formato <String,Double>
     * Con la fecha y el valor
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProyectoEjecucionDTO> getEjecucionesByIdProyecto(Integer idProyecto) {
        return ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto, ProyectoEjecucionDTO.class);
    }

    /**
     * Método que devuelve una lista de DTO de la distribucion de ingresos por mes
     *
     * @param fechaInicio  fecha donde comienza la búsqueda
     * @param fechaFin     fecha donde acaba la búsqueda
     * @param idsProjects  lista de ids de los Proyectos
     * @param idsUnit      lista de ids de las Unidades de Ejecución
     * @param idsCostumers lista de ids de los clientes
     * @param filterActive variable que indica si el filtro "ver activas" está activado (true) o desactivado (false)
     * @param rolEmpleado  variable establecida desde el front para distinguir desde que sección del menú lateral se
     *                     realiza la consulta
     * @return una lista de DTO de la distribución de mensual de ingresos
     **/
    @Override
    public List<DistribucionRentabilidadDTO> getAllProjectsExecution(Date fechaInicio, Date fechaFin, List<Integer> idsProjects,
                                                                     List<Integer> idsUnit, List<Integer> idsCostumers, Boolean filterActive, String rolEmpleado) {
        Integer idCiaEmpleado;
        try {
            idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();
        } catch (IntranetException e) {
            throw new RuntimeException("No se pudo obtener el ID de la compañía del empleado", e);
        }

        List<String> listRoles = rolesEmpleadoRepository.findNombreRolesByIdCiaEmpleado(idCiaEmpleado);

        List<DistribucionRentabilidadDTO> result = new ArrayList<>();
        List<RtEjecuciones> projects = new ArrayList<>();
        List<RtEjecuciones> allExecutions = new ArrayList<>();

        /* Comprobaciones que evaluan los proyectos y las ejecuciones de proyectos según el rol que tiene el empleado
           y desde la sección que se realiza la consulta (rolEmpleado) */

        //Rol Admin y sección RRHH o DIRECTORES --> rolEmpleado = A
        if (listRoles.contains(ROLE_ADMIN.getNombre()) && Objects.equals(rolEmpleado, "A")){

            projects = ejecucionesRepository.getAllEjecuciones(new java.sql.Date(fechaInicio.getTime()),
                    new java.sql.Date(fechaFin.getTime()),
                    idsProjects, idsUnit, idsCostumers, filterActive);

            allExecutions = ejecucionesRepository.getAllExecutionProjects(new java.sql.Date(fechaInicio.getTime()),
                    new java.sql.Date(fechaFin.getTime()),
                    idsProjects, idsUnit, idsCostumers, filterActive);
        } else {
            //Rol PL y sección PROJECT LEADER --> rolEmpleado = P
            if(listRoles.contains(ROLE_JEFE_PROYECTO.getNombre()) && Objects.equals(rolEmpleado, "P")){
                projects = ejecucionesRepository.getAllEjecucionesRT(new java.sql.Date(fechaInicio.getTime()),
                        new java.sql.Date(fechaFin.getTime()), idCiaEmpleado,
                        idsProjects, idsUnit, idsCostumers, filterActive);

                allExecutions = ejecucionesRepository.getAllExecutionProjectsRT(new java.sql.Date(fechaInicio.getTime()),
                        new java.sql.Date(fechaFin.getTime()), idCiaEmpleado,
                        idsProjects, idsUnit, idsCostumers, filterActive);

            //Rol RC y sección RESPONSABLE COMERCIAL --> rolEmpleado = A
            } else if (listRoles.contains(ROLE_RESP_COMERCIAL.getNombre()) && Objects.equals(rolEmpleado, "R")) {
                projects = ejecucionesRepository.getAllEjecucionesRC(new java.sql.Date(fechaInicio.getTime()),
                        new java.sql.Date(fechaFin.getTime()), idCiaEmpleado,
                        idsProjects, idsUnit, idsCostumers, filterActive);

                allExecutions = ejecucionesRepository.getAllExecutionProjectsRC(new java.sql.Date(fechaInicio.getTime()),
                        new java.sql.Date(fechaFin.getTime()), idCiaEmpleado,
                        idsProjects, idsUnit, idsCostumers, filterActive);
            } else {
                // Si no entra en ninguna de las condiciones se evaluan como la primera
                projects = ejecucionesRepository.getAllEjecuciones(new java.sql.Date(fechaInicio.getTime()),
                        new java.sql.Date(fechaFin.getTime()),
                        idsProjects, idsUnit, idsCostumers, filterActive);

                allExecutions = ejecucionesRepository.getAllExecutionProjects(new java.sql.Date(fechaInicio.getTime()),
                        new java.sql.Date(fechaFin.getTime()),
                        idsProjects, idsUnit, idsCostumers, filterActive);
            }
        }


        // Agrupar ejecuciones por proyecto y mes
        Map<Integer, Map<String, MesEjecucionDTO>> executionsByProjectAndMonth = new HashMap<>();

        for (RtEjecuciones ejecucion : allExecutions) {
            int projectId = ejecucion.getIdProyecto();
            String month = DateUtil.formatMonthDate(ejecucion.getMes());

            // Si no existe un registro de ese proyecto y mes, lo inicializamos sin argumentos
            executionsByProjectAndMonth
                    .computeIfAbsent(projectId, k -> new HashMap<>())
                    .computeIfAbsent(month, k -> {
                        MesEjecucionDTO mes = new MesEjecucionDTO();
                        mes.setMonth(month);  // Asignamos el mes después de crear el objeto
                        mes.setProgress(0.0F);  // Inicializamos a 0 para evitar valores nulos
                        mes.setEarnings(0.0F);  // Inicializamos a 0 para evitar valores nulos
                        return mes;
                    });

            MesEjecucionDTO mes = executionsByProjectAndMonth.get(projectId).get(month);

            // Asignar valores de progress o earnings dependiendo del tipo de cálculo
            if (ejecucion.getIdTipoCalculoRentabilidad() == 1) {
                mes.setProgress(ejecucion.getValor().floatValue());
            } else if (ejecucion.getIdTipoCalculoRentabilidad() == 2) {
                mes.setEarnings(ejecucion.getValor().floatValue());
            }
        }

        Set<Integer> projectCodes = new HashSet<>();

        // Procesamos los proyectos
        for (RtEjecuciones element : projects) {
            DistribucionRentabilidadDTO project = new DistribucionRentabilidadDTO();
            project.setCode(element.getIdProyecto());
            project.setName(element.getProyecto().getNombre());
            project.setUnitExecution(element.getProyecto().getUnidadEjecucion() != null ? element.getProyecto().getUnidadEjecucion().getNombre() : "");
            project.setDevelopmentType(element.getProyecto().getTipoDesarrollo().getNombre());
            project.setClient(element.getProyecto().getCliente().getNombre());
            project.setFechaInicio(DateUtil.formatDate(element.getProyecto().getFechaInicio()));
            project.setFechaFin(DateUtil.formatDate(element.getProyecto().getFechaFin()));
            project.setFechaGarantia(element.getProyecto().getFechaGarantia() != null ? DateUtil.formatDate(element.getProyecto().getFechaGarantia()) : "");

            // Obtener ejecuciones de ese proyecto por mes
            Map<String, MesEjecucionDTO> projectExecutions = executionsByProjectAndMonth.getOrDefault(element.getIdProyecto(), new HashMap<>());

            // Añadir solo meses con datos válidos
            List<MesEjecucionDTO> listMesDTO = new ArrayList<>(projectExecutions.values());

            // Ordenar los meses usando el método getFecha() que devuelve un objeto Date
            listMesDTO.sort(Comparator.comparing(mes -> {
                try {
                    return mes.getFecha();
                } catch (ParseException e) {
                    throw new RuntimeException("Error parsing date: " + mes.getMonth(), e);
                }
            }));

            // Agregar el proyecto a la lista de resultados si tiene ejecuciones
            if (projectCodes.add(project.getCode()) && !listMesDTO.isEmpty()) {
                project.setMonths(listMesDTO);
                result.add(project);
            }
        }

        return result;
    }







}

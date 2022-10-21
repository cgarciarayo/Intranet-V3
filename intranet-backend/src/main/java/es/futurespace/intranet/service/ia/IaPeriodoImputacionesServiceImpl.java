package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.dto.ia.EmpleadosIaDTO;
import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import es.futurespace.intranet.dto.ia.IAsPasadasDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaPeriodoImputacionesRepository;
import es.futurespace.intranet.repository.ia.ImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.springframework.data.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.*;
import java.util.stream.Collectors;

import static es.futurespace.intranet.exception.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
public class IaPeriodoImputacionesServiceImpl implements IaPeriodoImputacionesService {

    private static final Logger log = LogManager.getLogger(IaPeriodoImputacionesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final Integer COMPLETADA = 2;
    private static final Integer VALIDADA = 3;
    private static final Integer RECHAZADA = 4;
    private static final String WITHOUT_MANAGER_OR_ADMIN_ROLE = "[{}] - User has not manager role or admin role ";


    private final IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository;

    private final PeriodoImputacionesRepository periodoImputacionesRepository;

    private final EmpleadosRepository empleadosRepository;

    private final IaImputacionesHorasRepository imputacionesHorasRepository;

    private final ImputacionesProyectosRepository imputacionesProyectosRepository;

    private final ProyectoRepository proyectosRepository;

    @Autowired
    public IaPeriodoImputacionesServiceImpl(IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository,
                                            PeriodoImputacionesRepository periodoImputacionesRepository, EmpleadosRepository empleadosRepository,
                                            IaImputacionesHorasRepository imputacionesHorasRepository, ImputacionesProyectosRepository imputacionesProyectosRepository,
                                            ProyectoRepository proyectosRepository) {
        this.iaPeriodoImputacionesRepository = iaPeriodoImputacionesRepository;
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.empleadosRepository = empleadosRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.proyectosRepository = proyectosRepository;
    }




    private List<IaPeriodoImputaciones> ias;

    @Override
    public List<IAsPasadasDTO> getData(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> estadosIAs) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            List<IAsPasadasDTO> list;

            if (estadosIAs.isEmpty()) {
                ias = iaPeriodoImputacionesRepository.getIAsEmployeeBetween(idCiaEmpleado, fechaInicio, fechaFin);
                list = this.builderIAPasadaDTO(ias);
            } else {
                ias = iaPeriodoImputacionesRepository.getIAsEmployeeDateState(idCiaEmpleado, fechaInicio, fechaFin, estadosIAs);
                list = this.builderIAPasadaDTO(ias);
            }

            return list;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    @Override
    public List<IaPeriodoImputaciones> getAll() {
        return iaPeriodoImputacionesRepository.findAll();
    }

    @Override
    public List<IaPeriodoImputaciones> getDataWithOutDates(Integer idCiaEmpleado, List<Integer> estadosIAs) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            if (estadosIAs.isEmpty()) {
                ias = iaPeriodoImputacionesRepository.findAllIasEmployee(idCiaEmpleado);
            } else {
                ias = iaPeriodoImputacionesRepository.getDataWithOutDates(idCiaEmpleado, estadosIAs);
            }

            return ias;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<ImputacionesProyectoDTO> getIaAdmin(Date fechaInicio, Date fechaFin, List<Integer> idEstadoImputacion) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            if (idEstadoImputacion == null || idEstadoImputacion.get(0) == 7) {
                ias = periodoImputacionesRepository.getAllIaPeriodoImputacionesFromAdmin(fechaInicio, fechaFin);
            } else {
                ias = periodoImputacionesRepository.getAllIaPeriodoImputacionesEstadosFromAdmin(fechaInicio, fechaFin, idEstadoImputacion.get(0));
            }

            //Lista sobre la que se iran añadiendo los objetos del DTO que se retornará
            List<ImputacionesProyectoDTO> imputacionesSemanalesDTOList = new ArrayList<>();

            //Bucle para recorrer la lista obtenida de IA periodo imputaciones
            for (IaPeriodoImputaciones ia : ias) {
                //Cada vez que se reproduzca el bucle crearé objetos discretos para ir añadiendo datos a las listas
                ImputacionesProyectoDTO imputacionesProyectoDTO = new ImputacionesProyectoDTO();

                EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(ia.getIdCiaEmpleado());


                if (ia.getIdEstadoImputacion() == null) {
                    imputacionesProyectoDTO.setIdEstadoImputacion(6);
                } else {
                    imputacionesProyectoDTO.setIdEstadoImputacion(ia.getIdEstadoImputacion());
                }


                //Objeto EmpleadoDTO que generare a raíz de un empleado, para insertarlo en ImputacionPryectosDTO
                EmpleadosIaDTO empleadosIaDTO = new EmpleadosIaDTO();
                empleadosIaDTO.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
                empleadosIaDTO.setNombre(empleado.getNombre());
                empleadosIaDTO.setPrimerApellido(empleado.getPrimerApellido());
                empleadosIaDTO.setSegundoApellido(empleado.getSegundoApellido());

                List<IaImputacionesProyectos> imputacionesProyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(ia.getIdPeriodoImputacion());
                List<Float> arrayList = new ArrayList<>();
                for (IaImputacionesProyectos imputacionesProyecto : imputacionesProyectos) {
                    List<Float> horasProyecto = imputacionesHorasRepository.getHorasImputadasByIdImputacionProyecto(fechaInicio, fechaFin, imputacionesProyecto.getIdImputacionProyecto());
                    arrayList.addAll(horasProyecto);
                }

                List<Pair<Float, Integer>> horasImputadas = new ArrayList<>();

                for (Float ih : arrayList) {
                    horasImputadas.add(Pair.of(ih, 0));
                }

                empleadosIaDTO.setHorasImputadas(horasImputadas);

                imputacionesProyectoDTO.setEmpleados(empleadosIaDTO);
                imputacionesSemanalesDTOList.add(imputacionesProyectoDTO);
            }

            return imputacionesSemanalesDTOList;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve las imputaciones de los empleados pendientes de validar del pasado al proyecto 0 al mánager
     *
     * @return ias, lista de imputaciones de actividad de los empleados
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de manager
     */

    @Override
    public Map<Integer, Map<Integer, Map<String, List<ValidacionIAsHorasDTO>>>> getImputacionesPendientesValidar(Integer idEstadoImputacion, String vistaOrigen) throws IntranetException {

        List<CtRoles> roles = SecurityUtils.getCurrentUser().getRoles();
        List<String> nombreRoles = new ArrayList<>();
        List<Integer> idImputacionesProyectos = new ArrayList<>();

        for (CtRoles rol : roles) {
            String nombreRol = rol.getNombre();
            nombreRoles.add(nombreRol);
        }

        Calendar c = Calendar.getInstance();
        java.util.Date today = c.getTime();
        c.add(Calendar.DATE, -7);
        java.util.Date lastWeek = c.getTime();
        java.sql.Date sqlLastWeekDate = new java.sql.Date(lastWeek.getTime());

        List<Integer> idEmpleadosManager = empleadosRepository.getEmployeeIdCiaByIdCiaManager(SecurityUtils.getCurrentUser().getIdCiaEmpleado());

        //Si el empleado tiene rol de manager busco tambien las imputaciones al proyecto 0 de los empleados de los que es manager
        if (nombreRoles.contains("ROLE_MANAGER") && ( vistaOrigen.equals("Manager"))){
            //Obtengo los id's de los periodos de imputación desde una semana atrás, en estado pendiente, al proy 0, de la lista de empleados de los que soy manager
            List<Integer> idPeriodosImputacionesManager = periodoImputacionesRepository.getIdPeriodoImputacionesPendientesValidar (sqlLastWeekDate, idEstadoImputacion, 0, idEmpleadosManager);
            //Obtengo los id's de las imputaciones al proyecto 0 de los periodos anteriores
            List<Integer> idImputacionesProyectosManager = imputacionesProyectosRepository.getIdImputacionProyectoByProyectosAndIdImputacion(idPeriodosImputacionesManager, Collections.singletonList(0), idEstadoImputacion);
            idImputacionesProyectos.addAll(idImputacionesProyectosManager);
        }

        //Mapa cuyo string hará referencia al periodo de imputación junto con la lista que contendrá la imputación de cada dia
        Map<String, List<ValidacionIAsHorasDTO>> mapIdEmpleadoImputaciones;
        //Mapa que relacionará el idCia del empelado con el mapa anterior
        Map<Integer, Map<String, List<ValidacionIAsHorasDTO>>> mapIdEmpleadoPeriodo;
        //Mapa que relacionará al proyecto 0 con el mapa anterior
        Map<Integer, Map<Integer,Map<String, List<ValidacionIAsHorasDTO>>>> result = new TreeMap<>();



            mapIdEmpleadoPeriodo = new TreeMap<>();

            //Recorro los empleados de los que se es Mánager

            for (Integer idEmpleado : idEmpleadosManager) {

                mapIdEmpleadoImputaciones = new TreeMap<>();

                //Accedo a las imputaciones del emplado al proyecto 0
                List<ValidacionIAsHorasDTO> iaHorasEmpleado = imputacionesHorasRepository.getIasEmployeeByIdAndImputacionProyectoAndIdProyecto(idEmpleado, idImputacionesProyectos, 0);


                //En el caso de que existan imputaciones..
                if(iaHorasEmpleado.size() != 0){

                    String periodoImputacionProyecto = null;
                    //Objeto de tipo Set para que no se seteen elementos repetidos
                    Set<Integer> idImputacionesProyecto = new TreeSet<>();

                    //Lista con los ids de las imputaciones al proyecto 0 del empleado seleccionado
                    for(ValidacionIAsHorasDTO validacionHoras : iaHorasEmpleado){
                        idImputacionesProyecto.add(validacionHoras.getIdImputacionProyecto());
                    }

                    //Recorro la lista de ids seleccionados anteriormente

                    for(Integer i : idImputacionesProyecto){

                        List<ValidacionIAsHorasDTO> validacionHorasPeriodo = new ArrayList<>();
                        //Dentro de cada iteracción de ids recorro la lista de validacion de horas

                        //Iterador que usaré para comprobar si el empleado ha imputado a dicho proyecto
                        Iterator<ValidacionIAsHorasDTO> iterator = iaHorasEmpleado.iterator();
                        while(iterator.hasNext()){

                            ValidacionIAsHorasDTO validacionHoras = iterator.next();

                            //En el caso de que se cumple seteo todos los paráetros que necesito
                            if(Objects.equals(validacionHoras.getIdImputacionProyecto().intValue(), i.intValue())){

                                ValidacionIAsProyectosDTO validacionProyecto = imputacionesProyectosRepository.getIaProjectByIdImputacionProyecto(validacionHoras.getIdImputacionProyecto());
                                ValidacionIAsPeriodosDTO validacionPeriodo = periodoImputacionesRepository.getIaPeriodByIdPeriodoImputacion(validacionProyecto.getIdPeriodoImputacion());
                                validacionProyecto.setPeriodoImputacion(validacionPeriodo);
                                validacionHoras.setImputacionProyecto(validacionProyecto);

                                //Periodo
                                periodoImputacionProyecto = validacionHoras.getImputacionProyecto().getPeriodoImputacion().getFechaInicio().toString() + ' '
                                        + validacionHoras.getImputacionProyecto().getPeriodoImputacion().getFechaFin().toString();
                                validacionHorasPeriodo.add(validacionHoras);
                                //Borramos el elemento seleccionado para que el iterador no vuelva a iterar sobre él
                                iterator.remove();
                            }
                        }
                        //Put al mapa
                        mapIdEmpleadoImputaciones.put(periodoImputacionProyecto, validacionHorasPeriodo);
                    }
                    //Put al mapa
                    mapIdEmpleadoPeriodo.put(idEmpleado, mapIdEmpleadoImputaciones);
                }
            }
            //Put al mapa
            result.put(0, mapIdEmpleadoPeriodo);

        return result;
    }

    /**
     * Devuelve las imputaciones de los empleados pendientes de validar para un periodo concreto
     *
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin    fecha de fin de la consulta
     * @return ias, lista de imputaciones de actividad de los empleados
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de manager
     */
    @Override
    public Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> getImputacionesByPeriodAndState(Date fechaInicio, Date fechaFin, Integer idEstadoImputacion, String vistaOrigen)
            throws IntranetException {

        if(vistaOrigen.equals("ResponsableTécnico")){
            this.checkRTPermissions();
        }
        if(vistaOrigen.equals("Validador")){
            this.checkValidatorPermissions();
        }

        List<CtRoles> roles = SecurityUtils.getCurrentUser().getRoles();
        List<String> nombreRoles = new ArrayList<>();
        List<Integer> idProyectos = new ArrayList<>();
        List<Integer> idImputacionesProyectos = new ArrayList<>();

        for (CtRoles rol : roles) {
            String nombreRol = rol.getNombre();
            nombreRoles.add(nombreRol);
        }

        if(nombreRoles.contains("ROLE_JEFE_PROYECTO") && vistaOrigen.equals("ResponsableTécnico")){
           idProyectos = proyectosRepository.findIdsProyectoByRT(SecurityUtils.getCurrentUser().getIdCiaEmpleado());
        }

        if(nombreRoles.contains(("ROLE_VALIDADOR")) && vistaOrigen.equals("Validador")){
            idProyectos = proyectosRepository.findIdsProyectosByValidator(SecurityUtils.getCurrentUser().getIdCiaEmpleado());
        }

        if((nombreRoles.contains("ROLE_JEFE_PROYECTO") && vistaOrigen.equals("ResponsableTécnico")) ||
                (nombreRoles.contains(("ROLE_VALIDADOR")) && vistaOrigen.equals("Validador"))){
            //      Definir constantes para los estados de las imputaciones
            List<Integer> idPeriodosImputaciones = periodoImputacionesRepository.getIdPeriodoImputacionByDatesAndState(fechaInicio, fechaFin, idEstadoImputacion, idProyectos);
            List<Integer> idImputacionesProyectosPLValidador = imputacionesProyectosRepository.getIdImputacionProyectoByProyectosAndIdImputacion(idPeriodosImputaciones, idProyectos, idEstadoImputacion);
            idImputacionesProyectos.addAll(idImputacionesProyectosPLValidador);
        }

//      Si el empleado tiene rol de manager busco tambien las imputaciones al proyecto 0 de los empleados de los que es manager
        if (nombreRoles.contains("ROLE_MANAGER") && ( vistaOrigen.equals("Manager") || vistaOrigen.equals("ResponsableTécnico"))){
            List<Integer> idEmpleadosManager = empleadosRepository.getEmployeeIdCiaByIdCiaManager(SecurityUtils.getCurrentUser().getIdCiaEmpleado());
            List<Integer> idPeriodosImputacionesManager = periodoImputacionesRepository.getIdPeriodoImputacionByDatesAndStateAndEmpleado (fechaInicio, fechaFin, idEstadoImputacion, 0, idEmpleadosManager);
            List<Integer> idImputacionesProyectosManager = imputacionesProyectosRepository.getIdImputacionProyectoByProyectosAndIdImputacion(idPeriodosImputacionesManager, Collections.singletonList(0), idEstadoImputacion);
            idImputacionesProyectos.addAll(idImputacionesProyectosManager);
            idProyectos.add(0);
        }

        Map<Integer, List<ValidacionIAsHorasDTO>> mapIdEmpleadoImputaciones;
        Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> result = new TreeMap<>();

//      Selecciono los proyectos de los que soy RT y que aparecen en el periodo de imputación

        List<Integer> idProyectosPeriodo = imputacionesProyectosRepository.getIdProyectosImputadosByIdProyecto(idProyectos, idImputacionesProyectos);

        for (Integer idProyecto : idProyectosPeriodo) {
            mapIdEmpleadoImputaciones = new TreeMap<>();
            List<Integer> idEmpleadosProyecto = imputacionesHorasRepository.getEmployeesIdByIdProyectoAndProyectoImputado(idProyecto, idImputacionesProyectos);

            for (Integer idEmpleado : idEmpleadosProyecto) {

                List<ValidacionIAsHorasDTO> iaHorasEmpleado = imputacionesHorasRepository.getIasEmployeeByIdAndImputacionProyectoAndIdProyecto(idEmpleado, idImputacionesProyectos, idProyecto);

                for (ValidacionIAsHorasDTO validacionHoras : iaHorasEmpleado) {

                    ValidacionIAsProyectosDTO validacionProyecto = imputacionesProyectosRepository.getIaProjectByIdImputacionProyecto(validacionHoras.getIdImputacionProyecto());
                    ValidacionIAsPeriodosDTO validacionPeriodo = periodoImputacionesRepository.getIaPeriodByIdPeriodoImputacion(validacionProyecto.getIdPeriodoImputacion());

                    validacionProyecto.setPeriodoImputacion(validacionPeriodo);

                    validacionHoras.setImputacionProyecto(validacionProyecto);
                }

                mapIdEmpleadoImputaciones.put(idEmpleado, iaHorasEmpleado);
            }
            result.put(idProyecto, mapIdEmpleadoImputaciones);
        }

        return result;
    }

    /**
     * Método para obtener las imputaciones a otros proyectos de una IA en la que se ha imputado al proyecto 0
     * para informar al Mánager de la distribución de las horas en la ia
     *
     */
    public List<Map<Integer, List<Map<Integer, List<ValidacionIAsHorasDTO>>>>> getImputationOtherProjectsInfo(Date fechaInicio, Date fechaFin, String vistaOrigen)
        throws IntranetException{

        List<CtRoles> roles = SecurityUtils.getCurrentUser().getRoles();
        List<String> nombreRoles = new ArrayList<>();
        List<Integer> idProyectos = new ArrayList<>();

        for (CtRoles rol : roles) {
            String nombreRol = rol.getNombre();
            nombreRoles.add(nombreRol);
        }


        //Si el empleado tiene rol de manager busco tambien las imputaciones al proyecto 0 de los empleados de los que es manager
        if (nombreRoles.contains("ROLE_MANAGER") && ( vistaOrigen.equals("Manager"))){

            //Obtengo los empleados de los que se es Manager
            List<Integer> idEmpleadosManager = empleadosRepository.getEmployeeIdCiaByIdCiaManager(SecurityUtils.getCurrentUser().getIdCiaEmpleado());

            //Obtengo los proyectos a los que estásn asociados los empleados de los que soy mánager
            idProyectos = proyectosRepository.findIdProyectosByManager(SecurityUtils.getCurrentUser().getIdCiaEmpleado());

            //Obtengo los idPeriodoImputaciones de los empleados de los que se es mánager y que hayan imputado al proyecto 0
            List<Integer> idPeriodosImputacionesManager = periodoImputacionesRepository.getIdPeriodosByDatesAndEmployee (fechaInicio, fechaFin, 0,  idEmpleadosManager);

            //Una vez tenemos los id's de los periodos accedemos a las imputaciones de todos los proyectos del periodo pasado en los que se ha imputado al 0
            List<Integer> idPeriodoImputacionP0Manager = imputacionesProyectosRepository.getIdImputacionProyectoByProyectos(idPeriodosImputacionesManager,  Collections.singletonList(0));

            //Obtengo los periodos de la misma semana en los que se han imputado al 0
            List<Integer> idImputacionesProyectosManager = imputacionesProyectosRepository.getIdImputacionProyectoByProyectos(idPeriodosImputacionesManager,  idProyectos);
            idProyectos.add(0);

            //Estructura objeto =>  idEmpleado : { idPRoyecto1: Imputaciones }

            //Id del proyecto y la lista de imputaciones
            Map<Integer, List<ValidacionIAsHorasDTO>> imputacionProyecto;
            //Lista de imputaciones a proyectos:
            List<Map<Integer, List<ValidacionIAsHorasDTO>>> imputacionesProyectosList = new ArrayList<>();
            //Id del empleado, Id del proyecto y las imputaciones
            Map<Integer, List<Map<Integer, List<ValidacionIAsHorasDTO>>>> empleadoProyectos = new TreeMap<>();

            List<Map<Integer, List<Map<Integer, List<ValidacionIAsHorasDTO>>>>> result = new ArrayList<>();


            //Empleados que han imputado al proy 0

            List<Integer> idEmpleadosProyecto = imputacionesHorasRepository.getEmployeesIdByIdProyectoAndProyectoImputado(0, idPeriodoImputacionP0Manager);

            List<Integer> idOtrosProyectos = imputacionesProyectosRepository.getIdProyectoByIdImputacionProyecto(idImputacionesProyectosManager);


            for(Integer idEmpleado : idEmpleadosProyecto){


                for(Integer idProyecto: idOtrosProyectos){
                    imputacionProyecto = new TreeMap<>();

                    List<ValidacionIAsHorasDTO> iaHorasEmpleado = imputacionesHorasRepository.getIasEmployeeByIdAndImputacionProyectoAndIdProyecto(idEmpleado, idImputacionesProyectosManager, idProyecto);

                    for (ValidacionIAsHorasDTO validacionHoras : iaHorasEmpleado) {

                        ValidacionIAsProyectosDTO validacionProyecto = imputacionesProyectosRepository.getIaProjectByIdImputacionProyecto(validacionHoras.getIdImputacionProyecto());
                        ValidacionIAsPeriodosDTO validacionPeriodo = periodoImputacionesRepository.getIaPeriodByIdPeriodoImputacion(validacionProyecto.getIdPeriodoImputacion());

                        validacionProyecto.setPeriodoImputacion(validacionPeriodo);

                        validacionHoras.setImputacionProyecto(validacionProyecto);
                    }
                    imputacionProyecto.put(idProyecto, iaHorasEmpleado);
                    imputacionesProyectosList.add(imputacionProyecto);
                }
                empleadoProyectos.put(idEmpleado, imputacionesProyectosList);
                result.add(empleadoProyectos);
            }

            return result;



            /*
            for (Integer idProyecto : idProyectosPeriodo) {
                mapIdEmpleadoImputaciones = new TreeMap<>();


                for (Integer idEmpleado : idEmpleadosProyecto) {

                    List<ValidacionIAsHorasDTO> iaHorasEmpleado = imputacionesHorasRepository.getIasEmployeeByIdAndImputacionProyectoAndIdProyecto(idEmpleado, idImputacionesProyectosManager, idProyecto);

                    for (ValidacionIAsHorasDTO validacionHoras : iaHorasEmpleado) {

                        ValidacionIAsProyectosDTO validacionProyecto = imputacionesProyectosRepository.getIaProjectByIdImputacionProyecto(validacionHoras.getIdImputacionProyecto());
                        ValidacionIAsPeriodosDTO validacionPeriodo = periodoImputacionesRepository.getIaPeriodByIdPeriodoImputacion(validacionProyecto.getIdPeriodoImputacion());

                        validacionProyecto.setPeriodoImputacion(validacionPeriodo);

                        validacionHoras.setImputacionProyecto(validacionProyecto);
                    }

                    mapIdEmpleadoImputaciones.put(idEmpleado, iaHorasEmpleado);
                }
                result.put(idProyecto, mapIdEmpleadoImputaciones);
            }*/





        }
        return null;
    }



    /**
     * Método para actualizar el estado de las imputaciones a validadas
     *
     * @param idImputacionProyecto id de la imputación a un proyecto determinado
     */
    @Override
    public void validateIAByIdImputacionProyecto(List<Integer> idImputacionProyecto, boolean estado, String comentario) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        // Este método se utiliza para comprobar que todas las imputaciones de un periodo han sido validadas o no
        // En caso de que hayan sido validadas, hace un post y pasa el estado de la imputacion del periodo a VALIDADA
        try {
            Integer numeroRegistros;
            if (idImputacionProyecto != null) {
                if (estado) {
                    numeroRegistros = imputacionesProyectosRepository.validateImputacionProyectoById(idImputacionProyecto, VALIDADA, null);
                    checkPeriodValidations(imputacionesProyectosRepository.getIdPeriodoByIdImputacionProyecto(idImputacionProyecto));
                    //Integer idPeriodoImputacion = imputacionesProyectosRepository.getIdPeriodoByIdImputacionProyecto(idImputacionProyecto);
                   //iaPeriodoImputacionesRepository.postIdEstadoImputacion(VALIDADA,idPeriodoImputacion);
                } else {
                    numeroRegistros = imputacionesProyectosRepository.validateImputacionProyectoById(idImputacionProyecto, RECHAZADA, comentario);
                    Integer idPeriodoImputacion = imputacionesProyectosRepository.getIdPeriodoByIdImputacionProyecto(idImputacionProyecto);
                    iaPeriodoImputacionesRepository.postIdEstadoImputacion(RECHAZADA,idPeriodoImputacion);
                    Integer numeroRegistrosPendientes = imputacionesProyectosRepository.validateImputacionProyectoByIdPeriodo(idImputacionProyecto, idPeriodoImputacion, COMPLETADA);
                    log.info("Número de imputaciones que pasan a pendiente de validación: {} ", numeroRegistrosPendientes);
                }
                log.info("Número de registros actualizados: {} ", numeroRegistros);
            }
//           Heemos tenido que comprobar el estado del resto de imputaciones que tengan ese periodo para,
//            en el caso de que todas estén validadas, ese periodo se valide automáticamente o que si se
//            rechaza el resto de imputaciones de ese periodo vuelvan a pendientes de validar

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    //////////////////////////////////////////////// Checks \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para comprobar si el empleado tiene rol de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkAdminPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /** Método para construir del DTO IAs Pasadas
     * @param ias un lista de los periodos de imputaciones
     * @return una lista de DTOs
     * **/
    private List<IAsPasadasDTO> builderIAPasadaDTO(List<IaPeriodoImputaciones> ias){

        return ias.stream().map(p -> new IAsPasadasDTO( p.getIdPeriodoImputacion(),p.getIdCiaEmpleado(),p.getFechaInicio(),
                                                        p.getFechaFin(), p.getIdEstadoImputacion(),
                                                        p.getEstadoImputacion().getNombre())).collect(Collectors.toList());
    }

    /**
     * Método para comprobar si el empleado tiene rol de manager
     *
     * @throws IntranetException cuando no tiene permisos de manager
     */
    private void checkManagerPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_MANAGER.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error(WITHOUT_MANAGER_OR_ADMIN_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de Jefe Proyecto o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de Jefe Proyecto ni de administrador
     */
    private void checkRTPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not rt role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }
    private void checkValidatorPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_VALIDADOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not validator role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para actualizar e estado de un periodo de validación
     *
     */
    private void checkPeriodValidations(Integer idPeriodo) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            boolean todosOK = true;
            List<Integer> estados = imputacionesProyectosRepository.getEstadosImputacionesByIdPeriodo(idPeriodo);
            for (Integer id : estados){
                if (!Objects.equals(id, VALIDADA)) {
                    todosOK = false;
                    break;
                }
            }
            if (todosOK) {
                periodoImputacionesRepository.validatePeriodoById(idPeriodo, VALIDADA);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

}

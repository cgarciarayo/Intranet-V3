package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.EmpleadosIaDTO;
import es.futurespace.intranet.dto.ia.IAsPasadasDTO;
import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaPeriodoImputacionesRepository;
import es.futurespace.intranet.repository.ia.ImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.*;
import java.util.stream.Collectors;

import static es.futurespace.intranet.exception.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
public class IaPeriodoImputacionesServiceImpl implements IaPeriodoImputacionesService {

    private static final Logger log = LogManager.getLogger(IaPeriodoImputacionesServiceImpl.class);
    private static final Integer PENDIENTE = 1;
    private static final Integer VALIDADA = 3;
    private static final Integer RECHAZADA = 4;
    private static final String WITHOUT_MANAGER_OR_ADMIN_ROLE = "[{}] - User has not manager role or admin role ";

    @Autowired
    IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository;
    @Autowired
    PeriodoImputacionesRepository periodoImputacionesRepository;
    @Autowired
    EmpleadosRepository empleadosRepository;
    @Autowired
    IaImputacionesHorasRepository imputacionesHorasRepository;
    @Autowired
    ImputacionesProyectosRepository imputacionesProyectosRepository;
    @Autowired
    ProyectoRepository proyectosRepository;

    private List<IaPeriodoImputaciones> ias;

    @Override
    public List<IAsPasadasDTO> getData(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> estadosIAs) throws IntranetException {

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
            throw e;
        }

    }

    @Override
    public List<IaPeriodoImputaciones> getAll() {
        return iaPeriodoImputacionesRepository.findAll();
    }

    @Override
    public List<IaPeriodoImputaciones> getDataWithOutDates(Integer idCiaEmpleado, List<Integer> estadosIAs) {
        try {
            if (estadosIAs.isEmpty()) {
                ias = iaPeriodoImputacionesRepository.findAllIasEmployee(idCiaEmpleado);
            } else {
                ias = iaPeriodoImputacionesRepository.getDataWithOutDates(idCiaEmpleado, estadosIAs);
            }

            return ias;
        } catch (Exception e) {
            throw e;
        }
    }

    @Override
    public List<ImputacionesProyectoDTO> getIaAdmin(Date fechaInicio, Date fechaFin, List<Integer> idEstadoImputacion) {

        try {
            if (idEstadoImputacion == null || idEstadoImputacion.get(0) == 7) {
                ias = periodoImputacionesRepository.getAllIaPeriodoImputacionesFromAdmin(fechaInicio, fechaFin);
            } else {
                ias = periodoImputacionesRepository.getAllIaPeriodoImputacionesEstadosFromAdmin(fechaInicio, fechaFin, idEstadoImputacion.get(0));
            }

            //Lista sobre la que se iran añadiendo los objetos del DTO que se retornará
            List<ImputacionesProyectoDTO> imputacionesSemanalesDTOList = new ArrayList<ImputacionesProyectoDTO>();

            //Bucle para recorrer la lista obtenida de IA periodo imputaciones
            for (int i = 0; i < ias.size(); i++) {
                //Cada vez que se reproduzca el bucle crearé objetos discretos para ir añadiendo datos a las listas
                ImputacionesProyectoDTO imputacionesProyectoDTO = new ImputacionesProyectoDTO();

                EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(ias.get(i).getIdCiaEmpleado());


                if (ias.get(i).getIdEstadoImputacion() == null) {
                    imputacionesProyectoDTO.setIdEstadoImputacion(6);
                } else {
                    imputacionesProyectoDTO.setIdEstadoImputacion(ias.get(i).getIdEstadoImputacion());
                }


                //Objeto EmpleadoDTO que generare a raíz de un empleado, para insertarlo en ImputacionPryectosDTO
                EmpleadosIaDTO empleadosIaDTO = new EmpleadosIaDTO();
                empleadosIaDTO.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
                empleadosIaDTO.setNombre(empleado.getNombre());
                empleadosIaDTO.setPrimerApellido(empleado.getPrimerApellido());
                empleadosIaDTO.setSegundoApellido(empleado.getSegundoApellido());

                List<IaImputacionesProyectos> imputacionesProyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(ias.get(i).getIdPeriodoImputacion());
                List<Float> arrayList = new ArrayList<Float>();
                for (int j = 0; j < imputacionesProyectos.size(); j++) {
                    List<Float> horasProyecto = imputacionesHorasRepository.getHorasImputadasByIdImputacionProyecto(fechaInicio, fechaFin, imputacionesProyectos.get(j).getIdImputacionProyecto());
                    arrayList.addAll(horasProyecto);
                }

                List<Pair<Float, Integer>> horasImputadas = new ArrayList<>();

                for (Float ih : arrayList) {
                    horasImputadas.add(new Pair(ih, 0));
                }

                empleadosIaDTO.setHorasImputadas(horasImputadas);

                imputacionesProyectoDTO.setEmpleados(empleadosIaDTO);
                imputacionesSemanalesDTOList.add(imputacionesProyectoDTO);
            }

            return imputacionesSemanalesDTOList;

        } catch (Exception e) {
            throw e;
        }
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
    public Map<Integer, Map<Integer, List<IaImputacionesHoras>>> getImputacionesPendientesValidacion(Date fechaInicio, Date fechaFin) throws IntranetException {

        this.checkRTPermissions();
//        Definir constantes para los estados de las imputaciones
        List<Integer> idPeriodosImputaciones = periodoImputacionesRepository.getIdPeriodoImputacionByDatesAndState(fechaInicio, fechaFin, 1);
        List<Integer> idProyectosRT = proyectosRepository.findIdsProyectoByRT(SecurityUtils.getCurrentUser().getIdCiaEmpleado());
        List<Integer> idImputacionesProyectos = imputacionesProyectosRepository.getIdImputacionProyectoByProyectosAndIdImputacion(idPeriodosImputaciones, idProyectosRT);

        Map<Integer, List<IaImputacionesHoras>> mapIdEmpleadoImputaciones;
        Map<Integer, Map<Integer, List<IaImputacionesHoras>>> result = new TreeMap<>();

// Selecciono los proyectos de los que soy RT y que aparecen en el periodo de imputación

        List<Integer> idProyectosPeriodo = imputacionesProyectosRepository.getIdProyectosImputadosByIdProyecto(idProyectosRT, idPeriodosImputaciones);

        for (Integer idProyecto : idProyectosPeriodo) {
            mapIdEmpleadoImputaciones = new TreeMap();
            List<Integer> idEmpleadosProyecto = imputacionesHorasRepository.getEmployeesIdByIdProyectoAndProyectoImputado(idProyecto, idImputacionesProyectos);

            for (Integer idEmpleado : idEmpleadosProyecto) {
                List<IaImputacionesHoras> iaHorasEmpleado = imputacionesHorasRepository.getIasEmployeeByIdAndImputacionProyectoAndIdProyecto(idEmpleado, idImputacionesProyectos, idProyecto);
                mapIdEmpleadoImputaciones.put(idEmpleado, iaHorasEmpleado);
            }
            result.put(idProyecto, mapIdEmpleadoImputaciones);
        }

        return result;
    }

    /**
     * Método para actualizar el estado de las imputaciones a validadas
     *
     * @param idImputacionProyecto id de la imputación a un proyecto determinado
     * @return imputacion al proyecto
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de manager
     */
    @Override
    public void validateIAByIdImputacionProyecto(List<Integer> idImputacionProyecto, Boolean estado) throws IntranetException {

        try {
            Integer numeroRegistros = 0;
            if (idImputacionProyecto != null) {
                if (estado == true) {
                    numeroRegistros = imputacionesProyectosRepository.validateImputacionProyectoById(idImputacionProyecto, VALIDADA);
                    checkPeriodValidations(imputacionesProyectosRepository.getIdPeriodoByIdImputacionProyecto(idImputacionProyecto));
                } else {
                    numeroRegistros = imputacionesProyectosRepository.validateImputacionProyectoById(idImputacionProyecto, RECHAZADA);
                    Integer idPeriodoImputacion = imputacionesProyectosRepository.getIdPeriodoByIdImputacionProyecto(idImputacionProyecto);
                    Integer numeroRegistrosPendientes = imputacionesProyectosRepository.validateImputacionProyectoByIdPeriodo(idImputacionProyecto, idPeriodoImputacion, PENDIENTE);
                    log.info("Número de imputaciones que pasan a pendiente de validación: {} ", numeroRegistrosPendientes);
                }
                log.info("Número de registros actualizados: {} ", numeroRegistros);
            }
//           Heemos tenido que comprobar el estado del resto de imputaciones que tengan ese periodo para,
//            en el caso de que todas esten validadas, ese periodo se valide automáticamente o que si se
//            rechaza el resto de imputaciones de ese periodo vuelvan a pendientes de validar

        } catch (Exception e) {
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

        return ias.stream().map(p -> new IAsPasadasDTO( p.getIdCiaEmpleado(),p.getFechaInicio(),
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
            log.error("[{}] - User has not manager role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de director o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkDirectorOrAdminPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not manager role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para actualizar e estado de un periodo de validación
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkPeriodValidations(Integer idPeriodo) throws IntranetException {
        try {
            Boolean todosOK = true;
            List<Integer> estados = imputacionesProyectosRepository.getEstadosImputacionesByIdPeriodo(idPeriodo);
            for (Integer id : estados){
                if(!Objects.equals(id, VALIDADA)){
                    todosOK = false;
                }
            }
            if (todosOK) {
                periodoImputacionesRepository.validatePeriodoById(idPeriodo, VALIDADA);
            }
        } catch (Exception e) {
            throw e;
        }
    }

}

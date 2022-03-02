package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.RentabilidadProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepositoryNOVALE;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import static es.futurespace.intranet.exception.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
public class EstadosRentabilidadServiceImpl implements EstadosRentabilidadService {

    private static final Logger log = LogManager.getLogger(EstadosRentabilidadServiceImpl.class);

    private final RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    private final ProyectoRepository proyectoRepo;

    private final RentabilidadService rentabilidadService;

    private final Environment env;

    private final UnidadEjecucionRepository unidadEjecucionRepository;


  @Autowired
    public EstadosRentabilidadServiceImpl(RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository,
                                          ProyectoRepository proyectoRepo,
                                          RentabilidadService rentabilidadService, Environment env, UnidadEjecucionRepository unidadEjecucionRepository) {
        this.rtEstadosRentabilidadRepository = rtEstadosRentabilidadRepository;
        this.proyectoRepo = proyectoRepo;
        this.rentabilidadService = rentabilidadService;
        this.env = env;
        this.unidadEjecucionRepository = unidadEjecucionRepository;
    }


//////////////////////////////////MÉTODOS PARA LA CONSULTA DE RENTABILIDAD ////////////////////////

    /**Método que devuelve una lista de DTO de rentabilidad de proyectos usando query dinamica del repository **/
    @Override
    public Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentProjectAdmin(Date fechaInicio, Date fechaFin,
                                                                                                  List<Integer> idsProjects,
                                                                                                  List<Integer> idsUnits, List<Integer> idsRT,
                                                                                                  List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException {
        //comprobamos si tiene rol de admin o director
        this.checkDirectorOrAdminPermissions();

        try{
            List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByDinamicQuery(fechaInicio,fechaFin, idsProjects,
                    idsUnits, idsRT, idsRC, idsCliente);
            return this.builderRentList(lista);

        }catch (Exception e){
            throw e;
        }
    }

    /**Método de consulta Director **/
    @Override
    public Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentDirector(Date fechaInicio, Date fechaFin,
                                                                                                  List<Integer> idsProjects,
                                                                                                  List<Integer> idsUnits, List<Integer> idsRT,
                                                                                                  List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException {
      //comprobamos si tiene rol de admin o director
      this.checkDirectorOrAdminPermissions();

      if(idsUnits.isEmpty())
        idsUnits = unidadEjecucionRepository.findIdUnidadEjecucionByIdCiaDirector(SecurityUtils.getCurrentUserUidCia());

      try{
        List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByDinamicQuery(fechaInicio,fechaFin, idsProjects,
                idsUnits, idsRT, idsRC, idsCliente);
        return this.builderRentList(lista);

      }catch (Exception e){
        throw e;
      }
    }

    /**Método de consulta Responsable Comercial **/
    @Override
    public Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentRC(Date fechaInicio, Date fechaFin,
                                                                                        Integer idCiaEmpleado, List<Integer> idsProjects,
                                                                                        List<Integer> idsClientes) throws IntranetException {
        //comprobamos si tiene rol de RC
        this.checkRCPermissions();

        try{
            List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByRC(fechaInicio,fechaFin, idCiaEmpleado,
                                                                                                idsProjects, idsClientes);
            lista.size();
            return this.builderRentList(lista);

        }catch (Exception e){
            throw e;
        }
    }
    /**Método de consulta Responsable Técnico **/
    @Override
    public Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentRT(Date fechaInicio, Date fechaFin,
                                                                                        Integer idCiaEmpleado, List<Integer> idsProjects,
                                                                                        List<Integer> idsClientes) throws IntranetException {
        //comprobamos si tiene el rol de RT
        this.checkRTPermissions();
        try{
            List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByRT(fechaInicio,fechaFin, idCiaEmpleado,
                    idsProjects, idsClientes);
            lista.size();
            return this.builderRentList(lista);

        }catch (Exception e){
            throw e;
        }
    }

    /**Método para calcular el estado de rentabilidad del proyecto **/
    private String stateRent(Float ri, Float raf){
        String estado = "";
        if(raf <= (ri -(ri*0.2))){
            estado = "Baja";

        }else if(raf < (ri - (ri*0.1))){
            estado = "Media";
        }else if(raf >= (ri - (ri*0.1))){
            estado = "Buena";
        }
        return estado;
    }

    /**Método para comprobar si el usuario tiene rol de administrador o de director**/
    private void checkDirectorOrAdminPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not manager role or admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /** *Método para comprobar si el usuario tiene rol de responsable comercial **/
    private void checkRCPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not RC role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de RT
     * @throws IntranetException cuando no tiene permisos ni de RT
     */
    private void checkRTPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not RT role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**Método para comparar fecha de garantía y fecha actual**/
    private Boolean compareDates(Date fechaGarantia){
        Date today = new Date(System.currentTimeMillis());
        if(fechaGarantia == null || fechaGarantia.equals(today) || fechaGarantia.after(today)){
            return true;
        }else{
            return false;
        }
    }

    /**Método para formatear las fechas **/
    private String formatDate(Date fecha){
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        String result = formato.format(fecha);
        return result;
    }

    /**Método para construir la lista de rentabilidad de proyectos **/
    private Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> builderRentList(List<RtEstadosRentabilidad> listaRent) {

        List<RentabilidadProyectoDTO> listaRentabilidad = new ArrayList<>();
        List<RentabilidadProyectoDTO> listSinRentabilidad = new ArrayList<>();

        for(RtEstadosRentabilidad element : listaRent){
            RentabilidadProyectoDTO project = new RentabilidadProyectoDTO();
            project.setCodigo(element.getIdProyecto());
            project.setNombre(element.getProyecto().getNombre());
            project.setUnidadEjecucion( element.getProyecto().getUnidadEjecucion() != null ? element.getProyecto().getUnidadEjecucion().getNombre() : null);
            project.setFechaInicio(this.formatDate(element.getProyecto().getFechaInicio()));
            project.setFechaFin(this.formatDate(element.getProyecto().getFechaFin()));
            project.setActivo(this.compareDates(element.getProyecto().getFechaGarantia()));
            project.setCodigoPadre(element.getProyecto().getIdProyectoPadre());
            project.setCliente(element.getProyecto().getCliente().getNombre());

            project.setValorOferta(element.getValorOferta() != null ? element.getValorOferta().floatValue() : 0);
            project.setRentabilidadMinimaObjetivo(element.getRentabilidadMinimaObjetivo() != null ? element.getRentabilidadMinimaObjetivo().floatValue() : 0);
            project.setRentabilidadInicial(element.getRentabilidadInicial() != null ? element.getRentabilidadInicial().floatValue() : 0);
            project.setRentabilidadActualFinal(element.getRentabilidadActualFinal() != null ? element.getRentabilidadActualFinal().floatValue() : 0);

            project.setEstado(element.getProyecto().getEstadoProyecto().getNombre());
            project.setRentabilidad(this.stateRent(project.getRentabilidadInicial(), project.getRentabilidadActualFinal()));

            if(project.getValorOferta() == 0 && project.getRentabilidadInicial() == 0 && project.getRentabilidadActualFinal() == 0 && project.getRentabilidadMinimaObjetivo() == 0){
                listSinRentabilidad.add(project);

            }else{
                listaRentabilidad.add(project);
            }

        }

        return new Pair<>(listaRentabilidad, listSinRentabilidad);
    }

//    /**
//     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
//     */
//    public List<RtEstadosRentabilidad> getAllrentabilidadEstados() {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getAllrentabilidadEstados", trid);
//
//        return rtEstadosRentabilidadRepository.proyectosRentabilidadGetAll();
//    }
//
//    /**
//     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos activos
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
//     */
//    public List<RtEstadosRentabilidad> getActivosrentabilidadEstados() {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getActivosrentabilidadEstados", trid);
//
//        return rtEstadosRentabilidadRepository.proyectosRentabilidadGetActivos();
//    }

}

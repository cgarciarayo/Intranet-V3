package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.RentabilidadProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepositoryNOVALE;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TemporalType;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import static es.futurespace.intranet.exception.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_ADMIN;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_DIRECTOR;

@Service
public class EstadosRentabilidadServiceImpl implements EstadosRentabilidadService {

    private static final Logger log = LogManager.getLogger(EstadosRentabilidadServiceImpl.class);

    @Autowired
    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    @Autowired
    private ProyectoRepository proyectoRepo;

    @Autowired
    private EmpleadoRepositoryNOVALE empleadoRepositoryNOVALE;

    @Autowired
    private RentabilidadService rentabilidadService;

    @Autowired
    private Environment env;

    @Autowired
    EntityManager em;

    //////////////////////////////////MÉTODOS PARA LA CONSULTA DE RENTABILIDAD ////////////////////////

    /**Método que devuelve una lista de DTO de rentabilidad de proyectos usando query dinamica del repository **/
    @Override
    public List<RentabilidadProyectoDTO> getRentProjectQueryBuilder(Date fechaInicio, Date fechaFin,
                                                                    List<Integer> idsProjects,
                                                                    List<Integer> idsUnits,List<Integer> idsRT,
                                                                    List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException {

        try{
            List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByDinamicQuery(fechaInicio,fechaFin, idsProjects,
                    idsUnits, idsRT, idsRC, idsCliente);
            List<RentabilidadProyectoDTO> results = this.builderRentList(lista);
            return results;

        }catch (Exception e){
            throw e;
        }
    }

    /**Método para calcular el estado de rentabilidad del proyecto **/
    public String stateRent(Float ri, Float raf){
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

    /**Método para construir la lista de rentabilidad de proyectos **/
    List<RentabilidadProyectoDTO> builderRentList(List<RtEstadosRentabilidad> listaRent) throws IntranetException {
        //comprobamos si tiene rol de admin o director
        this.checkDirectorOrAdminPermissions();
        List<RentabilidadProyectoDTO> listaRentabilidad = new ArrayList<>();

        for(RtEstadosRentabilidad element : listaRent){
            RentabilidadProyectoDTO project = new RentabilidadProyectoDTO();
            project.setCodigo(element.getIdProyecto());
            project.setNombre(element.getProyecto().getNombre());

            String unidadEjecucion =  element.getProyecto().getUnidadEjecucion() != null ? element.getProyecto().getUnidadEjecucion().getNombre() : null;
            project.setUnidadEjecucion(unidadEjecucion);

            project.setFechaInicio(element.getProyecto().getFechaInicio());
            project.setFechaFin(element.getProyecto().getFechaFin());
            project.setCodigoPadre(element.getProyecto().getIdProyectoPadre());
            project.setCliente(element.getProyecto().getCliente().getNombre());

            project.setValorOferta(element.getValorOferta() != null ? element.getValorOferta().floatValue() : 0);
            project.setRentabilidadMinimaObjetivo(element.getRentabilidadMinimaObjetivo() != null ? element.getRentabilidadMinimaObjetivo().floatValue() : 0);
            project.setRentabilidadInicial(element.getRentabilidadInicial() != null ? element.getRentabilidadInicial().floatValue() : 0);
            project.setRentabilidadActualFinal(element.getRentabilidadActualFinal() != null ? element.getRentabilidadActualFinal().floatValue() : 0);

            project.setEstado(this.stateRent(project.getRentabilidadInicial(), project.getRentabilidadActualFinal()));
            listaRentabilidad.add(project);
        }

        return listaRentabilidad;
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

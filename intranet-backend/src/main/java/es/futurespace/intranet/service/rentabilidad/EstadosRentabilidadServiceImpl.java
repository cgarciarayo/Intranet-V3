package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.rentabilidad.RentabilidadProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepositoryNOVALE;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.Mail;
import es.futurespace.intranet.utils.definitions.MailConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

    //////////////////////////////////MÉTODOS PARA LA CONSULTA DE RENTABILIDAD ////////////////////////

    @Override
    public List<RentabilidadProyectoDTO> getRentProjects(Date fechaInicio, Date fechaFin, List<Integer> idsProjects,
                                                         List<Integer> idsUnits,List<Integer> idsRT,
                                                         List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException {

        if(idsProjects.isEmpty() && idsUnits.isEmpty() && idsRT.isEmpty() && idsRC.isEmpty() && idsCliente.isEmpty()){

            try{
                List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentabilidadByRangeDate(fechaInicio,fechaFin);
                List<RentabilidadProyectoDTO> listaRentabilidad = this.builderRentList(lista);
                return listaRentabilidad;
            }catch (Exception e){
                throw e;
            }
        }else if(idsUnits.isEmpty() && idsRT.isEmpty() && idsRC.isEmpty() && idsCliente.isEmpty()){

            try{
                List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByDateAndIdProject(fechaInicio,fechaFin,idsProjects);
                List<RentabilidadProyectoDTO> listaRentabilidad = this.builderRentList(lista);
                return listaRentabilidad;
            }catch (Exception e){
                throw e;
            }
        }else{
            return null;
        }

    }
    /**Método para calcular el estado de rentabilñidad del proyecto **/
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

            Float valorOferta = element.getValorOferta() != null ? element.getValorOferta().floatValue() : 0;
            project.setValorOferta(valorOferta);

            Float rentabilidadInicial = element.getRentabilidadInicial() != null ? element.getRentabilidadInicial().floatValue() : 0;
            project.setRentabilidadInicial(rentabilidadInicial);

            Float rentabilidadActualFinal = element.getRentabilidadActualFinal() != null ? element.getRentabilidadActualFinal().floatValue() : 0;
            project.setRentabilidadActualFinal(rentabilidadActualFinal);

            String estado = this.stateRent(project.getRentabilidadInicial(), project.getRentabilidadActualFinal());
            project.setEstado(estado);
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

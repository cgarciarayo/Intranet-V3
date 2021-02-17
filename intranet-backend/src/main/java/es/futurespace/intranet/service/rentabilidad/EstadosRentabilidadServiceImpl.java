package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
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
import java.util.ArrayList;
import java.util.List;

@Service
public class EstadosRentabilidadServiceImpl implements EstadosRentabilidadService {
//
//    private static final Logger log = LogManager.getLogger(EstadosRentabilidadServiceImpl.class);
//
//    @Autowired
//    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;
//
//    @Autowired
//    private ProyectoRepository proyectoRepo;
//
//    @Autowired
//    private EmpleadoRepositoryNOVALE empleadoRepositoryNOVALE;
//
//    @Autowired
//    private RentabilidadService rentabilidadService;
//
//    @Autowired
//    private Environment env;
//
//
//

//
//    /**
//     * Método que calcula la Rentabilidad Actual-Final de un proyecto padre al pasarle por parámetro uno de sus hijos
//     * @param proyectoDTO PanelProyectoDTO de un proyecto hijo
//     * @return lista de Mail enviado al proeycto padre en el caso de que aún no se haya actualizado su Rentabilidad
//     * Actual-Final
//     */
//    public List<Mail> rentabilidadActualFinalPadre(PanelProyectoDTO proyectoDTO){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - rentabilidadActualFinalPadre", trid);
//
//        List<Mail> correos = new ArrayList<>();
//        Integer idPadre = proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto();
//        //Variable para la rentabilidad final del padre
//        BigDecimal rentFinalPadre = new BigDecimal(0);
//        List<RtEstadosRentabilidad> hijos;
//        RtEstadosRentabilidad hijoBDD = null;
//        // Obtengo RtEstadoRentabilidad del padre
//        RtEstadosRentabilidad padre = rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(Math.toIntExact(idPadre));
//        //Obtengo el valor Oferta del padre
//        BigDecimal ofertaPadre = padre.getValorOferta();
//        //Obtengo la rentabilidad Actual-Final del padre
//        BigDecimal rentabilidadPadre = padre.getRentabilidadActualFinal();
//        //Obtengo el valor oferta de los hijos
//        hijos = rtEstadosRentabilidadRepository.getRtEstadosRentHijos(idPadre);
//        //Me creo dos variables auxiliares para la media de la rentabilidad
//        BigDecimal ofertaHijosTotal = proyectoDTO.getEstadosRentabilidad().getValorOferta();
//        for(RtEstadosRentabilidad r : hijos){
//            if(!r.getIdProyecto().equals(proyectoDTO.getProyecto().getIdProyecto())){
//                ofertaHijosTotal = ofertaHijosTotal.add(r.getValorOferta());
//            }
//            else{
//                hijoBDD = r;
//            }
//        }
//        //Si no es igual la suma de ofertas de hijos a la del padre y además el padre tiene rentabilidad final en BDD, se elimina dato
//        if(!ofertaHijosTotal.equals(ofertaPadre) && rentabilidadPadre != null){
//            padre.setRentabilidadActualFinal(null);
//            rtEstadosRentabilidadRepository.save(padre);
//        }
//        //Si la suma de ofertas de hijos es igual a la del padre se realiza el cálculo de la rentabilidad del padre
//        if(ofertaHijosTotal.equals(ofertaPadre)){
//            //Recorro la lista de hijos para obtener (ingresos - gastos) y sumarlo a la rentabilidad del padre
//            for(RtEstadosRentabilidad hijo : hijos){
//                BigDecimal rentabilidadHijo = rentabilidadService.ingresosMenosGastos(hijo.getIdProyecto());
//                rentFinalPadre = rentFinalPadre.add(rentabilidadHijo);
//            }
//            rentFinalPadre = rentFinalPadre.divide(ofertaPadre,4, RoundingMode.HALF_UP);
//            rentFinalPadre = rentFinalPadre.multiply(new BigDecimal(100));
//            //Guardo la rentabilidad Actual-Final del padre en BDD
//            padre.setRentabilidadActualFinal(rentFinalPadre);
//            rtEstadosRentabilidadRepository.save(padre);
//        }
//        if(hijoBDD != null) {
//            if (!hijoBDD.getValorOferta().equals(proyectoDTO.getEstadosRentabilidad().getValorOferta()) && !ofertaHijosTotal.equals(ofertaPadre)) {
//                Integer idCiaDirector = proyectoDTO.getProyecto().getIdProyectoPadre().getUnidadEjecucion().getIdCiaDirector();
//                EmEmpleados directorUnidadEjecucion = empleadoRepositoryNOVALE.findByIdCiaEmpleado(idCiaDirector);
//                String textSubject = String.format(MailConstants.RENTABILIDAD_PADRE_SUBJECT, proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto(),
//                        proyectoDTO.getProyecto().getIdProyectoPadre().getNombre());
//                String textBody = String.format(MailConstants.RENTABILIDAD_PADRE_BODY, proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto(),
//                        proyectoDTO.getProyecto().getIdProyectoPadre().getNombre());
//                correos.add(new Mail(directorUnidadEjecucion.getEmail(), proyectoDTO.getProyecto().getIdProyectoPadre().getResponsableCM().getEmail(),
//                        textSubject, textBody));
//            }
//        } else if(!ofertaHijosTotal.equals(ofertaPadre)){
//            Integer idCiaDirector = proyectoDTO.getProyecto().getIdProyectoPadre().getUnidadEjecucion().getIdCiaDirector();
//            EmEmpleados directorUnidadEjecucion = empleadoRepositoryNOVALE.findEmpleadoById(idCiaDirector);
//            String textSubject = String.format(MailConstants.RENTABILIDAD_PADRE_SUBJECT, proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto(),
//                    proyectoDTO.getProyecto().getIdProyectoPadre().getNombre());
//            String textBody = String.format(MailConstants.RENTABILIDAD_PADRE_BODY, proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto(),
//                    proyectoDTO.getProyecto().getIdProyectoPadre().getNombre());
//            correos.add(new Mail(directorUnidadEjecucion.getEmail(), proyectoDTO.getProyecto().getIdProyectoPadre().getResponsableCM().getEmail(),
//                    textSubject, textBody));
//        }
//
//        return correos;
//    }
//
//    /**
//     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo cuando se asigna un nuevo padre. Tambien devuelve si es padre o hijo
//     * @param idProyecto - Id del proyecto
//     * @param idProyectoPadre - Id del proyecto Padre
//     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
//     */
//    public List<Object> getDatosAsignarNuevoPadre(Integer idProyecto, Integer idProyectoPadre) {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getDatosAsignarNuevoPadre", trid);
//
//        BigDecimal ofertaDisponible = null;
//        //Compruebo si el proyecto es padre
//        boolean esPadre = proyectoRepo.isProyectFather(idProyecto.intValue());
//        boolean esHijo = false;
//        //Compruebo si el proyecto es hijo
//        if(idProyectoPadre!=0){
//            esHijo=true;
//        }
//        if(esHijo){ // Si el padre es el 0 tiene disponible la oferta que le de la gana
//            ofertaDisponible = rtEstadosRentabilidadRepository.getValorOferta(idProyectoPadre);
//            List<Integer> hijos = proyectoRepo.getProyectosHijos(idProyectoPadre);
//            for(Integer id : hijos){
//                if(id != idProyecto){
//                    BigDecimal ofertaHijo = rtEstadosRentabilidadRepository.getValorOferta(id);
//                    if(ofertaHijo != null){
//                        ofertaDisponible = ofertaDisponible.subtract(ofertaHijo);
//                    }
//                }
//            }
//        }
//        List<Object> cosas = new ArrayList<>();
//        cosas.add(esPadre);
//        cosas.add(esHijo);
//        cosas.add(ofertaDisponible);
//        return cosas;
//    }
//
//
//    /**
//     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo. Tambien devuelve si es padre o hijo
//     * @param idProyecto - Id del proyecto
//     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
//     */
//    public List<Object> getPadre(Integer idProyecto) {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getPadre", trid);
//        BigDecimal ofertaDisponible = null;
//        //Compruebo si el proyecto es padre
//        boolean esPadre = proyectoRepo.isProyectFather(idProyecto.intValue());
//        //Compruebo si el proyecto es hijo
//        boolean esHijo = proyectoRepo.isProyectHijo(idProyecto.intValue());
//        if(esHijo){
//            Integer idProyectoPadre = proyectoRepo.getPadre(idProyecto.intValue());
//            ofertaDisponible = rtEstadosRentabilidadRepository.getValorOfertaPadre(idProyectoPadre);
//            List<Integer> hijos = proyectoRepo.getProyectosHijos(idProyectoPadre);
//            for(Integer id : hijos){
//                if(id != idProyecto){
//                    BigDecimal ofertaHijo = rtEstadosRentabilidadRepository.getValorOfertaPadre(id);
//                    if(ofertaHijo != null && ofertaDisponible != null){
//                        ofertaDisponible = ofertaDisponible.subtract(ofertaHijo);
//                    }
//                }
//            }
//        }
//        List<Object> cosas = new ArrayList<>();
//        cosas.add(esPadre);
//        cosas.add(esHijo);
//        cosas.add(ofertaDisponible);
//        return cosas;
//    }
//
//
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
//
//
//




}

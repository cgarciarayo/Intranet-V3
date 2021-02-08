package es.futurespace.intranet.service.rentabilidad;
import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.rentabilidad.RtEjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.enums.RentabilidadEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.Calendar;
import java.util.List;

/** Clase que implementa la interfaz RentabilidadProyectoValidationsService. Contiene las validaciones de rentabilidad para el contenedor de proyecto (Dar de alta/editar)*/
@Service
public class RentabilidadProyectoValidationsServiceImpl implements RentabilidadProyectoValidationsService {
//
//    private final Logger log = FsLogManager.getLogger(RentabilidadProyectoValidationsServiceImpl.class);
//    private final Logger logError = FsLogManager.getErrorLog();
//
//    @Inject
//    private RtEjecucionesRepository rtEjecucionesRepository;
//
//    @Inject
//    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;
//
//    /** Metodo que valida los datos de la tabla de datos de ejecucion */
//    public void validarEjecuacioRentabilidad(List<RtEjecuciones> tablaEjecucion, PrProyectos proyecto, String trid) throws IntranetException {
//        log.info("[{}]  - validarEjecucionRentabilidad", trid);
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//
//        if(proyecto.getFechaAlta()!=null && ((proyecto.getEstadoproyecto().getIdEstadosProyecto()==6)||(proyecto.getEstadoproyecto().getIdEstadosProyecto()==4)) && (!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")))){
//            if ((!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))) && (!empleado.getAuthorities().contains(new Authority("ROLE_DIRECTOR"))) && (!proyecto.getResponsableCM().getIdEmpleado().equals(empleado.getIdEmpleado())) && (!proyecto.getResponsablePR().getIdEmpleado().equals(empleado.getIdEmpleado()))) {
//                log.error("[{}] Los estados de Rentabilidad solo pueden ser editados por el responsable comercial del  proyecto o Administracion {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentValidationNoAdminRcRt);
//            }
//
//            // Las casilla de la tabla de ejecucion se bloquean a mes vencido, no puede editarse dato de un mes que no sea el actual
//            Integer idProyectoInteger=proyecto.getIdProyecto();
//            int idProyecto = (int)idProyectoInteger;
//            List<RtEjecuciones> tablaEjecucionBBDD=rtEjecucionesRepository.findAllById(idProyecto);
//            Date actualMonth = getFirstDayofActualMonth();
//            BigDecimal totalgradoAvance = new BigDecimal("0.00");
//
//            for(RtEjecuciones ejecucionAValidar : tablaEjecucion){
//                if((!actualMonth.equals(ejecucionAValidar.getMes()))&& (actualMonth.getTime() > ejecucionAValidar.getMes().getTime())){ // Solamente se puede inserta la ejecucion de meses presentes o futuros
//                    if(!tablaEjecucionBBDD.contains(ejecucionAValidar)){
//                        throw new IntranetException(ErroresEnum.RentValidationExecutionTable);
//                    }
//                }
//                if(ejecucionAValidar.getIdTipoCalculoRentabilidad() == RentabilidadEnum.GRADO_AVANCE.getIdTipoCal()){
//                    totalgradoAvance = totalgradoAvance.add(ejecucionAValidar.getValor());
//                }
//            }
//            // El grado de avance del proyecto debe sumar 100 en total
//            BigDecimal gradoavanceMax = new BigDecimal("100.00");
//            if(gradoavanceMax.compareTo(totalgradoAvance)!=0){
//                throw new IntranetException(ErroresEnum.RentAvanceGrade);
//            }
//        }
//    }
//
//
//    /** Validar  ofertas de rentabilidad */
//    public void validarOfertaRentabilidad (List<RtEjecuciones> tablaOferta, RtEstadosRentabilidad estadosRentabilidad, PrProyectos proyecto, String trid) throws IntranetException{
//        log.info("[{}]  - validarOfertaRentabilidad", trid);
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//
//        if(proyecto.getFechaAlta()!=null && (proyecto.getEstadoproyecto().getIdEstadosProyecto()==3) && (!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")))) {
//            if ((!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))) && (!empleado.getAuthorities().contains(new Authority("ROLE_DIRECTOR"))) && (!proyecto.getResponsableCM().getIdEmpleado().equals(empleado.getIdEmpleado())) && (!proyecto.getResponsablePR().getIdEmpleado().equals(empleado.getIdEmpleado()))) {
//                log.error("[{}] Los estados de Rentabilidad solo pueden ser editados por el responsable comercial del  proyecto o Administracion {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentValidationNoAdminRcRt);
//            }
//
//            // Las casilla de la tabla de ejecucion se bloquean a mes vencido, no puede editarse dato de un mes que no sea el actual
//            BigDecimal totalDistribucionIncialIngresos = new BigDecimal("0.00");
//
//            for(RtEjecuciones ej : tablaOferta){
//                int idTipocal = ej.getIdTipoCalculoRentabilidad();
//                BigDecimal valor = ej.getValor();
//
//                if(idTipocal == RentabilidadEnum.DISTRIBUCION_INICIAL.getIdTipoCal()){
//                    totalDistribucionIncialIngresos = totalDistribucionIncialIngresos.add(valor);
//                }
//            }
//            // El sumatorio de TOTAL PROYECTO de la distribución de ingresos inicial siempre tiene que ser igual al valor de la oferta
//            if(estadosRentabilidad.getValorOferta().compareTo(totalDistribucionIncialIngresos)!=0){
//                throw new IntranetException(ErroresEnum.RentTotalProyectoAndDistribucionIngresosValidation);
//            }
//
//        }
//    }
//
//
//    /** Valida la tabla de estados de rentabilidad */
//    public void validarEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad, PrProyectos proyecto, String trid) throws IntranetException {
//        log.info("[{}]  - validarEstadosRentabilidad", trid);
//        Integer estado = proyecto.getEstadoproyecto().getIdEstadosProyecto();
//        BigDecimal valorOfertaBDD = rtEstadosRentabilidadRepository.getValorOferta(proyecto.getIdProyecto());
//        BigDecimal rentabilidadInicialBDD = rtEstadosRentabilidadRepository.getRentabilidadInicial(proyecto.getIdProyecto());
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//
//        if(proyecto.getFechaAlta()!=null && proyecto.getEstadoproyecto().getIdEstadosProyecto()==3 && (!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")))) {
//            BigDecimal rentabilidadInicial = estadosRentabilidad.getRentabilidadInicial();
//            if(estadosRentabilidad.getRentabilidadMinimaObjetivo().equals (rentabilidadInicial.intValue() - rentabilidadInicial.intValue()*0.25)){
//                log.error("[{}] El valor de la Rentabilidad Minima Objetivo no es valido en relación con el de Rentabilidad Inicial{}" , trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentMinimoObjetivoValidation);
//            }
//
//            if ((!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))) && (!empleado.getAuthorities().contains(new Authority("ROLE_DIRECTOR"))) && (!proyecto.getResponsableCM().getIdEmpleado().equals(empleado.getIdEmpleado())) && (!proyecto.getResponsablePR().getIdEmpleado().equals(empleado.getIdEmpleado()))) {
//                log.error("[{}] Los estados de Rentabilidad solo pueden ser editados por el responsable comercial del  proyecto o Administracion {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentValidationNoAdminRcRt);
//            }
//
//            if ((estadosRentabilidad.getRentabilidadMinimaObjetivo() == null) || (estadosRentabilidad.getValorOferta() == null) || (estadosRentabilidad.getRentabilidadInicial() == null)) {
//                log.error("[{}] Rentabilidad Minima objetivo, valor oferta o rentabilidad inicial Nulos {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentMinimoObjetivoValorOfertaValidation);
//            }
//
//            if (estadosRentabilidad.getRentabilidadInicial().compareTo(estadosRentabilidad.getRentabilidadMinimaObjetivo()) < 0) {
//                log.error("[{}] Rentabilidad Incial es menor que rentabilidad minima objetivo {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentRInicialMayorRMinimaValidation);
//            }
//
//            if (estadosRentabilidad.getRentabilidadInicial().compareTo(new BigDecimal(0)) < 0) {
//                log.error("[{}] Rentabilidad Incial es menor que 0 {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentRInicialNoNegativeValidation);
//            }
//            if (estadosRentabilidad.getValorOferta().compareTo(new BigDecimal(0)) < 0) {
//                log.error("[{}] Valor Oferta es menor que 0 {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentValorOfertaNoNegativeValidation);
//            }
//
//            // Comprobacion padre-hijo
//            if(proyecto.getIdProyectoPadre()!=null && proyecto.getIdProyectoPadre().getIdProyecto()!=0){
//                RtEstadosRentabilidad estadosRentabilidadPadreBBDD = rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(Integer.valueOf(proyecto.getIdProyectoPadre().getIdProyecto()));
//                if(estadosRentabilidadPadreBBDD.getValorOferta()==null){
//                    throw new IntranetException(ErroresEnum.RentValorOfertaPadreValidation);
//                }
//                if(estadosRentabilidadPadreBBDD.getValorOferta().compareTo(estadosRentabilidad.getValorOferta())<0){
//                    throw new IntranetException(ErroresEnum.RentValorOfertaHijoValorOfertaPadreValidation);
//                }
//            }
//        }
//        else if(estado!=3 && valorOfertaBDD != null && (!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))
//                && (!empleado.getAuthorities().contains(new Authority("ROLE_DIRECTOR"))))){
//            // Si el proyecto no esta en estado PROPUESTA no se puede editar los datos de estados de rentabilidad
//            if ((valorOfertaBDD.compareTo(estadosRentabilidad.getValorOferta()) != 0) || (rentabilidadInicialBDD.compareTo(estadosRentabilidad.getRentabilidadInicial()) != 0)) {
//                log.error("[{}] Los estados de Rentabilidad solo pueden ser editables en estado PROPUESTA  {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RenStatusProjectEstadosRentValidation);
//            }
//        }
//
//    }
//
//    /** Metodo del cual se obtiene el primer del dia del mes en curso
//     * por ejemplo si el dia actual es 17-06-2020 obtendriamos el
//     * 01-06-2020 */
//    private Date getFirstDayofActualMonth(){
//        Calendar calendar = Calendar.getInstance();
//        calendar.set(Calendar.HOUR_OF_DAY, 0); // ! clear would not reset the hour of day !
//        calendar.clear(Calendar.MINUTE);
//        calendar.clear(Calendar.SECOND);
//        calendar.clear(Calendar.MILLISECOND);
//        calendar.set(Calendar.DAY_OF_MONTH, 1);
//        while (calendar.get(Calendar.DATE) > 1) {
//            calendar.add(Calendar.DATE, -1); // Substract 1 day until first day of month.
//        }
//        Integer firstDayOfMonthTimestamp = Math.toIntExact(calendar.getTimeInMillis());
//        return new Date(firstDayOfMonthTimestamp);
//    }
//

}

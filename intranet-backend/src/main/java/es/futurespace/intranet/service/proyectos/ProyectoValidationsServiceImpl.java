package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.Ofertas;
import es.futurespace.intranet.entity.proyectos.PrPedido;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import es.futurespace.intranet.utils.ValidationService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;
import javax.inject.Inject;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProyectoValidationsServiceImpl implements ProyectoValidationsService {

    private static final Logger log = LogManager.getLogger(ProyectoValidationsServiceImpl.class);

    @Inject
    private OfertasRepository ofertasRepository;

    @Inject
    private ProyectoRepository proyectoRepo;

    @Inject
    private PedidoRepository pedidoRepository;

    @Inject
    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    @Autowired
    private RentabilidadService rentabilidadService;

//    @Inject
//    private PeticionesVacacionesController peticionesVacacionesController;


    /**
     * Validar el estado del proyecto en funcion de los roles y el estado anterior (bbdd)
     */
    public void validateStatusProject(PrProyectos proyectoBDD, PanelProyectoDTO proyectoDTO, EmEmpleados empleadoPersistido) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - validateStatusProject", trid, RequestMethod.GET);

        List<Authority> authorities = empleadoPersistido.getAuthorities();
        boolean esAdmin = false;
        boolean esDirector = false;
        boolean esRC = false;
        boolean rolRC = false;

        for (Authority authority : authorities) {
            if (authority.getNombre().equals("ROLE_ADMIN")) {
                esAdmin = true;
            } else if (authority.getNombre().equals("ROLE_DIRECTOR")) {
                esDirector = true;
            } else if (authority.getNombre().equals("ROLE_RESP_COMERCIAL")) {
                rolRC = true;
            }
        }

        //if (((empleadoPersistido.getIdEmpleado().toString()).equals((proyectoBDD.getResponsableCM().getIdEmpleado().toString()))) && rolRC == true) {
        /*    esRC = true;
        }


        if ((!proyectoBDD.getEstadoproyecto().getIdEstadosProyecto().equals(proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto()))) {
            if (esDirector == false && esRC == false && esAdmin == false) {
                throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
            } else {
                if ((proyectoBDD.getEstadoproyecto().getIdEstadosProyecto() == 3) && ((proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto() != 4) &&
                        (proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto() != 5) && (proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto() != 6) &&
                        (proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto() != 7))
                        || (proyectoBDD.getEstadoproyecto().getIdEstadosProyecto() == 4 && proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto() != 6)
                        || (proyectoBDD.getEstadoproyecto().getIdEstadosProyecto() == 6 && proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto() != 351)
                        || (proyectoBDD.getEstadoproyecto().getIdEstadosProyecto() == 7 && proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto() != null)) {
                    if (esAdmin == false) {
                        throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
                    }
                }
            }*/

    }

        //List<Ofertas> ofertas = ofertasRepository.findByProyecto(proyectoDTO.getProyecto().getIdProyecto());

        //if(proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto() == 5 && (ofertas.size() == 0 && proyectoDTO.getOfertasNuevas().size() == 0
        //        || proyectoDTO.getOfertasABorrar().size() >= (ofertas.size() + proyectoDTO.getOfertasNuevas().size()))){
        //    log.error("[{}] Un proyecto en estado PERDIDA debe llevar asociada una Oferta  {}", empleadoPersistido.getIdCiaEmpleado(), IntranetException.class.getSimpleName());
        //    throw new IntranetException(ErroresEnum.NOT_OFFER_ASSOCIATED_IN_LOST_STATUD);
        //}
    //}

    /**Metodo para validar un ProyectoDTO (Proyecto, ofertas, pedidos, etc)*/
    public void validateProjectDTO(PanelProyectoDTO proyectoDTO)
            throws IntranetException{
        String trid = SecurityUtils.getCurrentUserLogin();
       EmEmpleados empleado = SecurityUtils.getCurrentUser();
        log.debug("[{}] Validando proyectoDTO [{}]",trid, proyectoDTO);

        if(empleado==null){
            log.error("[{}] El usuario es nulo. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        // Validamos los campos principales del proyecto
        if(proyectoDTO.getProyecto() == null){
            log.error("[{}] El campo Proyecto es nulo. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projectDTONull);
        }else{
            validateProyecto(proyectoDTO.getProyecto());
        }

        // Un proyecto como minimo tiene un empleado en el equipo de trabajo, el propio RT
        if(proyectoDTO.getEquipo() == null){
            log.error("[{}] El equipo de trabajo no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projectWorkTeamNull);
        }

        if(!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))) {
            // Validamos las ofertas
            //validateProyectoEstadosAndPedidos(proyectoDTO);

            // Validamos los Pedidos
            //validateProyectoEstadosAndOfertas(proyectoDTO);
        }
    }



    /**
     * Metodo para validar un proyecto
     *
     * */
    public void validateProyecto(PrProyectos proyecto)
            throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.debug("[{}] Validando proyecto [{}]", trid, proyecto);
        EmEmpleados empleado = SecurityUtils.getCurrentUser();

        if (ValidationService.isNullOrEmpty(proyecto.getNombre())) {
            log.error("[{}] El campo Descripcion no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecNameNull);
        }

        if (ValidationService.containsSpecialCharacters(proyecto.getNombre())) { // solo para los nuevos proyectos
            log.error("[{}] El campo Descripcion contiene caracteres especiales. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecInvalidCharacters);
        }

        // Validamos las fechas del proyecto
        if((proyecto.getFechaInicio()== null)||(proyecto.getFechaFin()==null)){
            log.error("[{}] El campo Fecha inicio o el campo fecha fin no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecFInicioFFinNull);
        }
        //else if(proyecto.getFechaGarantia()==null && proyecto.getEstadoproyecto().getIdEstadosProyecto()==351 && (!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")))){ // La fecha de garantia no es obligatoria hasta que el proyecto esta en estado finalizado
        //    log.error("[{}] El campo Fecha Garantia no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
        //    throw new IntranetException(ErroresEnum.projecFGarantiaNull);
        //}
        else{
            if(ValidationService.isDateRangeValid(proyecto.getFechaInicio())||ValidationService.isDateRangeValid(proyecto.getFechaFin())||ValidationService.isDateRangeValid(proyecto.getFechaGarantia())){
                if(!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))) {
                    validateProyectoFechas(proyecto);
                }
            }
            else{
                log.error("[{}] El campo Fecha inicio o el campo Fecha fin o el campo Fecha garantia estan fuera de rango. Lanzando {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecFInicioFFinOutofRange);
            }
        }

        if(proyecto.getCliente()== null){
            log.error("[{}] El campo Cliente no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecClientNUll);
        }

        if(proyecto.getLugar()==null){
            log.error("[{}] El campo Lugar no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecPlaceNUll);
        }

        if(proyecto.getIdTiposDesarrollo()==null){
            log.error("[{}] El campo Tipo Desarrollo no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecTipoDesarrolloNUll);
        }

        if(proyecto.getTipoGestorDocumental()==null){
            log.error("[{}] El campo Tipo Gestor Tipo Documental no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecTipoGestorDocumentalNUll);
        }

        if(proyecto.getIdTipoproyecto()==null){
            log.error("[{}] El campo Tipo Proyecto no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecTipoProyectoNUll);
        }

        if(proyecto.getUnidadEjecucion()==null){
            log.error("[{}] El campo Unidad de Ejecucion no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecUnidadEjecucionNUll);
        }

        if(proyecto.getIdProyectoPadre()==null && proyecto.getIdProyecto()!=0){
            log.error("[{}] El campo Proyecto Padre no esta especificado. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecFatherNUll);
        }

    }

    /** Validar las fechas de proyecto */
    public void validateProyectoFechas(PrProyectos proyecto) throws IntranetException{
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - validateStatusProject", trid, RequestMethod.GET);

        boolean esHijo = proyectoRepo.isProyectHijo(proyecto.getIdProyecto());
        boolean esPadre = proyectoRepo.isProyectFather(proyecto.getIdProyecto());
        log.debug("[{}] Validando fechas de proyecto [{}]", trid, proyecto);

        // Comprobamos que la fecha de inicio es igual al dia actual o posterior, nunca inferior
        if(ValidationService.isDateAfterOrEqualToday(proyecto.getFechaInicio())|| proyecto.getFechaAlta()!=null){
            // Comprobamos que la fecha de inicio es anterior a la fecha de fin
            if(ValidationService.isDate1AfterDate2(proyecto.getFechaInicio(),proyecto.getFechaFin())){
                log.error("[{}] La fecha de inicio es superior a la fecha fin. Lanzando {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecFInicioSmallerFFin);
            }
            if(proyecto.getFechaGarantia()!=null){
                //Comprobamos que la fecha de fin es inferior a la fecha de garantia
                if(ValidationService.isDate1AfterDate2(proyecto.getFechaFin(),proyecto.getFechaGarantia())){
                    log.error("[{}] La fecha de fin es superior a la fecha garantia. Lanzando {}", trid, IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.projecFFinBiggerFGarantia);
                }
            }
            // Si un proyecto es hijo o padre validamos las fechas con respecto las de su familiar
            if(proyecto.getIdProyecto()!=null && proyecto.getIdProyectoPadre() != null) {
                if (proyecto.getIdProyecto() != 0) {
                    if (proyecto.getIdProyectoPadre() != 0) {
                        validateProyectoFechasHijoPadre(proyecto, esHijo, esPadre);
                    }
                }
            }
        }
        else{
            log.error("[{}] La fecha de inicio es inferior a la fecha actual. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecFInicioSmallerFActual);
        }

        // Validamos si se esta cambiando la fecha de fin del proyecto a una inferior a la fecha de hoy (solo llega hasta aqui si no eres admin)
        PrProyectos proyectoBBDD = proyectoRepo.findById(proyecto.getIdProyecto()).orElse(null);
        if(proyectoBBDD != null){
            if(!(proyectoBBDD.getFechaFin().equals(proyecto.getFechaFin()))){// la fecha de fin ha cambiado
                if (!ValidationService.isDateAfterOrEqualToday(proyecto.getFechaFin())){
                    // la fecha de fin es anterior a hoy (no puede ser si no eres admin)
                    throw new IntranetException(ErroresEnum.projecFFinSmallerFActual);
                }
            }
        }

    }

    /** Metodo para validar las fechas de los proyectos Padre-Hijo */
    public void validateProyectoFechasHijoPadre(PrProyectos proyecto,boolean esHijo, boolean esPadre) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - validateStatusProject", trid, RequestMethod.GET);

        log.debug("[{}] Validando fechas de proyecto Padre e Hijo [{}]", trid, proyecto);
        if (esPadre && esHijo && proyecto.getIdProyecto() != 0 && proyecto.getIdProyectoPadre() != 0) {
            log.error("[{}] Hay un problema con el proyecto Padre - Hijo. Lanzando {}", trid, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.projecFatherSonValidation);
        }
        if (esHijo) {
            // La fecha de inicio de un proyecto hijo (Cuyo padre no sea el 0) debe ser mayor a la  fecha inicio de su padre
           // if (ValidationService.isDate1BeforeDate2(proyecto.getFechaInicio(), proyecto.getIdProyectoPadre().getFechaInicio())) {
                log.error("[{}] La fecha de inicio del  proyecto hijo es menor que la del padre. Lanzando {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecFatherFInicioSmallerSonFInicio);
            }
            // En el caso de la fecha de garantia y fin
            // como se le da la opcion al usuario a modificar la del padre no tiene sentido validarlo
        }
        //if (esPadre){
          //  List<PrProyectos> listaProyectosHijos = proyectoRepo.getProyectosHijosCompletos(proyecto.getIdProyecto());
            Date greatterDateFechaGarantia = new Date(0);               // Mayor fecha de Garantia entre los hijos
            Date smallerDateFechaInicio = new Date(64060588800000L);    // Menor fecha de Inicio entre los hijos
            Date greatterDateFechaFin = new Date(0);                    // Mayor fecha de Fin entre los hijos
            /*for (PrProyectos proyectoAux : listaProyectosHijos) {
                if (proyectoAux.getFechaGarantia() != null) {
                    if (greatterDateFechaGarantia.before(proyectoAux.getFechaGarantia())) {
                        greatterDateFechaGarantia = proyectoAux.getFechaGarantia();
                    }
                }
                if (proyectoAux.getFechaInicio() != null) {
                    if (smallerDateFechaInicio.after(proyectoAux.getFechaInicio())) {
                        smallerDateFechaInicio = proyectoAux.getFechaInicio();
                    }
                }
                if (proyectoAux.getFechaFin() != null) {
                    if (greatterDateFechaFin.before(proyectoAux.getFechaFin())) {
                        greatterDateFechaFin = proyectoAux.getFechaFin();
                    }
                }
            }*/
            //
            //if (ValidationService.isDate1BeforeDate2(proyecto.getFechaGarantia(), greatterDateFechaGarantia)) {
            //    log.error("[{}] La fecha de garantía del  proyecto padre es menor a la mayor fecha de garantía de sus hijos. Lanzando {}", trid, IntranetException.class.getSimpleName());
            //    throw new IntranetException(ErroresEnum.projecFatherFGarantiaSmallerSonFGarantia);
            //}
            //if (ValidationService.isDate1BeforeDate2(proyecto.getFechaFin(), greatterDateFechaFin)) {
            //    log.error("[{}] La fecha de fin del  proyecto padre es menor a la mayor fecha fin de sus hijos. Lanzando {}", trid, IntranetException.class.getSimpleName());
            //    throw new IntranetException(ErroresEnum.projecFatherFFinSmallerSonFFin);
            //}
            //if (ValidationService.isDate1AfterDate2OrEquals(proyecto.getFechaInicio(), smallerDateFechaInicio)) {
            //    log.error("[{}] La fecha de inicio del  proyecto padre es mayor o igual  que la del hijo. Lanzando {}", trid, IntranetException.class.getSimpleName());
            //    throw new IntranetException(ErroresEnum.projecFatherFInicioSmallerSonFInicio2);
            //}
        }
//}

    /** Metodo para validar las ofertas de un proyecto para que sean coherentes con el estado del proyecto */
    /*public void validateProyectoEstadosAndOfertas(PanelProyectoDTO proyectoDTO)
            throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.debug("[{}] Validando ofertas del Proyecto [{}]", trid, proyectoDTO);

        List<Ofertas> newOfertas = proyectoDTO.getOfertasNuevas();
        List<Integer> deleteOfertas = proyectoDTO.getOfertasABorrar();
        List<Ofertas> updateOfertas = proyectoDTO.getOfertasEditadas();
        List<Ofertas> ofertas = ofertasRepository.findByProyecto(proyectoDTO.getProyecto().getIdProyecto());

        if((proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto()==4)){//acuerdo
            if((ofertas.isEmpty()) && deleteOfertas.isEmpty() && updateOfertas.isEmpty() && newOfertas.isEmpty()){
                log.error("[{}] Un proyecto en estado acuerdo no tiene insertada oferta {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecAcuerdoNoOffer);
            }
            if((!ofertas.isEmpty()) && (!deleteOfertas.isEmpty())&& updateOfertas.isEmpty() && newOfertas.isEmpty()){
                log.error("[{}] Un proyecto en estado acuerdo tiene oferta pero se le va a borrar y no hay otra insertada para actualizar {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecAcuerdoNoOffer);
            }
        }
        if((proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto()==6)){//PrPedido
            if((ofertas.isEmpty()) && deleteOfertas.isEmpty() && updateOfertas.isEmpty() && newOfertas.isEmpty()){
                log.error("[{}] Un proyecto en estado PrPedido no tiene insertada oferta {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecPedidoNoOffer);
            }
            if((!ofertas.isEmpty()) && (!deleteOfertas.isEmpty())&& updateOfertas.isEmpty() && newOfertas.isEmpty()){
                log.error("[{}] Un proyecto en estado PrPedido tiene oferta pero se le va a borrar y no hay otra insertada para actualizar {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecPedidoNoOffer);
            }
        }

    }*/

    /** Metodo para validar los Pedidos de un proyecto para que sean coherentes con el estado del proyecto */
    /*public void validateProyectoEstadosAndPedidos(PanelProyectoDTO proyectoDTO) // Un proyecto solo tiene que tener pedido en estado pedido
            throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.debug("[{}] Validando Pedidos del Proyecto [{}]", trid, proyectoDTO);

        List<PedidoDTO> newPedidos= proyectoDTO.getPedidosNuevos();
        List<Integer> deletePedidos = proyectoDTO.getPedidosAEliminar();
        List<PedidoDTO> updatePedidos = proyectoDTO.getPedidosEditados();
        if (updatePedidos == null){
            updatePedidos = new ArrayList<>();
        }
        if (newPedidos == null){
            newPedidos = new ArrayList<>();
        }
        List<PrPedido> prPedidos = pedidoRepository.findActiveByIdPro(proyectoDTO.getProyecto().getIdProyecto());


        if((proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto()==4)){//acuerdo
            if((!prPedidos.isEmpty()) && (deletePedidos.isEmpty())){
                log.error("[{}] Un proyecto en estado acuerdo no puede tener un pedido asociado {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecAcuerdoWithPedido);
            }
            if((!deletePedidos.isEmpty()) && ((!updatePedidos.isEmpty())||(!newPedidos.isEmpty()))){
                log.error("[{}] Un proyecto en estado acuerdo no puede tener un pedido asociado {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecAcuerdoWithPedido);
            }
        }

        if((proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto()==6)){//PrPedido
            if((prPedidos ==null || (prPedidos.isEmpty()))  && (!updatePedidos.isEmpty()) && newPedidos.isEmpty()){
                log.error("[{}] Un proyecto en estado PrPedido no tiene insertada pedido {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecPedidoNoPedido);
            }
            if(prPedidos !=null && (!prPedidos.isEmpty()) && (!deletePedidos.isEmpty()) && updatePedidos.isEmpty() && newPedidos.isEmpty()){
                log.error("[{}] Un proyecto en estado PrPedido tiene pedido pero se le va a borrar y no hay otro insertado para actualizar {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecPedidoNoPedido);
            }
        }

    }*/

    /** Se valida el tipo de proyectos para la rentabilidad */
    /*public void validateTipoProyecto(PanelProyectoDTO proyectoDTO, PrProyectos proyectoBDD) throws  IntranetException{
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}]  - validarTipoProyecto", trid);
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        //Obtenemos si hay datos de rentabilidad para tal proyecto
        RtEstadosRentabilidad rtEstadosRentabilidad = rtEstadosRentabilidadRepository.getOne(proyectoDTO.getProyecto().getIdProyecto().longValue());
        if(proyectoBDD != null){
            if (!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")) && rtEstadosRentabilidad != null &&
                    proyectoDTO.getProyecto().getTipoproyecto().getIdTipoProyecto() != 1 && proyectoBDD.getTipoproyecto().getIdTipoProyecto() == 1) {
                log.error("[{}] Cuando el tipo de proyecto es cliente y hay datos de rentabilidad," +
                        " exclusivamente puede cambiar el tipo de proyecto a otro Administración {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecTypeClientWithRentData);
            }
            //En el caso de que Admin camnbie de Cliente a Interno o Inversión se deben eliminar los datos de rentabilidad
            if(empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")) && rtEstadosRentabilidad != null &&
                    proyectoDTO.getProyecto().getTipoproyecto().getIdTipoProyecto() != 1 && proyectoBDD.getTipoproyecto().getIdTipoProyecto() == 1){
//                rentabilidadService.deleteRentabilidad(proyectoDTO.getProyecto().getIdProyecto());
            }
        }
    }*/

    //TODO:  Hasta la finalizacion del refactor de vacaciones esta validacion no se puede hacer en la v3
    /** Metodo para validar que el RT del proyecto no tenga vacaciones para validar del proyecto en el caso de que
     * modifique fecha fin o RT del propio proyecto*/
   // public void validateVacacionesProyecto(PanelProyectoDTO proyectoDTO) throws Exception{
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.debug("[{}] Validando vacaciones para el proyecto [{}]",trid, proyectoDTO);
//
//        Proyecto proyectoEnBDD = proyectoRepo.findById(proyectoDTO.getProyecto().getId()).orElse(null);
//
//        //Se obtienen la vacaiones que tiene pendiente de validar el Responsable Técnico del proyecto
//        ResponseEntity<List<Auxiliar>> vacacionesPorValidar =  peticionesVacacionesController.getEmpleadoVac(proyectoEnBDD.getEmpresponsable().getId());
//
//        //Variable auxiliar que será true en el caso de que haya validaciones de vacaciones pendientes para el proyecto que
//        // se estaá guardando
//        boolean vacacionesPendientesDeProyecto = false;
//
//        //Se localizan las validaciones pendientes para el proyecto actual
//        for(Auxiliar aux : vacacionesPorValidar.getBody()){
//            long idProyectoVacaciones = Long.parseLong(aux.getCampo2());
//            if(idProyectoVacaciones == proyectoDTO.getProyecto().getId()){
//                vacacionesPendientesDeProyecto = true;
//            }
//        }
//        // No se permite guardar el proyecto en el caso de que existan validaciones pendientes, y se haya modificado
//        // el Responsable Técnico y/o la fecha fin
//        if(vacacionesPendientesDeProyecto && ( (!proyectoEnBDD.getEmpresponsable().getId().equals(proyectoDTO.getProyecto().getEmpresponsable().getId())) ||
//                (! DateUtils.isSameDay(proyectoEnBDD.getFfin(),proyectoDTO.getProyecto().getFfin())) )){
//            log.error("[{}] Vacaciones pendientes de validar. Lanzando {}", trid, IntranetException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.projecChangeRTValidation);
//        }
 //   }

 // fin

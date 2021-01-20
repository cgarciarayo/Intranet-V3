package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.controller.proyectos.ProyectoResource;
import es.futurespace.intranet.controller.rentabilidad.RentabilidadController;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.entity.ia.ImputacionHoras;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.ImputacionHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepositoryNOVALE;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.Mail;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static es.futurespace.intranet.utils.enums.EstadoIAEnum.PENDIENTE;
import static es.futurespace.intranet.utils.enums.EstadoIAEnum.RECHAZADO;

@Service
public class RentabilidadServiceImpl implements RentabilidadService {

    private static final Logger log = LogManager.getLogger(RentabilidadServiceImpl.class);
    private final Logger logError = FsLogManager.getErrorLog();
    private static final int rolRT = 1;
    private static final int rolRC = 2;
    private static final int rolDirector = 3;
    private static final int rolRCRT = 5;
    private static final int rolTodos = 4;
    private static final int rolAdmin=6;
    private static final int rolPM_TAM = 7;
    private int filtroRol;

    @Autowired
    private EntityManager em;

    @Autowired
    private EmpleadoRepositoryNOVALE empleadoRepositoryNOVALE;

    @Autowired
    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    @Autowired
    private RtEjecucionesRepository rtEjecucionesRepository;

    @Autowired
    private PuestosRepository puestosRepository;

    @Autowired
    private ImputacionHorasRepository imputacionHorasRepository;

    @Autowired
    private ProyectoResource proyectoResource;

    @Autowired
    private ProyectoService proyectoService;

    @Autowired
    private RentabilidadController rentabilidadController;

    @Autowired
    private ProyectoRepository proyectoRepo;

    @Autowired
    private Environment env;


    /** Metodo que se utiliza para guardar o editar los estados de rentabilidad de un proyecto
     * @ Return devuelve una lista del tipo correo con los correos que tiene que mandar el servicio de envio de correos*/
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_RESP_COMERCIAL, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_ADMINIQA')")
    public List<Mail> saveEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad,
                                              boolean cambioEstado, String estado) throws Exception {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - saveEstadosRentabilidad", trid);
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        RtEstadosRentabilidad aux;
        List<Mail> correos = new ArrayList<>();

        try {
            Integer idProyecto = estadosRentabilidad.getIdProyecto();
            BigDecimal valOfer = estadosRentabilidad.getValorOferta();
            BigDecimal rentMinObjetivo = estadosRentabilidad.getRentabilidadMinimaObjetivo();
            BigDecimal rentIni = estadosRentabilidad.getRentabilidadInicial();
            BigDecimal rentActualFinal = estadosRentabilidad.getRentabilidadActualFinal();

            //Rellenamos el usuario que da de alta el estado de rentabilidad o que lo modifica

            aux= rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(idProyecto);
            if(aux== null){
                estadosRentabilidad.setIdCiaUsuarioAlta(empleado.getIdCiaEmpleado());
                int idUsualta= estadosRentabilidad.getIdCiaUsuarioAlta();
                rtEstadosRentabilidadRepository.saveEstadosRent(idProyecto,valOfer,rentMinObjetivo,
                        rentIni,rentActualFinal,idUsualta);

            }else{
                estadosRentabilidad.setIdCiaUsuarioModi(empleado.getIdCiaEmpleado());
                int idUsuModi=estadosRentabilidad.getIdCiaUsuarioModi();
                rtEstadosRentabilidadRepository.updateEstadosRent(idProyecto,valOfer,rentMinObjetivo,rentIni,
                        rentActualFinal,idUsuModi);
            }

        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(ErroresEnum.RenEjecucionDataValidation);
        }

        try {
            Proyecto p = proyectoRepo.findById(estadosRentabilidad.getIdProyecto()).orElse(null);

            /* Envío de mail a Admin en el caso de que la rentabilidad del proyecto haya bajado en relación
            a la rentabilidad mínima objetivo
             */
            if(estadosRentabilidad.getRentabilidadMinimaObjetivo() != null
                    && estadosRentabilidad.getRentabilidadActualFinal() != null){

                if(estadosRentabilidad.getRentabilidadActualFinal().compareTo
                        (estadosRentabilidad.getRentabilidadMinimaObjetivo()) < 0){
                    correos.add(new Mail(env.getProperty("mail.rrhh"), "", "Rentabilidad del proyecto "
                            +p.getId()+" - "+p.getDescripcion(),
                            "La rentabilidad ("+estadosRentabilidad.getRentabilidadActualFinal()
                                    + "%) del proyecto "+p.getDescripcion()
                                    +" con ID: " +p.getId()+", cuyos responsables son "
                                    +p.getEmpcomercial().getNombre()+" "+p.getEmpcomercial().getPrimerApellido()
                                    +" "+p.getEmpcomercial().getSegundoApellido()+" y "
                                    +p.getEmpresponsable().getNombre()+" "+p.getEmpresponsable().getPrimerApellido()
                                    +p.getEmpresponsable().getSegundoApellido()
                                    +", es inferior a la Rentabilidad Mínima Objetivo: "
                                    +estadosRentabilidad.getRentabilidadMinimaObjetivo()+"%"));
                }

                if(estadosRentabilidad.getRentabilidadActualFinal().compareTo
                        (estadosRentabilidad.getRentabilidadMinimaObjetivo()) < 0
                        && p.getEmpresponsable().getIdEmpleado().equals(empleado.getIdEmpleado())){
                    correos.add(new Mail(p.getEmpcomercial().getEmail(), "", "Rentabilidad del proyecto "
                            +p.getId()+" - "+p.getDescripcion(),
                            "La rentabilidad ("+estadosRentabilidad.getRentabilidadActualFinal()
                                    +"%) del proyecto "
                                    +p.getDescripcion()+" con ID: " +p.getId()
                                    +", es inferior a la Rentabilidad Mínima Objetivo: "
                                    +estadosRentabilidad.getRentabilidadMinimaObjetivo()+"%"));
                }
            }
            if(cambioEstado){
                String text_subject = String.format(MailConstants.CAMBIO_ESTADO_SUBJECT, p.getId(), p.getDescripcion());
                String text_Body = String.format(MailConstants.CAMBIO_ESTADO_BODY, p.getId(), p.getDescripcion(), estado);

                correos.add(new Mail(p.getEmpresponsable().getEmail(), "", text_subject, text_Body));
            }
        } catch (Exception ex) {
            log.info(ErroresEnum.SendingMailError.getValue());
            throw new IntranetException(ErroresEnum.SendingMailError);
        }
        return correos;
    }








    /**
     * Método que calcula la Rentabilidad Actual-Final de un proyecto padre al pasarle por parámetro uno de sus hijos
     * @param proyectoDTO PanelProyectoDTO de un proyecto hijo
     * @return lista de Mail enviado al proeycto padre en el caso de que aún no se haya actualizado su Rentabilidad
     * Actual-Final
     */
    public List<Mail> rentabilidadActualFinalPadre(PanelProyectoDTO proyectoDTO){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - rentabilidadActualFinalPadre", trid);

        List<Mail> correos = new ArrayList<>();
        long idPadre = proyectoDTO.getProyecto().getProyectopadre().getId();
        //Variable para la rentabilidad final del padre
        BigDecimal rentFinalPadre = new BigDecimal(0);
        List<RtEstadosRentabilidad> hijos;
        RtEstadosRentabilidad hijoBDD = null;
        // Obtengo RtEstadoRentabilidad del padre
        RtEstadosRentabilidad padre = rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(Math.toIntExact(idPadre));
        //Obtengo el valor Oferta del padre
        BigDecimal ofertaPadre = padre.getValorOferta();
        //Obtengo la rentabilidad Actual-Final del padre
        BigDecimal rentabilidadPadre = padre.getRentabilidadActualFinal();
        //Obtengo el valor oferta de los hijos
        hijos = rtEstadosRentabilidadRepository.getRtEstadosRentHijos(idPadre);
        //Me creo dos variables auxiliares para la media de la rentabilidad
        BigDecimal ofertaHijosTotal = proyectoDTO.getEstadosRentabilidad().getValorOferta();
        for(RtEstadosRentabilidad r : hijos){
            if(!r.getIdProyecto().equals(proyectoDTO.getProyecto().getId())){
                ofertaHijosTotal = ofertaHijosTotal.add(r.getValorOferta());
            }
            else{
                hijoBDD = r;
            }
        }
        //Si no es igual la suma de ofertas de hijos a la del padre y además el padre tiene rentabilidad final en BDD, se elimina dato
        if(!ofertaHijosTotal.equals(ofertaPadre) && rentabilidadPadre != null){
            padre.setRentabilidadActualFinal(null);
            rtEstadosRentabilidadRepository.save(padre);
        }
        //Si la suma de ofertas de hijos es igual a la del padre se realiza el cálculo de la rentabilidad del padre
        if(ofertaHijosTotal.equals(ofertaPadre)){
            //Recorro la lista de hijos para obtener (ingresos - gastos) y sumarlo a la rentabilidad del padre
            for(RtEstadosRentabilidad hijo : hijos){
                BigDecimal rentabilidadHijo = ingresosMenosGastos(hijo.getIdProyecto());
                rentFinalPadre = rentFinalPadre.add(rentabilidadHijo);
            }
            rentFinalPadre = rentFinalPadre.divide(ofertaPadre,4, RoundingMode.HALF_UP);
            rentFinalPadre = rentFinalPadre.multiply(new BigDecimal(100));
            //Guardo la rentabilidad Actual-Final del padre en BDD
            padre.setRentabilidadActualFinal(rentFinalPadre);
            rtEstadosRentabilidadRepository.save(padre);
        }
        if(hijoBDD != null) {
            if (hijoBDD.getValorOferta() != proyectoDTO.getEstadosRentabilidad().getValorOferta() && !ofertaHijosTotal.equals(ofertaPadre)) {
                Integer idCiaDirector = (int) (long) proyectoDTO.getProyecto().getProyectopadre().getUnidadEjecucion().getIdCiaDirector();
                EmEmpleados directorUnidadEjecucion = empleadoRepositoryNOVALE.findByIdCiaEmpleado(idCiaDirector);
                String texto_subject = String.format(MailConstants.RENTABILIDAD_PADRE_SUBJECT, proyectoDTO.getProyecto().getProyectopadre().getId(),
                        proyectoDTO.getProyecto().getProyectopadre().getDescripcion());
                String texto_body = String.format(MailConstants.RENTABILIDAD_PADRE_BODY, proyectoDTO.getProyecto().getProyectopadre().getId(),
                        proyectoDTO.getProyecto().getProyectopadre().getDescripcion());
                correos.add(new Mail(directorUnidadEjecucion.getEmail(), proyectoDTO.getProyecto().getProyectopadre().getEmpcomercial().getEmail(),
                        texto_subject, texto_body));
            }
        } else if(!ofertaHijosTotal.equals(ofertaPadre)){
            Integer idCiaDirector = (int) (long) proyectoDTO.getProyecto().getProyectopadre().getUnidadEjecucion().getIdCiaDirector();
            EmEmpleados directorUnidadEjecucion = empleadoRepositoryNOVALE.findEmpleadoById(idCiaDirector);
            String texto_subject = String.format(MailConstants.RENTABILIDAD_PADRE_SUBJECT, proyectoDTO.getProyecto().getProyectopadre().getId(),
                    proyectoDTO.getProyecto().getProyectopadre().getDescripcion());
            String texto_body = String.format(MailConstants.RENTABILIDAD_PADRE_BODY, proyectoDTO.getProyecto().getProyectopadre().getId(),
                    proyectoDTO.getProyecto().getProyectopadre().getDescripcion());
            correos.add(new Mail(directorUnidadEjecucion.getEmail(), proyectoDTO.getProyecto().getProyectopadre().getEmpcomercial().getEmail(),
                    texto_subject, texto_body));
        }

        return correos;
    }

    /**
     * Método para calcular (ingresos - gastos) del proyecto pasado por parámetro
     * @param idP el id del proyecto hijo
     * @return BigDecimal de (ingresos - gastos) del hijo pasado por parámetro
     */
    public BigDecimal ingresosMenosGastos(long idP){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - ingresosMenosGastos", trid);

        Integer idProyecto = Math.toIntExact(idP);
        //Variable para el gasto total del proyecto
        BigDecimal gastos = new BigDecimal(0);
        BigDecimal ingresos = new BigDecimal(0);
        try {
            //Obtenemos los costes por puesto: 0:specialist, 1:pl, 2:developer, 3:designer, 4:becario
            ResponseEntity<List<BigDecimal>> responseCostesPuesto = rentabilidadController.getCosteHora(Math.toIntExact(idP));
            List<BigDecimal> costesPuesto = responseCostesPuesto.getBody();
            //Obtenemos los ingresos que corresponen al valor Oferta
            ingresos = rtEstadosRentabilidadRepository.getValorOfertaNotNull(idProyecto);
            if(ingresos == null){
                ingresos = new BigDecimal(0);
            }
            log.info("[ingresosMenosGastos]" + "Ingresos del hijo: " + idProyecto + " son: " + ingresos);
            //Obtenemos los gastos: horas por puesto y otros costes
            List<RtEjecuciones> horasPuestoOtrosCostes = rtEjecucionesRepository.findGastosByProyecto(idProyecto);
            for (RtEjecuciones gasto : horasPuestoOtrosCostes) {
                int idTipoCal = gasto.getIdTipoCalculoRentabilidad();
                if (idTipoCal == 4) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(0)));
                } else if (idTipoCal == 5) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(1)));
                } else if (idTipoCal == 6) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(2)));
                } else if (idTipoCal == 7) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(3)));
                } else if (idTipoCal == 8) {
                    gastos = gastos.add(gasto.getValor());
                } else if (idTipoCal == 14) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(5)));
                } else if (idTipoCal == 15) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(6)));
                } else if (idTipoCal == 16) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(7)));
                } else if (idTipoCal == 17) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(8)));
                } else {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(4)));
                }
                log.info("[ingresosMenosGastos]" + "Gastos parciales del hijo: " + idProyecto + " son: " + gastos);
            }
        } catch (Exception e){
            log.error("[ingresosMenosGastos]"+e);
        }

        log.info("[ingresosMenosGastos]"+"Gastos finales del hijo: "+idProyecto+" son: "+gastos);
        return ingresos.subtract(gastos);
    }

    /**
     * Método que elimina los datos de Rentabilidad (tablas: RtEstadosRentabilidad y RtEjecuciones) del proyecto
     * pasado por parámetro
     * @param idProyecto id del proyecto del cual se eliminan sus datos de Rentabilidad
     */
    public void deleteRentabilidad(Integer idProyecto){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - deleteRentabilidad", trid);

        rtEstadosRentabilidadRepository.deleteEstadosRentabilidad(idProyecto);
        rtEjecucionesRepository.deleteEjecucion(idProyecto);
    }

    public List<RtEstadosRentabilidad>  getAllConRentabilidad(boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, Date fInicio, Date fFin, List<Long> idsProyectos,
                                                              List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllConRentabilidad", trid);

        List<RtEstadosRentabilidad> proyectos = new ArrayList<>();
        EmEmpleados empleado = SecurityUtils.getCurrentUser();

        filtroRol = rol;

        try {
            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE,er.valorOferta,")
                    .append(" er.rentMinObjetivo,er.rentInicial,er.rentActualFinal")
                    .append(" FROM PR_PROYECTOS p, RT_ESTADOS_RENTABILIDAD er, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
                    .append(" WHERE er.idProyecto = p.ID_PROYECTO")
                    .append(" AND p.ID_CLIENTE = c.ID_CLIENTE")
                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO");

            if (filtroRol == rolRT) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado());
            } else if (filtroRol == rolRC) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado());
            } else if (filtroRol == rolRCRT) {
                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado())
                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado() + ")");
            } else if (filtroRol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (filtroRol == rolDirector) {
                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                        .replace("[", "(").replace("]", ")"));
            } else if (filtroRol == rolAdmin){

                if(!seccionesElegidas.isEmpty()){
                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsProyectos.isEmpty()){
                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesComercial.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesTecnicos.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                if(!idsCliente.isEmpty()){
                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
                if(activos){
                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
                }

            } else if (filtroRol == rolPM_TAM) {
                if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getIdEmpleado() + ")");
                    } else {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {

                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");

                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos && filtroRol!=rolAdmin) {
                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
            }


            Query query = em.createNativeQuery(queryBuilder.toString());
            List<Object[]> data = query.getResultList();
            for (Object[] fields : data) {
                RtEstadosRentabilidad rtEstadosRentabilidad = new RtEstadosRentabilidad();
                rtEstadosRentabilidad.setIdProyecto(Integer.valueOf(fields[0].toString()));
                Proyecto datosProyecto = new Proyecto();
                Proyecto datosProyectoPadre = new Proyecto();

                CltClientes datosCliente = new CltClientes();
                datosCliente.setNombre(fields[4].toString());
                datosProyecto.setCliente(datosCliente);
                datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
                datosProyecto.setDescripcion(fields[1].toString());
                datosProyecto.setFinicio((java.sql.Date) fields[2]);
                datosProyecto.setFfin((java.sql.Date) fields[3]);
                datosProyecto.setProyectopadre(datosProyectoPadre);
                rtEstadosRentabilidad.setValorOferta((BigDecimal) fields[6]);
                if((filtroRol != rolRT)) { // La rentabilidad Minima Objetivo no es visible por la vista de  RT
                    rtEstadosRentabilidad.setRentabilidadMinimaObjetivo((BigDecimal) fields[7]);
                }
                rtEstadosRentabilidad.setRentabilidadInicial((BigDecimal) fields[8]);
                rtEstadosRentabilidad.setRentabilidadActualFinal((BigDecimal) fields[9]);

                rtEstadosRentabilidad.setProyecto(datosProyecto);

                proyectos.add(rtEstadosRentabilidad);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        return proyectos;
    }
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /**
     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
     */
    public List<Proyecto>  getAllSinRentabilidad(boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, Date fInicio, Date fFin, List<Long> idsProyectos,
                                                 List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllSinRentabilidad", trid);

        List<Proyecto> proyectos = new ArrayList<>();
        EmEmpleados empleado = SecurityUtils.getCurrentUser();

        filtroRol = rol;

        try {
            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE")
                    .append(" FROM PR_PROYECTOS p, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
                    .append(" WHERE p.ID_CLIENTE = c.ID_CLIENTE")
                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO")
                    .append(" AND  p.ID_PROYECTO NOT IN (SELECT idProyecto FROM RT_ESTADOS_RENTABILIDAD)");

            if (filtroRol == rolRT) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado());
            } else if (filtroRol == rolRC) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado());
            } else if (filtroRol == rolRCRT) {
                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado())
                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado() + ")");
            } else if (filtroRol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (filtroRol == rolDirector) {
                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                        .replace("[", "(").replace("]", ")"));
            } else if (filtroRol == rolAdmin){

                if(!seccionesElegidas.isEmpty()){
                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsProyectos.isEmpty()){
                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesComercial.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesTecnicos.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                if(!idsCliente.isEmpty()){
                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
                if(activos){
                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
                }

            } else if (filtroRol == rolPM_TAM) {
                if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getIdEmpleado() + ")");
                    } else {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");

                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos && filtroRol!=rolAdmin) {
                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
            }


            Query query = em.createNativeQuery(queryBuilder.toString());
            List<Object[]> data = query.getResultList();
            for (Object[] fields : data) {
                Proyecto datosProyecto = new Proyecto();
                Proyecto datosProyectoPadre = new Proyecto();
                CltClientes datosCliente = new CltClientes();
                datosProyecto.setId(Integer.valueOf(fields[0].toString()));
                datosCliente.setNombre(fields[4].toString());
                datosProyecto.setCliente(datosCliente);
                if(fields[5]!=null){
                    datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
                }
                datosProyecto.setDescripcion(fields[1].toString());
                datosProyecto.setFinicio((java.sql.Date) fields[2]);
                datosProyecto.setFfin((java.sql.Date) fields[3]);
                datosProyecto.setProyectopadre(datosProyectoPadre);
                proyectos.add(datosProyecto);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        return proyectos;
    }

    public Page<RtEstadosRentabilidad> getAllConRentabilidadPageable(Pageable pageable, boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, Date fInicio, Date fFin, List<Long> idsProyectos,
                                                                     List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllConRentabilidadPageable", trid);
        long resultsNumber=0;// Number of results of the query. Is used for pagination
        List<RtEstadosRentabilidad> proyectos = new ArrayList<>();
        EmEmpleados empleado = SecurityUtils.getCurrentUser();

        filtroRol = rol;

        try {
            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE,er.valorOferta,")
                    .append(" er.rentMinObjetivo,er.rentInicial,er.rentActualFinal")
                    .append(" FROM PR_PROYECTOS p, RT_ESTADOS_RENTABILIDAD er, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
                    .append(" WHERE er.idProyecto = p.ID_PROYECTO")
                    .append(" AND p.ID_CLIENTE = c.ID_CLIENTE")
                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO");

            if (filtroRol == rolRT) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado());
            } else if (filtroRol == rolRC) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado());
            } else if (filtroRol == rolRCRT) {
                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado())
                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado() + ")");
            } else if (filtroRol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (filtroRol == rolDirector) {
                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                        .replace("[", "(").replace("]", ")"));
            } else if (filtroRol == rolAdmin){

                if(!seccionesElegidas.isEmpty()){
                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsProyectos.isEmpty()){
                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesComercial.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesTecnicos.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                if(!idsCliente.isEmpty()){
                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
                if(activos){
                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
                }

            } else if (filtroRol == rolPM_TAM) {
                if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getIdEmpleado() + ")");
                    } else {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
                    queryBuilder.append(" AND p.ID_SECCION IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");
                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos && filtroRol!=rolAdmin) {
                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
            }

            // sort by column
            if(pageable.getSort()!=null){
                String sort = "";
                String orderBy = "";
                Iterator<Sort.Order> i = pageable.getSort().iterator();
                while (i.hasNext()) {// solo va a tener un resultado
                    Sort.Order order = i.next();
                    orderBy = order.getProperty();
                    sort = order.getDirection().name();
                }
                if(orderBy != null && (!orderBy.equals(""))) {
                    switch (orderBy) {
                        case "id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO");
                            break;

                        case "proyecto.descripcion":
                            queryBuilder.append(" ORDER BY p.TX_NOMBRE");
                            break;

                        case "proyecto.finicio":
                            queryBuilder.append(" ORDER BY p.F_INICIO");
                            break;

                        case "proyecto.ffin":
                            queryBuilder.append(" ORDER BY p.F_FIN");
                            break;

                        case "proyecto.proyectopadre.id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO_PADRE");
                            break;

                        case "proyecto.cliente.descripcion":
                            queryBuilder.append(" ORDER BY c.TX_NOMBRE");
                            break;

                        case "valorOferta":
                            queryBuilder.append(" ORDER BY er.valorOferta");
                            break;

                        case "rentabilidadMinimaObjetivo":
                            queryBuilder.append(" ORDER BY er.rentMinObjetivo");
                            break;

                        case "rentabilidadInicial":
                            queryBuilder.append(" ORDER BY er.rentInicial");
                            break;

                        case "rentabilidadActualFinal":
                            queryBuilder.append(" ORDER BY er.rentActualFinal");
                            break;

                        default:
                            break;
                    }

                    queryBuilder.append(" " + sort);
                }
            }

            Query query = em.createNativeQuery(queryBuilder.toString());
            query.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
            query.setMaxResults(pageable.getPageSize());

            List<Object[]> data = query.getResultList();
            if(!data.isEmpty()){
                resultsNumber = getResultsNumber(queryBuilder.toString());
            }

            for (Object[] fields : data) {
                RtEstadosRentabilidad rtEstadosRentabilidad = new RtEstadosRentabilidad();
                rtEstadosRentabilidad.setIdProyecto(Integer.valueOf(fields[0].toString()));
                Proyecto datosProyecto = new Proyecto();
                Proyecto datosProyectoPadre = new Proyecto();

                CltClientes datosCliente = new CltClientes();
                datosCliente.setNombre(fields[4].toString());
                datosProyecto.setCliente(datosCliente);
                datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
                datosProyecto.setDescripcion(fields[1].toString());
                datosProyecto.setFinicio((java.sql.Date) fields[2]);
                datosProyecto.setFfin((java.sql.Date) fields[3]);
                datosProyecto.setProyectopadre(datosProyectoPadre);
                rtEstadosRentabilidad.setValorOferta((BigDecimal) fields[6]);
                if((filtroRol != rolRT)) { // La rentabilidad Minima Objetivo no es visible por la vista de  RT
                    rtEstadosRentabilidad.setRentabilidadMinimaObjetivo((BigDecimal) fields[7]);
                }
                rtEstadosRentabilidad.setRentabilidadInicial((BigDecimal) fields[8]);
                rtEstadosRentabilidad.setRentabilidadActualFinal((BigDecimal) fields[9]);

                rtEstadosRentabilidad.setProyecto(datosProyecto);

                proyectos.add(rtEstadosRentabilidad);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Page<RtEstadosRentabilidad> page = new PageImpl<>(proyectos,pageable,resultsNumber);
        return page;
    }

    /**
     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
     */
    public Page<Proyecto>  getAllSinRentabilidadPageable(Pageable pageable,boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, Date fInicio, Date fFin, List<Long> idsProyectos,
                                                         List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllSinRentabilidadPageable", trid);

        long resultsNumber=0;// Number of results of the query. It s used for pagination
        List<Proyecto> proyectos = new ArrayList<>();
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        filtroRol = rol;

        try {
            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE")
                    .append(" FROM PR_PROYECTOS p, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
                    .append(" WHERE p.ID_CLIENTE = c.ID_CLIENTE")
                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO")
                    .append(" AND  p.ID_PROYECTO NOT IN (SELECT idProyecto FROM RT_ESTADOS_RENTABILIDAD)");

            if (filtroRol == rolRT) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado());
            } else if (filtroRol == rolRC) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado());
            } else if (filtroRol == rolRCRT) {
                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado())
                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado() + ")");
            } else if (filtroRol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (filtroRol == rolDirector) {
                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                        .replace("[", "(").replace("]", ")"));
            } else if (filtroRol == rolAdmin){

                if(!seccionesElegidas.isEmpty()){
                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsProyectos.isEmpty()){
                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesComercial.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesTecnicos.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                if(!idsCliente.isEmpty()){
                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
                if(activos){
                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
                }

            } else if (filtroRol == rolPM_TAM) {
                if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getIdEmpleado() + ")");
                    } else {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");

                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos && filtroRol!=rolAdmin) {
                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
            }

            // sort by column
            if(pageable.getSort()!=null){
                String sort = "";
                String orderBy = "";
                Iterator<Sort.Order> i = pageable.getSort().iterator();
                while (i.hasNext()) {// solo va a tener un resultado
                    Sort.Order order = i.next();
                    orderBy = order.getProperty();
                    sort = order.getDirection().name();
                }
                if(orderBy != null && (!orderBy.equals(""))) {
                    switch (orderBy) {
                        case "id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO");
                            break;

                        case "descripcion":
                            queryBuilder.append(" ORDER BY p.TX_NOMBRE");
                            break;

                        case "finicio":
                            queryBuilder.append(" ORDER BY p.F_INICIO");
                            break;

                        case "ffin":
                            queryBuilder.append(" ORDER BY p.F_FIN");
                            break;

                        case "proyectopadre.id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO_PADRE");
                            break;

                        case "cliente.descripcion":
                            queryBuilder.append(" ORDER BY c.TX_NOMBRE");
                            break;

                        default:
                            break;
                    }

                    queryBuilder.append(" " + sort);
                }
            }

            Query query = em.createNativeQuery(queryBuilder.toString());
            query.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
            query.setMaxResults(pageable.getPageSize());

            List<Object[]> data = query.getResultList();

            if(!data.isEmpty()){
                resultsNumber = getResultsNumber(queryBuilder.toString());
            }

            for (Object[] fields : data) {
                Proyecto datosProyecto = new Proyecto();
                Proyecto datosProyectoPadre = new Proyecto();
                CltClientes datosCliente = new CltClientes();
                datosProyecto.setId(Integer.valueOf(fields[0].toString()));
                datosCliente.setNombre(fields[4].toString());
                datosProyecto.setCliente(datosCliente);
                if(fields[5]!=null){
                    datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
                }
                datosProyecto.setDescripcion(fields[1].toString());
                datosProyecto.setFinicio((java.sql.Date) fields[2]);
                datosProyecto.setFfin((java.sql.Date) fields[3]);
                datosProyecto.setProyectopadre(datosProyectoPadre);
                proyectos.add(datosProyecto);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        Page<Proyecto> page = new PageImpl<>(proyectos,pageable,resultsNumber);

        return page;
    }
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public long getResultsNumber(String queryAux){
        Query query = em.createNativeQuery("SELECT COUNT(*) FROM ("+ queryAux +") AS total;");
        return  ((BigInteger) query.getSingleResult()).longValue();
    }

    /**
     *  Metodo que devuelve las fechas para la tabla de ejecucion cuando se amplia la fecha fin de proyecto
     * @param fInicio - fecha de inicio
     * @param fFin - fecha de fin
     * @return - Lista de dias
     */
    public List<Object[]> periodoFechaFinAmpliada(String fInicio, String fFin) {
        int totalDias = 0;
        ArrayList<Date> diasLista = new ArrayList<Date>();
        ArrayList<Date> diasOLista = new ArrayList<Date>();
        ArrayList<Boolean> diasdLista = new ArrayList<Boolean>();
        ArrayList<Boolean> diasdELista = new ArrayList<Boolean>();
//        Object[] arrayResultado = new Object[4];
        int contAux = 0;
        int contAux1 = 0;
        int contAux2 = 0;
        int contAux3 = 0;

        Date fechaInicio = java.sql.Date.valueOf(fInicio);
        Date fechaFin = java.sql.Date.valueOf(fFin);


        //Proyecto proyecto = proyectoRepo.findByIdProAndIsActive(idP);

        //Date fechaInicio = proyecto.getFinicio();
        Calendar finicio = Calendar.getInstance();
        finicio.setTime(fechaInicio);
        //Date fechaFin = proyecto.getFfin();
        Calendar ffin = Calendar.getInstance();
        ffin.setTime(fechaFin);
        int ultimoDiaMes = ffin.getActualMaximum(Calendar.DAY_OF_MONTH);
        int anioFin = ffin.get(Calendar.YEAR);
        int mesFin = ffin.get(Calendar.MONTH);
        ffin.set(anioFin,mesFin,ultimoDiaMes);
        Calendar fechaAux = Calendar.getInstance();
        Date fAux = null;
        Calendar cActual = Calendar.getInstance();
        cActual.set(Calendar.HOUR_OF_DAY, 0);
        cActual.set(Calendar.MINUTE, 0);
        cActual.set(Calendar.SECOND, 0);
        cActual.set(Calendar.MILLISECOND, 0);
        Date fechaActual = new Date(cActual.getTime().getTime());

        while ((finicio.compareTo(ffin))<=0 ) {
            fechaAux.setTime(fechaInicio);
            fechaAux.add(Calendar.DAY_OF_YEAR, 1);

            if ((finicio.get(Calendar.MONTH)+1) != (fechaAux.get(Calendar.MONTH)+1)) {
                diasLista.add(fechaInicio);
                diasOLista.add(fechaInicio);
                diasdLista.add(false);
                if((fechaInicio.compareTo(fechaActual))<0){
                    diasdELista.add(true);
                }
                else{
                    diasdELista.add(false);
                }
                finicio.add(Calendar.DAY_OF_YEAR, 1);
                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
                totalDias++;
            } else {
                finicio.add(Calendar.DAY_OF_YEAR, 1);
                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
            }


        }
        diasdLista.add(true);
        diasdELista.add(true);
        int tamaño = diasLista.size();
        Date [] dias = new Date[tamaño];
        for(Date fecha : diasLista){
            dias[contAux] = fecha;
            contAux++;
        }

        int tamaño1 = diasOLista.size();
        Date [] diasO = new Date[tamaño1];
        for(Date fecha : diasOLista){
            diasO[contAux1] = fecha;
            contAux1++;
        }

        int tamaño2 = diasdLista.size();
        Boolean [] d = new Boolean[tamaño2];
        for(Boolean fecha : diasdLista){
            d[contAux2] = fecha;
            contAux2++;
        }

        int tamaño3 = diasdELista.size();
        Boolean [] dE = new Boolean[tamaño3];
        for(Boolean fecha : diasdELista){
            dE[contAux3] = fecha;
            contAux3++;
        }

//        vm.diasO.push("Total Proyecto ");
//        vm.dias.push("Total Proyecto ");
//        vm.dias.push("Horas Disponibles ");
//        vm.dias.push("% Horas Disponibles ");
        List<Object []> lista = new ArrayList<Object[]>();
        lista.add(dias);
        lista.add(diasO);
//        List<Date> periodo = diasLista;
        lista.add(d);
        lista.add(dE);

        return lista;
    }

    /**
     *  Metodo que devuelve las fechas para la tabla de ejecucion
     * @return - Lista de dias
     */
    public List<Object[]> getPeriodo(Long idP) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getPeriodo", trid, RequestMethod.GET);

        int totalDias = 0;
        ArrayList<Date> diasLista = new ArrayList<Date>();
        ArrayList<Date> diasOLista = new ArrayList<Date>();
        ArrayList<Boolean> diasdLista = new ArrayList<Boolean>();
        ArrayList<Boolean> diasdELista = new ArrayList<Boolean>();
        int contAux = 0;
        int contAux1 = 0;
        int contAux2 = 0;
        int contAux3 = 0;


        Proyecto proyecto = proyectoRepo.findById(idP.intValue()).orElse(null);

        Date fechaInicio = proyecto.getFinicio();
        Calendar finicio = Calendar.getInstance();
        finicio.setTime(fechaInicio);
        Date fechaFin = proyecto.getFfin();
        Calendar ffin = Calendar.getInstance();
        ffin.setTime(fechaFin);
        int ultimoDiaMes = ffin.getActualMaximum(Calendar.DAY_OF_MONTH);
        int anioFin = ffin.get(Calendar.YEAR);
        int mesFin = ffin.get(Calendar.MONTH);
        ffin.set(anioFin,mesFin,ultimoDiaMes);
        Calendar fechaAux = Calendar.getInstance();
        Date fAux = null;
        Calendar cActual = Calendar.getInstance();
        cActual.set(Calendar.HOUR_OF_DAY, 0);
        cActual.set(Calendar.MINUTE, 0);
        cActual.set(Calendar.SECOND, 0);
        cActual.set(Calendar.MILLISECOND, 0);
        Date fechaActual = new Date(cActual.getTime().getTime());

        Calendar cMesSiguiente = Calendar.getInstance();
        cMesSiguiente.set(Calendar.HOUR_OF_DAY, 0);
        cMesSiguiente.set(Calendar.MINUTE, 0);
        cMesSiguiente.set(Calendar.SECOND, 0);
        cMesSiguiente.set(Calendar.MILLISECOND, 0);
        cMesSiguiente.add(Calendar.MONTH, 1);
        Date mesSiguiente = new Date(cMesSiguiente.getTime().getTime());

        while ((finicio.compareTo(ffin))<=0 ) {
            fechaAux.setTime(fechaInicio);
            fechaAux.add(Calendar.DAY_OF_YEAR, 1);

            if ((finicio.get(Calendar.MONTH)+1) != (fechaAux.get(Calendar.MONTH)+1)) {
                diasLista.add(fechaInicio);
                diasOLista.add(fechaInicio);
                if((fechaInicio.compareTo(fechaActual))<0){
                    diasdELista.add(true);
                }
                else{
                    diasdELista.add(false);
                }
                if((fechaInicio.compareTo(mesSiguiente))<0){
                    diasdLista.add(true);
                }
                else{
                    diasdLista.add(false);
                }
                finicio.add(Calendar.DAY_OF_YEAR, 1);
                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
                totalDias++;
            } else {
                finicio.add(Calendar.DAY_OF_YEAR, 1);
                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
            }


        }
        diasdLista.add(true);
        diasdELista.add(true);
        int tamaño = diasLista.size();
        Date [] dias = new Date[tamaño];
        for(Date fecha : diasLista){
            dias[contAux] = fecha;
            contAux++;
        }

        int tamaño1 = diasOLista.size();
        Date [] diasO = new Date[tamaño1];
        for(Date fecha : diasOLista){
            diasO[contAux1] = fecha;
            contAux1++;
        }

        int tamaño2 = diasdLista.size();
        Boolean [] d = new Boolean[tamaño2];
        for(Boolean fecha : diasdLista){
            d[contAux2] = fecha;
            contAux2++;
        }

        int tamaño3 = diasdELista.size();
        Boolean [] dE = new Boolean[tamaño3];
        for(Boolean fecha : diasdELista){
            dE[contAux3] = fecha;
            contAux3++;
        }

        List<Object []> lista = new ArrayList<Object[]>();
        lista.add(dias);
        lista.add(diasO);
        lista.add(d);
        lista.add(dE);

        return lista;
    }

    /**
     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo cuando se asigna un nuevo padre. Tambien devuelve si es padre o hijo
     * @param idProyecto - Id del proyecto
     * @param idProyectoPadre - Id del proyecto Padre
     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
     */
    public List<Object> getDatosAsignarNuevoPadre(Long idProyecto, Long idProyectoPadre) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getDatosAsignarNuevoPadre", trid);

        List<Long> hijos = null;
        BigDecimal ofertaDisponible = null;
        //Compruebo si el proyecto es padre
        boolean esPadre = proyectoRepo.isProyectFather(idProyecto.intValue());
        boolean esHijo = false;
        //Compruebo si el proyecto es hijo
        if(idProyectoPadre!=0){
            esHijo=true;
        }
        if(esHijo){ // Si el padre es el 0 tiene disponible la oferta que le de la gana
            ofertaDisponible = rtEstadosRentabilidadRepository.getValorOferta(idProyectoPadre);
            hijos = proyectoRepo.getProyectosHijos(idProyectoPadre);
            for(long id : hijos){
                if(id != idProyecto){
                    BigDecimal ofertaHijo = rtEstadosRentabilidadRepository.getValorOferta(id);
                    if(ofertaHijo != null){
                        ofertaDisponible = ofertaDisponible.subtract(ofertaHijo);
                    }
                }
            }
        }
        List<Object> cosas = new ArrayList<>();
        cosas.add(esPadre);
        cosas.add(esHijo);
        cosas.add(ofertaDisponible);
        return cosas;
    }

    /**
     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo. Tambien devuelve si es padre o hijo
     * @param idProyecto - Id del proyecto
     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
     */
    public List<Object> getPadre(Long idProyecto) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getPadre", trid);
        List<Long> hijos = null;
        BigDecimal ofertaDisponible = null;
        //Compruebo si el proyecto es padre
        boolean esPadre = proyectoRepo.isProyectFather(idProyecto.intValue());
        //Compruebo si el proyecto es hijo
        boolean esHijo = proyectoRepo.isProyectHijo(idProyecto.intValue());
        if(esHijo == true){
            long idProyectoPadre = proyectoRepo.getPadre(idProyecto.intValue());
            ofertaDisponible = rtEstadosRentabilidadRepository.getValorOfertaPadre(idProyectoPadre);
            hijos = proyectoRepo.getProyectosHijos(idProyectoPadre);
            for(long id : hijos){
                if(id != idProyecto){
                    BigDecimal ofertaHijo = rtEstadosRentabilidadRepository.getValorOfertaPadre(id);
                    if(ofertaHijo != null && ofertaDisponible != null){
                        ofertaDisponible = ofertaDisponible.subtract(ofertaHijo);
                    }
                }
            }
        }
        List<Object> cosas = new ArrayList<>();
        cosas.add(esPadre);
        cosas.add(esHijo);
        cosas.add(ofertaDisponible);
        return cosas;
    }

    /**
     * Metodo para obtener los costes hora de los puestos de un proyecto utilizando la tabla historico y master
     * @param idP - id del proyecto
     * @return - Lista con los costes
     */
    public List<BigDecimal> getCosteHora(Long idP) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getCosteHora", trid);
        Integer i =  idP.intValue();
        java.util.Date fInicioProyecto = new Date(proyectoRepo.findFechaInicio(i).getTime());
        Integer idSpecialist = 14;
        Integer idPl = 13;
        Integer idDesigner = 6;
        Integer idDeveloper = 7;
        Integer idBecario = 4;
        Integer idAnalistaInteligencia = 16;
        Integer idAnalistaJuniorInteligencia = 2;
        Integer idAnalistaDatos = 18;
        Integer idAnalistaJuniorDatos = 19;
        BigDecimal specialist;
        BigDecimal specialistMaster;
        BigDecimal specialistHistorico;
        specialistMaster = puestosRepository.costeHoraByCategoria(idSpecialist);
        specialistHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto,idSpecialist);
        if(specialistHistorico != null){
            specialist = specialistHistorico;
        }
        else{
            specialist = specialistMaster;
        }

        BigDecimal pl;
        BigDecimal plMaster;
        BigDecimal plHistorico;
        plMaster = puestosRepository.costeHoraByCategoria(idPl);
        plHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, idPl);
        if(plHistorico != null){
            pl = plHistorico;
        }
        else{
            pl = plMaster;
        }

        BigDecimal designer;
        BigDecimal designerMaster;
        BigDecimal designerHistorico;
        designerMaster = puestosRepository.costeHoraByCategoria(idDesigner);
        designerHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, idDesigner);
        if(designerHistorico != null){
            designer = designerHistorico;
        }
        else{
            designer = designerMaster;
        }

        BigDecimal developer;
        BigDecimal developerMaster;
        BigDecimal developerHistorico;
        developerMaster = puestosRepository.costeHoraByCategoria(idDeveloper);
        developerHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, idDeveloper);
        if(developerHistorico != null){
            developer = developerHistorico;
        }
        else{
            developer = developerMaster;
        }

        BigDecimal becario;
        BigDecimal becarioMaster;
        BigDecimal becarioHistorico;
        becarioMaster = puestosRepository.costeHoraByCategoria(idBecario);
        becarioHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, idBecario);
        if(becarioHistorico != null){
            becario = becarioHistorico;
        }
        else{
            becario = becarioMaster;
        }

        BigDecimal analistaInteligencia;
        BigDecimal analistaInteligenciaMaster;
        BigDecimal analistaInteligenciaHistorico;
        analistaInteligenciaMaster = puestosRepository.costeHoraByCategoria(idAnalistaInteligencia);
        analistaInteligenciaHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, idAnalistaInteligencia);
        if(analistaInteligenciaHistorico != null){
            analistaInteligencia = analistaInteligenciaHistorico;
        }
        else{
            analistaInteligencia = analistaInteligenciaMaster;
        }

        BigDecimal analistaJuniorInteligencia;
        BigDecimal analistaJuniorInteligenciaMaster;
        BigDecimal analistaJuniorInteligenciaHistorico;
        analistaJuniorInteligenciaMaster = puestosRepository.costeHoraByCategoria(idAnalistaJuniorInteligencia);
        analistaJuniorInteligenciaHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, idAnalistaJuniorInteligencia);
        if(analistaJuniorInteligenciaHistorico != null){
            analistaJuniorInteligencia = analistaJuniorInteligenciaHistorico;
        }
        else{
            analistaJuniorInteligencia = analistaJuniorInteligenciaMaster;
        }

        BigDecimal analistaDatos;
        BigDecimal analistaDatosMaster;
        BigDecimal analistaDatosHistorico;
        analistaDatosMaster = puestosRepository.costeHoraByCategoria(idAnalistaDatos);
        analistaDatosHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, idAnalistaDatos);
        if(analistaJuniorInteligenciaHistorico != null){
            analistaDatos = analistaDatosHistorico;
        }
        else{
            analistaDatos = analistaDatosMaster;
        }

        BigDecimal analistaJuniorDatos;
        BigDecimal analistaJuniorDatosMaster;
        BigDecimal analistaJuniorDatosHistorico;
        analistaJuniorDatosMaster = puestosRepository.costeHoraByCategoria(idAnalistaJuniorDatos);
        analistaJuniorDatosHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, idAnalistaJuniorDatos);
        if(analistaJuniorInteligenciaHistorico != null){
            analistaJuniorDatos = analistaJuniorDatosHistorico;
        }
        else{
            analistaJuniorDatos = analistaJuniorDatosMaster;
        }

        List<BigDecimal> costesMedio = new ArrayList<>();
        costesMedio.add(specialist);
        costesMedio.add(pl);
        costesMedio.add(designer);
        costesMedio.add(developer);
        costesMedio.add(becario);
        costesMedio.add(analistaInteligencia);
        costesMedio.add(analistaJuniorInteligencia);
        costesMedio.add(analistaDatos);
        costesMedio.add(analistaJuniorDatos);

        return costesMedio;
    }

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
     */
    public List<RtEstadosRentabilidad> getAllrentabilidadEstados() {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllrentabilidadEstados", trid);

        return rtEstadosRentabilidadRepository.proyectosRentabilidadGetAll();
    }

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos activos
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
     */
    public List<RtEstadosRentabilidad> getActivosrentabilidadEstados() {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getActivosrentabilidadEstados", trid);

        return rtEstadosRentabilidadRepository.proyectosRentabilidadGetActivos();
    }

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de un proyecto por su id
     * @param idProyecto - ide del proyecto
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
     */
    public RtEstadosRentabilidad getProyectosRentabilidad(Integer idProyecto) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getDatosAsignarNuevoPadre", trid);

        return rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(idProyecto);
    }



    /**
     * Metodo que comprueba si el proyecto introducido por parametros tiene analistas
     * @param idP - ide del proyecto a comprobar
     * @return Boolean indicando si contiene empleados con puesto de analista
     */
    public Boolean projectWithAnalysts(Integer idP) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - projectWithAnalysts", trid);
        List<Integer> puestosAnalysts = new ArrayList<>();
        puestosAnalysts.add(PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto());
        puestosAnalysts.add(PuestosEnum.ANALISTA_JUNIOR_DATOS.getIdPuesto());
        puestosAnalysts.add(PuestosEnum.ANALISTA_DATOS.getIdPuesto());
        puestosAnalysts.add(PuestosEnum.ANALISTA_JUNIOR.getIdPuesto());

        boolean hasAnalysts = proyectoService.projectWithAnalysts(idP, puestosAnalysts);
        return hasAnalysts;
    }


    /**
     * Metodo para calcular la rentabilidad de los proyectos padre en funcion del los hijos
     */
    @Transactional(rollbackFor = Exception.class)
    public void getProyectosHijosToUpdateProyectoPadre() {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getProyectosHijosToUpdateProyectoPadre", trid);

        List<Proyecto> proyectosActualizarPadre = new ArrayList<>();
        List<Integer> proyectosActualizarRent = new ArrayList<>();
        BigDecimal cero = new BigDecimal(0);
        try{
            proyectosActualizarRent = rtEjecucionesRepository.getProyectosUpdateRent();
            for(int idProyecto : proyectosActualizarRent){
                long idProyectoLong = (long) idProyecto;
                RtEstadosRentabilidad estadosRentabilidad = new RtEstadosRentabilidad();
                estadosRentabilidad = rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(Math.toIntExact(idProyectoLong));
                BigDecimal ingresosMenosGastos = ingresosMenosGastos(idProyectoLong);
                if(estadosRentabilidad != null && ingresosMenosGastos!=null) {
                    BigDecimal valorOferta = estadosRentabilidad.getValorOferta();
                    if (valorOferta != null){
                        if (!valorOferta.equals(cero) && !ingresosMenosGastos.equals(cero)) {
                            BigDecimal rentFinal = ingresosMenosGastos.divide(valorOferta, 4, RoundingMode.HALF_DOWN);
                            rentFinal = rentFinal.multiply(new BigDecimal(100));
                            if (rentFinal.compareTo(new BigDecimal(1000)) < 0 && rentFinal.compareTo(new BigDecimal(-1000)) > 0) {
                                estadosRentabilidad.setRentabilidadActualFinal(rentFinal);
                                rtEstadosRentabilidadRepository.save(estadosRentabilidad);
                            }
                        }
                    }
                }
            }
            proyectosActualizarPadre = rtEstadosRentabilidadRepository.getProyectosRent();
            for(Proyecto p : proyectosActualizarPadre){
                if(p.getProyectopadre().getId() != 0){
                    rentabilidadPadre(p);
                }
            }
        } catch (Exception e){
            log.error("[getProyectosHijosToUpdateProyectoPadre]"+e);
            logError.error("[getProyectosHijosToUpdateProyectoPadre] "+ Utilities.printStackTrace(e));
            throw e;
        }
    }



    /**
     * Metodo que calcula la rentabilidad del proyecto padre
     * @param p - proyecto
     */
    private void rentabilidadPadre(Proyecto p){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - rentabilidadPadre", trid, RequestMethod.GET);
        log.info("[rentabilidadPadre]"+"Inicio Calculo Rentabilidad Final:" +p.getId());
        try {
            long idPadre = p.getProyectopadre().getId();
            //Variable para la rentabilidad final del padre
            BigDecimal rentFinalPadre = new BigDecimal(0);
            List<RtEstadosRentabilidad> hijos;
            RtEstadosRentabilidad hijoBDD = null;
            // Obtengo RtEstadoRentabilidad del padre
            RtEstadosRentabilidad padre = rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(Math.toIntExact(idPadre));
            if (padre != null) {
                //Obtengo el valor Oferta del padre
                BigDecimal ofertaPadre = padre.getValorOferta();
                //Obtengo la rentabilidad Actual-Final del padre
                BigDecimal rentabilidadPadre = padre.getRentabilidadActualFinal();
                //Obtengo el valor oferta de los hijos
                hijos = rtEstadosRentabilidadRepository.getRtEstadosRentHijos(idPadre);
                //Me creo dos variables auxiliares para la media de la rentabilidad
                BigDecimal ofertaHijosTotal = rtEstadosRentabilidadRepository.getValorOferta(p.getId());
                for (RtEstadosRentabilidad r : hijos) {
                    if (!r.getIdProyecto().equals(p.getId())) {
                        ofertaHijosTotal = ofertaHijosTotal.add(r.getValorOferta());
                    } else {
                        hijoBDD = r;
                    }
                }
                log.info("[rentabilidadPadre]"+" Oferta del padre: " +ofertaPadre+" Oferta hijos: "+ofertaHijosTotal);
                //Si no es igual la suma de ofertas de hijos a la del padre y además el padre tiene rentabilidad final en BDD, se elimina dato
                if (!ofertaHijosTotal.equals(ofertaPadre) && rentabilidadPadre != null) {
                    padre.setRentabilidadActualFinal(null);
                    rtEstadosRentabilidadRepository.save(padre);
                }
                //Si la suma de ofertas de hijos es igual a la del padre se realiza el cálculo de la rentabilidad del padre
                if (ofertaHijosTotal.equals(ofertaPadre)) {
                    log.info("[rentabilidadPadre]"+"Oferta hijos == oferta Padre:" +ofertaPadre);
                    //Recorro la lista de hijos para obtener (ingresos - gastos) y sumarlo a la rentabilidad del padre
                    for (RtEstadosRentabilidad hijo : hijos) {
                        BigDecimal rentabilidadHijo = ingresosMenosGastos(hijo.getIdProyecto());
                        log.info("[rentabilidadPadre]"+"Ingresos-gastos del hijo: " +hijo.getProyecto()+" es: "+rentabilidadHijo);
                        rentFinalPadre = rentFinalPadre.add(rentabilidadHijo);
                    }
                    rentFinalPadre = rentFinalPadre.divide(ofertaPadre, 4, RoundingMode.HALF_UP);
                    rentFinalPadre = rentFinalPadre.multiply(new BigDecimal(100));
                    log.info("[rentabilidadPadre]"+"Rentabilidad del padre: " +padre.getIdProyecto());
                    //Guardo la rentabilidad Actual-Final del padre en BDD
                    if(rentFinalPadre.compareTo(new BigDecimal(1000)) < 0 && rentFinalPadre.compareTo(new BigDecimal(-1000)) > 0){
                        padre.setRentabilidadActualFinal(rentFinalPadre);
                        rtEstadosRentabilidadRepository.save(padre);
                    }
                }
            }
        }
        catch(Exception e){
            log.error(e);
            logError.error("[rentabilidadPadre]"+ Utilities.printStackTrace(e));
            throw e;

        }
        log.info("Fin Calculo Rentabilidad Final:" +p.getId());
    }


}

package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
//import es.futurespace.intranet.repository.ia.ImputacionHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepositoryNOVALE;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEjecucionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.enums.RentabilidadEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class EjecucionesServiceImpl implements EjecucionesService {

//    private static final Logger log = LogManager.getLogger(EjecucionesServiceImpl.class);
//    private final Logger logError = FsLogManager.getErrorLog();
//
//    @Autowired
//    private RtEjecucionesRepository rtEjecucionesRepository;
//
////    @Autowired
////    private ImputacionHorasRepository imputacionHorasRepository;
//
//    @Autowired
//    private ProyectoRepository proyectoRepository;
//
//    @Autowired
//    private EmpleadoRepositoryNOVALE empleadoRepositoryNOVALE;
//
//    private static final String CRON_VOLCADO_DATOS_IAS = "[CRON VOLCADO DE DATOS IAS] ";
//
//    /**Método para guardar los datos de la tabla ejecucion RtEjecuciones del proyecto pasado por parámetro*/
//    @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_RESP_COMERCIAL, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_ADMINIQA')")
//    @Transactional(rollbackFor = Exception.class)
//    public void saveRtEjecuciones(List<RtEjecuciones> ejecuciones, long idP) throws Exception{
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - saveRtEjecuciones", trid);
//
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//        int idProyecto = (int) idP;
//        try {
//            List<RtEjecuciones> ejecucionesBDD = rtEjecucionesRepository.findAllById(idProyecto);
//            List<RtEjecuciones> rentabilidadDTOBDD = new ArrayList<>();
//            List<RtEjecuciones> ejecucionesComunes = new ArrayList<>();
//            for(RtEjecuciones ej : ejecuciones){
//                java.sql.Date fMes = ej.getMes();
//                int idTipocal = ej.getIdTipoCalculoRentabilidad();
//                BigDecimal valor = ej.getValor();
//                //Rellenamos el usuario que da de alta el dato de la tabla oferta o que lo modifica
//                if( !rtEjecucionesRepository.rentEjecucionByIds(idProyecto,idTipocal,fMes)) {
//                    int idUsuAlta = empleado.getIdCiaEmpleado();
//                    rtEjecucionesRepository.save(idProyecto,idTipocal, fMes,valor,idUsuAlta);
//                }else{
//                    int idUsuModi = empleado.getIdEmpleado();
////                    rtEjecucionesRepository.update(idProyecto,idTipocal,fMes,valor,idUsuModi);
//                }
//                for(RtEjecuciones ejBDD: ejecucionesBDD){
//                    if(!rentabilidadDTOBDD.contains(ejBDD)) {
//                        rentabilidadDTOBDD.add(ejBDD);
//                    }
//                    if(ej.getMes().equals(ejBDD.getMes())  && ej.getIdTipoCalculoRentabilidad().equals(ejBDD.getIdTipoCalculoRentabilidad())){
//                        ejecucionesComunes.add(ejBDD);
//                    }
//                }
//            }
//            deleteRtEjecuciones(ejecucionesComunes, ejecucionesBDD, idProyecto);
//
//        } catch (Exception e) {
//            log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
//            throw new IntranetException(ErroresEnum.RenEjecucionDataValidation);
//        }
//    }
//
//
//
//    /**Eliminar los datos de la tabla ejecucion de rentabilidad borrados desde front*/
//    @Transactional(rollbackFor = Exception.class)
//    public void deleteRtEjecuciones(List<RtEjecuciones> ejecucionesFront, List<RtEjecuciones> ejecucionesBDD,
//                                    int idProyecto) throws IntranetException {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - deleteRtEjecuciones", trid);
//        try{
//            for(RtEjecuciones ejBDD: ejecucionesBDD){
//                if(!ejecucionesFront.contains(ejBDD)){
//                    rtEjecucionesRepository.delete(idProyecto,ejBDD.getIdTipoCalculoRentabilidad(),ejBDD.getMes());
//                }
//            }
//        } catch (Exception e) {
//            log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
//            throw new IntranetException(ErroresEnum.RenEjecucionDataValidation);
//        }
//
//    }
//
//
//    /**
//     * Este método actualiza el grado de avance y la distribución de ingresos mensual a 0 del mes pasado
//     * en el caso de que no se haya informado tal valor
//     * @param idProyecto id del proyecto a actualizar
//     * @param esPrimerViernes true si es primer viernes de mes
//     * @param mes mes a actualizar
//     */
//    public void updateGradoAvance(int idProyecto, boolean esPrimerViernes, java.sql.Date mes) {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - updateGradoAvance", trid);
//
//        int idCiaSistema = 0;
//        BigDecimal cero = new BigDecimal(0);
//        try {
//            //Si es primer viernes de mes debemos comprobar si el grado de avance de dicho mes es nulo, y si es así lo seteamos a cero
//            if (esPrimerViernes) {
//                if (!rtEjecucionesRepository.rentEjecucionByIds(idProyecto, RentabilidadEnum.GRADO_AVANCE.getIdTipoCal(), mes)) {
//                    //Seteo a cero el grado de avance
//                    rtEjecucionesRepository.save(idProyecto, RentabilidadEnum.GRADO_AVANCE.getIdTipoCal(), mes, cero, idCiaSistema);
//                }
//                if (!rtEjecucionesRepository.rentEjecucionByIds(idProyecto, RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal(), mes)) {
//                    //Seteo a cero el grado de avance
//                    rtEjecucionesRepository.save(idProyecto, RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal(), mes, cero, idCiaSistema);
//                }
//            }
//        } catch(Exception e){
//            log.error("[updateGradoAvance]");
//            log.error(e);
//        }
//    }
//
//
//    /**
//     * Metodo para obtener los datos de la ejecucion de rentabilidad de un proyecto por su id
//     * @param idP - ide del proyecto
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
//     */
//    public List<RtEjecuciones> getProyectoEjecucion(long idP) {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getProyectoEjecucion", trid);
//
//        int idProyecto = (int)idP;
//        //Lista final que hay que pasarle al front
//        List<RtEjecuciones> ejecucionesDTO = new ArrayList<>();
//        try{
//            ejecucionesDTO = rtEjecucionesRepository.findAllById(idProyecto);
//
//        }
//        catch (Exception e) {
//            log.error(e);
//        }
//
//        return ejecucionesDTO;
//    }
//
//
//    /**
//     * Metodo que vuelva los datos de las tablas de imputaciones en la tabla de ejecucion de rentabilidad
//     * @param fechaInicioRango - fecha de inicio
//     * @param fechaFinRango - fecha de fin
//     * @param idsProyecto - lista con los ids de proyecto
//     */
//    /*
//    public void integrarIAsRentabilidad(String fechaInicioRango, String fechaFinRango, List<Integer> idsProyecto) throws ParseException {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - integrarIAsRentabilidad", trid);
//
//        int idCiaSistema = 0; //ID del usuario de alta o modificadión: 0
//        log.info(CRON_VOLCADO_DATOS_IAS+"HA COMENZADO EL CRON DE LA INTEGRACION DE IA'S CON RENTABILIDAD");
//        log.info(CRON_VOLCADO_DATOS_IAS+"Fecha Inicio Rango: {}, Fecha Fin Rango: {}", fechaInicioRango, fechaFinRango);
//        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
//        try{
//            // Fecha a partir de la cual entra en Producción Rentabilidad
//            String fRent = "2020-08-05";
//            java.sql.Date fInicioRent = new java.sql.Date((formato.parse(fRent)).getTime());
//            List<RtEjecuciones> ejecuciones;
//            //Si hubiesen datos de horas habría que eliminarlos para actualizarlos a las IAs
//            java.sql.Date fActual = new java.sql.Date(Calendar.getInstance().getTime().getTime());
//            java.sql.Date inicioRango =  new java.sql.Date((formato.parse(fechaInicioRango)).getTime());
//            java.sql.Date finRango = new java.sql.Date((formato.parse(fechaFinRango)).getTime());
//            List<Integer> idsProyectoInt = new ArrayList<>();
//
//            if(idsProyecto != null){
////                for(Integer idP : idsProyecto){
////                    Integer id = (int) (long) idP;
////                    idsProyectoInt.add(id);
////                }
//                ejecuciones = rtEjecucionesRepository.findHorasToUpdateByProyectos(fActual, inicioRango, finRango, idsProyecto);
//            } else{
//                ejecuciones = rtEjecucionesRepository.findHorasToUpdate(fActual, inicioRango, finRango);
//            }
//
//            if(ejecuciones != null && !ejecuciones.isEmpty()) {
//                rtEjecucionesRepository.deleteInBatch(ejecuciones);
//            }
//            // Fecha actual
//            Calendar cActual = Calendar.getInstance();
//            //Obtenemos el primer viernes del mes en curso
//            Calendar primerViernesMes = primerViernesMes();
//            log.info(CRON_VOLCADO_DATOS_IAS+ "PRIMER VIERNES MES: ",+primerViernesMes.get(Calendar.DATE));
//            //Si es el primer viernes de mes debemos eliminar los datos de esta columna de mes para horas total, horas pl...
//            boolean esPrimerViernes;
//            if(primerViernesMes.get(Calendar.YEAR)==cActual.get(Calendar.YEAR)&&primerViernesMes.get(Calendar.MONTH)==cActual.get(Calendar.MONTH)
//                    &&primerViernesMes.get(Calendar.DAY_OF_MONTH)==cActual.get(Calendar.DAY_OF_MONTH)){
//                esPrimerViernes = true;
//                cActual.set(Calendar.DAY_OF_MONTH,1);
//                cActual.add(Calendar.MONTH,-1);
//                java.sql.Date mesActual = new java.sql.Date (cActual.getTimeInMillis());
//                List<Integer> idsProyectos = rtEjecucionesRepository.findIds();
//                for(int idProyecto : idsProyectos) {
//                    updateGradoAvance(idProyecto,esPrimerViernes,mesActual);
//                }
//            }
//            List<Integer> idsPadres = proyectoRepository.getIdsPadres();
//            idsPadres.removeIf(Objects::isNull);
//            //Para la subida excepcional del 18/09/2020 (cuando se haga la subida se elimina)
//            Calendar c = Calendar.getInstance();
//            java.sql.Timestamp fechaInicioIAs = new Timestamp(c.getTimeInMillis());
//
//            List<ImputacionHoras> ias = new ArrayList<>();
//            //Se obtienen todas las IAs de proyectos activos a partir de Enero de 2019, cuya tipo de actividad sea 21
//            //(Desarrollo del proyecto)
//            try {
//                if(idsProyecto != null){
////                    ias = imputacionHorasRepository.imputacionesProyectoActivoByFechaInicioAndIdsProyectos(fInicioRent, idsPadres,
////                            fechaInicioIAs, inicioRango, finRango, idsProyecto);
//                } else{
////                    ias = imputacionHorasRepository.imputacionesProyectoActivoByFechaInicio(fInicioRent, idsPadres, fechaInicioIAs, inicioRango, finRango);
//                }
//
//                log.info(CRON_VOLCADO_DATOS_IAS+"FIN OBTENCION IAS");
//                log.info(CRON_VOLCADO_DATOS_IAS+"NUMERO IAS A ANALIZAR: "+ias.size());
//            } catch (Exception e) {
//                log.error(CRON_VOLCADO_DATOS_IAS+"Error al obtener las IA's a analizar"+e);
//            }
//
//            for(ImputacionHoras ia : ias) {
//                try {
//
//                    long idProyectoLong = ia.getImputacionHorasPK().getIaImputacionesActividad().getIdProyecto();
//                    int idProyecto = (int) idProyectoLong;
//                    Integer idEmpleadoCia = ia.getImputacionHorasPK().getIaImputacionesActividad().getIdCiaEmpleado();
//                    BigDecimal valorIA = ia.getNumeroHoras();
//                    java.sql.Date fechaIA = ia.getImputacionHorasPK().getfActividad();
//                    Calendar fechaIACalendar = Calendar.getInstance();
//                    fechaIACalendar.setTime(fechaIA);
//                    fechaIACalendar.set(Calendar.DAY_OF_MONTH, 1);
//                    java.sql.Date mes = new java.sql.Date(fechaIACalendar.getTimeInMillis());
//                    int idTipocal;
//                    long categoria = getCategoriaEnFechaIAS(idEmpleadoCia,fechaIA);
//                    log.info(CRON_VOLCADO_DATOS_IAS+"IA numero: " + ias.indexOf(ia)+" idCiaEmpleado: "+ia.getImputacionHorasPK().
//                            getIaImputacionesActividad().getIdCiaEmpleado()+
//                            " idProyecto: "+idProyecto+" Fecha Imputacion: "+fechaIA);
//
//                    if (categoria == 13) {
//                        idTipocal = 5;
//                    } else if (categoria == 6) {
//                        idTipocal = 6;
//                    } else if (categoria == 7) {
//                        idTipocal = 7;
//                    } else if (categoria == 4) {
//                        idTipocal = 13;
//                    } else if (categoria == 16) {
//                        idTipocal = 14;
//                    } else if (categoria == 2) {
//                        idTipocal = 15;
//                    } else if (categoria == 18) {
//                        idTipocal = 16;
//                    } else if (categoria == 19) {
//                        idTipocal = 17;
//                    }
//                    else {
//                        idTipocal = 4;
//                    }
//                    if (!rtEjecucionesRepository.rentEjecucionByIds(idProyecto, idTipocal, mes)) {
//                        try{
//                            rtEjecucionesRepository.save(idProyecto, idTipocal, mes, valorIA, idCiaSistema);
//                        } catch(Exception e){
//                            log.error(CRON_VOLCADO_DATOS_IAS+"Error al insertar la IA "+ias.indexOf(ia));
//                            logError.error(CRON_VOLCADO_DATOS_IAS+ Utilities.printStackTrace(e));
//                            throw e;
//                        }
//                    } else {
//                        BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
//                        valorAux = valorAux.add(valorIA);
//                        try{
//                            rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
//                        } catch(Exception e){
//                            log.error(CRON_VOLCADO_DATOS_IAS+"Error al hacer update de la IA "+ias.indexOf(ia));
//                            logError.error(CRON_VOLCADO_DATOS_IAS+ Utilities.printStackTrace(e));
//                            throw e;
//                        }
//
//                    }
//                }catch(Exception e){
//                    log.error(CRON_VOLCADO_DATOS_IAS+"Error al obtener los datos de la IA "+e);
//                    logError.error(CRON_VOLCADO_DATOS_IAS+ Utilities.printStackTrace(e));
//                    throw e;
//                }
//
//            }
//
//        } catch (Exception e) {
//            log.error(CRON_VOLCADO_DATOS_IAS+"Error en cron Integración IA's con Rentabilidad"+e);
//            logError.error(CRON_VOLCADO_DATOS_IAS+ Utilities.printStackTrace(e));
//            throw e;
//        }
//
//        log.info(CRON_VOLCADO_DATOS_IAS+"HA FINALIZADO EL CRON DE LA INTEGRACION DE IA'S CON RENTABILIDAD");
//    }
//
//
//
//    /**
//     * Metodo que integra las ias con la tabla ejecucion semana a semana y realiza los correspondientes calculos
//     */
//   /* public void integrarIAsRentabilidadSemanal() {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - integrarIAsRentabilidadSemanal", trid);
//
//        log.info("[CRON SEMANAL RENTABILIDAD]"+"INICIO INTEGRACION IAS");
//        //ID del usuario de alta o modificadión: 0
//        int idCiaSistema = 0;
//        // Fecha actual
//        Calendar cActual = java.util.GregorianCalendar.getInstance();
//        //Obtener fecha de la semana anterior (lanzamiento del cron anterior) para saber qué IA's debemos tener en cuenta
//        Calendar c = Calendar.getInstance();
//
//        try {
//            //Le quito una semana para PRO
//            //c.add(Calendar.WEEK_OF_YEAR, -1);
//            //Le quito un día (para las pruebas en PRE y poder probar cada día en vez de cada semana como será en PRO)
//            c.add(Calendar.DATE, -1);
//            //Convierto a Date ya que las fechas de la entidad IMPUTACIONES HORAS están en Date
//            java.sql.Timestamp fechaInicioIAs = new Timestamp(c.getTimeInMillis());
//            //Obtenemos el primer viernes del mes en curso
//            Calendar primerViernesMes = primerViernesMes();
//            log.info("[CRON SEMANAL RENTABILIDAD]" + "PRIMER VIERNES MES: " + primerViernesMes.get(Calendar.DATE));
//            //Si es el primer viernes de mes debemos eliminar los datos de esta columna de mes para horas total, horas pl...
//            List<RtEjecuciones> ejecuciones;
//            boolean esPrimerViernes = false;
//            if (primerViernesMes.get(Calendar.YEAR) == cActual.get(Calendar.YEAR) && primerViernesMes.get(Calendar.MONTH) == cActual.get(Calendar.MONTH) && primerViernesMes.get(Calendar.DAY_OF_MONTH) == cActual.get(Calendar.DAY_OF_MONTH)) {
//                esPrimerViernes = true;
//                cActual.set(Calendar.DAY_OF_MONTH, 1);
//                java.sql.Date mesActual = new java.sql.Date(cActual.getTimeInMillis());
//                ejecuciones = rtEjecucionesRepository.findByUpdateFirstFriday(mesActual);
//                rtEjecucionesRepository.deleteInBatch(ejecuciones);
//                cActual.add(Calendar.MONTH, -1);
//                java.sql.Date mesAnterior = new java.sql.Date(cActual.getTimeInMillis());
//                List<Integer> idsProyectos = rtEjecucionesRepository.findIds();
//                for (int idProyecto : idsProyectos) {
//                    updateGradoAvance(idProyecto, esPrimerViernes, mesAnterior);
//                }
//            }
//            List<Integer> idsPadres = proyectoRepository.getIdsPadres();
//            idsPadres.removeIf(Objects::isNull);
//            //Obtenemos las IAs de la ultima semana pasando por parametro la fecha a la que se lanzo por ultima vez el cron
//            List<ImputacionHoras> ias =  imputacionHorasRepository.imputacionesUltimaSemana(fechaInicioIAs, idsPadres);
//            log.info("[CRON SEMANAL RENTABILIDAD]" + "NUMERO IAS A ANALIZAR: " + ias.size());
//            log.info("[CRON SEMANAL RENTABILIDAD]" + "FIN OBTENCION IAS");
//            for (ImputacionHoras ia : ias) {
//                Integer idProyectoLong = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getProyecto().getIdProyecto();
//                Integer idProyecto =  idProyectoLong;
//                Integer idEmpleado = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getEmpleado().getIdEmpleado();
//                Integer idEmpleadoCia = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getEmpleado().getIdCiaEmpleado();
//                java.sql.Date fechaInicioIA = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getfInicio();
//                java.sql.Date fechaFinIA = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getfFin();
//                java.sql.Date fechaIA = ia.getImputacionHorasPK().getfActividad();
//                long tipoAct = ia.getImputacionHorasPK().getTipoActividad().getIdTipoActividad();
//                Character estadoIA = ia.getImputacionHorasPK().getProyectoImputado().getEstado();
//                Calendar fechaIACalendar = Calendar.getInstance();
//                fechaIACalendar.setTime(fechaIA);
//                fechaIACalendar.set(Calendar.DAY_OF_MONTH, 1);
//                java.sql.Date mes = new java.sql.Date(fechaIACalendar.getTimeInMillis());
//                long categoria = getCategoriaEnFechaIAS(idEmpleadoCia,fechaIA);
//                log.info("[CRON SEMANAL RENTABILIDAD]" + "Categoría del empleado " + idEmpleado + " en la fecha de imputación " + fechaIA + " :" + categoria);
//                int idTipocal;
//                BigDecimal nHoras = ia.getNumeroHoras();
//                log.info("[CRON SEMANAL RENTABILIDAD]" + "ANALIZANDO IA: " + idEmpleado + "-" + idProyecto + "-" + estadoIA + "-" + nHoras);
//                if (categoria == 13) {
//                    idTipocal = 5;
//                } else if (categoria == 6) {
//                    idTipocal = 6;
//                } else if (categoria == 7) {
//                    idTipocal = 7;
//                } else if (categoria == 4) {
//                    idTipocal = 13;
//                } else if (categoria == 16) {
//                    idTipocal = 14;
//                } else if (categoria == 2) {
//                    idTipocal = 15;
//                } else if (categoria == 18) {
//                    idTipocal = 16;
//                } else if (categoria == 19) {
//                    idTipocal = 17;
//                }
//                else {
//                    idTipocal = 4;
//                }
//                //Obtenemos el histórico anterior a la ultima fecha de lanzaminto del cron
//                BigDecimal nHorasH;
//                nHorasH = imputacionHorasRepository.iaNHorasHistorico2(idEmpleado, idProyectoLong, fechaInicioIA, fechaFinIA, fechaIA, tipoAct, fechaInicioIAs);
//                Character estadoH;
//                estadoH = imputacionHorasRepository.iaEstadoHistorico2(idEmpleado, idProyectoLong, fechaInicioIA, fechaFinIA, fechaInicioIAs);
//                if(estadoH == null){
//                    estadoH = PENDIENTE.getValue().charAt(0);
//                }
//                log.info("[CRON SEMANAL RENTABILIDAD]" + "IA HISTORICO: " + nHorasH + "-" + estadoH);
//
//                //Las horas imputadas en esta semana se suman directamenre para los siguientes casos
//                if ((estadoH.equals(PENDIENTE.getValue().charAt(0)) && nHorasH == null && !estadoIA.equals(RECHAZADO.getValue().charAt(0))) ||
//                        (estadoH.equals(RECHAZADO.getValue().charAt(0)) && (!estadoIA.equals(RECHAZADO.getValue().charAt(0))))) {
//                    log.info("[CRON SEMANAL RENTABILIDAD]" + "Se suman horas: " + nHoras);
//                    if (!rtEjecucionesRepository.rentEjecucionByIds(idProyecto, idTipocal, mes)) {
//                        rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHoras, idCiaSistema);
//                    } else {
//                        BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
//                        valorAux = valorAux.add(nHoras);
//                        rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
//                    }
//                } else if (nHorasH != null) {
//                    //Se suma la diferencia de horas entre el histórcio y la imputación actual de esta semana en los siguientes casos
//                    if ((estadoH.equals(PENDIENTE.getValue().charAt(0)) && nHoras.compareTo(nHorasH) != 0 && !estadoIA.equals(RECHAZADO.getValue().charAt(0))) ||
//                            (!estadoH.equals(RECHAZADO.getValue().charAt(0)) && nHoras.compareTo(nHorasH) != 0 && !estadoIA.equals(RECHAZADO.getValue().charAt(0)))) {
//                        BigDecimal nHorasFinal = nHoras.subtract(nHorasH);
//                        log.info("[CRON SEMANAL RENTABILIDAD]" + "Se suman horas: " + nHorasFinal);
//                        if (!rtEjecucionesRepository.rentEjecucionByIds(idProyecto, idTipocal, mes)) {
//                            rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHorasFinal, idCiaSistema);
//                        } else {
//                            BigDecimal horasAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
//                            nHorasFinal = nHorasFinal.add(horasAux);
//                            rtEjecucionesRepository.update(idProyecto, idTipocal, mes, nHorasFinal, idCiaSistema);
//                        }
//                    }
//                    //Se restan las horas de la semana anterior (tabla master) en los siguientes casos
//                    else if (!estadoH.equals(RECHAZADO.getValue().charAt(0)) && nHoras.compareTo(nHorasH) == 0 && estadoIA.equals(RECHAZADO.getValue().charAt(0))) {
//                        log.info("[CRON SEMANAL RENTABILIDAD]" + "Se restan horas: " + nHoras);
//                        BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
//                        if(valorAux == null){
//                            nHoras = new BigDecimal(0).subtract(nHoras);
//                            rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHoras, idCiaSistema);
//                        } else{
//                            valorAux = valorAux.subtract(nHoras);
//                            rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
//                        }
//
//                    }
//                    //Se restan las horas de la semana anterior (tabla histórico) en los siguientes casos
//                    else if (!estadoH.equals(RECHAZADO.getValue().charAt(0)) && nHoras.compareTo(nHorasH) != 0 && estadoIA.equals(RECHAZADO.getValue().charAt(0))) {
//                        log.info("[CRON SEMANAL RENTABILIDAD]" + "Se restan horas: " + nHorasH);
//                        BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
//                        if(valorAux == null){
//                            nHorasH = new BigDecimal(0).subtract(nHorasH);
//                            rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHorasH, idCiaSistema);
//                        } else{
//                            valorAux = valorAux.subtract(nHorasH);
//                            rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
//                        }
//
//                    }
//                }
//                //Se restan las horas de la semana anterior (tabla master) en los siguientes casos
//                else if (nHorasH == null && !estadoH.equals(RECHAZADO) && estadoIA.equals(RECHAZADO)) {
//                    log.info("[CRON SEMANAL RENTABILIDAD]" + "Se restan horas: " + nHoras);
//                    BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
//                    if(valorAux == null){
//                        nHoras = new BigDecimal(0).subtract(nHoras);
//                        rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHoras, idCiaSistema);
//                    } else{
//                        valorAux = valorAux.subtract(nHoras);
//                        rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
//                    }
//
//                }
//            }
//        } catch(Exception e){
//            log.error("[CRON SEMANAL RENTABILIDAD]"+" Error: "+e);
//        }
//        */
//
//
//    /**
//     * Método para consultar el puesto de un empleado en una fecha determinada
//     * @param idCiaEmpleado id cia del empleado por el que se consulta el cambio de categoría
//     * @param fechaActividad fecha por la que se consulta
//     * @return devuelve el puesto del empleado para la fecha consultada
//     */
//    public Long getCategoriaEnFechaIAS (Integer idCiaEmpleado, java.sql.Date fechaActividad) {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getCategoriaEnFechaIAS", trid);
//
//        Long categoriaActual = empleadoRepositoryNOVALE.findTipoCategoria(idCiaEmpleado);
//
//        //Buscar en histórico cambio en tipo categoria con fecha modificación menor a la fecha de la ia
//        Long categoriaHistorico = empleadoRepositoryNOVALE.findTipoCategoriaHistorico(idCiaEmpleado, categoriaActual, fechaActividad);
//
//        if(categoriaHistorico != null){
//            return categoriaHistorico;
//        }
//        else{
//            return categoriaActual;
//        }
//    }
//
//    public Calendar primerViernesMes(){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - primerViernesMes", trid);
//
//        //Obtenemos el primer viernes del mes en curso
//        Calendar cActual = Calendar.getInstance();
//        int anioActual = cActual.get(Calendar.YEAR);
//        int mesActual = cActual.get(Calendar.MONTH);
//        Calendar primerViernesMes = Calendar.getInstance();
//        primerViernesMes.set(Calendar.YEAR,anioActual);
//        primerViernesMes.set(Calendar.MONTH,mesActual);
//        primerViernesMes.set(Calendar.DAY_OF_WEEK,Calendar.FRIDAY);
//        primerViernesMes.set(Calendar.DAY_OF_WEEK_IN_MONTH, 1);
//        return primerViernesMes;
//    }
}

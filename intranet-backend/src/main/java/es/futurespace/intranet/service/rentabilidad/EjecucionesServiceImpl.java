package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.ImputacionesActividadRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static es.futurespace.intranet.exception.ErroresEnum.EXECUTION_DATA_SAVE_ERROR;
import static es.futurespace.intranet.utils.Constants.*;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.*;

@Service
public class EjecucionesServiceImpl implements EjecucionesService {

    private static final Logger log = LogManager.getLogger(EjecucionesServiceImpl.class);
    private final Logger errorLog = FsLogManager.getErrorLog();

    private final EjecucionesRepository ejecucionesRepository;

    private final ImputacionesActividadRepository imputacionesActividadRepository;

    private final ProyectoRepository proyectoRepository;


    private static final String CRON_VOLCADO_DATOS_IAS = "[CRON VOLCADO DE DATOS IAS] ";

    @Autowired
    public EjecucionesServiceImpl(EjecucionesRepository ejecucionesRepository,
                                  ImputacionesActividadRepository imputacionesActividadRepository,
                                  ProyectoRepository proyectoRepository) {
        this.ejecucionesRepository = ejecucionesRepository;
        this.imputacionesActividadRepository = imputacionesActividadRepository;
        this.proyectoRepository = proyectoRepository;
    }


    @Override
    @Transactional(readOnly=true)
    public EjecucionesProyectoDTO getEjecucionesByIdProyecto(Integer idProyecto){

        EjecucionesProyectoDTO ejecucionesProyectoDTO = new EjecucionesProyectoDTO();
        ejecucionesProyectoDTO.setIdProyecto(idProyecto);

//        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);

//        LocalDate fechaInicio = proyecto.getFechaInicio().toLocalDate().withDayOfMonth(1);
//        LocalDate fechaFin = proyecto.getFechaFin().toLocalDate().withDayOfMonth(1);

        List<RtEjecuciones> ejecucionesList;

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_ANALISTA_DATOS.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaDatos(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, HORAS_ANALISTA_JR_DATOS.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaDatosJunior(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaInteligencia(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasAnalistaJuniorInteligencia(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_BECARIO.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasBecario(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_DESIGNER.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasDesigner(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_DEVELOPER.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasDeveloper(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_PL.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasPl(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,HORAS_OTROS.getIdTipoCal());
        ejecucionesProyectoDTO.setHorasOtros(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,OTROS_COSTES.getIdTipoCal());
        ejecucionesProyectoDTO.setOtrosCostes(this.createEjecucionesMap(ejecucionesList));

        ejecucionesList = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto,GRADO_AVANCE.getIdTipoCal());
        ejecucionesProyectoDTO.setGradoAvance(this.createEjecucionesMap(ejecucionesList));

        return ejecucionesProyectoDTO;

    }

    private Map<String,Float> createEjecucionesMap(List<RtEjecuciones> ejecucionesList){
        Map<String,Float> ejecucionesMap = new HashMap<>();
        for (RtEjecuciones ejecucion: ejecucionesList) {
            ejecucionesMap.put(ejecucion.getMes().toString(),ejecucion.getValor());
        }
        return ejecucionesMap;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEjecuciones(EjecucionesProyectoDTO ejecucionesProyectoDTO) throws IntranetException {

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getGradoAvance(),
                GRADO_AVANCE.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasAnalistaDatos(),
                HORAS_ANALISTA_DATOS.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasAnalistaDatosJunior(),
                HORAS_ANALISTA_JR_DATOS.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasAnalistaInteligencia(),
                HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasAnalistaJuniorInteligencia(),
                HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasBecario(),
                HORAS_BECARIO.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasDeveloper(),
                HORAS_DEVELOPER.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasDesigner(),
                HORAS_DESIGNER.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasOtros(),
                HORAS_OTROS.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getHorasPl(),
                HORAS_PL.getIdTipoCal());

        this.saveOrUpdateEjecuciones(ejecucionesProyectoDTO.getIdProyecto(),ejecucionesProyectoDTO.getOtrosCostes(),
                OTROS_COSTES.getIdTipoCal());


    }

    private void saveOrUpdateEjecuciones(Integer idProyecto, Map<String,Float> ejecuciones, Integer idTipoRentabilidad)
            throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (Map.Entry<String,Float> ejecucion: ejecuciones.entrySet()) {
            java.sql.Date dateEjecucion = Date.valueOf(LocalDate.parse(ejecucion.getKey(), dateTimeFormatter));

            try{
                RtEjecuciones ejecucion2Update = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidadAndMes(
                        idProyecto,idTipoRentabilidad,dateEjecucion);

                if (ejecucion2Update == null){
                    RtEjecuciones newEjecucion = new RtEjecuciones();
                    newEjecucion.setIdTipoCalculoRentabilidad(idTipoRentabilidad);
                    newEjecucion.setIdProyecto(idProyecto);
                    newEjecucion.setMes(dateEjecucion);
                    newEjecucion.setValor(ejecucion.getValue());
                    newEjecucion.setIdCiaUsuarioAlta(userLoggedIdCia);
                    ejecucionesRepository.save(newEjecucion);
                    log.info("[{}] - New execution data saved for project {}, tipe {}, month {} and value {}",
                            userLoggedIn,idProyecto,idTipoRentabilidad,dateEjecucion,ejecucion.getValue());
                }else{
                    ejecucionesRepository.updateValorRtEjecucion(ejecucion2Update.getIdEjecucion(),
                            ejecucion.getValue(), userLoggedIdCia);
                    log.info("[{}] - Updated execution data for project {}, tipe {}, month {} and new value {}",
                            userLoggedIn,idProyecto,idTipoRentabilidad,dateEjecucion,ejecucion.getValue());
                }
            }catch (Exception e){
                log.error("[{}] - Error when try to save execution data for project {}, tipe {}, month {} and value {}",
                        userLoggedIn,idProyecto,idTipoRentabilidad,dateEjecucion,ejecucion.getValue());
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
                throw new IntranetException(EXECUTION_DATA_SAVE_ERROR);
            }


        }

    }


    public Calendar primerViernesMes(){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - primerViernesMes", trid);

        //Obtenemos el primer viernes del mes en curso
        Calendar cActual = Calendar.getInstance();
        int anioActual = cActual.get(Calendar.YEAR);
        int mesActual = cActual.get(Calendar.MONTH);
        Calendar primerViernesMes = Calendar.getInstance();
        primerViernesMes.set(Calendar.YEAR,anioActual);
        primerViernesMes.set(Calendar.MONTH,mesActual);
        primerViernesMes.set(Calendar.DAY_OF_WEEK,Calendar.FRIDAY);
        primerViernesMes.set(Calendar.DAY_OF_WEEK_IN_MONTH, 1);
        return primerViernesMes;
    }
}

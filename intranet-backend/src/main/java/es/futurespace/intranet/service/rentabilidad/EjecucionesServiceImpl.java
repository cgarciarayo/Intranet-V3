package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.repository.ia.ImputacionesActividadRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class EjecucionesServiceImpl implements EjecucionesService {

    private static final Logger log = LogManager.getLogger(EjecucionesServiceImpl.class);
    private final Logger logError = FsLogManager.getErrorLog();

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
    public List<RtEjecuciones> getEjecucionesByIdProyecto(Integer idProyecto){

        return ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEjecucionesByIdProyecto(List<RtEjecuciones> ejecuciones){

        ejecucionesRepository.saveAll(ejecuciones);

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

package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@Service
@EnableScheduling
public class ProyectosCron {

    private static final Logger log = FsLogManager.getLogger(ProyectosCron.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = LogConstants.LOG_ERROR_RESPONSE;
    private static final String ERROR_LOG_RESPONSE = LogConstants.ERROR_LOG;
    private static final String USER_LOGGED = Constants.USER_LOGGED;

    private final ProyectoRepository proyectoRepository;

    private static final Integer FINALIZADA =Constants.FINALIZADA;


    public ProyectosCron(ProyectoRepository proyectoRepository) {
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Establece un proyecto como finalizado una vez haya pasado la fecha fin del mismo
     */
    @Scheduled(cron = "${proyectos.comprobar.fechaFin}")
    private void setProjectFinalState() {
        log.info(LogConstants.LOG_CRON2, USER_LOGGED);

        try { //Acceder a todos los proyectos y actualizar
            LocalDate today = LocalDate.now();
            Date sqlToday = Date.valueOf(today);

            List<PrProyectos> listaProyectos = proyectoRepository.getAllActiveProjects();

            for (PrProyectos proyecto : listaProyectos) {
                if (proyecto.getFechaFin() != null && proyecto.getFechaFin().before(sqlToday)) {
                    proyectoRepository.projectFinished(proyecto.getIdProyecto(), FINALIZADA);
                    log.info(LogConstants.LOG_CRON, USER_LOGGED);
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, ProyectosCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, ProyectosCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
    }
}

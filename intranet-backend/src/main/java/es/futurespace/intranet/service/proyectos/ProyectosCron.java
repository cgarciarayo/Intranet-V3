package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@EnableScheduling
public class ProyectosCron {

    private static final Logger log = FsLogManager.getLogger(ProyectosCron.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

    private static final String MAIL_DATE_FORMAT = "dd/MM/yyyy";

    private static final String USER_LOGGED = "FUTURE SPACE";
    private static final Integer USER_UIDCIA = 0;

    //private final EmailService emailService;
    //private final Environment env;
    private final CalendarioService calendarioService;
    private final EmpleadosRepository empleadosRepository;

    private final ProyectoRepository proyectoRepository;



    public ProyectosCron(CalendarioService calendarioService, EmpleadosRepository empleadosRepository, ProyectoRepository proyectoRepository) {
        this.calendarioService = calendarioService;
        this.empleadosRepository = empleadosRepository;
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Establece un proyecto como finalizado una vez haya pasado la fecha fin del mismo
     */
    @Scheduled(cron = "${proyectos.comprobar.fechaFin}")
    private void setProjectFinalState() {
        log.info("[{}] CRON - setProjectFinalState", USER_LOGGED);

        try { //Acceder a todos los proyectos y actualizar
            LocalDate today = LocalDate.now();
            Date SQLToday = Date.valueOf(today);
            LocalDate expirationDate = calendarioService.getActiveExpirationDate().toLocalDate();

            List <PrProyectos> listaProyectos = new ArrayList<>();
            listaProyectos = proyectoRepository.getAllActiveProjects();

            for(PrProyectos proyecto : listaProyectos)
            {
                if(proyecto.getFechaFin().before(SQLToday)){
                    proyecto.setIdEstadoProyecto(351);
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, ProyectosCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, ProyectosCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
    }
}

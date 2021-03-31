package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.vacaciones.VcVacacionesDatosGeneralesRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@EnableScheduling
class VacacionesCron {

    private static final Logger log = LogManager.getLogger(VacacionesCron.class);

    @Autowired
    private VcVacacionesDatosGeneralesRepository vacacionesAdminRepository;

    @Autowired
    private EmpleadosRepository empleadosRepository;

    /**
     * Establece el contador de diasVacacionesPasado = 0 a todos aquellos empleados cuyos dias de vacaciones a pasado
     * hayan caducado. (Flag vacacionesPasadoNoCaducan = 0)
     * Se ejecuta todos los dias a las 23:55
     */
    @Scheduled(cron = "0 55 23 * * *")
    private void resetPastVacationDaysCounter(){
        log.info("[{}] CRON - ResetPastVacationDaysCounter", VacacionesCron.class.getSimpleName());

        LocalDate today = LocalDate.now();
        LocalDate expirationDate = vacacionesAdminRepository.getActiveExpirationDate().toLocalDate();

       if(today.isEqual(expirationDate)){
            log.info("[{}] Resetting vacation past days of all employees with expiration past vacation days",  VacacionesCron.class.getSimpleName());
            empleadosRepository.resetPastVacationDaysCounterAllEmployees(0);
       }
    }

}

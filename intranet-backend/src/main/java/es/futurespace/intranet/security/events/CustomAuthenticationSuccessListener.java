package es.futurespace.intranet.security.events;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.EmDatosSesionService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Este componente se encarga de atender al evento de logging correcto, reinicia la cuenta de inicios de sesión fallidos,
 * y habilita al usuario asociado a su idCiaEmpleado
 */
@Component
@Log4j2
public class CustomAuthenticationSuccessListener implements ApplicationListener<AuthenticationSuccessEvent> {

    @Autowired
    private EmDatosSesionService emDatosSesionService;

    @Override
    public void onApplicationEvent(AuthenticationSuccessEvent successEvent) {
        String username = successEvent.getAuthentication().getName();
        log.info("*****  Se ha autenticado correctamente al usuario: {}  *****", username);
        try {
            if (emDatosSesionService.primeraIncorporacion(username)) {
                log.info("*****  Primer inicio de sesion del usuario: {}  *****", username);
            }
            if (!emDatosSesionService.desbloqueaCuentaByUsername(username)) {
                throw new BadCredentialsException("***** Cuenta bloqueada por superar el numero de inicios de sesion fallidos *****");
            } else {
                emDatosSesionService.updateUltimaFecha(username);
                log.info("*****  Inicio de sesion actualizado   *****");
            }
        } catch (IntranetException e) {
            log.error(e);
        }
    }
}

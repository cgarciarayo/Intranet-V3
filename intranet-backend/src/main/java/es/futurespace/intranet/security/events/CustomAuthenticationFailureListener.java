package es.futurespace.intranet.security.events;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.EmDatosSesionService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.stereotype.Component;

/**
 * Este componente se encarga de atender al evento de logging fallido, incrementa el número de inicios de sesión fallidos,
 * y, si supera el número de inicios de sesión que se ha determinado, deshabilita la cuenta y establece una fecha de
 * desbloqueo.
 */
@Component
@Log4j2
public class CustomAuthenticationFailureListener implements ApplicationListener<AuthenticationFailureBadCredentialsEvent> {

    @Autowired
    private EmDatosSesionService emDatosSesionService;

    @Override
    public void onApplicationEvent(AuthenticationFailureBadCredentialsEvent failureEvent) {
        String username = failureEvent.getAuthentication().getName();
        log.error("*****  Se ha producido un error al autenticar al usuario: {}  *****", username);
        try {
            emDatosSesionService.updateInicioSesionFallidos(username);
        } catch (IntranetException e) {
            log.error(e);
        }
    }
}

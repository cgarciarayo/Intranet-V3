package es.futurespace.intranet.security.events;

import es.futurespace.intranet.service.fichajes.EmDatosSesionService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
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
public class CustomAuthenticationFailureListener implements ApplicationListener<AuthenticationFailureBadCredentialsEvent> {

    private static final Logger log = FsLogManager.getLogger(CustomAuthenticationFailureListener.class);

    @Autowired
    private EmDatosSesionService emDatosSesionService;

    @Override
    public void onApplicationEvent(AuthenticationFailureBadCredentialsEvent failureEvent) {
        String username = failureEvent.getAuthentication().getName();
        log.error("*****  Se ha producido un error al autenticar al usuario: {}  *****", username);
        emDatosSesionService.updateInicioSesionFallidos(username);
    }
}

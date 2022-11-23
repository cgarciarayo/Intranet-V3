package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Configurable
public class OnStartupCacheLoader {

    private static final Logger log = FsLogManager.getLogger(OnStartupCacheLoader.class);

    @EventListener(ApplicationReadyEvent.class)
    public void loadStartupCaches() {
        log.info("Arrancando caches...");

        CalendarioOnStartUpCache.getInstance();
        EstadosOfertaOnStartupCache.getInstance();
        TipoActividadOnStartupCache.getInstance();
        PuestosOnStartupCache.getInstance();
        TipoDesarrolloOnStartupCache.getInstance();
        TipoProyectoOnStartupCache.getInstance();
        SectoresOnStartupCache.getInstance();
        EstadosProyectoOnStartupCache.getInstance();
        TipoActividadOnStartupCache.getInstance();
        UnidadesEjecucionOnStartupCache.getInstance();
        CompromisosOnStartupCache.getInstance();
        ProbabilidadesVentaOnStartupCache.getInstance();
        TipoClienteOnStartupCache.getInstance();
        ValoresOnStartupCache.getInstance();
        AlarmasOnStartUpCache.getInstance();
        TiposCalculoRentabilidadOnStartUpCache.getInstance();
        //TODO: incluir los .getInstance() de las cachés que se quieran inicializar en arranque
    }
}

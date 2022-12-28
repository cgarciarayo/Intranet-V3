package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.cache.onstartup.TiposGestorDocumentalOnStartupCache;
import es.futurespace.intranet.entity.proyectos.CtTiposGestorDocumental;
import es.futurespace.intranet.repository.proyectos.TiposGestorDocumentalRepository;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TiposGestorDocumentalServiceImpl implements TiposGestorDocumentalService {

    private static final Logger log = FsLogManager.getLogger(TiposGestorDocumentalServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private TiposGestorDocumentalRepository tiposGestorDocumentalRepository;

    @Override
    public List<CtTiposGestorDocumental> getAllTiposGestorDocumental(String trid) {
        try {
            TiposGestorDocumentalOnStartupCache tiposGestorDocumentalCache = TiposGestorDocumentalOnStartupCache.getInstance();
            List<CtTiposGestorDocumental> tiposGestorDocumentalList = tiposGestorDocumentalCache.getAllTiposGestorDocumental();
            log.debug("[{}] tiposGestorDocumentalList.size = {}", trid, tiposGestorDocumentalList.size());
            if (log.isTraceEnabled()) {
                tiposGestorDocumentalList.forEach(e -> log.trace(LogConstants.LOG_DEBUG_IN, trid, e.toString()));
            }
            return tiposGestorDocumentalList;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, trid, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(LogConstants.LOG_ERROR_RESPONSE, trid, Utilities.printStackTrace(e));
            throw e;
        }
    }
}

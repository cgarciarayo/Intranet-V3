package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoGestorDocumentacionRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.*;


@Service
public class TipoGestorDocumentacionServiceImpl implements TipoGestorDocumentacionService {

    private static final Logger log = FsLogManager.getLogger(TipoGestorDocumentacionServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final TipoGestorDocumentacionRepository tipoGestorDocumentacionRepository;

    @Autowired
    TipoGestorDocumentacionServiceImpl(TipoGestorDocumentacionRepository tipoGestorDocumentacionRepository) {
        this.tipoGestorDocumentacionRepository = tipoGestorDocumentacionRepository;
    }

    /**
     * Devuelve una lista con todos los tipos de gestores de documentacion
     *
     * @return List<CtTiposGestorDocumentacion> Lista con todos los tipos de gestores de documentacion
     */
    @Override
    public List<CtTiposGestorDocumentacion> getAllTipoGestorDocumentacion() throws IntranetException {
        try {
            List<CtTiposGestorDocumentacion> tiposGestorDocumentacionList = tipoGestorDocumentacionRepository.findAll();
            log.debug(LogConstants.LOG_TGESTDOC_SIZE, SecurityUtils.getCurrentUserLogin(), tiposGestorDocumentacionList.size());
            if (log.isTraceEnabled())
                tiposGestorDocumentacionList.forEach(e -> log.trace(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), e));
            return tiposGestorDocumentacionList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }
}
package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoGestorDocumentacionRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class TipoGestorDocumentacionServiceImpl implements TipoGestorDocumentacionService {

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
            return tiposGestorDocumentacionList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
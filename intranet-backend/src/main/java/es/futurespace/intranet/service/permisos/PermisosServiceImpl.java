package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.service.vacaciones.VacacionesService;
import es.futurespace.intranet.utils.constants.Constants;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
public class PermisosServiceImpl implements PermisosService {
    private static final String ESTADO = Constants.ESTADO;
    private static final String MANAGER = Constants.MANAGER;
}

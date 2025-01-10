package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.cliente.PaisRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.ProvinciaRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Log4j2
public class UbicacionesServiceImpl implements UbicacionesService {

    @Autowired
    private PaisRepository paisRepository;

    @Autowired
    private ProvinciaRepository provinciaRepository;

    /**
     * Metodo que devuelve una DTO las listas de paises y provincias
     *
     * @return UbicacionesDTO objeto con ambas listas
     */
    @Override
    public UbicacionesDTO getUbicaciones() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_UBICACION, userLoggedIn);

        try {
            UbicacionesDTO ubicaciones = new UbicacionesDTO();

            List<CtPaises> paisesList = paisRepository.getAllPaisesOrderByName();
            List<CtProvincias> provinciasList = provinciaRepository.getAllProvinciasOrderByName();

            ubicaciones.setPaisesList(paisesList);
            ubicaciones.setProvinciasList(provinciasList);

            log.debug(LogConstants.LOG_UBICACION,
                    SecurityUtils.getCurrentUserLogin(),
                    ubicaciones);
            if (log.isTraceEnabled()) {
                paisesList.forEach(e -> log.trace(LogConstants.LOG_DEBUG_IN, userLoggedIn, e));
            }

            return ubicaciones;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<String> getPaisAndProvincia(Integer idPais, Integer idProvincia) {
        return new ArrayList<>(){{
            add(paisRepository.getNombrePaisByIdPais(idPais));
            add(provinciaRepository.getNombreProvinciaByIdProvincia(idProvincia));
        }};
    }
}

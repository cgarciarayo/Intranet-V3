package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoCalculoRentabilidadRepository;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.USER_LOGGED;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class TipoCalculoRentabilidadServiceImpl implements TipoCalculoRentabilidadService {

    @Autowired
    private TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository;

    @Override
    public List<CtTipoCalculoRentabilidad> getAllTipoCalculoRentabilidad() throws IntranetException {
        return tipoCalculoRentabilidadRepository.findAll();
    }

    @Override
    public CtTipoCalculoRentabilidad createTipoCalculoRentabilidad(CtTipoCalculoRentabilidad tipoCalculoRentabilidad) throws IntranetException {
        if (tipoCalculoRentabilidadRepository.existsByDescripcion(tipoCalculoRentabilidad.getDescripcion())) {
            throw new IntranetException(ErroresEnum.RENTABILITY_CALCULATION_TYPE_ALREADY_EXISTS);
        }
        return tipoCalculoRentabilidadRepository.save(tipoCalculoRentabilidad);
    }

    @Override
    public CtTipoCalculoRentabilidad updateTipoCalculoRentabilidad(CtTipoCalculoRentabilidad tipoCalculoRentabilidad) throws IntranetException {
        CtTipoCalculoRentabilidad oldTipoCalculoRentabilidad = tipoCalculoRentabilidadRepository.findById(tipoCalculoRentabilidad.getIdTipoCalculoRent())
                .orElseThrow(() -> new IntranetException(ErroresEnum.RENTABILITY_CALCULATION_TYPE_NOT_FOUND));
        if (tipoCalculoRentabilidadRepository.existsByDescripcion(tipoCalculoRentabilidad.getDescripcion())) {
            throw new IntranetException(ErroresEnum.RENTABILITY_CALCULATION_TYPE_ALREADY_EXISTS);
        }
        oldTipoCalculoRentabilidad.setDescripcion(tipoCalculoRentabilidad.getDescripcion());
        return tipoCalculoRentabilidadRepository.save(oldTipoCalculoRentabilidad);
    }

    @Override
    public int deleteTipoCalculoRentabilidad(Integer idTipoCalculoRentabilidad) throws IntranetException {
        int numeroBorrados;
        try {
            numeroBorrados = tipoCalculoRentabilidadRepository.removeByIdTipoCalculoRentabilidad(idTipoCalculoRentabilidad);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, USER_LOGGED, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
        return numeroBorrados;
    }

    @Override
    public CtTipoCalculoRentabilidad getTipoCalculoRentabilidadByDescripcion(String descripcion) throws IntranetException {
        return tipoCalculoRentabilidadRepository.findByDescripcion(descripcion);
    }

    @Override
    public CtTipoCalculoRentabilidad getTipoCalculoRentabilidadById(Integer idTipoCalculoRentabilidad) throws IntranetException {
        return tipoCalculoRentabilidadRepository.findByIdTipoCalculoRentabilidad(idTipoCalculoRentabilidad);
    }


}

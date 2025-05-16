package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.repository.vacaciones.CtEstadosVacacionesBecaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CtEstadosVacacionesBecaServiceImpl implements CtEstadosVacacionesBecaService {

    @Autowired
    private CtEstadosVacacionesBecaRepository ctEstadosVacacionesBecaRepository;

    public List<CtEstadosVacaciones> todos(){return ctEstadosVacacionesBecaRepository.findAll();}

    public CtEstadosVacaciones porId(int id){return ctEstadosVacacionesBecaRepository.findById(id).orElse(null);}

    public CtEstadosVacaciones crearNuevo(CtEstadosVacaciones nuevoEstado){
        return ctEstadosVacacionesBecaRepository.save(nuevoEstado);
    }

    public CtEstadosVacaciones modificarEstado(int id, CtEstadosVacaciones modificado){
        Optional<CtEstadosVacaciones> optionalEstado = ctEstadosVacacionesBecaRepository.findById(id);
        if (optionalEstado.isPresent()) {
            CtEstadosVacaciones estadoExistente = optionalEstado.get();

            estadoExistente.setEstado(modificado.getEstado());

            ctEstadosVacacionesBecaRepository.save(estadoExistente);
        }
        return modificado;
    }
}

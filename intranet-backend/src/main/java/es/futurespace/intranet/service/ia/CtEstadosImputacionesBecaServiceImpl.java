package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.repository.ia.CtEstadosImputacionesBecaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class CtEstadosImputacionesBecaServiceImpl implements CtEstadosImputacionesBecaService{

    @Autowired
    private CtEstadosImputacionesBecaRepository ctEstadosImputacionesBecaRepository;

    @Override
    public List<CtEstadosImputaciones> todas(){return ctEstadosImputacionesBecaRepository.findAll();}

    @Override
    public CtEstadosImputaciones obtenerEstadoId(int id){
        return ctEstadosImputacionesBecaRepository.findById(id).orElse(null);
    }

    @Override
    public CtEstadosImputaciones crearNueva(CtEstadosImputaciones nuevoEstado){
        return ctEstadosImputacionesBecaRepository.save(nuevoEstado);
    }

    @Override
    public CtEstadosImputaciones modificarEstado(int id, CtEstadosImputaciones modificado){
        Optional<CtEstadosImputaciones> optionalEstado = ctEstadosImputacionesBecaRepository.findById(id);
        if (optionalEstado.isPresent()) {
            CtEstadosImputaciones estadoExistente = optionalEstado.get();
            
            estadoExistente.setNombre(modificado.getNombre());

            ctEstadosImputacionesBecaRepository.save(estadoExistente);
        }
        return modificado;
    }

}

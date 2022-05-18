package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.repository.fichajes.EmDatosSesionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.Date;

@Service
public class EmDatosSesionServiceImpl implements EmDatosSesionService{
    @Autowired
    private EmDatosSesionRepository emDatosSesionRepository;
    @Override

    public Date getUltimoInicioSesion(Integer idCiaEmpleado) {
        Date date=emDatosSesionRepository.getUltimoInicioSesion(idCiaEmpleado);
        return date;
    }

    @Override
    public void updateUltimaFecha(Integer idCiaEmpleado) {
        emDatosSesionRepository.updateUltimaFecha(idCiaEmpleado);
    }

    @Override
    public void primeraIncorporacion(Integer idCiaEmpleado) {
        emDatosSesionRepository.primeraIncorporacion(idCiaEmpleado);
    }


}

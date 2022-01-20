package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaPeriodoImputacionesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
@Service
public class IaPeriodoImputacionesServiceImpl implements IaPeriodoImputacionesService {

    @Autowired
    IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository;

    private List<IaPeriodoImputaciones> ias;

    @Override
    public List<IaPeriodoImputaciones> getData(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> estadosIAs) throws IntranetException {

        try{
            if(estadosIAs.isEmpty()){
                ias  = iaPeriodoImputacionesRepository.getIAsEmployeeBetween(idCiaEmpleado, fechaInicio, fechaFin);
            }else{
                ias  = iaPeriodoImputacionesRepository.getIAsEmployeeDateState(idCiaEmpleado, fechaInicio, fechaFin, estadosIAs);
            }

            return ias;
        }catch(Exception e){
            throw e;
        }

    }

    @Override
    public List<IaPeriodoImputaciones> getAll() {
        return iaPeriodoImputacionesRepository.findAll();
    }

    @Override
    public List<IaPeriodoImputaciones> getDataWithOutDates(Integer idCiaEmpleado, List<Integer> estadosIAs) {
        try{
            if(estadosIAs.isEmpty()){
                ias  = iaPeriodoImputacionesRepository.findAllIasEmployee(idCiaEmpleado);
            }else{
                ias  = iaPeriodoImputacionesRepository.getDataWithOutDates(idCiaEmpleado, estadosIAs);
            }

            return ias;
        }catch(Exception e){
            throw e;
        }
    }
}

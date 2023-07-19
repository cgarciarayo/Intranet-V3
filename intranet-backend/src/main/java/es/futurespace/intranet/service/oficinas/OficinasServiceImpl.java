package es.futurespace.intranet.service.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.repository.oficinas.OficinasRepository;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Log4j2
public class OficinasServiceImpl implements OficinasService {

    private final OficinasRepository oficinasRepository;

    @Autowired
    public OficinasServiceImpl(OficinasRepository oficinasRepository) {
        this.oficinasRepository = oficinasRepository;
    }

    public List<CtOficinas> getAllOffices(String vistaOrigen) {

        List<CtOficinas> listOficinas = new ArrayList<>();

        try {
            if (vistaOrigen.equals(Constants.DOCUMENTS)) {
                listOficinas = oficinasRepository.findAll();
            } else if (vistaOrigen.equals(Constants.EMPLEADOS)) {
                listOficinas = oficinasRepository.getEmployeesOffices();
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_OFICINA_GETALL, e.getMessage(),vistaOrigen);
            throw e;
        }
        return listOficinas;
    }

}

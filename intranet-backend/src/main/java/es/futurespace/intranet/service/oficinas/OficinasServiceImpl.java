package es.futurespace.intranet.service.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.repository.oficinas.OficinasRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OficinasServiceImpl implements OficinasService {

    private static final Logger log = LogManager.getLogger(OficinasServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

    @Autowired
    private OficinasRepository oficinasRepository;

    public List<CtOficinas> getAllOffices (String vistaOrigen) {

        List <CtOficinas> listOficinas = new ArrayList<>();

        try{
            if (vistaOrigen.equals("cmDocumentos")) {
                listOficinas = oficinasRepository.findAll();
            }
            else if (vistaOrigen.equals("empleados")) {
                listOficinas = oficinasRepository.getEmployeesOffices();
            }
        } catch (Exception e) {
            log.error ("Error getting list of offices", e);
            throw e;
        }
        return listOficinas;
    }

    @Override
    public CtOficinas getOfficeById(Integer idOficina) {
        CtOficinas office;
        try{
            office = oficinasRepository.findOfficeById(idOficina);
        } catch (Exception e) {
            log.error ("Error getting list of offices", e);
            throw e;
        }
        return office;
    }
}

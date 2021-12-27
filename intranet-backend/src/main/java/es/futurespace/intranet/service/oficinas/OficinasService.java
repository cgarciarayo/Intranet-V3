package es.futurespace.intranet.service.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;

import java.util.List;

public interface OficinasService {

    List<CtOficinas> getAllOffices(String vistaOrigen);
    CtOficinas getOfficeById (Integer idOficina);
}

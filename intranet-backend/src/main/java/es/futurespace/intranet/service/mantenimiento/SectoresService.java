package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface SectoresService {

    List<CtSectores> getAllSectores(String userLoggedIn, boolean filterActive);

    CtSectores getSector(Integer idSector, String userLoggedIn) throws IntranetException;

    CtSectores createSector(CtSectores ctSectores, String userLoggedIn) throws Exception;

    CtSectores updateSector(CtSectores ctSectores, String userLoggedIn) throws Exception;

    CtSectores bajaSector(Integer idSector, String userLoggedIn) throws Exception;

    CtSectores activarSector(CtSectores ctSectores, String userLoggedIn) throws Exception;

}

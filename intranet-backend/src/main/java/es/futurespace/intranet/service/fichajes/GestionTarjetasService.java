package es.futurespace.intranet.service.fichajes;


import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcUsuariosExternos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.json.simple.parser.ParseException;

import java.security.NoSuchAlgorithmException;
import java.util.List;

public interface GestionTarjetasService {

    List<EmEmpleados> getEmployeeCards () throws IntranetException;

    AcUsuariosExternos createExternalCard(AcUsuariosExternos acUsuariosExternos) throws IntranetException;

    List<TarjetasControlAccesoDTO> getAllAccessControlCards() throws IntranetException, ParseException, NoSuchAlgorithmException;

    List<AcUsuariosExternos> getExternalUsersCards ();
}

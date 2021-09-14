package es.futurespace.intranet.service.fichajes;


import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.fichajes.AcUsuariosExternos;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.json.simple.parser.ParseException;
import org.springframework.http.ResponseEntity;

import java.security.NoSuchAlgorithmException;
import java.util.List;

public interface GestionTarjetasService {

   // List<EmEmpleados> getEmployeeCards () throws IntranetException;
    List<TarjetasControlAccesoDTO> getAccessControlCardsBySite(String procedencia,String userLogged) throws IntranetException, ParseException;

    AcTarjetas createExternalUserCard(AcTarjetas acTarjetas) throws IntranetException;
    AcTarjetas createTemporaryEmployeeCard (AcTarjetas acTarjetas) throws IntranetException;
    AcTarjetas updateExternalUserCard(AcTarjetas acTarjetas) throws IntranetException;

    List<AcTarjetas> getAllActiveExternalUserCards () throws IntranetException;

    List<AcTarjetas> getAllActiveEmployeeCards () throws IntranetException;

    AcTarjetas deleteTarjeta (Integer idTarjeta, String userLoggedIn) throws IntranetException;

    List<AcUsuariosExternos> getExternalUsersCards ();

    AcTarjetas deleteCardForExternalUser(Integer idUsuario, String userLoggedIn) throws IntranetException;
    AcTarjetas registerPermanentCardForEmployee(Integer idCiaEmpleado, String userLoggedIn, int userLoggedIdCia) throws IntranetException;

    ResponseEntity<String> addCard2RaspBerry(String idEmpleado, String numTarjeta, String procedencia) throws IntranetException;

    ResponseEntity<String> modifyCardFromRaspBerry(String idEmpleado, String numTarjeta,String procedencia) throws IntranetException;

    ResponseEntity<String> deleteCardFromRaspBerry(String idEmpleado, String numTarjeta, String procedencia) throws IntranetException;

    void deleteExpiredTemporalCards(String userLogged, int userLoggedIdCia);

    void deleteDischargedEmployeeCards(String userLogged, Integer userLoggedIdCia);

}

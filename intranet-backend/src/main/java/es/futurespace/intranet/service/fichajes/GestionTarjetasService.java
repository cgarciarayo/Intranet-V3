package es.futurespace.intranet.service.fichajes;


import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.FichajesControlAccesoDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.json.simple.parser.ParseException;
import org.springframework.http.ResponseEntity;

import javax.mail.MessagingException;
import java.util.Date;
import java.util.List;

public interface GestionTarjetasService {

    List<TarjetasControlAccesoDTO> getAccessControlCardsBySite(String procedencia,String userLogged) throws IntranetException, ParseException;

    AcTarjetas createExternalUserCard(AcTarjetas acTarjetas) throws IntranetException;
    AcTarjetas createTemporaryEmployeeCard (AcTarjetas acTarjetas) throws IntranetException;
    AcTarjetas updateExternalUserCard(AcTarjetas acTarjetas) throws IntranetException;
    AcTarjetas updateEmployeeCard(AcTarjetas acTarjetas) throws IntranetException;

    List<AcTarjetasDTO> getAllActiveExternalUserCards () throws IntranetException, java.text.ParseException;

    List<TarjetasControlAccesoDTO> getAllCardsFromRaspberrys () throws IntranetException, ParseException;

    List<AcTarjetas> getAllActiveEmployeeCards () throws IntranetException, ParseException;

    AcTarjetas deleteCardForEmployee(Integer idCiaEmpleado, String userLoggedIn) throws IntranetException;

    AcTarjetas deleteCardForExternalUser(Integer idUsuario, String userLoggedIn) throws IntranetException;

    AcTarjetas registerPermanentCardForEmployee(EmEmpleados empleado, String userLoggedIn, int userLoggedIdCia) throws IntranetException;

    ResponseEntity<String> addCard2RaspBerry(String idEmpleado, String numTarjeta, String procedencia, String usserLogged) throws IntranetException;

    ResponseEntity<String> modifyCardFromRaspBerry(String idEmpleado, String numTarjeta, String procedencia, String usserLogged) throws IntranetException;

    ResponseEntity<String> deleteCardFromRaspBerry(String idEmpleado, String numTarjeta, String procedencia, String usserLogged) throws IntranetException;

    List<FichajesControlAccesoDTO> getSignsFromRapsBerry(Date dateTimeInicio, String procedencia, String usserLogged) throws IntranetException, ParseException;

    void deleteExpiredTemporalCards(String userLogged, int userLoggedIdCia);

    void deleteDischargedEmployeeCards(String userLogged, Integer userLoggedIdCia);

    void checkRegisteredCards(String userLogged, Integer userLoggedIdCia) throws MessagingException;

    void getSignsFromRaspberriesAndSaveInDataBase(int userLoggedIdCia, String userLogged) throws IntranetException, MessagingException;

}

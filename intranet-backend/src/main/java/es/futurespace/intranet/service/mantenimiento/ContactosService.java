package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Contacto;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

public interface ContactosService {

    Contacto createContacto(Contacto contacto) throws IntranetException;
    Contacto updateContacto(Contacto contacto) throws IntranetException;
    List<Contacto> getAllContactos() throws IntranetException;
    Contacto getContacto(long id) throws IntranetException;
    void borrarContacto(long id) throws IntranetException;
}

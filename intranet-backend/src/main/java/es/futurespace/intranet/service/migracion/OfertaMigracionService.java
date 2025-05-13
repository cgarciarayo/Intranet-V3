package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface OfertaMigracionService {

    Page<PrOfertas> findAll(Pageable p);

    List<PrOfertas>findByFecha(Date fechaModi, Date fechaAlta);

    PrOfertas findById(Integer id) throws IntranetException;

    PrOfertas create(PrOfertas oferta, Integer userAlta);

    PrOfertas patch(Map<String, Object> updates, Integer id, Integer userModi) throws IntranetException, JsonMappingException;

    PrOfertas update(PrOfertas oferta, Integer id, Integer userModi) throws IntranetException;

    List<PrOfertas> findByProyecto(Integer idProyecto);

    List<PrOfertas> findByResponsable(Integer idResponsable);
}

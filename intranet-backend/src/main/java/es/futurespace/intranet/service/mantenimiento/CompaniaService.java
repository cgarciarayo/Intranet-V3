package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CompaniaDTO;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
public interface CompaniaService {

    Page<CoCompania> getCompaniaPageableActive(Pageable pageable, String userTextFilter) throws IntranetException;
    Page<CoCompania> getCompaniaPageable(Pageable pageable, String userTextFilter) throws IntranetException;
    Page<CompaniaDTO> getCompaniaDTOPageable(Pageable pageable, String userTextFilter) throws IntranetException;
    CoCompania createCompania(CoCompania compania) throws IntranetException;
    CompaniaDTO getDefaultCompaniaDTO() throws IntranetException;
    CoCompania updateCompania(CoCompania compania) throws IntranetException;
    CoCompania bajaCompania(Integer idCompania, String userLoggedIn) throws IntranetException;
    CoCompania activarCompania(CoCompania compania, String userLoggedIn) throws IntranetException;
    Page<CoCompania> getAllCompanias(Pageable pageable,String userTextFilter) throws IntranetException;
    Page<CoCompania> getAllCompaniasActive(Pageable pageable) throws IntranetException;
}
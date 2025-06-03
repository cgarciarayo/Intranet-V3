package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PrEquiposTrabajoApiDTO;
import es.futurespace.intranet.dto.rentabilidad.RtEjecucionesRentApiDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;

import java.util.Date;
import java.util.Map;

public interface EquiposTrabajoApiService {
    public Page<PrEquiposTrabajoApiDTO> findAll(Integer page, Integer size) throws IntranetException;

    public Page<PrEquiposTrabajoApiDTO> findByIdCiaEmpleado(Integer id, Integer page, Integer size) throws IntranetException;

    public Page<PrEquiposTrabajoApiDTO> findByIdProyecto(Integer id, Integer page, Integer size) throws IntranetException;

    //Por fechas previas o posteriores de alta y modificacion
    //Por fecha de alta e id de usuario alta
    public Page<PrEquiposTrabajoApiDTO> findByFechaAltaAndIdAlta(Date fecha, Integer idCiaUsuarioAlta, Integer page, Integer size) throws IntranetException;

    //Por su id
    public PrEquiposTrabajo findByIdEquipoTrabajo(Integer id) throws IntranetException;

    //Por fecha de modi e id de usuario modi
    public Page<PrEquiposTrabajoApiDTO> findByFechaModiAndIdModi(Date fecha, Integer idCiaUsuarioModi, Integer page, Integer size) throws IntranetException;

    //Por fecha de alta
    public Page<PrEquiposTrabajoApiDTO> findByFechaAlta(Date fecha, Integer page, Integer size) throws IntranetException;

    //Por fecha de modi
    public Page<PrEquiposTrabajoApiDTO> findByFechaModi(Date fecha, Integer page, Integer size) throws IntranetException;

    //Posterior fecha de alta
    Page <PrEquiposTrabajoApiDTO> findByFechaAltaPosterior(Date fecha, Integer page, Integer size) throws IntranetException;

    //Previo fecha de alta
    public Page<PrEquiposTrabajoApiDTO> findByFechaAltaPrevia(Date fecha, Integer page, Integer size) throws IntranetException;

    //Posterior fecha de modi
    public Page<PrEquiposTrabajoApiDTO> findByFechaModiPosterior(Date fecha, Integer page, Integer size) throws IntranetException;

    //Previo fecha de mod
    public Page<PrEquiposTrabajoApiDTO> findByFechaModiPrevia(Date fecha, Integer page, Integer size) throws IntranetException;

    //Por fechas de fin
    //Por fecha de alta
    public Page<PrEquiposTrabajoApiDTO> findByFechaFin(Date fecha, Integer page, Integer size) throws IntranetException;

    //Posterior fecha de modi
    public Page<PrEquiposTrabajoApiDTO> findByFechaFinPosterior(Date fecha, Integer page, Integer size) throws IntranetException;

    //Previo fecha de mod
    public Page<PrEquiposTrabajoApiDTO> findByFechaFinPrevia(Date fecha, Integer page, Integer size) throws IntranetException;

    //---------------------ESCRITURA
    //Post completo
    public ResponseEntity<PrEquiposTrabajo> publicarEquipoTrabajo(PrEquiposTrabajo prEquiposTrabajo, Integer idCiaAlta) throws IntranetException;

    //Patch
    public ResponseEntity<PrEquiposTrabajo> patch(Map<String, Object> updates, Integer id, Integer userModi) throws IntranetException;

    //Post por id y modi
    public Page<PrEquiposTrabajoApiDTO> updatePorIdYFecha(PrEquiposTrabajo ejecucionModificar, Integer id, Date fecha, Integer idModi) throws IntranetException;

}

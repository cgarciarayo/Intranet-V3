package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.migracion.LineaNegocioMigracionRepository;
import es.futurespace.intranet.repository.migracion.OfertaMigracionRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.enums.ErroresEnum.OFFER_NOT_FOUND;

@Service
@Transactional
public class OfertaMigracionServiceImpl implements OfertaMigracionService {

    private final OfertaMigracionRepository repository;
    private final ObjectMapper objectMapper;

    private static final String[] CAMPOS_IGNORADOS = {"idOferta", "fechaAlta", "idCiaUsuarioAlta", "fechaModi", "idCiaUsuarioModi"};

    @Autowired
    public OfertaMigracionServiceImpl(OfertaMigracionRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /**
     * Busca multiples ofertas, devolviéndolas de manera paginada
     * permite buscar por fecha de modificación o alta
     * @param fechaModi la fecha de modificación a partir de la que se buscan registros
     * @param fechaAlta la fecha de alta a partir de la que se buscan registros
     * @param p objeto de paginación
     * @return una serie de ofertas que cumplen los filtros en estructura de paginación
     */
    @Override
    public Page<PrOfertas> findAll(Pageable p) {
        return repository.findAll(p);
    }

    @Override
    public List<PrOfertas> findByFecha(Date fechaModi, Date fechaAlta) {
        if (fechaModi != null && fechaAlta != null) {
            return repository.findByFechaModiAfterAndFechaAltaAfter(fechaModi, fechaAlta);
        } else if (fechaModi != null) {
            return repository.findByFechaModiAfter(fechaModi);
        } else if (fechaAlta != null) {
            return repository.findByFechaAltaAfter(fechaAlta);
        } else {
            return repository.findAll();
        }
    }

    /**
     * Busca una oferta a partir de su id
     * @param id el id de la oferta
     * @return la oferta con el id especificado
     * @throws IntranetException en caso de que no se encuentre una oferta
     */
    @Override
    public PrOfertas findById(Integer id) throws IntranetException {
        return repository.findById(id).orElseThrow(()-> new IntranetException(OFFER_NOT_FOUND));
    }

    /**
     *
     * @param fechaAlta
     * @param idCiaUsuarioAlta
     * @return la oferta con el id y la fecha de alta especificadas
     */
    @Override
    public  List<PrOfertas> findByFechaAltaAndIdCiaUsuarioAlta(Date fechaAlta, Integer idCiaUsuarioAlta){
        return this.repository.findByFechaAltaAndIdCiaUsuarioAlta(fechaAlta, idCiaUsuarioAlta);
    }

    /**
     *
     * @param fechaModi
     * @param idCiaUsuarioModi
     * @return las ofertas con el id de usuario y la fecha de modi especificados
     */
    @Override
    public  List<PrOfertas> findByFechaModiAndIdCiaUsuarioModi(Date fechaModi, Integer idCiaUsuarioModi){
        return this.repository.findByFechaModiAndIdCiaUsuarioModi(fechaModi, idCiaUsuarioModi);
    }

    /**
     * Crea una nueva oferta
     * @param oferta la oferta que va a ser creada
     * @param userAlta el usuario que crea la oferta
     * @return la oferta tras haber sido creada
     */
    @Override
    public PrOfertas create(PrOfertas oferta, Integer userAlta) {
        PrOfertas nuevaOferta = new PrOfertas();

        // esta es una manera sencilla de ignorar los campos relacionados con creación y modificación de registros
        BeanUtils.copyProperties(oferta, nuevaOferta, CAMPOS_IGNORADOS);

        nuevaOferta.setIdCiaUsuarioAlta(userAlta);
        nuevaOferta.setFechaAlta(new Date());
        return repository.save(nuevaOferta);
    }

    /**
     * Modifica una oferta existente reemplazando por completo el registro
     * @param oferta la nueva oferta
     * @param id el id de la oferta modificada
     * @param userModi el id del usuario que modifica la oferta
     * @return la nueva oferta una vez modificada
     * @throws IntranetException en caso de que no exista la antigua oferta
     */
    @Override
    public PrOfertas update(PrOfertas oferta, Integer id, Integer userModi) throws IntranetException {
        PrOfertas oldOferta = repository.findById(id).orElseThrow(()-> new IntranetException(OFFER_NOT_FOUND));

        BeanUtils.copyProperties(oferta, oldOferta, CAMPOS_IGNORADOS);

        oldOferta.setIdCiaUsuarioModi(userModi);
        oldOferta.setFechaModi(new Date());

        return repository.save(oldOferta);
    }

    /**
     *
     * @param idProyecto
     * @return lista por id del proyecto
     */
    @Override
    public List<PrOfertas> findByProyecto(Integer idProyecto) {
        return repository.findByIdProyecto(idProyecto);
    }

    /**
     *
     * @param idResponsable
     * @return lista por el id del responsable
     */
    @Override
    public List<PrOfertas> findByResponsable(Integer idResponsable) {
        return repository.findByIdResponsableComercial(idResponsable);
    }

    /**
     * Modifica una oferta existente permitiendo modificar solo algunos campos
     * @param updates los cambios realizados sobre la oferta
     * @param id el id de la oferta existente
     * @param userModi el id del usuario que modifica la oferta
     * @return la nueva oferta una vez modificada
     * @throws IntranetException en caso de que no se encuentre la antigua oferta
     * @throws JsonMappingException en caso de que se intenten modificar campos inválidos
     */
    @Override
    public PrOfertas patch(Map<String, Object> updates, Integer id, Integer userModi) throws IntranetException, JsonMappingException {
        PrOfertas oldOferta = repository.findById(id).orElseThrow(()-> new IntranetException(OFFER_NOT_FOUND));

        // Aplicar cambios en los campos permitidos
        for (String campo : CAMPOS_IGNORADOS) {
            updates.remove(campo);
        }
        objectMapper.updateValue(oldOferta, updates);

        oldOferta.setIdCiaUsuarioModi(userModi);
        oldOferta.setFechaModi(new Date());

        return repository.save(oldOferta);
    }

    @Override
    public List<PrOfertas> updateByIdAndFecha(@Param("idModi") Integer idModi, @Param("id") Integer id, @Param("fecha") Date fecha, @Param("ejecucion") PrOfertas ejecucion) throws IntranetException {
        Date fechaModi = new Date();
        Integer filas = this.repository.updateByIdAndFecha(idModi,id,fecha, fechaModi, ejecucion);
        if(filas == 0) throw new IntranetException("No se han encontrado ofertas");
        return this.repository.findByFechaModiAndIdCiaUsuarioModi(fechaModi, idModi);
    }
}

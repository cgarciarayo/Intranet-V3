package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CompaniaDTO;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.CompaniaRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.companias.CompaniasUtil;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.codehaus.plexus.util.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

@Service
@Log4j2
public class CompaniaServiceImpl implements CompaniaService {

    private final CompaniaRepository companiaRepository;

    public CompaniaServiceImpl(CompaniaRepository companiaRepository) {
        this.companiaRepository = companiaRepository;
    }



    /**
     * Método que devuelve una lista de los cientes con paginación y
     * filtra la lista según la palabra introducida en el filtro de busqueda
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la
     *                       cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre,
     *                       CIF, o Sector. Input de busqueda.
     * @return Devuelve la lista de clientes con paginación dependiendo del filtro
     * de busqueda
     * @throws IntranetException IntranetException
     */
    @Override
    public Page<CoCompania> getCompaniaPageable(Pageable pageable, String userTextFilter) throws IntranetException {

        try {
            return companiaRepository.findCoCompaniaPageable(pageable, userTextFilter);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Método que devuelve una lista de compañías con paginación y filtra la lista según el texto introducido en el
     * filtro de busqueda.
     *
     * @param pageable Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Nombre o CIF. Input de busqueda.
     *
     * @return Devuelve la lista de clientes con paginación dependiendo del filtro de búsqueda
     *
     * @throws IntranetException IntranetException
     */
    @Override
    public  Page<CoCompania> getCompaniaPageableActive(Pageable pageable, String userTextFilter) throws IntranetException {
        try {
            return companiaRepository.findCoCompaniaPageableActive(pageable, userTextFilter);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve una lista de los cientes con paginación y
     * filtra la lista según la palabra introducida en el filtro de busqueda
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la
     *                       cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre,
     *                       CIF, Nombre pais. Input de busqueda.
     * @return Devuelve la lista de clientes con paginación dependiendo del filtro
     * de busqueda
     */
    @Override
    public Page<CompaniaDTO> getCompaniaDTOPageable(Pageable pageable, String userTextFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Page<CoCompania> companias = companiaRepository.findAllCoCompaniaPageable(pageable,
                    userTextFilter);
            return new PageImpl<>(companias.getContent().stream().map(
                            CompaniasUtil::generarCompaniaDatosNecesarios)
                    .collect(Collectors.toList()),
                    pageable, companias.getTotalElements());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public CoCompania createCompania(CoCompania compania) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String nombreCompania = compania.getNombre();

        // Realiza la operación de guardado
        try {
            //Se validan los campos de la compañía
            validateCompania(compania);
            compania = companiaRepository.save(compania);
            log.info(LOG_INFO + LogConstants.LOG_INFO_CREATE_COMPANY,
                    userLoggedIn,
                    RequestMethod.POST,
                    userLoggedIn,
                    nombreCompania);

            return compania;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public CompaniaDTO getDefaultCompaniaDTO() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        CompaniaDTO companiaDTO = new CompaniaDTO();
        try {
            Optional<CoCompania> companiaDef = companiaRepository.findById(Constants.COMPANIA_DEF);
            if (companiaDef.isPresent()) {
                CoCompania c = companiaDef.get();
                companiaDTO = new CompaniaDTO(c.getIdCompania(), c.getNombre());

            }
            return companiaDTO;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public CoCompania updateCompania(CoCompania compania) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            // Valida los campos de la compañia
            validateCompaniaUpdate(compania);
            compania.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            // Actualiza los campos de la compañia
            companiaRepository.updateCompania(compania.getIdCompania(), compania.getNombre(), compania.getCif(),
                    compania.getDireccion(), compania.getLocalidad(), compania.getCodigoPostal(),
                    compania.getProvincia(),
                    compania.getPais(), compania.getTelefono1(), compania.getFax(), compania.getTelefono2(),
                    compania.getWeb(), compania.getSector(), new Date(System.currentTimeMillis()),
                    compania.getIdCiaUsuarioAlta(),
                    compania.getIdCiaUsuarioModi());
            log.info(LOG_INFO + LogConstants.LOG_INFO_UPDATE_COMPANY,
                    userLoggedIn,
                    RequestMethod.PUT,userLoggedIn
                    );

            return compania;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public CoCompania bajaCompania(Integer idCompania, String userLoggedIn)
            throws IntranetException {

        try {
            CoCompania compania = companiaRepository.findById(idCompania).get();
            if (compania == null) {
                log.error(LogConstants.LOG_COCOMPANIA_TRY_BAJA_ID, userLoggedIn, idCompania, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND);
            }
            log.debug(LogConstants.LOG_COCOMPANIA_BAJA_ID, userLoggedIn, idCompania);
            compania.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            compania.setFechaBaja(new Date(System.currentTimeMillis()));
            compania = companiaRepository.save(compania);
            log.debug(LogConstants.LOG_COCOMPANIA_BAJA, userLoggedIn, idCompania, compania.getIdCiaUsuarioBaja(), compania.getFechaBaja());
            return compania;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public CoCompania activarCompania(CoCompania compania, String userLoggedIn) throws IntranetException {
        CoCompania oldCompania = companiaRepository.findById(compania.getIdCompania()).get();

        log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, compania);
        validateNombre(compania.getNombre(), userLoggedIn);
        log.debug(LOG_UPDATE_ID_COMPANIAS, userLoggedIn, compania.getIdCompania());
        oldCompania.setFechaBaja(null);
        oldCompania.setIdCiaUsuarioBaja(null);
        oldCompania.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
        oldCompania.setFechaAlta(new Date(System.currentTimeMillis()));
        oldCompania = companiaRepository.save(oldCompania);

        log.debug(LOG_COCOMPANIAS_ALTA, userLoggedIn, compania, compania.getIdCiaUsuarioAlta(), compania.getFechaAlta());
        return oldCompania;
    }

    private void validateNombre(String nombre, String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_NOMBRE_VALID, userLoggedIn, nombre);
        if (nombre == null) {
            log.error(LogConstants.LOG_NOMBRE_NOT_ESPECIFICADO, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if (nombre.length() > 60) {
            log.error(LogConstants.LOG_NOMBRE_MORE_EXT, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    private void validateCompania(CoCompania compania) throws IntranetException {
        String nombre = compania.getNombre();
        boolean existeCif;
        boolean existeNombre;

        // Validación nombre
        if (StringUtils.isBlank(nombre)) {
            log.error(LogConstants.LOG_NOMBRE_COMPANIA_NOTNULL,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        } else { // Check nombre not exist already
            existeCif = companiaRepository.existsByCifAndFechaBajaNull(compania.getCif());
            existeNombre = companiaRepository.existsByNombreAndFechaBajaNull(nombre);

            if(existeNombre && existeCif){
                throw new IntranetException(ErroresEnum.COMPANY_ALREADY_EXISTS);
            } else if (existeCif) {
                throw new IntranetException(ErroresEnum.COMPANY_CIF_ALREADY_EXISTS);
            } else if (existeNombre) {
                throw new IntranetException(ErroresEnum.COMPANY_NAME_ALREADY_EXISTS);
            }
        }
    }

    /**
     * Método para comprobar nombre y cif de la compañia que se va a editar.
     * @param compania
     * @throws IntranetException
     */
    private void validateCompaniaUpdate(CoCompania compania) throws IntranetException {
        String nombre = compania.getNombre();
        String cif = compania.getCif();
        int idCompania = compania.getIdCompania(); // Asumiendo que la entidad CoCompania tiene un ID


        if (StringUtils.isBlank(nombre)) {
            log.error(LogConstants.LOG_NOMBRE_COMPANIA_NOTNULL, SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }

        // Obtener compañías por nombre y CIF
        List<CoCompania> companiasPorNombre = companiaRepository.getcompaniaNombre(nombre);
        List<CoCompania> companiasPorCif = companiaRepository.getcompaniaCif(cif);


        // Verificar si existe una compañía diferente con el mismo nombre o CIF
        boolean nombreExiste = companiasPorNombre.stream().anyMatch(c -> !c.getIdCompania().equals(idCompania) && c.getNombre().equals(nombre));
        boolean cifExiste = companiasPorCif.stream().anyMatch(c -> !c.getIdCompania().equals(idCompania) && c.getCif().equals(cif));

        // Lanzar excepción si existe conflicto con el nombre o el CIF
        if (nombreExiste || cifExiste) {
            throw new IntranetException(ErroresEnum.COMPANY_ALREADY_EXISTS);
        }

    }

    @Override
    public Page<CoCompania> getAllCompanias(Pageable pageable, String userTextFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            //return companiaRepository.findAllCoCompaniaPageable(pageable, userTextFilter);
            return companiaRepository.findAllCoCompaniaPageableActiveAndNoActive(pageable);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que solo busca en BBDD las compañías activas.
     * @param pageable
     * @return
     * @throws IntranetException
     */
    @Override
    public Page<CoCompania> getAllCompaniasActive(Pageable pageable) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            return companiaRepository.findAllCoCompaniaPageableActive(pageable);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
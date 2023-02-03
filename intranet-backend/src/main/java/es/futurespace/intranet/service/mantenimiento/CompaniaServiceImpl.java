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
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.codehaus.plexus.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

@Service
public class CompaniaServiceImpl implements CompaniaService {

    private static final Logger log = FsLogManager.getLogger(CompaniaServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private final CompaniaRepository companiaRepository;

    @Autowired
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
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Page<CoCompania> companias = companiaRepository.findCoCompaniaPageable(pageable.previousOrFirst(),
                    userTextFilter);
            return new PageImpl<>(companias.getContent().stream().map(
                            co -> CompaniasUtil.generarCompania(co))
                    .collect(Collectors.toList()),
                    pageable, companias.getTotalElements());



        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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
            Page<CoCompania> companias = companiaRepository.findCoCompaniaPageable(pageable.previousOrFirst(),
                    userTextFilter);
            return new PageImpl<>(companias.getContent().stream().map(
                            co -> CompaniasUtil.generarCompaniaDatosNecesarios(co))
                    .collect(Collectors.toList()),
                    pageable, companias.getTotalElements());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CoCompania createCompania(CoCompania compania) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String nombreCompania = compania.getNombre();

        // Realiza la operación de guardado
        try {
            // Valida los campos de compañia
            validateCompania(compania);
            compania = companiaRepository.save(compania);
            log.info(LOG_INFO + LogConstants.LOG_INFO_CREATE_COMPANY,
                    userLoggedIn,
                    RequestMethod.POST,
                    nombreCompania);

            return compania;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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
                companiaDTO = new CompaniaDTO(c.getIdCompania(), c.getNombre(), c.getCif(), c.getPais().getNombre());

            }
            return companiaDTO;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CoCompania updateCompania(CoCompania compania) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            // Valida los campos de la compañia
            validateCompania(compania);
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
                    RequestMethod.POST);

            return companiaRepository.getOne(compania.getIdCompania());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CoCompania bajaCompania(Integer idCompania, String userLoggedIn)
            throws IntranetException {

        try{
            CoCompania compania = companiaRepository.findById(idCompania).get();
            if(compania==null){
                log.error(LogConstants.LOG_COCOMPANIA_TRY_BAJA_ID,userLoggedIn,idCompania,IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND);
            }
            log.debug(LogConstants.LOG_COCOMPANIA_BAJA_ID,userLoggedIn,idCompania);
            compania.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            compania.setFechaBaja(new Date(System.currentTimeMillis()));
            companiaRepository.save(compania);
            log.debug(LogConstants.LOG_COCOMPANIA_BAJA,userLoggedIn,idCompania,compania.getIdCiaUsuarioBaja(),compania.getFechaBaja());
            return compania;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE,userLoggedIn,e.getClass().getSimpleName(),e.getMessage());
            errorLog.error(ERROR_LOG,userLoggedIn,Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CoCompania activarCompania(CoCompania compania, String userLoggedIn) throws Exception {
        try{
            CoCompania oldCompania = companiaRepository.findById(compania.getIdCompania()).get();
            if(compania!=null){
                log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, compania);
                validateNombre(compania.getNombre(),userLoggedIn);
                log.debug(LOG_UPDATE_ID_COMPANIAS,userLoggedIn,compania.getIdCompania());
                oldCompania.setFechaBaja(null);
                oldCompania.setIdCiaUsuarioBaja(null);
                oldCompania.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldCompania.setFechaAlta(new Date(System.currentTimeMillis()));
                companiaRepository.save(oldCompania);

                log.debug(LOG_COCOMPANIAS_ALTA,userLoggedIn,compania,compania.getIdCiaUsuarioAlta(),compania.getFechaAlta());

                return oldCompania;
            } else {
                log.error(LOG_COCOMPANIAS_NOT_EXIST,userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum. COMPANY_NOT_FOUND);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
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
        CoCompania companiaAux;

        // Validación nombre
        if (StringUtils.isBlank(nombre)) {
            log.error(LogConstants.LOG_NOMBRE_COMPANIA_NOTNULL,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        } else { // Check nombre not exist already
            companiaAux = companiaRepository.findByNombreLike(nombre);
            if (companiaAux != null && !compania.getIdCompania().equals(companiaAux.getIdCompania())) {
                log.error(LogConstants.LOG_COMPANIA_EXIST,
                        SecurityUtils.getCurrentUserLogin(),
                        companiaAux.getNombre(),
                        companiaAux.getIdCompania(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMPANY_ALREADY_EXISTS);
            }

        }
    }

    @Override
    public Page<CoCompania> getAllCompanias(Pageable pageable,String userTextFilter) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Page<CoCompania> allCompania = companiaRepository.findAll(pageable.previousOrFirst());
            return allCompania;
            /*new PageImpl<>(allCompania.getContent().stream().map(
                            co -> CompaniasUtil.generarCompania(co))
                    .collect(Collectors.toList()),
                    pageable, allCompania.getTotalElements());

             */
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE,userLoggedIn,e.getClass().getSimpleName(),e.getMessage());
            errorLog.error(ERROR_LOG,userLoggedIn,Utilities.printStackTrace(e));
            throw e;
        }
    }



    }






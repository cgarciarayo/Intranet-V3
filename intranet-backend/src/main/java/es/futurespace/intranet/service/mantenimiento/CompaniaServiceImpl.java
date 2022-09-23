package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.proyectos.CompaniaDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.CompaniaRepository;
import es.futurespace.intranet.repository.mantenimiento.SectoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Optional;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.Constants.*;

@Service
public class CompaniaServiceImpl implements CompaniaService{

    private static final Logger log = FsLogManager.getLogger(ClientesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final Integer COMPANIA_DEF = 1;

    private final CompaniaRepository companiaRepository;
    private final SectoresRepository sectoresRepository;

    @Autowired
    public CompaniaServiceImpl(CompaniaRepository companiaRepository, SectoresRepository sectoresRepository) {
        this.companiaRepository = companiaRepository;
        this.sectoresRepository = sectoresRepository;
    }

    /**
     * Método que devuelve una lista de los cientes con paginación y
     * filtra la lista según la palabra introducida en el filtro de busqueda
     * @param pageable Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF, o Sector. Input de busqueda.
     * @return Devuelve la lista de clientes con paginación dependiendo del filtro de busqueda
     * @throws IntranetException IntranetException
     */
    @Override
    public Page<CoCompania> getCompaniaPageable(Pageable pageable, String userTextFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Page<CoCompania> companias = companiaRepository.findCoCompaniaPageable(pageable.previousOrFirst(),userTextFilter);
            return new PageImpl<>(companias.getContent().stream().map(
                    co -> new CoCompania(co.getIdCompania(), co.getNombre(), co.getCif(), co.getDireccion(),
                            co.getLocalidad(), co.getCodigoPostal(), co.getProvincia(), co.getPais(), co.getTelefono1(),
                            co.getTelefono2(), co.getFax(), co.getWeb(),  co.getSector())).collect(Collectors.toList()),
                            pageable, companias.getTotalElements());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
    /**
     * Método que devuelve una lista de los cientes con paginación y
     * filtra la lista según la palabra introducida en el filtro de busqueda
     * @param pageable Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF, Nombre pais. Input de busqueda.
     * @return Devuelve la lista de clientes con paginación dependiendo del filtro de busqueda
     */
    @Override
    public Page<CompaniaDTO> getCompaniaDTOPageable(Pageable pageable, String userTextFilter) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Page<CoCompania> companias = companiaRepository.findCoCompaniaPageable(pageable.previousOrFirst(),userTextFilter);
            return new PageImpl<>(companias.getContent().stream().map(
                    co -> new CompaniaDTO(co.getIdCompania(), co.getNombre(), co.getCif(), co.getPais().getNombre(), co.getSector().getNombre()))
                    .collect(Collectors.toList()),
                    pageable, companias.getTotalElements());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CoCompania createCompania(CoCompania compania) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        //String idCompania = compania.getIdCompania().toString();
        String nombreCompania = compania.getNombre();

        // Realiza la operación de guardado
        try {
            // Valida los campos de compañia
            validateCompania(compania);
            companiaRepository.save(compania);
            log.info(LOG_INFO + " - created compania with nombreCompania:{}",
                    userLoggedIn,
                    RequestMethod.POST,
                    nombreCompania);
            CoCompania co = companiaRepository.findByNombreLike(compania.getNombre());
            return co;

        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
    @Override
    public CompaniaDTO getDefaultCompaniaDTO(){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        CompaniaDTO companiaDTO = new CompaniaDTO();
        try {
            Optional<CoCompania> companiaDef = companiaRepository.findById(COMPANIA_DEF);
            if(companiaDef.isPresent()){
                CoCompania c = companiaDef.get();
                companiaDTO = new CompaniaDTO(c.getIdCompania(), c.getNombre(), c.getCif(), c.getSector().getNombre(), c.getPais().getNombre());

            }
            return companiaDTO;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public Page<CompaniaDTO> getCompaniaDTOsPageable(Pageable pageable, String userTextFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Page<CoCompania> companias = companiaRepository.findCoCompaniaPageable(pageable.previousOrFirst(),userTextFilter);
            return new PageImpl<>(companias.getContent().stream().map(
                    co -> new CompaniaDTO(co.getIdCompania(), co.getNombre(), co.getCif(), co.getPais().getNombre(), co.getSector().getNombre()))
                    .collect(Collectors.toList()),
                    pageable, companias.getTotalElements());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
            // Actualiza los campos del cliente
            Integer codProvincia = compania.getProvincia().getIdProvincia();
            Integer codPais = compania.getPais().getIdPais();
            companiaRepository.updateCompania(compania.getIdCompania(), compania.getNombre(), compania.getCif(),
                    compania.getDireccion(), compania.getLocalidad(), compania.getCodigoPostal(), compania.getProvincia().getIdProvincia(),
                    compania.getPais().getIdPais(), compania.getTelefono1(), compania.getFax(), compania.getTelefono2(),
                    compania.getWeb(), compania.getSector().getIdSector(), compania.getIdCiaUsuarioAlta(),
                    compania.getIdCiaUsuarioModi());
            /*cliente.getIdCliente(), cliente.getNombre(), cliente.getCif(),
                    cliente.getDireccion(), cliente.getLocalidad(), cliente.getCodigoPostal(),
                    cliente.getProvincia(), cliente.getPais(),
                    cliente.getTelefono1(), cliente.getTelefono2(), cliente.getFax(),
                    cliente.getWeb(), cliente.getTipoCliente(), cliente.getSector(), cliente.getEmpleadoTAM(),
                    cliente.getExCliente(), cliente.getIdCiaUsuarioModi());*/

            log.info(LOG_INFO + " - updated company ",
                    userLoggedIn,
                    RequestMethod.POST);
            CoCompania cl = companiaRepository.getOne(compania.getIdCompania());
            return cl;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    private void validateCompania (CoCompania compania) throws IntranetException{
        String nombre = compania.getNombre();
        //Integer idCompania = compania.getIdCompania();
        CoCompania companiaAux;

        // Validación idCompania
        /*if(idCompania == null || idCompania<-1){
            log.error("[{}] El id de la compañia no es válido [id={}]. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    idCompania,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.COMPANY_ID_CLIENT);
        }*/

        // Validación nombre
        if (nombre.equals(null)) {
            log.error("[{}] El campo nombre de la compañia no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        else{   // Check nombre not exist already
            companiaAux = companiaRepository.findByNombreLike(nombre);
            if(companiaAux != null && !compania.getIdCompania().equals(companiaAux.getIdCompania())){
                log.error("[{}] Compañía con nombre {} ya existe. Id [{}] encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        companiaAux.getNombre(),
                        companiaAux.getIdCompania(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMPANY_ALREADY_EXISTS);
            }

        }

        /*//Validación CIF
        if (compania.getCif() != null) {
            companiaAux = companiaRepository.findByCif(compania.getCif());
            if(companiaAux != null && !compania.getIdCompania().equals(companiaAux.getIdCompania())){
                log.error("[{}] Compañía con nombre {} ya existe. Id [{}] encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        companiaAux.getNombre(),
                        companiaAux.getIdCompania(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMPANY_ALREADY_EXISTS);
            }
        }*/

        /* Update validations */
        /*if(idCompania > 0){
            // Check that client exist
            companiaAux = companiaRepository.findByIdCompania(idCompania);
            if(companiaAux == null){
                log.error("[{}] Compañia con nombre {} no existe existe. Id [{}] no encontrada. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        nombre,
                        idCompania,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMPANY_NOT_FOUND);
            }
        }*/
    }
}

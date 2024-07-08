package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoDesarrolloRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.PropertyUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TipoDesarrolloServiceImpl implements TipoDesarrolloService {

    private final AuthenticationFacade principal;

    private final TipoDesarrolloRepository tipoDesarrolloRepository;

    TipoDesarrolloServiceImpl(TipoDesarrolloRepository tipoDesarrolloRepository, AuthenticationFacade principal) {
        this.tipoDesarrolloRepository = tipoDesarrolloRepository;
        this.principal = principal;
    }

    /**
     * Devuelve una lista con todos los tipos de desarrollo
     *
     * @return List<CtTiposDesarrollo> Lista con todos los tipos de desarrollo
     */
    @Override
    public List<CtTiposDesarrollo> getAllTipoDesarrollo() {
        return tipoDesarrolloRepository.findAll();
    }

    /**
     * Devuelve una lista con todos los tipos de desarrollo activos
     *
     * @return List<CtTiposDesarrollo> Lista con los tipos de desarrollo con el campo fechaBaja!=null
     */
    @Override
    public List<CtTiposDesarrollo> getAllTipoDesarrolloFiltereActive() {
        return tipoDesarrolloRepository.findAllFilterActives();
    }

    /**
     * Devuelve el tipo de desarrollo con el idTipoDesarrollo asociado
     *
     * @param idTipoDesarrollo Id del tipo de desarrollo a buscar
     * @return CtTiposDesarrollo Objeto tipo de desarrollo encontrado con el idTipoDesarrollo asociado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND
     */
    @Override
    public CtTiposDesarrollo getTipoDesarrolloById(Integer idTipoDesarrollo) throws IntranetException {
        return tipoDesarrolloRepository.findById(idTipoDesarrollo)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));
    }

    /**
     * Devuelve el tipo de desarrollo con el nombre asociado
     *
     * @param nombre Nombre del tipo de desarrollo a buscar
     * @return CtTiposDesarrollo Objeto tipo de desarrollo encontrado con el nombre asociado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo getTipoDesarrolloByName(String nombre) throws IntranetException {
        return tipoDesarrolloRepository.findByNombre(nombre)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));
    }

    /**
     * Crea un tipo de desarrollo con el tipoDesarrollo de entrada
     *
     * @param tipoDesarrollo objeto tipo de desarrollo a crear
     * @return CtTiposDesarrollo objeto tipo de desarrollo creado
     * @throws IntranetException TIPO_DESARROLLO_ALREADY_EXIST, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo createTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        if (tipoDesarrolloRepository.existsByNombre(tipoDesarrollo.getNombre())) {
            throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_ALREADY_EXIST);
        }
        tipoDesarrollo.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        return tipoDesarrolloRepository.save(tipoDesarrollo);
    }

    @Override
    public CtTiposDesarrollo activarTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        CtTiposDesarrollo oldTipoDesarrollo = tipoDesarrolloRepository.findById(tipoDesarrollo.getIdTipoDesarrollo())
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));
        oldTipoDesarrollo.setIdCiaUsuarioBaja(null);
        oldTipoDesarrollo.setFechaBaja(null);
        oldTipoDesarrollo.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        return tipoDesarrolloRepository.save(oldTipoDesarrollo);
    }

    /**
     * Actualiza un tipo de desarrollo con el tipoDesarrollo de entrada
     *
     * @param tipoDesarrollo Objeto asociado a un tipo de desarrollo
     * @return CtTiposDesarrollo Objeto tipo de desarrollo actualizado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, ID_TIPO_DESARROLLO_NULL, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo updateTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        CtTiposDesarrollo oldTipoDesarrollo = tipoDesarrolloRepository.findById(tipoDesarrollo.getIdTipoDesarrollo())
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));

        /**********************************************************************************************
         * Modificación: se ha modificado que al editar y dar a guardar sin realizar ningún cambio,   *
         * no salte error.                                                                            *
         **********************************************************************************************/

        //1- EDITAR POR UN TIPO DE DESARROLLO QUE YA EXISTE EN LA TABLA:
        /* Aquí se ha implementado la iteración de una lista con todos los tipos de desarrollo existentes (dados de alta y de baja)
           debido a que existsByNombre es un método que compara de manera case insensitive, lo que no permite editar un registro y cambiar
           de mayúscula a minúscula o viceversa, se intentó utilizar una query nativa mediante el uso de BINARY, pero daba problemas*/
        List<CtTiposDesarrollo> allDevelopments = tipoDesarrolloRepository.findAll();
        boolean developmentExistsCaseSensitive = false;
        for (CtTiposDesarrollo development : allDevelopments){
            if (development.getNombre().equals(tipoDesarrollo.getNombre()))
                developmentExistsCaseSensitive = true;
        }
        if (tipoDesarrolloRepository.existsByNombre(tipoDesarrollo.getNombre())) {
            if(oldTipoDesarrollo.getNombre().equals(tipoDesarrollo.getNombre()) || developmentExistsCaseSensitive) {
                throw new IntranetException(new IntranetException(ErroresEnum.TIPO_DESARROLLO_ALREADY_EXIST));
            }
        }
        //2- EDITAR POR EL MISMO TIPO DE DESARROLLO QUE YA ESTABA --> GUARDAR SIN EDITAR NADA:
        else if (tipoDesarrolloRepository.existsByNombre(tipoDesarrollo.getNombre()) && oldTipoDesarrollo.getNombre().equals(tipoDesarrollo.getNombre())) {
            throw new IntranetException(new IntranetException(ErroresEnum.TIPO_DESARROLLO_ALREADY_EXIST));
        }
        PropertyUtils.copyNonNullProperties(tipoDesarrollo, oldTipoDesarrollo);
        oldTipoDesarrollo.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        return tipoDesarrolloRepository.save(oldTipoDesarrollo);
    }

    /**
     * Da de baja un tipo de desarrollo con el tipoDesarrollo de entrada
     *
     * @return CtTiposDesarrollo Objeto tipo de desarrollo con fecha de baja actualizada
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, ID_TIPO_DESARROLLO_NULL
     */
    @Override
    public CtTiposDesarrollo bajaTipoDesarrollo(Integer idTipoDesarrollo) throws IntranetException {
        CtTiposDesarrollo oldTipoDesarrollo = tipoDesarrolloRepository.findById(idTipoDesarrollo)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));
        oldTipoDesarrollo.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        oldTipoDesarrollo.setFechaBaja(new Date(System.currentTimeMillis()));
        return tipoDesarrolloRepository.save(oldTipoDesarrollo);
    }
}

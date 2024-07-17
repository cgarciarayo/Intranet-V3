package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoClienteRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class TipoClienteServiceImpl implements TipoClienteService {

    private final AuthenticationFacade principal;
    private final TipoClienteRepository tipoClienteRepository;

    public TipoClienteServiceImpl(TipoClienteRepository tipoClienteRepository, AuthenticationFacade principal) {
        this.tipoClienteRepository = tipoClienteRepository;
        this.principal = principal;
    }

    /**
     * Método que obtiene una lista con todos los tipos de cliente de la Base de Datos
     *
     * @return lista de tipos de cliente
     */
    @Override
    public List<CtTiposCliente> getAllTipoCliente() {
        return tipoClienteRepository.findAll();
    }


    /**
     * Método que obtiene un objeto con los datos del tipo de cliente
     *
     * @return objeto de CtTiposCliente del tipo de cliente con la id introducida
     * @throws IntranetException en el caso de que no se encuentre la id del tipo de cliente
     */
    @Override
    public CtTiposCliente getTipoClienteById(Integer idTipoCliente) throws IntranetException {
        return tipoClienteRepository.findById(idTipoCliente)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_CLIENTE_NOT_FOUND));
    }

    /**
     * Método que crea un nuevo tipo de cliente
     *
     * @param tipoCliente es un objeto de tipo cliente que está formado por todos los parámeros
     *                    necesarios para crear un nuevo tipoCliente.
     * @return objeto con el tipoCliente que se ha creado
     * @throws IntranetException si al falla crear el nuevo tipo de cliente
     */
    @Override
    public CtTiposCliente createTipoCliente(CtTiposCliente tipoCliente) throws IntranetException {
        if (tipoClienteRepository.existsByNombre(tipoCliente.getNombre())) {
            throw new IntranetException(ErroresEnum.TIPO_CLIENTE_ALREADY_EXIST);
        }

        tipoCliente.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        return tipoClienteRepository.save(tipoCliente);
    }

    /**
     * Método que modifica un tipo de cliente
     *
     * @param tipoCliente TipoCliente que se va a modificar
     * @return objeto con el tipoCliente que se ha modificado
     * @throws IntranetException en el caso de que falle la modificación
     */
    @Override
    public CtTiposCliente updateTipoCliente(CtTiposCliente tipoCliente) throws IntranetException {
        CtTiposCliente existingTipoCliente = tipoClienteRepository.findById(tipoCliente.getIdTipoCliente())
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_CLIENTE_NOT_FOUND));

        if (!tipoCliente.getNombre().equals(existingTipoCliente.getNombre()) && tipoClienteRepository.existsByNombre(tipoCliente.getNombre())) {
            throw new IntranetException(ErroresEnum.TIPO_CLIENTE_ALREADY_EXIST);
        }

        existingTipoCliente.setNombre(tipoCliente.getNombre());
        existingTipoCliente.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        existingTipoCliente.setFechaModi(new Date());
        return tipoClienteRepository.save(existingTipoCliente);
    }


    /*public CtTiposCliente updateTipoCliente(CtTiposCliente tipoCliente) throws IntranetException {
        CtTiposCliente oldTipoCliente = tipoClienteRepository.findById(tipoCliente.getIdTipoCliente())
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_CLIENTE_NOT_FOUND));
        // comprobar que el nombre sea distinto que el anterior
        if (Objects.equals(tipoCliente.getNombre(), oldTipoCliente.getNombre()) && tipoClienteRepository.existsByNombre(tipoCliente.getNombre())) {
            throw new IntranetException(ErroresEnum.TIPO_CLIENTE_ALREADY_EXIST);
        }
        // insertamos el usuario que la está realizando la modificación
        oldTipoCliente.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        oldTipoCliente.setNombre(tipoCliente.getNombre());
        oldTipoCliente.setFechaModi(new Date(System.currentTimeMillis()));
        // actualizamos el objeto en base de datos
        return tipoClienteRepository.save(oldTipoCliente);
    }*/


    @Override
    public CtTiposCliente activarTipoCliente(CtTiposCliente tipoCliente) throws IntranetException {
        CtTiposCliente oldTipoCliente = tipoClienteRepository.findById(tipoCliente.getIdTipoCliente())
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_CLIENTE_NOT_FOUND));
        // aseguramos que se elimina la fecha de baja y el usuario que lo dio de baja
        oldTipoCliente.setFechaBaja(null);
        oldTipoCliente.setIdCiaUsuarioBaja(null);
        // insertamos el usuario que la está realizando la modificación
        oldTipoCliente.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        // actualizamos el objeto en base de datos
        return tipoClienteRepository.save(oldTipoCliente);
    }

    /**
     * Método que busca un tipo de cliente por el nombre
     *
     * @param nombre String con el nombre que queremos buscar
     * @return objeto del tipo de cliente obtenido
     * @throws IntranetException si no encuetra un tipo de cliente que coincida con el nombre introducido
     */
    @Override
    public CtTiposCliente getTipoClienteByName(String nombre) throws IntranetException {
        return tipoClienteRepository.findByNombre(nombre)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_CLIENTE_NOT_FOUND));
    }

    /**
     * Método que da de baja un tipo de cliente y guarda la fecha en la base de datos
     *
     * @param idTipoCliente Integer con el identificador único del tipocliente para buscarlo en la lista
     *                      de la base de datos del tipo de cliente
     * @return objeto con el tipoCLiente que se ha dado de baja
     * @throws IntranetException si falla al dar de baja el tipo de cliente
     */
    @Override
    public CtTiposCliente bajaTipoCliente(Integer idTipoCliente) throws IntranetException {
        CtTiposCliente tipoCliente = tipoClienteRepository.findById(idTipoCliente)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_CLIENTE_NOT_FOUND));
        // actualizamos el usuario que lo ha dado de baja
        tipoCliente.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        tipoCliente.setFechaBaja(new Date(System.currentTimeMillis()));
        // actualizamos el objeto en base de datos
        return tipoClienteRepository.save(tipoCliente);

    }

    /**
     * Método que devuelve los tipos de cliente que no estén dados de baja
     *
     * @return lista de tipos de cliente activos
     */
    @Override
    public List<CtTiposCliente> getTiposClienteActivos() {
        return tipoClienteRepository.findAllActive();
    }
}

package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoClienteRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.dao.DataIntegrityViolationException;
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
     * Crea un nuevo tipo de cliente.
     *
     * Este método asigna el usuario que está creando el nuevo tipo de cliente y luego lo guarda en la base de datos.
     * Si ya existe un tipo de cliente con el mismo nombre, se lanzará una excepción de integridad.
     *
     * @param tipoCliente Objeto que contiene los datos del nuevo tipo de cliente a crear.
     * @return El objeto CtTiposCliente recién creado con los detalles guardados en la base de datos.
     * @throws IntranetException Si ya existe un tipo de cliente con el mismo nombre o si ocurre un error en la operación.
     */
    @Override
    public CtTiposCliente createTipoCliente(CtTiposCliente tipoCliente) throws IntranetException {
        try {
            tipoCliente.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
            return tipoClienteRepository.save(tipoCliente);
        } catch (DataIntegrityViolationException e) {
            throw new IntranetException(ErroresEnum.TIPO_CLIENTE_ALREADY_EXIST);
        }
    }

    /**
     * Actualiza un tipo de cliente existente.
     *
     * Este método busca el tipo de cliente por su ID, actualiza su nombre y guarda los cambios.
     * Si el nombre ya está en uso por otro registro, se lanzará una excepción de integridad.
     *
     * @param tipoCliente Objeto con los datos actualizados del tipo de cliente.
     * @return El objeto CtTiposCliente modificado y actualizado en la base de datos.
     * @throws IntranetException Si no se encuentra el tipo de cliente o si el nombre ya está en uso por otro tipo de cliente.
     */
    @Override
    public CtTiposCliente updateTipoCliente(CtTiposCliente tipoCliente) throws IntranetException {
        try {
            CtTiposCliente existingTipoCliente = tipoClienteRepository.findById(tipoCliente.getIdTipoCliente())
                    .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_CLIENTE_NOT_FOUND));

            existingTipoCliente.setNombre(tipoCliente.getNombre());
            existingTipoCliente.setIdCiaUsuarioModi(principal.getLoggedIdCia());
            existingTipoCliente.setFechaModi(new Date());
            return tipoClienteRepository.save(existingTipoCliente);
        } catch (DataIntegrityViolationException e) {
            throw new IntranetException(ErroresEnum.TIPO_CLIENTE_ALREADY_EXIST);
        }
    }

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

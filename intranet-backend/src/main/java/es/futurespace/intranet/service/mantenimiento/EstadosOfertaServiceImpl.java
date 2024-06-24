package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EstadoOfertaRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class EstadosOfertaServiceImpl implements EstadosOfertaService {

    private final AuthenticationFacade principal;
    private final EstadoOfertaRepository estadoOfertaRepository;

    public EstadosOfertaServiceImpl(EstadoOfertaRepository estadoOfertaRepository, AuthenticationFacade principal) {
        this.estadoOfertaRepository = estadoOfertaRepository;
        this.principal = principal;
    }

    /**
     * Devuelve una lista con todos los estados de oferta
     *
     * @return List<CtEstadosOferta> Lista con los estados de oferta
     */
    @Override
    public List<CtEstadosOferta> getAllEstadosOferta() {
        return estadoOfertaRepository.findAll();
    }

    /**
     * Devuelve una lista con todos los estados de oferta activos
     *
     * @return List<CtEstadosOferta> Lista con los estados de oferta con el campo fechaBaja!=null
     */
    @Override
    public List<CtEstadosOferta> getAllEstadosOfertaActivas() {
        return estadoOfertaRepository.findAllActive();
    }

    @Override
    public CtEstadosOferta getEstadoOfertaById(Integer idEstadoOferta) throws IntranetException {
        return estadoOfertaRepository.findById(idEstadoOferta)
                .orElseThrow(() -> new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND));
    }

    /**
     * Devuelve el estado de oferta con el nombre de entrada asociado
     *
     * @param nombre Nombre asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta devuelto
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, NAME_NULL
     */
    @Override
    public CtEstadosOferta getEstadoOfertaByName(String nombre) throws IntranetException {
        return estadoOfertaRepository.findCtEstadosOfertaByNombre(nombre)
                .orElseThrow(() -> new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND));
    }

    /**
     * Crea un estado de oferta con el estadoOferta de entrada
     *
     * @param estadoOferta Objeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta creado
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, ESTADO_OFERTA_ALREADY_EXIST, ID_ESTADO_OFERTA_NULL, NAME_NULL,
     */
    @Override
    public CtEstadosOferta createEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        // comprobar si ya existe una oferta con el nombre dado
        if (estadoOfertaRepository.existsByNombre(estadoOferta.getNombre())) {
            throw new IntranetException(ErroresEnum.ESTADO_OFERTA_ALREADY_EXIST);
        }
        // guardamos el nuevo estado de oferta asignando como autor el usuario autenticado
        estadoOferta.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        return estadoOfertaRepository.save(estadoOferta);
    }

    /**
     * Actualiza un estado de oferta con el estadoOferta de entrada
     *
     * @param estadoOferta Objeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta actualizado
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, ESTADO_OFERTA_ALREADY_EXIST
     */
    @Override
    public CtEstadosOferta updateEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        CtEstadosOferta oldEstadosOferta = estadoOfertaRepository.findById(estadoOferta.getIdEstadoOferta())
                .orElseThrow(() -> new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND));

        /********************************************************************************
         * Modificacion: se ha cambiado que cuando el usuario pulse en guardar sin      *
         * haber editado el nombre, es decir, es el mismo que ya se mostraba, no        *
         * salte ningun error. El error solo se mostrará cuando en el mismo caso        *
         * de editar, se introduzca un nuevo nombre y este ya exista, entonces          *
         * al ser un cambio efectivo, ahí si que se debe mostrar un mensaje de error.   *
         * Se ha simplificado y combinado los dos métodos anteriores para añadir la     *
         * funcionalidad y además corregir un error respecto a la lectura de repetidos  *
         ********************************************************************************/

        //Nuevo método

        if (!oldEstadosOferta.getNombre().equalsIgnoreCase(estadoOferta.getNombre())) {
            // Verificar si el nuevo nombre ya existe
            if (estadoOfertaRepository.existsByNombre(estadoOferta.getNombre())) {
                throw new IntranetException(ErroresEnum.ESTADO_OFERTA_ALREADY_EXIST);
            }
        }

        oldEstadosOferta.setNombre(estadoOferta.getNombre());
        oldEstadosOferta.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        return estadoOfertaRepository.save(oldEstadosOferta);



        //Método anterior

        /*List<CtEstadosOferta> listaEstadosOferta = estadoOfertaRepository.findAll();

        if(oldEstadosOferta.getNombre().equalsIgnoreCase(estadoOferta.getNombre())) //Mismo nombre.
        {
            oldEstadosOferta.setNombre(estadoOferta.getNombre());
            oldEstadosOferta.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        }
        else //Dos casos a considerar.
        {
            for(int i=0; i < listaEstadosOferta.size(); i++)
            {
                //Si el nombre introducido ya existe, se mostrará el mensaje de error...
                if(listaEstadosOferta.get(i).getNombre().equalsIgnoreCase(estadoOferta.getNombre()))
                {
                    throw new IntranetException(ErroresEnum.ESTADO_OFERTA_ALREADY_EXIST);
                }
                else //...si no existe, entonces se guardará.
                {
                    oldEstadosOferta.setNombre(estadoOferta.getNombre());
                    oldEstadosOferta.setIdCiaUsuarioModi(principal.getLoggedIdCia());
                }
            }
        }
        //Se actualiza el objeto en BBDD.
        return estadoOfertaRepository.save(oldEstadosOferta);
        */


        //Método mas viejo

        //comprobar que el nuevo nombre no existiese anteriormente
        /*if (estadoOfertaRepository.existsByNombre(estadoOferta.getNombre())) {
            throw new IntranetException(ErroresEnum.ESTADO_OFERTA_ALREADY_EXIST);
        }
        oldEstadosOferta.setNombre(estadoOferta.getNombre());
        // insertamos el usuario que le está realizando la modificación
        oldEstadosOferta.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        // actualizamos el objeto en base de datos
        return estadoOfertaRepository.save(oldEstadosOferta);*/
    }

    /**
     * Da de alta un estado de oferta utilizando el usuario autenticado como autor.
     *
     * @param estadoOferta Objeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta actualizado
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND
     */
    @Override
    public CtEstadosOferta activarEstadosOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        CtEstadosOferta oldEstadosOferta = estadoOfertaRepository.findById(estadoOferta.getIdEstadoOferta())
                .orElseThrow(() -> new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND));
        // aseguramos que se elimina la fecha de baja y el usuario que lo dio de baja
        oldEstadosOferta.setFechaBaja(null);
        oldEstadosOferta.setIdCiaUsuarioBaja(null);
        // insertamos el usuario que la está realizando la modificación
        oldEstadosOferta.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        // actualizamos el objeto en base de datos
        return estadoOfertaRepository.save(oldEstadosOferta);
    }


    /**
     * Da de baja un estado de oferta con el estadoOferta de entrada
     *
     * @param idEstadoOferta Objeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta con fecha de baja actualizada
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, ID_ESTADO_OFERTA_NULL
     */
    @Override
    public CtEstadosOferta bajaEstadosOferta(Integer idEstadoOferta) throws IntranetException {
        CtEstadosOferta estadosOferta = estadoOfertaRepository.findById(idEstadoOferta)
                .orElseThrow(() -> new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND));
        // actualizamos el usuario que lo ha dado de baja
        estadosOferta.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        estadosOferta.setFechaBaja(new Date(System.currentTimeMillis()));
        // actualizamos el objeto en base de datos
        return estadoOfertaRepository.save(estadosOferta);
    }
}

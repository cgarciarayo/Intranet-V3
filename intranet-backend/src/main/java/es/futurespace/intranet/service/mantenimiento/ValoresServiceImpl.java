package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.PropertyUtils;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.Calendar;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

/**
 * Clase que implementa interfaz ValoresService para la gestion de operaciones relativas a Valores
 */
@Service
public class ValoresServiceImpl implements ValoresService {
    private final AuthenticationFacade principal;

    private final ValoresRepository valoresRepository;

    public ValoresServiceImpl(ValoresRepository valoresRepository, AuthenticationFacade principal) {
        this.valoresRepository = valoresRepository;
        this.principal = principal;
    }

    /**
     * Metodo que obtiene todos los valores existentes
     *
     * @return listado de objetos CtValores con los compromisos existentes
     */
    @Override
    public List<CtValores> getAllValores() {
        return valoresRepository.findAll();
    }

    /**
     * Metodo que crea un un valor
     *
     * @param valores objeto CtValores con la informacion del valor a dar de alta
     * @return objeto CtValores creado
     * @throws Exception si ya existe un valor con el mismo tipo dentro de los que tienen clave similar.
     */
    @Override
    public CtValores createValores(CtValores valores) throws IntranetException {

        List<CtValores> valoresPorClave = valoresRepository.findValoresByClave(valores.getClave());
        CtValores v = new CtValores(); //Mediante la consulta "findValoresByClave" se recogen los valores con la misma clave que "valores"...

        for(int i=0; i<valoresPorClave.size(); i++) //...se recorre la lista y se comprueba si no existe el "clave-tipo" de "valores" en la lista...
        {
            if(valoresPorClave.get(i).getTipo() == valores.getTipo())
            {
                v = null;
                throw new IntranetException(ErroresEnum.VALORES_ALREADY_EXSISTS);
            }
            else
            {
                valores.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
                v = valoresRepository.save(valores); //...si no existe, se guarda.
            }
        }
        return v;
    }

    /**
     * Metodo que actualiza un valor
     *
     * @param valores objeto CtValores con la información del valor a actualizar
     * @return objeto CtValores actualizado
     * @throws Exception si no se encuentra el valor a actualizar
     */
    @Override
    public CtValores updateValores(CtValores valores) throws IntranetException {
        CtValores valor = valoresRepository.findById(valores.getIdValor())
                .orElseThrow(() -> new IntranetException(ErroresEnum.VALORES_NOT_FOUND));

        // comprobar que la nueva clave no exista anteriormente
        if(!valores.getClave().equals(valor.getClave()) && valoresRepository.existsByClave(valores.getClave())){
            throw new IntranetException(ErroresEnum.VALORES_KEY_ALREADY_EXSISTS);
        }

        // copiamos las propiedades
        PropertyUtils.copyNonNullProperties(valores, valor);
        // actualizamos el usuario que ha realizado la modificación
        valor.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        // actualizamos el valor
        return valoresRepository.save(valor);
    }

    /**
     * Metodo que da de baja de manera logica un valor
     *
     * @return objeto CtValores dado de baja
     * @throws Exception si no se encuentra el compromiso
     */
    @Override
    public CtValores bajaValores(Integer idValor) throws IntranetException {
        CtValores oldValor = valoresRepository.findById(idValor)
                .orElseThrow(() -> new IntranetException(ErroresEnum.VALORES_NOT_FOUND));

        oldValor.setIdCiaUsuarioBaja(principal.getLoggedIdCia()); //Al dar de baja se registran el id del usuario y la fecha de baja.
        oldValor.setFechaBaja(new Date(System.currentTimeMillis()));
        oldValor.setFechaModi(new Date(System.currentTimeMillis()));

        return valoresRepository.save(oldValor);
    }

    /**
     * Metodo que obtiene solo los valores activos.
     * @return listado de objetos CtValores con los compromisos activos.
     */
    @Override
    public List<CtValores> getValoresFilteredActive() {

        List<CtValores> v = valoresRepository.findAllActive();
        return v;
    }

    /**
     * Metodo que obtiene un valor a partir de su id
     *
     * @param idValores id del valor a buscar
     * @return objeto CtValores con la informacion del valor encontrado
     * @throws IntranetException si no se encuentra el valor a partir del id
     */
    @Override
    public CtValores findValoresByIdValores(Integer idValores) throws IntranetException {
        return valoresRepository.findById(idValores)
                .orElseThrow(() -> new IntranetException(ErroresEnum.VALORES_NOT_FOUND));
    }

    /**
     * Metodo que obtiene un valor a partir de su clave y su tipo
     *
     * @param clave String del compromiso a buscar
     * @param tipo  Integer del compromiso a buscar
     * @return objeto CtValores con la informacion del valor encontrado
     * @throws IntranetException si no se encuentra el valor a partir del id
     */
    @Override
    public CtValores findValoresByClaveAndTipo(String clave, Integer tipo) throws IntranetException {
        return valoresRepository.findByClaveAndTipo(clave, tipo)
                .orElseThrow(() -> new IntranetException(ErroresEnum.VALORES_NOT_FOUND));
    }

    /**
     * Método para activar un valor.
     * @param ctValores
     * @param userLoggedIn
     * @return oldCtValores
     * @throws IntranetException
     */
    @Override
    public CtValores activarValor(CtValores ctValores, String userLoggedIn) throws IntranetException {
        CtValores oldCtValores = valoresRepository.findById(ctValores.getIdValor())
                .orElseThrow(() -> new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND));

        //Se elimina la fecha de baja junto al id del usuario que lo dio de baja, y además se registra la fecha de dicha modificación.
        oldCtValores.setFechaBaja(null);
        oldCtValores.setIdCiaUsuarioBaja(null);
        oldCtValores.setFechaModi(new Date(System.currentTimeMillis()));
        oldCtValores.setIdCiaUsuarioModi(principal.getLoggedIdCia());

        return valoresRepository.save(oldCtValores); //Se actualiza la BBDD.
    }

    /**
     * Metodo que se añade 3 dias de margen para los cambios automaticos de Estados de Proyecto
     */
    public Date sumar3Dias(Date fecha){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(fecha); // Configuramos la fecha que se recibe
        calendar.add(Calendar.DAY_OF_YEAR, 3);  // numero de días a añadir, o restar en caso de días<0
        return new Date(calendar.getTimeInMillis()); // Devuelve el objeto Date con los nuevos días añadidos

    }

}

package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.PropertyUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.Calendar;
import java.util.List;

/**
 * Clase que implementa interfaz ValoresService para la gestion de operaciones relativas a Valores
 */
@Service
public class ValoresServiceImpl implements ValoresService {
    private final AuthenticationFacade principal;

    private final ValoresRepository valoresRepository;

    @Autowired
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
     * Metodo que da de alta un valor
     *
     * @param valores objeto CtValores con la informacion del valor a dar de alta
     * @return objeto CtValores creado
     * @throws Exception si ya existe un valor con el mismo nombre al dar el alta el valor
     */
    @Override
    public CtValores createValores(CtValores valores) throws IntranetException {
        // comprobar si ya existe un valor con esta clave
        if (valoresRepository.existsByClave(valores.getClave())) {
            throw new IntranetException(ErroresEnum.VALORES_ALREADY_EXSISTS);
        }
        // guardamos el nuevo valor asignando como autor al usuario autenticado
        valores.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        return valoresRepository.save(valores);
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
        // TODO: No se han creado columnas fecha baja e idcia baja para CtValores
        return valoresRepository.save(oldValor);
    }

    /**
     * Metodo que obtiene todos los valores activos
     *
     * @return listado de objetos CtValores con los compromisos activos
     */
    @Override
    public List<CtValores> getValoresFilteredActive() {
        // TODO: Cuando exista la posibilidad de dar de baja, implementar esta casuística
        return valoresRepository.findAll();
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
 * Metodo que se añade 3 dias de margen para los cambios automaticos de Estados de Proyecto
 */

    public Date sumar3Dias(Date fecha){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(fecha); // Configuramos la fecha que se recibe
        calendar.add(Calendar.DAY_OF_YEAR, 3);  // numero de días a añadir, o restar en caso de días<0
        return new Date(calendar.getTimeInMillis()); // Devuelve el objeto Date con los nuevos días añadidos

    }

}

package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface TipoCalculoRentabilidadService {

    /**
     * Método que devuelve una lista con todos los tipos de cálculo de rentabilidad almacenados en la base de datos
     *
     * @return Todos los tipos de cálculo de rentabilidad incluyendo su id y descripción
     */
    List<CtTipoCalculoRentabilidad> getAllTipoCalculoRentabilidad() throws IntranetException;

    /**
     * Método que crea un tipo de cálculo de rentabilidad nuevo
     *
     * @param tipoCalculoRentabilidad tipo de cálculo de rentabilidad a insertar.
     * @return tipo de cálculo de rentabilidad insertado en base de datos
     * @throws IntranetException
     */
    CtTipoCalculoRentabilidad createTipoCalculoRentabilidad(CtTipoCalculoRentabilidad tipoCalculoRentabilidad) throws IntranetException;

    /**
     * Método para actualizar un tipo de cálculo de rentabilidad
     *
     * @param tipoCalculoRentabilidad tipo de cálculo de rentabilidad modificado para actualizar en Base de datos
     * @return el tipo de cálculo de rentabilidad modificado
     * @throws IntranetException
     */
    CtTipoCalculoRentabilidad updateTipoCalculoRentabilidad(CtTipoCalculoRentabilidad tipoCalculoRentabilidad) throws IntranetException;

    /**
     * Método que borra el tipo de cálculo de rentabilidad cuyo id se pasa por parámetro
     * @param idTipoCalculoRentabilidad El id del tipo de cálculo de rentabilidad a borrar
     * @return número de registros eliminado
     * @throws IntranetException
     */
    int deleteTipoCalculoRentabilidad(Integer idTipoCalculoRentabilidad) throws IntranetException;


    /**
     * Método que devuelve el tipo de cálculo de rentabilidad a partir de la descripción pasada por parámetro
     *
     * @param descripcion String con la descripción que se desea buscar buscar
     * @return Tipo de Cálculo de Rentabilidad cuya descripción coincide con la pasada por parámetro
     * @throws IntranetException
     */
    CtTipoCalculoRentabilidad getTipoCalculoRentabilidadByDescripcion(String descripcion) throws IntranetException;

    /**
     * Devuelve el tipo de cálculo de rentabilidad cuyo id se pasa por parámetro
     *
     * @param idTipoCalculoRentabilidad Integer con el id a buscar
     * @return Tipo de cálculo de Rentabilidad cuyo id coincide con el especificado por parámetro
     * @throws IntranetException
     */
    CtTipoCalculoRentabilidad getTipoCalculoRentabilidadById(Integer idTipoCalculoRentabilidad) throws IntranetException;

}

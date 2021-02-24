package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.exception.IntranetException;

import java.text.ParseException;
import java.util.List;

public interface EjecucionesService {

    /**
     * Metodo que vuelva los datos de las tablas de imputaciones en la tabla de ejecucion de rentabilidad
     * @param fechaInicioRango - fecha de inicio
     * @param fechaFinRango - fecha de fin
     * @param idsProyecto - lista con los ids de proyecto
     */
//    void integrarIAsRentabilidad(String fechaInicioRango, String fechaFinRango, List<Integer> idsProyecto) throws ParseException;


    /**
     * Metodo que integra las ias con la tabla ejecucion semana a semana y realiza los correspondientes calculos
     */
    //void integrarIAsRentabilidadSemanal();

    /**
     * Método para consultar el puesto de un empleado en una fecha determinada
     * @param idCiaEmpleado id cia del empleado por el que se consulta el cambio de categoría
     * @param fechaActividad fecha por la que se consulta
     * @return devuelve el puesto del empleado para la fecha consultada
     */
//    Long getCategoriaEnFechaIAS (Integer idCiaEmpleado, java.sql.Date fechaActividad);

}

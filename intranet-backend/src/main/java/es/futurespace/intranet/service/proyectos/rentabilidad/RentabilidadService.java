package es.futurespace.intranet.service.proyectos.rentabilidad;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.proyectos.RentabilidadDTO;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.entity.proyectos.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.Mail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;


public interface RentabilidadService {

    /**Método para guardar los datos de la tabla ejecucion RtEjecuciones del proyecto pasado por parámetro*/
    public void saveRtEjecuciones(List<RentabilidadDTO> ejecuciones, long idP) throws Exception;

    /**Eliminar los datos de la tabla ejecucion de rentabilidad borrados desde front*/
    public void deleteRtEjecuciones(List<RentabilidadDTO> ejecucionesFront, List<RentabilidadDTO> ejecucionesBDD,
                                    int idProyecto) throws IntranetException;

    /** Metodo que se utiliza para guardar o editar los estados de rentabilidad de un proyecto
     * @ Return devuelve una lista del tipo correo con los correos que tiene que mandar el servicio de envio de correos*/
    public List<Mail> saveEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad,
                                              boolean cambioEstado, String estado) throws Exception;

    /**
     * Método para consultar el puesto de un empleado en una fecha determinada
     * @param idCiaEmpleado id cia del empleado por el que se consulta el cambio de categoría
     * @param fechaActividad fecha por la que se consulta
     * @return devuelve el puesto del empleado para la fecha consultada
     */
    public Long getCategoriaEnFechaIAS (Integer idCiaEmpleado, java.sql.Date fechaActividad);

    /**
     * Este método actualiza el grado de avance y la distribución de ingresos mensual a 0 del mes pasado
     * en el caso de que no se haya informado tal valor
     * @param idProyecto id del proyecto a actualizar
     * @param esPrimerViernes true si es primer viernes de mes
     * @param mes mes a actualizar
     */
    public void updateGradoAvance(int idProyecto, boolean esPrimerViernes, java.sql.Date mes);


    /**
     * Método que calcula la Rentabilidad Actual-Final de un proyecto padre al pasarle por parámetro uno de sus hijos
     * @param proyectoDTO PanelProyectoDTO de un proyecto hijo
     * @return lista de Mail enviado al proeycto padre en el caso de que aún no se haya actualizado su Rentabilidad
     * Actual-Final
     */
    public List<Mail> rentabilidadActualFinalPadre(PanelProyectoDTO proyectoDTO);

    /**
     * Método para calcular (ingresos - gastos) del proyecto pasado por parámetro
     * @param idP el id del proyecto hijo
     * @return BigDecimal de (ingresos - gastos) del hijo pasado por parámetro
     */
    public BigDecimal ingresosMenosGastos(long idP);


    public List<RtEstadosRentabilidad>  getAllConRentabilidad(boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, java.util.Date fInicio, java.util.Date fFin, List<Long> idsProyectos,
                                                              List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos);

    /**
     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
     */
    public List<Proyecto>  getAllSinRentabilidad(boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, java.util.Date fInicio, java.util.Date fFin, List<Long> idsProyectos,
                                                 List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos);

    public Page<RtEstadosRentabilidad> getAllConRentabilidadPageable(Pageable pageable, boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, java.util.Date fInicio, java.util.Date fFin, List<Long> idsProyectos,
                                                                     List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos);

    /**
     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
     */
     Page<Proyecto>  getAllSinRentabilidadPageable(Pageable pageable, boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, java.util.Date fInicio, java.util.Date fFin, List<Long> idsProyectos,
                                                         List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos);

    /**
     *  Metodo que devuelve las fechas para la tabla de ejecucion cuando se amplia la fecha fin de proyecto
     * @param fInicio - fecha de inicio
     * @param fFin - fecha de fin
     * @return - Lista de dias
     */
     List<Object[]> periodoFechaFinAmpliada(String fInicio, String fFin);

    /**
     *  Metodo que devuelve las fechas para la tabla de ejecucion
     * @return - Lista de dias
     */
     List<Object[]> getPeriodo(Long idP);

    /**
     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo cuando se asigna un nuevo padre. Tambien devuelve si es padre o hijo
     * @param idProyecto - Id del proyecto
     * @param idProyectoPadre - Id del proyecto Padre
     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
     */
     List<Object> getDatosAsignarNuevoPadre(Long idProyecto, Long idProyectoPadre);

    /**
     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo. Tambien devuelve si es padre o hijo
     * @param idProyecto - Id del proyecto
     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
     */
     List<Object> getPadre(Long idProyecto);

    /**
     * Metodo para obtener los costes hora de los puestos de un proyecto utilizando la tabla historico y master
     * @param idP - id del proyecto
     * @return - Lista con los costes
     */
     List<BigDecimal> getCosteHora(Long idP);

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
     */
     List<RtEstadosRentabilidad> getAllrentabilidadEstados();
    /**
     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos activos
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
     */
     List<RtEstadosRentabilidad> getActivosrentabilidadEstados();

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de un proyecto por su id
     * @param idProyecto - ide del proyecto
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
     */
    public RtEstadosRentabilidad getProyectosRentabilidad(Integer idProyecto);
    /**
     * Metodo para obtener los datos de la ejecucion de rentabilidad de un proyecto por su id
     * @param idP - ide del proyecto
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
     */
    public List<RentabilidadDTO> getProyectoEjecucion(long idP);

    /**
     * Metodo que comprueba si el proyecto introducido por parametros tiene analistas
     * @param idP - ide del proyecto a comprobar
     * @return Boolean indicando si contiene empleados con puesto de analista
     */
    public Boolean projectWithAnalysts(Integer idP);


    /**
     * Metodo que vuelva los datos de las tablas de imputaciones en la tabla de ejecucion de rentabilidad
     * @param fechaInicioRango - fecha de inicio
     * @param fechaFinRango - fecha de fin
     * @param idsProyecto - lista con los ids de proyecto
     */
    public void integrarIAsRentabilidad(String fechaInicioRango, String fechaFinRango, List<Integer> idsProyecto) throws ParseException;


    /**
     * Metodo para calcular la rentabilidad de los proyectos padre en funcion del los hijos
     */
    public void getProyectosHijosToUpdateProyectoPadre();


    /**
     * Metodo que integra las ias con la tabla ejecucion semana a semana y realiza los correspondientes calculos
     */
    public void integrarIAsRentabilidadSemanal();

    /** Metodo que elimina los datos de rentabilidad de un proyecto*/
    void deleteRentabilidad(Integer idProyecto);

}
package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Esta clase es una interfaz para el servicio de Gestion de Proyectos GestionProyectosServiceImpl
 */
public interface GestionProyectosService {

    /**
     *  Este metodo del servicio obtiene de la base de datos la lista de proyectos para el Pandel de gestion de proyectos. Utiliza Paginacion y es capaz de ordenar por cualquiera de los campos de forma ascendente o descentente.
     *  las querys a base de datos estan hecho a traver de querybuilder de forma dinamica y en funcion de la vista del Front y/o Roles/Puesto del Usuario.
     * @param pageable - Parametro del tipo Pageable para la paginacion. Incluye numero de Pagina, Tamaño, Parametro por el que se ordena y sentido del orden (Ascendente/Descendente)
     * @param activos - Boleano que indica si son proyectos activos o no activos
     * @param userTextFilter - String que se utiliza para filtrar por Código, Nombre, Código Padre, Estado o Cliente. Input de busqueda.
     * @param rol - Vista / Role  que se utiliza en el Front (RT,RC,Director, PM o TAM)
     * @param unidadesEjecucionElegidas - Lista de ids de unidades de ejecucion introducidos desde el Front para filtrar.
     * @param idsCliente - Lista de ids declientes introducidos desde el Front para filtrar.
     * @return Lista de Proyectos (Page = Paginacion)
     */
    Page<PrProyectos> getProyectosPageableGestionProyectos(Pageable pageable, boolean activos, String userTextFilter, int rol,
                                                           List<Integer> unidadesEjecucionElegidas, List<Integer> idsCliente) throws IntranetException;

    /**
     * Metodo que valida una lista de unidades de ejecucion
     * @throws IntranetException - Lanza la excepcion si no son validos
     */
    void validExecutionUnits(List<Integer> unidadesEjecucionElegidas,String trid) throws IntranetException;

    /**
     * Metodo que valida una lista de ids de cliente
     * @throws IntranetException - Lanza la excepcion si no son validos
     */
    void validClients(List<Integer> idsCliente,String trid) throws IntranetException;

    /**
     * Metodo que crea una lista de GestionProyectoDTO pasandole una lista de Proyectos.
     *  Un {@link GestionProyectosDTO} contiene un {@link PrProyectos} y
     *  varios boleanos que indican si tiene
     * @param listaProyectos - Lista de proyectos de la que se crea el DTO
     * @return listaGestionProyectosDTO - Lista de {@link GestionProyectosDTO} ya formada
     */
    List<GestionProyectosDTO>createGestionProyectosDTO(List<PrProyectos> listaProyectos, String trid);

}

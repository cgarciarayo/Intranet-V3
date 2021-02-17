package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.GestionProyectosService;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

/**
 * Esta clase representa el controller del panel Gestion de Proyectos (End Point).
 */
@Controller
@RequestMapping("/api/gestionProyectos/")
public class GestionProyectosController {
    private static final Logger log = FsLogManager.getLogger(GestionProyectosController.class);

    @Autowired
    private GestionProyectosService gestionProyectosService;

    /**
     * API EndPoint para obtener la lista de proyectos completa y con Paginacion.
     *
     * @param pageable                  - Parametro del tipo Pageable para la paginacion. Incluye numero de Pagina, Tamaño, Parametro por el que se ordena y sentido del orden (Ascendente/Descendente)
     * @param activos                   - Boleano que indica si son proyectos activos o no activos
     * @param userTextFilter            - String que se utiliza para filtrar por Código, Nombre, Código Padre, Estado o Cliente. Input de busqueda.
     * @param rol                       - Vista / Role  que se utiliza en el Front (RT,RC,Director, PM o TAM)
     * @param unidadesEjecucionElegidas - Lista de ids de unidades de ejecucion introducidos desde el Front para filtrar.
     * @param idsCliente                - Lista de ids declientes introducidos
     */
    @RequestMapping(value = "/getProyectosPageable",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.DIRECTOR+ "," + AuthoritiesConstants.ADMINIQA+ "," + AuthoritiesConstants.JEFE_PROYECTO+ "')")
    public ResponseEntity<List<GestionProyectosDTO>> getProyectosPageableGestionProyectos(Pageable pageable,
                                                                                          @RequestParam("activos") boolean activos,
                                                                                          @RequestParam(value = "userTextFilter", required = false) String userTextFilter,
                                                                                          @RequestParam("rol") int rol,
                                                                                          @RequestParam(value = "unidadesEjecucionElegidas", required = false) List<Integer> unidadesEjecucionElegidas,
                                                                                          @RequestParam(value = "clientesElegidos", required = false) List<Integer> idsCliente) throws IntranetException {
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        String url = "/api/gestionProyectos/getProyectosPageable";
        HttpStatus httpStatus = HttpStatus.OK;
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getProyectosPageable", trid, RequestMethod.GET);

        try {

            if (unidadesEjecucionElegidas == null || unidadesEjecucionElegidas.isEmpty()) {
                unidadesEjecucionElegidas = new ArrayList<>();
            } else {
                // Validamos la lista de Unidades de Ejecucion elegidas
                gestionProyectosService.validExecutionUnits(unidadesEjecucionElegidas, trid);
            }
            if (idsCliente == null || idsCliente.isEmpty()) {
                idsCliente = new ArrayList<>();
            } else {
                // Validamos la lista de clientes elegidos
                gestionProyectosService.validClients(idsCliente, trid);
            }

            // Obtenemos la lista de Proyectos con Paginacion del servicio
            Page<PrProyectos> proyectos = null;
            proyectos = gestionProyectosService.getProyectosPageableGestionProyectos(pageable, activos, userTextFilter, rol, unidadesEjecucionElegidas, idsCliente);

            //TODO COMENTADO TEMPORALMENTE PARA EVITAR EL ERROR CUANDO NO DEVUELVE PROYECTOS.
//            if (proyectos.getContent().isEmpty()) {
//                throw new IntranetException(ErroresEnum.NOT_PROJECTS_FOUNDS);
//            }

            // Creamos el GestionProyectosDTO
            List<GestionProyectosDTO> listaGestionProyectosDTO = gestionProyectosService.createGestionProyectosDTO(proyectos.getContent(), trid);
            HttpHeaders headers = null;
            headers = PaginationUtil.generatePaginationHttpHeaders(proyectos, url);         // Generamos las cabeceras necesarias para la paginacion
            log.info("[{}] Response {}", trid, httpStatus);
            return new ResponseEntity<>(listaGestionProyectosDTO, headers, HttpStatus.OK);  // Devolvemos la lista de proyectos (El tamaño maximo de la pagina)

        } catch (IntranetException e){
            throw new IntranetException(ErroresEnum.NOT_PROJECTS_FOUNDS);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", trid, httpStatus);
        }
    }


}

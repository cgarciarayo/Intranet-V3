package es.futurespace.intranet.controller.rentabilidad;


import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEjecucionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.UnidadesEjecucionService;
import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.enums.RentabilidadEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.inject.Inject;
import javax.servlet.http.HttpServletResponse;
import java.net.URISyntaxException;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/consultasRentabilidad")
public class ConsultaRentabilidadResource {
//
//    @Inject
//    private UnidadesEjecucionService unidadesEjecucionService;
//
//    @Autowired
//    private RentabilidadService rentabilidadService;
//
//    @Inject
//    private ProyectoRepository proyectoRepo;
//
//    @Inject
//    private ClienteRepository clienteRepo;
//
//    @Inject
//    private RtEjecucionesRepository rtEjecucionesRepository;
//
//    @Autowired
//    private es.futurespace.intranet.excel.ConsultasRentabilidadExcelView ConsultasRentabilidadExcelView;
//
//    @Autowired
//    private es.futurespace.intranet.excel.ConsultasRentabilidadIngresosExcelView ConsultasRentabilidadIngresosExcelView;
//
//    private static final Logger log = FsLogManager.getLogger(ConsultaRentabilidadResource.class);
//
//    // Consulta PM/TAM
//
//    @RequestMapping(value = "/rentabilidad/consultaPmTam/getProyectosConRentabilidad",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')")
//    public ResponseEntity<List<RtEstadosRentabilidad>> getProyectosconRentabilidadPmTam(@RequestParam("activos") boolean activos, @RequestParam("userTextFilter") String userTextFilter,
//                                                                                        @RequestParam("rol") int rol, @RequestParam("clientesElegidos")  List<Integer> idsCliente) throws URISyntaxException{
//        String trid = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        log.info("[{}] {} - getProyectosconRentabilidadPmTam", trid, RequestMethod.POST);
//        try {
//
//        String filtro="";
//        Date fInicio= null;
//        Date fFin= null;
//        List<Integer> seccionesElegidas=new ArrayList<>();
//        List<Integer> idsProyectos=new ArrayList<>();
//        List<Integer> idsResponsablesComercial=new ArrayList<>();
//        List<Integer> idsResponsablesTecnicos=new ArrayList<>();
//
//        List<RtEstadosRentabilidad> proyectos = rentabilidadService.getAllConRentabilidad(activos,userTextFilter,filtro, rol, seccionesElegidas, fInicio, fFin, idsProyectos, idsCliente, idsResponsablesComercial, idsResponsablesTecnicos);
//
//        return new ResponseEntity<>(proyectos, HttpStatus.OK);
//
////        } catch (IntranetException e){
////            httpStatus = HttpStatus.BAD_REQUEST;
////            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
////                    (e.getEntityName(), e.getErrorKey(),
////                            e.getDefaultMessage())).body(null);
//        } catch (Exception e){
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally{
//            log.info("[{}] Response {}", trid, httpStatus);
//        }
//
//    }
//
//    @RequestMapping(value = "/rentabilidad/consultaPmTam/getProyectosSinRentabilidad",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')")
//    public ResponseEntity<List<PrProyectos>> getProyectosSinRentabilidadPmTam(@RequestParam("activos") boolean activos, @RequestParam("userTextFilter") String userTextFilter,
//                                                                              @RequestParam("rol") int rol, @RequestParam("clientesElegidos")  List<Integer> idsCliente) throws URISyntaxException{
//        String trid = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        log.info("[{}] {} - getProyectosSinRentabilidadPmTam", trid, RequestMethod.POST);
//        try {
//
//
//        String filtro="";
//        Date fInicio= null;
//        Date fFin= null;
//        List<Integer> seccionesElegidas=new ArrayList<>();
//        List<Integer> idsProyectos=new ArrayList<>();
//        List<Integer> idsResponsablesComercial=new ArrayList<>();
//        List<Integer> idsResponsablesTecnicos=new ArrayList<>();
//
//
//        List<PrProyectos> proyectos = rentabilidadService.getAllSinRentabilidad(activos,userTextFilter,filtro, rol, seccionesElegidas, fInicio, fFin, idsProyectos, idsCliente, idsResponsablesComercial, idsResponsablesTecnicos);;
//
//        return new ResponseEntity<>(proyectos, HttpStatus.OK);
//
////        } catch (IntranetException e){
////            httpStatus = HttpStatus.BAD_REQUEST;
////            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
////                    (e.getEntityName(), e.getErrorKey(),
////                            e.getDefaultMessage())).body(null);
//        } catch (Exception e){
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally{
//            log.info("[{}] Response {}", trid, httpStatus);
//        }
//
//    }
//
//
//    @RequestMapping(value = "/rentabilidad/consultaPmTam/exportarInforme",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_RESP_COMERCIAL', 'ROLE_JEFE_PROYECTO', 'ROLE_DIRECTOR', 'ROLE_ADMINIQA')")
//    public ModelAndView getConRentabilidad(HttpServletResponse response, @RequestParam("activos") boolean activos, @RequestParam("userTextFilter") String userTextFilter, @RequestParam("rol") int rol,
//                                           @RequestParam("clientesElegidos")  List<Integer> idsCliente) throws URISyntaxException{
//
//        String filtro="";
//        List<Integer> seccionesElegidas=new ArrayList<>();
//        Date fInicio= null;
//        Date fFin= null;
//        List<Integer> idsProyectos=new ArrayList<>();
//        List<Integer> idsResponsablesComercial=new ArrayList<>();
//        List<Integer> idsResponsablesTecnicos=new ArrayList<>();
//
//        List<RtEstadosRentabilidad> proyectos = rentabilidadService.getAllConRentabilidad(activos,userTextFilter,filtro, rol, seccionesElegidas, fInicio, fFin, idsProyectos, idsCliente, idsResponsablesComercial, idsResponsablesTecnicos);
//
//        Map<String, Object> mapa = new HashMap<>();
//        mapa.put("proyectos", proyectos);
//
//        response.setHeader("Content-Disposition", "attachment; filename=\"Informe rentabilidad" + ".xlsx\""); //formato XLSX
//
//        return new ModelAndView(ConsultasRentabilidadExcelView, mapa);
//    }
//
//
//    // Exportar a excel RT,RC,D,Admin
//    @RequestMapping(value = "/rentabilidad/exportarInforme",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_RESP_COMERCIAL', 'ROLE_JEFE_PROYECTO', 'ROLE_DIRECTOR', 'ROLE_ADMINIQA')")
//    public ModelAndView getConRentabilidadExcel(HttpServletResponse response, @RequestParam ("activos") boolean activos, @RequestParam("userTextFilter") String userTextFilter,
//                                           @RequestParam("filtro") String filtro, @RequestParam("rol") int rol, @RequestParam(required = false) List<Integer> seccionesElegidas,
//                                           @RequestParam(required = false) Date fInicio, @RequestParam(required = false) Date fFin,
//                                           @RequestParam(required = false) List<Integer> idsProyectos, @RequestParam(required = false) List<Integer> idsCliente,
//                                           @RequestParam(required = false) List<Integer> idsResponsablesComercial, @RequestParam(required = false) List<Integer> idsResponsablesTecnicos ){
//
//        List<RtEstadosRentabilidad> proyectos = rentabilidadService.getAllConRentabilidad(activos,userTextFilter,filtro, rol, seccionesElegidas, fInicio, fFin, idsProyectos, idsCliente, idsResponsablesComercial, idsResponsablesTecnicos);
//
//        //en este mapa voy a pasar los objetos a la vista
//        Map<String, Object> mapa = new HashMap<>();
//        mapa.put("proyectos", proyectos);
//
//        response.setHeader("Content-Disposition", "attachment; filename=\"Informe rentabilidad" + ".xlsx\""); //formato XLSX
//
//        //it generates Excel doc in memory
//        return new ModelAndView(ConsultasRentabilidadExcelView, mapa);
//
//    }
//
//
//    // Consulta RC/RT/Director
//
//    @RequestMapping(value = "/rentabilidad/consultaRCRTD/getProyectosConRentabilidad",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')")
//    public ResponseEntity<List<RtEstadosRentabilidad>> getProyectosconRentabilidadRCRTD(Pageable pageable, @RequestParam("activos") boolean activos, @RequestParam("userTextFilter") String userTextFilter, @RequestParam("rol") int rol,
//                                                                                        @RequestParam("seccionesElegidas") List<Integer> seccionesElegidas) throws URISyntaxException{
//        String trid = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        log.info("[{}] {} - getProyectosconRentabilidadRCRTD", trid, RequestMethod.POST);
//        try {
//
//        String url = "/api/consultasRentabilidad/consultaRCRTD/getProyectosConRentabilidad";
//        String filtro="";
//        Date fInicio= null;
//        Date fFin= null;
//        List<Integer> idsProyectos=new ArrayList<>();
//        List<Integer> idsCliente=new ArrayList<>();
//        List<Integer> idsResponsablesComercial=new ArrayList<>();
//        List<Integer> idsResponsablesTecnicos=new ArrayList<>();
//
//        Page<RtEstadosRentabilidad> proyectos = rentabilidadService.getAllConRentabilidadPageable(pageable,activos,userTextFilter,filtro, rol, seccionesElegidas, fInicio, fFin, idsProyectos, idsCliente, idsResponsablesComercial, idsResponsablesTecnicos);
//        HttpHeaders headers = null;
//
//         headers = PaginationUtil.generatePaginationHttpHeaders(proyectos, url);
//
//        return new ResponseEntity<>(proyectos.getContent(), headers, HttpStatus.OK);
//
////        } catch (IntranetException e){
////            httpStatus = HttpStatus.BAD_REQUEST;
////            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
////                    (e.getEntityName(), e.getErrorKey(),
////                            e.getDefaultMessage())).body(null);
//        } catch (Exception e){
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally{
//            log.info("[{}] Response {}", trid, httpStatus);
//        }
//
//    }
//
//
//    @RequestMapping(value = "/rentabilidad/consultaRCRTD/getProyectosSinRentabilidad",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')")
//    public ResponseEntity<List<PrProyectos>> getProyectossinRentabilidadRCRTD(Pageable pageable,@RequestParam("activos") boolean activos, @RequestParam("userTextFilter") String userTextFilter,
//                                                                           @RequestParam("rol") int rol, @RequestParam("seccionesElegidas") List<Integer> seccionesElegidas) throws URISyntaxException {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        log.info("[{}] {} - getProyectossinRentabilidadRCRTD", trid, RequestMethod.POST);
//        try {
//
//            String url = "/api/consultasRentabilidad/consultaRCRTD/getProyectosSinRentabilidad";
//            String filtro = "";
//            Date fInicio = null;
//            Date fFin = null;
//            List<Integer> idsProyectos = new ArrayList<>();
//            List<Integer> idsCliente = new ArrayList<>();
//            List<Integer> idsResponsablesComercial = new ArrayList<>();
//            List<Integer> idsResponsablesTecnicos = new ArrayList<>();
//
//            Page<PrProyectos> proyectos = rentabilidadService.getAllSinRentabilidadPageable(pageable, activos, userTextFilter, filtro, rol, seccionesElegidas, fInicio, fFin, idsProyectos, seccionesElegidas, idsResponsablesComercial, idsResponsablesTecnicos);
//            HttpHeaders headers = null;
//
//            headers = PaginationUtil.generatePaginationHttpHeaders(proyectos, url);
//
//            return new ResponseEntity<>(proyectos.getContent(), headers, HttpStatus.OK);
//
////        } catch (IntranetException e){
////            httpStatus = HttpStatus.BAD_REQUEST;
////            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
////                    (e.getEntityName(), e.getErrorKey(),
////                            e.getDefaultMessage())).body(null);
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info("[{}] Response {}", trid, httpStatus);
//
//
//        }
//    }
//
//
//    // Consultas Admin
//    @RequestMapping(value = "/rentabilidad/consultaAdmin/getProyectosConRentabilidad",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_RESP_COMERCIAL', 'ROLE_JEFE_PROYECTO', 'ROLE_DIRECTOR', 'ROLE_ADMINIQA')")
//    public ResponseEntity<List<RtEstadosRentabilidad>> getConRentabilidadAdmin(Pageable pageable, @RequestParam ("activos") boolean activos,
//                                                @RequestParam("rol") int rol, @RequestParam(value="seccionesElegidas",required = false) List<Integer> seccionesElegidas,
//                                                @RequestParam(value="fechaInicio",required = false) Date fInicio, @RequestParam(value="fechaFin",required = false) Date fFin,
//                                                @RequestParam(value="proyectosElegidos",required = false) List<Integer> idsProyectos, @RequestParam(value="clientesElegidos",required = false) List<Integer> idsCliente,
//                                                @RequestParam(value="responsablesComercialesElegidos",required = false) List<Integer> idsResponsablesComercial, @RequestParam(value="responsablesTecnicosElegidos",required = false) List<Integer> idsResponsablesTecnicos ){
//
//        String trid = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        log.info("[{}] {} - getConRentabilidadAdmin", trid, RequestMethod.POST);
//        try {
//            String url = "/api/consultasRentabilidad/consultaRCRTD/getProyectosConRentabilidad";
//            String filtro = "";
//            String userTextFilter = null;
//
//            Page<RtEstadosRentabilidad> proyectos = rentabilidadService.getAllConRentabilidadPageable(pageable,activos,userTextFilter,filtro, rol, seccionesElegidas, fInicio, fFin, idsProyectos, idsCliente, idsResponsablesComercial, idsResponsablesTecnicos);
//            HttpHeaders headers = null;
//
//            headers = PaginationUtil.generatePaginationHttpHeaders(proyectos, url);
//
//            return new ResponseEntity<>(proyectos.getContent(), headers, HttpStatus.OK);
//
////        } catch (IntranetException e){
////            httpStatus = HttpStatus.BAD_REQUEST;
////            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
////                    (e.getEntityName(), e.getErrorKey(),
////                            e.getDefaultMessage())).body(null);
//        } catch (Exception e){
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally{
//            log.info("[{}] Response {}", trid, httpStatus);
//        }
//
//    }
//
//    @RequestMapping(value = "/rentabilidad/consultaAdmin/getProyectosSinRentabilidad",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_RESP_COMERCIAL', 'ROLE_JEFE_PROYECTO', 'ROLE_DIRECTOR', 'ROLE_ADMINIQA')")
//    public ResponseEntity<List<PrProyectos>> getSinnRentabilidadAdmin(Pageable pageable, @RequestParam ("activos") boolean activos,
//                                                                               @RequestParam("rol") int rol, @RequestParam(value="seccionesElegidas",required = false) List<Integer> seccionesElegidas,
//                                                                               @RequestParam(value="fechaInicio",required = false) Date fInicio, @RequestParam(value="fechaFin",required = false) Date fFin,
//                                                                               @RequestParam(value="proyectosElegidos",required = false) List<Integer> idsProyectos, @RequestParam(value="clientesElegidos",required = false) List<Integer> idsCliente,
//                                                                               @RequestParam(value="responsablesComercialesElegidos",required = false) List<Integer> idsResponsablesComercial, @RequestParam(value="responsablesTecnicosElegidos",required = false) List<Integer> idsResponsablesTecnicos ){
//
//        String trid = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        log.info("[{}] {} - getConRentabilidadAdmin", trid, RequestMethod.POST);
//        try {
//            String url = "/api/consultasRentabilidad/consultaRCRTD/getProyectosSinRentabilidad";
//            String filtro = "";
//            String userTextFilter = null;
//
//            Page<PrProyectos> proyectos = rentabilidadService.getAllSinRentabilidadPageable(pageable,activos,userTextFilter,filtro, rol, seccionesElegidas, fInicio, fFin, idsProyectos, idsCliente, idsResponsablesComercial, idsResponsablesTecnicos);
//            HttpHeaders headers = null;
//
//            headers = PaginationUtil.generatePaginationHttpHeaders(proyectos, url);
//
//            return new ResponseEntity<>(proyectos.getContent(), headers, HttpStatus.OK);
//
////        } catch (IntranetException e){
////            httpStatus = HttpStatus.BAD_REQUEST;
////            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
////                    (e.getEntityName(), e.getErrorKey(),
////                            e.getDefaultMessage())).body(null);
//        } catch (Exception e){
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally{
//            log.info("[{}] Response {}", trid, httpStatus);
//        }
//
//    }
//
//    // Exportar a excel Distribucion mensual de ingresos
//    /**
//     * GET
//     * Devuelve el excel de distribucion mensual de ingresos
//     */
//    @RequestMapping(value = "/rentabilidad/exportarExcelDistribuccion",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('ROLE_ADMIN')")
//    public ModelAndView getDistribucionIngresosExcelView(HttpServletResponse response, @RequestParam("activos") boolean activos,
//                                                         @RequestParam("fInicio") Date fInicio, @RequestParam("fFin") Date fFin,
//                                                         @RequestParam("seccionesElegidas") List<Integer> seccionesElegidas,
//                                                         @RequestParam("idsProyectos") List<Integer> idsProyectos, @RequestParam("idsCliente") List<Integer> idsCliente) {
//
//        Map<String, Object> mapa = new HashMap<>();
//
//        if(seccionesElegidas.isEmpty()){
//            try {
//                seccionesElegidas.addAll(unidadesEjecucionService.getAllIdsUnidadesEjecucion(SecurityUtils.getCurrentUserLogin()));
//            } catch (IntranetException e) {
//                e.printStackTrace();
//            }
//        }
//
//        if(idsProyectos.isEmpty()){
//            if(activos == true){
//                idsProyectos.addAll(proyectoRepo.findAllIdsProyectoActivos());
//            }
//            else{
//                idsProyectos.addAll(proyectoRepo.findAllIdsProyecto());
//            }
//        }
//
//        if(idsCliente.isEmpty()){
//            idsCliente.addAll(clienteRepo.findAllIdsCliente());
//        }
//
//        if(activos){
//            List<RtEjecuciones> listaRentabilidadEjecucion = rtEjecucionesRepository.getConsultaRentabilidadActivos(fInicio, fFin, seccionesElegidas, idsProyectos, idsCliente);
//            mapa.put("rentabilidad",listaRentabilidadEjecucion);
//        }
//        else{
//            List<RtEjecuciones> listaRentabilidadEjecucion = rtEjecucionesRepository.getConsultaRentabilidadActivosInactivos(fInicio, fFin, seccionesElegidas, idsProyectos, idsCliente);
//            mapa.put("rentabilidad",listaRentabilidadEjecucion);
//        }
//
//        response.setHeader("Content-Disposition", "attachment; filename=\"Distribucion ingresos" + ".xlsx\"");
//
//        return new ModelAndView(ConsultasRentabilidadIngresosExcelView, mapa);
//
//    }
//
//    // Consulta Rentabilidad Distribucion de ingresos
//    @RequestMapping(value = "/rentabilidad/getConsultaRentabildadActivos/list{idsSeccion}/list{idsProyectos}/list{idsClientes}",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('ROLE_ADMIN')")
//    public ResponseEntity<String> getConsultaRentabildadActivos(@RequestParam boolean activos, @RequestParam Date fInicio, @RequestParam Date fFin, @PathVariable List<Integer> idsSeccion, @PathVariable List<Integer> idsProyectos, @PathVariable List<Integer> idsClientes) throws ParseException {
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//        //Si el usuario logueado no tiene el rol adecuado, devuelve error acceso denegado
//        if (empleado == null || (!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")) && !empleado.getAuthorities().contains(new Authority("ROLE_JEFE_PROYECTO")) && !empleado.getAuthorities().contains(new Authority("ROLE_DIRECTOR")) && !empleado.getAuthorities().contains(new Authority("ROLE_RESP_COMERCIAL")))) {
//            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
//        }
//
//        if(idsSeccion.isEmpty()){
//            try {
//                idsSeccion.addAll(unidadesEjecucionService.getAllIdsUnidadesEjecucion(SecurityUtils.getCurrentUserLogin()));
//            } catch (IntranetException e) {
//                e.printStackTrace();
//            }
//        }
//
//        if(idsProyectos.isEmpty()){
//            if(activos == true){
//                idsProyectos.addAll(proyectoRepo.findAllIdsProyectoActivos());
//            }
//            else{
//                idsProyectos.addAll(proyectoRepo.findAllIdsProyecto());
//            }
//        }
//
//        if(idsClientes.isEmpty()){
//            idsClientes.addAll(clienteRepo.findAllIdsCliente());
//        }
//
//        List<RtEjecuciones> ejecucion = null;
//
//        try{
//            if(activos == true){
//                ejecucion  = rtEjecucionesRepository.getConsultaRentabilidadActivos(fInicio, fFin,idsSeccion,idsProyectos,idsClientes);
//            }
//            else{
//                ejecucion  = rtEjecucionesRepository.getConsultaRentabilidadActivosInactivos(fInicio, fFin,idsSeccion,idsProyectos,idsClientes);
//            }
//        }
//        catch (Exception e) {
//            log.error(e);
//        }
//
//        return new ResponseEntity<>(String.valueOf(serializaConsultaRentabilidad(ejecucion)),HttpStatus.OK);
//
//    }
//
//    // Para la consulta de rentabilidad de distribucion mensual de ingresos
//    private JSONObject serializaConsultaRentabilidad(List<RtEjecuciones> ejecucion) {
//        JSONObject objectoRent = new JSONObject();
//
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//        if (empleado == null) {
//            return null;
//        }
//
//        Map<PrProyectos,List<RtEjecuciones>> superMapa = new HashMap<>();
//        for(RtEjecuciones ej : ejecucion){
//            PrProyectos idProyectoAux = ej.getProyecto();
//            if(superMapa.containsKey(idProyectoAux)){
//                superMapa.get(idProyectoAux).add(ej);
//            }
//            else{
//                superMapa.put(idProyectoAux, new LinkedList<RtEjecuciones>());
//                superMapa.get(idProyectoAux).add(ej);
//            }
//        }
//        try{
//            JSONObject objetoJson = new JSONObject();
//            for(Map.Entry<PrProyectos,List<RtEjecuciones>> proyectos : superMapa.entrySet()) {
//                JSONObject objetoProyecto = new JSONObject();
//                JSONObject objetoEjecucion = new JSONObject();
//                List<String> arrayMeses = new ArrayList<String>();
//                List<Date> listaMesesAux = new ArrayList<Date>();
//                JSONArray arrayGradoAvance = new JSONArray();
//                JSONArray arrayDistribucionIngresos = new JSONArray();
//                for(RtEjecuciones ejec : proyectos.getValue()){
//                    if(ejec.getIdTipoCalculoRentabilidad() == RentabilidadEnum.GRADO_AVANCE.getIdTipoCal()){
//                        arrayGradoAvance.put(ejec.getValor());
//                    }
//                    else if(ejec.getIdTipoCalculoRentabilidad() == RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal()){
//                        arrayDistribucionIngresos.put(ejec.getValor());
//                    }
//                    listaMesesAux.add(ejec.getMes());
//                }
//                // Eliminamos los elementos repetidos de la lista
//                listaMesesAux = listaMesesAux.stream().distinct().collect(Collectors.toList());
//
//                String inicio;
//                for(Date meses : listaMesesAux){
//                    inicio = ""+meses;
//                    Calendar inicioCal = new GregorianCalendar();
//                    inicioCal.setTime(new SimpleDateFormat("yyyy-MM-dd").parse(inicio));
//                    String mes = null;
//                    int anio = inicioCal.get(Calendar.YEAR);
//                    if(inicioCal.get(Calendar.MONTH) == 0){
//                        mes = "Enero";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 1){
//                        mes = "Febrero";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 2){
//                        mes = "Marzo";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 3){
//                        mes = "Abril";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 4){
//                        mes = "Mayo";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 5){
//                        mes = "Junio";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 6){
//                        mes = "Julio";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 7){
//                        mes = "Agosto";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 8){
//                        mes = "Septiembre";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 9){
//                        mes = "Octubre";
//                    }
//                    else if(inicioCal.get(Calendar.MONTH) == 10){
//                        mes = "Noviembre";
//                    }
//                    else{
//                        mes = "Diciembre";
//                    }
//                    String fecha = mes+"-"+anio;
//                    arrayMeses.add(fecha);
//                }
//                objetoProyecto.put("id", proyectos.getKey().getIdProyecto());
//                objetoProyecto.put("descripcion", proyectos.getKey().getNombre());
//                objetoProyecto.put("tipoProyecto", proyectos.getKey().getTipoDesarrollo().getNombre());
//                objetoProyecto.put("cliente", proyectos.getKey().getCliente().getNombre());
//                objetoProyecto.put("seccion", proyectos.getKey().getUnidadEjecucion().getNombre());
//                objetoEjecucion.put("meses",arrayMeses);
//                objetoEjecucion.put("gradoAvance", arrayGradoAvance);
//                objetoEjecucion.put("distribucionIngresos", arrayDistribucionIngresos);
//                objetoProyecto.put("calculos", objetoEjecucion);
//                objetoJson.put(proyectos.getKey().getIdProyecto().toString(), objetoProyecto);
//
//            }
//            objectoRent.put("proyecto", objetoJson);
//
//
//
//        }catch (JSONException | ParseException jsone) {
//            log.error("Error al parsear un JSON", jsone);
//        }
//
//        return  objectoRent;
//    }

}

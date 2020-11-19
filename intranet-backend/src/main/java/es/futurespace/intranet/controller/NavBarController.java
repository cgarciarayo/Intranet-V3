package es.futurespace.intranet.controller;

import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.entity.User;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.repository.UserRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.PuestosEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.ArrayList;
import java.util.LinkedHashSet;

@Controller
@RequestMapping("/navBar")
@CrossOrigin
public class NavBarController {

    private final Logger log = LogManager.getLogger(NavBarController.class);

    /*Conjunto de Roles*/
    private static final Authority ROLE_VALIDADOR = new Authority(AuthoritiesConstants.VALIDADOR);
    private static final Authority ROLE_JEFE_PROYECTO = new Authority(AuthoritiesConstants.JEFE_PROYECTO);
    private static final Authority ROLE_RESP_COMERCIAL = new Authority(AuthoritiesConstants.COMERCIAL);
    private static final Authority ROLE_ADMIN = new Authority(AuthoritiesConstants.ADMIN);
    private static final Authority ROLE_MANAGER = new Authority(AuthoritiesConstants.MANAGER);
    private static final Authority ROLE_DIRECTOR = new Authority(AuthoritiesConstants.DIRECTOR);
    private static final Authority ROLE_USER = new Authority(AuthoritiesConstants.USER);
    private static final Authority ROLE_COMUNICACION = new Authority(AuthoritiesConstants.COMUNICACION);

    /*Conjunto de Menus*/
    private final HeaderMenu menuIA = new HeaderMenu("menuIA", "IA", true);
    private final HeaderMenu menuVacaciones = new HeaderMenu("menuVacaciones", "Vacaciones", true);
    private final HeaderMenu menuProyectos = new HeaderMenu("menuProyectos", "Gestión Proyectos", true);
    private final HeaderMenu menuMantenimiento = new HeaderMenu("menuMantenimiento", "Mantenimiento", true, true);
    private final HeaderMenu menuComunicaciones = new HeaderMenu("menuComunicaciones", "Comunicación", true);
    private final HeaderMenu menuSolicitudes = new HeaderMenu("menuGestionCuentaBancaria", "Solicitudes", true);
    private final HeaderMenu menuFichaje = new HeaderMenu("menuFichaje", "Fichaje", true);

    /*Conjunto SubMenus*/
    /*  IA*/
    /*Semanal*/
    private final SubMenu semanalIA = new SubMenu("semanalIA", "Semanal", false, "actividadLaboral");
    /*Consulta*/
    private final SubMenu consultaIA = new SubMenu("consultaIA", "Consulta", false, "consultas.consultaEmpleadoIA");
    /*Consultas*/
    private final SubMenu consultas = new SubMenu("consultas", "Consultas", true, "#", "dropdown-submenu");
    private final SubMenu consultaAdmin = new SubMenu("consultaAdmin", "Administración", false, "consultas.consultaAdminIA");
    private final SubMenu consultaDirector = new SubMenu("consultaDirector", "Director", false, "consultas.consultaDirectorIA");
    private final SubMenu consultaManager = new SubMenu("consultaManager", "Manager", false, "consultas.consultaManagerIA");
    private final SubMenu consultaRC = new SubMenu("consultaRC", "Responsable Comercial", false, "consultas.consultaResponsableCmIA");
    private final SubMenu consultaPL = new SubMenu("consultaPL", "Responsable Técnico", false, "consultas.consultaIA");
    private final SubMenu consultaValidador = new SubMenu("consultaValidador", "Validador", false, "consultas.consultaValidadorIA");
    private final SubMenu consultaEmpleado = new SubMenu("consultaEmpleado", "Empleado", false, "consultas.consultaEmpleadoIA");
    /*Validacion*/
    private final SubMenu validacion = new SubMenu("validacion", "Validación", false, "proyectoImputado");
    /*Validacion manager*/
    private final SubMenu validacionManager = new SubMenu("validacionManager", "Validación Manager", false, "proyectoImputadoManager");
    /*Administración*/
    private final SubMenu administracion = new SubMenu("administracion", "Administración", false, "listaImputaciones");
    /*Largo plazo*/
    private final SubMenu largoPlazo = new SubMenu("largoPlazo", "Largo Plazo", false, "imputacionesLargoPlazo");

    /*Consulta Estado Empleado*/
    private final SubMenu consultaEstado = new SubMenu("consultaEstado", "Consulta Estado", false, "consultas.consultaEstadoIA");
    /*Consulta Estado Validación*/
    private final SubMenu consultaEstadoValidacion = new SubMenu("consultaEstadoValidacion", "Consulta Estado Validación", false, "consultas.consultaEstadoIAValidacion");


    /*Informe Productividad*/
    private final SubMenu informeProductividad = new SubMenu("informeProductividad", "Informe Productividad", false, "consultas.informeProductividad");

    /*Vacaciones*/
    /*Solicitudes*/
    private final SubMenu solicitudVacaciones = new SubMenu("solicitudVacaciones", "Solicitudes", false, "consultasVacaciones");
    /*Consulta*/
    private final SubMenu consultaVacacionesManager = new SubMenu("consultaVacacionesManager", "Consulta", false, "consultasVacaciones.informeVacacionesManager");
    private final SubMenu consultaVacacionesPL_Val = new SubMenu("consultaVacacionesPL_Val", "Consulta", false, "consultasVacaciones.informeVacacionesPL");
    /*Consultas*/
    private final SubMenu consultasVacaciones = new SubMenu("consultasVacaciones", "Consultas", true, "#", "dropdown-submenu ");
    private final SubMenu consultasVacacionesAdmin = new SubMenu("consultaVacacionesAdmin", "Administración", false, "consultasVacaciones.informeVacaciones");
    private final SubMenu consultasVacacionesDirector = new SubMenu("consultaVacacionesDirector", "Director", false, "consultasVacaciones.informeVacacionesDirector");
    private final SubMenu consultasVacacionesManager = new SubMenu("consultasVacacionesManager", "Manager", false, "consultasVacaciones.informeVacacionesManager");
    private final SubMenu consultasVacacionesPL_Val = new SubMenu("consultasVacacionesPL_Val", "Responsable Técnico", false, "consultasVacaciones.informeVacacionesPL");
    /*Validación*/
    private final SubMenu validacionVacaciones = new SubMenu("validacionVacaciones", "Validación", false, "vacacionesImputadas");
    private final SubMenu validacionVacacionesManager = new SubMenu("validacionVacacionesManager", "Validación Manager", false, "vacacionesImputadasManager");
    private final SubMenu validacionVacacionesRRHH = new SubMenu("validacionVacacionesRRHH", "Validación RRHH", false, "vacacionesImputadasRRHH");

    /*Cuenta Bancaria*/
    /*Modificación de la Cuenta*/
    private final SubMenu modificacionCuentaBancaria = new SubMenu("modificacionCuentaBancaria", "Cambio Cuenta Bancaria", false, "cuentaBancaria");

    /*  Gestión de proyectos*/
    /*Proyectos*/
    private final SubMenu proyectos = new SubMenu("proyectos", "Proyectos", false, "proyecto");
    /*Consultas*/
    private final SubMenu consultasProyectos = new SubMenu("consultasProyectos","Consultas",true,"#", "dropdown-submenu ");
    private final SubMenu consultasProyectosCalidad = new SubMenu("consultasProyectosCalidad","Calidad",false,"consultasProyectos-consultaCalidad");

    private final SubMenu consultasProyectosResponsableComercialRentabilidad = new SubMenu("consultasProyectosResponsableComercialRentabilidad","Rentabilidad Responsable Comercial",false,"consultasProyectos-consultasProyectosResponsableComercialRentabilidad");
    private final SubMenu consultasProyectosResponsableTecnicoRentabilidad = new SubMenu("consultasProyectosResponsableTecnicoRentabilidad","Rentabilidad Responsable Técnico",false,"consultasProyectos-consultasProyectosResponsableTecnicoRentabilidad");
    private final SubMenu consultasProyectosDirectorRentabilidad = new SubMenu("consultasProyectosDirectorRentabilidad","Rentabilidad Director",false,"consultasProyectos-consultasProyectosDirectorRentabilidad");
    private final SubMenu consultasProyectosAdminRentabilidad = new SubMenu("consultasProyectosAdminRentabilidad","Rentabilidad Administración",false,"consultasProyectos-consultasProyectosAdminRentabilidad");
    private final SubMenu consultaRentabilidad = new SubMenu("consultaRentabilidad","Distribución Mensual de Ingresos",false,"consultasProyectos-consultasRentabilidad");
    private final SubMenu consultasProyectosPmTamRentabilidad = new SubMenu("consultasProyectosPmTamRentabilidad","Rentabilidad PM / TAM",false,"consultasProyectos-consultasProyectosPmTamRentabilidad");


    /*Comunicacion*/
    private final SubMenu videos = new SubMenu("videos", "Videos", false, "comunicacion-videos");
    private final SubMenu documentos = new SubMenu("documentos", "Documentos", false, "comunicacion-documentos");

    /*Mantenimiento*/
    private final SubMenu alarmas = new SubMenu("alarmas", "Alarmas", false, "alarma");
    private final SubMenu calendario = new SubMenu("calendario", "Calendario", false, "calendario");
    private final SubMenu clientes = new SubMenu("clientes", "Clientes", false, "cliente");
    private final SubMenu compromisos = new SubMenu("compromisos", "Compromisos", false, "compromiso");
    private final SubMenu contactos = new SubMenu("contactos", "Contactos", false, "contacto");
    private final SubMenu empleado = new SubMenu("empleado", "Empleados", false, "empleado");
    private final SubMenu empleadosDeManager = new SubMenu("empleadosDeManager", "Empleados por Manager", false, "empleadosDeManager");
    private final SubMenu estadosOferta = new SubMenu("estadosOferta", "Estados Oferta", false, "estadosOferta");
    private final SubMenu estadosProyecto = new SubMenu("estadosProyecto", "Estados Proyecto", false, "estadosProyecto");
    private final SubMenu tipoContrato = new SubMenu("tipoContrato", "Tipos Contrato", false, "tipoContrato");
    private final SubMenu probabilidadVentas = new SubMenu("probabilidadVentas", "Probabilidad ventas", false, "probabilidadVentas");
    private final SubMenu puestos = new SubMenu("puestos", "Puestos", false, "puestos");
    private final SubMenu roles = new SubMenu("roles", "Roles", false, "rolEmpleados");
    private final SubMenu sectores = new SubMenu("sectores", "Sectores", false, "subsector");
    private final SubMenu tipoActividad = new SubMenu("tipoActividad", "Tipo Actividad", false, "tipoActividad");
    private final SubMenu tipoCliente = new SubMenu("tipoCliente", "Tipo Cliente", false, "tipoCliente");
    private final SubMenu tipoDesarrollo = new SubMenu("tipoDesarrollo", "Tipo Desarrollo", false, "tipoDesarrollo");
    private final SubMenu tipoProyecto = new SubMenu("tipoProyecto", "Tipo Proyecto", false, "tipoProyecto");
    private final SubMenu unidadesEjecucion = new SubMenu("unidadesEjecucion", "Unidades de Ejecución", false, "unidadEjecucion");
//    private final SubMenu vacacionesAdmin = new SubMenu("vacacionesAdmin", "Vacaciones", false, "vacacionesAdmin");
    private final SubMenu valores = new SubMenu("valores", "Valores", false, "valores");

    /*Fichaje*/
    private final SubMenu fichajes = new SubMenu("fichajes", "Consulta Fichajes", false, "fichajes");
    private final SubMenu tarjetas = new SubMenu("tarjetas", "Gestion Tarjetas", false, "tarjetas");
    private final SubMenu horasTotales = new SubMenu("horasTotales", "Consulta Horas Totales", false, "horasTotales");

    /**
     * Este SubMenu inserta una entrada que tuviese que pintarse vacia.
     */
    private final SubMenu _null = new SubMenu("null", null, false, "#");

    @Autowired
    UserRepository userRepository;

    @Autowired
    EmpleadoRepository empleadoRepository;

    private LinkedHashSet<HeaderMenu> navBar = new LinkedHashSet<>();

    private LinkedHashSet<Authority> listaRoles;

    /**
     * REST para pintar los menús correspondientes al usuario logado en el navbar
     *
     * @return <ul>
     * <li><b>200   </b><i>Conjunto de objetos menú, con cada uno de los submenus y opciones a pintar</i></li>
     * <li><b>401   </b><i>Si el usuario no tiene los roles suficientes</i></li>
     * <li><b>403   </b><i>Si el usuario no está registrado</i></li>
     * <li><b>500   </b><i>Si el usuario no está logado</i></li>
     * </ul>
     */
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')")
    @RequestMapping(method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LinkedHashSet<HeaderMenu>> getNavbar() {

        User usuarioLogado = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);

        if (usuarioLogado != null) {
            log.debug("Pintando el navbar para el usuario {}", usuarioLogado.getLogin());
            listaRoles = new LinkedHashSet<>(usuarioLogado.getAuthorities());
            clear();
        } else
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);

        if (!listaRoles.isEmpty()) {
            setUserMenu();
            if (listaRoles.contains(ROLE_ADMIN)) {
                setAdminMenu();
            } else {
                if (listaRoles.contains(ROLE_DIRECTOR))
                    setDirectorMenu();
                if (listaRoles.contains(ROLE_MANAGER))
                    setManagerMenu();
                if (listaRoles.contains(ROLE_JEFE_PROYECTO))
                    setPLMenu();
                if (listaRoles.contains(ROLE_RESP_COMERCIAL))
                    setRCMenu();
                if (listaRoles.contains(ROLE_VALIDADOR))
                    setValidadorMenu();
                if (listaRoles.contains(ROLE_COMUNICACION))
                    setComunicacionMenu();
            }


            log.debug(listaRoles);

            return ResponseEntity.ok(navBar);
        } else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * Este método limpia los menús anteriores con cada consulta.
     */
    private void clear() {
        navBar.clear();
        menuIA.subMenu.clear();
        menuMantenimiento.subMenu.clear();
        menuVacaciones.subMenu.clear();
        menuProyectos.subMenu.clear();
        menuSolicitudes.subMenu.clear();
        consultasVacaciones.subOpcion.clear();
        consultas.subOpcion.clear();
        consultasProyectos.subOpcion.clear();
    }

    private void setDirectorMenu() {

        //Menu IA
        consultas.subOpcion.add(consultaDirector);
        consultas.subOpcion.add(consultaEmpleado);
        menuIA.subMenu.add(consultas);

        navBar.add(menuIA);

        //Menu Vacaciones
        consultasVacaciones.subOpcion.add(consultasVacacionesDirector);
        menuVacaciones.subMenu.add(consultasVacaciones);

        navBar.add(menuVacaciones);

        //Menu Proyectos
        consultasProyectos.subOpcion.add(consultasProyectosCalidad);
        consultasProyectos.subOpcion.add(consultasProyectosDirectorRentabilidad);

        // Para consultas PM/TAM
        User usuarioLogado = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
        Empleado empleado = empleadoRepository.findByEmailAndActive(usuarioLogado.getEmail());
        if((empleado.getPuestos().getIdPuesto() == PuestosEnum.TAM.getIdPuesto())||(empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto())){
            //Proyectos > consultas > Rentabilidad PM TAM
            consultasProyectos.subOpcion.add(consultasProyectosPmTamRentabilidad);
        }

        menuProyectos.subMenu.add(proyectos);
        menuProyectos.subMenu.add(consultasProyectos);

        navBar.add(menuProyectos);
        //Menu Mantenimiento
        menuMantenimiento.subMenu.add(clientes);
        menuMantenimiento.subMenu.add(_null);
        menuMantenimiento.subMenu.add(contactos);

        navBar.add(menuMantenimiento);
    }

    private void setPLMenu() {
        //Menu IA
        consultas.subOpcion.add(consultaEmpleado);
        if (listaRoles.contains(ROLE_RESP_COMERCIAL))
            consultas.subOpcion.add(consultaRC);
        consultas.subOpcion.add(consultaPL);
        menuIA.subMenu.add(consultas);

        menuIA.subMenu.add(validacion);

        navBar.add(menuIA);

        //Menu Vacaciones
        if (listaRoles.contains(ROLE_MANAGER)) {
            consultasVacaciones.subOpcion.add(consultasVacacionesPL_Val);
            menuVacaciones.subMenu.add(consultasVacaciones);
        } else {
            menuVacaciones.subMenu.add(consultaVacacionesPL_Val);
        }

        menuVacaciones.subMenu.add(validacionVacaciones);

        navBar.add(menuVacaciones);

        //Menu Proyectos
        consultasProyectos.subOpcion.add(consultasProyectosCalidad);
        if (listaRoles.contains(ROLE_RESP_COMERCIAL)) {
            consultasProyectos.subOpcion.add(consultasProyectosResponsableComercialRentabilidad);
        }
        consultasProyectos.subOpcion.add(consultasProyectosResponsableTecnicoRentabilidad);

        // Para consultas PM/TAM
        User usuarioLogado = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
        Empleado empleado = empleadoRepository.findByEmailAndActive(usuarioLogado.getEmail());
        if((empleado.getPuestos().getIdPuesto() == PuestosEnum.TAM.getIdPuesto())||(empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto())){
            //Proyectos > consultas > Rentabilidad PM TAM
            consultasProyectos.subOpcion.add(consultasProyectosPmTamRentabilidad);
        }
        menuProyectos.subMenu.add(proyectos);
        menuProyectos.subMenu.add(consultasProyectos);


        navBar.add(menuProyectos);
    }

    private void setRCMenu() {
        //        Menu IA
        consultas.subOpcion.add(consultaEmpleado);
        consultas.subOpcion.add(consultaRC);
        menuIA.subMenu.add(consultas);

        navBar.add(menuIA);

//        Menu Proyectos
        consultasProyectos.subOpcion.add(consultasProyectosResponsableComercialRentabilidad);

        // Para consultas PM/TAM
        User usuarioLogado = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
        Empleado empleado = empleadoRepository.findByEmailAndActive(usuarioLogado.getEmail());
        if((empleado.getPuestos().getIdPuesto() == PuestosEnum.TAM.getIdPuesto())||(empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto())){
            //Proyectos > consultas > Rentabilidad PM TAM
            consultasProyectos.subOpcion.add(consultasProyectosPmTamRentabilidad);
        }

        consultasProyectos.subOpcion.add(consultasProyectosCalidad);
        menuProyectos.subMenu.add(proyectos);
        menuProyectos.subMenu.add(consultasProyectos);

        navBar.add(menuProyectos);

//        Menu Mantenimiento
        menuMantenimiento.subMenu.add(clientes);
        menuMantenimiento.subMenu.add(_null);
        menuMantenimiento.subMenu.add(contactos);

        navBar.add(menuMantenimiento);
    }

    private void setManagerMenu() {
        //        Menu IA
        consultas.subOpcion.add(consultaEmpleado);
        consultas.subOpcion.add(consultaManager);
        menuIA.subMenu.add(consultas);
        if (listaRoles.contains(ROLE_JEFE_PROYECTO))
            menuIA.subMenu.add(validacion);
        menuIA.subMenu.add(validacionManager);

        navBar.add(menuIA);

//        Menu Vacaciones
        if (listaRoles.contains(ROLE_JEFE_PROYECTO)) {
            consultasVacaciones.subOpcion.add(consultasVacacionesManager);
            menuVacaciones.subMenu.add(consultasVacaciones);
            menuVacaciones.subMenu.add(validacionVacaciones);
        } else {
            menuVacaciones.subMenu.add(consultaVacacionesManager);
        }

        menuVacaciones.subMenu.add(validacionVacacionesManager);

        navBar.add(menuVacaciones);
    }

    private void setValidadorMenu() {
//        Menu IA
        consultas.subOpcion.add(consultaEmpleado);
        consultas.subOpcion.add(consultaValidador);
        menuIA.subMenu.add(consultas);

        menuIA.subMenu.add(validacion);

        navBar.add(menuIA);

//        Menu Vacaciones
        menuVacaciones.subMenu.add(validacionVacaciones);

        navBar.add(menuVacaciones);
    }

    private void setComunicacionMenu() {
//        Menu Comunicacion
        menuComunicaciones.subMenu.add(videos);
        menuComunicaciones.subMenu.add(documentos);

        navBar.add(menuComunicaciones);
    }


    private void setAdminMenu() {
//        Menu IA
        consultas.subOpcion.add(consultaAdmin);
        consultas.subOpcion.add(consultaDirector);
        consultas.subOpcion.add(consultaEmpleado);
        consultas.subOpcion.add(consultaManager);
        consultas.subOpcion.add(consultaRC);
        consultas.subOpcion.add(consultaPL);
        consultas.subOpcion.add(consultaValidador);
        menuIA.subMenu.add(consultas);
        menuIA.subMenu.add(validacion);
        menuIA.subMenu.add(validacionManager);
        menuIA.subMenu.add(administracion);
        menuIA.subMenu.add(largoPlazo);
        menuIA.subMenu.add(consultaEstado);
        menuIA.subMenu.add(consultaEstadoValidacion);
        menuIA.subMenu.add(informeProductividad);

        navBar.add(menuIA);

//        Menu Vacaciones
        consultasVacaciones.subOpcion.add(consultasVacacionesAdmin);
        consultasVacaciones.subOpcion.add(consultasVacacionesDirector);
        consultasVacaciones.subOpcion.add(consultasVacacionesManager);
        consultasVacaciones.subOpcion.add(consultasVacacionesPL_Val);
        menuVacaciones.subMenu.add(consultasVacaciones);
        menuVacaciones.subMenu.add(validacionVacaciones);
        menuVacaciones.subMenu.add(validacionVacacionesManager);
        menuVacaciones.subMenu.add(validacionVacacionesRRHH);

        navBar.add(menuVacaciones);

//        Menu Proyectos
        consultasProyectos.subOpcion.add(consultasProyectosAdminRentabilidad);
        consultasProyectos.subOpcion.add(consultasProyectosDirectorRentabilidad);
        consultasProyectos.subOpcion.add(consultasProyectosResponsableComercialRentabilidad);
        consultasProyectos.subOpcion.add(consultasProyectosResponsableTecnicoRentabilidad);

        // Para la consulta PM/TAM
        User usuarioLogado = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
        Empleado empleado = empleadoRepository.findByEmailAndActive(usuarioLogado.getEmail());
        if((empleado.getPuestos().getIdPuesto() == PuestosEnum.TAM.getIdPuesto())||(empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto())){
            //Proyectos > consultas > Rentabilidad PM TAM
            consultasProyectos.subOpcion.add(consultasProyectosPmTamRentabilidad);
        }

        consultasProyectos.subOpcion.add(consultaRentabilidad);

        consultasProyectos.subOpcion.add(consultasProyectosCalidad);
        menuProyectos.subMenu.add(proyectos);
        menuProyectos.subMenu.add(consultasProyectos);

        navBar.add(menuProyectos);

//        Menu Comunicacion
        menuComunicaciones.subMenu.add(videos);
        menuComunicaciones.subMenu.add(documentos);

        navBar.add(menuComunicaciones);

//        Menu Mantenimiento
        construirMenuMantenimientoAdmin();

        navBar.add(menuMantenimiento);

//        Menu Fichaje
        menuFichaje.subMenu.add(fichajes);
        menuFichaje.subMenu.add(horasTotales);
        menuFichaje.subMenu.add(tarjetas);

        navBar.add(menuFichaje);
    }

    /**
     * Carga por orden los elementos del menú mantenimiento
     * En el caso de que haya mas elementos en un lado que en otro, añade tantos elementos _null como sean necesarios.
     *
     * @see NavBarResource#_null
     * @see NavBarResource#cargarColumnaDcha()
     * @see NavBarResource#cargarColumnaIzda()
     */
    private void construirMenuMantenimientoAdmin() {
        ArrayList<SubMenu> columnaIzda = cargarColumnaIzda();
        ArrayList<SubMenu> columnaDcha = cargarColumnaDcha();

        int numeroFilas = Math.max(columnaIzda.size(), columnaDcha.size());
        for (int fila = 0; fila < numeroFilas; fila++) {
            try {
                menuMantenimiento.subMenu.add(columnaIzda.get(fila));
            } catch (IndexOutOfBoundsException npe) {
                //Si hay mas elementos en la columna derecha
                menuMantenimiento.subMenu.add(_null);
            }
            try {
                menuMantenimiento.subMenu.add(columnaDcha.get(fila));
            } catch (IndexOutOfBoundsException npe) {
                //Si hay mas elementos en la columna izquierda
                menuMantenimiento.subMenu.add(_null);
            }
        }
    }

    /**
     * Carga por orden las opciones de la columna derecha del menú mantenimiento
     */
    private ArrayList<SubMenu> cargarColumnaDcha() {
        ArrayList<SubMenu> columna = new ArrayList<>();

        columna.add(puestos);
        columna.add(roles);
        columna.add(sectores);
        columna.add(tipoActividad);
        columna.add(tipoCliente);
        columna.add(tipoDesarrollo);
        columna.add(tipoProyecto);
        columna.add(unidadesEjecucion);
        //columna.add(vacacionesAdmin);
        columna.add(valores);

        return columna;
    }

    /**
     * Carga por orden las opciones de la columna izquierda del menú mantenimiento
     */
    private ArrayList<SubMenu> cargarColumnaIzda() {
        ArrayList<SubMenu> columna = new ArrayList<>();

        columna.add(alarmas);
        columna.add(calendario);
        columna.add(clientes);
        columna.add(compromisos);
        columna.add(contactos);
        columna.add(empleado);
        columna.add(empleadosDeManager);
        columna.add(estadosOferta);
        columna.add(estadosProyecto);
        columna.add(probabilidadVentas);

        return columna;
    }

    private void setUserMenu() {
//        Menu IA
        menuIA.subMenu.add(semanalIA);
//        Solo aparecera esta opcion si solo eres user
        if (listaRoles.size() == 1)
            menuIA.subMenu.add(consultaIA);
        navBar.add(menuIA);

        menuVacaciones.subMenu.add(solicitudVacaciones);
        navBar.add(menuVacaciones);

        menuSolicitudes.subMenu.add(modificacionCuentaBancaria);
        navBar.add(menuSolicitudes);
    }

    /**
     * Devuelve una lista con los roles del usuario logado
     */
    private LinkedHashSet<Authority> getRolesUsuarioLogado() {

        User usuarioLogado = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
        if (usuarioLogado != null) {
            LinkedHashSet<Authority> listaRoles = new LinkedHashSet<>(usuarioLogado.getAuthorities());
            return listaRoles;
        } else
            return new LinkedHashSet<>();
    }

    private class SubMenu extends Menu {
        /*identifica el <a ui-sref="">*/
        private String sref;
        private String style = "";
        private LinkedHashSet<SubMenu> subOpcion = new LinkedHashSet<>();

        public SubMenu(String id, String title, boolean desplegable, String sref) {
            super(id, title, desplegable);
            this.sref = sref;
        }

        public SubMenu(String id, String title, boolean desplegable, String sref, String style) {
            super(id, title, desplegable);
            this.sref = sref;
            this.style = style;
        }

        public SubMenu(String id, String title, boolean desplegable, String sref, LinkedHashSet<SubMenu> subMenu) {
            super(id, title, desplegable);
            this.sref = sref;
            this.subOpcion = subMenu;
        }

        public String getSref() {
            return sref;
        }

        public void setSref(String sref) {
            this.sref = sref;
        }

        public String getStyle() {
            return style;
        }

        public void setStyle(String style) {
            this.style = style;
        }

        public LinkedHashSet<SubMenu> getSubOpcion() {
            return subOpcion;
        }

        public void setSubOpcion(LinkedHashSet<SubMenu> subOpcion) {
            this.subOpcion = subOpcion;
        }
    }

    private class HeaderMenu extends Menu {
        /*Cada una de las opciones del menu*/
        private LinkedHashSet<SubMenu> subMenu = new LinkedHashSet<>();

        private boolean multiMenu = false;

        public HeaderMenu(String id, String title, boolean desplegable) {
            super(id, title, desplegable);
        }

        public HeaderMenu(String id, String title, boolean desplegable, boolean multiMenu) {
            super(id, title, desplegable);
            this.multiMenu = multiMenu;
        }

        public HeaderMenu(String id, String title, boolean desplegable, LinkedHashSet<SubMenu> subMenu) {
            super(id, title, desplegable);
            this.subMenu = subMenu;
        }

        public LinkedHashSet<SubMenu> getSubMenu() {
            return subMenu;
        }

        public void setSubMenu(LinkedHashSet<SubMenu> subMenu) {
            this.subMenu = subMenu;
        }

        public boolean getMultiMenu() {
            return multiMenu;
        }

        public void setMultiMenu(boolean multiMenu) {
            this.multiMenu = multiMenu;
        }
    }

    private class Menu {
        /*id de la <li> correspondiente del menú
         * será el que se le pase a la función abrir (app/layouts/navbar/navbar.controller.js:131)
         * en el caso que tenga que ser desplegable el menú*/
        private String id;
        /*Valor que se va a mostrar en el <a> del <li>*/
        private String title;
        /*Identifica si el menú ha de ser desplegable
         * importante para el responsive*/
        private boolean desplegable;

        /**
         * Ejemplo
         * <li class="menu-dropdown classic-menu-dropdown" ng-if="vm.checkUser"
         * id="this.id">
         * <a href="javascript:;" ng-click="abrir('this.id')">
         * this.title
         * <span class="arrow"></span>
         * </a>
         */


        public Menu(String id, String title, boolean desplegable) {
            this.id = id;
            this.title = title;
            this.desplegable = desplegable;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public boolean isDesplegable() {
            return desplegable;
        }

        public void setDesplegable(boolean desplegable) {
            this.desplegable = desplegable;
        }
    }
}

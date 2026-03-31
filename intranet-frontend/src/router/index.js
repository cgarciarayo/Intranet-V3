import {i18n} from '@/plugins/i18n'
import Vue from 'vue'
import VueRouter from 'vue-router'
import Dashboard from '@/layouts/Dashboard'
import Login from '../layouts/Login'
import Home from '@/views/home/home'
import AdministracionIAs from "@/views/ia/AdministracionIAs";
import ConsultaIAsEmpleado from "@/views/ia/ConsultaIAsEmpleado";
import ConsultaEstadoIAs from "@/views/ia/ConsultaEstadoIAs";
import ConsultaEstadoValidacionIAs from "@/views/ia/ConsultaEstadoValidacionIAs";
import ConsultaIAs from "@/views/ia/ConsultaIAs"
import ImputacionActividadSemanal from "@/views/ia/ImputacionesActividadSemanales";
import InformesProductividad from "@/views/ia/InformesProductividad";
import IAsLargoPlazo from "@/views/ia/IAsLargoPlazo";
import ValidacionIAs from "@/views/ia/ValidacionIAs";
import IAsPasadas from "@/views/ia/IAsPasadas";
import IAsPasadasEditar from "@/views/ia/IAsPasadasEditar";
import Documentos from '@/views/comunicacion/Documentos'
import Videos from '@/views/comunicacion/Videos'
import Puestos from '@/views/mantenimiento/Puestos'
import Sectores from '@/views/mantenimiento/Sectores'
import TiposDesarrollo from '@/views/mantenimiento/TiposDesarrollo'
import TipoCliente from '@/views/mantenimiento/TipoCliente'
import Contactos from '@/views/mantenimiento/Contactos'
import SolicitudVacaciones from '@/views/vacaciones/SolicitudVacaciones'
import SolicitudPermisos from '@/views/permisos/SolicitudPermisos'
import ValidacionPermisos from '@/views/permisos/ValidacionPermisos'
import ValidacionPermisosRRHH from '@/views/permisos/ValidacionPermisosRRHH'
import SolicitudVacacionesAdmin from '@/views/vacaciones/SolicitudVacacionesAdmin'
import ValidacionVacaciones from '@/views/vacaciones/ValidacionVacaciones'
import ValidacionVacacionesManager from '@/views/vacaciones/ValidacionVacacionesManager'
import Empleados from '@/views/mantenimiento/Empleados'
import GestionPermisos from '@/views/permisos/GestionPermisos'
import EstadosProyecto from '@/views/mantenimiento/EstadosProyecto';
import SolicitudCambioCuentaBancaria from '@/views/solicitudes/SolicitudCambioCuentaBancaria.vue'
import SolicitudCambioDomicilio from "@/views/solicitudes/SolicitudCambioDomicilio";
import EstadosOferta from "@/views/mantenimiento/EstadosOferta";
import Compromisos from '@/views/mantenimiento/Compromisos'
import TipoProyecto from "@/views/mantenimiento/TipoProyecto"
import TipoActividad from "@/views/mantenimiento/TipoActividad"
import UnidadesEjecucion from '@/views/mantenimiento/UnidadesEjecucion.vue'
import ProbVentas from '@/views/mantenimiento/ProbVentas'
import Valores from '@/views/mantenimiento/Valores'
import Clientes from '@/views/mantenimiento/Clientes'
import Calendario from '@/views/mantenimiento/calendario/Calendario'
import Roles from '@/views/mantenimiento/Roles.vue'
import GestionProyectos from '@/views/proyectos/GestionProyectos'
import Alarmas from '@/views/mantenimiento/Alarmas'
import Compañia from '@/views/mantenimiento/Compania'
import EmpleadosManager from "@/views/mantenimiento/EmpleadosManager";
import EmpleadosEquipo from "@/views/mantenimiento/EmpleadosEquipo";
import PLEmpleadosEquipo from "@/views/mantenimiento/PLEmpleadosEquipo";
import PaginaEnDesarrollo from "@/components/PaginaEnDesarrollo";
import Proyecto from "@/views/proyectos/Proyecto";
import ConsultasFichajes from "@/views/fichaje/ConsultasFichajes";
import ConsultaHorasTotales from "@/views/fichaje/ConsultaHorasTotales";
import ConsultaRentabilidad from "@/views/proyectos/ConsultaRentabilidad"
import RentabilidadMensualIngresos from "../views/proyectos/RentabilidadMensualIngresos";
import ConsultaCalidad from "../views/proyectos/ConsultaCalidad";
import DescargaExcelCRM from '@/views/proyectos/DescargaExcelCRM.vue';
import GestionTarjetas from "@/views/fichaje/GestionTarjetas";
import DesgloseMensual from "@/views/fichaje/DesgloseMensual";
import ValidacionVacacionesRRHH from "@/views/vacaciones/ValidacionVacacionesRRHH";
import ConsultaVacacionesPasadas from "@/views/vacaciones/ConsultaVacacionesPasadas";
import ConsultaVacaciones from "@/views/vacaciones/ConsultaVacaciones"
import DashboardVacacionesManager from "@/views/vacaciones/DashboardVacacionesManager";
import SolicitudDiasSobreesfuerzo from "@/views/solicitudes/SolicitudDiasSobreesfuerzo";
import ValidacionDiasSobreesfuerzo from "@/views/solicitudes/ValidacionDiasSobreesfuerzo";
import ConsultaSobreesfuerzo from "@/views/solicitudes/ConsultaSobreesfuerzo"
import store from '@/store'
import AccesoDenegado from "@/views/mantenimiento/AccesoDenegado";
import lineasNegocio from '@/views/mantenimiento/LineasNegocio'
import { proyectoService } from '../services/proyectos/proyecto.service';
import MisFichajes from '@/views/fichaje/MisFichajes';

Vue.use(VueRouter)

function requireAuth(to, from, next) {
    if (!store.getters.token && localStorage.getItem('token')){
        sessionStorage.setItem('token', localStorage.getItem('token'));
        sessionStorage.setItem('user', localStorage.getItem('user'));
        next();
    }
    else if (!store.getters.token) {
        next('/')
    } else {
        next()
    }
}

function hasRole(requiredRoles) {
    const userRoles = JSON.parse(store.getters.user).roles.map(role => role.nombre);
    return requiredRoles.some(role => userRoles.includes(role));
}

function requireRoles(requiredRoles) {
    return (to, from, next) => {
        if (hasRole(requiredRoles)) {
            next();
        } else {
            next('/error/403');
        }
    }
}

const routes = [
    {
        path: '/',
        name: 'Login',
        component: Login
    },
    {
        path: '/intranet',
        name: 'Dashboard',
        component: Dashboard,
        beforeEnter: requireAuth,
        children: [
            {
                path: '/intranet/inicio',
                name: 'inicio',
                component: Home,
                props: true,
                meta: { requiresAuth: true }
            },
            {
                path: '/intranet/fichaje/misFichajes',
                name: 'misFichajes',
                component: MisFichajes,
                meta: { requiresAuth: true, title: i18n.t('menu.personalSpace.timeEntry') }
            },
            {
                path: '/intranet/ia/semanal',
                name: 'semanalIA',
                component: ImputacionActividadSemanal,
                beforeEnter: requireRoles(['ROLE_USER', 'ROLE_ADMIN', 'ROLE_COMUNICACION', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tWeeklyActivityReport') }
            },
            {
                path: '/intranet/ia/consulta/empleado',
                name: 'consultaEmpleado',
                component: ConsultaIAsEmpleado,
                beforeEnter: requireRoles(['ROLE_USER', 'ROLE_COMUNICACION', 'ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tConsultaEmpleado') }
            },
            {
                path: '/intranet/ia/consulta/:originView',
                name: 'consultaIAs',
                component: ConsultaIAs,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_COMUNICACION', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true }
            },
            {
                path: '/intranet/ia/validacion/:originView',
                name: 'validacionIAs',
                component: ValidacionIAs,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tValidacionIAs') }
            },
            {
                path: '/intranet/ia/administracion',
                name: 'administracion',
                component: AdministracionIAs,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tAdministracion') }
            },
            {
                path: '/intranet/ia/largoPlazo',
                name: 'largoPlazo',
                component: IAsLargoPlazo,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tLargoPlazo') }
            },
            {
                path: '/intranet/ia/consultaEstado',
                name: 'consultaEstado',
                component: ConsultaEstadoIAs,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tConsultaEstado') }
            },
            {
                path: '/intranet/ia/consultaEstadoValidacion',
                name: 'consultaEstadoValidacion',
                component: ConsultaEstadoValidacionIAs,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tConsultaEstadoValidacion') }
            },
            {
                path: '/intranet/ia/informeProductividad',
                name: 'informeProductividad',
                component: InformesProductividad,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tProductivityReport') }
            },
            {
                path: '/intranet/ia/IAsPasadas',
                name: 'iasPasadas',
                component: IAsPasadas,
                beforeEnter: requireRoles(['ROLE_USER', 'ROLE_ADMIN', 'ROLE_COMUNICACION', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tIAsPasadas') }
            },
            {
                path: '/intranet/ia/IAsPasadasEditar',
                name: 'iasPasadasEditar',
                component: IAsPasadasEditar,
                props: (route) => ({
                    ...route.params
                }),
                beforeEnter: requireRoles(['ROLE_USER', 'ROLE_ADMIN', 'ROLE_COMUNICACION', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tIAsPasadas') }
            },
            {
                path: '/intranet/vacaciones/SolicitudVacacionesEmpleado',
                name: 'solicitudVacacionesEmpleado',
                component: SolicitudVacaciones,
                beforeEnter: requireRoles(['ROLE_USER', 'ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tVacationRequest') }
            },
            // CRM
            {
                path: '/intranet/proyectos/descargaExcelCRM',
                name: 'descargaExcelCRM',
                component: DescargaExcelCRM,
                beforeEnter: requireRoles(['ROLE_USER', 'ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('downloadExcelCRM') }
            },
            //PERMISOS
            {
                path: '/intranet/permisos/SolicitudPermisos',
                name: 'solicitudPermisosEmpleado',
                component: SolicitudPermisos,
                beforeEnter: requireRoles(['ROLE_USER', 'ROLE_ADMIN', 'ROLE_COMUNICACION', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tPermissionRequest') }
            },
            {
                path: '/intranet/permisos/validacionPermisos/manager',
                name: 'validacionPermisos',
                component: ValidacionPermisos,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER']),
                meta: { requireAuth: true, title: i18n.t('tPermissionsValidation') }
            },
            {
                path: '/intranet/permisos/validacionPermisos/administraciónRRHH',
                name: 'validacionPermisosRRHH',
                component: ValidacionPermisosRRHH,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requireAuth: true, title: i18n.t('tPermissionsValidation') }
            },

            {
                path: '/intranet/mantenimiento/permisos',
                name: 'permisos',
                component: GestionPermisos,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requireAuth: true, title: i18n.t("tPermissionsManteinance") }
            },
            {
                path: '/intranet/vacaciones/SolicitudVacacionesAdmin',
                name: 'solicitudVacacionesAdmin',
                component: SolicitudVacacionesAdmin,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tVacationRequest') }
            },
            {
                path: '/intranet/vacaciones/consulta/consultasVacacionesResponsableTecnico',
                name: 'consultasVacacionesPL_Val',
                component: PaginaEnDesarrollo,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true }
            },
            {
                path: '/intranet/vacaciones/consulta/consultasVacacionesPasadas',
                name: 'consultasVacacionesPasadas',
                component: ConsultaVacacionesPasadas,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tConsultPastVacationDays') },
            },
            {
                path: '/intranet/vacaciones/consulta/:originView',
                name: 'consultaVacaciones',
                component: ConsultaVacaciones,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true }
            },
            {
                path: '/intranet/vacaciones/validacionVacaciones',
                name: 'validacionVacaciones',
                component: ValidacionVacaciones,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tHolidaysValidation') }
            },
            {
                path: '/intranet/vacaciones/validacionVacacionesManager',
                name: 'validacionVacacionesManager',
                component: ValidacionVacacionesManager,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tHolidaysValidationManager') }
            },
            {
                path: '/intranet/vacaciones/validacionVacacionesRRHH',
                name: 'validacionVacacionesRRHH',
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                component: ValidacionVacacionesRRHH,
                meta: { requiresAuth: true, title: i18n.t('tHolidaysValidationRRHH') }
            },
            {
                path: '/intranet/vacaciones/dashboardManager',
                name: 'dashboardManager',
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                component: DashboardVacacionesManager,
                meta: { requiresAuth: true, title: i18n.t('tHolidaysValidationRRHH') }
            },
            {
                path: '/intranet/solicitudes/modificacionCuentaBancaria',
                name: 'modificacionCuentaBancaria',
                component: SolicitudCambioCuentaBancaria,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_USER', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tNewBankAccount') }
            },
            {
                path: '/intranet/solicitudes/modificacionDomicilio',
                name: 'modificacionDomicilio',
                component: SolicitudCambioDomicilio,
                beforeEnter: requireRoles(['ROLE_USER', 'ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_VALIDADOR', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tAddressChange') }
            },
            {
                path: '/intranet/solicitudes/sobreesfuerzo/solicitudDiasSobreesfuerzo/:originView',
                name: 'solicitudSobreesfuerzo',
                component: SolicitudDiasSobreesfuerzo,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER']),
                meta: { requiresAuth: true, title: i18n.t('tOverexertionDays') }
            },
            {
                path: '/intranet/solicitudes/sobreesfuerzo/validacionDiasSobreesfuerzo',
                name: 'validacionSobreesfurzo',
                component: ValidacionDiasSobreesfuerzo,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tOverexertionDaysValidation') }
            },
            {
                path: '/intranet/solicitudes/sobreesfuerzo/consulta/:originView',
                name: 'consultaSobreesfuerzo',
                component: ConsultaSobreesfuerzo,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER']),
                meta: { requiresAuth: true }
            },
            {
                path: '/intranet/gestionProyectos/:originView/proyectos',
                name: 'proyectos',
                component: GestionProyectos,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tGestionProyectos') }
            },
            {
                path: '/intranet/gestionProyectos/proyecto/:originView/:id',
                name: 'proyecto',
                props: (route) => ({
                    ...route.params
                }),
                component: Proyecto,
                beforeEnter: async(to, from, next) => {
                    try{
                        const user = JSON.parse(store.getters.user);
                        const {idCiaEmpleado: userLogged, roles} = user; //Se declaran dos variables que extraen la propiedad con el mismo nombre en user. 
                                                                        //A idCiaEmpleado le damos el alias userLogged                                          
                        const idProyecto = to.params.id;
                        const rolesSet = new Set(roles.map(rol => rol.nombre)); 

                        //Primero comprobamos si el usuario es Admin o Director. En caso positivo, se ejecuta next() y se salta el resto de código
                        if(rolesSet.has('ROLE_ADMIN') || rolesSet.has('ROLE_DIRECTOR')){
                            console.log("Entra como Admin o Director")
                            return next();
                        }
                        
                        //Si no es Admin o Director, recuperamos la información del Proyecto para comparar por Responsables asignados y Roles.
                        const proyectoInfo = await proyectoService.retrieveProjectInfo(idProyecto,userLogged);
                        const {idCiaRC, idCiaRT} = proyectoInfo.data.proyecto;

                        console.log(proyectoInfo);
                    
                        if(userLogged==idCiaRC && rolesSet.has('ROLE_RESP_COMERCIAL')){
                            console.log("Entra como RC")
                            return next();
                        }
                        
                        if(userLogged==idCiaRT && rolesSet.has('ROLE_JEFE_PROYECTO')){
                            console.log("Entra como PL")
                            return next();
                        }

                        const tam = await proyectoService.tamEntradaProyectos(proyectoInfo.data.proyecto.idCliente, userLogged);
                        if(tam.data){
                            console.log("Entra como TAM");
                            return next();
                        }

                        return next('/error/403');
                    }catch(error){
                        console.warn("Error: ", error);
                        return next('/error/403');
                    }  
                },
                meta: { requiresAuth: true, title: i18n.t('tGestionProyectosProyecto') }
            },
            {
                path: '/intranet/gestionProyectos/proyecto/',
                name: 'proyectoNew',
                component: Proyecto,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tGestionProyectosProyecto') }
            },
            {
                path: '/intranet/gestionProyectos/:originView',
                name: 'consultaRentabilidad',
                component: ConsultaRentabilidad,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true }
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultasProyectosPmTamRentabilidad',
                name: 'consultasProyectosPmTamRentabilidad',
                component: PaginaEnDesarrollo,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('') }
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultaRentabilidad',
                name: 'consultaRentabilidadMensualIngresos',
                component: RentabilidadMensualIngresos,
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_DIRECTOR', 'ROLE_RESP_COMERCIAL', 'ROLE_JEFE_PROYECTO']),
                meta: { requiresAuth: true, title: i18n.t('tMonthlyIncomeDistribution') }
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultasProyectosCalidad',
                name: 'consultasProyectosCalidad',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: ConsultaCalidad,
                meta: { requiresAuth: true, title: i18n.t('tQuality') }
            },
            {
                path: '/intranet/comunicacion/videos',
                name: 'videos',
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_COMUNICACION']),
                component: Videos,
                meta: { requiresAuth: true, title: i18n.t('tVideos') }
            },
            {
                path: '/intranet/comunicacion/documentos',
                name: 'documentos',
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_COMUNICACION']),
                component: Documentos,
                meta: { requiresAuth: true, title: i18n.t('tDocuments') }
            },
            {
                path: '/intranet/mantenimiento/alarmas',
                name: 'alarmas',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: Alarmas,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoAlarmas') }
            },
            {
                path: '/intranet/mantenimiento/compañia',
                name: 'compañia',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: Compañia,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoCompañia') }
            },
            {
                path: '/intranet/mantenimiento/puestos',
                name: 'puestos',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: Puestos,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoPuestos') }
            },
            {
                path: '/intranet/mantenimiento/calendario',
                name: 'calendario',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: Calendario,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoCalendario') }
            },
            {
                path: '/intranet/mantenimiento/roles',
                name: 'roles',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: Roles,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoRoles') }
            },
            {
                path: '/intranet/mantenimiento/clientes',
                name: 'clientes',
                beforeEnter: requireRoles(['ROLE_ADMIN', 'ROLE_RESP_COMERCIAL']),
                component: Clientes,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoClientes') }
            },
            {
                path: '/intranet/mantenimiento/sectores',
                name: 'sectores',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: Sectores,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoSectores') }
            },
            {
                path: '/intranet/mantenimiento/compromisos',
                name: 'compromisos',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: Compromisos,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoCompromisos') }
            },
            {
                path: '/intranet/mantenimiento/tipoActividad',
                name: 'tipoActividad',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: TipoActividad,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoTipoActividad') }
            },
            {
                path: '/intranet/mantenimiento/contactos',
                name: 'contactos',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: Contactos,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoContactos') }
            },
            {
                path: '/intranet/mantenimiento/tipoCliente',
                name: 'tipoCliente',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: TipoCliente,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoTipoCliente') }
            },
            {
                path: '/intranet/mantenimiento/empleado',
                name: 'empleado',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: Empleados,
                meta: { requiresAuth: true, title: i18n.t('tEmployeesMaintenance') }
            },
            {
                path: '/intranet/mantenimiento/tipoDesarrollo',
                name: 'tipoDesarrollo',
                component: TiposDesarrollo,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoTipoDesarrollo') }
            },
            {
                path: '/intranet/mantenimiento/empleadosDeManager',
                name: 'empleadosDeManager',
                component: EmpleadosManager,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoEmpleadosManager') }
            },
            {
                path: '/intranet/mantenimiento/empleadosEquipo',
                name: 'EmpleadosEquipo',
                component: EmpleadosEquipo,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoEmpleadosEquipo')}
            },
            {
                path: '/intranet/mantenimiento/plEmpleadosEquipo',
                name: 'PLEmpleadosEquipo',
                component: PLEmpleadosEquipo,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoPLEmpleadosEquipo')}
            },
            {
                path: '/intranet/mantenimiento/tipoProyecto',
                name: 'tipoProyecto',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: TipoProyecto,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoTipoProyecto') }
            },
            {
                path: '/intranet/mantenimiento/estadosOferta',
                name: 'estadosOferta',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: EstadosOferta,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoEstadosOferta') }
            },
            {
                path: '/intranet/mantenimiento/unidadesEjecucion',
                name: 'unidadesEjecucion',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: UnidadesEjecucion,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoUnidadesEjecucion') }
            },
            {
                path: '/intranet/mantenimiento/lineasNegocio',
                name: 'lineasNegocio',
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                component: lineasNegocio,
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoLineasNegocio') }
            },
            {
                path: '/intranet/mantenimiento/estadosProyecto',
                name: 'estadosProyecto',
                component: EstadosProyecto,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoEstadosProyecto') }
            },
            {
                path: '/intranet/mantenimiento/valores',
                name: 'valores',
                component: Valores,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoValores') }
            },
            {
                path: '/intranet/mantenimiento/probabilidadesVenta',
                name: 'probabilidadesVenta',
                component: ProbVentas,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tMantenimientoProbabilidadesVenta') }
            },
            {
                path: '/intranet/fichaje/fichajes',
                name: 'fichajes',
                component: ConsultasFichajes,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tConsultaFichajes') }
            },
            {
                path: '/intranet/fichaje/horasTotales',
                name: 'horasTotales',
                component: ConsultaHorasTotales,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tConsultTotalHours') }
            },
            {
                path: '/intranet/fichaje/tarjetas',
                name: 'tarjetas',
                component: GestionTarjetas,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tGestionTarjetas') }
            },
            {
                path: '/intranet/fichaje/desgloseMensual',
                name: 'desgloseMensual',
                component: DesgloseMensual,
                beforeEnter: requireRoles(['ROLE_ADMIN']),
                meta: { requiresAuth: true, title: i18n.t('tMonthlyBreakdown') }
            },
            {
                path: '/error/403',
                name: 'accesoDenegado',
                component: AccesoDenegado,
                beforeEnter: requireAuth,
                meta: { requiresAuth: true }
            },
        ]
    },
];

const router = new VueRouter({
    routes
});

router.beforeEach((to, from, next) => {
    window.scrollTo(0, 0); // Desplaza la ventana a la parte superior

    const token = localStorage.getItem('token');
    const user = localStorage.getItem('user');

    // Si hay un token y el usuario está intentando ir a la página de login, redirigir a /intranet/inicio
    if (token && !sessionStorage.getItem('token') && user && !sessionStorage.getItem('user')){
        sessionStorage.setItem('token', token);
        sessionStorage.setItem('user', user);
        localStorage.setItem('reload', 'true');
    }
    if (token && to.path === '/') {
        next('/intranet/inicio');
    } 
    // Si la ruta requiere autenticación y no hay token
    else if (to.matched.some(record => record.meta.requiresAuth) && (!token || !user)) {
        next({
            path: '/',
            query: { redirect: to.fullPath }
        });
    } 
    // Permitir navegación
    else {
        next();
        sessionStorage.setItem('token', localStorage.getItem('token'));
        sessionStorage.setItem('user', user);
        if (localStorage.getItem('reload')){
            localStorage.removeItem('reload');
            location.reload();
        }
    }
});

export default router;

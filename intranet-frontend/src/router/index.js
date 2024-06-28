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
import LineasNegocio from '@/views/mantenimiento/LineasNegocio.vue'
import ProbVentas from '@/views/mantenimiento/ProbVentas'
import Valores from '@/views/mantenimiento/Valores'
import Clientes from '@/views/mantenimiento/Clientes'
import Rentabilidad from '@/views/mantenimiento/Rentabilidad'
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

Vue.use(VueRouter)

function requireAuth (to, from, next){
    if(!store.getters.token){
       next('/')
    }else{
        next()
    }
}

function isAdmin(){
    return JSON.parse(store.getters.user).roles.find(rol => rol.idRol === 1) !== undefined;
}

function isComunicacion(){
    return JSON.parse(store.getters.user).roles.find(rol => rol.idRol === 3) !== undefined;
}

function requireAdmin (to, from, next){
    if (!isAdmin()) {
        next('/error/403')
    }else{
        next()
    }
}

function requireComunicacion (to, from, next){
    if (!isComunicacion()) {
        next('/error/403')
    }else{
        next()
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
                meta: {requiresAuth: true}
            },
            {
                path: '/intranet/ia/semanal',
                name: 'semanalIA',
                component: ImputacionActividadSemanal,
                meta: {requiresAuth: true, title: i18n.t('tWeeklyActivityReport')}
            },
            {
                path: '/intranet/ia/consulta/empleado',
                name: 'consultaEmpleado',
                component: ConsultaIAsEmpleado,
                meta: {requiresAuth: true, title: i18n.t('tConsultaEmpleado')}
            },
            {
                path: '/intranet/ia/consulta/:originView',
                name: 'consultaIAs',
                component: ConsultaIAs,
                meta: {requiresAuth: true}
            },
            {
                path: '/intranet/ia/validacion/:originView',
                name: 'validacionIAs',
                component: ValidacionIAs,
                meta: {requiresAuth: true, title: i18n.t('tValidacionIAs')}
            },
            {
                path: '/intranet/ia/administracion',
                name: 'administracion',
                component: AdministracionIAs,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tAdministracion')}
            },
            {
                path: '/intranet/ia/largoPlazo',
                name: 'largoPlazo',
                component: IAsLargoPlazo,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tLargoPlazo')}
            },
            {
                path: '/intranet/ia/consultaEstado',
                name: 'consultaEstado',
                component: ConsultaEstadoIAs,
                meta: {requiresAuth: true, title: i18n.t('tConsultaEstado')}
            },
            {
                path: '/intranet/ia/consultaEstadoValidacion',
                name: 'consultaEstadoValidacion',
                component: ConsultaEstadoValidacionIAs,
                meta: {requiresAuth: true, title: i18n.t('tConsultaEstadoValidacion')}
            },
            {
                path: '/intranet/ia/informeProductividad',
                name: 'informeProductividad',
                component: InformesProductividad,
                meta: {requiresAuth: true, title: i18n.t('tProductivityReport')}
            },
            {
                path: '/intranet/ia/IAsPasadas',
                name: 'iasPasadas',
                component: IAsPasadas,
                meta: {requiresAuth: true, title: i18n.t('tIAsPasadas')}
            },
            {
                path: '/intranet/ia/IAsPasadasEditar',
                name: 'iasPasadasEditar',
                component: IAsPasadasEditar,
                props: (route) => ({
                    ...route.params
                }),
                meta: {requiresAuth: true, title: i18n.t('tIAsPasadas')}
            },
            {
                path: '/intranet/vacaciones/SolicitudVacacionesEmpleado',
                name: 'solicitudVacacionesEmpleado',
                component: SolicitudVacaciones,
                meta: {requiresAuth: true, title: i18n.t('tVacationRequest')}
            },
            //PERMISOS
            {
                path:'/intranet/permisos/SolicitudPermisos',
                name:'solicitudPermisosEmpleado',
                component:SolicitudPermisos,
                meta:{requiresAuth:true,title:i18n.t('tPermissionRequest')}
            },
            {
                path:'/intranet/permisos/validacionPermisos/manager',
                name:'validacionPermisos',
                component: ValidacionPermisos,
                meta:{requireAuth:true,title:i18n.t('tPermissionsValidation')}
            },
            {
                path:'/intranet/permisos/validacionPermisos/administraciónRRHH',
                name:'validacionPermisosRRHH',
                component: ValidacionPermisosRRHH,
                meta:{requireAuth:true,title:i18n.t('tPermissionsValidation')}
            },

            {
                path:'/intranet/mantenimiento/permisos',
                name:'permisos',
                beforeEnter: requireAdmin,
                component: GestionPermisos,
                meta:{requireAuth:true,title:i18n.t("tPermissionsManteinance")}  
            },
            {
                path: '/intranet/vacaciones/SolicitudVacacionesAdmin',
                name: 'solicitudVacacionesAdmin',
                component: SolicitudVacacionesAdmin,
                meta: {requiresAuth: true, title: i18n.t('tVacationRequest')}
            },
            {
                path: '/intranet/vacaciones/consulta/consultasVacacionesResponsableTecnico',
                name: 'consultasVacacionesPL_Val',
                component: PaginaEnDesarrollo,
                meta: {requiresAuth: true}
            },
            {
                path: '/intranet/vacaciones/consulta/consultasVacacionesPasadas',
                name: 'consultasVacacionesPasadas',
                component: ConsultaVacacionesPasadas,
                meta: {requiresAuth: true, title: i18n.t('tConsultPastVacationDays')},
            },
            {
                path: '/intranet/vacaciones/consulta/:originView',
                name: 'consultaVacaciones',
                component: ConsultaVacaciones,
                meta: {requiresAuth: true}
            },
            {
                path: '/intranet/vacaciones/validacionVacaciones',
                name: 'validacionVacaciones',
                component: ValidacionVacaciones,
                meta: {requiresAuth: true, title: i18n.t('tHolidaysValidation')}
            },
            {
                path: '/intranet/vacaciones/validacionVacacionesManager',
                name: 'validacionVacacionesManager',
                component: ValidacionVacacionesManager,
                meta: {requiresAuth: true, title: i18n.t('tHolidaysValidationManager')}
            },
            {
                path: '/intranet/vacaciones/validacionVacacionesRRHH',
                name: 'validacionVacacionesRRHH',
                beforeEnter: requireAdmin,
                component: ValidacionVacacionesRRHH,
                meta: {requiresAuth: true, title: i18n.t('tHolidaysValidationRRHH')}
            },
            
            {
                path: '/intranet/vacaciones/dashboardManager',
                name: 'dashboardManager',
                beforeEnter: requireAdmin,
                component: DashboardVacacionesManager,
                meta: {requiresAuth: true, title: i18n.t('tHolidaysValidationRRHH')}
            },
            {
                path: '/intranet/solicitudes/modificacionCuentaBancaria',
                name: 'modificacionCuentaBancaria',
                component: SolicitudCambioCuentaBancaria,
                meta: {requiresAuth: true, title: i18n.t('tNewBankAccount')}
            },
            {
                path: '/intranet/solicitudes/modificacionDomicilio',
                name: 'modificacionDomicilio',
                component: SolicitudCambioDomicilio,
                meta: {requiresAuth: true, title: i18n.t('tAddressChange')}
            },
            {
                path: '/intranet/solicitudes/sobreesfuerzo/solicitudDiasSobreesfuerzo/:originView',
                name: 'solicitudSobreesfuerzo',
                component: SolicitudDiasSobreesfuerzo,
                meta: {requiresAuth: true, title: i18n.t('tOverexertionDays')}
            },
            {
                path: '/intranet/solicitudes/sobreesfuerzo/validacionDiasSobreesfuerzo',
                name: 'validacionSobreesfurzo',
                component: ValidacionDiasSobreesfuerzo,
                meta: {requiresAuth: true, title: i18n.t('tOverexertionDaysValidation')}
            },
            {
                path: '/intranet/solicitudes/sobreesfuerzo/consulta/:originView',
                name: 'consultaSobreesfuerzo',
                component: ConsultaSobreesfuerzo,
                meta: {requiresAuth: true}
            },
            {
                path: '/intranet/gestionProyectos/:originView/proyectos',
                name: 'proyectos',
                component: GestionProyectos,
                meta: {requiresAuth: true, title: i18n.t('tGestionProyectos')}
            },
            
            // {
            //     path: '/intranet/gestionProyectos/proyecto/:id/:rent',
            //     name: 'proyecto',
            //     component: Proyecto,
            //     meta: {requiresAuth: true, title: i18n.t('tGestionProyectosProyecto')}
            // },
            {
                path: '/intranet/gestionProyectos/proyecto/:originView/:id',
                name: 'proyecto',
                props: (route) => ({
                    ...route.params
                }),
                component: Proyecto,
                meta: {requiresAuth: true, title: i18n.t('tGestionProyectosProyecto')}
            },
            {
                path: '/intranet/gestionProyectos/proyecto/',
                name: 'proyectoNew',
                component: Proyecto,
                meta: {requiresAuth: true, title: i18n.t('tGestionProyectosProyecto')}
            },
            {
                path: '/intranet/gestionProyectos/:originView',
                name: 'consultaRentabilidad',
                component: ConsultaRentabilidad,
                meta: {requiresAuth: true}
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultasProyectosPmTamRentabilidad',
                name: 'consultasProyectosPmTamRentabilidad',
                component: PaginaEnDesarrollo,
                meta: {requiresAuth: true, title: i18n.t('')}
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultaRentabilidad',
                name: 'consultaRentabilidadMensualIngresos',
                component: RentabilidadMensualIngresos,
                meta: {requiresAuth: true, title: i18n.t('tMonthlyIncomeDistribution')}
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultasProyectosCalidad',
                name: 'consultasProyectosCalidad',
                beforeEnter: requireAdmin,
                component: ConsultaCalidad,
                meta: {requiresAuth: true, title: i18n.t('tQuality')}
            },
            {
                path: '/intranet/comunicacion/videos',
                name: 'videos',
                beforeEnter: (requireAdmin,requireComunicacion),
                component: Videos,
                meta: {requiresAuth: true, title: i18n.t('tVideos')}
            },
            {
                path: '/intranet/comunicacion/documentos',
                name: 'documentos',
                beforeEnter: (requireAdmin,requireComunicacion),
                component: Documentos,
                meta: {requiresAuth: true, title: i18n.t('tDocuments')}
            },
            {
                path: '/intranet/mantenimiento/alarmas',
                name: 'alarmas',
                beforeEnter: requireAdmin,
                component: Alarmas,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoAlarmas')}
            },
            {
                path: '/intranet/mantenimiento/compañia',
                name: 'compañia',
                beforeEnter: requireAdmin,
                component: Compañia,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoCompañia')}
            },
            {
                path: '/intranet/mantenimiento/puestos',
                name: 'puestos',
                beforeEnter: requireAdmin,
                component: Puestos,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoPuestos')}
            },
            {
                path: '/intranet/mantenimiento/calendario',
                name: 'calendario',
                beforeEnter: requireAdmin,
                component: Calendario,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoCalendario')}
            },
            {
                path: '/intranet/mantenimiento/roles',
                name: 'roles',
                beforeEnter: requireAdmin,
                component: Roles,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoRoles')}
            },
            {
                path: '/intranet/mantenimiento/clientes',
                name: 'clientes',
                beforeEnter: requireAdmin,
                component: Clientes,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoClientes')}
            },
            {
                path: '/intranet/mantenimiento/rentabilidad',
                name: 'rentabilidad',
                beforeEnter: requireAdmin,
                component: Rentabilidad,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoRentabilidad')}
            },
            {
                path: '/intranet/mantenimiento/sectores',
                name: 'sectores',
                beforeEnter: requireAdmin,
                component: Sectores,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoSectores')}
            },
            {
                path: '/intranet/mantenimiento/compromisos',
                name: 'compromisos',
                beforeEnter: requireAdmin,
                component: Compromisos,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoCompromisos')}
            },
            {
                path: '/intranet/mantenimiento/tipoActividad',
                name: 'tipoActividad',
                beforeEnter: requireAdmin,
                component: TipoActividad,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoTipoActividad')}
            },
            {
                path: '/intranet/mantenimiento/contactos',
                name: 'contactos',
                beforeEnter: requireAdmin,
                component: Contactos,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoContactos')}
            },
            {
                path: '/intranet/mantenimiento/tipoCliente',
                name: 'tipoCliente',
                beforeEnter: requireAdmin,
                component: TipoCliente,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoTipoCliente')}
            },
            {
                path: '/intranet/mantenimiento/empleado',
                name: 'empleado',
                beforeEnter: requireAdmin,
                component: Empleados,
                meta: {requiresAuth: true, title: i18n.t('tEmployeesMaintenance')}
            },
            {
                path: '/intranet/mantenimiento/tipoDesarrollo',
                name: 'tipoDesarrollo',
                component: TiposDesarrollo,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoTipoDesarrollo')}
            },
            {
                path: '/intranet/mantenimiento/empleadosDeManager',
                name: 'empleadosDeManager',
                component: EmpleadosManager,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoEmpleadosManager')}
            },
            {
                path: '/intranet/mantenimiento/empleadosEquipo',
                name: 'EmpleadosEquipo',
                component: EmpleadosEquipo,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoEmpleadosEquipo')}
            },
            {
                path: '/intranet/mantenimiento/plEmpleadosEquipo',
                name: 'PLEmpleadosEquipo',
                component: PLEmpleadosEquipo,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoPLEmpleadosEquipo')}
            },
            {
                path: '/intranet/mantenimiento/tipoProyecto',
                name: 'tipoProyecto',
                beforeEnter: requireAdmin,
                component: TipoProyecto,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoTipoProyecto')}
            },
            {
                path: '/intranet/mantenimiento/estadosOferta',
                name: 'estadosOferta',
                beforeEnter: requireAdmin,
                component: EstadosOferta,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoEstadosOferta')}
            },
            {
                path: '/intranet/mantenimiento/unidadesEjecucion',
                name: 'unidadesEjecucion',
                beforeEnter: requireAdmin,
                component: UnidadesEjecucion,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoUnidadesEjecucion')}
            },
            {
                path: '/intranet/mantenimiento/lineasNegocio',
                name: 'lineasNegocio',
                beforeEnter: requireAdmin,
                component: lineasNegocio,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoLineasNegocio')}
            },
            {
                path: '/intranet/mantenimiento/estadosProyecto',
                name: 'estadosProyecto',
                component: EstadosProyecto,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoEstadosProyecto')}
            },
            {
                path: '/intranet/mantenimiento/valores',
                name: 'valores',
                component: Valores,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoValores')}
            },
            {
                path: '/intranet/mantenimiento/probabilidadesVenta',
                name: 'probabilidadesVenta',
                component: ProbVentas,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoProbabilidadesVenta')}
            },
            {
                path: '/intranet/fichaje/fichajes',
                name: 'fichajes',
                component: ConsultasFichajes,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tConsultaFichajes')}
            },
            {
                path: '/intranet/fichaje/horasTotales',
                name: 'horasTotales',
                component: ConsultaHorasTotales,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tConsultTotalHours')}
            },
            {
                path: '/intranet/fichaje/tarjetas',
                name: 'tarjetas',
                component: GestionTarjetas,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tGestionTarjetas')}
            },
            {
                path: '/intranet/fichaje/desgloseMensual',
                name: 'desgloseMensual',
                component: DesgloseMensual,
                beforeEnter: requireAdmin,
                meta: {requiresAuth: true, title: i18n.t('tMonthlyBreakdown')}
            },
            {
                path: '/error/403',
                name: 'accesoDenegado',
                component: AccesoDenegado,
                beforeEnter: requireAuth,
                meta: {requiresAuth: true}
            },
        ]
    },

]

const router = new VueRouter({
    routes
})

router.beforeEach((to, from, next) => {
    window.scrollTo(0, 0)
    if (to.matched.some((record) => record.meta.requiresAuth)) {
        if (!sessionStorage.getItem('token')) {
            next({
              path: '/',
              query: {redirect: to.fullPath}
            })
        } else {
            next()
        }
    } else {
        next()
    }
})

export default router
import {i18n} from '@/plugins/i18n'
import Vue from 'vue'
import VueRouter from 'vue-router'
import Dashboard from '@/layouts/Dashboard'
import Login from '../layouts/Login'
import Home from '@/views/home/home'
import AdministracionIAs from "@/views/ia/AdministracionIAs";
import ConsultaIAsAdmin from "@/views/ia/ConsultaIAsAdmin";
import ConsultaIAsDirector from "@/views/ia/ConsultaIAsDirector";
import ConsultaIAsEmpleado from "@/views/ia/ConsultaIAsEmpleado";
import ConsultaEstadoIAs from "@/views/ia/ConsultaEstadoIAs";
import ConsultaEstadoValidacionIAs from "@/views/ia/ConsultaEstadoValidacionIAs";
import ConsultaIAsManager from "@/views/ia/ConsultaIAsManager";
import ConsultaIAsPL from "@/views/ia/ConsultaIAsPL";
import ConsultaIAsRC from "@/views/ia/ConsultaIAsRC";
import ConsultaIAsValidador from "@/views/ia/ConsultaIAsValidador";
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
import SolicitudVacacionesAdmin from '@/views/vacaciones/SolicitudVacacionesAdmin'
import ValidacionVacaciones from '@/views/vacaciones/ValidacionVacaciones'
import ValidacionVacacionesManager from '@/views/vacaciones/ValidacionVacacionesManager'
import Empleados from '@/views/mantenimiento/Empleados'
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
import EmpleadosManager from "@/views/mantenimiento/EmpleadosManager";
import PaginaEnDesarrollo from "@/components/PaginaEnDesarrollo";
import Proyecto from "@/views/proyectos/Proyecto";
import FichajesOnline from "@/views/fichaje/FichajesOnline";
import ConsultasFichajes from "@/views/fichaje/ConsultasFichajes";
import ConsultaHorasTotales from "@/views/fichaje/ConsultaHorasTotales";
import ConsultaRentabilidadAdmin from "@/views/proyectos/ConsultaRentabilidadAdmin";
import ConsultaRentabilidadRC from "../views/proyectos/ConsultaRentabilidadRC";
import ConsultaRentabilidadRT from "../views/proyectos/ConsultaRentabilidadRT";
import RentabilidadMensualIngresos from "../views/proyectos/RentabilidadMensualIngresos";
import ConsultaCalidad from "../views/proyectos/ConsultaCalidad";
import GestionTarjetas from "@/views/fichaje/GestionTarjetas";
import DesgloseMensual from "@/views/fichaje/DesgloseMensual";
import ValidacionVacacionesRRHH from "@/views/vacaciones/ValidacionVacacionesRRHH";
import ConsultaVacacionesAdmin from "@/views/vacaciones/ConsultaVacacionesAdmin";
import ConsultaVacacionesDirector from "@/views/vacaciones/ConsultaVacacionesDirector";
import ConsultaVacacionesManager from "@/views/vacaciones/ConsultaVacacionesManager";
import ConsultaVacacionesPasadas from "@/views/vacaciones/ConsultaVacacionesPasadas";
import ConsultaVacacionesRT from "@/views/vacaciones/ConsultaVacacionesRT";
import SolicitudDiasSobreesfuerzo from "@/views/solicitudes/SolicitudDiasSobreesfuerzo";
import ValidacionDiasSobreesfuerzo from "@/views/solicitudes/ValidacionDiasSobreesfuerzo";
import ConsultaRentabilidadDirector from "@/views/proyectos/ConsultaRentabilidadDirector";
import ConsultaSobreesfuerzo from "@/views/solicitudes/ConsultaSobreesfuerzo";

Vue.use(VueRouter)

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
    children: [
      {
        path: '/intranet/inicio',
        name: 'inicio',
        component: Home,
        meta: { requiresAuth: true }
      },
      {
        path: '/intranet/ia/semanal',
        name: 'semanalIA',
        component: ImputacionActividadSemanal,
        meta: { requiresAuth: true, title: i18n.t('tWeeklyActivityReport') }
      },
      {
        path: '/intranet/ia/consulta/empleado',
        name: 'consultaEmpleado',
        component: ConsultaIAsEmpleado,
        meta: { requiresAuth: true, title: i18n.t('tConsultaEmpleado') }
      },
      {
        path: '/intranet/ia/consulta/manager',
        name: 'consultaManager',
        component: ConsultaIAsManager,
        meta: { requiresAuth: true, title: i18n.t('tConsultaManager') }
      },
      {
        path: '/intranet/ia/consulta/responsable_comercial',
        name: 'consultaRC',
        component: ConsultaIAsRC,
        meta: { requiresAuth: true, title: i18n.t('tConsultaRC') }
      },
      {
        path: '/intranet/ia/consulta/responsable_tecnico',
        name: 'consultaPL',
        component: ConsultaIAsPL,
        meta: { requiresAuth: true, title: i18n.t('tConsultaPL') }
      },
      {
        path: '/intranet/ia/consulta/validador',
        name: 'consultaValidador',
        component: ConsultaIAsValidador,
        meta: { requiresAuth: true, title: i18n.t('tConsultaValidador') }
      },
      {
        path: '/intranet/ia/consulta/director',
        name: 'consultaDirector',
        component: ConsultaIAsDirector,
        meta: { requiresAuth: true, title: i18n.t('tConsultaDirector') }
      },
      {
        path: '/intranet/ia/consulta/administracion',
        name: 'consultaAdmin',
        component: ConsultaIAsAdmin,
        meta: { requiresAuth: true, title: i18n.t('tConsultaAdmin') }
      },
      {
        path: '/intranet/ia/validacion',
        name: 'validacionIAs',
        component: ValidacionIAs,
        meta: { requiresAuth: true, title: i18n.t('tValidacionIAs') }
      },
      // {
      //   path: '/intranet/ia/validacionManager',
      //   name: 'validacionManager',
      //   component: PaginaEnDesarrollo,
      //   meta: { requiresAuth: true }
      // },
      {
        path: '/intranet/ia/administracion',
        name: 'administracion',
        component: AdministracionIAs,
        meta: { requiresAuth: true, title: i18n.t('tAdministracion') }
      },
      {
        path: '/intranet/ia/largoPlazo',
        name: 'largoPlazo',
        component: IAsLargoPlazo,
        meta: { requiresAuth: true, title: i18n.t('tLargoPlazo') }
      },
      {
        path: '/intranet/ia/consultaEstado',
        name: 'consultaEstado',
        component: ConsultaEstadoIAs,
        meta: { requiresAuth: true, title: i18n.t('tConsultaEstado') }
      },
      {
        path: '/intranet/ia/consultaEstadoValidacion',
        name: 'consultaEstadoValidacion',
        component: ConsultaEstadoValidacionIAs,
        meta: { requiresAuth: true, title: i18n.t('tConsultaEstadoValidacion') }
      },
      {
        path: '/intranet/ia/informeProductividad',
        name: 'informeProductividad',
        component: InformesProductividad,
        meta: { requiresAuth: true, title: i18n.t('tProductivityReport') }
      },
      {
        path: '/intranet/ia/IAsPasadas',
        name: 'iasPasadas',
        component: IAsPasadas,
        meta: { requiresAuth: true, title: i18n.t('tIAsPasadas') }
      },
      {
        path: '/intranet/ia/IAsPasadasEditar',
        name: 'iasPasadasEditar',
        component: IAsPasadasEditar,
        props: (route) => ({
          ...route.params
        }),
        meta: { requiresAuth: true, title: i18n.t('tIAsPasadas') }
      },
      {
        path: '/intranet/vacaciones/SolicitudVacacionesEmpleado',
        name: 'solicitudVacacionesEmpleado',
        component: SolicitudVacaciones,
        meta: { requiresAuth: true, title: i18n.t('tVacationRequest') }
      },
      {
        path: '/intranet/vacaciones/SolicitudVacacionesAdmin',
        name: 'solicitudVacacionesAdmin',
        component: SolicitudVacacionesAdmin,
        meta: { requiresAuth: true, title: i18n.t('tVacationRequest') }
      },
      {
        path: '/intranet/vacaciones/consultaVacacionesAdmin',
        name: 'consultaVacacionesAdmin',
        component: ConsultaVacacionesAdmin,
        meta: { requiresAuth: true,title: i18n.t('tConsultAdminVacations')}
      },
      {
        path: '/intranet/vacaciones/consulta/consultaVacacionesDirector',
        name: 'consultaVacacionesDirector',
        component: ConsultaVacacionesDirector,
        meta: { requiresAuth: true ,title: i18n.t('tConsultDirectorVacations')}
      },
      {
        path: '/intranet/vacaciones/consulta/consultasVacacionesManager',
        name: 'consultasVacacionesManager',
        component: ConsultaVacacionesManager,
        meta: { requiresAuth: true ,title: i18n.t('tConsultManagerVacations')}
      },
      {
        path: '/intranet/vacaciones/consulta/consultasVacacionesResponsableTecnico',
        name: 'consultasVacacionesPL_Val',
        component: PaginaEnDesarrollo,
        meta: { requiresAuth: true }
      },
      {
        path: '/intranet/vacaciones/consulta/consultasVacacionesPasadas',
        name: 'consultasVacacionesPasadas',
        component: ConsultaVacacionesPasadas,
        meta: {requiresAuth: true, title: i18n.t('tConsultPastVacationDays')},
      },
      {
        path: '/intranet/vacaciones/consulta/consultaVacacionesRT',
        name: 'consultaVacacionesRT',
        component: ConsultaVacacionesRT,
        meta: { requiresAuth: true, title: i18n.t('tConsultRtVacations') }
      },
      {
        path: '/intranet/vacaciones/validacionVacaciones',
        name: 'validacionVacaciones',
        component: ValidacionVacaciones,
        meta: { requiresAuth: true, title: i18n.t('tHolidaysValidation')  }
      },
      {
        path: '/intranet/vacaciones/validacionVacacionesManager',
        name: 'validacionVacacionesManager',
        component: ValidacionVacacionesManager,
        meta: { requiresAuth: true, title: i18n.t('tHolidaysValidationManager')  }
      },
      {
        path: '/intranet/vacaciones/validacionVacacionesRRHH',
        name: 'validacionVacacionesRRHH',
        component: ValidacionVacacionesRRHH,
        meta: { requiresAuth: true, title: i18n.t('tHolidaysValidationRRHH')  }
      },
      {
        path: '/intranet/solicitudes/modificacionCuentaBancaria',
        name: 'modificacionCuentaBancaria',
        component: SolicitudCambioCuentaBancaria,
        meta: { requiresAuth: true , title: i18n.t('tNewBankAccount')}
      },
      {
        path: '/intranet/solicitudes/modificacionDomicilio',
        name: 'modificacionDomicilio',
        component: SolicitudCambioDomicilio,
        meta: { requiresAuth: true, title: i18n.t('tAddressChange')  }
      },
      {
        path: '/intranet/solicitudes/sobreesfuerzo/solicitudDiasSobreesfuerzo',
        name: 'solicitudDiasSobreesfurzo',
        component: SolicitudSobreesfuerzo,
        meta: { requiresAuth: true }
      },
      {
        path: '/intranet/solicitudes/sobreesfuerzo/validacionDiasSobreesfuerzo',
        name: 'validacionSobreesfurzo',
        component: ValidacionDiasSobreesfuerzo,
        meta: { requiresAuth: true, title: i18n.t('tOverexertionDaysValidation') }
      },
      {
        path: '/intranet/gestionProyectos/proyectos',
        name: 'proyectos',
        component: GestionProyectos,
        meta: { requiresAuth: true, title: i18n.t('tGestionProyectos')  }
      },
      {
        path: '/intranet/gestionProyectos/proyecto/:id/:rent',
        name: 'proyecto',
        component: Proyecto,
        meta: { requiresAuth: true, title: i18n.t('tGestionProyectosProyecto')  }
      },
      {
        path: '/intranet/gestionProyectos/proyecto/:id',
        name: 'proyecto',
        component: Proyecto,
        meta: { requiresAuth: true, title: i18n.t('tGestionProyectosProyecto')  }
      },
      {
        path: '/intranet/gestionProyectos/proyecto/',
        name: 'proyectoNew',
        component: Proyecto,
        meta: { requiresAuth: true, title: i18n.t('tGestionProyectosProyecto')  }
      },
      {
        path: '/intranet/gestionProyectos/consulta/consultasProyectosAdminRentabilidad',
        name: 'consultasProyectosAdminRentabilidad',
        component: ConsultaRentabilidadAdmin,
        meta: { requiresAuth: true, title: i18n.t('tConsultAdminCostEffectiveness') }
      },
      {
        path: '/intranet/gestionProyectos/consulta/consultasProyectosDirectorRentabilidad',
        name: 'consultasProyectosDirectorRentabilidad',
        component: ConsultaRentabilidadDirector,
        meta: { requiresAuth: true, title:i18n.t('tConsultDirectorCostEffectiveness') }
      },
      {
        path: '/intranet/gestionProyectos/consulta/consultasProyectosResponsableComercialRentabilidad',
        name: 'consultasProyectosResponsableComercialRentabilidad',
        component: ConsultaRentabilidadRC,
        meta: { requiresAuth: true, title:i18n.t('tConsultRcCostEffectiveness')  }
      },
      {
        path: '/intranet/gestionProyectos/consulta/consultasProyectosResponsableTecnicoRentabilidad',
        name: 'consultasProyectosResponsableTecnicoRentabilidad',
        component: ConsultaRentabilidadRT,
        meta: { requiresAuth: true, title:i18n.t('tConsultRtCostEffectiveness')  }
      },
      {
        path: '/intranet/gestionProyectos/consulta/consultasProyectosPmTamRentabilidad',
        name: 'consultasProyectosPmTamRentabilidad',
        component: PaginaEnDesarrollo,
        meta: { requiresAuth: true, title:i18n.t('')  }
      },
      {
        path: '/intranet/gestionProyectos/consulta/consultaRentabilidad',
        name: 'consultaRentabilidad',
        component: RentabilidadMensualIngresos,
        meta: { requiresAuth: true, title:i18n.t('tMonthlyIncomeDistribution')  }
      },
      {
        path: '/intranet/gestionProyectos/consulta/consultasProyectosCalidad',
        name: 'consultasProyectosCalidad',
        component: ConsultaCalidad,
        meta: { requiresAuth: true, title: i18n.t('tQuality') }
      },
      {
        path: '/intranet/comunicacion/videos',
        name: 'videos',
        component: Videos,
        meta: { requiresAuth: true, title: i18n.t('tVideos') }
      },
      {
        path: '/intranet/comunicacion/documentos',
        name: 'documentos',
        component: Documentos,
        meta: { requiresAuth: true, title: i18n.t('tDocuments') }
      },
      {
        path: '/intranet/mantenimiento/alarmas',
        name: 'alarmas',
        component: Alarmas,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoAlarmas') }
      },
      {
        path: '/intranet/mantenimiento/puestos',
        name: 'puestos',
        component: Puestos,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoPuestos') }
      },
      {
        path: '/intranet/mantenimiento/calendario',
        name: 'calendario',
        component: Calendario,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoCalendario') }
      },
      {
        path: '/intranet/mantenimiento/roles',
        name: 'roles',
        component: Roles,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoRoles') }
      },
      {
        path: '/intranet/mantenimiento/clientes',
        name: 'clientes',
        component: Clientes,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoClientes') }
      },
      {
        path: '/intranet/mantenimiento/sectores',
        name: 'sectores',
        component: Sectores,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoSectores') }
      },
      {
        path: '/intranet/mantenimiento/compromisos',
        name: 'compromisos',
        component: Compromisos,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoCompromisos') }
      },
      {
        path: '/intranet/mantenimiento/tipoActividad',
        name: 'tipoActividad',
        component: TipoActividad,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoTipoActividad') }
      },
      {
        path: '/intranet/mantenimiento/contactos',
        name: 'contactos',
        component: Contactos,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoContactos') }
      },
      {
        path: '/intranet/mantenimiento/tipoCliente',
        name: 'tipoCliente',
        component: TipoCliente,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoTipoCliente') }
      },
      {
        path: '/intranet/mantenimiento/empleado',
        name: 'empleado',
        component: Empleados,
        meta: { requiresAuth: true, title: i18n.t('tEmployeesMaintenance') }
      },
      {
        path: '/intranet/mantenimiento/tipoDesarrollo',
        name: 'tipoDesarrollo',
        component: TiposDesarrollo,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoTipoDesarrollo') }
      },
      {
        path: '/intranet/mantenimiento/empleadosDeManager',
        name: 'empleadosDeManager',
        component: EmpleadosManager,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoEmpleadosManager') }
      },
      {
        path: '/intranet/mantenimiento/tipoProyecto',
        name: 'tipoProyecto',
        component: TipoProyecto,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoTipoProyecto') }
      },
      {
        path: '/intranet/mantenimiento/estadosOferta',
        name: 'estadosOferta',
        component: EstadosOferta,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoEstadosOferta') }
      },
      {
        path: '/intranet/mantenimiento/unidadesEjecucion',
        name: 'unidadesEjecucion',
        component: UnidadesEjecucion,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoUnidadesEjecucion') }
      },
      {
        path: '/intranet/mantenimiento/estadosProyecto',
        name: 'estadosProyecto',
        component: EstadosProyecto,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoEstadosProyecto') }
      },
      {
        path: '/intranet/mantenimiento/valores',
        name: 'valores',
        component: Valores,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoValores') }
      },
      {
        path: '/intranet/mantenimiento/probabilidadesVenta',
        name: 'probabilidadesVenta',
        component: ProbVentas,
        meta: { requiresAuth: true, title: i18n.t('tMantenimientoProbabilidadesVenta')}
      },
      {
        path: '/intranet/fichaje/fichajeOnline',
        name: 'fichajeOnline',
        component: FichajesOnline,
        meta: { requiresAuth: true, title: i18n.t('tFichajeOnline') }
      },
      {
        path: '/intranet/fichaje/fichajes',
        name: 'fichajes',
        component: ConsultasFichajes,
        meta: { requiresAuth: true , title: i18n.t('tConsultaFichajes')}
      },
      {
        path: '/intranet/fichaje/horasTotales',
        name: 'horasTotales',
        component: ConsultaHorasTotales,
        meta: { requiresAuth: true , title: i18n.t('tConsultTotalHours')}
      },
      {
        path: '/intranet/fichaje/tarjetas',
        name: 'tarjetas',
        component: GestionTarjetas,
        meta: { requiresAuth: true , title: i18n.t('tGestionTarjetas')}
      },
      {
        path: '/intranet/fichaje/desgloseMensual',
        name: 'desgloseMensual',
        component: DesgloseMensual,
        meta: { requiresAuth: true , title: i18n.t('tMonthlyBreakdown')}
      }
    ]
  }
    {
        path: '/',
        name: 'Login',
        component: Login
    },
    {
        path: '/intranet',
        name: 'Dashboard',
        component: Dashboard,
        children: [
            {
                path: '/intranet/inicio',
                name: 'inicio',
                component: Home,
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
                path: '/intranet/ia/consulta/manager',
                name: 'consultaManager',
                component: ConsultaIAsManager,
                meta: {requiresAuth: true, title: i18n.t('tConsultaManager')}
            },
            {
                path: '/intranet/ia/consulta/responsable_comercial',
                name: 'consultaRC',
                component: ConsultaIAsRC,
                meta: {requiresAuth: true, title: i18n.t('tConsultaRC')}
            },
            {
                path: '/intranet/ia/consulta/responsable_tecnico',
                name: 'consultaPL',
                component: ConsultaIAsPL,
                meta: {requiresAuth: true, title: i18n.t('tConsultaPL')}
            },
            {
                path: '/intranet/ia/consulta/validador',
                name: 'consultaValidador',
                component: ConsultaIAsValidador,
                meta: {requiresAuth: true, title: i18n.t('tConsultaValidador')}
            },
            {
                path: '/intranet/ia/consulta/director',
                name: 'consultaDirector',
                component: ConsultaIAsDirector,
                meta: {requiresAuth: true, title: i18n.t('tConsultaDirector')}
            },
            {
                path: '/intranet/ia/consulta/administracion',
                name: 'consultaAdmin',
                component: ConsultaIAsAdmin,
                meta: {requiresAuth: true, title: i18n.t('tConsultaAdmin')}
            },
            {
                path: '/intranet/ia/validacion',
                name: 'validacion',
                component: ValidacionIAs,
                meta: {requiresAuth: true, title: i18n.t('tValidacion')}
            },
            // {
            //   path: '/intranet/ia/validacionManager',
            //   name: 'validacionManager',
            //   component: PaginaEnDesarrollo,
            //   meta: { requiresAuth: true }
            // },
            {
                path: '/intranet/ia/administracion',
                name: 'administracion',
                component: AdministracionIAs,
                meta: {requiresAuth: true, title: i18n.t('tAdministracion')}
            },
            {
                path: '/intranet/ia/largoPlazo',
                name: 'largoPlazo',
                component: IAsLargoPlazo,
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
            {
                path: '/intranet/vacaciones/SolicitudVacacionesAdmin',
                name: 'solicitudVacacionesAdmin',
                component: SolicitudVacacionesAdmin,
                meta: {requiresAuth: true, title: i18n.t('tVacationRequest')}
            },
            {
                path: '/intranet/vacaciones/consultaVacacionesAdmin',
                name: 'consultaVacacionesAdmin',
                component: ConsultaVacacionesAdmin,
                meta: {requiresAuth: true}
            },
            {
                path: '/intranet/vacaciones/consulta/consultaVacacionesDirector',
                name: 'consultaVacacionesDirector',
                component: ConsultaVacacionesDirector,
                meta: {requiresAuth: true, title: i18n.t('tConsultDirectorVacations')}
            },
            {
                path: '/intranet/vacaciones/consulta/consultasVacacionesManager',
                name: 'consultasVacacionesManager',
                component: ConsultaVacacionesManager,
                meta: {requiresAuth: true, title: i18n.t('tConsultManagerVacations')}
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
                path: '/intranet/vacaciones/consulta/consultaVacacionesRT',
                name: 'consultaVacacionesRT',
                component: ConsultaVacacionesRT,
                meta: {requiresAuth: true, title: i18n.t('tConsultRtVacations')}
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
                component: ValidacionVacacionesRRHH,
                meta: {requiresAuth: true, title: i18n.t('tHolidaysValidationRRHH')}
            },
            {
                path: '/intranet/solicitudes/modificacionCuentaBancaria',
                name: 'modificacionCuentaBancaria',
                component: SolicitudCambioCuentaBancaria,
                meta: {requiresAuth: true}
            },
            {
                path: '/intranet/solicitudes/modificacionDomicilio',
                name: 'modificacionDomicilio',
                component: SolicitudCambioDomicilio,
                meta: {requiresAuth: true, title: i18n.t('tAddressChange')}
            },
            {
                path: '/intranet/solicitudes/sobreesfuerzo/solicitudDiasSobreesfuerzo',
                name: 'solicitudSobreesfurzo',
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
                path: '/intranet/solicitudes/sobreesfuerzo/consultaSobreesfuerzo',
                name: 'consultaSobreesfuerzo',
                component: ConsultaSobreesfuerzo,
                meta: {requiresAuth: true, title: i18n.t('tOverexertionQueriesDays')}
            },
            {
                path: '/intranet/gestionProyectos/proyectos',
                name: 'proyectos',
                component: GestionProyectos,
                meta: {requiresAuth: true, title: i18n.t('tGestionProyectos')}
            },
            {
                path: '/intranet/gestionProyectos/proyecto/:id',
                name: 'proyecto',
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
                path: '/intranet/gestionProyectos/consulta/consultasProyectosAdminRentabilidad',
                name: 'consultasProyectosAdminRentabilidad',
                component: ConsultaRentabilidad,
                meta: {requiresAuth: true, title: i18n.t('tConsultAdminCostEffectiveness')}
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultasProyectosDirectorRentabilidad',
                name: 'consultasProyectosDirectorRentabilidad',
                component: ConsultaRentabilidad,
                meta: {requiresAuth: true, title: i18n.t('tConsultDirectorCostEffectiveness')}
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultasProyectosResponsableComercialRentabilidad',
                name: 'consultasProyectosResponsableComercialRentabilidad',
                component: ConsultaRentabilidad,
                meta: {requiresAuth: true, title: i18n.t('tConsultRcCostEffectiveness')}
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultasProyectosResponsableTecnicoRentabilidad',
                name: 'consultasProyectosResponsableTecnicoRentabilidad',
                component: ConsultaRentabilidad,
                meta: {requiresAuth: true, title: i18n.t('tConsultRtCostEffectiveness')}
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultasProyectosPmTamRentabilidad',
                name: 'consultasProyectosPmTamRentabilidad',
                component: ConsultaRentabilidad,
                meta: {requiresAuth: true, title: i18n.t('')}
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultaRentabilidad',
                name: 'consultaRentabilidad',
                component: ConsultaRentabilidad,
                meta: {requiresAuth: true, title: i18n.t('tMonthlyIncomeDistribution')}
            },
            {
                path: '/intranet/gestionProyectos/consulta/consultasProyectosCalidad',
                name: 'consultasProyectosCalidad',
                component: ConsultaRentabilidad,
                meta: {requiresAuth: true, title: i18n.t('tQuality')}
            },
            {
                path: '/intranet/comunicacion/videos',
                name: 'videos',
                component: Videos,
                meta: {requiresAuth: true, title: i18n.t('tVideos')}
            },
            {
                path: '/intranet/comunicacion/documentos',
                name: 'documentos',
                component: Documentos,
                meta: {requiresAuth: true, title: i18n.t('tDocuments')}
            },
            {
                path: '/intranet/mantenimiento/alarmas',
                name: 'alarmas',
                component: Alarmas,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoAlarmas')}
            },
            {
                path: '/intranet/mantenimiento/puestos',
                name: 'puestos',
                component: Puestos,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoPuestos')}
            },
            {
                path: '/intranet/mantenimiento/calendario',
                name: 'calendario',
                component: Calendario,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoCalendario')}
            },
            {
                path: '/intranet/mantenimiento/roles',
                name: 'roles',
                component: Roles,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoRoles')}
            },
            {
                path: '/intranet/mantenimiento/clientes',
                name: 'clientes',
                component: Clientes,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoClientes')}
            },
            {
                path: '/intranet/mantenimiento/sectores',
                name: 'sectores',
                component: Sectores,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoSectores')}
            },
            {
                path: '/intranet/mantenimiento/compromisos',
                name: 'compromisos',
                component: Compromisos,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoCompromisos')}
            },
            {
                path: '/intranet/mantenimiento/tipoActividad',
                name: 'tipoActividad',
                component: TipoActividad,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoTipoActividad')}
            },
            {
                path: '/intranet/mantenimiento/contactos',
                name: 'contactos',
                component: Contactos,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoContactos')}
            },
            {
                path: '/intranet/mantenimiento/tipoCliente',
                name: 'tipoCliente',
                component: TipoCliente,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoTipoCliente')}
            },
            {
                path: '/intranet/mantenimiento/empleado',
                name: 'empleado',
                component: Empleados,
                meta: {requiresAuth: true, title: i18n.t('tEmployeesMaintenance')}
            },
            {
                path: '/intranet/mantenimiento/tipoDesarrollo',
                name: 'tipoDesarrollo',
                component: TiposDesarrollo,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoTipoDesarrollo')}
            },
            {
                path: '/intranet/mantenimiento/empleadosDeManager',
                name: 'empleadosDeManager',
                component: EmpleadosManager,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoEmpleadosManager')}
            },
            {
                path: '/intranet/mantenimiento/tipoProyecto',
                name: 'tipoProyecto',
                component: TipoProyecto,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoTipoProyecto')}
            },
            {
                path: '/intranet/mantenimiento/estadosOferta',
                name: 'estadosOferta',
                component: EstadosOferta,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoEstadosOferta')}
            },
            {
                path: '/intranet/mantenimiento/unidadesEjecucion',
                name: 'unidadesEjecucion',
                component: UnidadesEjecucion,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoUnidadesEjecucion')}
            },
            {
                path: '/intranet/mantenimiento/estadosProyecto',
                name: 'estadosProyecto',
                component: EstadosProyecto,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoEstadosProyecto')}
            },
            {
                path: '/intranet/mantenimiento/valores',
                name: 'valores',
                component: Valores,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoValores')}
            },
            {
                path: '/intranet/mantenimiento/probabilidadesVenta',
                name: 'probabilidadesVenta',
                component: ProbVentas,
                meta: {requiresAuth: true, title: i18n.t('tMantenimientoProbabilidadesVenta')}
            },
            {
                path: '/intranet/fichaje/fichajeOnline',
                name: 'fichajeOnline',
                component: FichajesOnline,
                meta: {requiresAuth: true, title: i18n.t('tFichajeOnline')}
            },
            {
                path: '/intranet/fichaje/fichajes',
                name: 'fichajes',
                component: ConsultasFichajes,
                meta: {requiresAuth: true, title: i18n.t('tConsultaFichajes')}
            },
            {
                path: '/intranet/fichaje/horasTotales',
                name: 'horasTotales',
                component: ConsultaHorasTotales,
                meta: {requiresAuth: true, title: i18n.t('tConsultTotalHours')}
            },
            {
                path: '/intranet/fichaje/tarjetas',
                name: 'tarjetas',
                component: GestionTarjetas,
                meta: {requiresAuth: true, title: i18n.t('tGestionTarjetas')}
            },
            {
                path: '/intranet/fichaje/desgloseMensual',
                name: 'desgloseMensual',
                component: DesgloseMensual,
                meta: {requiresAuth: true, title: i18n.t('tMonthlyBreakdown')}
            }
        ]
    }
]

const router = new VueRouter({
    routes
})

router.beforeEach((to, from, next) => {
    if (to.matched.some((record) => record.meta.requiresAuth)) {
        // this route requires auth, check if logged in
        // if not, redirect to login page.
        if (!sessionStorage.getItem('token')) {
            next({
                path: '/',
                query: {redirect: to.fullPath}
            })
        } else {
            next()
        }
    } else {
        next()// make sure to always call next()!
    }
})

export default router


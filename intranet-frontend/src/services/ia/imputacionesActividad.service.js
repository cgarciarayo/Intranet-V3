import { AXIOS } from '@/plugins/axios'

export const imputacionesActividadService = {
  getProductivityReports,
  getIAPorSemana,
  getIARechazada,
  saveIA,
  saveIALargoPlazo,
  getEmployeeIas,
  exportIAsConsultaEmpleado,
  exportIAsInformeProductividad,
  exportIAsConsultaEstado,
  getStatusValidationsManagers,
  getStatusValidationsRT,
  getPeriodosValidations,
  getActivityAllocationRequestQuery,
  exportIAsConsulta,
  getEstadoIas,
  getIAsEmpleadosEstados,
  getAllIAsEmpleadosEstados,
  exportIAsConsultaEstadoValidaciones,
  getEstadosImputacionesEmpleados,
  getEstadosImputacionesEmpleadosManager,
  getEstadosImputacionesEmpleadosRT,
  allIAsEmployeesStateAdmin,
  getIAsByWeekForValidation,
  getPeriodosIAsPendientes,
  validateIA,
  getEmployeesWithoutIA,
  sendReminderEmail,
  sendRejectedWarningEmail,
  validateAllIAs,
  sendRejectedWarningEmailManagerRT,
  findWorkingDaysBetweenDates,
  getIasPendientesValidacion,
  getImputationOtherProjects,
  getIAVacacionesPorSemana,
  getIAPermisosPorSemana,
  getIAsEmpleadosNoPL,
}

function getImputationOtherProjects(fechaInicio, fechaFin, vistaOrigen,userLogged) {
  return AXIOS({
    method: 'get',
    url: 'api/ia/consultas/infoOtherProjects',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
      vistaOrigen: vistaOrigen
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getStatusValidationsManagers(fechaInicio, fechaFin, idManagerList, userLogged) {
  return AXIOS({
    method: 'get',
    url: 'api/ia/status/validationsManagers',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
      idsManagers: idManagerList.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getStatusValidationsRT(fechaInicio, fechaFin, idsRT, userLogged) {
  return AXIOS({
    method: 'get',
    url: 'api/ia/status/validationsRT',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
      idsRT: idsRT.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getPeriodosValidations(fechaInicio, fechaFin) {
  return AXIOS({
    method: 'get',
    url: 'api/ia/periodos/managers',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getIAPorSemana(fechaInicio, fechaFin, idCiaEmpleado, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/ia-por-semana',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
      idCiaEmpleado: idCiaEmpleado,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getIAVacacionesPorSemana(fechaInicio, fechaFin, idCiaEmpleado, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/ia-vacaciones-por-semana',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
      idCiaEmpleado: idCiaEmpleado,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getIAPermisosPorSemana(fechaInicio, fechaFin, idCiaEmpleado, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/ia-permisos-por-semana',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
      idCiaEmpleado: idCiaEmpleado,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getIARechazada(fechaInicio, fechaFin, idCiaEmpleado, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/ia-rechazada',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
      idCiaEmpleado: idCiaEmpleado,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function saveIA(imputacionActividad, controlVista, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/save-ia',
    params: {
      userLoggedSecure:userLogged,
      controlVista: controlVista
    },
    data: imputacionActividad,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function saveIALargoPlazo(imputacionLargoPlazo, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/save-iaLargoPlazo',
    data: imputacionLargoPlazo,
    params: {
      userLoggedSecure:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getProductivityReports(consult, userLogged) {
  return AXIOS({
  method: 'get',
  url: '/api/ia/informes-productividad',
  params: {
    fechaInicio: consult.fechaInicio,
    fechaFin: consult.fechaFin,
    idsCiaEmpleados: consult.idsCiaEmpleados,
    idsProyectos: consult.idsProyectos,
    idsUnidadesEjecucion: consult.idsUnidadesEjecucion,
    lineasNegocio:consult.lineasNegocio,
    conActividad: consult.conActividad,
    userLoggedSecure:userLogged,
    idsTiposActividad: consult.idsTiposActividad
  },
  headers: {
    'Content-Type': 'application/json',
    Authorization: sessionStorage.getItem('token')
  },
  //Timeout para solventar el error que aparece al hacer una consulta con un volumen grande de datos
  timeout: 300000,
  })
}

function getActivityAllocationRequestQuery(originView, idEmpleadoList, fechaInicio, fechaFin, idManagerList, idRTList, idProyectoList, idUnidadEjecucionList, userLogged){
  return AXIOS({
    method: 'get',
    url: '/api/ia/consultas/' + originView,
    params: {
      idEmpleadoList: idEmpleadoList,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idManagerList: idManagerList,
      idRTList: idRTList,
      idProyectoList: idProyectoList,
      userLoggedSecure:userLogged,
      idUnidadEjecucionList: idUnidadEjecucionList,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function exportIAsConsulta(originView, idEmpleadosList, fechaInicio, fechaFin, idManagerList, managersNames, idRTList, rTsNames, idProyectoList, idUnidadEjecucionList, userLogged){
  return AXIOS({
    method: 'post',
    url: '/api/ia/consultas/'+ originView + '/exportarInforme',
    params: {
      idEmpleadosList: idEmpleadosList,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idManagerList: idManagerList,
      idRTList: idRTList,
      idProyectoList: idProyectoList,
      userLoggedSecure:userLogged,
      idUnidadEjecucionList: idUnidadEjecucionList,
    },
    data: [
      managersNames,
      rTsNames,
    ],
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function exportIAsConsultaEstadoValidaciones( fechaInicio, fechaFin, idManager, idRT, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/consultas/estadoValidaciones/exportarInforme',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
      idManagerList: idManager.toString(),
      idRTList: idRT.toString(),
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeeIas(idCiaEmpleado, fechaInicio, fechaFin, idsProyectos, idsUnidadesEjecucion,userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/informes/empleado',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idProyecto: idsProyectos.toString(),
      idUnidadEjecucion: idsUnidadesEjecucion.toString(),
      userLoggedSecure:userLogged
    },
    'Content-Type': 'application/json',
    Authorization: sessionStorage.getItem('token')
  })
}

function exportIAsConsultaEmpleado(idCiaEmpleado, fechaInicio, fechaFin, idsProyectos, idsUnidadesEjecucion,userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/informes/empleado/exportarInforme',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idProyecto: idsProyectos.toString(),
      idUnidadEjecucion: idsUnidadesEjecucion.toString(),
      userLoggedSecure:userLogged
    },

    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function exportIAsInformeProductividad(consult, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/informes-productividad-exportar',
    params: {
      fechaInicio: consult.fechaInicio,
      fechaFin: consult.fechaFin,
      idsCiaEmpleados: consult.idsCiaEmpleados,
      idsProyectos: consult.idsProyectos,
      idsUnidadesEjecucion: consult.idsUnidadesEjecucion,
      userLoggedSecure:userLogged,
      lineasNegocio:consult.lineasNegocio, //Se añade el campo de Línea de Negocio.
      conActividad: consult.conActividad,
      idsTiposActividad: consult.idsTiposActividad
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function exportIAsConsultaEstado(idEmpleados, nombreEmpleados, fechaInicio, fechaFin, estadosImputaciones, estado, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/consulta-estado-exportar',
    params: {
      idsCiaEmpleados: idEmpleados,
      nombreEmpleados: nombreEmpleados,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idEstado: estadosImputaciones,
      estado: estado,
      userLoggedSecure:userLogged,
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadoIas(userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/getEstados',
    'Content-Type': 'application/json',
    params: {
      userLoggedSecure:userLogged,
    },
    Authorization: sessionStorage.getItem('token')
  })
}

function getIAsEmpleadosEstados(params) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/IAempleadosEstado',
    params: {
      idCiaEmpleado: params.idCiaEmpleado,
      fechaInicio: params.fechaInicio,
      fechaFin: params.fechaFin,
      estadosIAs: params.estadosIAs.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function allIAsEmployeesStateAdmin(params, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/AllIAsEmployeesStateAdmin',
    params: {
      fechaInicio: params.fechaInicio,
      fechaFin: params.fechaFin,
      estadosIAs: params.estadosIAs,
      userLoggedSecure:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


function getAllIAsEmpleadosEstados(params, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/AllIAempleadosEstado',
    params: {
      estadosIAs: params.estadosIAs.toString(),
      userLoggedSecure:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadosImputacionesEmpleados(empleados, fechaInicio, fechaFin, estado, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/estadosImputacionesEmpleados',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      estado: estado,
      userLoggedSecure:userLogged,
    },
    data: empleados,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadosImputacionesEmpleadosManager(managers, fechaInicio, fechaFin, estado, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/estadosImputacionesManager',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      estado: estado,
      userLoggedSecure:userLogged,
    },
    data: managers,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadosImputacionesEmpleadosRT(rts, fechaInicio, fechaFin, estado, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/estadosImputacionesRt',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      estado: estado,
      userLoggedSecure:userLogged,
    },
    data: rts,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getPeriodosIAsPendientes(fechaInicio, fechaFin, idEstadosImputacion, vistaOrigen, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/periodosConImputaciones',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idEstadosImputacion: idEstadosImputacion.toString(),
      vistaOrigen: vistaOrigen,
      userLoggedSecure:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getIAsByWeekForValidation(fechaInicio, fechaFin, idEstadoImputacion, vistaOrigen, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/validacionDeImputaciones',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idEstadoImputacion: idEstadoImputacion,
      userLoggedSecure:userLogged,
      vistaOrigen: vistaOrigen
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getIasPendientesValidacion(vistaOrigen, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/imputacionesPendientesManager',
    params: {
      userLoggedSecure:userLogged,
      vistaOrigen: vistaOrigen
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function validateIA(ia, estado, comentario, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/validarImputacion',
    params: {
      estado: estado,
      comentario: comentario,
      userLoggedSecure:userLogged,
    },
    data: ia,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function validateAllIAs(imputaciones, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/validarTodasLasImputaciones',
    data:JSON.stringify(imputaciones),
    params: {
      userLoggedSecure:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesWithoutIA(idProyecto, fechaInicio, fechaFin, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/empleadosSinImputacion',
    params: {
      idProyecto: idProyecto,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function sendReminderEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/enviarEmailRecordatorio',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      idProyecto: idProyecto,
      fechaInicio: fechaInicio,
      userLoggedSecure:userLogged,
      fechaFin: fechaFin
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function sendRejectedWarningEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin, motivoRechazo, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/enviarEmailAvisoRechazo',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      idProyecto: idProyecto,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
      motivoRechazo: motivoRechazo
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function sendRejectedWarningEmailManagerRT(idCiaManager, idsProyectos, fechaInicio, fechaFin, userLogged) {
  return AXIOS({
    method: 'get',
    url: 'api/ia/enviarEmailAvisoIARechazadaEditada',
    params: {
      idCiaManager: idCiaManager,
      idsProyectos: idsProyectos.toString(),
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function findWorkingDaysBetweenDates(fechaInicio, fechaFin, idOficina) {
  return AXIOS({
    method: 'get',
    url: '/api/calendario/laborablesEntreFechas',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idOficina: idOficina
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getIAsEmpleadosNoPL(fechaInicio, fechaFin, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/empleadosNoPL', 
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      userLoggedSecure: userLogged
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
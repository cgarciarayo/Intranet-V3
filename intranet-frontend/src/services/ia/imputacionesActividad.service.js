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
  // getActivityAllocationRequestQueryAdmin,
  getActivityAllocationRequestQuery,
  exportIAsConsulta,
  // exportIAsConsultaAdmin,
  // getActivityAllocationRequestQueryManager,
  // exportIAsConsultaManager,
  getEstadoIas,
  getIAsEmpleadosEstados,
  getAllIAsEmpleadosEstados,
  // getActivityAllocationRequestQueryRT,
  // exportIAsConsultaRT,
  // getActivityAllocationRequestQueryRC,
  // exportIAsConsultaRC,
  exportIAsConsultaEstadoValidaciones,
  // exportIAsConsultaValidador,
  // getActivityAllocationRequestQueryValidador,
  getEstadosImputacionesEmpleados,
  getEstadosImputacionesEmpleadosManager,
  getEstadosImputacionesEmpleadosRT,
  allIAsEmployeesStateAdmin,
  getIAsByWeekForValidation,
  validateIA,
  getEmployeesWithoutIA,
  sendReminderEmail,
  sendRejectedWarningEmail,
  sendRejectedWarningEmailManagerRT,
  findWorkingDaysBetweenDates,
  getIasPendientesValidacionManager,
  getImputationOtherProjects
}

function getImputationOtherProjects(fechaInicio, fechaFin, vistaOrigen) {
  return AXIOS({
    method: 'get',
    url: 'api/ia/consultas/infoOtherProjects',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      vistaOrigen: vistaOrigen
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getStatusValidationsManagers(fechaInicio, fechaFin, idManagerList) {
  return AXIOS({
    method: 'get',
    url: 'api/ia/status/validationsManagers',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsManagers: idManagerList.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getStatusValidationsRT(fechaInicio, fechaFin, idsRT) {
  return AXIOS({
    method: 'get',
    url: 'api/ia/status/validationsRT',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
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

function getIAPorSemana(fechaInicio, fechaFin, idCiaEmpleado) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/ia-por-semana',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idCiaEmpleado: idCiaEmpleado,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getIARechazada(fechaInicio, fechaFin, idCiaEmpleado) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/ia-rechazada',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idCiaEmpleado: idCiaEmpleado,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function saveIA(imputacionActividad, controlVista) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/save-ia',
    params: {
      controlVista: controlVista
    },
    data: imputacionActividad,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function saveIALargoPlazo(imputacionLargoPlazo) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/save-iaLargoPlazo',
    data: imputacionLargoPlazo,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getProductivityReports(consult) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/informes-productividad',
    params: {
      fechaInicio: consult.fechaInicio,
      fechaFin: consult.fechaFin,
      idsCiaEmpleados: consult.idsCiaEmpleados,
      idsProyectos: consult.idsProyectos,
      idsUnidadesEjecucion: consult.idsUnidadesEjecucion,
      conActividad: consult.conActividad,
      idsTiposActividad: consult.idsTiposActividad
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// function getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin, idManagerList, idRTList, idUnidadEjecucionList) {
//   return AXIOS({
//     method: 'get',
//     url: '/api/ia/consultas/admin',
//     params: {
//       idEmpleadoList: idEmpleadoList,
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idManagerList: idManagerList,
//       idRTList: idRTList,
//       idUnidadEjecucionList: idUnidadEjecucionList,
//     },

//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

function getActivityAllocationRequestQuery(originView, idEmpleadoList, fechaInicio, fechaFin, idManagerList, idRTList, idProyectoList, idUnidadEjecucionList){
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
      idUnidadEjecucionList: idUnidadEjecucionList,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// function exportIAsConsultaAdmin(idEmpleadosList, fechaInicio, fechaFin, idManagerList, managersNames, idRTList, rTsNames, idUnidadEjecucionList) {
//   return AXIOS({
//     method: 'post',
//     url: '/api/ia/consultas/admin/exportarInforme',
//     params: {
//       idEmpleadosList: idEmpleadosList,
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idManagerList: idManagerList,
//       idRTList: idRTList,
//       idUnidadEjecucionList: idUnidadEjecucionList,
//     },
//     data: [
//       managersNames,
//       rTsNames,
//     ],
//     responseType: 'blob',
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }
function exportIAsConsulta(originView, idEmpleadosList, fechaInicio, fechaFin, idManagerList, managersNames, idRTList, rTsNames, idProyectoList, idUnidadEjecucionList){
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
// function getActivityAllocationRequestQueryManager(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList) {
//   return AXIOS({
//     method: 'get',
//     url: '/api/ia/consultas/manager',
//     params: {
//       idEmpleadoList: idEmpleadoList,
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idProyectoList: idProyectoList,
//       idUnidadEjecucionList: idUnidadEjecucionList,
//     },

//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function exportIAsConsultaManager(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList) {
//   return AXIOS({
//     method: 'post',
//     url: '/api/ia/consultas/manager/exportarInforme',
//     params: {
//       idEmpleadoList: idEmpleadoList,
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idProyectoList: idProyectoList,
//       idUnidadEjecucionList: idUnidadEjecucionList,
//     },
//     responseType: 'blob',
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

function exportIAsConsultaEstadoValidaciones( fechaInicio, fechaFin, idManager, idRT) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/consultas/estadoValidaciones/exportarInforme',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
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

// function getActivityAllocationRequestQueryRT(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList) {
//   return AXIOS({
//     method: 'get',
//     url: '/api/ia/consultas/RT',
//     params: {
//       idEmpleadoList: idEmpleadoList,
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idProyectoList: idProyectoList,
//       idUnidadEjecucionList: idUnidadEjecucionList,
//     },

//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function exportIAsConsultaRT(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList) {
//   return AXIOS({
//     method: 'post',
//     url: '/api/ia/consultas/RT/exportarInforme',
//     params: {
//       idEmpleadoList: idEmpleadoList,
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idProyectoList: idProyectoList,
//       idUnidadEjecucionList: idUnidadEjecucionList,
//     },

//     responseType: 'blob',
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function getActivityAllocationRequestQueryRC(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList) {
//   return AXIOS({
//     method: 'get',
//     url: '/api/ia/consultas/RC',
//     params: {
//       idEmpleadoList: idEmpleadoList,
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idProyectoList: idProyectoList,
//       idUnidadEjecucionList: idUnidadEjecucionList,
//     },

//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function exportIAsConsultaRC(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList) {
//   return AXIOS({
//     method: 'post',
//     url: '/api/ia/consultas/RC/exportarInforme',
//     params: {
//       idEmpleadoList: idEmpleadoList,
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idProyectoList: idProyectoList,
//       idUnidadEjecucionList: idUnidadEjecucionList,
//     },

//     responseType: 'blob',
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

function getEmployeeIas(idCiaEmpleado, fechaInicio, fechaFin, idsProyectos, idsUnidadesEjecucion) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/informes/empleado',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idProyecto: idsProyectos.toString(),
      idUnidadEjecucion: idsUnidadesEjecucion.toString()
    },
    'Content-Type': 'application/json',
    Authorization: sessionStorage.getItem('token')
  })
}

function exportIAsConsultaEmpleado(idCiaEmpleado, fechaInicio, fechaFin, idsProyectos, idsUnidadesEjecucion) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/informes/empleado/exportarInforme',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idProyecto: idsProyectos.toString(),
      idUnidadEjecucion: idsUnidadesEjecucion.toString()
    },

    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function exportIAsInformeProductividad(consult) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/informes-productividad-exportar',
    params: {
      fechaInicio: consult.fechaInicio,
      fechaFin: consult.fechaFin,
      idsCiaEmpleados: consult.idsCiaEmpleados,
      idsProyectos: consult.idsProyectos,
      idsUnidadesEjecucion: consult.idsUnidadesEjecucion,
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

function exportIAsConsultaEstado(idEmpleados, nombreEmpleados, fechaInicio, fechaFin, estadosImputaciones, estado) {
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
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadoIas() {
  return AXIOS({
    method: 'get',
    url: '/api/ia/getEstados',
    'Content-Type': 'application/json',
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
function allIAsEmployeesStateAdmin(params) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/AllIAsEmployeesStateAdmin',
    params: {
      fechaInicio: params.fechaInicio,
      fechaFin: params.fechaFin,
      estadosIAs: params.estadosIAs,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


function getAllIAsEmpleadosEstados(params) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/AllIAempleadosEstado',
    params: {
      estadosIAs: params.estadosIAs.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadosImputacionesEmpleados(empleados, fechaInicio, fechaFin, estado) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/estadosImputacionesEmpleados',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      estado: estado,
    },
    data: empleados,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadosImputacionesEmpleadosManager(managers, fechaInicio, fechaFin, estado) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/estadosImputacionesManager',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      estado: estado
    },
    data: managers,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadosImputacionesEmpleadosRT(rts, fechaInicio, fechaFin, estado) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/estadosImputacionesRt',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      estado: estado
    },
    data: rts,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getIAsByWeekForValidation(fechaInicio, fechaFin, idEstadoImputacion, vistaOrigen) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/validacionDeImputaciones',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idEstadoImputacion: idEstadoImputacion,
      vistaOrigen: vistaOrigen
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getIasPendientesValidacionManager(idEstadoImputacion, vistaOrigen) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/imputacionesPendientesManager',
    params: {
      idEstadoImputacion: idEstadoImputacion,
      vistaOrigen: vistaOrigen
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function validateIA(ia, estado, comentario) {
  return AXIOS({
    method: 'post',
    url: '/api/ia/validarImputacion',
    params: {
      estado: estado,
      comentario: comentario,
    },
    data: ia,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// function getActivityAllocationRequestQueryValidador(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList) {
//   return AXIOS({
//     method: 'get',
//     url: '/api/ia/consultas/validador',
//     params: {
//       idEmpleadoList: idEmpleadoList,
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idProyectoList: idProyectoList,
//       idUnidadEjecucionList: idUnidadEjecucionList,
//     },

//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function exportIAsConsultaValidador(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList) {
//     return AXIOS({
//       method: 'post',
//       url: '/api/ia/consultas/validador/exportarInforme',
//       params: {
//         idEmpleadoList: idEmpleadoList.toString(),
//         fechaInicio: fechaInicio,
//         fechaFin: fechaFin,
//         idProyectoList: idProyectoList.toString(),
//         idUnidadEjecucionList: idUnidadEjecucionList.toString()
//       },
//       responseType: 'blob',
//       headers: {
//         'Content-Type': 'application/json',
//         Authorization: sessionStorage.getItem('token')
//       }
//     })
// }

function getEmployeesWithoutIA(idProyecto, fechaInicio, fechaFin) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/empleadosSinImputacion',
    params: {
      idProyecto: idProyecto,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,

    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function sendReminderEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/enviarEmailRecordatorio',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      idProyecto: idProyecto,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function sendRejectedWarningEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin, motivoRechazo) {
  return AXIOS({
    method: 'get',
    url: '/api/ia/enviarEmailAvisoRechazo',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      idProyecto: idProyecto,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      motivoRechazo: motivoRechazo
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function sendRejectedWarningEmailManagerRT(idCiaManager, idsProyectos, fechaInicio, fechaFin) {
  return AXIOS({
    method: 'get',
    url: 'api/ia/enviarEmailAvisoIARechazadaEditada',
    params: {
      idCiaManager: idCiaManager,
      idsProyectos: idsProyectos.toString(),
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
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

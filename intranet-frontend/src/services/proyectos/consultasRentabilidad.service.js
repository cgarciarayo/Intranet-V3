import { AXIOS } from '@/plugins/axios'

export const consultasRentabilidadService = {
  // getRentabilidadAdmin,
  // getRentabilidadDirector,
  // getRentabilidadRC,
  // getRentabilidadRT,
  getRentabilidad,
  getEjecucionesByIdProyecto,
  getDistribucionMensualIngresos,
  getCalidadProyectos,
  getEstadosOfertaByIdProyecto,
  saveEstadosOferta,
  saveEjecuciones,
  getCostePuestos,
  getEstadosProyecto,
  // exportRentabilidadAdminYDirectorExcel,
  // exportRentabilidadRTExcel,
  // exportRentabilidadRCExcel,
  exportRentabilidadExcel,
  exportCalidadExcel,
  exportDistribucionMensualIngresos,
  deleteRentabilidadEjecucionMonth
}


function deleteRentabilidadEjecucionMonth(meses, idProyecto){
  return AXIOS({
    method: 'delete',
    url:'/api/rentabilidad/deleteEjecucion',
    params: {
      meses: meses.toString(),
      idProyecto: idProyecto,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}



function getCalidadProyectos(fechaInicio, fechaFin, idsProjects, idsRT ){
  return AXIOS({
    method: 'get',
    url:'/api/rentabilidad/calidad',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProjects: idsProjects.toString(),
      idsRT: idsRT.toString()
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getDistribucionMensualIngresos(fechaInicio, fechaFin, idsProjects, idsUnits, idsCliente ){
  return AXIOS({
    method: 'get',
    url:'/api/rentabilidad/distribucion',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProjects: idsProjects.toString(),
      idsUnit: idsUnits.toString(),
      idsCostumers: idsCliente.toString()
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getRentabilidad(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsUnits, idsRT, idsRC, idsCliente){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/proyectos/' + originView,
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idCiaEmpleado: idCiaEmpleado,
      idsProjects:  idsProjects.toString(),
      idsUnits: idsUnits.toString(),
      idsRT: idsRT.toString(),
      idsRC: idsRC.toString(),
      idsCliente: idsCliente.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// function getRentabilidadAdmin(fechaInicio, fechaFin,  idsProjects, idsUnits, idsRT, idsRC, idsCliente){
//   return AXIOS({
//     method: 'get',
//     url: '/api/rentabilidad/proyectos/admin',
//     params: {
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idsProjects:  idsProjects.toString(),
//       idsUnits: idsUnits.toString(),
//       idsRT: idsRT.toString(),
//       idsRC: idsRC.toString(),
//       idsCliente: idsCliente.toString(),
//     },
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function getRentabilidadDirector(fechaInicio, fechaFin,  idsProjects, idsUnits, idsRT, idsRC, idsCliente){
//   return AXIOS({
//     method: 'get',
//     url: '/api/rentabilidad/proyectos/director',
//     params: {
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idsProjects:  idsProjects.toString(),
//       idsUnits: idsUnits.toString(),
//       idsRT: idsRT.toString(),
//       idsRC: idsRC.toString(),
//       idsCliente: idsCliente.toString(),
//     },
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function getRentabilidadRC(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsClientes){
//   return AXIOS({
//     method: 'get',
//     url: '/api/rentabilidad/proyectos/rc',
//     params: {
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idCiaEmpleado: idCiaEmpleado,
//       idsProjects:  idsProjects.toString(),
//       idsClientes: idsClientes.toString(),
//     },
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function getRentabilidadRT(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsClientes){
//   return AXIOS({
//     method: 'get',
//     url: '/api/rentabilidad/proyectos/rt',
//     params: {
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idCiaEmpleado: idCiaEmpleado,
//       idsProjects:  idsProjects.toString(),
//       idsClientes: idsClientes.toString(),
//     },
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }


function getEjecucionesByIdProyecto(idProyecto){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/ejecucionesProyecto',
    params: {
      idProyecto:  idProyecto,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadosOfertaByIdProyecto(idProyecto){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/estadosRentabilidad',
    params: {
      idProyecto: idProyecto,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function saveEstadosOferta(estadoRentabilidadDTO){
  return AXIOS({
    method: 'post',
    url: '/api/rentabilidad/saveEstadosRentabilidad',
    data: estadoRentabilidadDTO,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function saveEjecuciones(ejecucionesProyectoDTO, valorOferta){
  return AXIOS({
    method: 'post',
    url: '/api/rentabilidad/saveEjecucionesProyecto',
    data: ejecucionesProyectoDTO,
    params: {
      valorOferta: valorOferta,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getCostePuestos(){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/costePuestos',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadosProyecto(){
  return AXIOS({
    method: 'get',
    url: '/api/estadosProyecto',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function exportRentabilidadExcel(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsUnits, idsRT, idsRC, idsCliente) {
  return AXIOS({
    method: 'post',
    url: '/api/rentabilidad/proyectos/'+ originView +'/exportarInforme',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idCiaEmpleado: idCiaEmpleado,
      idsProjects: idsProjects.toString(),
      idsUnits: idsUnits.toString(),
      idsRT: idsRT.toString(),
      idsRC: idsRC.toString(),
      idsCliente: idsCliente.toString()
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// function exportRentabilidadAdminYDirectorExcel(fechaInicio, fechaFin, idsProjects, idsUnits, idsRT, idsRC, idsCliente) {
//   return AXIOS({
//     method: 'post',
//     url: '/api/rentabilidad/proyectos/adminYDirector/exportarInforme',
//     params: {
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idsProjects: idsProjects.toString(),
//       idsUnits: idsUnits.toString(),
//       idsRT: idsRT.toString(),
//       idsRC: idsRC.toString(),
//       idsCliente: idsCliente.toString()
//     },
//     responseType: 'blob',
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function exportRentabilidadRTExcel(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsCliente){
//   return AXIOS({
//     method: 'post',
//     url: '/api/rentabilidad/proyectos/Rt/exportarInforme',
//     params: {
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idCiaEmpleado: idCiaEmpleado,
//       idsProjects: idsProjects.toString(),
//       idsCliente: idsCliente.toString()
//     },
//     responseType: 'blob',
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// function exportRentabilidadRCExcel(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsCliente){
//   return AXIOS({
//     method: 'post',
//     url: '/api/rentabilidad/proyectos/Rc/exportarInforme',
//     params: {
//       fechaInicio: fechaInicio,
//       fechaFin: fechaFin,
//       idCiaEmpleado: idCiaEmpleado,
//       idsProjects: idsProjects.toString(),
//       idsCliente: idsCliente.toString()
//     },
//     responseType: 'blob',
//     headers: {
//       'Content-Type': 'application/json',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

function exportCalidadExcel(fechaInicio, fechaFin, idsProjects, idsRT, rtNames, proNames){
  return AXIOS({
    method: 'post',
    url: '/api/rentabilidad/proyectos/calidad/exportarInforme',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProjects: idsProjects.toString(),
      idsRT: idsRT.toString(),
      rtNames: rtNames.toString(),
      proNames: proNames.toString(),
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function exportDistribucionMensualIngresos(fechaInicio, fechaFin, idsProjects, idsUnits, idsCliente){
  return AXIOS({
    method: 'post',
    url:'/api/rentabilidad/distribucion/exportarInforme',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProjects: idsProjects.toString(),
      idsUnit: idsUnits.toString(),
      idsCostumers: idsCliente.toString()
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

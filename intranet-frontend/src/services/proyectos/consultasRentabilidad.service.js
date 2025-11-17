import { AXIOS } from '@/plugins/axios'

export const consultasRentabilidadService = {
  getRentabilidad,
  getEjecucionesByIdProyecto,
  getDistribucionMensualIngresos,
  getCalidadProyectos,
  getEstadosOfertaByIdProyecto,
  saveEstadosOferta,
  saveEjecuciones,
  getCostePuestos,
  getEstadosProyecto,
  getCosteHoraPuesto,
  exportRentabilidadExcel,
  exportCalidadExcel,
  exportDistribucionMensualIngresos,
  deleteRentabilidadEjecucionMonth,
  getRentabilidadProyecto,
  saveEjecucionesPlanning,
  getEjecucionesByIdProyectoPlanning,
  getValorOferta,
  planningVacia,
  getUnidadesDirector,
  getHistoricoRentabilidad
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



function getCalidadProyectos(fechaInicio, fechaFin, idsProjects, idsRT, userLogged){
  return AXIOS({
    method: 'get',
    url:'/api/rentabilidad/calidad',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProjects: idsProjects.toString(),
      idsRT: idsRT.toString(),
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getDistribucionMensualIngresos(fechaInicio, fechaFin, idsProjects, idsUnits, idsCliente, filterActive, rolEmpleado, userLogged){
  return AXIOS({
    method: 'get',
    url:'/api/rentabilidad/distribucion',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProjects: idsProjects.toString(),
      idsUnit: idsUnits.toString(),
      idsCostumers: idsCliente.toString(),
      filterActive: filterActive,
      rolEmpleado: rolEmpleado,
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getRentabilidad(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsUnits, idsRT, idsRC, idsCliente, userLogged){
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
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEjecucionesByIdProyecto(idProyecto,userLogged){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/' + idProyecto,
    params: {
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEjecucionesByIdProyectoPlanning(idProyecto,userLogged){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/planning/' + idProyecto,
    params: {
      userLogged:userLogged,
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

function saveEjecuciones(idProyecto, rentabilidadProyectoDTO,userLogged){
  return AXIOS({
    method: 'put',
    url: '/api/rentabilidad/' + idProyecto,
    data: rentabilidadProyectoDTO,
    params: {
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function saveEjecucionesPlanning(idProyecto, rentabilidadProyectoDTO,userLogged){
  return AXIOS({
    method: 'put',
    url: '/api/rentabilidad/planning/' + idProyecto,
    data: rentabilidadProyectoDTO,
    params: {
      userLogged:userLogged,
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

function getCosteHoraPuesto(idProyecto, idPuesto,userLogged){
  return AXIOS({
    method: 'get',
    url: '/api/costehora/'+idProyecto+'/'+idPuesto,
    params: {
      userLogged:userLogged,
    },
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

function exportRentabilidadExcel(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsUnits, idsRT, idsRC, idsCliente, userLogged) {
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
      idsCliente: idsCliente.toString(),
      userLogged:userLogged,
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


function exportCalidadExcel(fechaInicio, fechaFin, idsProjects, idsRT, rtNames, proNames,userLogged){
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
      userLogged:userLogged,
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getRentabilidadProyecto(userLogged){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/gestionProyectos',
    params: {
      userLogged:userLogged,
    },
  })
}

function exportDistribucionMensualIngresos(fechaInicio, fechaFin, idsProjects, idsUnits, idsCliente, filterActive, rolEmpleado, userLogged){
  return AXIOS({
    method: 'post',
    url:'/api/rentabilidad/distribucion/exportarInforme',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProjects: idsProjects.toString(),
      idsUnit: idsUnits.toString(),
      idsCostumers: idsCliente.toString(),
      filterActive: filterActive,
      rolEmpleado: rolEmpleado,
      userLogged:userLogged,
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getValorOferta(idProyecto, userLogged){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/proyectos/valorOferta/'+idProyecto,
    params: {
      userLogged: userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function planningVacia(idProyecto){
  return AXIOS({
    method: 'get',
    url: "/api/rentabilidad/planningVacia",
    params: {
      idProyecto: idProyecto,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getUnidadesDirector(idCiaEmpleado){
  return AXIOS({
    method: 'get',
    url: "/api/obtenerUnidadesNegocio",
    params: {
      idCiaEmpleado: idCiaEmpleado,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getHistoricoRentabilidad(idProyecto, userLogged){
  return AXIOS({
    method: 'get',
    url: "/api/rentabilidad/historico",
    params: {
      idProyecto: idProyecto,
      userLogged: userLogged
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

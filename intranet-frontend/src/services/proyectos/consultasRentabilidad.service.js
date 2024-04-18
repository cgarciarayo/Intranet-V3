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
  getEjecucionesByIdProyectoPlanning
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

function getDistribucionMensualIngresos(fechaInicio, fechaFin, idsProjects, idsUnits, idsCliente, filterActive){
  return AXIOS({
    method: 'get',
    url:'/api/rentabilidad/distribucion',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProjects: idsProjects.toString(),
      idsUnit: idsUnits.toString(),
      idsCostumers: idsCliente.toString(),
      filterActive: filterActive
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

function getEjecucionesByIdProyecto(idProyecto){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/' + idProyecto,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}




function getEjecucionesByIdProyectoPlanning(idProyecto){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/planning' + idProyecto,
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

function saveEjecuciones(idProyecto, rentabilidadProyectoDTO){
  return AXIOS({
    method: 'put',
    url: '/api/rentabilidad/' + idProyecto,
    data: rentabilidadProyectoDTO,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function saveEjecucionesPlanning(idProyecto, rentabilidadProyectoDTO){
  return AXIOS({
    method: 'put',
    url: '/api/rentabilidad/planning/' + idProyecto,
    data: rentabilidadProyectoDTO,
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

function getCosteHoraPuesto(idProyecto, idPuesto){
  return AXIOS({
    method: 'get',
    url: '/api/costehora/'+idProyecto+'/'+idPuesto,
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

function getRentabilidadProyecto(){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/gestionProyectos'
  })
}

function exportDistribucionMensualIngresos(fechaInicio, fechaFin, idsProjects, idsUnits, idsCliente, filterActive){
  return AXIOS({
    method: 'post',
    url:'/api/rentabilidad/distribucion/exportarInforme',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProjects: idsProjects.toString(),
      idsUnit: idsUnits.toString(),
      idsCostumers: idsCliente.toString(),
      filterActive: filterActive
    },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

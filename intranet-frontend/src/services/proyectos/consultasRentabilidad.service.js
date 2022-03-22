import { AXIOS } from '@/plugins/axios'

export const consultasRentabilidadService = {
  getRentabilidadProyectos,
  getRentabilidadDirector,
  getRentabilidadRC,
  getRentabilidadRT,
  getEjecucionesByIdProyecto
}

function getRentabilidadProyectos(fechaInicio, fechaFin,  idsProjects, idsUnits, idsRT, idsRC, idsCliente){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/proyectos/admin',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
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

function getRentabilidadDirector(fechaInicio, fechaFin,  idsProjects, idsUnits, idsRT, idsRC, idsCliente){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/proyectos/director',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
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

function getRentabilidadRC(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsClientes){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/proyectos/rc',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idCiaEmpleado: idCiaEmpleado,
      idsProjects:  idsProjects.toString(),
      idsClientes: idsClientes.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getRentabilidadRT(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsClientes){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/proyectos/rt',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idCiaEmpleado: idCiaEmpleado,
      idsProjects:  idsProjects.toString(),
      idsClientes: idsClientes.toString(),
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
    url: '/api/rentabilidad/ejecucionesProyecto',
    params: {
      idProyecto:  idProyecto.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
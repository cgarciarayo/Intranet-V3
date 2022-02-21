import { AXIOS } from '@/plugins/axios'

export const consultasRentabilidadService = {
  getRentabilidadProyectos,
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
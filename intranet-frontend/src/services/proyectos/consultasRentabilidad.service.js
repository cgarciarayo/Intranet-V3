import { AXIOS } from '@/plugins/axios'

export const consultasRentabilidadService = {
  getRentabilidadProyectos,
}

function getRentabilidadProyectos(fechaInicio, fechaFin){
  return AXIOS({
    method: 'get',
    url: '/api/rentabilidad/proyectos',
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
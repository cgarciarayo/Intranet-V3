import { AXIOS } from '@/plugins/axios'

export const lineasNegocioService = {
  getAllLineasNegocio
}

function getAllLineasNegocio(unidadEjecucion){
  return AXIOS({
    method: 'get',
    url: '/api/lineasNegocio/getLineasNegocio',
    params: {
      unidadEjecucion: unidadEjecucion
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })

}


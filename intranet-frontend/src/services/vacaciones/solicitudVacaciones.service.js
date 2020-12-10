import { AXIOS } from '@/plugins/axios'

export const solicitudVacacionesService = {
    getRequest
}

function getRequest () {
    return AXIOS({
      method: 'get',
      url: '/api/peticionesVacaciones',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        Authorization: sessionStorage.getItem('token')
      }
    })
  }
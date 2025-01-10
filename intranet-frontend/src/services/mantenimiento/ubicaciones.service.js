import { AXIOS } from '@/plugins/axios'

export const ubicacionesService = {
  getUbicaciones,
  getPaisAndProvincia
}

function getUbicaciones () {
  return AXIOS({
    method: 'get',
    url: '/api/ubicaciones',
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getPaisAndProvincia (idPais,idProvincia) {
  return AXIOS({
    method: 'get',
    url: '/api/getPaisAndProvincia',
    params: { 
      idPais: idPais,
      idProvincia: idProvincia,
     },
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getPaises () {
  return AXIOS({
    method: 'get',
    url: '/api/ubicaciones/paises',
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getProvincias () {
  return AXIOS({
    method: 'get',
    url: '/api/ubicaciones/provincias',
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

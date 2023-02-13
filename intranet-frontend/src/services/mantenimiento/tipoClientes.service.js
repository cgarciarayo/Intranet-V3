import { AXIOS } from '@/plugins/axios'

export const tipoclientesService = {
  getAllTipoCliente,
  createTipoCliente,
  bajaTipoCliente,
  updateTipoCliente,
  activateTipoCliente
}

// executes the request to get all positions
function getAllTipoCliente (filtroActivo) {
  return AXIOS({
    method: 'get',
    url: '/api/tiposCliente',
    params: { filtroActivo: filtroActivo },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new position
function createTipoCliente (tipoCliente) {
  return AXIOS({
    method: 'post',
    url: '/api/tiposCliente',
    data: JSON.stringify({ nombre: tipoCliente.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new position
function bajaTipoCliente (idTipoCliente) {
  return AXIOS({
    method: 'put',
    url: '/api/tiposCliente/' + idTipoCliente,
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function activateTipoCliente (tipoCliente) {

  return AXIOS({
    method: 'put',
    url: '/api/activarTipoCliente',
    data: tipoCliente,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update a position
function updateTipoCliente (tipoCliente) {
  return AXIOS({
    method: 'put',
    url: '/api/tiposCliente/',
    data: JSON.stringify({ idTipoCliente: tipoCliente.idTipoCliente, nombre: tipoCliente.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

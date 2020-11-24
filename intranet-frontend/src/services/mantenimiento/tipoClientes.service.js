import { AXIOS } from '@/plugins/axios'

export const clientesService = {
  getAllTipoCliente,
  createTipoCliente,
  bajaTipoCliente,
  updateTCliente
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
function createTipoCliente (tcliente) {
  console.log(tcliente)
  console.log(tcliente.nombre)
  return AXIOS({
    method: 'post',
    url: '/api/tiposCliente',
    data: JSON.stringify({ nombre: tcliente.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new position
function bajaTipoCliente (idTipoCli) {
  return AXIOS({
    method: 'delete',
    url: '/api/tiposCliente/' + idTipoCli,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update a position
function updateTCliente (tcliente) {
  console.log(tcliente)
  console.log(tcliente.idTipoCli)
  console.log(tcliente.nombre)
  console.log(tcliente.idCiaUsuarioAlta)
  return AXIOS({
    method: 'put',
    url: '/api/tiposCliente',
    data: JSON.stringify({ idTipoCli: tcliente.idTipoCli, nombre: tcliente.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

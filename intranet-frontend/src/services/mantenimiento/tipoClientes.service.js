import { AXIOS } from '@/plugins/axios'

export const clientesService = {
  retrieveTCliente,
  addTCliente,
  deleteTCliente,
  updateTCliente
}

// executes the request to get all positions
function retrieveTCliente (filterActive) {
  return AXIOS({
    method: 'get',
    url: '/api/tiposCliente',
    params: { filterActive: filterActive },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new position
function addTCliente (tcliente) {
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
function deleteTCliente (idTipoCliente) {
  return AXIOS({
    method: 'delete',
    url: '/api/tiposCliente/' + idTipoCliente,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update a position
function updateTCliente (tcliente) {
  console.log(tcliente)
  console.log(tcliente.idTipoCliente)
  console.log(tcliente.nombre)
  console.log(tcliente.idCiaUsuarioAlta)
  return AXIOS({
    method: 'put',
    url: '/api/tiposCliente',
    data: JSON.stringify({ idTipoCliente: tcliente.idTipoCliente, nombre: tcliente.nombre, idCiaUsuarioAlta: tcliente.idCiaUsuarioAlta }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

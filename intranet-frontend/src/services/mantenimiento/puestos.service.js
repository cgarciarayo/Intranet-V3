import { AXIOS } from '@/plugins/axios'

export const puestosService = {
  retrievePositions,
  addPosition,
  deletePosition,
  updatePosition,
  retrievePositionById
}

// executes the request to get all positions
function retrievePositions (filtroActivo) {
  return AXIOS({
    method: 'get',
    url: '/api/puestos',
    params: { filtroActivo: filtroActivo },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new position
function addPosition (position) {
  console.log(position)
  console.log(position.nombre)
  console.log(position.conRentabilidad)
  console.log(position.costeHora)
  return AXIOS({
    method: 'post',
    url: '/api/puestos',
    data: JSON.stringify({ nombre: position.nombre, conRentabilidad: position.conRentabilidad, costeHora: position.costeHora }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to delete an existing position
function deletePosition (id) {
  console.log(id)
  return AXIOS({
    method: 'delete',
    url: '/api/puestos/' + id,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update an existing position
function updatePosition (position) {
  return AXIOS({
    method: 'put',
    url: '/api/puestos',
    // data: JSON.stringify({ id: position.idPuesto, descripcion: position.descripcion, costeHora: position.costeHora }),
    data: position,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function retrievePositionById (id) {
  console.log(id)
  return AXIOS({
    method: 'get',
    url: '/api/puestos/' + id,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

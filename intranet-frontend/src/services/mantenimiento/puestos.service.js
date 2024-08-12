import { AXIOS } from '@/plugins/axios'

export const puestosService = {
  retrievePositions,
  addPosition,
  eliminarPuesto,
  updatePosition,
  activatePosition,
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
  return AXIOS({
    method: 'post',
    url: '/api/puestos',
    data: JSON.stringify({ 
      nombre: position.nombre,
      conRentabilidad: position.conRentabilidad,
      costeHora: position.costeHora,
      fechaInicioAplicacion: position.fechaInicioAplicacion }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to delete an existing position
function eliminarPuesto (id) {

  return AXIOS({
    method: 'put',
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
     data: JSON.stringify(position), // JSON.stringify({ id: sector.id, descripcionSubsector: sector.descripcionSubsector, usuarioAlta: sector.usuarioAlta }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function activatePosition (position) {

  return AXIOS({
    method: 'put',
    url: '/api/activarPuestos',
    data: position,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


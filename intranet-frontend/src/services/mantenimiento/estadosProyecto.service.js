import { AXIOS } from '@/plugins/axios'

export const estadosProyectoService = {
  retrieveEstadosProyecto,
  addEstadosProyecto,
  deleteEstadosProyecto,
  updateEstadosProyecto,
  getEstadosProyectoForActiveOrAllProjects,
  activateEstadoProyecto
}

// executes the request to get all Proyect states
function retrieveEstadosProyecto ( filterActive ) {
  return AXIOS({
    method: 'get',
    url: '/api/estadosProyecto',
    params: { filterActive: filterActive },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEstadosProyectoForActiveOrAllProjects ( filterActive ) {
  return AXIOS({
    method: 'get',
    url: '/api/estadosProyectoForActiveOrAllProjects',
    params: { filterActive: filterActive },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function activateEstadoProyecto (estadoProyecto) {

  return AXIOS({
    method: 'put',
    url: '/api/activarEstadosProyecto',
    data: estadoProyecto,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// executes the request to add a new Proyect state
function addEstadosProyecto (estadosProyecto) {

  return AXIOS({
    method: 'post',
    url: '/api/estadosProyecto',
    data: JSON.stringify({ nombre: estadosProyecto.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new Proyect state
function deleteEstadosProyecto (idEstadoProyecto) {
  return AXIOS({
    method: 'delete',
    url: '/api/estadosProyecto/' + idEstadoProyecto,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update a Proyect state
function updateEstadosProyecto (estadosProyecto) {
  return AXIOS({
    method: 'put',
    url: '/api/estadosProyecto',
    data: estadosProyecto,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

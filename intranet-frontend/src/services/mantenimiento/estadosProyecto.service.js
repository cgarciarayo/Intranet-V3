import { AXIOS } from '@/plugins/axios'

export const estadosProyectoService = {
  retrieveEstadosProyecto,
  retrieveEstadosProyectoList,
  addEstadosProyecto,
  deleteEstadosProyecto,
  updateEstadosProyecto,
  getEstadosProyectoForActiveOrAllProjects,
  activateEstadoProyecto
}

// executes the request to get all Proyect states
function retrieveEstadosProyecto ( pageOptions,filterActive ) {
  return AXIOS({
    method: 'get',
    url: '/api/estadosProyecto',
    params: { 
      page:pageOptions.page,
      size:pageOptions.itemsPerPage,
      sort:pageOptions.sorting,
      filterActive: filterActive,
     },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all Proyect states
function retrieveEstadosProyectoList (filterActive ) {
  return AXIOS({
    method: 'get',
    url: '/api/estadosProyectoList',
    params: { 
      filterActive: filterActive,
     },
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
    method: 'put',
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
    data: JSON.stringify({ nombre: estadosProyecto.nombre, idEstadoProyecto: estadosProyecto.idEstadoProyecto }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

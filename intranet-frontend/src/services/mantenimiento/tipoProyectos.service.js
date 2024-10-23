import { AXIOS } from '@/plugins/axios'

export const tiposProyectosService = {
  activarTiposProyecto,
  retrieveTiposProyectos,
  addTipoProyecto,
  deleteTipoProyecto,
  updateTipoProyecto
}

/**
 * Ejecuta la solicitud que activa un tipo de proyecto
 */
function activarTiposProyecto (tiposProyecto) {
  return AXIOS({
      method: 'put',
      url: '/api/activarTiposProyecto',
      data: tiposProyecto,
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}

// executes the request to get all projectTypes
function retrieveTiposProyectos (filterActive) {
  return AXIOS({
    method: 'get',
    url: '/api/tiposProyecto',
    params: { filterActive: filterActive },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new projectType
function addTipoProyecto (projectType) {
  return AXIOS({
    method: 'post',
    url: '/api/tiposProyecto',
    data: JSON.stringify({ nombre: projectType.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new projectType
function deleteTipoProyecto (id) {
  return AXIOS({
    method: 'delete',
    url: '/api/tiposProyecto/' + id,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update a projectType
function updateTipoProyecto (projectType) {

  return AXIOS({
    method: 'put',
    url: '/api/tiposProyecto',
    data: JSON.stringify({ idTipoProyecto: projectType.idTipoProyecto, nombre: projectType.nombre, idCiaUsuarioAlta: projectType.idCiaUsuarioAlta, fechaAlta: projectType.fechaAlta }), // Modificar fechaAlta tras la refactorizacion
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

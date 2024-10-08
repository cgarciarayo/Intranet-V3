// tipoProyectos.service.js
import { AXIOS } from '@/plugins/axios';

export const tiposProyectosService = {
  getAllTiposProyectos,
  addTipoProyecto,
  deleteTipoProyecto,
  updateTipoProyecto,
  dischargeTipoProyecto,
  activateTipoProyecto
};

// Función para obtener todos los tipos de proyecto con filtro
function getAllTiposProyectos(filterActive) {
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

// Función para agregar un nuevo tipo de proyecto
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

// Función para eliminar un tipo de proyecto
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

// Función para actualizar un tipo de proyecto
function updateTipoProyecto (projectType) {
  return AXIOS({
    method: 'put',
    url: '/api/tiposProyecto',
    data: JSON.stringify({ 
      idTipoProyecto: projectType.idTipoProyecto, 
      nombre: projectType.nombre, 
      idCiaUsuarioAlta: projectType.idCiaUsuarioAlta, 
      fechaAlta: projectType.fechaAlta 
    }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// Función para crear un tipo de proyecto (si es diferente de addTipoProyecto)
function createTipoProyecto (tipoProyecto) {
  return AXIOS({
    method: 'post',
    url: '/api/tiposProyecto',
    data: JSON.stringify({ nombre: tipoProyecto.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// Función para dar de baja un tipo de proyecto
function dischargeTipoProyecto (idTipoProyecto) {
  return AXIOS({
    method: 'put',
    url: '/api/tiposProyecto/' + idTipoProyecto,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// Función para activar un tipo de proyecto
function activateTipoProyecto (tipoProyecto) {
  return AXIOS({
    method: 'put',
    url: '/api/activarTipoProyecto',
    data: tipoProyecto,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
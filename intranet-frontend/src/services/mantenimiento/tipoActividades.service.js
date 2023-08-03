import { AXIOS } from '@/plugins/axios'

export const tipoActividadService = {
  retrieveActivities,
  retrieveActivitiesProyecto0,
  retrieveActivitiesProyecto,
  retrieveIAActivities,
  getAllActiveActivityTypesOnDateRange,
  addActivity,
  deleteActivity,
  updateActivity,
  activateTipoActividad,
  retrieveActivitiesProyectoEstado,
  retrieveActivitiesPermission
}

// executes the request to get all activities
function retrieveActivities (filterActive) {
  return AXIOS({
    method: 'get',
    url: '/api/tipoActividad',
    params: { filterActive: filterActive },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// executes the request to get all activities
function retrieveActivitiesProyecto0 (filterActive) {
  return AXIOS({
    method: 'get',
    url: '/api/tipoActividadProyecto0',
    params: { filterActive: filterActive },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// executes the request to get one activities
function retrieveActivitiesProyecto (filterActive) {
  return AXIOS({
    method: 'get',
    url: '/api/tipoActividadProyecto',
    params: {filterActive: filterActive },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// executes the request to get two activities
function retrieveActivitiesProyectoEstado (filterActive) {
  return AXIOS({
    method: 'get',
    url: '/api/tipoActividadProyectoEstado',
    params: {filterActive: filterActive },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all IA activities
function retrieveIAActivities () {
  return AXIOS({
    method: 'get',
    url: '/api/tipoActividadIA',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all active activity types on date range
function  getAllActiveActivityTypesOnDateRange (startDate, endDate) {
  return AXIOS({
    method: 'get',
    url: '/api/tiposActividad/activos/rangoFechas',
    params: { fechaInicio: startDate, fechaFin: endDate },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function activateTipoActividad (tipoActividad) {

  return AXIOS({
    method: 'put',
    url: '/api/activarTipoActividad',
    data: tipoActividad,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new activity
function addActivity (activity) {
  return AXIOS({
    method: 'post',
    url: '/api/tipoActividad',
    data: JSON.stringify({ nombre: activity.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to remove an activity
function deleteActivity (idTipoActividad) {
  return AXIOS({
    method: 'put',
    url: '/api/tipoActividad/' + idTipoActividad,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update an activity
function updateActivity (activity) {
  return AXIOS({
    method: 'put',
    url: '/api/tipoActividad',
    data: JSON.stringify({ idTipoActividad: activity.idTipoActividad, nombre: activity.nombre, idCiaUsuarioAlta: activity.idCiaUsuarioAlta }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function retrieveActivitiesPermission(){
  return AXIOS({
    methor:'get',
    url:'api/actividadesPermisos',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
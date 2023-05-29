import { AXIOS } from '@/plugins/axios'

export const unidadesEjecucionService = {
  getAllUnidadesEjecucion,
  getAllUnits,
  getEU,
  getUnidadesEjecicion,
  getAllActiveExecutionUnitsOnDateRange,
  addEU,
  updateEU,
  deleteEU,
  getListEUByEmployee,
  getListEUFromProjectsByCurrentUser,
  activateUnidadEjecucion
}



function  getAllUnidadesEjecucion (originView) {
  return AXIOS({
      method: 'get',
      url: '/api/lista/unidadesEjecucionEmpleados',
      params: {vistaOrigen: originView},
      headers: {
          'Content-Type': 'application/x-www-form-urlencoded',
          Authorization: sessionStorage.getItem('token')
      }
  })
}

//
function getAllUnits(){
  return AXIOS({
    method: 'get',
    url: '/api/lista/unidadesEjecucion',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all execution units filtered by active
function getEU (active) {
  return AXIOS({
    method: 'get',
    url: '/api/unidadesEjecucion',
    params: { filtroActivo: active },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all execution units filtered by active
function getUnidadesEjecicion (active, userTextFilter, pageOptions) {
  return AXIOS({
    method: 'get',
    url: '/api/unidadesEjecucion/paginado',
    params: {
      activos: active,
      page:pageOptions.page,
      size:pageOptions.itemsPerPage,
      sort:pageOptions.sorting,
      userTextFilter:userTextFilter
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all active execution units on date range
function  getAllActiveExecutionUnitsOnDateRange (startDate, endDate) {
  return AXIOS({
    method: 'get',
    url: '/api/unidadesEjecucion/activas/rangoFechas',
    params: { fechaInicio: startDate, fechaFin: endDate },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function activateUnidadEjecucion (unidadEjecucion) {

  return AXIOS({
    method: 'put',
    url: '/api/unidadesEjecucionActivar',
    data: unidadEjecucion,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new execution unit
function addEU (eu) {
  return AXIOS({
    method: 'post',
    url: '/api/unidadesEjecucion/',
    data: JSON.stringify({ nombre: eu.nombre, idCiaDirector: eu.idCiaDirector, idCiaPM: eu.idCiaPM }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update an existing execution unit
function updateEU (eu) {
  return AXIOS({
    method: 'put',
    url: '/api/unidadesEjecucion/',
    data: JSON.stringify({ idUnidadEjecucion: eu.idUnidadEjecucion, nombre: eu.nombre, idCiaDirector: eu.idCiaDirector, idCiaPM: eu.idCiaPM }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to delete an existing execution unit
function deleteEU (id) {
  return AXIOS({
    method: 'put',
    url: '/api/unidadesEjecucion/' + id,
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}


// executes the request to get all execution units assigned to the employee
function getListEUByEmployee () {
  return AXIOS({
    method: 'get',
    url: '/api/unidadesEjecucionPorEmpleado',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getListEUFromProjectsByCurrentUser (fromActiveProjects) {
  return AXIOS({
    method: 'get',
    url: '/api/unidadesEjecucionFromProjectsByCurrentUser',
    params:{
      fromActiveProjects: fromActiveProjects,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


import { AXIOS } from '@/plugins/axios'

export const vacacionesService = {
    saveRequests,
    deleteRequest,
    getRequests,
    getTotalVacations,
    getConsumedVacations,
    getVacationCalendar,
    getValidateByPL,
    getValidateByManager,
    getValidateByRRHH,
}
function saveRequests (peticionesList) {
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/solicitud',
        data: JSON.stringify(peticionesList),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function deleteRequest(idPeticionesVacaciones){
    return AXIOS({
        method: 'delete',
        url: '/api/vacaciones/solicitud/' + idPeticionesVacaciones,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getRequests () {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/solicitud',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getTotalVacations () {
    return AXIOS({
        method: 'get',
        url: '/api/empleados/vacacionesDisponibles',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getConsumedVacations () {
    return AXIOS({
        method: 'get',
        url: '/api/empleados/vacacionesConsumidas',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to get all days
function getVacationCalendar () {
    return AXIOS({
        method: 'get',
        url: 'api/vacaciones/calendario',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// *********************** VLAIDACION **************************
function getValidateByPL () {
  return AXIOS({
      method: 'get',
      url: '/api/vacaciones/validacionVacaciones',
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}

function getValidateByManager () {
  return AXIOS({
      method: 'get',
      url: '/api/vacaciones/validacionVacacionesManager',
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}

function getValidateByRRHH () {
  return AXIOS({
      method: 'get',
      url: '/api/vacaciones/validacionVacacionesRRHH',
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}
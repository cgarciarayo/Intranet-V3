import { AXIOS } from '@/plugins/axios'

export const vacacionesService = {
    saveRequests,
    cancelVacationRequest,
    getRequests,
    getUserVacationData,
    getVacationCalendar,
    getValidateByPL,
    getValidateByManager,
    getValidateByRRHH,

}
function saveRequests (solicitudesVacacionesList) {
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/solicitud',
        data: JSON.stringify(solicitudesVacacionesList),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function cancelVacationRequest(idSolicitudVacationes){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/solicitud/' + idSolicitudVacationes,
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

function getUserVacationData() {
    return AXIOS({
        method: 'get',
        url: '/api/empleados/loggedIn',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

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
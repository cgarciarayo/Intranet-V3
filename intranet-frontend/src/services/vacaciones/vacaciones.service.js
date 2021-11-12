import { AXIOS } from '@/plugins/axios'

export const vacacionesService = {
    saveVacationRequests,
    cancelVacationRequest,
    acceptRequest,
    rejectRequest,
    getVacationRequest,
    getVacationCalendar,
    getValidateByPL,
    getValidateByManager,
    getSolicitudesVacacionesPendienteValidarPLManager,
    getSolicitudVacacionesByIdEstadoVacaciones,

}
function saveVacationRequests (fechasSeleccionadas) {
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/solicitud',
        data: fechasSeleccionadas,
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
function acceptRequest(idSolicitudVacationes){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/solicitud/' + idSolicitudVacationes,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function rejectRequest(idSolicitudVacationes){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/solicitud/' + idSolicitudVacationes,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getVacationRequest () {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/solicitud',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getVacationCalendar (year) {
    return AXIOS({
        method: 'get',
        url: 'api/vacaciones/calendario',
        params: {year: year},
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// *********************** VALIDACION **************************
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

function getSolicitudesVacacionesPendienteValidarPLManager () {
  return AXIOS({
      method: 'get',
      url: '/api/vacaciones/validacionVacacionesPLManager',
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}

function getSolicitudVacacionesByIdEstadoVacaciones(idEstadoVacaciones) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/idEstadoVacaciones',
        params:{idEstadoVacaciones:idEstadoVacaciones},
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
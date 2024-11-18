import { AXIOS } from '@/plugins/axios'

export const vacacionesService = {
    saveVacationRequests,
    cancelVacationRequest,
    getVacationRequest,
    getVacationRequestEstado,
    getVacationCalendar,
    getValidateByPL,
    getValidateByManager,
    getSolicitudesVacacionesPendienteValidarPLManager,
    getSolicitudesVacacionesPendienteValidarRRHH,
    getSolicitudVacacionesByIdEstadoVacaciones,
    getSolicitudVacacionesPageableByIdEstadoVacaciones,
    getSolicitudesTeamWork,
    acceptValidationVacaction,
    rejectValidationVacation,
    getVacationRequestQuery,
    exportConsulta,
    responseValidationRequestFormPL,
    responseValidationRequestFormManager,
    getPastVacationDays,
    exportConsultaDiasVacacionesPasadas,
    getOverlaps,
    getProyectosRt,
    getSolicitudVacacionesEmpleadoValidadas,
    exportVacacionesRestantes,
    solicitudesVacacionesByManager
}
function saveVacationRequests(fechasSeleccionadas, idCiaEmpleado,vista) {
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/solicitud',
        data: fechasSeleccionadas,
        params: {idCiaEmpleado: idCiaEmpleado,vista: vista},
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function cancelVacationRequest(idSolicitudVacationes, idCiaEmpleado){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/solicitud/' + idSolicitudVacationes,
        params: {idCiaEmpleado: idCiaEmpleado},
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getVacationRequest (idCiaEmpleado,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/solicitud',
        params: {
            userLogged:userLogged,
            idCiaEmpleado: idCiaEmpleado
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getVacationRequestEstado (idCiaEmpleado,idEstadoVacaciones,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/solicitudes',
        params: {
            idCiaEmpleado: idCiaEmpleado,
            userLogged:userLogged,
            idEstadoVacaciones: idEstadoVacaciones
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getVacationCalendar (year, idCiaEmpleado,userLogged) {
    return AXIOS({
        method: 'get',
        url: 'api/vacaciones/calendario',
        params: {
            year: year, 
            userLogged: userLogged,
            idCiaEmpleado: idCiaEmpleado},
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

function solicitudesVacacionesByManager () {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/solicitudesVacacionesManager',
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
function getSolicitudesVacacionesPendienteValidarRRHH () {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/validacionVacacionesRRHH',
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

function getSolicitudVacacionesPageableByIdEstadoVacaciones(pageable,idEstadoVacaciones,filter) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/byEstadoPageable',
        params:{
            page:pageable.page,
            size:pageable.itemsPerPage,
            sort:pageable.sortBy,
            idEstadoVacaciones:idEstadoVacaciones,
            filter: filter
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getSolicitudVacacionesEmpleadoValidadas() {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/vacacionesEmpleadoValidadas',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getSolicitudesTeamWork() {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/solicitudesTeamWork',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function acceptValidationVacaction(idSolicitudVacaciones, validacionesVacacionesDTO){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/' + idSolicitudVacaciones,
        data: validacionesVacacionesDTO,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function rejectValidationVacation(idSolicitudVacaciones, validacionesVacacionesDTO){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/' + idSolicitudVacaciones,
        data: validacionesVacacionesDTO,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function responseValidationRequestFormPL(idSolicitud, isValidated, comment){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/validacionVacacionesPL',
        data: {
            idSolicitud: idSolicitud,
            isValidada: isValidated,
            comentario: comment,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function responseValidationRequestFormManager(idSolicitud, isValidated, comment){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/validacionVacacionesManager',
        data: {
            idSolicitud: idSolicitud,
            isValidada: isValidated,
            comentario: comment,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// *********************** CONSULTA **************************
function getVacationRequestQuery(originView, idEmpleadosList, idProyectos, idManagersList, fechaInicio, fechaFin, estado){
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/consulta/' + originView,
        params: {
            idEmpleadosList: idEmpleadosList,
            idProyectos: idProyectos,
            idManagersList: idManagersList,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            estado: estado,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function exportConsulta(originView, idEmpleadosList, idProyectos, idManagersList, fechaInicio, fechaFin, estado, proyectos){
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/consulta/' + originView + '/exportarInforme',
        params: {
            idEmpleadosList: idEmpleadosList,
            idProyectos: idProyectos,
            idManagersList: idManagersList,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            estado: estado,
            proyectos: proyectos
        },
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getPastVacationDays(idCiaEmpleado, idEmpleadosList, idRTsList){
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/consultaDiasVacacionesPasadas',
        params: {
          idCiaEmpleado: idCiaEmpleado,
          idEmpleadosList: idEmpleadosList,
            idRTsList: idRTsList,
        },

        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportConsultaDiasVacacionesPasadas(idCiaEmpleado, idEmpleadosList, idRTsList){
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/consultaDiasVacacionesPasadas/exportarInforme',
        params: {
            idCiaEmpleado: idCiaEmpleado,
            idEmpleadosList: idEmpleadosList,
            idRTsList: idRTsList,
        },

        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportVacacionesRestantes(listaVacacionesRestantes, originView){
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/consultaVacacionesRestantes/' + originView + '/exportarInforme',
        data: listaVacacionesRestantes,
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getOverlaps(idSolicitud){
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/findOverlaps',
        params: {
            idSolicitud:idSolicitud
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getProyectosRt(idSolicitud){
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/findOverlapsProyectos',
        params: {
            idSolicitud:idSolicitud
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

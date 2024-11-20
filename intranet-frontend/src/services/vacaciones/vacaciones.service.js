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
function saveVacationRequests(fechasSeleccionadas, idCiaEmpleado,vista, userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/solicitud',
        data: fechasSeleccionadas,
        params: {
            userLogged:userLogged,
            idCiaEmpleado: idCiaEmpleado,
            vista: vista
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function cancelVacationRequest(idSolicitudVacationes, idCiaEmpleado, userLogged){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/solicitud/' + idSolicitudVacationes,
        params: {
            userLogged:userLogged,
            idCiaEmpleado: idCiaEmpleado
        },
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
            userLogged:userLogged,
            idCiaEmpleado: idCiaEmpleado,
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
            idCiaEmpleado: idCiaEmpleado,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// *********************** VALIDACION **************************
function getValidateByPL (userLogged) {
  return AXIOS({
      method: 'get',
      url: '/api/vacaciones/validacionVacaciones',
      params: {
        userLogged:userLogged,
      },  
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}

function getValidateByManager (userLogged) {
  return AXIOS({
      method: 'get',
      url: '/api/vacaciones/validacionVacacionesManager',
      params: {
        userLogged:userLogged,
      }, 
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}

function solicitudesVacacionesByManager (userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/solicitudesVacacionesManager',
        params: {
            userLogged:userLogged,
          }, 
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getSolicitudesVacacionesPendienteValidarPLManager (userLogged) {
  return AXIOS({
      method: 'get',
      url: '/api/vacaciones/validacionVacacionesPLManager',
      params: {
        userLogged:userLogged,
      }, 
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}
function getSolicitudesVacacionesPendienteValidarRRHH (userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/validacionVacacionesRRHH',
        params: {
            userLogged:userLogged,
          }, 
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getSolicitudVacacionesByIdEstadoVacaciones(idEstadoVacaciones, userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/idEstadoVacaciones',
        params:{
            userLogged:userLogged,
            idEstadoVacaciones:idEstadoVacaciones
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getSolicitudVacacionesPageableByIdEstadoVacaciones(pageable, idEstadoVacaciones, filter, userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/byEstadoPageable',
        params:{
            userLogged:userLogged,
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

function getSolicitudVacacionesEmpleadoValidadas(userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/vacacionesEmpleadoValidadas',
        params: {
            userLogged:userLogged,
          }, 
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getSolicitudesTeamWork(userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/solicitudesTeamWork',
        params: {
            userLogged:userLogged,
          }, 
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function acceptValidationVacaction(idSolicitudVacaciones, validacionesVacacionesDTO, userLogged){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/' + idSolicitudVacaciones,
        data: validacionesVacacionesDTO,
        params: {
            userLogged:userLogged,
        }, 
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function rejectValidationVacation(idSolicitudVacaciones, validacionesVacacionesDTO, userLogged){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/' + idSolicitudVacaciones,
        data: validacionesVacacionesDTO,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function responseValidationRequestFormPL(idSolicitud, isValidated, comment,userLogged){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/validacionVacacionesPL',
        data: {
            idSolicitud: idSolicitud,
            isValidada: isValidated,
            comentario: comment,
        },
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function responseValidationRequestFormManager(idSolicitud, isValidated, comment,userLogged){
    return AXIOS({
        method: 'put',
        url: '/api/vacaciones/validacionVacacionesManager',
        data: {
            idSolicitud: idSolicitud,
            isValidada: isValidated,
            comentario: comment,
        },
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// *********************** CONSULTA **************************
function getVacationRequestQuery(originView, idEmpleadosList, idProyectos, idManagersList, fechaInicio, fechaFin, estado,userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/consulta/' + originView,
        params: {
            userLogged:userLogged,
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
function exportConsulta(originView, idEmpleadosList, idProyectos, idManagersList, fechaInicio, fechaFin, estado, proyectos,userLogged){
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/consulta/' + originView + '/exportarInforme',
        params: {
            userLogged:userLogged,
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

function getPastVacationDays(idCiaEmpleado, idEmpleadosList, idRTsList,userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/consultaDiasVacacionesPasadas',
        params: {
            idCiaEmpleado: idCiaEmpleado,
            idEmpleadosList: idEmpleadosList,
            idRTsList: idRTsList,
            userLogged:userLogged,
        },

        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportConsultaDiasVacacionesPasadas(idCiaEmpleado, idEmpleadosList, idRTsList,userLogged){
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/consultaDiasVacacionesPasadas/exportarInforme',
        params: {
            idCiaEmpleado: idCiaEmpleado,
            idEmpleadosList: idEmpleadosList,
            idRTsList: idRTsList,
            userLogged:userLogged,
        },

        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportVacacionesRestantes(listaVacacionesRestantes, originView,userLogged){
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/consultaVacacionesRestantes/' + originView + '/exportarInforme',
        data: listaVacacionesRestantes,
        params: {
            userLogged:userLogged,
        },
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getOverlaps(idSolicitud,userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/findOverlaps',
        params: {
            userLogged:userLogged,
            idSolicitud:idSolicitud
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getProyectosRt(idSolicitud,userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/findOverlapsProyectos',
        params: {
            userLogged:userLogged,
            idSolicitud:idSolicitud
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

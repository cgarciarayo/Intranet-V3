import { AXIOS } from '@/plugins/axios'

export const vacacionesService = {
    saveVacationRequests,
    cancelVacationRequest,
    getVacationRequest,
    getVacationCalendar,
    getValidateByPL,
    getValidateByManager,
    getSolicitudesVacacionesPendienteValidarPLManager,
    getSolicitudesVacacionesPendienteValidarRRHH,
    getSolicitudVacacionesByIdEstadoVacaciones,
    getSolicitudesTeamWork,
    acceptValidationVacaction,
    rejectValidationVacation,
    getVacationRequestQuery,
    exportConsulta,
    //getVacationRequestQueryAdmin,
    responseValidationRequestFormPL,
    responseValidationRequestFormManager,
    //exportConsultaAdmin,
    //getVacationRequestQueryDirector,
    //exportConsultaDirector,
    //getVacationRequestQueryManager,
    //exportConsultaManager,
    getPastVacationDays,
    exportConsultaDiasVacacionesPasadas,
    //getVacationRequestQueryRT,
    //exportConsultaRT,
    getOverlaps,
}
function saveVacationRequests (fechasSeleccionadas, idCiaEmpleado) {
    return AXIOS({
        method: 'post',
        url: '/api/vacaciones/solicitud',
        data: fechasSeleccionadas,
        params: {idCiaEmpleado: idCiaEmpleado},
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

function getAdminUser() {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/adminUser',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getVacationRequest (idCiaEmpleado) {
    return AXIOS({
        method: 'get',
        url: '/api/vacaciones/solicitud',
        params: {idCiaEmpleado: idCiaEmpleado},
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getVacationCalendar (year, idCiaEmpleado) {
    return AXIOS({
        method: 'get',
        url: 'api/vacaciones/calendario',
        params: {year: year, idCiaEmpleado: idCiaEmpleado},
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
// function getVacationRequestQueryAdmin(idEmpleadosList, idRTsList, fechaInicio, fechaFin, estado){
//     return AXIOS({
//         method: 'get',
//         url: '/api/vacaciones/consultaVacacionesAdmin',
//         params: {
//             idEmpleadosList: idEmpleadosList,
//             idRTsList: idRTsList,
//             fechaInicio: fechaInicio,
//             fechaFin: fechaFin,
//             estado: estado,
//         },

//         headers: {
//             'Content-Type': 'application/json',
//             Authorization: sessionStorage.getItem('token')
//         }
//     })
// }

// function exportConsultaAdmin(idEmpleadosList, idRTsList, fechaInicio, fechaFin, estado){
//     return AXIOS({
//         method: 'post',
//         url: '/api/vacaciones/consultaVacacionesAdmin/exportarInforme',
//         params: {
//             idEmpleadosList: idEmpleadosList,
//             idRTsList: idRTsList,
//             fechaInicio: fechaInicio,
//             fechaFin: fechaFin,
//             estado: estado,
//         },

//         responseType: 'blob',
//         headers: {
//             'Content-Type': 'application/json',
//             Authorization: sessionStorage.getItem('token')
//         }
//     })
// }
// function getVacationRequestQueryDirector(idEmpleadosList, fechaInicio, fechaFin, estado){
//     return AXIOS({
//         method: 'get',
//         url: '/api/vacaciones/consultaVacacionesDirector',
//         params: {
//             idEmpleadosList: idEmpleadosList,
//             fechaInicio: fechaInicio,
//             fechaFin: fechaFin,
//             estado: estado,
//         },

//         headers: {
//             'Content-Type': 'application/json',
//             Authorization: sessionStorage.getItem('token')
//         }
//     })
// }

// function exportConsultaDirector(idEmpleadosList, fechaInicio, fechaFin, estado){
//     return AXIOS({
//         method: 'post',
//         url: '/api/vacaciones/consultaVacacionesDirector/exportarInforme',
//         params: {
//             idEmpleadosList: idEmpleadosList,
//             fechaInicio: fechaInicio,
//             fechaFin: fechaFin,
//             estado: estado,
//         },

//         responseType: 'blob',
//         headers: {
//             'Content-Type': 'application/json',
//             Authorization: sessionStorage.getItem('token')
//         }
//     })
// }

// function getVacationRequestQueryManager(idEmpleadosList, fechaInicio, fechaFin, estado){
//     return AXIOS({
//         method: 'get',
//         url: '/api/vacaciones/consultaVacacionesManager',
//         params: {
//             idEmpleadosList: idEmpleadosList,
//             fechaInicio: fechaInicio,
//             fechaFin: fechaFin,
//             estado: estado,
//         },

//         headers: {
//             'Content-Type': 'application/json',
//             Authorization: sessionStorage.getItem('token')
//         }
//     })
// }

// function exportConsultaManager(idEmpleadosList, fechaInicio, fechaFin, estado){
//     return AXIOS({
//         method: 'post',
//         url: '/api/vacaciones/consultaVacacionesManager/exportarInforme',
//         params: {
//             idEmpleadosList: idEmpleadosList,
//             fechaInicio: fechaInicio,
//             fechaFin: fechaFin,
//             estado: estado,
//         },

//         responseType: 'blob',
//         headers: {
//             'Content-Type': 'application/json',
//             Authorization: sessionStorage.getItem('token')
//         }
//     })
// }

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

// function getVacationRequestQueryRT(idEmpleadosList, idProyectos, fechaInicio, fechaFin, estado){
//     return AXIOS({
//         method: 'get',
//         url: '/api/vacaciones/consultaVacacionesRT',
//         params: {
//             idEmpleadosList: idEmpleadosList,
//             idProyectos: idProyectos,
//             fechaInicio: fechaInicio,
//             fechaFin: fechaFin,
//             estado: estado,
//         },

//         headers: {
//             'Content-Type': 'application/json',
//             Authorization: sessionStorage.getItem('token')
//         }
//     })
// }
// function exportConsultaRT(idEmpleadosList, idProyectos, fechaInicio, fechaFin, estado, proyectos){
//     return AXIOS({
//         method: 'post',
//         url: '/api/vacaciones/consultaVacacionesRT/exportarInforme',
//         params: {
//             idEmpleadosList: idEmpleadosList,
//             idProyectos: idProyectos,
//             fechaInicio: fechaInicio,
//             fechaFin: fechaFin,
//             estado: estado,
//             proyectos: proyectos
//         },

//         responseType: 'blob',
//         headers: {
//             'Content-Type': 'application/json',
//             Authorization: sessionStorage.getItem('token')
//         }
//     })
// }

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
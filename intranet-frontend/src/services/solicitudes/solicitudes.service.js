import {AXIOS} from "@/plugins/axios";

export const solicitudesService = {
    retrieveSolicitudesSobreesfuerzoValidacion,
    retrieveSolicitudSobreesfuerzoEstadoValidadas,
    retrieveSolicitudesSobreesfuerzoConsulta,
    validarSolicitudSobreesfuerzo,
    solicitudDiasSobreesfuerzoSave,
}

function retrieveSolicitudesSobreesfuerzoValidacion(userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/solicitudes/sobreesfuerzo/validacion',
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function retrieveSolicitudSobreesfuerzoEstadoValidadas(userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/solicitudes/sobreesfuerzo/estadoValidadas',
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function retrieveSolicitudesSobreesfuerzoConsulta (originView, pageOptions, textFilter, userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/solicitudes/sobreesfuerzo/consulta/' + originView,
        params: {
            page:pageOptions.page,
            size:pageOptions.itemsPerPage,
            sort:pageOptions.sorting,
            userLogged:userLogged,
            textFilter: textFilter
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
  }
function solicitudDiasSobreesfuerzoSave(sobreesfuezo, idEstado, userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/solicitudes/sobreesfuerzo/save',
        data: JSON.stringify({
            idSolicitudSE: sobreesfuezo.idSolicitudSE,
            idCiaEmpleado: sobreesfuezo.idCiaEmpleado,
            idCiaSolicitor: sobreesfuezo.idCiaSolicitor,
            idProyecto:sobreesfuezo.idProyecto,
            numeroDias: sobreesfuezo.numeroDias,
            justificacion: sobreesfuezo.justificacion,
            idEstado: idEstado,
            fechaAlta: sobreesfuezo.fechaAlta,
            fechaModi: sobreesfuezo.fechaModi,
            idCiaUsuarioModi: sobreesfuezo.idCiaUsuarioModi,
        }),
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })

}

function validarSolicitudSobreesfuerzo(solicitud, idEstado, motivoRechazo, userLogged) {
    return AXIOS({
        method: 'put',
        url: '/api/solicitudes/sobreesfuerzo/validacion',
        data: JSON.stringify({
            idSolicitudSE: solicitud.idSolicitudSE,
            idCiaEmpleado: solicitud.idCiaEmpleado,
            idCiaSolicitor: solicitud.idCiaSolicitor,
            numeroDias: solicitud.numeroDias,
            justificacion: solicitud.justificacion,
            idEstado: idEstado,
            fechaAlta: solicitud.fechaAlta,
            fechaModi: solicitud.fechaModi,
            idCiaUsuarioModi: solicitud.idCiaUsuarioModi,
        }),
        params: {
            userLogged:userLogged,
            motivoRechazo: motivoRechazo
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })


}
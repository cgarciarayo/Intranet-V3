import {AXIOS} from "@/plugins/axios";

export const solicitudesService = {
    retrieveSolicitudesSobreesfuerzoValidacion,
    retrieveSolicitudesSobreesfuerzoConsulta,
    // retrieveSolicitudesSobreesfuerzoConsultaManager,
    // retrieveSolicitudesSobreesfuerzoConsultaAdminPageable,
    validarSolicitudSobreesfuerzo,
    solicitudDiasSobreesfuerzoSave,
}

function retrieveSolicitudesSobreesfuerzoValidacion() {
    return AXIOS({
        method: 'get',
        url: '/api/solicitudes/sobreesfuerzo/validacion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function retrieveSolicitudesSobreesfuerzoConsulta (originView, pageOptions) {
    return AXIOS({
        method: 'get',
        url: '/api/solicitudes/sobreesfuerzo/consulta/' + originView,
        params: {
            page:pageOptions.page,
            size:pageOptions.itemsPerPage,
            sort:pageOptions.sorting,
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
  }
// function retrieveSolicitudesSobreesfuerzoConsultaManager() {
//   return AXIOS({
//       method: 'get',
//       url: '/api/solicitudes/sobreesfuerzo/consultaManager',
//       headers: {
//           'Content-Type': 'application/x-www-form-urlencoded',
//           Authorization: sessionStorage.getItem('token')
//       }
//   })
// }
// function retrieveSolicitudesSobreesfuerzoConsultaAdminPageable (pageOptions) {
//   return AXIOS({
//       method: 'get',
//       url: '/api/solicitudes/sobreesfuerzo/consultaAdmin',
//       params: {
//           page:pageOptions.page,
//           size:pageOptions.itemsPerPage,
//           sort:pageOptions.sorting,
//       },
//       headers: {
//           Authorization: sessionStorage.getItem('token')
//       }
//   })
// }
function solicitudDiasSobreesfuerzoSave(sobreesfuezo, idEstado) {
    return AXIOS({
        method: 'post',
        url: '/api/solicitudes/sobreesfuerzo/save',
        data: JSON.stringify({
            idSolicitudSE: sobreesfuezo.idSolicitudSE,
            idCiaEmpleado: sobreesfuezo.idCiaEmpleado,
            idCiaSolicitor: sobreesfuezo.idCiaSolicitor,
            idProyecto:sobreesfuezo.idProyectos,
            numeroDias: sobreesfuezo.numeroDias,
            justificacion: sobreesfuezo.justificacion,
            idEstado: idEstado,
            fechaAlta: sobreesfuezo.fechaAlta,
            fechaModi: sobreesfuezo.fechaModi,
            idCiaUsuarioModi: sobreesfuezo.idCiaUsuarioModi,
        }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })

}

function validarSolicitudSobreesfuerzo(solicitud, idEstado, motivoRechazo) {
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
        params: {motivoRechazo: motivoRechazo},
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })


}
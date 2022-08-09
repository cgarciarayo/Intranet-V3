import {AXIOS} from "@/plugins/axios";

export const solicitudesService = {
    retrieveSolicitudesSobreesfuerzoValidacion,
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
function solicitudDiasSobreesfuerzoSave(sobreesfuezo, idEstado) {
    let data = {
        //idSolicitudSE: sobreesfuezo.idSolicitudSE,
        idCiaEmpleado: sobreesfuezo.idCiaEmpleado,
        idCiaSolicitor: sobreesfuezo.idCiaSolicitor,
        numeroDias: sobreesfuezo.numeroDias,
        justificacion: sobreesfuezo.justificacion,
        idEstado: idEstado,
        //fechaAlta: sobreesfuezo.fechaAlta,
        fechaModi: sobreesfuezo.fechaModi,
        idCiaUsuarioModi: sobreesfuezo.idCiaUsuarioModi,
    }
    console.log(data)
    return AXIOS({
        method: 'post',
        url: '/api/solicitudes/sobreesfuerzo/save',
        data: JSON.stringify({
            //idSolicitudSE: sobreesfuezo.idSolicitudSE,
            idCiaEmpleado: sobreesfuezo.idCiaEmpleado,
            idCiaSolicitor: sobreesfuezo.idCiaSolicitor,
            numeroDias: sobreesfuezo.numeroDias,
            justificacion: sobreesfuezo.justificacion,
            idEstado: idEstado,
            //fechaAlta: sobreesfuezo.fechaAlta,
            //fechaModi: sobreesfuezo.fechaModi,
            //idCiaUsuarioModi: sobreesfuezo.idCiaUsuarioModi,
        }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })

}

function validarSolicitudSobreesfuerzo(solicitud, idEstado, motivo) {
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
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })


}
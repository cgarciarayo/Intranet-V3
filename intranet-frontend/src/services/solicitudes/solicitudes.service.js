import {AXIOS} from "@/plugins/axios";

export const solicitudesService = {
  retrieveSolicitudesSobreesfuerzoValidacion,
  validarSolicitudSobreesfuerzo,
}

function retrieveSolicitudesSobreesfuerzoValidacion(){
  return AXIOS({
    method: 'get',
    url: '/api/solicitudes/sobreesfuerzo/validacion',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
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
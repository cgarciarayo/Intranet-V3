import {AXIOS} from "@/plugins/axios";

export const solicitudesService = {
  retrieveSolicitudesSobreesfuerzoValidacion,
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

function retrieveDomicilioHabitual(idCiaEmpleado) {
  return AXIOS({
    method: 'get',
    url: '/api/domicilios/empleado/habitual',
    params: { idCiaEmpleado: idCiaEmpleado },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function retrieveDomicilioProvisional(idCiaEmpleado) {
  return AXIOS({
    method: 'get',
    url: '/api/domicilios/empleado/provisional',
    params: { idCiaEmpleado: idCiaEmpleado },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function createDomicilio (domicilio){
  return AXIOS({
    method: 'post',
    url: '/api/domicilios/nuevo',
    data: JSON.stringify({
      idDomicilio: null,
      idCiaEmpleado: domicilio.idCiaEmpleado,
      idPais: domicilio.idPais,
      idProvincia: domicilio.idProvincia,
      localidad: domicilio.localidad,
      codigoPostal: domicilio.codigoPostal,
      direccion: domicilio.direccion,
      fechaInicio: domicilio.fechaInicio,
      fechaFin: domicilio.fechaFin,
      idTipoDomicilio: domicilio.idTipoDomicilio,
      fechaAlta: domicilio.fechaAlta,
      idCiaUsuarioAlta: domicilio.idCiaUsuarioAlta,
      fechaModi: domicilio.fechaModi,
      idCiaUsuarioModi: domicilio.idCiaUsuarioModi,
    }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function updateDomicilio (domicilio) {
  return AXIOS({
    method: 'put',
    url: '/api/domicilios/update',
    data: JSON.stringify({
      idDomicilio: domicilio.idDomicilio,
      idCiaEmpleado: domicilio.idCiaEmpleado,
      idPais: domicilio.idPais,
      idProvincia: domicilio.idProvincia,
      localidad: domicilio.localidad,
      codigoPostal: domicilio.codigoPostal,
      direccion: domicilio.direccion,
      fechaInicio: domicilio.fechaInicio,
      fechaFin: domicilio.fechaFin,
      idTipoDomicilio: domicilio.idTipoDomicilio,
      fechaAlta: domicilio.fechaAlta,
      idCiaUsuarioAlta: domicilio.idCiaUsuarioAlta,
      fechaModi: domicilio.fechaModi,
      idCiaUsuarioModi: domicilio.idCiaUsuarioModi,
    }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
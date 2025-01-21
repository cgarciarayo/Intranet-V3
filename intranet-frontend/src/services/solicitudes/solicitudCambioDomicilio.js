import { AXIOS } from "@/plugins/axios";

export const solicitudCambioDomicilio = {
  retrieveDomicilioHabitual,
  retrieveDomicilioProvisional,
  createDomicilio,
  updateDomicilio,
};

function retrieveDomicilioHabitual(idCiaEmpleado,userLogged) {
  return AXIOS({
    method: "get",
    url: "/api/domicilios/empleado/habitual",
    params: { 
      idCiaEmpleado: idCiaEmpleado,
      userLogged:userLogged,
    },
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function retrieveDomicilioProvisional(idCiaEmpleado,userLogged) {
  return AXIOS({
    method: "get",
    url: "/api/domicilios/empleado/provisional",
    params: { 
      idCiaEmpleado: idCiaEmpleado,
      userLogged:userLogged,
    },
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function createDomicilio(domicilio,userLogged) {
  return AXIOS({
    method: "post",
    url: "/api/domicilios/nuevo",
    data: JSON.stringify({
      idCiaEmpleado: domicilio.idCiaEmpleado,
      idPais: domicilio.idPais,
      idProvincia: domicilio.idProvincia,
      localidad: domicilio.localidad,
      codigoPostal: domicilio.codigoPostal,
      tipoVia :domicilio.tipoVia,
      nombreVia :domicilio.nombreVia,
      bloque :domicilio.bloque,
      escalera :domicilio.escalera,
      piso :domicilio.piso,
      puerta :domicilio.puerta,
      fechaInicio: domicilio.fechaInicio,
      fechaFin: domicilio.fechaFin,
      idTipoDomicilio: domicilio.idTipoDomicilio,
    }),
    params: {
      userLogged:userLogged,
    },
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function updateDomicilio(domicilio,userLogged) {
  return AXIOS({
    method: "put",
    url: "/api/domicilios/update",
    data: JSON.stringify({
      idDomicilio: domicilio.idDomicilio,
      idCiaEmpleado: domicilio.idCiaEmpleado,
      idPais: domicilio.idPais,
      idProvincia: domicilio.idProvincia,
      localidad: domicilio.localidad,
      codigoPostal: domicilio.codigoPostal,
      tipoVia :domicilio.tipoVia,
      nombreVia :domicilio.nombreVia,
      bloque :domicilio.bloque,
      escalera :domicilio.escalera,
      piso :domicilio.piso,
      puerta :domicilio.puerta,
      fechaInicio: domicilio.fechaInicio,
      fechaFin: domicilio.fechaFin,
      idTipoDomicilio: domicilio.idTipoDomicilio,
    }),
    params: {
      userLogged:userLogged,
    },
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

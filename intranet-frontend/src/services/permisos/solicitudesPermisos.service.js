import { AXIOS } from "@/plugins/axios";

export const solicitudesPermisosService = {
  getRequestEmpleado,
  createSolicitud,
  getRequestsValidaciones,
  getSolicitudesCalendario,
  updateEstadoSolicitudValidacionRRHH,
  updateEstadoSolicitudValidacionManager,
  getAllFilteredByNameAndYearAndTypePermission,
  getAllRequest,
  cancelRequest,
  saveJustificante,
  downloadJustificante,
  exportarPermisos
};
function getRequestEmpleado(idCiaEmpleado) {
  return AXIOS({
    method: "get",
    url: "api/permiso/solicitudes",
    params: {
      idCiaEmpleado: idCiaEmpleado,
    },
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function createSolicitud(solicitud) {
  return AXIOS({
    method: "post",
    url: "/api/permiso/solicitudes",
    data: JSON.stringify(solicitud),
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}
function getAllRequest() {
  return AXIOS({
    method: "get",
    url: "/api/permiso/solicitudesConsulta",
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function getRequestsValidaciones(idEstado, idEstado2) {
  return AXIOS({
    method: "get",
    url: "/api/permiso/validacionPermisos",
    params: {
      idEstado: idEstado,
      idEstado2: idEstado2,
    },
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

  function updateEstadoSolicitudValidacionRRHH(solicitudDTO, comentario,rechazoPermiso) {
    return AXIOS({
      method: "put",
      url: "/api/permiso/updateEstadoRRHH",
      data: JSON.stringify({
        idSolicitud: solicitudDTO.idSolicitudPermiso,
        isValidada: solicitudDTO.isValidada,
        comentario: comentario,
        rechazoPermiso: rechazoPermiso,

      }),
      headers: {
        "Content-Type": "application/json",
        Authorization: sessionStorage.getItem("token"),
      },
    });
  }

function updateEstadoSolicitudValidacionManager(solicitudDTO, comentario) {
  return AXIOS({
    method: "put",
    url: "/api/permiso/updateEstadoManager",
    data: JSON.stringify({
      idSolicitud: solicitudDTO.idSolicitudPermiso,
      isValidada: solicitudDTO.isValidada,
      comentario: comentario,
    }),
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}
function getAllFilteredByNameAndYearAndTypePermission(idEmpleado, year,idTipoPermiso) {
  return AXIOS({
    method: "get",
    url: "/api/permiso/solicitudesConsultaFiltro",
    params: {
      idEmpleado: idEmpleado,
      year: year,
      idTipoPermiso: idTipoPermiso,
    },
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function getAllFilteredTotal() {
  return AXIOS({
    method: "get",
    url: "/api/permiso/solicitudesConsultaFiltroTotal",
    params: {
    },
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function getSolicitudesCalendario(idEmpleado) {
  return AXIOS({
    method: "get",
    url: "/api/permiso/solicitudesCalendario",
    params: {
      idEmpleado: idEmpleado,
    },
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function cancelRequest(idSolicitud) {
  return AXIOS({
    method: "put",
    url: "api/permiso/cancelarSolicitud",
    params: {
      idSolicitud: idSolicitud,
    },
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function saveJustificante(justificante, idSolicitud) {
  let formData = new FormData();
  formData.append("file", justificante);
  return AXIOS({
    method: "post",
    url: "api/permiso/subirJustificante",
    params: {
      idSolicitud: idSolicitud,
    },
    data: formData,
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}
function downloadJustificante(idSolicitud) {
  return AXIOS({
    method: "get",
    responseType: "blob",
    url: "api/permiso/descargaJustificante",
    params: {
      idSolicitud: idSolicitud,
    },
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function exportarPermisos(permisos) {
  return AXIOS({
    method: "post",
    url: "api/permiso/exportarPermisos",
    data: permisos,
    responseType: 'blob',
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

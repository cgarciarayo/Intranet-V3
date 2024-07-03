import { AXIOS } from "@/plugins/axios";

export const lineasNegocioService = {
  getAllLineasNegocio,
  getAllByFilter,
  deleteLineasNegocio,
  activateLineasNegocio,
  addLineasNegocio,
  updateLineasNegocio,
};

function getAllLineasNegocio(unidadEjecucion) {
  return AXIOS({
    method: "get",
    url: "/api/lineasNegocio/getLineasNegocio",
    params: {
      unidadEjecucion: unidadEjecucion,
    },
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function getAllByFilter(userTextFilter, activo, pageOptions) {
  return AXIOS({
    method: "get",
    url: "/api/lineasNegocio/getAllLineasNegocio",
    params: {
      page: pageOptions.page,
      size: pageOptions.itemsPerPage,
      sort: pageOptions.sorting,
      userTextFilter: userTextFilter,
      activo: activo,
    },
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function deleteLineasNegocio(idLineasNegocio) {
  return AXIOS({
    method: "post",
    url: "/api/lineasNegocio/delete",
    params: {
      id: idLineasNegocio,
    },
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function activateLineasNegocio(idLineasNegocio) {
  return AXIOS({
    method: "post",
    url: "/api/lineasNegocio/activate",
    params: {
      id: idLineasNegocio,
    },
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function addLineasNegocio(lineaNegocio) {
  return AXIOS({
    method: "post",
    url: "/api/lineasNegocio/save",
    data: JSON.stringify({
      idLineaNegocio: -1,
      lineaNegocio: lineaNegocio.lineaNegocio,
      activo: true,
      idUnidadEjecucion: lineaNegocio.idUnidadEjecucion,
    }),
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function updateLineasNegocio(lineaNegocio) {
  console.log(lineaNegocio);
  return AXIOS({
    method: "put",
    url: "/api/lineasNegocio/update",
    data: JSON.stringify({
      idLineaNegocio: lineaNegocio.idLineaNegocio,
      lineaNegocio: lineaNegocio.lineaNegocio,
      idUnidadEjecucion: lineaNegocio.idUnidadEjecucion,
      idCiaUsuarioAlta: lineaNegocio.idCiaUsuarioAlta,
      activo: lineaNegocio.activo,
    }),
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

import { AXIOS } from '@/plugins/axios'

export const companiaService = {
    getCompaniaPageable,
    createCompania,
    updateCompania,
    getCompaniasLimited,
    deleteCommitment,
    getCompaniaDefault,
    activateCommitment
}

function getCompaniaPageable ( userTextFilter,pageOptions,filtroActivo,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/companiaAll',
        params: {
            userLoggedSecure:userLogged,
            filtroActivo: filtroActivo,
            page:pageOptions.page,
            size:pageOptions.itemsPerPage,
            sort:pageOptions.sorting,
            userTextFilter:userTextFilter,
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function createCompania (compania,userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/compania',
        data: JSON.stringify({
            idCompania: compania.idCompania,
            nombre: compania.nombre,
            cif: compania.cif,
            direccion: compania.direccion,
            codigoPostal: compania.codigoPostal,
            localidad: compania.localidad,
            provincia: compania.provincia,
            pais: compania.pais,
            telefono1: compania.telefono1,
            telefono2: compania.telefono2,
            fax: compania.fax,
            web: compania.web,
            sector: compania.sector,
        }),
        params: {
            userLoggedSecure:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function updateCompania (compania,userLogged) {
    return AXIOS({
        method: 'put',
        url: '/api/compania',
        data: JSON.stringify(compania),
        params: {
            userLoggedSecure:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getCompaniasLimited(params,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/companiaAll',
        params: {
            userLoggedSecure:userLogged,
            page:params.pageOptions.page,
            size:params.pageOptions.itemsPerPage,
            sort:params.pageOptions.sorting,
            userTextFilter:params.userTextFilter,
            filtroActivo: params.filtroActivo,
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getCompaniaDefault(userLogged) {
  return AXIOS({
      method: 'get',
      url: '/api/companiaPorDefecto',
      params: {
        userLoggedSecure:userLogged,
    },
      headers: {
          Authorization: sessionStorage.getItem('token')
      }
  })
}
// executes the request to delete an existing commitment
function deleteCommitment (id,userLogged) {

    return AXIOS({
      method: 'put',
      url: '/api/compania/' + id,
      params: {
        userLoggedSecure:userLogged,
        },
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        Authorization: sessionStorage.getItem('token')
      }
    })
  }

// executes the request to activate an existing commitment
function activateCommitment (commitment,userLogged) {

    return AXIOS({
      method: 'put',
      url: '/api/activarCompania',
      data: commitment,
      params: {
        userLoggedSecure:userLogged,
    },
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    })
  }

  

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

function getCompaniaPageable ( userTextFilter,pageOptions,filtroActivo) {
    return AXIOS({
        method: 'get',
        url: '/api/companiaAll',
        params: {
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

function createCompania (compania) {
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
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function updateCompania (compania) {
    return AXIOS({
        method: 'put',
        url: '/api/compania',
        data: JSON.stringify(compania),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getCompaniasLimited(params) {
    return AXIOS({
        method: 'get',
        url: '/api/companiaAll',
        params: {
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

function getCompaniaDefault() {
  return AXIOS({
      method: 'get',
      url: '/api/companiaPorDefecto',
      headers: {
          Authorization: sessionStorage.getItem('token')
      }
  })
}
// executes the request to delete an existing commitment
function deleteCommitment (id) {

    return AXIOS({
      method: 'put',
      url: '/api/compania/' + id,
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        Authorization: sessionStorage.getItem('token')
      }
    })
  }

// executes the request to activate an existing commitment
function activateCommitment (commitment) {

    return AXIOS({
      method: 'put',
      url: '/api/activarCompania',
      data: commitment,
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    })
  }

  

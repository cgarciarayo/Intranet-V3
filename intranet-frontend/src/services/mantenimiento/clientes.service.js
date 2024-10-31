import { AXIOS } from '@/plugins/axios'

export const clientesService = {
    getClientsPageable,
    createCliente,
    updateCliente,
    getClientesLimited,
    getClientesLimitedFromProjectsByUser,
    getClientesByRT,
}

function getClientsPageable ( userTextFilter,pageOptions) {
    return AXIOS({
        method: 'get',
        url: '/api/clientes',
        params: {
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

//Get all clients in a ClienteLimitedDTO with id, name, cif and country
function getClientesLimited() {
    return AXIOS({
        method: 'get',
        url: '/api/clientesLimited',
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

//Get all clients in a ClienteLimitedDTO with id, name, cif and country
function getClientesByIdProjects(idProjects) {
    return AXIOS({
        method: 'get',
        url: '/api/clientesByIdProjects',
        params:{ idProjects : idProjects.toString()},
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

//Get all clients in a ClienteLimitedDTO with id, name, cif and country
function getClientesByRT() {
    return AXIOS({
        method: 'get',
        url: '/api/clientesByRT',
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}


//Get clients from project where user participates
function getClientesLimitedFromProjectsByUser(fromActiveProjects) {
    return AXIOS({
        method: 'get',
        url: '/api/clientesLimitedFromProjectsByUser',
        params:{
            fromActiveProjects:fromActiveProjects,
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function createCliente(cliente) {
    return AXIOS({
      method: 'post',
      url: '/api/clientes',
      data: JSON.stringify(cliente),
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    });
}

function updateCliente(cliente) {
    return AXIOS({
      method: 'put',
      url: `/api/clientes/${cliente.idCliente}`,
      data: JSON.stringify(cliente),
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    });
}   
import { AXIOS } from '@/plugins/axios'

export const clientesService = {
    getClientsPageable,
    createCliente,
    updateCliente,
    getClientesLimited,
    getClientesLimitedFromProjectsByUser,
    getClientesByRT,
}

function getClientsPageable ( userTextFilter,pageOptions,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/clientes',
        params: {
            page:pageOptions.page,
            size:pageOptions.itemsPerPage,
            sort:pageOptions.sorting,
            userTextFilter:userTextFilter,
            userLogged:userLogged,
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

//Get all clients in a ClienteLimitedDTO with id, name, cif and country
function getClientesLimited(userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/clientesLimited',
        params: {
            userLogged:userLogged,
        },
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
        params:{
            idProjects : idProjects.toString()
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

//Get all clients in a ClienteLimitedDTO with id, name, cif and country
function getClientesByRT(userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/clientesByRT',
        params: {
            userLogged:userLogged,
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}


//Get clients from project where user participates
function getClientesLimitedFromProjectsByUser(fromActiveProjects,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/clientesLimitedFromProjectsByUser',
        params:{
            fromActiveProjects:fromActiveProjects,
            userLogged:userLogged,
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function createCliente(cliente,userLogged) {
    return AXIOS({
      method: 'post',
      url: '/api/clientes',
      data: JSON.stringify(cliente),
      params: {
        userLogged:userLogged,
        },
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    });
}

function updateCliente(cliente,userLogged) {
    return AXIOS({
      method: 'put',
      url: `/api/clientes/${cliente.idCliente}`,
      data: JSON.stringify(cliente),
      params: {
        userLogged:userLogged,
        },
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    });
}   
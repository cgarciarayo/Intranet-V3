import { AXIOS } from '@/plugins/axios'

export const clientesService = {
    getClientsPageable,
    createCliente,
    updateCliente,
    getClientesLimited,
    getClientesLimitedFromProjectsByUser,
    getClientesByIdProjects,
    getClientesByRT,
    getClientesByRC,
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

//Get all clients in a ClienteLimitedDTO with id, name, cif and country
function getClientesByRC() {
    return AXIOS({
        method: 'get',
        url: '/api/clientesByRC',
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

function createCliente (cliente) {
    return AXIOS({
        method: 'post',
        url: '/api/clientes',
        data: JSON.stringify({
            idCliente: cliente.idCliente,
            nombre: cliente.nombre,
            cif: cliente.cif,
            direccion: cliente.direccion,
            codigoPostal: cliente.codigoPostal,
            localidad: cliente.localidad,
            provincia: cliente.provincia,
            pais: cliente.pais,
            telefono1: cliente.telefono1,
            telefono2: cliente.telefono2,
            fax: cliente.fax,
            web: cliente.web,
            exCliente: cliente.exCliente,
            idCiaEmpleadoTamSdm: cliente.empleadoTAM !== null ?
                cliente.empleadoTAM.idCiaEmpleado : null,
            tipoCliente: cliente.tipoCliente,
            sector: cliente.sector,
        }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function updateCliente (cliente) {
    return AXIOS({
        method: 'put',
        url: '/api/clientes',
        data: JSON.stringify(cliente),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}


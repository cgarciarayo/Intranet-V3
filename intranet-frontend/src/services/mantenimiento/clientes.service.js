import { AXIOS } from '@/plugins/axios'

export const clientesService = {
    getClientsPageable,
    createCliente,
    updateCliente,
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


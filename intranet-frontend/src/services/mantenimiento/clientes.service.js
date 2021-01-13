import { AXIOS } from '@/plugins/axios'

export const clientesService = {
    getAllClientes,
    createCliente,
    updateCliente,
    getUbicaciones
}

function getUbicaciones () {
    return AXIOS({
        method: 'get',
        url: '/api/clientes/ubicaciones',
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getAllClientes () {
    return AXIOS({
        method: 'get',
        url: '/api/clientes',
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
            idCiaEmpleadoTAM: cliente.empleadoTAM.idCiaEmpleado,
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


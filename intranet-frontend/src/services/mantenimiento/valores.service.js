import { AXIOS } from '@/plugins/axios'

export const valuesService = {
    getAllValues,
    createValues,
    bajaValues,
    updateValues
}

// executes the request to get all positions
function getAllValues (filtroActivo) {
    return AXIOS({
        method: 'get',
        url: '/api/valores',
        params: { filtroActivo: filtroActivo },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new position
function createValues (valores) {
    console.log(tcliente)
    console.log(valores.nombre)
    return AXIOS({
        method: 'post',
        url: '/api/tiposCliente',
        data: JSON.stringify({ nombre: valores.nombre }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new position
function bajaValues (idValores) {
    return AXIOS({
        method: 'delete',
        url: '/api/Valores/' + idValores,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to update a position
function updateValues (tcliente) {
    console.log(tcliente)
    console.log(tcliente.idTipoCli)
    console.log(tcliente.nombre)
    console.log(tcliente.idCiaUsuarioAlta)
    return AXIOS({
        method: 'put',
        url: '/api/Valores',
        data: JSON.stringify({ idTipoCli: tcliente.idTipoCli, nombre: tcliente.nombre }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

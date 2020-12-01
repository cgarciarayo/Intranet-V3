import { AXIOS } from '@/plugins/axios'

export const valoresService = {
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
        url: '/api/valores',
        data: JSON.stringify({descripcion: valores.descripcion, tipo: valores.tipo, clave:valores.clave, valor: valores.valor }),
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
        url: '/api/valores/' + idValores,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to update a position
function updateValues (valores) {
    return AXIOS({
        method: 'put',
        url: '/api/valores',
        data: JSON.stringify({ idValores: valores.idValores, descripcion: valores.descripcion, tipo: valores.tipo, clave:valores.clave, valor: valores.valor}),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

import { AXIOS } from '@/plugins/axios'

export const pedidosService = {
    deleteOrder,
    createOrder,
    updateOrder,
    emptyOrder
}

function deleteOrder (idPedido) {
    console.log(idPedido)
    return AXIOS({
        method: 'put',
        url: '/api/pedido/bajaPedido',
        data: idPedido,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function createOrder (pedido) {
    return AXIOS({
        method: 'post',
        url: '/api/pedido/crearPedido',
        data: pedido,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function updateOrder (order) {
    return AXIOS({
        method: 'put',
        url: '/api/pedido/editarPedido',
        data: order,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function emptyOrder () {
    return AXIOS({
        method: 'get',
        url: '/api/pedido/getPedidoVacio',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
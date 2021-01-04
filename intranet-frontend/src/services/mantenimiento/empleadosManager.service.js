import {AXIOS} from "@/plugins/axios";

export const empleadosManager = {
    getAllManager,
    getAllEmpleadosManager,
    exportEmpleadosManager,
    getAllEmpleadosManagerById,
    getManagerById
}

//SIRVE PARA OBTENER SOLO LOS MANAGERS
function getAllManager () {
    return AXIOS({
        method: 'get',
        url: '/api/empleadosDeManager/manager',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new position
function getAllEmpleadosManager (idManager) {
    return AXIOS({
        method: 'post',
        url: '/api/empleadosDeManager',
        data:JSON.stringify(idManager),
        //params: {idManager : idManager},
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getManagerById(manager){
    return AXIOS({
        method: 'post',
        url: '/api/empleadosDeManager/managerById',
        data:JSON.stringify(manager),
        //params: {idManager : idManager},
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getAllEmpleadosManagerById(manager){
    return AXIOS({
        method: 'get',
        url:'/api/empleadosDeManager/ManagerById',
        params: { manager : manager },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new position
function exportEmpleadosManager (idManager) {
    return AXIOS({
        method: 'post',
        url: '/api/empleadosDeManager/exportarInforme',
        //params: {idManager : idManager},
        data: JSON.stringify(idManager),
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

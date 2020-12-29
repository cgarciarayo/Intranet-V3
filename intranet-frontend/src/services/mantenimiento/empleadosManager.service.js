import {AXIOS} from "@/plugins/axios";

export const empleadosManager = {
    getAllManager,
    getAllEmpleadosManager,
    exportEmpleadosManager,
    getAllEmpleadosManagerById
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
    console.log("Entramos a service")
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
function exportEmpleadosManager (elementsMap) {
    return AXIOS({
        method: 'post',
        url: '/api/empleadosDeManager/exportarInforme',
        //params: {elementsMap : elementsMap},
        data: JSON.stringify(elementsMap),
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

import {AXIOS} from "@/plugins/axios";

export const empleadosManager = {
    getAllManager,
    getAllEmpleadosManager,
    updateEmpleadosManager,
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
function getAllEmpleadosManager (Managerselected) {
    return AXIOS({
        method: 'get',
        url: '/api/empleadosDeManager',
        params:{ Managerselected : Managerselected },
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
function updateEmpleadosManager (empleadoManager) {
    return AXIOS({
        method: 'put',
        url: '/api/empleadosManager',
        data: JSON.stringify(empleadoManager),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

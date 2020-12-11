import {AXIOS} from "@/plugins/axios";

export const empleadosManager = {
    getAllManager,
    getAllEmpleadosManager,
    updateEmpleadosManager,
}

// executes the request to get all positions
function getAllManager () {
    return AXIOS({
        method: 'get',
        url: '/api/empleados/byRol/ROLE_MANAGER',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new position
function getAllEmpleadosManager (manager) {
    return AXIOS({
        method: 'get',
        url: '/api/empleadosManager',
        params:{ manager : manager },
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

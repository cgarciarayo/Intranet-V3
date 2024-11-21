import { AXIOS } from '@/plugins/axios'

export const permisosService={
    addPermission,
    updatePermission,
    deletePermission,
    bajaPermission,
    getAllPermissions,
    activatePermission
}

function addPermission(permission, userLogged){
    return AXIOS({
        method:'post',
        url:'/api/permiso',
        data:JSON.stringify(permission),
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function updatePermission(permission, userLogged){
    return AXIOS({
        method:'put',
        url:'/api/permiso',
        data:JSON.stringify(permission),
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function deletePermission(id, userLogged){
    return AXIOS({
        method:'put',
        url:'/api/permiso/deletePermission/'+id,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function bajaPermission(id, userLogged){
    return AXIOS({
        method:'put',
        url:'/api/permiso/darBajaPermission/'+id,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function activatePermission(id, userLogged){
    return AXIOS({
        method:'put',
        url:'/api/permiso/activar/'+id,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function getAllPermissions(userLogged){
    return AXIOS({
        method:'get',
        url:'/api/permiso',
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}
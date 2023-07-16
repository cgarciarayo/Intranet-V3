import { AXIOS } from '@/plugins/axios'

export const permisosService={
    addPermission,
    updatePermission,
    deletePermission,
    bajaPermission,
    getPermissions,
    activatePermission


}

function addPermission(permission){
    return AXIOS({
        method:'post',
        url:'/api/permiso',
        data:JSON.stringify(permission),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function updatePermission(permission){
    console.log(permission)
    return AXIOS({
        method:'put',
        url:'/api/permiso',
        data:JSON.stringify(permission),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function deletePermission(id){//O dar de baja
    return AXIOS({
        method:'put',
        url:'/api/permiso/deletePermission'+id,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function bajaPermission(id){
    return AXIOS({
        method:'put',
        url:'/api/permiso/darBajaPermission'+id,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function activatePermission(id){
    return AXIOS({
        method:'put',
        url:'/api/permiso/activar/'+id,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
          }
    })
}
function getPermissions(){
    return AXIOS({
        method:'get',
        url:'/api/permiso',
        
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}  
   


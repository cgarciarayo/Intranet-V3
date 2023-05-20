import { AXIOS } from '@/plugins/axios'

export const permisosService={
    addPermission,
    updatePermission,
    deletePermission,
    getPermissions,
    createSolicitud,
    getRequest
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

function deletePermission(id){
    return AXIOS({
        method:'put',
        url:'/api/permiso/'+id,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function getPermissions(userTextFilter,activos){
    return AXIOS({
        method:'get',
        url:'/api/permiso',
        params:{
            userTextFilter:userTextFilter,
            activos:activos
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function getRequest(idCiaEmpleado){
    return AXIOS({
        method:'get',
        url:'api/permiso/solicitudes',
        params:{
            idCiaEmpleado:idCiaEmpleado
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function createSolicitud(solicitud){
    return AXIOS({
        method:'post',
        url:'/api/permiso/solicitudes',
        data:JSON.stringify(solicitud),
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
         Authorization: sessionStorage.getItem('token')
      }
    })
    


}
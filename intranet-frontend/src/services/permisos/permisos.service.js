import { AXIOS } from '@/plugins/axios'

export const permisosService={
    addPermission,
    updatePermission,
    deletePermission,
    getPermissions,
    createSolicitud,
    getRequest,
    activatePermission,
    getRequests,
    updateEstadoSolicitudValidacionAprobada,
    updateEstadoSolicitudValidacionRechazada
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

function deletePermission(id){//O dar de baja
    return AXIOS({
        method:'put',
        url:'/api/permiso/'+id,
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
            'Content-Type': 'application/json',
         Authorization: sessionStorage.getItem('token')
      }
    })
    


}

function getRequests(originView){
    return AXIOS({
        method:'get',
        url:'/api/permiso/validacionPermisos/'+originView,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
      }

    })

    function updateEstadoSolicitudValidacionAprobada(originView,solicitud){
        return AXIOS({
            method:'post',
            url:'/api/permiso/updateEstado/'+originView,
            data:JSON.stringify(solicitud),
            headers: {
                'Content-Type': 'application/json',
                Authorization: sessionStorage.getItem('token')
          }

        })
    }
    
    function updateEstadoSolicitudValidacionRechazada(originView,solicitud){
        return AXIOS({
            method:'post',
            url:'/api/permiso/updateEstado/'+originView,
            data:JSON.stringify(solicitud),
            headers: {
                'Content-Type': 'application/json',
                Authorization: sessionStorage.getItem('token')
          }

        })
    }
}
import { AXIOS } from '@/plugins/axios'

export const permisosService={
    addPermission,
    updatePermission,
    deletePermission,
    getPermissions,
    createSolicitud,
    getRequestEmpleado,
    activatePermission,
    getRequestsValidaciones,
    updateEstadoSolicitudValidacionRRHH,
    updateEstadoSolicitudValidacionManager,
    getAllRequest,
    cancelRequest,
    getAllFilteredByNameAndYear,
    saveJustificante,
    downloadJustificante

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

function getRequestEmpleado(idCiaEmpleado){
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

function getRequestsValidaciones(idEstado){
    return AXIOS({
        method:'get',
        url:'/api/permiso/validacionPermisos',
        params:{
            idEstado:idEstado
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
      }

    })
}

    function updateEstadoSolicitudValidacionRRHH(solicitudDTO,comentario){
        return AXIOS({
            method:'put',
            url:'/api/permiso/updateEstadoRRHH',
            data:JSON.stringify({
                idSolicitud:solicitudDTO.idSolicitudPermiso,
                isValidada:solicitudDTO.isValidada,
                comentario:comentario
            }),
            headers: {
                'Content-Type': 'application/json',
                Authorization: sessionStorage.getItem('token')
          }

        })
    }
    
    function updateEstadoSolicitudValidacionManager(solicitudDTO,comentario){
        return AXIOS({
            method:'put',
            url:'/api/permiso/updateEstadoManager',
            data:JSON.stringify({
                idSolicitud:solicitudDTO.idSolicitudPermiso,
                isValidada:solicitudDTO.isValidada,
                comentario:comentario
            }),
            headers: {
                'Content-Type': 'application/json',
                Authorization: sessionStorage.getItem('token')
          }

        })
    }
    function getAllRequest(){
        return AXIOS({
            method:'get',
            url:'/api/permiso/solicitudesConsulta',
            headers: {
                'Content-Type': 'application/json',
                Authorization: sessionStorage.getItem('token')
          }

        })
    }
    function getAllFilteredByNameAndYear(idEmpleado,year){
        return AXIOS({
            method:'get',
            url:'/api/permiso/solicitudesConsultaFiltro',
            params:{
                idEmpleado:idEmpleado,
                year:year
            },
            headers: {
                'Content-Type': 'application/json',
                Authorization: sessionStorage.getItem('token')
          }
        })
    }
  
    function cancelRequest(idSolicitud){
        return AXIOS({
            method: 'put',
            url: 'api/permiso/cancelarSolicitud',
            params:{
                idSolicitud:idSolicitud
            },
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                Authorization: sessionStorage.getItem('token')
            }
        })
    }

    function saveJustificante(justificante,idSolicitud){
        let formData=new FormData();
        formData.append("file",justificante)
        return AXIOS({
            method: 'post',
            url: 'api/permiso/subirJustificante',
            params:{
                idSolicitud:idSolicitud
            },
            data:formData,
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                Authorization: sessionStorage.getItem('token')
            }
        })
    }
    function downloadJustificante(idSolicitud){
        return AXIOS({
            method:'get',
            responseType: 'blob',
            url:'api/permiso/descargaJustificante',
            params:{
                idSolicitud:idSolicitud
            },
            headers: {
                'Content-Type': 'application/json',
                 Authorization: sessionStorage.getItem('token')
              }
        
        })
    }
    
   

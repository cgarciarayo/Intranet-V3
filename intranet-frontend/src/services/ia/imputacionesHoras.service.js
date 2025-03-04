import { AXIOS } from '@/plugins/axios'

export const imputacionesHorasService = {
    getTotalHorasImputadas,
    getTotalHorasImputadasActividad21
}

function getTotalHorasImputadas(idProyectoPadre,userLoggedSecure){
    return AXIOS({
        method: 'get',
        url: `/api/ia/totalHorasImputadas/${idProyectoPadre}`,
        params: {
            userLoggedSecure:userLoggedSecure,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getTotalHorasImputadasActividad21(idProyectoPadre,userLoggedSecure){
    return AXIOS({
        method: 'get',
        url: `/api/ia/totalHorasImputadasActividad21/${idProyectoPadre}`,
        params: {
            userLoggedSecure:userLoggedSecure,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
import { AXIOS } from '@/plugins/axios'

export const imputacionesHorasService = {
    getTotalHorasImputadas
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
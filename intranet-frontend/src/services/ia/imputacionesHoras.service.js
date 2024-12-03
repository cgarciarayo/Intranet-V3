import { AXIOS } from '@/plugins/axios'

export const imputacionesHorasService = {
    getTotalHorasImputadas
}

function getTotalHorasImputadas(idProyectoPadre,userLogged){
    return AXIOS({
        method: 'get',
        url: `/api/ia/totalHorasImputadas/${idProyectoPadre}`,
        params: {
            userLoggedSecure:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
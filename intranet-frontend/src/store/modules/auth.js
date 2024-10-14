import {
    AUTH_ERROR,
    AUTH_LOGOUT,
    AUTH_REQUEST,
    AUTH_SUCCESS,
    CLEAR_ERRORS,
    CLEAR_TOKEN,
    CLEAR_USER,
    REFRESH_TOKEN,
    SET_ERROR,
} from '@/store/actions/auth'
import { authService } from '@/services/auth.service'
import router from '@/router'
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { fichajesOnlineService } from "@/services/fichaje/fichajesOnline.service";

const state = {
    token: sessionStorage.getItem('token'),
    refreshToken: sessionStorage.getItem('refreshToken'),
    username: sessionStorage.getItem('username'),
    loginError: null,
    user: sessionStorage.getItem('user'),
    expiredSessionDialog: false,
    idAdmin: false,
}
const getters = {
    token: state => state.token,
    refreshToken: state => state.refreshToken,
    username: state => state.username,
    user: state => state.user,
    getLoginError: state => state.loginError,
    expiredSessionDialog: state => state.expiredSessionDialog,
}
const actions = {
    [AUTH_REQUEST]: async ({ commit }, credentials) => {
        try {
            const response = await authService.authenticate(credentials.username, credentials.password);
            sessionStorage.setItem('token', response.data.token);
            localStorage.setItem('token', response.data.token);
            commit(AUTH_SUCCESS, response.data);

            const user = await empleadosService.getUserLoggedIn();
            sessionStorage.setItem('user', JSON.stringify(user.data));
            localStorage.setItem('user', JSON.stringify(user.data));
            commit(AUTH_SUCCESS, response.data);

            let destination = sessionStorage.getItem('urlDestination');
            if (destination && destination !== '/intranet/inicio' && destination !== 'undefined') {
                await router.push(destination);
            } else {
                await router.push('/intranet/inicio');
            }

            await fichajesOnlineService.newFichajeConexion();

        } catch (error) {
            console.error("Error en AUTH_REQUEST:", error);
            commit(AUTH_ERROR, error.response.data.error);
            sessionStorage.removeItem('token');
            localStorage.removeItem('token')
            throw error;
        }
    },
    [AUTH_LOGOUT]({ dispatch, commit }) {
        dispatch(CLEAR_TOKEN);
        dispatch(CLEAR_USER);
    
        if (router.currentRoute.path !== '/') {
            authService.logout();
            router.push('/');
        }
    },        
    [CLEAR_TOKEN]() {
        sessionStorage.removeItem('token')
        localStorage.removeItem('token');
    },
    [CLEAR_USER]() {
        sessionStorage.removeItem('user')
        localStorage.removeItem('user');
    },
    [CLEAR_ERRORS]({ commit }) {
        commit(AUTH_ERROR, null)
    },
    [SET_ERROR]({ commit }, data) {
        commit(AUTH_ERROR, data)
    },
}

const mutations = {
    [AUTH_ERROR]: (state, errorType) => {
        state.loginError = errorType
    },
    [AUTH_SUCCESS]: (state, data) => {
        state.token = sessionStorage.getItem('token')
        state.username = data.username
        state.user = sessionStorage.getItem('user')
    },
    [REFRESH_TOKEN]: (state, token) => {
        state.token = token
        sessionStorage.setItem('token', token)
    },
}

export default {
    state,
    getters,
    actions,
    mutations
}

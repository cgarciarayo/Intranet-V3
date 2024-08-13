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
    SET_LOGGING_OUT,
} from '@/store/actions/auth'
import { authService } from '@/services/auth.service'
import router from '@/router'
import { empleadosService } from "@/services/mantenimiento/empleados.service";

const state = {
    token: sessionStorage.getItem('token'),
    refreshToken: sessionStorage.getItem('refreshToken'),
    username: sessionStorage.getItem('username'),
    loginError: null,
    user: sessionStorage.getItem('user'),
    expiredSessionDialog: false,
    idAdmin: false,
    justLoggedIn: false,
    isLoggingOut: false,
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
            // Asegúrate de que estás pasando 'iv' como parte de los 'credentials'
            const response = await authService.authenticate(credentials.username, credentials.password, credentials.salt, credentials.iv);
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

            commit('setJustLoggedIn', true);
        } catch (error) {
            commit(AUTH_ERROR, error.response.data.error);
            sessionStorage.removeItem('token');
            localStorage.removeItem('token');
            throw error;
        }
    },
    [AUTH_LOGOUT]({ dispatch, commit }) {
        dispatch(CLEAR_TOKEN);
        dispatch(CLEAR_USER);
        commit('setJustLoggedIn', false);
        if (state.isLoggingOut) {
            commit(SET_LOGGING_OUT, false);
            authService.logout();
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
    [SET_LOGGING_OUT]: (state, value) =>{
        state.isLoggingOut = value;
    },
    setJustLoggedIn(state, value) {
        state.justLoggedIn = value;
    }
}

export default {
    state,
    getters,
    actions,
    mutations
}

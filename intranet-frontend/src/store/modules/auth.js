import {
    AUTH_ERROR,
    AUTH_LOGOUT,
    AUTH_REQUEST,
    AUTH_SUCCESS,
    CLEAR_ERRORS,
    CLEAR_TOKEN,
    CLEAR_USER,
    REFRESH_TOKEN,
    SET_ERROR
} from '@/store/actions/auth'
import { authService } from '@/services/auth.service'
import router from '@/router'
import { empleadosService } from "@/services/mantenimiento/empleados.service";


/**
 * States for auth
 */
const state = {
    token: sessionStorage.getItem('token'),
    refreshToken: sessionStorage.getItem('refreshToken'),
    username: sessionStorage.getItem('username'),
    loginError: null,
    user: sessionStorage.getItem('user'),
    expiredSessionDialog: false,
    idAdmin: false,
    justLoggedIn: false
}

/**
 * Getters for auth
 */
const getters = {
    token: state => state.token,
    refreshToken: state => state.refreshToken,
    username: state => state.username,
    user: state => state.user,
    getLoginError: state => state.loginError,
    expiredSessionDialog: state => state.expiredSessionDialog,
}


/**
 * Actions for auth
 */
const actions = {
    [AUTH_REQUEST]: async ({ commit, dispatch }, data) => {
        try {
            commit(AUTH_ERROR, null);
            const response = await authService.authenticate(data.username, data.password);
            sessionStorage.setItem('token', response.data.token);
            commit(AUTH_SUCCESS, response.data);

            const user = await empleadosService.getUserLoggedIn();
            sessionStorage.setItem('user', JSON.stringify(user.data));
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
            throw error;  // Para que el componente que llama pueda manejar el rechazo también.
        }
    },

    /**
     * Executes the logout action
     */
    [AUTH_LOGOUT]({ dispatch, commit, getters }, expired) {
        if (!state.justLoggedIn) {
            commit('activateSesionDialog', expired)
        }
        authService.logout().then(() => {
            dispatch(CLEAR_TOKEN)
            dispatch(CLEAR_USER)
            commit('setJustLoggedIn', false)
            if (router.currentRoute.name !== 'Login') {
                router.push({ name: 'Login', params: { expired: expired } }).then()
            }
        }).catch(error => {
            console.error('An error occurs during logout', error)
        })
    },

    /**
     * Removes the access token
     */
    [CLEAR_TOKEN]({ commit }) {
        sessionStorage.removeItem('token')
    },

    /**
     * Removes user
     */
    [CLEAR_USER]({ commit }) {
        sessionStorage.removeItem('user')
    },

    /**
     * Cleans the login errors
     */
    [CLEAR_ERRORS]({ commit }) {
        commit(AUTH_ERROR, null)
    },

    // Set login error
    [SET_ERROR]({ commit }, data) {
        commit(AUTH_ERROR, data)
    },
}

const mutations = {
    // updates the loginError state
    [AUTH_ERROR]: (state, errorType) => {
        state.loginError = errorType
    },
    // updates the token state
    [AUTH_SUCCESS]: (state, data) => {
        state.token = sessionStorage.getItem('token')
        state.username = data.username
        state.user = sessionStorage.getItem('user')
    },
    // refreshes the token with a new one
    [REFRESH_TOKEN]: (state, token) => {
        // update the token stored in the state
        state.token = token
        sessionStorage.setItem('token', token)
    },
    // updates the expiredSessionDialog
    activateSesionDialog(state, value) {
        state.expiredSessionDialog = value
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

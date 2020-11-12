import Vue from 'vue'
import Vuex from 'vuex'
import auth from '@/store/modules/auth'

Vue.use(Vuex)

// export the vuex store with the defined modules
export default new Vuex.Store({
    modules: {
        auth
    }
})
import Vue from 'vue'
import Vuetify from 'vuetify/lib'
import 'vuetify/dist/vuetify.min.css'
import 'material-design-icons-iconfont/dist/material-design-icons.css'

Vue.use(Vuetify)

export default new Vuetify({
    icons: {
        iconfont: 'md'
    },
    theme: {
        // TODO:
        // Añadir en vuex variable de control de theme o
        // acceder al objeto vuetify mediante'this.$vuetify.theme.dark'

        theme: { dark: false},
        options: {
            customProperties: true,
        },
        themes: {
            light: {
                primary: '#026FC1',
                secondary: '#FFFFFF',//transparent
                accent: '#028CF5',
                error: '#A4151E',
                info: '#09CBE3',
                success: '#06723E',
                warning: '#DC8102'
            },
            dark: {
                primary: '#026FC1',
                secondary: '#FFFFFF',//transparent
                accent: '#028CF5',
                error: '#A4151E',
                info: '#09CBE3',
                success: '#06723E' ,
                warning: '#DC8102'
            }
        }
    }
})

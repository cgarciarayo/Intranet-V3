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
                other: '#09CBE3',

                iconColor: '#026FC1',
                socialMediaIconColor:'#1B1B1B',
                barTool: '#FFFFFF',
                barColor: '#001021',
                background1:'#F3F7FB',
                background2:'#F6F6F6',
                background3: '#FFFFFF',
                textColor1: '#1B1B1B',
                textColor2: '#363740',
                textColor3: '#C4C4C4',

                accent: '#028CF5',
                error: '#A4151E',
                info: '#09CBE3',
                success: '#06723E',
                warning: '#DC8102'
            },
            dark: {
                primary: '#026FC1',
                secondary: '#FFFFFF',//transparent
                other: '#028CF5',

                iconColor:'#FFFFFF',
                socialMediaIconColor:'#FFFFFF',
                barTool:'#132737',
                barColor: '#132737',
                background1: '#132737',
                background2:'#204051',
                background3:'#3B6978',
                background4: '#6998AB',
                textColor1: '#CAE8D5',
                textColor2: '#C4C4C4',
                textColor3: '#E4E3E3',

                accent: '#028CF5',
                error: '#A4151E',
                info: '#09CBE3',
                success: '#06723E' ,
                warning: '#DC8102'
            }
        }
    }
})

import Vue from 'vue'
import Vuetify from 'vuetify/lib'
//import 'vuetify/dist/vuetify.min.css'
import 'material-design-icons-iconfont/dist/material-design-icons.css'

Vue.use(Vuetify)

export default new Vuetify({
    breakpoint: {
        thresholds: {
           xs: 0,
           sm: 600,
           md: 960,
           lg: 1264,
           xl: 1600
        }
    },
    icons: {
        iconfont: 'md',
        values: {
            customX: {
              component: {
                functional: true,
                render(createElement, context) {
                  return createElement('img', {
                    attrs: {
                      src: require('@/assets/social_networks_icons/Logo-x.svg'),
                      alt: 'x-icon',
                      height: '24',
                      width: '24'
                    },
                    on: context.listeners
                  });
                }
              }
            },
            customXInteligencia: {
              component: {
                functional: true,
                render(createElement, context) {
                  return createElement('img', {
                    attrs: {
                      src: require('@/assets/social_networks_icons/Logo-x-inteligencia.svg'),
                      alt: 'x-icon-inteligencia',
                      height: '24',
                      width: '24'
                    },
                    on: context.listeners
                  });
                }
              }
            },
            customC1b3rt4cks: {
              component: {
                functional: true,
                render(createElement, context) {
                  return createElement('img', {
                    attrs: {
                      src: require('@/assets/social_networks_icons/Cubo.svg'),
                      alt: 'custom-icon',
                      height: '24',
                      width: '24'
                    },
                    on: context.listeners
                  });
                }
              }
            }
          }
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
                barColor: '#FFFFFF',
                background1:'#F3F7FB',
                background2:'#F6F6F6',
                background3: '#FFFFFF',
                backgroundMiEspacio: '#FFFFFF',
                textColor1: '#1B1B1B',
                textColor2: '#363740',
                textColor3: '#C4C4C4',
                headerTableColor: '#F3F7FB',
                future: '#026FC1',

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
                background1: '#0A1A26',
                background2:'#132737',
                background3:'#204051',
                background4: '#6998AB',
                backgroundMiEspacio: '#132737',
                textColor1: '#CAE8D5',
                textColor2: '#C4C4C4',
                textColor3: '#E4E3E3',
                headerTableColor: '#0A1A26',
                future: '#026FC1',

                accent: '#028CF5',
                error: '#A4151E',
                info: '#09CBE3',
                success: '#06723E' ,
                warning: '#DC8102'
            }
        }
    }
})

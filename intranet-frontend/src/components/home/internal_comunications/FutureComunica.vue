<template>
  <v-card id="future-comunica" class="my-6 py-0 rounded-xl mr-4" elevation="1" tile color="background3">
    <v-row>
      <v-col>
      <h2 class="pl-10 py-3" ><span> {{ $t('menu.rrhh.blog')}} </span><span> {{ $t('tFutureComunicate')}} </span></h2>
      </v-col>
    </v-row>

    <v-row>
      <p class="pl-10 ml-3"> {{ $t('tFutureBreakNews')}} </p>
    </v-row>
    <v-row justify="space-between" class="mx-4 pr-2">
      <v-col cols="11">
        <v-row justify="center" class="mx-4">
        <v-tabs
                class="pa-4 rounded-lg"
                centered
                hide-slider
                background-color="background1"
                center-active
                active-class="active-tab">
          <v-tab v-for="item in menuComunications" :key="item.title">
            <div v-on:click="getPost(item.title)">
              {{item.title}} 
            </div>
          </v-tab>
        </v-tabs>
        </v-row>
      </v-col>
      <v-col cols="1" class="align-self-center pr-0 mr-0">
        <v-menu offset-y bottom v-model="menuSelected" :close-on-click="true">
          <template v-slot:activator="{ on, attrs }">
            <v-btn :ripple="false" icon class="align-self-center mr-4" v-bind="attrs" v-on="on">
              <v-icon :ripple="false" >mdi-dots-vertical</v-icon>
            </v-btn>
          </template>
          <v-list>
            <v-list-item link href="http://comunicaciones.futurespace.es/" target="_blank">
              <v-list-item-icon><v-icon color="iconColor">mdi-note-edit</v-icon></v-list-item-icon>
              <v-list-item-title>Ir a Future Comunica</v-list-item-title>
            </v-list-item>
          </v-list>
        </v-menu>
      </v-col>
    </v-row>

    <v-row justify="center" class="px-13 mt-5 mb-10">
      <v-card  v-if="postPrincipal" color="backgroundMiEspacio" min-width="100%" max-width="auto" max-height="auto" class="rounded-lg" elevation="0" height="100%">
        <v-img :src="postPrincipal.img ? postPrincipal.img : null" height="320px"/>
        <div class="pa-2" style="height: auto">
          <v-row class="my-4 ml-2 d-flex flex-row justify-start" no-gutters>
            <div class="mr-5">
              <v-icon size="15px" :class="{link__dark: isDark, link__light: !isDark}">mdi-calendar-month-outline</v-icon>
              <span style="font-size: 12px !important; margin-left: 5px !important;" :class="{link__dark: isDark, link__light: !isDark}">{{ postPrincipal.date ? postPrincipal.date.split('-').reverse().join('-') : ''}}</span>
            </div>
            <div>
              <v-icon size="15px" :class="{autor__dark: isDark, autor__light: !isDark}">mdi-account-multiple-outline</v-icon>
              <span class="pl-1" style="font-size: 12px !important; "   :class="{autor__dark: isDark, autor__light: !isDark}" >{{ postPrincipal.author ? postPrincipal.author : ''}}</span>
            </div>
          </v-row>
          <h3 class="px-2" style="font-weight: 0;
                          overflow: hidden;
                             text-overflow: ellipsis;
                             display: -webkit-box;
                             -webkit-line-clamp: 2; /* number of lines to show */
                                     line-clamp: 2;
                             -webkit-box-orient: vertical;">
                                <a :href="postPrincipal.link ? postPrincipal.link : ''" target="_blank" class="custom-link" >
                                  {{ postPrincipal.title ? postPrincipal.title : '' }}
                               </a>
                            </h3>

          <div class="ml-2 mt-2">
            <p style="font-weight: 0;
                          overflow: hidden;
                             text-overflow: ellipsis;
                             display: -webkit-box;
                             -webkit-line-clamp: 4; /* number of lines to show */
                                     line-clamp: 2;
                             -webkit-box-orient: vertical;">{{ postPrincipal.desc ? postPrincipal.desc : ''}}</p>
          </div>
        </div>
      </v-card>
    </v-row>

    <v-row no-gutters justify="center" class="px-5" v-if="postSecundario.length>0">
      <v-col cols="12" class="mb-10 px-5" md="4" v-for="(key, index) in postSecundario" :key="index">
        <v-card color="backgroundMiEspacio"
          max-width="auto" height="100%" class="rounded-lg"
                 target="_blank" elevation="0" style="border: 0.5px solid #c4c4c4 !important;"
                 :style="borderStyleObject">
          <v-img :src="key.img ? key.img : null" :aspect-ratio="16/9"  height="167px"/>
          <div class="pa-2" style="height: auto">
            <v-row class="my-4 ml-2 d-flex flex-row justify-start" no-gutters>
              <div class="mr-5">
                <v-icon size="15px" :class="{link__dark: isDark, link__light: !isDark}">mdi-calendar-month-outline</v-icon>
                <span style="font-size: 12px !important; margin-left: 5px !important;" :class="{link__dark: isDark, link__light: !isDark}">{{ key.date ? key.date.split('-').reverse().join('-') : '' }}</span>
              </div>
              <div :href="key.link ? key.link : '' ">
                <v-icon size="15px" :class="{autor__dark: isDark, autor__light: !isDark}">mdi-account-multiple-outline</v-icon>
                <span class="pl-1" style="font-size: 12px !important; "  :class="{autor__dark: isDark, autor__light: !isDark}">{{ key.author ? key.author : '' }}</span>
              </div>
            </v-row>
       
              <h3 class="px-2" style="font-weight: 0;
                  overflow: hidden;
                  text-overflow: ellipsis;
                  display: -webkit-box;
                  -webkit-line-clamp: 2; /* number of lines to show */
                  line-clamp: 2;
                  -webkit-box-orient: vertical;">
                <a :href="key.link ? key.link : ''"  target="_blank" class="custom-link">
                  {{ key.title ? key.title : '' }}
                </a>
              </h3>
        
            <div class="ml-2 mt-2">
              <p style="font-weight: 0;
                      overflow: hidden;
                         text-overflow: ellipsis;
                         display: -webkit-box;
                         -webkit-line-clamp: 4; /* number of lines to show */
                                 line-clamp: 2;
                         -webkit-box-orient: vertical;">{{ key.desc ? key.desc : ''}}</p>
            </div>
          </div>
        </v-card>
      </v-col>
    </v-row>
  </v-card>
</template>

<script>
import { homeService } from '@/services/home/home.service.js'

export default {
  name: 'futureComunica',
  data () {
    return {
      communications: [],
      menuSelected:false,
      pageable: {
        page: 0,
        itemsPerPage: 0,
        sortable: false
      },
      menuComunications:[
        {title:'INICIO'},
        {title:'RRHH'},
        {title:'Sistemas'},
        {title:'TeamBuilding'},
        {title:'RSC'},
        {title:'Innovacion'},
        {title:'Comunicacion'},
      ],
    }
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },

    borderStyleObject() {
      let color = this.isDark ? 'transparent !important' : '#c4c4c4 !important'
      return {
        borderColor: color,
        borderStyle: 'solid !important',
        borderWidth: '0.5px !important'
      }
    },
    postPrincipal(){
      return this.communications ? this.communications[0] : {}
    },
    postSecundario(){
      if(this.communications){
          return this.communications.slice(1)
        }else {
          return []
        }
    }
  },
  methods:{
    getPost(tipoPost){
      if(tipoPost === 'INICIO'){
        homeService.getFutureComunicaPosts(this.pageable)
        .then((response) => {
          this.communications = response.data.content
        })
        .catch((error) => {
          console.log(error)
        })
      } else{
      homeService.getFutureComunicaPosts(this.pageable,tipoPost)
        .then((response) => {
          this.communications = response.data.content
        })
        .catch((error) => {
          console.log(error)
        })
      }
    }
  },
  mounted () {
    this.getPost(this.menuComunications[0].title)
  },
}
</script>

<style  lang="scss" scoped>

  .custom-link {
    text-decoration: none;
    color: inherit;
  }
  .custom-link:hover {
    color: #337ab7;
  }
</style>
<template>
  <v-card class="my-6 py-0 rounded-xl mr-4" elevation="1" tile color="background3">
    <v-row>
      <v-col>
      <h2 class="pl-10 py-3" ><span> {{ $t('menu.rrhh.blog')}} </span><span> {{ $t('tFutureComunicate')}} </span></h2>
      </v-col>
    </v-row>

    <v-row>
      <p class="pl-10 ml-3"> {{ $t('tFutureBreakNews')}} </p>
    </v-row>
    <v-row justify="center" class="px-15">
      <v-tabs class="rounded-lg">
        <v-tab v-for="item in menuComunications" :key="item.title" class="">
          <v-chip color="primary">
            {{item.title}}
          </v-chip>

        </v-tab>
        <v-spacer></v-spacer>
        <v-menu offset-y bottom v-model="menuSelected" :close-on-click="true" >
          <template v-slot:activator="{ on, attrs }">
            <v-btn icon class="align-self-center mr-4" v-bind="attrs" v-on="on">
              <v-icon>mdi-dots-vertical</v-icon>
            </v-btn>
          </template>
          <v-list>
            <v-list-item link href="http://comunicacionesprueba.futurespace.es/" target="_blank">
                <v-list-item-icon><v-icon color="iconColor">mdi-note-edit</v-icon></v-list-item-icon>
                <v-list-item-title>Ir a Future Comunica</v-list-item-title>
            </v-list-item>
          </v-list>
        </v-menu>
      </v-tabs>
    </v-row>

    <v-row justify="center" class="px-13 my-5">
      <v-card  color="backgroundMiEspacio" max-width="auto" max-height="auto" class="rounded-lg" elevation="0" height="100%">
        <v-img :src="communications.img" height="320px"/>
        <div class="pa-2" style="height: auto">
          <v-row class="mt-4 d-flex flex-row justify-start">
            <v-row class="ml-1">
              <v-icon size="15px" class="mb-5 ml-4" :class="{link__dark: isDark, link__light: !isDark}">mdi-calendar-month-outline</v-icon>
              <v-text style="font-size: 12px !important; margin-left: 5px !important;" :class="{link__dark: isDark, link__light: !isDark}">{{ communications.date.split('-').reverse().join('-') }}</v-text>

            <v-row class="ml-3 mr-3" :href="communications.link" target="_blank">
              <v-icon size="15px" class="mb-5 mr-1 ml-3"  :class="{autor__dark: isDark, autor__light: !isDark}">mdi-account-multiple-outline</v-icon>
              <p class="pt-3 pl-1" style="font-size: 12px !important; "   :class="{autor__dark: isDark, autor__light: !isDark}" >{{ communications.author }}</p>
              </v-row>
            </v-row>
          </v-row>
          <h3 class="px-2 pt-4" style="font-weight: 0;
                          overflow: hidden;
                             text-overflow: ellipsis;
                             display: -webkit-box;
                             -webkit-line-clamp: 2; /* number of lines to show */
                                     line-clamp: 2;
                             -webkit-box-orient: vertical;">{{ communications.title }}</h3>

          <div class="ml-2 mt-2">
          <p style="font-weight: 0;
                          overflow: hidden;
                             text-overflow: ellipsis;
                             display: -webkit-box;
                             -webkit-line-clamp: 4; /* number of lines to show */
                                     line-clamp: 2;
                             -webkit-box-orient: vertical;">{{ communications.desc}}</p>
          </div>
        </div>
      </v-card>
    </v-row>

    <v-row no-gutters justify="center" class="px-7 ma-0">
      <v-col cols="12" md="4" v-for="(key, index) in communicationsSubmenu" :key="index">

          <v-col class="mb-6">
            <v-card   color="backgroundMiEspacio"
              max-width="auto" height="100%" class="rounded-lg"
                     target="_blank" elevation="0" style="border: 0.5px solid #c4c4c4 !important;"
                     :style="borderStyleObject">
              <v-img :src="key.img" :aspect-ratio="16/9"  height="167px"/>

              <v-divider class="mx-3"></v-divider>

              <div class="pa-2" style="height: 260px">
                <v-row class="pt-8 d-flex flex-row justify-start">
                  <v-row class="ml-1">
                    <v-icon size="15px" class="mb-5 ml-4" :class="{link__dark: isDark, link__light: !isDark}">mdi-calendar-month-outline</v-icon>
                    <p style="font-size: 12px !important; margin-left: 5px !important;" :class="{link__dark: isDark, link__light: !isDark}">{{ key.date.split('-').reverse().join('-') }}</p>

                  <v-row class="ml-3 mr-3" :href="key.link">
                    <v-icon size="15px" class="mb-5 mr-1 ml-3" :class="{autor__dark: isDark, autor__light: !isDark}">mdi-account-multiple-outline</v-icon>
                    <p class="pt-3" style="font-size: 12px !important; "  :class="{autor__dark: isDark, autor__light: !isDark}">{{ key.author }}</p>
                  </v-row>
                  </v-row>
                </v-row>
                <h3 class="px-2 pt-4" style="font-weight: 0;
                          overflow: hidden;
                             text-overflow: ellipsis;
                             display: -webkit-box;
                             -webkit-line-clamp: 2; /* number of lines to show */
                                     line-clamp: 2;
                             -webkit-box-orient: vertical;">{{ key.title }}</h3>
                <v-spacer></v-spacer>

                <div class="ml-2 mt-2">
                <p style="font-weight: 0;
                          overflow: hidden;
                             text-overflow: ellipsis;
                             display: -webkit-box;
                             -webkit-line-clamp: 4; /* number of lines to show */
                                     line-clamp: 2;
                             -webkit-box-orient: vertical;">{{ key.desc }}</p>
                </div>

              </div>

            </v-card>
          </v-col>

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
      communicationsSubmenu:[],
      menuComunications:[
        {title:'INICIO'},
        {title:'RRHH'},
        {title:'Sistemas'},
        {title:'TeamBuilding'},
        {title:'RSC'},
        {title:'Innovación'},
      ]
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
    }
  },
  mounted () {
    homeService.getFutureComunicaPosts()
        .then((response) => {
          console.log(response)
          this.communications = response.data[0]
          this.communicationsSubmenu=response.data
        })
        .catch((error) => {
          console.log(error)
        })
    .finally(()=>{
      this.communicationsSubmenu.splice(0,1)
    })
  }
}
</script>
<style lang="scss">

</style>

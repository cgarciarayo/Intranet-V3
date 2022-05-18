<template>
  <v-card class="my-6 py-0 rounded-xl mr-4" elevation="0" tile color="background3">
    <v-row>
      <h2 class="pl-10 py-3 mx-5" ><span> {{ $t('menu.rrhh.blog')}} </span><span> {{ $t('tFutureComunicate')}} </span></h2></v-row>
    <v-row>
      <p class="pl-10 mx-5"> {{ $t('tFutureBreakNews')}} </p>
    </v-row>
    <v-row justify="center" class="pl-15 pr-15">
      <v-tabs class="rounded-lg">
        <v-tab v-for="item in menuComunications" :key="item.title" class="px-6 mx-26">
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

    <v-row justify="center" class="pl-15 pr-15 my-5">
      <v-card  color="background3" max-width="auto" max-height="auto" class="rounded-lg" elevation="0">
        <v-img :src="communications.img" :aspect-ratio="27/9"/>
        <v-card class="my-0 py-0 pl-0" color="background3" elevation="0">
          <v-breadcrumbs divider="." class="pl-0 py-2">
            <v-breadcrumbs-item>
              <v-icon class="pl-3" :class="{link__dark: isDark, link__light: !isDark}">mdi-calendar-month-outline</v-icon>
              <v-text class="pl-1" :class="{link__dark: isDark, link__light: !isDark}">{{ communications.date.split('-').reverse().join('-') }}</v-text>
            </v-breadcrumbs-item>
            <v-breadcrumbs-item class="px-2" :href="communications.link" target="_blank">
              <v-icon  :class="{autor__dark: isDark, autor__light: !isDark}">mdi-account-multiple-outline</v-icon>
              <v-text  :class="{autor__dark: isDark, autor__light: !isDark}" class="pl-1">{{ communications.author }}</v-text>
              </v-breadcrumbs-item>
          </v-breadcrumbs>
          <h3 class="px-5 py-0">{{ communications.title }}</h3>
          <v-card-subtitle class="py-2">{{ communications.desc.substring(0,200)+'...' }}</v-card-subtitle>
        </v-card>
      </v-card>
    </v-row>

    <v-row no-gutters justify="center" class="pl-10 pr-10 ma-0">
      <v-col cols="12" md="4" v-for="(key, index) in communicationsSubmenu" :key="index">
        <v-hover v-slot:default="{ hover }">
          <v-col class="mb-6">
            <v-card  color="background3"  :elevation="hover ? 9 : 0"
              max-width="auto" max-height="auto"  class="rounded-lg">
              <v-img :src="key.img" :aspect-ratio="16/9"/>
              <v-card class="my-0 py-0 pl-0" color="background3" elevation="2">
                <v-breadcrumbs class="pl-0 px-0 py-2">
                  <v-breadcrumbs-item class="px-2">
                    <v-icon :class="{link__dark: isDark, link__light: !isDark}">mdi-calendar-month-outline</v-icon>
                    <v-text class="pa-0 ml-2" :class="{link__dark: isDark, link__light: !isDark}">{{ key.date.split('-').reverse().join('-') }}</v-text>
                  </v-breadcrumbs-item>
                  <v-breadcrumbs-item class="px-2" target="_blank" :href="key.link">
                    <v-icon :class="{autor__dark: isDark, autor__light: !isDark}">mdi-account-multiple-outline</v-icon>
                    <v-text class="ml-2"  :class="{autor__dark: isDark, autor__light: !isDark}">{{ key.author }}</v-text>
                  </v-breadcrumbs-item>
                </v-breadcrumbs>
                <h3 class="px-2 py-0">{{ key.title }}</h3>
                <v-card-subtitle class="py-2 px-2">{{ key.desc.substring(0,200)+'...' }}</v-card-subtitle>
              </v-card>
            </v-card>
          </v-col>
        </v-hover>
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

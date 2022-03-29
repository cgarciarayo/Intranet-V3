<template>
  <v-card class="my-6" elevation="4" tile :loading="this.communications.length === 0" color="background2">
    <v-row>
      <h2 class="pl-6 py-3 mx-5" ><span>Blog </span><span>Future</span><span> Comunica </span></h2></v-row>
    <v-row>
      <p class="pl-6 mx-5">No te pierdas las últimas noticias sobre Future</p>
    </v-row>
    <v-row justify="center" class="pl-6 pr-6">
      <v-tabs class="rounded-lg">
        <v-tab v-for="item in menuComunications" :key="item.title" class="px-3 mx-3">
          {{item.title}}
        </v-tab>
        <v-spacer></v-spacer>
        <v-menu offset-y bottom>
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
    <div id="divider" style="background-color:#026fc1; height: 4px; width:11%;" class="ml-6"></div>
    <div class="ma-3">
      <v-row no-gutters>

        <v-col cols="12" md="4" v-for="(key, index) in communications" :key="index">
          <v-hover v-slot:default="{ hover }">
            <v-col class="mb-6">
              <v-card  color="background3" id="card"
                :href="key.link"
                :elevation="hover ? 9 : 3"
                max-width="auto"
                max-height="auto"
                target="_blank">
                <v-img :src="key.img" :aspect-ratio="16/9"/>
                <v-divider></v-divider>
                <div id="card-title" class="ml-3 mt-3">
                  <h3>{{ key.title }}</h3>
                </div>
                <v-card-text class="cards-text-main-page">
                  {{ key.desc.substring(0,200)+'...' }}
                </v-card-text>
                <v-divider class="mx-3"></v-divider>
                <div class="pa-2 text-center">
                  <a> {{ key.author }} &bull;</a>
                  <a> {{ key.date.split('-').reverse().join('-') }}</a>
                </div>
              </v-card>
            </v-col>
          </v-hover>
        </v-col>
      </v-row>
    </div>
  </v-card>
</template>

<script>
import { homeService } from '@/services/home/home.service.js'

export default {
  name: 'futureComunica',
  data () {
    return {
      communications: [],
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
  mounted () {
    homeService.getFutureComunicaPosts()
        .then((response) => {
          console.log(response)
          this.communications = response.data
        })
        .catch((error) => {
          console.log(error)
        })
  }
}
</script>
<style lang="scss">
#card-title {
  min-height: 56px;
}
#card {
  border-radius:5px;
}

</style>

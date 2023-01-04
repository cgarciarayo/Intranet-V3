<template>
    <v-row id="more-about-us" class="d-flex flex-row justify-center">
      <v-col cols="12" class="py-0 my-0">
        <v-card class="mt-6 pt-2 pb-0 pb-8 mr-4 rounded-xl"  elevation="1" color="background3">
          <v-row>
            <h2 class="pl-10 mt-8 mx-5" ><span>{{ $t('tDiscoverMore')}}</span></h2>
            <v-spacer></v-spacer>
          </v-row>
          <v-row>
            <p class="pl-10 pt-4 mx-5">{{ $t('tDiscoverMoreSubtitle')}}</p>
          </v-row>
            <v-tabs class="px-16 pa-6 rounded-lg"
                    centered
                    hide-slider
                    background-color="background1"
                    center-active
                    active-class="active-tab">
              <v-tab v-for="item in menuCanalEnVivo" :key="item.title">
                <div color="primary" v-on:click="getVideos(item.id)">
                  {{item.title}}
                </div>
              </v-tab>
            </v-tabs>
          <v-row>
            <div class="row">
              <div class="col-lg-6 col-md-6 px-15 my-3 mx-2">
                <v-responsive :aspect-ratio="16/9" max-height="auto" class="text-center">
                  <iframe v-if="coverVideo"
                          title="Home cover video"
                          height="100%"
                          width="100%"
                          :src="coverVideo.url ? coverVideo.url.replace('watch?v=', 'embed/') : null"
                          marginwidth="0"
                          marginheight="0"
                          frameborder="0"
                          allow="autoplay; encrypted-media"
                          allowfullscreen>
                  </iframe>
                </v-responsive>
              </div>
              <div class="col-lg-4 col-md-4 my-3 px-10">
                <h2>{{ coverVideo ? coverVideo.nombre : ''}}</h2>
                <p class="mt-6">{{ coverVideo ? coverVideo.descripcion : ''}}</p>
              </div>
            </div>
          </v-row>
          <v-row v-if="videoCarrusel.length > 0">
            <v-slide-group multiple show-arrows class="my-3 mx-12">
              <v-slide-item v-for="(key, index) in videoCarrusel" :key="index" class="row">
                <v-responsive :aspect-ratio="16/9" max-height="auto" class="text-center ma-2">
                  <iframe title="Home cover video"
                          height="100%"
                          width="100%"
                          :src="key.url ? key.url.replace('watch?v=', 'embed/') : null"
                          marginwidth="0"
                          marginheight="0"
                          frameborder="0"
                          allow="autoplay; encrypted-media"
                          allowfullscreen>
                  </iframe>
                </v-responsive>
              </v-slide-item>
            </v-slide-group>
          </v-row>
        </v-card>
      </v-col>
    </v-row>
</template>

<script>
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js'

export default {
  name: 'moreAboutUs',
  data() {
    return {
      menuOpened: false,
      videos: [],
      originView: 'home',
      menuCanalEnVivo:[
        {title:'Eventos', id:0},
        {title:'Webinars', id:1},
        {title:'Team Future', id:2},
        {title:'Tecnologías', id:3},
        {title:'Transformando el futuro', id:4},
        {title:'Team Building', id:5},
        {title:'FS Interno', id:6},
        {title:'Datathones', id:7},
      ],
    }
  },
  computed: {
    coverVideo(){
      return this.videos ? this.videos[0] : {}
    },
    videoCarrusel(){
        if(this.videos){
          return this.videos.slice(1)
        }else {
          return []
        }
    }
  },
  methods: {
    getVideos(idTipoVideo){
      comunicacionService.getVideos(this.originView, idTipoVideo)
          .then((response) => {
            this.videos = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    }
  },
  created() {
    this.getVideos(this.menuCanalEnVivo[0].id)
  }
}
</script>
<style scoped>
#card-title {
  min-height: 56px;
}
#menu {
  border-radius:5px;
}
.t1 {
  color: black;
}
.t2 {
  color: #026fc1;
}

</style>

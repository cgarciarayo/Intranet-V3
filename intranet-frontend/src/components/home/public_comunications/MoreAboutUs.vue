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
        <v-row>
          <v-col cols="12" xl="10">
          <v-tabs class="px-12 pa-6 rounded-lg"
                  centered
                  hide-slider
                  background-color="background1"
                  center-active
                  active-class="active-tab">
            <v-tab class="ml-6" v-for="item in menuCanalEnVivo" :key="item.title">
              <div style="font-size: small" color="primary" v-on:click="getVideos(item.id)">
                {{item.title}}
              </div>
            </v-tab>
          </v-tabs>
          </v-col>
        </v-row>
        <v-row>
          <div class="row">
            <div class="col-lg-6 col-md-6 px-15 my-3 mx-2">
              <v-responsive :aspect-ratio="16/9" max-height="auto" class="text-center">
                <iframe v-if="coverVideo"
                        title="Home cover video"
                        height="100%"
                        width="100%"
                        :src="coverVideo.url ? coverVideo.url.replace('watch?v=', 'embed/') : null"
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
import { resolveTransitionHooks } from '@vue/runtime-dom'

export default {
name: 'moreAboutUs',
data() {
  return {
    tiposVideos: [],
    menuCanalEnVivo: [],
    menuOpened: false,
    videos: [],
    originView: 'home',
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
  },
  getTiposVideo(){
    comunicacionService.getTiposVideo()
      .then((response) => {
        this.tiposVideo = response.data
        for(let i=0; i<this.tiposVideo.length; i++)
        {
            let tipoVideo = {
              title: this.tiposVideo[i].nombre,
              id: this.tiposVideo[i].idTipoVideo
            }

            console.log(tipoVideo)

            this.menuCanalEnVivo.push(tipoVideo);            
        }

        this.getVideos(this.menuCanalEnVivo[0].id)
        
      })
      .catch((error) => {
        this.gestionAvisos( 'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
  },
},
created() {
  this.getTiposVideo()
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

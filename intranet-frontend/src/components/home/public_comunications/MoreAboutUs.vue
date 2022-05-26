<template>
    <v-row class="d-flex flex-row justify-center">
      <v-col cols="12" class="py-0 my-0">
        <v-card class="mt-6 pt-2 pb-0 mr-4 rounded-xl"  elevation="1" color="background3">
          <v-row>
            <h2 class="pl-10 pt-8 mx-5" ><span>{{ $t('tDiscoverMore')}}</span></h2>
            <v-spacer></v-spacer>
            <v-col cols="auto" class="text-right pb-1">
              <v-menu  id="menu" offset-y v-model="menuOpened">
                <template v-slot:activator="{ on, attrs }">
                  <h3 class="pa-6 pb-3">
              <span class="text-explora-mas"
                    v-bind="attrs"
                    v-on="on"
              >{{ $t('tExploreMore')}}
                <v-list-item-icon class="ma-0">
                  <v-icon
                      v-bind="attrs"
                      v-on="on"
                      v-if="menuOpened === true">mdi-chevron-down</v-icon>
                  <v-icon
                      v-bind="attrs"
                      v-on="on"
                      v-else>mdi-chevron-right</v-icon>
                </v-list-item-icon>
              </span>
                  </h3>
                </template>
                <v-list>
                  <v-list-item :href="item.url" target="_blank"
                               v-for="(item, index) in items"
                               :key="index"
                  >
                    <v-list-item-title>
                      <v-icon>{{ item.icon }}</v-icon>
                      {{ item.title }}</v-list-item-title>
                  </v-list-item>
                </v-list>
              </v-menu>
            </v-col>
          </v-row>
          <v-row>
            <p class="pl-10 mx-5">{{ $t('tDiscoverMoreSubtitle')}}</p>
          </v-row>
          <v-row>
              <div v-for="(key, index) in coverVideo" :key="index" class="row">
                <div class="col-lg-6 col-md-6 px-15 my-3 mx-2">
                  <v-responsive :aspect-ratio="16/9" max-height="auto" class="text-center">
                    <iframe title="Home cover video"
                            height="100%"
                            width="100%"
                            :src="key.url.replace('watch?v=', 'embed/')"
                            marginwidth="0"
                            marginheight="0"
                            frameborder="0"
                            allow="autoplay; encrypted-media"
                            allowfullscreen>
                    </iframe>
                  </v-responsive>
                </div>
                <div class="col-lg-4 col-md-4 px-10">
                  <h2>{{ key.nombre }}</h2>
                  <p class="mt-6">{{ key.descripcion }}</p>
                </div>
              </div>
              <v-slide-group multiple show-arrows class="my-3">
                <v-slide-item v-for="(key, index) in videos" :key="index" class="row">
                  <v-responsive :aspect-ratio="16/9" max-height="auto" class="text-center ma-2">
                    <iframe title="Home cover video"
                            height="100%"
                            width="100%"
                            :src="key.url.replace('watch?v=', 'embed/')"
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
      coverVideo: [],
      videos: [],
      items: [
        {
          title: 'Visita nuestro canal',
          url: 'https://www.youtube.com/channel/UCE5B4NVXjFSgmbzEH93gdxw/',
          icon: 'mdi-youtube'
        },
        {
          title: 'Conferencias',
          url: 'https://www.youtube.com/playlist?list=PL9-2LLCXhHHyXjpRNAJJN_C5zDy7TC9sn',
          icon: 'mdi-account-voice'
        },
        {
          title: 'Entrevistas',
          url: 'https://www.youtube.com/playlist?list=PL9-2LLCXhHHz0dXaxPvE5-KXjZ9fRqKSx',
          icon: 'mdi-microphone-variant'
        },
        // Esta lista no es accesible por ser privada
        // {
        //   title: 'Datathones',
        //   url: 'https://www.youtube.com/playlist?list=PL9-2LLCXhHHwZAvf2UcPvBj0S3SWHxrDM',
        //   icon: 'mdi-language-xaml'
        // },
        {
          title: 'FutureSpace',
          url: 'https://www.youtube.com/playlist?list=PL9-2LLCXhHHwMnjyUbeJquGpA_7QwfxYE',
          icon: 'mdi-office-building'
        },
        // Estas litas no son accesibles por ser privadas
        // {
        //   title: 'TeamBuilding',
        //   url: 'https://www.youtube.com/playlist?list=PL9-2LLCXhHHyLTKs8pv5ajcxoul6-Togt',
        //   icon: 'mdi-account-hard-hat'
        // },
        // {
        //   title: 'TeamFuture',
        //   url: 'https://www.youtube.com/playlist?list=PL9-2LLCXhHHwlbZ6yb8_JZWHT4chi6Gee',
        //   icon: 'mdi-microphone-variant'
        // },
        {
          title: 'Tecnologías',
          url: 'https://www.youtube.com/playlist?list=PL9-2LLCXhHHw8zJB1AJjM5pKedUwLusUC',
          icon: 'mdi-tablet-cellphone'
        },
        {
          title: 'Transformando el Futuro',
          url: 'https://www.youtube.com/playlist?list=PL9-2LLCXhHHz0LF6pOi5HthBp7k02td7C',
          icon: 'mdi-electron-framework'
        },
        {
          title: 'Webbinars',
          url: 'https://www.youtube.com/playlist?list=PL9-2LLCXhHHyJ0Jlj7bRuyhktibd_iUE0',
          icon: 'mdi-cast-education'
        }
      ]
    }
  },
  methods: {
    getVideosCarousel() {
      const originView = 'home'

      comunicacionService.getVideos(originView)
          .then((response) => {
            console.log(response)
            this.videos = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    getHomeCoverVideo() {
      comunicacionService.getHomeCoverVideo()
          .then((response) => {
            console.log(response)
            this.coverVideo = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
  },
  mounted() {
    this.getVideosCarousel()
    this.getHomeCoverVideo()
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

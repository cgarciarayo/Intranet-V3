<template>
  <v-card class="my-6 rounded-xl mr-4" elevation="4" tile :loading="this.futureBites.length === 0" color="background2">
    <v-row>
      <v-col>
        <h2 class="pl-6 py-3">
          <span> {{ $t('menu.rrhh.blog')}} </span><span> {{ $t('tFutureBites')}} </span>
        </h2>
      </v-col>
      <v-spacer></v-spacer>
      <v-col class="text-right" id="explore">
        <h3 class="pa-6">
          <a :class="{link__dark: isDark, link__light: !isDark}" style="text-decoration-line: initial;"
             href="https://www.futurespace.es/blog-future-bites"
             target="_blank"><span :class="{link__dark: isDark, link__light: !isDark}" class="text-explora-mas"> {{ $t('tExploreMore')}} </span><v-icon>mdi-chevron-right</v-icon></a>
        </h3>
      </v-col>
    </v-row>
    <div id="divider" style="background-color:#026fc1; height: 4px; width:11%;" class="ml-6"></div>
    <div class="ma-3">
      <v-row no-gutters>
        <v-col class="col-lg-4 col-md-4" v-for="(key, index) in futureBites" :key="index">
          <v-hover v-slot:default="{ hover }">
            <v-col class="mb-6">
              <v-card color="background3" id="card"
                      :href="key.link"
                      :elevation="hover ? 9 : 3"
                      max-width="auto"
                      max-height="auto"
                      target="_blank"
              >
                <v-img :src="key.img"/>
                <v-divider></v-divider>
                <div id="card-title" class="ml-3 mt-3">
                  <h3>{{ key.title }}</h3>
                </div>
                <v-card-text class="cards-text-main-page">
                  {{ key.desc.substring(0,200)+'...' }}
                </v-card-text>
                <v-divider class="mx-3"></v-divider>
                <div class="pa-2 text-center">
                  <a :class="{link__dark: isDark, link__light: !isDark}"> {{ key.author }} &bull;</a>
                  <a :class="{link__dark: isDark, link__light: !isDark}"> {{ key.date.split('-').reverse().join('-') }} </a>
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
  name: 'futureBites',
  data () {
    return {
      futureBites: []
    }
  },
  mounted () {
    homeService.getFutureBitesPosts()
        .then((response) => {
          console.log(response)
          this.futureBites = response.data
        })
        .catch((error) => {
          console.log(error)
        })
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  }
}
</script>

<style scoped>
#dot {
  font-style: inherit;
}
a {
  color: black;
}
#autor {
  min-height: 64px;
}
#card-title {
  min-height: 56px;
}
#card {
  border-radius:5px;
}
.link__light{
  color: #024482;
}
.link__dark{
  color: white;
}

</style>

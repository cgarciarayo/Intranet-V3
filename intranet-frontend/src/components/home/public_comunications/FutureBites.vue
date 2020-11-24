<template>
  <v-card class="my-6" elevation="4" tile :loading="this.futureBites.length === 0">
    <v-row>
      <v-col>
        <h1 class="pl-6 py-3">
          <a style="text-decoration-line: initial;"
             href="https://www.futurespace.es/blog-future-bites"
             target="_blank"><span class="t1">Blog</span><span id="t2"> Future Bites</span></a>
        </h1>
      </v-col>
      <v-spacer></v-spacer>
      <v-col class="text-right" id="explore">
        <h3 class="pa-6">
          <a style="text-decoration-line: initial;"
             href="https://www.futurespace.es/blog-future-bites"
             target="_blank"><span class="t2">EXPLORA MÁS</span><v-icon>mdi-chevron-right</v-icon></a>
        </h3>
      </v-col>
    </v-row>
    <div id="divider" style="background-color:#026fc1; height: 3.5px; width:11%;" class="ml-6"></div>
    <div class="ma-3">
      <v-row no-gutters>
        <v-col class="col-lg-4 col-md-4" v-for="(key, index) in futureBites" :key="index">
          <v-hover v-slot:default="{ hover }">
            <v-col class="mb-6">
              <v-card id="card"
                      :href="key.link"
                      :elevation="hover ? 9 : 3"
                      max-width="auto"
                      max-height="auto"
                      target="_blank"
              >
                <v-img :src=" key.img "/>
                <v-divider></v-divider>
                <div id="card-title" class="ml-3 mt-3">
                  <h3>{{ key.title }}</h3>
                </div>
                <v-card-text>
                  {{ key.desc.substring(0,200)+'...' }}
                </v-card-text>
                <v-divider class="mx-3"></v-divider>
                <div class="pa-2 text-center">
                  <a> {{ key.author }} &bull;</a>
                  <a> {{ key.date.split('-').reverse().join('-') }} </a>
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
.t1 {
  color: black;
}
.t2 {
  color: #026fc1;
}
#explore span:hover{
  color: #002844;
}

</style>

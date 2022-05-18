<template>

  <v-row>
    <v-col cols="12" class="py-0 my-0">
      <v-card class="mt-6 pt-2 pb-0 mr-4 rounded-xl"  elevation="0" color="background3">
        <v-row>
          <h2 class="pl-10 py-3 mx-5" ><span>{{ $t("home.FeriasEventos.title")}}</span></h2>
        </v-row>
        <v-row>
          <p class="pl-10 mx-5">{{ $t("home.FeriasEventos.subtitle")}}</p>
        </v-row>

          <v-row class="px-6 pb-6 d-flex flex-row justify-center">
            <v-col class="px-6" cols="12" sm="6" md="3"  v-for="(key, index) in futureBites" :key="index">

                  <v-card class="my-0 px-0 py-0 rounded-lg d-flex flex-column "
                          color="background3" id="card"
                          :href="key.link"

                          target="_blank"
                          height="100%"
                  >
                   <v-img height="167px" :src="key.img"/>


                    <v-divider class="mx-3"></v-divider>
                    <div class="pa-2" style="height: 167px">
                      <v-row class="mt-3 d-flex flex-row justify-start">

                          <v-row class="ml-1">
                        <v-icon size="15px" class="mb-5 ml-4"  :class="{link__dark: isDark, link__light: !isDark}" >mdi-calendar</v-icon>
                        <p style="font-size: 12px !important; margin-left: 5px !important;" :class="{link__dark: isDark, link__light: !isDark}">  {{ key.date.split('-').reverse().join('-') }} &bull;</p>

                            <v-row class="ml-3 mr-3">
                              <v-icon size="15px" class="mb-5 mr-1 ml-3" :class="{autor__dark: isDark, autor__light: !isDark}">mdi-account-multiple-outline</v-icon>
                              <p style="font-size: 12px !important; " :class="{autor__dark: isDark, autor__light: !isDark}">  {{ key.author }} </p>
                            </v-row>

                          </v-row>



                      </v-row>



                    <div id="card-title" class="ml-4 mt-1">
                      <p style="font-weight: 600;
                          overflow: hidden;
                             text-overflow: ellipsis;
                             display: -webkit-box;
                             -webkit-line-clamp: 2; /* number of lines to show */
                                     line-clamp: 2;
                             -webkit-box-orient: vertical;">
                        {{ key.title }}</p>
                    </div>


                    </div>

                  </v-card>

            </v-col>
          </v-row>

      </v-card>
    </v-col>
  </v-row>

</template>

<script>
import { homeService } from '@/services/home/home.service.js'

export default{
  name: 'FeriasEventos',
   data(){
    return{
      futureBites:[]
    }

},
  computed:{
    isDark(){
      return this.$vuetify.theme.dark;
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
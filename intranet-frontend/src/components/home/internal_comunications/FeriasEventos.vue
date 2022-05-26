<template>
  <v-row class="">
    <v-col cols="12" class="py-0">
      <v-card class="mt-6 pt-6 pb-0 mr-4 rounded-xl"  elevation="1" color="background3">
        <v-row>
          <h2 class="pl-8 py-3 mx-5" ><span>{{ $t("home.FeriasEventos.title")}}</span></h2>
        </v-row>
        <v-row>
          <p class="pl-8 mx-5">{{ $t("home.FeriasEventos.subtitle")}}</p>
        </v-row>

          <v-row class="px-6 pb-6 d-flex flex-row justify-center">
            <v-col class="px-6" cols="12" sm="6" md="3"  v-for="(key, index) in futureBites" :key="index">

                  <v-card class=" px-0 py-0 rounded-lg d-flex flex-column v_card_border"
                          elevation="0"
                          style="border: 0.5px solid #c4c4c4 !important;"
                          :style="borderStyleObject"
                          color="backgroundMiEspacio"
                          :href="key.link"
                          target="_blank"
                          height="100%"
                  >
                   <v-img height="167px" :src="key.img"/>


                    <v-divider class="mx-3"></v-divider>
                    <div class="pa-2" style="height: 167px">
                      <v-row class="ml-3 mt-1 d-flex flex-row justify-start">

                            <v-icon size="15px"  :class="{link__dark: isDark, link__light: !isDark}" >mdi-calendar</v-icon>
                            <p class="mt-4 ml-1 mr-3" style="font-size: 12px !important;" :class="{link__dark: isDark, link__light: !isDark}">  {{ key.date.split('-').reverse().join('-') }} &bull;</p>
                            <v-icon size="15px"  :class="{autor__dark: isDark, autor__light: !isDark}">mdi-account-multiple-outline</v-icon>
                            <p class="mt-4 ml-1" style="font-size: 12px !important; " :class="{autor__dark: isDark, autor__light: !isDark}">  {{ key.author }} </p>

                      </v-row>



                    <div id="card-title" class="ml-4 mt-3">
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
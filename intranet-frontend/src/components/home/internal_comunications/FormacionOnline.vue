<template>

  <v-row class="d-flex flex-row justify-center">
    <v-col cols="12" class="py-0 my-0">
      <v-card class="mt-6 pt-2 pb-0 mr-4 rounded-xl"  elevation="1" color="background3">
        <v-row>
          <h2 class="pl-10 pt-8 mx-5" ><span>{{ $t("home.OnlineLearning.title")}}</span></h2>
        </v-row>
        <v-row>
          <p class="pl-10 pt-4 mx-5">{{ $t("home.OnlineLearning.subtitle")}}</p>
        </v-row>

        <v-row class="px-6 pb-7 pt-6" >
          <v-col cols="12" md="6" lg="3" class="pt-sm-7">
            <v-card class="my-0 px-0 ml-3 mr-3 py-0 rounded-lg d-flex flex-column"  elevation="1"  height="100%" color="background2">
              <v-row class="justify-center mt-n8">
                <v-div style="position: relative; left: 0; top: 0;">
                  <v-img  :src="require(`@/assets/VectorCheck.svg`)"></v-img>
                </v-div>
              </v-row>
              <v-row class="justify-center">
                <h3 class="text-center py-3 mx-5" ><span>{{ $t("home.OnlineLearning.TrainingCheck.title")}}</span></h3>
              </v-row>
              <v-row class="text-center">
                <p class="pl-5 pr-5">{{ $t("home.OnlineLearning.TrainingCheck.subtitle")}}</p>
              </v-row>
              <v-row class="justify-center align-end mb-4 pt-2">
                <v-btn :class="{btn_formacionOnlione_light: !isDark, btn_formacionOnlione_dark: isDark}"
                       v-on:click= "goTo(linkToCheque)">
                  {{ $t("home.OnlineLearning.TrainingCheck.btn") }}
                </v-btn>
              </v-row>
            </v-card>
          </v-col>

          <v-col cols="12" md="6" lg="3" class="pt-sm-7 mt-5 mt-sm-0">
            <v-card class="my-0 px-0 ml-3 mr-3 py-0 rounded-lg d-flex flex-column margin_card2"  elevation="1" height="100%" color="background2">
              <v-row class="justify-center mt-n8">
                <v-div style="position: relative; left: 0; top: 0;">
                  <v-img  :src="require(`@/assets/VectorTime.svg`)"></v-img>
                </v-div>
              </v-row>
              <v-row class="justify-center">
                <h3 class="text-center py-3 mx-5" ><span>{{ $t("home.OnlineLearning.RequestTraining.title")}}</span></h3>
              </v-row>
              <v-row class="text-center">
                <p class="pl-5 pr-5">{{ $t("home.OnlineLearning.RequestTraining.subtitle")}}</p>
              </v-row>
              <v-row class="justify-center align-end mb-4 pt-2">
                <v-btn :class="{btn_formacionOnlione_light: !isDark, btn_formacionOnlione_dark: isDark}" v-on:click= "goTo(linkToFolder)">
                  {{ $t("home.OnlineLearning.RequestTraining.btn") }}
                </v-btn>
              </v-row>
            </v-card>
          </v-col>

          <v-col cols="12" md="6" lg="3" class="pt-sm-7 mt-5 mt-sm-0">
            <v-card class="my-0 px-0 ml-3 mr-3 py-0 rounded-lg d-flex flex-column"  elevation="1" height="100%" color="background2">
              <v-row class="justify-center mt-n8">
                <v-div style="position: relative; left: 0; top: 0;">
                  <v-img  :src="require(`@/assets/VectorGraduation.svg`)"></v-img>
                </v-div>
              </v-row>
              <v-row class="justify-center">
                <h3 class="text-center py-3 mx-5" ><span>{{ $t("home.OnlineLearning.OnlineCourses.title")}}</span></h3>
              </v-row>
              <v-row class="text-center">
                <p class="pl-5 pr-5">{{ $t("home.OnlineLearning.OnlineCourses.subtitle")}}</p>
              </v-row>
              <v-row class="justify-center align-end mb-4 pt-2">
                <v-btn disabled :class="{btn_formacionOnlione_light: !isDark, btn_formacionOnlione_dark: isDark}">
                  {{ $t("home.OnlineLearning.OnlineCourses.btn") }}
                </v-btn>
              </v-row>
            </v-card>
          </v-col>

          <v-col cols="12" md="6" lg="3" class="pt-sm-7 mt-5 mt-sm-0">
            <v-card class="my-0 px-0 ml-3 mr-3 py-0 mr-3 rounded-lg d-flex flex-column"  elevation="1"  height="100%" color="background2">
              <v-row class="justify-center mt-n8">
                <v-div style="position: relative; left: 0; top: 0;">
                  <v-img  :src="require(`@/assets/VectorLaptop.svg`)"></v-img>
                </v-div>
              </v-row>
              <v-row class="justify-center">
                <h3 class="text-center py-3 mx-5" ><span>{{ $t("home.OnlineLearning.TechnologyNews.title")}}</span></h3>
              </v-row>
              <v-row class="text-center">
                <p class="pl-5 pr-5">{{ $t("home.OnlineLearning.TechnologyNews.subtitle")}}</p>
              </v-row>
              <v-row class="justify-center align-end mb-4 pt-2">
                <v-btn :class="{btn_formacionOnlione_light: !isDark, btn_formacionOnlione_dark: isDark}"  href="https://www.futurespace.es/blog-future-bites">
                  {{ $t("home.OnlineLearning.TechnologyNews.btn") }}
                </v-btn>
              </v-row>
            </v-card>
          </v-col>
        </v-row>
      </v-card>
    </v-col>
  </v-row>

</template>
<script>
export default{
  name: 'formacionOnline',
  methods:{
    goTo(link){
      window.open(link)
    }
  },

  computed:{
    isDark(){
      return this.$vuetify.theme.dark;
    },
    user(){
      const user = JSON.parse(this.$store.getters.user);
      return user
    },
    linkToCheque(){

      return this.user.oficina.idOficina === 1
      ? "https://drive.google.com/drive/folders/0B5tj8Jy1IwVBc2ZadzBUVmg5bVU?resourcekey=0-gUGOL_zLq6QUWlkZhAWgvQ"
      : "https://docs.google.com/document/d/1Bg8TszbgVUqHeKh_oWFuwRH32-4lfilS/edit "
    },
    linkToFolder(){

      return this.user.oficina.idOficina === 1
          ? "https://drive.google.com/drive/folders/0B5tj8Jy1IwVBdG9Sa0VQTVpoX0E?resourcekey=0-ik1CwNA5V0gVk6-7Os24KA"
          : "https://drive.google.com/drive/folders/1_cIUWA0ZaupTll5zqRmc-atVh9tmiZKk?ths=true"
    }
  }

}

</script>
<template>
  <v-card elevation="1" tile class="img_display rounded-xl mr-4" :img="require('../../../assets/Banner-Corporate.png')" height="310px" v-show="show">
<!--    <v-img class="img_display" height="290px">-->
<!--      <v-row justify="center" no-gutters>-->
<!--        <v-col cols="auto">-->
          <v-card class="ma-auto" max-width="800px" flat color="transparent">
            <v-card-actions class="pt-5"><v-icon class="close_class" large @click="show=!show">mdi-close</v-icon></v-card-actions>
            <v-card-title class="title_corporate justify-center pt-0">{{ $t("home.CorporateBenefits.title") }}</v-card-title>
            <v-card-subtitle class="subtitle_corporate" align="center">{{ $t("home.CorporateBenefits.subtitle") }}</v-card-subtitle>
            <v-card-text class="text_corporate" align="center">{{ $t("home.CorporateBenefits.text") }}</v-card-text>
            <v-card-actions class="flex-column pt-0">
              <v-btn color="primary" class="mb-2" @click="goTo('https://futurespace.benefitsatwork.es/login?wt_mc=news.2021.12.A.None')">
                {{ $t("home.CorporateBenefits.button") }}
              </v-btn>
              <a class="url_corporate "  @click="goTo('https://futurespace.benefitsatwork.es/login?wt_mc=news.2021.12.A.None')">
                {{ $t("home.CorporateBenefits.urlCB") }}
              </a>
            </v-card-actions>
          </v-card>
<!--        </v-col>-->
<!--      </v-row>-->
<!--      <v-row justify="center" no-gutters class="mt-1 d-flex align-end ">-->
<!--        -->
<!--      </v-row>-->
<!--    </v-img>-->

  </v-card>
</template>

<script>
export default {
  name: "FutureBites",
  data () {
    return {
      show:true,
    }
  },
  methods:{
    goTo (link) {
      window.open(link,'_blank')
    },
  }
}
</script>

<style scoped>
.close_class{
  color: #026fc1 !important;
}

.title_corporate{
  background-color: transparent!important;
  margin-bottom: 15px;
  color: #026fc1 !important;
  font-size: 45px!important;
  font-weight: bold;
}

.subtitle_corporate{
  background-color: transparent!important;
  color: black !important;
  font-size: 20px!important;
  font-weight: bold;
}

.text_corporate{
  color: black !important;
}

@media (max-width: 959px) {
  .title_corporate {
    font-size: 25px !important;
    margin-botton: -8px !important;
    martin-top: -5px !important;
  }

  .subtitle_corporate {
    font-size: 13px !important;
    margin-bottom: -7px !important;
    padding-bottom: -5px !important;
  }

  .text_corporate {
    font-size: 12px !important;
    padding-bottom: -5px !important;
  }

  .img_display{
    height: auto !important;
    padding-bottom: 12px !important;
    padding-inline: 12px !important;
  }
}

@media (max-width: 599px) {
  .img_display{
    background-image: none !important;
    background-color: white !important;}
}

.url_corporate{
  font-weight: bold;
  color: black;
}

</style>
<template>
  <v-card elevation="1" tile color="background2" class="rounded-xl mr-4" height="290px"  v-show="show">
    <v-img :src="require('../../../assets/Banner-Corporate.png')" height="290px">
      <v-row justify="center">
        <v-col cols="auto">
          <v-card max-width="800px" flat color="transparent">
            <v-card-actions><v-icon class="close_class" large @click="show=!show">mdi-close</v-icon></v-card-actions>
            <v-card-title class="title_corporate justify-center mt-n15 mt-sm-n8">{{ $t("home.CorporateBenefits.title") }}</v-card-title>
            <v-card-subtitle class="subtitle_corporate" align="center">{{ $t("home.CorporateBenefits.subtitle") }}</v-card-subtitle>
            <v-card-text align="center" style="color: black">{{ $t("home.CorporateBenefits.text") }}</v-card-text>
            <v-card-actions class="justify-center">
              <v-btn color="primary" class="mt-n4" @click="goTo('https://futurespace.benefitsatwork.es/login?wt_mc=news.2021.12.A.None')">
                {{ $t("home.CorporateBenefits.button") }}
              </v-btn>
            </v-card-actions>
          </v-card>
        </v-col>
      </v-row>
      <v-row justify="center" class="mt-n2 d-flex align-end ">
        <a class="url_corporate "  @click="goTo('https://futurespace.benefitsatwork.es/login?wt_mc=news.2021.12.A.None')">
          {{ $t("home.CorporateBenefits.urlCB") }}
        </a>
      </v-row>
    </v-img>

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
@media (max-width: 960px) {
  .title_corporate {
    font-size: 25px !important;
    margin-botton: -8px !important;
    martin-top: -5px !important;
  }
}
.subtitle_corporate{
  background-color: transparent!important;
  color: black !important;
  font-size: 20px!important;
  font-weight: bold;
}

@media (max-width: 960px) {
  .subtitle_corporate {
    font-size: 13px !important;
    margin-bottom: -7px !important;
    padding-bottom: -5px !important;
  }
}

.url_corporate{
  font-weight: bold;
  color: black;
}

</style>
<template>
  <v-card elevation="1" tile color="background2" class="rounded-xl mr-4" min-height="300px">
    <div class=" fill-height corporate_bg" style="overflow: hidden">
      <v-row justify="center"  v-show="show">
        <v-col cols="auto" align-self="center">
          <v-card max-width="800px" flat color="transparent">
            <v-card-actions><v-icon class="close_class" large @click="show=!show">mdi-close</v-icon></v-card-actions>
            <v-card-title class="title_corporate justify-center">{{ $t("home.CorporateBenefits.title") }}</v-card-title>
            <v-card-subtitle class="subtitle_corporate" align="center">{{ $t("home.CorporateBenefits.subtitle") }}</v-card-subtitle>
            <v-card-text align="center" style="color: black">{{ $t("home.CorporateBenefits.text") }}</v-card-text>
            <v-card-actions class="justify-center">
              <v-btn color="primary" @click="goTo('https://futurespace.benefitsatwork.es/login?wt_mc=news.2021.12.A.None')">
                {{ $t("home.CorporateBenefits.button") }}
              </v-btn>
            </v-card-actions>
          </v-card>
        </v-col>
      </v-row>
      <v-row justify="center">
        <v-text class="url_corporate "  @click="goTo('https://futurespace.benefitsatwork.es/login?wt_mc=news.2021.12.A.None')">
          {{ $t("home.CorporateBenefits.urlCB") }}
        </v-text>
      </v-row>
    </div>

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
.corporate_bg {
  /* Location of the image */
  background-image: url("../../../assets/CorporateBenefits.png");
  /* Background image is centered vertically and horizontally at all times */
  background-position: center center;

  /* Background image doesn't tile */
  background-repeat: no-repeat;

  /* Background image is fixed in the viewport so that it doesn't move when
     the content's height is greater than the image's height */
  background-attachment: fixed;

  /* This is what makes the background image rescale based
     on the container's size */
  background-size: cover;
}
.close_class{
  color: #026fc1 !important;
}
.title_corporate{
  background-color: transparent!important;
  margin-bottom: 25px;
  color: #026fc1 !important;
  font-size: 48px!important;
  font-weight: bold;
}
.subtitle_corporate{
  background-color: transparent!important;
  color: black !important;
  font-size: 24px!important;
  font-weight: bold;
}
.url_corporate{
  font-weight: bold;
  color: black;
}

</style>
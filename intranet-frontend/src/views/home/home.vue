<template>
  <div class="pl-2">
    <bannerHome></bannerHome>
    <future-benefits></future-benefits>
    <mi-espacio></mi-espacio>
    <v-row class="mt-2">
      <v-col class="col-lg-9">
        <future-comunica></future-comunica>
      </v-col>
      <v-col class="col-lg-3">
        <tweets></tweets>
      </v-col>
    </v-row>

    <formacion-online class="mt-n5"></formacion-online>
    <v-row class="mt-8">
      <v-col>
        <more-about-us></more-about-us>
      </v-col>
    </v-row>
    <future-space-tools class="mt-12 mr-4"></future-space-tools>
    <ferias-eventos class="mt-3"></ferias-eventos>
  </div>
</template>

<script>
import bannerHome from "../../components/home/BannerHome.vue";
import tweets from "@/components/home/public_comunications/Tweets.vue";
import futureComunica from "@/components/home/internal_comunications/FutureComunica.vue";
import futureSpaceTools from "@/components/home/FutureSpaceTools.vue";
import moreAboutUs from "@/components/home/public_comunications/MoreAboutUs.vue";
import miEspacio from "@/components/home/internal_comunications/MiEspacio";
import FutureBenefits from "@/components/home/internal_comunications/FutureBenefits";
import formacionOnline from "@/components/home/internal_comunications/FormacionOnline.vue";
import FeriasEventos from "../../components/home/internal_comunications/FeriasEventos";

export default {
  name: "homeView",

  components: {
    tweets,
    futureComunica,
    futureSpaceTools,
    moreAboutUs,
    miEspacio,
    FutureBenefits,
    formacionOnline,
    FeriasEventos,
    bannerHome,
  },

};
</script>


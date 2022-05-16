<template>
  <div class="my-10">
    <future-benefits></future-benefits>
    <mi-espacio></mi-espacio>
    <v-row class="py-0 my-0">
      <v-col class="col-lg-9">
        <future-comunica></future-comunica>
      </v-col>
      <v-col class="col-lg-3">
        <tweets></tweets>
      </v-col>
    </v-row>

    <formacion-online></formacion-online>



    <v-row>
      <v-col>
        <more-about-us></more-about-us>
      </v-col>
    </v-row>
    <future-space-tools></future-space-tools>
    <ferias-eventos></ferias-eventos>
  </div>
</template>

<script>
import tweets from '@/components/home/public_comunications/Tweets.vue'
import futureComunica from '@/components/home/internal_comunications/FutureComunica.vue'
import futureSpaceTools from '@/components/home/FutureSpaceTools.vue'
import moreAboutUs from '@/components/home/public_comunications/MoreAboutUs.vue'
import miEspacio from "@/components/home/internal_comunications/MiEspacio"
import FutureBenefits from "@/components/home/internal_comunications/FutureBenefits"
import formacionOnline from "@/components/home/internal_comunications/FormacionOnline.vue"
import FeriasEventos from "../../components/home/internal_comunications/FeriasEventos";


export default {
  name: 'homeView',

  components: {
    tweets,
    futureComunica,
    futureSpaceTools,
    moreAboutUs,
    miEspacio,
    FutureBenefits,
    formacionOnline,
    FeriasEventos

  },
}
</script>
<style scoped>
</style>

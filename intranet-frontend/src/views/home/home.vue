<template>
  <div class="my-10">
    <future-space-tools></future-space-tools>
    <mi-espacio></mi-espacio>
    <v-row class="py-0 my-0">
      <v-col cols="12"  class="py-0 my-0">
        <future-comunica></future-comunica>
      </v-col>
    </v-row>

    <formacion-online></formacion-online>


    <v-row>
      <v-col class="col-lg-3">
        <tweets></tweets>
      </v-col>
      <v-col class="col-lg-9">
        <future-bites></future-bites>
      </v-col>
    </v-row>

    <v-row>
      <v-col>
        <more-about-us></more-about-us>
      </v-col>
    </v-row>
  </div>
</template>

<script>
import tweets from '@/components/home/public_comunications/Tweets.vue'
import futureComunica from '@/components/home/internal_comunications/FutureComunica.vue'
import futureSpaceTools from '@/components/home/FutureSpaceTools.vue'
import futureBites from '@/components/home/public_comunications/FutureBites.vue'
import moreAboutUs from '@/components/home/public_comunications/MoreAboutUs.vue'
import miEspacio from "@/components/home/internal_comunications/MiEspacio";
import formacionOnline from "@/components/home/internal_comunications/FormacionOnline.vue";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name: 'homeView',

  components: {
    tweets,
    futureComunica,
    futureSpaceTools,
    futureBites,
    moreAboutUs,
    miEspacio,
    formacionOnline
  },
}
</script>
<style scoped>
.row_color {
  background-color: #F1F5F8;
}
.development {
  position: absolute;
  width: 149px;
  height: 149px;
  top: 0;
  left: 0;
  border: 0;
  z-index: 1000;
  background-position: center center;
  background-repeat: no-repeat;
  pointer-events: none;
}
</style>

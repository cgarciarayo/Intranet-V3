<template>
  <div class="ma-10">
    <div class="development" >
      <v-img :src="require('@/assets/development_ribbon.png')"></v-img>
    </div>
    <future-space-tools></future-space-tools>
    <v-row class="row_color">
      <v-col class="col-lg-3">
        <information-of-interest></information-of-interest>
      </v-col>
      <v-col class="col-lg-9">
        <future-comunica></future-comunica>
      </v-col>
    </v-row>

    <v-row>
      <v-col class="col-lg-3">
        <tweets></tweets>
      </v-col>
      <v-col class="col-lg-9">
        <future-bites></future-bites>
      </v-col>
    </v-row>

    <v-row class="row_color">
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
import informationOfInterest from '@/components/home/internal_comunications/InformationOfInterest.vue'

export default {
  name: 'homeView',

  components: {
    tweets,
    futureComunica,
    futureSpaceTools,
    futureBites,
    moreAboutUs,
    informationOfInterest,
  }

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

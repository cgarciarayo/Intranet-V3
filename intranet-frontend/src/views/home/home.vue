<template>
  <div class="px-3">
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
</style>

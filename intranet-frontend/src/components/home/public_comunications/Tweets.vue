<template>
  <v-card elevation="1" class="my-4 mr-4 pa-2 rounded-xl" tile color="background3" >
    <v-row no-gutters v-show="isDark">
      <a class="twitter-timeline" data-height="579"  data-link-color="blue-primary" data-theme="dark"
         href="https://twitter.com/FutureSpaceES" data-chrome="transparent noborders noscrollbar">
        Tweets by FutureSpaceES
      </a>
      <script type="application/javascript" async src="https://platform.twitter.com/widgets.js" charset="utf-8"></script>
    </v-row>
    <v-row no-gutters v-show="!isDark">
      <a class="twitter-timeline" data-height="579"  data-link-color="blue-primary" data-theme="light"
         href="https://twitter.com/FutureSpaceES" data-chrome="transparent noborders noscrollbar">
        Tweets by FutureSpaceES
      </a>
      <script type="application/javascript" async src="https://platform.twitter.com/widgets.js" charset="utf-8"></script>
    </v-row>
  </v-card>
</template>
<script>
export default {
  name: 'tweets',
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  },
  created() {
    //this.isDark()
  }
}
</script>

<style scoped>
</style>

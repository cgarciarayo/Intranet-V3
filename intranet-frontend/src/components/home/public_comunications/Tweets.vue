<template>
  <v-card elevation="1" class="my-4 mr-4 pa-2 rounded-xl" tile style="overflow:hidden" max-height='1180' color="background3" >
    <div v-show="isDark">
      <a 
        class="twitter-timeline" 
        data-link-color="blue-primary" 
        data-theme="dark"
        href="https://twitter.com/FutureSpaceES?ref_src=twsrc%5Etfw" 
        height="1180" 
        data-chrome="transparent noborders noscrollbar" 
        tweet-limit="1"
      >
        Tweets by FutureSpaceES
      </a>
      <script type="application/javascript" async src="https://platform.twitter.com/widgets.js" charset="utf-8"></script>
    </div> 
    <div v-show="!isDark">
      <a 
        class="twitter-timeline" 
        data-link-color="blue-primary" 
        data-theme="light"
        href="https://twitter.com/FutureSpaceES?ref_src=twsrc%5Egoogle%7Ctwcamp%5Eserp%7Ctwgr%5Eauthor" 
        height="1180" 
        data-chrome="transparent noborders noscrollbar" 
        tweet-limit="1"
      >
        Tweets by FutureSpaceES
      </a>
      <script type="application/javascript" async src="https://platform.twitter.com/widgets.js" charset="utf-8"></script> 
    </div> 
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
}
</script>

<style scoped>
</style>

<template>
  <v-card elevation="1" class="my-6 mr-4 rounded-xl" tile color="background2">
    <v-row no-gutters v-if="!isDark">
      <a class="twitter-timeline" data-height="579.412px" data-theme="light" data-link-color="blue-primary"
         href="https://twitter.com/FutureSpaceES" data-chrome="transparent"></a>
      <script type="application/javascript" async src="https://platform.twitter.com/widgets.js" charset="utf-8"></script>
    </v-row>
    <v-row no-gutters v-else>
      <a class="twitter-timeline" data-height="579.412px" data-theme="dark" data-link-color="blue-primary"
         href="https://twitter.com/FutureSpaceES" data-chrome="transparent"></a>
      <script type="application/javascript" async src="https://platform.twitter.com/widgets.js" charset="utf-8"></script>
    </v-row>
  </v-card>
</template>

<script>
export default {
  name: 'tweets',
  data(){
    return{
      isDark:false,
    }
  },
  watch:{
    selectTheme(){
     if(this.$vuetify.theme.dark){
       this.isDark=true
     }
     else{
       this.isDark=false
     }
    }
  }
}
</script>

<style scoped>
</style>

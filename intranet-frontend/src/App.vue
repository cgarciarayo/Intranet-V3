<template>
  <v-app>
    <!-- <component :is="layout"> -->
    <transition name="fade" mode="out-in">
      <router-view/>
    </transition>
    <!-- </component> -->
  </v-app>
</template>

<script>
// import HelloWorld from './components/HelloWorld'

export default {
  name: 'App',

  // data: () => {

  // },

  mounted() {
    const theme = localStorage.getItem("theme");
    if (theme) {
      if (theme === "true") {
        this.$vuetify.theme.dark = true;
      } else {
        this.$vuetify.theme.dark = false;
      }
    } else if (
        window.matchMedia &&
        window.matchMedia("(prefers-color-scheme: dark)").matches
    ) {
      this.$vuetify.theme.dark = true;
      localStorage.setItem(
          "theme",
          this.$vuetify.theme.dark.toString()
      );
    }
  }
}
</script>


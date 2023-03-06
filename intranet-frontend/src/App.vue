<template>
  <v-app>
    <!-- <component :is="layout"> -->
    <transition name="fade" mode="out-in">
      <router-view :key="$route.fullPath"></router-view>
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

}
</script>


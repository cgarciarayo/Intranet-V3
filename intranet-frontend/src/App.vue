<template>
  <v-app>
    <transition name="fade" mode="out-in">
      <router-view :key="$route.fullPath"></router-view>
    </transition>
  </v-app>
</template>

<script>
export default {
  name: 'App'
}
</script>


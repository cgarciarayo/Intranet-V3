<template>
  <v-app>
    <BarraHerramientas v-if="showToolbar" :user="user" />
    <transition name="fade" mode="out-in">
      <router-view :key="$route.fullPath"></router-view>
    </transition>
  </v-app>
</template>

<script>
import BarraHerramientas from "@/components/BarraHerramientas";

export default {
  name: 'App',
  components: {
    BarraHerramientas
  },
  data() {
    return {
      user: {}
    };
  },
  computed: {
    showToolbar() {
      return this.$route.name !== 'Login';
    }
  },
  created() {
    this.loadUserData();
  },
  watch: {
    '$route'(to, from) {
      this.loadUserData();
    }
  },
  methods: {
    loadUserData() {
      const userData = JSON.parse(localStorage.getItem('user') || '{}');
      if (userData && userData.nombre) {
        this.user = userData;
      } else {
        this.user = {};
      }
    }
  }
};
</script>
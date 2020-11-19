<template>
  <v-footer padless>
    <v-col
      class="text-center"
      cols="12"
    >
      {{ new Date().getFullYear() }} — <strong>{{ $t('tIntranet') }}</strong>
      {{this.version}}
      <v-btn
        v-scroll="onScroll" small
        v-show="fab"
        fab
        dark
        fixed
        bottom
        right
        color="primary"
        @click="toTop">
        <v-icon>keyboard_arrow_up</v-icon>
      </v-btn>
    </v-col>
  </v-footer>
</template>

<script>
import { menuService } from '@/services/menu.service'

export default {
  name: 'footer',
  data () {
    return {
      version: String,
      fab: false
    }
  },
  created () {
    menuService.versionIntranet()
      .then((response) => {
        this.version = response.data
      })
      .catch(() => {
      })
  },
  methods: {
    onScroll (e) {
      if (typeof window === 'undefined') return
      const top = window.pageYOffset || e.target.scrollTop || 0
      this.fab = top > 20
    },
    toTop () {
      this.$vuetify.goTo(0)
    }
  }
}
</script>

<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{ this.pageTitle }}</h1>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4">

      </v-card>
    </div>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores} from '@/mixins/gestionAvisos.js'


export default {
  data() {

  },
  methods: {},
  computed: {
    pageTitle() {
      return this.$route.meta.title
    }
  },
  mounted() {
    this.getUserLogged()
  }

}

</script>


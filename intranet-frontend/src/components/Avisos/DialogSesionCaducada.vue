<template>
  <div>
    <v-dialog v-model="dialogActive" :persistent="isPersistent" width="75%">
      <v-card color="background3" class="pa-10">
        <v-row>
          <h2>{{this.$t('tSessionExpired')}}</h2>
        </v-row>
        <v-row>
          <div class="mt-2">
          <span>{{this.$t('lUserSessionExpired')}}</span>
            <a href="https://reporte.futurespace.es/login_page.php"><span class="ml-2">reporte</span></a>
          </div>
        </v-row>
        <v-row >
          <v-btn class="mt-5" color="primary" @click="goToHome">
            {{this.$t('tOkAlert')}}
          </v-btn>
        </v-row>

      </v-card>
    </v-dialog>
  </div>
</template>


<script>

export default {
  name: 'DialogSesionCaducada',
  props:{
    dialogActive:{Type: Boolean, default: false},
  },
  data(){
    return{
      isPersistent: true,
    }
  },
  methods:{
    goToHome(){
      this.isPersistent = false
      this.$router.push('/').then()
      this.isPersistent = true
    }
  }
}

</script>
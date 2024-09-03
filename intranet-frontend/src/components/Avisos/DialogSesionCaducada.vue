<template>
  <div>
    <v-dialog v-model="dialogActive" :persistent="isPersistent" width="75%" content-class="dialog_sesion_caducada">
      <v-card color="background3" class="pa-10" >
        <div class="mx-5 mx-3">
        <v-row>
          <h2>{{this.$t('tSessionExpired')}}</h2>
        </v-row>
        <v-row>
          <div class="mt-4">
          <span>{{this.$t('lUserSessionExpired')}}</span>
            <a href="https://reporte.futurespace.es/login_page.php"><span class="ml-2">reporte</span></a>
          </div>
        </v-row>
        <v-row >
          <v-btn class="mt-5" color="primary" @click="goToHome">
            {{this.$t('lBackToLoad')}}
          </v-btn>
        </v-row>
        </div>
      </v-card>
    </v-dialog>
  </div>
</template>


<script>
import { EventBus } from '../../eventBus';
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
    goToHome() {
      this.$router.push('/').then(() => {
        EventBus.$emit('sessionExpiredDialogClosed');
      });
    }
  }
}

</script>

<style>
.dialog_sesion_caducada{
  border-radius: 20px !important;
}
</style>

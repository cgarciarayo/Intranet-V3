<template>
  <div>
    <v-dialog v-model="active" persistent width="30%">
      <v-card color="background3" class="pa-10">
        <v-row>
          <h2>{{ this.$t('lDenieddAccess') }}</h2>
        </v-row>
        <v-row>
          <div class="mt-2">
            <span>{{ this.$t('lDenieddAccessDoesNotHavePermissions') }}</span>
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
  name: 'AccesoDenegado',
  data(){
    return{
      isPersistent: true,
      active: true,
    }
  },
  methods:{
    goToHome(){
      this.$router.push('/intranet/inicio').then()
    }
  }
}

</script>
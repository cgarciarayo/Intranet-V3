<template>
    <div>
         <!--Spinner-->
    <load-spinner
      :dialogLoadSpinner="dialogLoadSpinner"
      :message="message"
    ></load-spinner>
    <!--Dialogo de avisos-->
    <dialog-avisos
      ref="modalDialog"
      :string="stringAviso"
      :title="titleAviso"
      :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon"
    ></dialog-avisos>
         <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
        <v-row class="mt-5 mb-5 ml-0">
        <div>
          <h2>{{ this.pageTitle }}</h2>
        </div>
      </v-row>
      
         </v-card>

    </div>
</template>
<script>
export default {
    name:'consultaPermisos',
    data(){
        return{
            dialogLoadSpinner: false,
            message: null,
            //Avisos
            stringAviso: "",
            titleAviso: "",
            icon: "",
            buttonYesOrNo: false,
        }
    },
     computed: {
    
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
 
  },
}
</script>
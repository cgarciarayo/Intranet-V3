<template>
<div class="vista-mantenimiento">
<!--Cabecera-->
 <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="mt-5 mb-5 ml-0">
        <div><h2>{{ this.pageTitle }}</h2></div>
      </v-row>
      <v-row>
        <v-text-field outlined class="text-field-class ml-3" append-icon="mdi-form-select" :label="$t('lFilerPermisos')" />
      </v-row>
       <v-row class="justificacion-botonera pr-3">
      <v-btn @click="addItem" color="primary"  class="ml-3 mb-4">{{ $t('bAdd') }}</v-btn>
       </v-row>
 </v-card>
 <!--Tabla-->
<v-card elevation="0" class="rounded-xl mt-5 mr-3 ml-3 px-3" tile color="background3">
  <v-data-table
  class="elevation-0 table mt-3 mb-3"
   :class="{headerTablaDark: isDark, headerTablaLight: !isDark,scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark}"
   hide-default-footer
  >

  </v-data-table>

</v-card>

<!--Dialogo para dar de alta permiso-->
<v-dialog  @click:outside="cerrarDialogo" v-model="dialogo" persistent>

<v-form ref="form">
  <v-card tile color="background3" class="pa-8">
    <v-row class="pb-4">
      <h3 class="ml-3">{{this.$t('tNewPermission')}}</h3>
    </v-row>
    <v-row>
      <v-col cols="12" sm="6">
        <v-autocomplete
        class="text-field-class"
        utlined
        append-icon="mdi-text"
        :label="$t('lPermissionName')"
        >
          

        </v-autocomplete>

      </v-col>
    </v-row>

  </v-card>

</v-form>
</v-dialog>

</div>
    
</template>
<script>

export default {

    name:'gestionPermisos',
    data(){
            return{
                dialogo:false,
            }
    },
    methods:{
        addItem(){
          this.dialogo=true;

        },
        cerrarDialogo(){
          this.dialogo=false;
        }
    },
    computed:{
        pageTitle(){

            return this.$route.meta.title
        },
        isDark() {
      return this.$vuetify.theme.dark;
    },


    },
}
</script>
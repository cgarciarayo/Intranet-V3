<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <v-dialog
      v-model="dialogUnidadesEjecucionSelector"
      persistent
      max-width="70%"
      hide-overlay
      transition="dialog-bottom-transition"
      @click:outside="cancel">
      <v-card color="background3" class="pa-10">
        <v-row class="pb-4" v-if="pageTitleFinal"><h2 class="ml-3">{{this.pageTitleFinal}}</h2></v-row>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-row>
          <v-col cols="12">
            <v-text-field
                outlined
                class="text-field-class"
                v-model="search"
                append-icon="mdi-magnify"
                :label="$t('lFilterEUCode')"
                single-line
                hide-details
            ></v-text-field>
          </v-col>
        </v-row>
        <!-- Componente tabla del selector -->
        <componente-tabla-selecable
                ref="ComponenteTablaSelecable"
                :headers="headers"
                :elements="unidadesEjecucion"
                :search="search"
                :item-key="itemKey"
                :selection="singleSelection"
                :options="optionsTable"
                :selected-elements="unidadesSelected"
                :loading-data="loadingData"
                @saveObjects="saveUE">
        </componente-tabla-selecable>
        <v-row class="mt-4 justificacion-botonera">
            <v-btn
                class="ml-3 mr-4"
                color="primary"
                @click="save"
            >
              {{ $t('bSave') }}
            </v-btn>
            <v-btn
                class="mr-2"
                :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" 
                @click="cancel"
            >
              {{ $t('bCancel') }}
            </v-btn>
        </v-row>
      </v-card>
  </v-dialog>
  </div>
</template>
<script>

import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service";
import componenteTablaSelecable from "../ComponenteTablaSelecable.vue";
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name:'UnidadesEjecucionSelector',
  components:{
    componenteTablaSelecable,
    dialogAvisos
  },
  props: {
    dialogUnidadesEjecucionSelector: {
      type: Boolean,
      default: false
    },
    unidadesSelected: null,

    pageTitle:{
      type: String,
      default: null
    },
    unidadesEjecucionList:{
      type: Array,
      default: null
    },
    // Multi-selection enable
    singleSelection: {
      type: Boolean,
      default: false
    },

  },
  data () {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      unidadesEjecucion: [],
      search: '',
      itemKey: 'idUnidadEjecucion',
      loadingData: false,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      selectedUnidad: [],
      defaultUnidad: [],
      afterSelectionUnidad: [],
      headers: [
        { text: this.$t('lCode'), value: 'idUnidadEjecucion', align: 'left', sortable: true, filterable: true , class:'headerTableColor'},
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, class:'headerTableColor'},
      ],
      optionsTable: {
        sortBy: ['idUnidadEjecucion'],
        sortDesc: [false],
      },
      vistaSelector:'',
    }
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    retrieveUnidades () {
      this.loadingData = true
      unidadesEjecucionService.getEU(false)
          .then((response) => {
            this.unidadesEjecucion = response.data
            this.loadingData = false
          })
          .catch((error) => {
            this.gestionAvisos( 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    cancel(){
      this.search = ''
      this.$emit('cancel')
      this.selectedUnidad = this.afterSelectionUnidad
    },
    /**Almacena los elementos traídos desde el hijo */
    saveUE(unidad){
      this.selectedUnidad = unidad
    },
    save(){
      this.search = ''
      if(this.singleSelection) {
        this.$emit('save', this.selectedUnidad[0])
        this.afterSelectionUnidad[0] = this.selectedUnidad[0]
      }
      else {
        let realSelectedUnidad = this.selectedUnidad
        realSelectedUnidad = realSelectedUnidad.filter((unidad) => {
          return typeof unidad['idUnidadEjecucion'] !== 'undefined'
        })
        this.$emit('save', realSelectedUnidad)
        this.afterSelectionUnidad = this.selectedUnidad
      }
      this.selectedUnidad = this.defaultUnidad
    }
  },
  computed: {
    pageTitleFinal () {
      if (this.pageTitle == null){
        return this.$t('tSelectExecutionUnit')
      }else {
        return this.pageTitle
      }
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  watch: {
    //Actualización de variables al cerrar el dialog
    dialogUnidadesEjecucionSelector(newValue){
      if(!newValue){
        this.$refs.ComponenteTablaSelecable.selectedObject = []
        this.$refs.ComponenteTablaSelecable.page = 1
        this.$refs.ComponenteTablaSelecable.itemsPerPage = 5

      }
    },
    unidadesSelected: function(){
      if(this.singleSelection) {
        this.afterSelectionUnidad[0] = this.selectedUnidad[0] = this.unidadesSelected
      }
      else {
        this.afterSelectionUnidad = this.selectedUnidad = this.unidadesSelected
      }
    },
    unidadesEjecucionList: function (){
      this.unidadesEjecucion = this.unidadesEjecucionList
    },
    '$route.params.originView': {
      handler: function (search) {
        if (this.vistaSelector !== search) {
          this.vistaSelector = search
          this.search = ''
        }
      },
      deep: true,
      immediate: true
    }
  },
  mounted () {
    if (this.unidadesEjecucionList==null){
      this.retrieveUnidades()
    }else {
      this.unidadesEjecucion = this.unidadesEjecucionList
    }
  }
}
</script>

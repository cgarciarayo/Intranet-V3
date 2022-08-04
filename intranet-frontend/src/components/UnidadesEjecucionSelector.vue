<template>
  <v-dialog
      v-model="dialogUnidadesEjecucionSelector"
      persistent
      max-width="45%"
      overlay-opacity="0"
      transition="dialog-bottom-transition">
      <v-card >
        <v-card-title class="pt-5 pl-5" v-if=this.pageTitleFinal><h2>{{this.pageTitleFinal}}</h2></v-card-title>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-text>
          <v-row>
            <v-col cols="12" sm="6">
              <v-text-field
                  outlined
                  class="text-field-class mr-6"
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
                  :headers="headers"
                  :elements="unidadesEjecucion"
                  :search="search"
                  :item-key="itemKey"
                  :selection="singleSelection"
                  :options="optionsTable"
                  :selected-elements="unidadesSelected"
                  @saveObjects="saveUE">
          </componente-tabla-selecable>
        </v-card-text>
        <v-card-actions class="pb-5 px-6">
          <v-row>
            <v-col cols="auto">
              <v-btn
                  color="primary"
                  @click="save"
              >
                {{ $t('bSave') }}
              </v-btn>
            </v-col>
            <v-col cols="auto">
              <v-btn
                  :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" 
                  @click="cancel"
              >
                {{ $t('bCancel') }}
              </v-btn>
            </v-col>
          </v-row>
        </v-card-actions>
      </v-card>
  </v-dialog>
</template>
<script>

import {gestionarErrores} from "@/mixins/gestionAvisos";
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service";
import componenteTablaSelecable from "./componenteTablaSelecable.vue";

export default {
  name:'UnidadesEjecucionSelector',
  components:{
    componenteTablaSelecable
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
      unidadesEjecucion: [],
      search: '',
      itemKey: 'idUnidadEjecucion',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      selectedUnidad: [],
      defaultUnidad: [],
      afterSelectionUnidad: [],
      headers: [
        { text: this.$t('lCode'), value: 'idUnidadEjecucion', align: 'left', sortable: true, filterable: true },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true},
      ],
      optionsTable: {
        sortBy: ['idUnidadEjecucion'],
        sortDesc: [false],
      },
    }
  },
  methods: {
    retrieveUnidades () {
      unidadesEjecucionService.getEU(false)
          .then((response) => {
            this.unidadesEjecucion = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    cancel(){
      this.$emit('cancel')
      this.selectedUnidad = this.afterSelectionUnidad
    },
    /**Almacena los elementos traídos desde el hijo */
    saveUE(unidad){
      this.selectedUnidad = unidad
    },
    save(){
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

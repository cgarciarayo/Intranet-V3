<template>
  <v-dialog
      v-model="dialogUnidadesEjecucionSelector"
      persistent
      max-width="1000px"
      overlay-opacity="0"
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <div class="mt-5 pl-5" v-if=this.pageTitleFinal>
          <h2>{{this.pageTitleFinal}}</h2>
        </div>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              outlined
              class="text-field-class mr-6"
              v-model="search"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>
        <!-- Tabla -->
        <v-container>
          <v-layout style="max-height: 55vh"> <!--vh is equivalent to %-->
            <v-flex style="overflow: auto">
          <v-data-table
              v-model="selectedUnidad"
              :headers="headers"
              :items="unidadesEjecucion"
              :single-select="singleSelection"
              show-select
              class="elevation-1"
              :search="search"
              :footer-props="footerProps"
              item-key="idUnidadEjecucion"
              return-object
              :options="optionsTable"
              style="margin: 5px"
          >
            <!-- footer de la tabla-->
            <template v-slot:[`footer.page-text`]="props">
              {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
            </template>
          </v-data-table>
            </v-flex>
          </v-layout>
        </v-container>
        <v-card-actions>
          <v-spacer></v-spacer>
          <v-btn
              color="secondary"
              @click="cancel"
          >
            {{ $t('bCancel') }}
          </v-btn>
          <v-btn
              color="primary"
              @click="save"
          >
            {{ $t('bSave') }}
          </v-btn>
          <v-spacer></v-spacer>
        </v-card-actions>
      </v-card>
    </div>
  </v-dialog>
</template>
<script>

import {gestionarErrores} from "@/mixins/gestionAvisos";
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service";

export default {
  name:'UnidadesEjecucionSelector',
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
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      selectedUnidad: [],
      defaultUnidad: [],
      afterSelectionUnidad: [],
      headers: [
        { text: this.$t('lCode'), value: 'idUnidadEjecucion', align: 'start', sortable: true, filterable: true, width: '10%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: 'auto' },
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

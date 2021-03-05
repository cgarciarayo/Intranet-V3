<template>
  <v-dialog
      v-model="dialogProyectoSelector"
      persistent
      max-width="1000px"
      hide-overlay
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <div class="mt-5 pl-5" v-if=this.pageTitle>
          <h1>{{this.pageTitle}}</h1>
        </div>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>
        <!-- Tabla -->
        <v-data-table
            v-model="selectedProyecto"
            :headers="headers"
            :items="elements"
            :loading="this.elements.length === 0"
            :single-select="singleSelection"
            show-select
            class="elevation-1"
            :search="search"
            :options.sync="options"
            :server-items-length="options.totalItems"
            :footer-props="footerProps"
            item-key="idProyecto"
            return-object
        >
          <!-- footer de la tabla-->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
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
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
const originView = 'selectorproyectos'

export default {
  name:'proyectoSelector',
  props: {
    dialogProyectoSelector: {
      type: Boolean,
      default: false
    },
    proyectoSelected: null,

    // Multi-selection enable
    singleSelection: {
      type: Boolean,
      default: false
    },
  },
  data () {
    return {
      options: {
        page:1,
        itemsPerPage:10,
        totalItems:0,
        sortBy:['proyecto.idProyecto'],
        sortDesc:[false],
        sorting: 'proyecto.idProyecto' + ',' + 'asc'
      },
      elements: [],
      proyectos: [],
      selectedProyecto: [{}],
      defaultProyecto: [{}],
      afterSelectionProyecto: [{}],
      filterActive: true,
      search: '',
      selectedFilterOption: 4,
      unidadesEjecucionElegidas: [],
      idsCliente: [],

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lCode'), value: 'proyecto.idProyecto', align: 'start', sortable: true, filterable: true, width: '15%'  },
        { text: this.$t('lName'), value: 'proyecto.nombre', align: 'start', sortable: true, filterable: true, width: '12%' },
        { text: this.$t('lCodeFather'), value: 'proyecto.proyectoPadre.idProyecto', align: 'start', sortable: true, filterable: true, width: '18%' },
        { text: this.$t('lStartDate'), value: 'proyecto.fechaInicio', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lEndDate'), value: 'proyecto.fechaFin', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lState'), value: 'proyecto.estadoProyecto.nombre', align: 'start', sortable: true, filterable: true, width: '20%' },
      ],
    }
  },
  methods: {
    retrieveProyectos () {
      this.elements = []
      this.sorting()
      gestionProyectosService.retrieveProjects(this.filterActive,this.search,this.options,this.selectedFilterOption,this.unidadesEjecucionElegidas,this.idsCliente)
          .then((response) => {
            this.elements = response.data
            // Paginacion
            this.options.totalItems=parseInt(response.headers["x-total-count"])
            console.log("datos")
            console.log(this.elements)
            console.log(this.options.totalItems)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },

    cancel(){
      this.$emit('cancel')
      this.selectedProyecto = this.afterSelectionProyecto
    },
    save(){
      this.$emit('save', this.selectedProyecto)
      this.afterSelectionProyecto = this.selectedProyecto
      this.selectedProyecto = this.defaultProyecto
    },

    validate () {
      return this.$refs.form.validate()
    },
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    sorting() {
      if (this.options.sortBy.length === 1 && this.options.sortDesc.length === 1) {
        this.options.sorting = this.options.sortBy[0] + ',' + (this.options.sortDesc[0] ? 'desc' : 'asc')
      }
      else {
        this.options.sorting = 'proyecto.id' + ',' + 'asc'
      }
    },
  },


  computed: {
    pageTitle () {
      return this.$t('tSelectProject')
    },
  },
  watch: {
    // proyectoSelected: function(){
    //   if(this.singleSelection) {
    //     this.afterSelectionProyecto[0] = this.selectedProyecto[0] = this.proyectoSelected
    //   }
    //   else {
    //     this.afterSelectionProyecto = this.selectedProyecto = this.proyectoSelected
    //   }
    // },
    options: {
      handler () {
        this.getProjects()
      },
      deep: true,
    },
    search:{
      handler () {
        this.getProjects()
      }
    },
    selectedFilterOption:{
      handler () {
        this.getProjects()
      }
    }
  },
  mounted () {
    this.retrieveProyectos()
  }
}
</script>

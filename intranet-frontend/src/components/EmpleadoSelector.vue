<template>
  <v-dialog
      v-model="dialogEmpleadoSelector"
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
            v-model="selectedEmpleado"
            :headers="headers"
            :items="empleados"
            :single-select="singleSelection"
            show-select
            class="elevation-1"
            :search="search"
            :footer-props="footerProps"
            item-key="idCiaEmpleado"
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
import {empleadosService} from '@/services/mantenimiento/empleados.service.js'
const originView = 'selectorEmpleados'

export default {
  name:'empleadoSelector',
  props: {
    dialogEmpleadoSelector: {
      type: Boolean,
      default: false
    },
    empleadoSelected: null,
    idRol: null,

    // Multi-selection enable
    singleSelection: {
      type: Boolean,
      default: false
    },
    selectRC: {
      type: Boolean,
      default: false
    },
    selectRT: {
      type: Boolean,
      default: false
    },

  },
  data () {
    return {
      empleados: [],
      empleadosRC: [],
      empleadosRT: [],
      search: '',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      selectedEmpleado: [{}],
      defaultEmpleado: [{}],
      afterSelectionEmpleado: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lSurname'), value: 'primerApellido', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lEmail'), value: 'email', align: 'start', sortable: true, filterable: true, width: 'auto' }
      ],
    }
  },
  methods: {
    retrieveEmpleados () {
      empleadosService.getAllEmployees(true, originView)
          .then((response) => {
            this.empleados = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    retrieveRC () {
      empleadosService.getEmployeesByIdPuesto(this.idRol)
          .then((response) => {
            this.empleadosRC = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    retrieveRT () {
      empleadosService.getEmployeesByIdPuesto(this.idRol)
          .then((response) => {
            this.empleadosRT = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    cancel(){
      this.$emit('cancel')
      this.selectedEmpleado = this.afterSelectionEmpleado
    },
    save(){
      if(this.singleSelection) {
        this.$emit('save', this.selectedEmpleado[0])
        this.afterSelectionEmpleado[0] = this.selectedEmpleado[0]
      }
      else {
        let realSelectedEmpleado = this.selectedEmpleado
        realSelectedEmpleado = realSelectedEmpleado.filter((empleado) => {
          return typeof empleado['idCiaEmpleado'] !== 'undefined'
        })
        console.log(realSelectedEmpleado)
        this.$emit('save', realSelectedEmpleado)
        this.afterSelectionEmpleado = this.selectedEmpleado
      }
      this.selectedEmpleado = this.defaultEmpleado
    }
  },
  computed: {
    pageTitle () {
      return this.$t('tSelectEmployee')
    },
  },
  watch: {
    empleadoSelected: function(){
      if(this.singleSelection) {
        this.afterSelectionEmpleado[0] = this.selectedEmpleado[0] = this.empleadoSelected
      }
      else {
        this.afterSelectionEmpleado = this.selectedEmpleado = this.empleadoSelected
      }
    }
  },
  mounted () {
    this.retrieveEmpleados()
    this.retrieveRC()
    this.retrieveRT()
  }
}
</script>

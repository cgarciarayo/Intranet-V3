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
            :single-select="true"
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
              @click="close"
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

export default {
  name:'empleadoSelector',
  props: {
    dialogEmpleadoSelector: {
      type: Boolean,
      default: false
    }
  },
  data () {
    return {
      empleados: [],
      search: '',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      selectedEmpleado: {
        idEmpleado: null,
        idCiaEmpleado: null,
        email: ''
      },
      defaultEmpleado: {
        idEmpleado: null,
        idCiaEmpleado: null,
        email: ''
      },
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lLastName1'), value: 'primerApellido', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lLastName2'), value: 'segundoApellido', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lEmail'), value: 'email', align: 'start', sortable: true, filterable: true, width: 'auto' }
      ],
    }
  },
  methods: {
    retrieveEmpleados () {
      empleadosService.getEmpleadosPM()
          .then((response) => {
            this.empleados = response.data
            console.log(this.empleados)
          })
          .catch((error) => {
            console.log(error)
          })
    },
    close(){
      this.$emit('closeDialog')
      this.selectedEmpleado = this.defaultEmpleado
      this.$refs.form.reset()
    },
    save(){
      this.$emit('closeDialog', this.selectedEmpleado)
      this.selectedEmpleado = this.defaultEmpleado
      this.$refs.form.reset()
    }
  },
  computed: {
    pageTitle () {
      return this.$t('tSelectEmployee')
    }
  },
  mounted () {
    this.retrieveEmpleados()
  }
}
</script>

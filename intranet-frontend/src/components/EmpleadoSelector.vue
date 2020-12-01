<template>
  <v-dialog
      v-model="dialogEmpleadoSelector"
      persistent
      max-width="1500px"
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
        >
          <!-- footer de la tabla-->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
        <v-card-actions>
          <v-spacer></v-spacer>
          <v-btn color="secondary" @click.native="cancelSelection">{{ $t('bCancel') }}</v-btn>
          <v-btn color="primary" @click.native="confirmSelection">{{ $t('bSave') }}</v-btn>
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
        id:'',
        descripcion:'',
      },
      headers: [
        { text: this.$t('lIdEmpleadoTam'), value: 'id', align: 'center', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '35%' },
        { text: this.$t('lSurname1'), value: 'apellido1', align: 'center', sortable: true, filterable: true, width: '25%' },
        { text: this.$t('lSurname2'), value: 'apellido2', align: 'center', sortable: true, filterable: true, width: '25%' }
      ],
    }
  },
  methods: {
    retrieveEmpleados () {
      empleadosService.getEmpleadosPM()
          .then((response) => {
            this.empleados = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    cancelSelection () {
      this.$emit('closeEmpleadoSelector')
    },
    confirmSelection () {
      this.$emit('closeEmpleadoSelector', this.selectedEmpleado)
    },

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

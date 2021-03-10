<template>
  <v-dialog
      v-model="dialogListaClientes"
      persistent
      max-width="1000px"
      hide-overlay
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <div class="pt-5 pl-5" v-if=this.pageTitle>
          <h1>{{this.pageTitle}}</h1>
        </div>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilterClients')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>
        <!-- Tabla -->
        <v-container>
          <v-data-table
              v-model="selectedClient"
              :headers="headers"
              :items="clientes"
              :single-select="true"
              show-select
              class="elevation-1"
              :search="search"
              :footer-props="footerProps"
              item-key="idCliente"
              return-object
          >
            <!-- footer de la tabla-->
            <template v-slot:[`footer.page-text`]="props">
              {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
            </template>
          </v-data-table>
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
import {clientesService} from '@/services/mantenimiento/clientes.service'

export default {
  name:'clientsSelector',
  props: {
    dialogListaClientes: {
      type: Boolean,
      default: false
    },
    clientSelected: null,

  },
  data () {
    return {
      clientes: [],
      search: '',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      beforeSelectedCliente: [{}],
      selectedClient: [{}],
      defalutClient: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCliente', align: 'center', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '35%' },
        { text: this.$t('lCif'), value: 'cif', align: 'center', sortable: true, filterable: true, width: '25%' },
        { text: this.$t('lCountry'), value: 'pais.nombre', align: 'center', sortable: true, filterable: true, width: '25%' }
      ],
    }
  },
  methods: {
    getClientes () {
      clientesService.getAllClientes()
          .then((response) => {
            this.clientes = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    cancel(){
      this.$emit('cancel')
      this.selectedClient = this.beforeSelectedCliente
    },
    save(){
      this.$emit('save', this.selectedClient[0])
      this.beforeSelectedCliente = this.selectedClient
    }
  },
  computed: {
    pageTitle () {
      return this.$t('tSelectClient')
    }
  },
  watch: {
    clientSelected: function(){
      this.beforeSelectedCliente = this.selectedClient = this.clientSelected
    }
  },
  mounted () {
    this.selectedClient = this.clientSelected
    this.getClientes()
  }
}
</script>

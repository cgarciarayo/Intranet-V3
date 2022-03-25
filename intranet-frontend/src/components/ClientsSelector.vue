<template>
  <v-dialog
      v-model="dialogListaClientes"
      persistent
      max-width="1000px"
      overlay-opacity="0"
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <div class="mt-5 pl-5" v-if=this.pageTitle>
          <h1>{{this.pageTitle}}</h1>
        </div>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              outlined
              class="text-field-class mr-6"
              v-model="userTextFilter"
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
          <v-layout style="max-height: 53vh"> <!--vh is equivalent to %-->
            <v-flex style="overflow: auto">
              <v-data-table
                  v-model="selectedClient"
                  :headers="headers"
                  :items="clientes"
                  :search="userTextFilter"
                  sort-by="idCliente"
                  item-key ="idCliente"
                  :footer-props="footerProps"
                  :options.sync="pageOptions"
                  :server-items-length="pageOptions.totalItems"
                  :loading="loading"
                  :single-select="singleSelect"
                  :loading-text="$t('lLoading')"
                  :no-reults="this.clientes.length===0"
                  :no-data-text="this.$t('tNoDataAvailable')"
                  show-select
                  class="elevation-1"
                  return-object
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
import {clientesService} from '@/services/mantenimiento/clientes.service'

export default {
  name:'clienteSelector',
  props: {
    dialogListaClientes: {
      type: Boolean,
      default: false
    },
    clientSelected: null,
    singleSelect:{
      type: Boolean,
      default: false,
    }

  },
  data () {
    return {
      clientes: [],
      userTextFilter: '',
      pageOptions: {
        page:1,
        itemsPerPage:10,
        totalItems:0,
        sortBy:['idCliente'],
        sortDesc:[false],
        sorting: 'idCliente' + ',' + 'asc'

      },
      loading: false,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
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
      this.clientes = []
      this.loading =true
      clientesService.getClientsPageable(this.userTextFilter,this.pageOptions)
          .then((response) => {
            this.clientes = response.data.content
            this.pageOptions.totalItems=response.data.totalElements
            this.footerProps["items-per-page-options"][3].value= this.pageOptions.totalItems
            this.loading=false
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    cancel(){
      this.$emit('cancel')
      this.selectedClient = this.beforeSelectedCliente
    },
    save(){
      if (this.singleSelect){
        this.$emit('save', this.selectedClient[0])
      }else {
        this.$emit('save', this.selectedClient)
      }
      this.beforeSelectedCliente = this.selectedClient
    }
  },
  computed: {
    pageTitle () {
      return this.$t('tSelectClient')
    }
  },
  watch:{

    clientSelected: function(){
      if(this.singleSelection) {
        this.beforeSelectedCliente[0] = this.selectedClient[0] = this.clientSelected
      }
      else {
        this.beforeSelectedCliente = this.selectedClient = this.clientSelected
      }
    },

    userTextFilter: {
      handler(){
        this.getClientes()
      },
    },

    pageOptions: {
      handler() {
        this.getClientes()
      },
      deep: true,
    }
  },

  mounted () {
    this.getClientes()
  }
}
</script>

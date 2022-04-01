<template>
  <v-dialog
      v-model="dialogListaClientes"
      persistent
      max-width="1000px"
      hide-overlay
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <div class="pt-5 pl-5" v-if=this.pageTitleFinal>
          <h1>{{this.pageTitleFinal}}</h1>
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
          <v-layout style="max-height: 55vh"> <!--vh is equivalent to %-->
            <v-flex style="overflow: auto">
          <v-data-table
              v-model="selectedClient"
              :headers="headers"
              :items="clientes"
              :search="userTextFilter"
              sort-by="idCliente"
              item-key ="idCliente"
              :footer-props="footerProps"
              :single-select="singleSelect"
              :loading-text="$t('lLoading')"
              :loading="loading"
              :no-data-text="this.$t('tNoDataAvailable')"
              show-select
              class="elevation-1"
          >
            <template v-slot:[`item.pais`]="{item}">
              <div v-if="typeof item.pais === 'object'">
                {{ item.pais.nombre }}
              </div>
              <div v-else>
                {{ item.pais }}
              </div>
            </template>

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
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name:'ClientesSelectorWithFrontPagination',
  props: {
    dialogListaClientes: {
      type: Boolean,
      default: false
    },
    clientSelected: {
      type: Array,
      default: new Array(0),
    },

    singleSelect: {
      type: Boolean,
      default: false
    },

    clientesList:{
      type: Array,
      default: new Array(0),
    },

    pageTitle:{
      type: String,
      default: null
    },

  },
  data () {
    return {
      clientes: [],
      userTextFilter: '',
      loading:false,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      selectedClient: [],
      beforeSelectedCliente: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCliente', align: 'center', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '35%' },
        { text: this.$t('lCif'), value: 'cif', align: 'center', sortable: true, filterable: true, width: '25%' },
        { text: this.$t('lCountry'), value: 'pais', align: 'center', sortable: true, filterable: true, width: '25%' }
      ],
    }
  },
  methods: {
    getClientes () {
      this.clientes = []
      this.loading =true
      clientesService.getClientesLimited()
          .then((response) => {
            this.clientes = response.data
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
    pageTitleFinal () {
      if (this.pageTitle == null){
        return this.$t('tSelectClient')
      }else {
        return this.pageTitle
      }
    },
  },
  watch: {
    clientSelected: function(){
      this.selectedClient = this.clientSelected
    },
    clientesList: function(){
      this.clientes = this.clientesList
    },
  },

  mounted () {
    this.selectedClient = this.clientSelected
    if (this.clientesList.length===0){
      this.getClientes()
    }else {
      this.clientes = this.clientesList
    }
  }
}
</script>

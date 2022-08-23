<template>
  <v-dialog
      v-model="dialogListaClientes"
      persistent
      max-width="60%"
      overlay-opacity="0"
      transition="dialog-bottom-transition">
      <v-card color="background1" class="pa-5">
        <v-row class="pt-7 ml-5 pb-5" v-if=this.pageTitle>
          <h2>{{this.pageTitle}}</h2>
        </v-row>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-text>
          <v-row>
            <v-col cols="12" sm="6">
              <v-text-field
                  outlined
                  class="text-field-class mr-6"
                  v-model="userTextFilter"
                  append-icon="mdi-magnify"
                  :label="$t('lFilterClients')"
                  single-line
                  hide-details
              ></v-text-field>
            </v-col>
          </v-row>
          <v-layout style="max-height: 53vh"> <!--vh is equivalent to %-->
            <v-flex style="overflow: auto">
              <!-- Componente tabla del selector -->
              <componente-tabla-selecable
                      :headers="headers"
                      :elements="clientes"
                      :search="userTextFilter"
                      :item-key="itemKey"
                      :selection="singleSelect"
                      @saveObjects="saveClientes">
              </componente-tabla-selecable>
            </v-flex>
          </v-layout>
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
import {clientesService} from '@/services/mantenimiento/clientes.service'
import componenteTablaSelecable from './componenteTablaSelecable.vue'

export default {
  name:'clienteSelector',
  components:{
    componenteTablaSelecable
  },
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
      itemKey: 'idCliente',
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
      headers: [
        { text: this.$t('lCode'), value: 'idCliente', align: 'left', sortable: true, filterable: true, width: '15%', class: 'headerTableColor' },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, width: '35%', class: 'headerTableColor' },
        { text: this.$t('lCif'), value: 'cif', align: 'left', sortable: true, filterable: true, width: '25%' , class: 'headerTableColor'},
        { text: this.$t('lCountry'), value: 'pais.nombre', align: 'left', sortable: true, filterable: true, width: '25%', class: 'headerTableColor' }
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
    /**Almacena los elementos traídos desde el hijo */
    saveClientes(clientes){
      this.selectedClient = clientes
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
    },
    isDark(){
      return this.$vuetify.theme.dark;
    }
  },
  watch:{

    clientSelected: function(){
      if(this.singleSelect) {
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

  },
  mounted() {
    this.getClientes()
  }
}
</script>

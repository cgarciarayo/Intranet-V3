<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <v-dialog
      v-model="dialogListaClientes"
      persistent
      max-width="70%"
      hide-overlay
      transition="dialog-bottom-transition"
      @click:outside="cancel">
      <v-card color="background3" class="pa-10" v-if="pageTitleFinal">
        <v-row class="pb-4">
          <h2 class="ml-3">{{this.pageTitleFinal}}</h2>
        </v-row>
        <!-- filtro de búsqueda y el botón de alta -->
        <v-row>
          <v-col cols="12">
            <v-text-field
                outlined
                class="text-field-class"
                v-model="userTextFilter"
                append-icon="mdi-magnify"
                :label="$t('lFilterClients')"
                single-line
                hide-details
            ></v-text-field>
          </v-col>
        </v-row>
        <!-- Componente tabla del selector -->
        <componente-tabla-selecable
                ref="ComponenteTablaSelecable"
                :headers="headers"
                :elements="clientes"
                :search="userTextFilter"
                :item-key="itemKey"
                :selection="singleSelect"
                :loading-data="loadingData"
                @saveObjects="saveClientes">
        </componente-tabla-selecable>
        <v-row class="mt-4 justificacion-botonera">
            <v-btn
                class="ml-3 mr-4"
                color="primary"
                @click="save"
            >
              {{ $t('bSave') }}
            </v-btn>
            <v-btn
                class="mr-2"
                :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" 
                @click="cancel"
            >
              {{ $t('bCancel') }}
            </v-btn>
        </v-row>
      </v-card>
    </v-dialog>
  </div>
</template>
<script>
import {clientesService} from '@/services/mantenimiento/clientes.service'
import componenteTablaSelecable from '../ComponenteTablaSelecable.vue';
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name:'ClientesSelectorWithFrontPagination',
  components:{
    componenteTablaSelecable,
    dialogAvisos
  },
  props: {
    dialogListaClientes: {
      type: Boolean,
      default: false
    },
    clientSelected: {
      type: Array
    },
    clientSelectedObject: {
      type: Object
    },
    singleSelect: {
      type: Boolean,
      default: false
    },

    clientesList:{
      type: Array
    },

    pageTitle:{
      type: String,
      default: null
    },

  },
  data () {
    return {
      vistaSelector:'',
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      clientes: [],
      userTextFilter: '',
      itemKey: 'idCliente',
      loadingData: false,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      selectedClient: [],
      beforeSelectedCliente: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCliente', align: 'left', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, width: '35%' },
        { text: this.$t('lCif'), value: 'cif', align: 'left', sortable: true, filterable: true, width: '25%' },
        { text: this.$t('lCountry'), value: 'pais', align: 'left', sortable: true, filterable: true, width: '25%' }
      ],
    }
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    getClientes () {
      this.clientes = []
      this.loadingData =true
      clientesService.getClientesLimited()
          .then((response) => {
            this.clientes = response.data
            this.loadingData=false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    cancel(){
      this.$emit('cancel')
      this.userTextFilter = '';
      this.getClientes();
      this.selectedClient = this.beforeSelectedCliente
    },
    /**Almacena los elementos traídos desde el hijo */
    saveClientes(clientes){
      this.selectedClient = clientes
    },
    save(){
      this.userTextFilter = '';
      if (this.singleSelect){
        this.userTextFilter = ''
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
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  watch: {
    //Actualización de variables al cerrar el dialog
    dialogListaClientes(newValue){
      if(!newValue){
        this.$refs.ComponenteTablaSelecable.selectedObject = []
        this.$refs.ComponenteTablaSelecable.page = 1
        this.$refs.ComponenteTablaSelecable.itemsPerPage = 5
      }
    },
    clientSelected: function(){
      this.selectedClient = this.clientSelected
    },
    clientSelectedObject: function(){
      this.selectedClient = this.clientSelectedObject
    },
    clientesList: function(){
      this.clientes = this.clientesList
    },
    //En el caso en el que cambie la ruta, se resetean los parámetros
    '$route.params.originView': {
      handler: function(search) {
        if(this.vistaSelector !== search){
          this.vistaSelector = search
          this.userTextFilter = ''
        }
      },
      deep: true,
      immediate: true
    }
  },

  mounted () {
    this.selectedClient = !this.singleSelect ? this.clientSelected : this.clientSelectedObject
    if (this.$route.name  === "consultasProyectosAdminRentabilidad" || this.$route.name  === "proyectos" || this.$route.name  === "consultaRentabilidadMensualIngresos" || this.$route.name === "contactos" || this.$route.name === "proyecto" || this.$route.name === "contactos" || this.$route.name === "proyectoNew"){
      this.getClientes()
    }else {
      this.clientes = this.clientesList
    }
  }
}
</script>

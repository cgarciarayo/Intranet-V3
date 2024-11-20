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
    />
    <v-dialog
      v-model="dialogListaClientes"
      persistent
      max-width="70%"
      hide-overlay
      transition="dialog-bottom-transition"
      @click:outside="cancel">
      <v-card color="background3" class="pa-10" v-if="pageTitleFinal">
        <v-row class="pb-4">
          <h2 class="ml-3">{{ pageTitleFinal }}</h2>
        </v-row>

        <!-- Filtro de búsqueda -->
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
            />
          </v-col>
        </v-row>

        <!-- Tabla seleccionable -->
        <componente-tabla-selecable
          ref="ComponenteTablaSelecable"
          :headers="headers"
          :elements="clientesFiltrados"
          :item-key="itemKey"
          :selection="singleSelect"
          :loading-data="loadingData"
          @saveObjects="saveClientes"
        />

        <!-- Botones de acción -->
        <v-row class="mt-4 justificacion-botonera">
          <v-btn 
                color="primary"
                class="ml-3 mr-4"
                @click="save">
            {{ $t('bSave') }}
          </v-btn>
          <v-btn 
            class="mr-2"
            :class="{btn_selector_light: 
            !isDark, btn_selector_dark: 
            isDark}" 
            @click="cancel">
            {{ $t('bCancel') }}
          </v-btn>
        </v-row>
      </v-card>
    </v-dialog>
  </div>
</template>
<script>
import { clientesService } from "@/services/mantenimiento/clientes.service";
import componenteTablaSelecable from '../ComponenteTablaSelecable.vue';
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: 'ClientesSelectorWithFrontPagination',
  components: {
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
    clientesList: {
      type: Array
    },
    pageTitle: {
      type: String,
      default: null
    }
  },
  data() {
    return {
      vistaSelector:'',
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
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
      beforeSelectedCliente: [],
      headers: [
        { text: this.$t('lCode'), value: 'idCliente', align: 'left', width: '15%' },
        { text: this.$t('lName'), value: 'nombre', align: 'left', width: '35%' },
        { text: this.$t('lCif'), value: 'cif', align: 'left', width: '25%' },
        { text: this.$t('lCountry'), value: 'pais', align: 'left', width: '25%' }
      ]
    };
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      this.flagTextArea = false;
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp();
      }
    },
    getClientes() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.loadingData = true;
      clientesService.getClientesLimited(userLogged)
        .then((response) => {
          this.clientes = response.data;
          this.loadingData = false;
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false);
        });
    },
    filteredClientes() {
      if (!Array.isArray(this.clientes)) {
        return [];
      }
      const searchTerm = this.userTextFilter.normalize('NFD').replace(/[\u0300-\u036f]/g, "").toLowerCase();
      return this.clientes.filter((cliente) => {
        const toSearch = cliente.nombre
          ? cliente.nombre.normalize('NFD').replace(/[\u0300-\u036f]/g, "").toLowerCase()
          : '';
        return searchTerm.split(' ').every(term => toSearch.includes(term));
      });
    },
    cancel() {
      this.$emit('cancel');
      this.userTextFilter = '';
      this.getClientes();
      this.selectedClient = [...this.beforeSelectedCliente];
    },
    /**Almacena los elementos traídos desde el hijo */
    saveClientes(clientes) {
      this.selectedClient = clientes;
    },
    save() {
      this.userTextFilter = '';
      this.$emit('save', this.singleSelect ? this.selectedClient[0] : this.selectedClient);
      this.beforeSelectedCliente = [...this.selectedClient];
    }
  },
  computed: {
    clientesFiltrados() {
      return this.filteredClientes();
    },
    pageTitleFinal() {
      return this.pageTitle || this.$t('tSelectClient');
    },
    isDark() {
      return this.$vuetify.theme.dark;
    }
  },
  watch: {
    //Actualización de variables al cerrar el dialog
    dialogListaClientes(newValue) {
      if (!newValue) {
        this.$refs.ComponenteTablaSelecable.selectedObject = [];
        this.$refs.ComponenteTablaSelecable.page = 1
        this.$refs.ComponenteTablaSelecable.itemsPerPage = 5
      }
    },
    clientSelected() {
      this.selectedClient = this.clientSelected;
    },
    clientSelectedObject() {
      this.selectedClient = this.clientSelectedObject;
    },
    clientesList() {
      this.clientes = this.clientesList;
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
  mounted() {
    this.selectedClient = this.singleSelect ? this.clientSelectedObject : this.clientSelected;
    if (["consultasProyectosAdminRentabilidad", "proyectos", "consultaRentabilidadMensualIngresos", "contactos", "proyecto", "proyectoNew"].includes(this.$route.name)) {
      this.getClientes();
    } else {
      this.clientes = this.clientesList;
    }
  }
};
</script>

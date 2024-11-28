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
        v-model="dialogListaCompanies"
        persistent
        max-width="70%"
        hide-overlay
        transition="dialog-bottom-transition"
        @click:outside="cancel">
      <v-card color="background3" class="pa-10">
        <v-row class="pb-4">
          <h2 class="mñ-3">{{ this.$t('tSelectCompany') }}</h2>
        </v-row>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-row>
          <v-col cols="12">
            <v-text-field
                outlined
                class="text-field-class"
                v-model="userTextFilter"
                @input="updateFilter"
                append-icon="mdi-magnify"
                :label="$t('lFilterClients')"
                single-line
                hide-details
            ></v-text-field>
          </v-col>
        </v-row>

        <componente-tabla-selecable-pagination
            ref="componenteTablaSelecablePag"
            :selection="singleSelect"
            :item-key="itemKey"
            :total-items="optionsTable.totalItems"
            :total-pages="optionsTable.totalPages"
            :elements="companies"
            :headers="headers"
            @updateData="getCompanies"
            @saveObjects="saveCompanies"
        >
        </componente-tabla-selecable-pagination>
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
import {companiaService} from '@/services/mantenimiento/compania.service.js';
import componenteTablaSelecablePagination from "@/components/ComponenteTablaSelecablePagination";
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: 'CompaniesSelectorWithFrontPagination',
  components: {
    dialogAvisos,
    componenteTablaSelecablePagination
  },
  props: {
    dialogListaCompanies: {
      type: Boolean,
      default: false
    },
    companySelected: {
      type: Array,
      default() {
        return new Array(0)
      }
    },

    singleSelect: {
      type: Boolean,
      default: false
    },

    pageTitle: {
      type: String,
      default: null
    },

  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,

      optionsTable: {
        page: 1,
        itemsPerPage: 5,
        totalItems: 0,
        totalPages: 0,
        sortBy: ['idCompania'],
        sortDesc: [true],
        sorting: 'idCompania' + ',' + 'asc'
      },
      companies: [],
      userTextFilter: '',
      loading: false,
      itemKey: 'idCompania',
      selectedCompany: [{}],
      beforeSelectedCompany: [{}],
      headers: [
        {text: this.$t('lCode'), value: 'idCompania', align: 'left', sortable: true, filterable: true},
        {text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true},
        {text: this.$t('lCif'), value: 'cif', align: 'left', sortable: true, filterable: true},
      ],
    }
  },
  methods: {
    updateFilter() {
      clearTimeout(this.timer)
      this.timer = setTimeout(() => {
        this.getCompanies()
      }, 500)
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
    },
    getCompanies(pageOptions) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (pageOptions === undefined) {
        this.page = 1
        this.itemsPerPage = 5
      } else {
        this.optionsTable.page = pageOptions.page
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
      }

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      let params = {
        pageOptions: optionsAux,
        userTextFilter: this.userTextFilter.toString(),
        filtroActivo: true
      }

      this.companies = []
      this.loading = true
      companiaService.getCompaniasLimited(params,userLogged)
          .then((response) => {

            this.companies = response.data.content
            this.optionsTable.totalPages = response.data.totalPages
            this.optionsTable.totalItems = response.data.totalElements
            this.loading = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    cancel() {
      this.$emit('cancel')
      this.selectedCompany = this.beforeSelectedCompany
    },
    /**Almacena los elementos traídos desde el hijo */
    saveCompanies(companies) {
      this.selectedCompany = companies
    },
    save() {
      if (this.singleSelect) {
        this.$emit('save', this.selectedCompany[0])
      } else {
        this.$emit('save', this.selectedCompany)
      }
      this.beforeSelectedCompany = this.selectedCompany
    }
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  watch: {
    dialogListaCompanies(newValue){
      if(!newValue){
        this.$refs.componenteTablaSelecablePag.pageOptions.page = 1
        this.$refs.componenteTablaSelecablePag.pageOptions.itemsPerPage = 5
      }
    },

    companySelected: function () {
      if (this.singleSelect) {
        this.beforeSelectedCompany[0] = this.selectedCompany[0] = this.companySelected
      } else {
        this.beforeSelectedCompany = this.selectedCompany = this.companySelected
      }
    },
    userTextFilter: {
      handler() {
        this.getCompanies()
      },
    },
  },
  mounted() {
    this.getCompanies()
  }
}
</script>

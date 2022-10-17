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
        max-width="60%"
        hide-overlay
        transition="dialog-bottom-transition"
        @click:outside="cancel">
      <v-card color="background1" class="pa-5">
        <v-row class="pt-7 ml-5 pb-5">
          <h2>{{this.$t('tSelectCompany')}}</h2>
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
          <!-- Componente tabla del selector
          <componente-tabla-selecable
              :headers="headers"
              :elements="companies"
              :search="userTextFilter"
              :item-key="itemKey"
              :selection="singleSelect"
              @saveObjects="saveCompanies">
          </componente-tabla-selecable>
          <ComponenteTablaPaginacionBack :headers="headers"
                                         :elements="companies"
                                         :total-pages="totalPages"
                                         :total-items="totalItems"
                                         @updateData="getCompanies"
          ></ComponenteTablaPaginacionBack>-->

          <componente-tabla-selecable-pagination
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
        </v-card-text>
        <v-row class="pb-5 px-6">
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
      </v-card>
    </v-dialog>
  </div>
</template>
<script>
import {companiaService} from '@/services/mantenimiento/compania.service.js';
import componenteTablaSelecablePagination from "@/components/ComponenteTablaSelecablePagination";
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name:'CompaniesSelectorWithFrontPagination',
  components:{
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

    pageTitle:{
      type: String,
      default: null
    },

  },
  data () {
    return {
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

      optionsTable: {
        page: 1,
        itemsPerPage: 10,
        totalItems: 0,
        totalPages: 0,
      },
      companies: [],
      userTextFilter: '',
      loading:false,
      itemKey: 'idCompania',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      selectedCompany: [{}],
      beforeSelectedCompany: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCompania', align: 'left', sortable: true, filterable: true, width: '15%' },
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
    getCompanies (pageOptions) {

      if(pageOptions == undefined){
        this.page = 1
        this.itemsPerPage = 10
      } else{
        this.optionsTable.page = pageOptions.page
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
      }
      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page-1
      this.companies = []
      this.loading =true
      companiaService.getCompaniasLimited(optionsAux)
          .then((response) => {

            this.companies = response.data.content
            this.optionsTable.totalPages=response.data.totalPages
            this.optionsTable.totalItems = response.data.totalElements
            this.loading=false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    cancel(){
      this.$emit('cancel')
      this.selectedCompany = this.beforeSelectedCompany
    },
    /**Almacena los elementos traídos desde el hijo */
    saveCompanies(companies){
      this.selectedCompany = companies
    },
    save(){
      if (this.singleSelect){
        this.$emit('save', this.selectedCompany[0])
      }else {
        this.$emit('save', this.selectedCompany)
      }
      this.beforeSelectedCompany = this.selectedCompany
    }
  },
  computed: {
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  watch: {
    companySelected: function(){
      if(this.singleSelect) {
        this.beforeSelectedCompany[0] = this.selectedCompany[0] = this.companySelected
      }
      else {
        this.beforeSelectedCompany = this.selectedCompany = this.companySelected
      }
    },
    userTextFilter: {
      handler(){
        this.getCompanies()
      },
    },
  },
  mounted () {
    // this.selectedCompany = this.companySelected
    // if (this.$route.name  === "consultasProyectosAdminRentabilidad" || this.$route.name  === "proyectos" || this.$route.name  === "consultaRentabilidad"){
    //   this.getCompanies()
    // }else {
    //   this.companies = this.companiesList
    // }
    this.getCompanies()
  }
}
</script>

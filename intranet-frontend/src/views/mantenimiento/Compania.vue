<template>
  <div>
    <componente-cabecera :page-title="pageTitle"
                         :search="userTextFilter"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="getCommitments" 
                         :add-function="addItem">
    </componente-cabecera>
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
        :persistent="isPersistent">
    </dialog-avisos>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"/>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho" 
                        :cerrar="close" 
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultItem"
                        :paises="paises"
                        :provincias="provincias"
                        :flagCompania="true"
                        :flagNombre="true"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle">
    </componente-dialogo>
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="elements"
                                   :call-edit="editItem"
                                   :call-delete="deleteItem"
                                   :call-active-item = "activateItem" 
                                   :total-pages="optionsTable.totalPages"
                                   :total-items="optionsTable.totalItems"
                                   :loading-data="loadingData"
                                   :search="userTextFilter"
                                    @updateData="retrieveCompanias"
    ></ComponenteTablaPaginacionBack>
  </div>
</template>

<script>

import {companiaService} from '@/services/mantenimiento/compania.service'
import {sectoresService} from '@/services/mantenimiento/sectores.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import LoadSpinner from '../../components/LoadSpinner.vue'  
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';

export default {
  name: 'compania',
  components: {
    ComponenteCabecera,
    ComponenteDialogo,
    ComponenteTablaPaginacionBack,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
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

      elements: [],
      sectores: [],
      tiposCliente: [],
      paises: [],
      optionsTable: {
        page: 1,
        itemsPerPage: 10,
        totalItems: 0,
        totalPages: 0,
      },
      nuevo: false,
      ancho: '600px',
      provincias: [],
      dialogSave: false,
      dialogEmpleadoByPuestoSelector: false,
      userTextFilter: '',
      filterActive: true,
      addButtonColor: this.$vuetify.theme.themes.light.primary,
      editedIndex: -1,
      editedItem: {
        idCompania: -1,
        nombre: null,
        cif: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        provincia: null,
        pais: null,
        telefono1: null,
        telefono2: null,
        fax: null,
        web: null,
        sector: null,
      },
      defaultItem: {
        idCompania: -1,
        nombre: null,
        cif: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        provincia: null,
        pais: null,
        telefono1: null,
        telefono2: null,
        fax: null,
        web: null,
        sector: null,
      },
      headers: [
        {text: this.$t('lCode'), value: 'idCompania', align: 'left', sortable: true, filterable: true, width: '5%',class: "headerTableColor"},
        {text: this.$t('lName'), value: 'nombre', sortable: true, filterable: true, cellClass: 'text-truncate truncate-config', align: 'left', width: 100,class: "headerTableColor"},
        {text: this.$t('lCif'), value: 'cif', align: 'left', sortable: true, filterable: true, width: '10%',class: "headerTableColor"},
        {text: this.$t('lCountry'), value: 'pais.nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true,class: "headerTableColor"},
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%',class: "headerTableColor"}
      ],
      empleados: [],
      selectedEmpleado: [{}],
      defaultEmpleado: [{}],
      afterSelectionEmpleado: [{}],
      loadingData: false,
      defaultCommitment: {
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCompania: -1,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: ''
      }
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
    filterSearchFunction(search) {
      this.userTextFilter = search
      this.retrieveCompanias()
    },
    addItem() {
      this.nuevo = true
      this.editItem(this.editedItem)
    },
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.gestionAvisos('question',this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
      true, true)
          this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.deleteItemConfirm()
            } else if (result.isDismissed) {
              this.closeDelete()
            }
      })
    },
    editItem (item) {
      if(!this.nuevo){
        this.editedIndex = this.elements.indexOf(item)
        this.editedItem = Object.assign({}, item)
      }
      if(this.editedIndex === -1){
        this.nuevo = true
      } else this.nuevo = false
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },
    activateItem (item) {
      this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lActivateItem'), true, true)
          this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activateCommitment(item)
            } else if (result.isDenied) {
              this.isPersistent = false
            }
      })
    },
    close () {
      if(!this.nuevo){
        this.editedIndex = -1
        this.editedItem = Object.assign({}, {})
      }
      this.nuevo = false
      this.dialogSave = false
    },
    cancelEmpleadoSelector() {
      this.dialogEmpleadoByPuestoSelector = false
    },
    saveEmpleadoSelector(empleado) {
      this.dialogEmpleadoByPuestoSelector = false
      this.editedItem.empleadoTAM = empleado != null ? empleado : null
    },
    saveItemConfirm(editedItem) {
      this.saveCompania(editedItem)
      this.close()
    },
    retrieveCompanias(pageOptions) {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      if(pageOptions == undefined){
        this.optionsTable.page = 1
        this.optionsTable.itemsPerPage = 10
      } else{
        this.optionsTable.page = pageOptions.page
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
      }
      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page-1
      this.elements = []
      this.loadingData = true
      companiaService.getCompaniaPageable(this.userTextFilter,optionsAux)
            .then((response) => {
              this.elements = response.data.content
              // Paginacion
              this.dialogLoadSpinner = false
              this.optionsTable.totalItems = response.data.totalElements
              this.optionsTable.totalPages = response.data.totalPages
              this.loadingData = false
            })
            .catch((error) => {
              if(error.response)
                this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
    },
    retrieveSectores() {
      sectoresService.retrieveSectors(true)
          .then((response) => {
            this.sectores = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    retrieveUbicaciones() {
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.dialogLoadSpinner = false
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          
    },
    saveCompania(editedItem) {
      this.editedItem = editedItem
      if (this.editedItem.idCompania === -1) {
        companiaService.createCompania(this.editedItem)
            .then(() => {
              this.retrieveCompanias()
              this.resetearEditedItem
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
      } else {
        companiaService.updateCompania(this.editedItem)
            .then(() => {
              this.retrieveCompanias()
              this.resetearEditedItem
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
      }
    },
    closeDelete () {
      this.resetearEditedItem()
    },
    deleteCommitment () {
      companiaService.deleteCommitment(this.editedItem.idCompania)
        .then(() => {
          this.retrieveCompanias()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    
    },
    activateCommitment (item) {
      companiaService.activateCommitment(item)
        .then(() => {
          this.getCommitments()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    getCommitments () {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      this.filterActive = this.$refs.componenteCabecera.filterActive 
      this.elements = []
      companiaService.getCompaniaPageable()
        .then((response) => {
          this.dialogLoadSpinner = false
          this.elements = response.data
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    deleteItemConfirm () {
      this.deleteCommitment()
      this.closeDelete()
    },
    resetearEditedItem(){
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultItem)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewCompany') : this.$t('tEditCompany')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.elements.filter((element) => {
          let toSearch = element.nombre
          return !this.userTextFilter.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p))
        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  created () {
    this.retrieveCompanias()
    this.retrieveSectores()
    this.retrieveUbicaciones()
  },
}
</script>


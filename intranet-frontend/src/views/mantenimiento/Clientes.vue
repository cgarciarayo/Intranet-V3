<template>
  <div>
    <componente-cabecera :page-title="pageTitle"
                         :search="userTextFilter"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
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
                        :flagCliente="true"
                        :flagNombre="true"
                        @guardarDatos="saveItemConfirm"
                        :paises="paises"
                        :provincias="provincias"
                        :sectores="sectores"
                        :tiposCliente="tiposCliente"
                        :titulo="itemDialogTitle">
    </componente-dialogo>
    <ComponenteTablaPaginacionBack v-if="filteredElements && filteredElements.length > 0" :headers="headers"
                                   :elements="filteredElements"
                                   :call-edit="editItem"
                                   :total-pages="totalPages"
                                   :total-items="totalItems"
                                    @updateData="retrieveClientes"
    ></ComponenteTablaPaginacionBack>
  </div>
</template>

<script>
import {clientesService} from '@/services/mantenimiento/clientes.service'
import {sectoresService} from '@/services/mantenimiento/sectores.service'
import {tipoclientesService} from '@/services/mantenimiento/tipoClientes.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';

export default {
  name: 'clientes',
  components: {
    ComponenteCabecera,
    ComponenteTablaPaginacionBack,
    ComponenteDialogo,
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

      nuevo: false,
      elements: [],
      sectores: [],
      tiposCliente: [],
      paises: [],
      totalPages: 0,
      totalItems: 0,
      provincias: [],
      dialogSave: false,
      userTextFilter: '',
      addButtonColor: this.$vuetify.theme.themes.light.primary,
      ancho: '900px',

      editedIndex: -1,
      editedItem: {
        idCliente: -1,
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
        exCliente: false,
        empleadoTAM: null,
        tipoCliente: null,
        sector: null,
      },
      defaultItem: {
        idCliente: -1,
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
        exCliente: false,
        empleadoTAM: null,
        tipoCliente: null,
        sector: null,
      },
      headers: [
        {text: this.$t('lCode'), value: 'idCliente', align: 'left', sortable: true, filterable: true, width: '5%',class: "headerTableColor"},
        {text: this.$t('lName'), value: 'nombre', sortable: true, filterable: true, cellClass: 'text-truncate truncate-config', align: 'left', width: 100,class: "headerTableColor"},
        {text: this.$t('lCif'), value: 'cif', align: 'left', sortable: true, filterable: true, width: '10%',class: "headerTableColor"},
        {text: this.$t('lType') + ' ' + this.$t('lClient'), value: 'tipoCliente.nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true,class: "headerTableColor"},
        {text: this.$t('lSector'), value: 'sector.nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true,class: "headerTableColor"},
        {text: this.$t('lEmployeeTamSdm'), value: 'empleadoTAM', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, filterable: false,class: "headerTableColor"},
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%',class: "headerTableColor"}
      ],
      empleados: [],
      selectedEmpleado: [{}],
      defaultEmpleado: [{}],
      afterSelectionEmpleado: [{}],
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
      this.retrieveClientes()
    },
    addItem() {
      this.nuevo = true
      this.editItem(this.editedItem)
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
    close () {
      if(!this.nuevo){
        this.editedIndex = -1
        this.editedItem = Object.assign({}, {})
      }
      this.nuevo = false
      this.dialogSave = false
    },
    saveItemConfirm(editedItem) {
      this.saveCliente(editedItem)
      this.close()
    },
    retrieveClientes(options) {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      if(options === undefined){
        options ={
          page:1,
          itemsPerPage:10,
          sorting: 'idCliente' + ',' + 'asc',
          userTextFilter: this.userTextFilter,
        }
      }
      this.elements = []

      let optionsAux = JSON.parse(JSON.stringify(options))
      optionsAux.page = optionsAux.page-1
      clientesService.getClientsPageable(this.userTextFilter,optionsAux)
            .then((response) => {
              this.elements = response.data.content
              this.totalPages = response.data.totalPages
              this.totalItems = response.data.totalElements
              this.dialogLoadSpinner = false
            })
            .catch((error) => {
              this.dialogLoadSpinner = false
              if(error.response)
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
    },
    retrieveSectores() {
      sectoresService.retrieveSectors(true)
          .then((response) => {
            this.sectores = response.data
          })
          .catch((error) => {
            this.gestionAvisos(('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false))
          })
    },
    retrieveTiposCliente() {
      tipoclientesService.getAllTipoCliente(true)
          .then((response) => {
            this.tiposCliente = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    saveCliente(editedItem) {
      this.editedItem = editedItem
      if (this.editedItem.idCliente === -1) {
        clientesService.createCliente(this.editedItem)
            .then(() => {
              this.retrieveClientes()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
      } else {
        clientesService.updateCliente(this.editedItem)
            .then(() => {
              this.retrieveClientes()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
      }
    },
    resetearEditedItem(){
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultItem)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewClient') : this.$t('tEditClient')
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
    this.retrieveClientes()
    this.retrieveSectores()
    this.retrieveTiposCliente()
    this.retrieveUbicaciones()
  }
}
</script>


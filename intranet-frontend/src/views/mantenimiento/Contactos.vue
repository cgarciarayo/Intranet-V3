<template>
  <div>
    <load-spinner
        :dialogLoadSpinner="dialogLoadSpinner"
        :message="message"
    />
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
    <componente-cabecera :page-title="pageTitle"
                         :filter-search-function="buscarInformacion"
                         :flag-search-with-pagination="true"
                         :add-function="addItem">
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultContact"
                        :flagApellidos="true"
                        :flagContacto="true"
                        :flag-email-generico="true"
                        :flagNombre="true"
                        @guardarDatos="saveItemConfirm"
                        :paises="paises"
                        :provincias="provincias"
                        :titulo="itemDialogTitle">
    </componente-dialogo>

    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="contacts"
                                   :call-edit="editItem"
                                   :call-delete="deleteItem"
                                   :total-pages="optionsTable.totalPages"
                                   :total-items="optionsTable.totalItems"
                                   :loading-data="loadingData"
                                   :search="userTextFilter"
                                   @updateData="retrieveContacts"
                                   :optionsTable="optionsTable"
    ></ComponenteTablaPaginacionBack>
  </div>
</template>

<script>
import {contactosService} from '@/services/mantenimiento/contactos.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service"
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";


export default {
  name: 'contactos',
  components: {
    ComponenteTablaPaginacionBack,
    ComponenteCabecera,
    ComponenteDialogo,
    dialogAvisos,
    LoadSpinner
  },
  data() {
    return {
      //Spinner
      dialogLoadSpinner: false,
      message: '',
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

      userTextFilter: '',

      //Objeto para la paginación
      optionsTable: {
        page: 1,
        itemsPerPage: 10,
        totalItems: 0,
        totalPages: 0,
      },

      nuevo: false,
      loadingData: false,
      contacts: [],
      paises: [],
      provincias: [],
      dialogSave: false,

      ancho: '60%',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: '-1'}]
      },
      editedIndex: -1,
      editedItem: {
        idContacto: null,
        nombre: null,
        primerApellido: null,
        segundoApellido: null,
        telefono1: null,
        telefono2: null,
        email: null,
        cargo: null,
        departamento: null,
        cliente: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        provincia: null,
        pais: null,
        fechaAlta: null,
        idCiaUsuarioAlta: null,
        fechaModi: null,
        idCiaUsuarioModi: null,
      },
      headers: [
        {
          text: this.$t('lName'),
          value: 'fullName',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          class: "headerTableColor"
        },
        {
          text: this.$t('lClient'),
          value: 'cliente',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: true,
          filterable: true,
          class: "headerTableColor"
        },
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%', class: "headerTableColor"}
      ],
      defaultContact: {
        idContacto: null,
        nombre: null,
        primerApellido: null,
        segundoApellido: null,
        telefono1: null,
        telefono2: null,
        email: null,
        cargo: null,
        departamento: null,
        cliente: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        provincia: null,
        pais: null,
        fechaAlta: null,
        idCiaUsuarioAlta: null,
        fechaModi: null,
        idCiaUsuarioModi: null,
      },
    }
  },
  methods: {
    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    buscarInformacion(userTextFilter) {
      this.userTextFilter = userTextFilter
      this.retrieveContacts()
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp()
      }
    },
    addItem() {
      this.nuevo = true
      this.editItem(this.editedItem)
    },
    editItem(item) {
      this.nuevo = false
      if (!this.nuevo) {
        this.editedIndex = this.contacts.indexOf(item)
        this.editedItem = Object.assign({}, item)
      }
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },
    deleteItem(item) {
      this.editedIndex = this.contacts.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.gestionAvisos(
          "question",
          this.$t("tDeactivateItem"),
          this.$t("lDeactivateItem"),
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
    close() {
      if (!this.nuevo) {
        this.editedIndex = -1
        this.editedItem = Object.assign({}, {})
      }
      this.nuevo = false
      this.dialogSave = false
    },
    closeDelete() {
      this.resetearEditedItem()
    },
    deleteItemConfirm() {
      this.deleteContact()
      this.closeDelete()
    },
    saveItemConfirm(editedItem) {
      this.sendContact(editedItem)
      this.close()
    },
    retrieveContacts(pageOptions) {

      this.activarSpinner()
      this.message = this.$t('lPerformingSearch')
      this.contacts = []

      if (pageOptions === undefined) {
        this.optionsTable.page = 1
        this.optionsTable.itemsPerPage = 10
      } else {
        this.optionsTable.page = pageOptions.page
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
      }

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1


      contactosService.retrieveContacts(this.userTextFilter, optionsAux)
          .then((response) => {
            this.contacts = response.data.content
            this.optionsTable.totalItems = response.data.totalElements
            this.optionsTable.totalPages = response.data.totalPages
            this.loadingData = false

          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    retrieveUbicaciones() {
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    deleteContact() {
      this.message = this.$t('lDeleting')
      this.activarSpinner()
      contactosService.deleteContact(this.editedItem.idContacto, this.editedItem.cliente.idCliente)
          .then(() => {
            this.retrieveUbicaciones()
            this.retrieveContacts()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    sendContact(editedItem) {

      this.editedItem = editedItem
      this.message = this.$t('lSaving')
      this.activarSpinner()
      if (this.nuevo) {
        contactosService.addContact(this.editedItem)
            .then(() => {
              this.retrieveContacts()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.resetearEditedItem()
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
      } else {

        contactosService.updateContact(this.editedItem)
            .then(() => {
              this.retrieveContacts()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
      }
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultContact)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewContact') : this.$t('tEditContact')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.loadingData = true
    this.retrieveContacts()
    this.retrieveUbicaciones()
  }
}
</script>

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
                         :search="search"
                         :filter-search-function="filterSearchFunction"
                         :flag-search="true"
                         :add-function="addItem">
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultContact"
                        :flagApellidos="true"
                        :flagContacto="true"
                        :flagEmail="true"
                        :flagNombre="true"
                        @guardarDatos="saveItemConfirm"
                        :paises="paises"
                        :provincias="provincias"
                        :titulo="itemDialogTitle">
    </componente-dialogo>
    <componente-tabla :loading-data="loadingData" :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :flag-vista-contactos="true"></componente-tabla>
  </div>
</template>

<script>
import {contactosService} from '@/services/mantenimiento/contactos.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service"
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'


export default {
  name: 'contactos',
  components: {
    componenteTabla,
    ComponenteCabecera,
    ComponenteDialogo,
    dialogAvisos,
    LoadSpinner
  },
  data () {
    return {
      //Spinner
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
      loadingData: false,
      contacts: [],
      paises: [],
      provincias: [],
      dialogSave: false,
      search: '',
      ancho: '60%',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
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
        { text: this.$t('lName'), value: 'fullName', cellClass: 'text-truncate truncate-config', align: 'left', width: 100 ,class: "headerTableColor"},
        { text: this.$t('lClient'), value: 'cliente', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true ,class: "headerTableColor"},
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%',class: "headerTableColor" }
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
    activarSpinner(){
      this.dialogLoadSpinner = true
    },
    desactivarSpinner(){
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      if(!this.buttonYesOrNo){
        this.$refs.modalDialog.popUp()
      }
    },
    filterSearchFunction(search) {
      this.search = search
    },
    addItem () {
      this.nuevo = true
      this.editItem(this.editedItem)
    },
    editItem (item) {
      if(!this.nuevo){
        this.editedIndex = this.contacts.indexOf(item)
        this.editedItem = Object.assign({}, item)
      }
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },
    deleteItem (item) {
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
    close () {
      if(!this.nuevo){
        this.editedIndex = -1
        this.editedItem = Object.assign({}, {})
      }
      this.nuevo = false
      this.dialogSave = false
    },
    closeDelete () {
      this.resetearEditedItem()
    },
    deleteItemConfirm () {
      this.deleteContact()
      this.closeDelete()
    },
    saveItemConfirm (editedItem) {
      this.sendContact(editedItem)
      this.close()
    },
    getContacts () {
      this.activarSpinner()
      this.message = this.$t('lPerformingSearch')
      this.contacts = []
      contactosService.retrieveContacts()
        .then((response) => {
          this.contacts = response.data
          if (this.contacts !== 0){
            this.loadingData = false
            this.dialogLoadSpinner = false
          }
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]),false, false)
        })
    },
    retrieveUbicaciones(){
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]),false, false)
          })
    },
    deleteContact () {
      contactosService.deleteContact(this.editedItem.idContacto,this.editedItem.cliente.idCliente)
        .then(() => {
          this.getContacts()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lDeactivateAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]),false, false)
        })
    },
    sendContact (editedItem) {
      console.log(this.editedItem)
      this.editedItem = editedItem
      this.message = this.$t('lSaving')
      this.activarSpinner()
      if (this.editedItem.idContacto === null) {
        contactosService.addContact(this.editedItem)
          .then(() => {
            this.getContacts()
            this.desactivarSpinner()
            this.resetearEditedItem()
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.desactivarSpinner()
            this.resetearEditedItem()
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]),false, false)
          })
      } else {
        console.log(this.editedItem)
        contactosService.updateContact(this.editedItem)
          .then(() => {
            this.desactivarSpinner()
            this.getContacts()
            this.resetearEditedItem()
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            this.desactivarSpinner()
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]),false, false)
          })
      }
    },
    resetearEditedItem(){
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultContact)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewContact') : this.$t('tEditContact')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.contacts.filter((element) => {
          let toSearch = element.nombre + element.primerApellido + element.segundoApellido
          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')
        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  mounted () {
    this.loadingData = true
    this.getContacts()
    this.retrieveUbicaciones()
  }
}
</script>

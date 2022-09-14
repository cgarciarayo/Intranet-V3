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
    <componente-cabecera :page-title="pageTitle"
                         :search="search"
                         :filter-search-function="filterSearchFunction"
                         :flag-search="true"
                         :add-function="addItem">
    </componente-cabecera>
    <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="1000px">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-5">
          <v-row class="px-5 py-5"><h3>{{ itemDialogTitle }}</h3></v-row>

            <v-container>
              <v-row>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class"
                                v-model.trim="editedItem.nombre"
                                :label="$t('lName')"
                                type="text"
                                :rules="[rules.length30ValidationMax, rules.validations.required]"
                  ></v-text-field>
                </v-col>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class"
                                v-model.trim="editedItem.primerApellido"
                                :label="$t('lSurname')"
                                type="text"
                                :rules="[rules.length60ValidationMax]"
                  ></v-text-field>
                </v-col>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class"
                                v-model.trim="editedItem.segundoApellido"
                                :label="$t('lSecondSurname')"
                                type="text"
                                :rules="[rules.length60ValidationMax]"
                  ></v-text-field>
                </v-col>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class"
                                v-model.trim="editedItem.email"
                                :label="$t('lEmail')"
                                type="text"
                                :rules="[rules.length40ValidationMax,rules.validations.email]"
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class"
                                v-model.trim="editedItem.telefono1"
                                :rules="[rules.validations.phoneNumber]"
                                :label="$t('lPhoneNumber1')"
                                type="text"
                  ></v-text-field>
                </v-col>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class"
                                v-model.trim="editedItem.telefono2"
                                :rules="[rules.validations.phoneNumber]"
                                :label="$t('lPhoneNumber2')"
                                type="text"
                  ></v-text-field>
                </v-col>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class"
                                v-model.trim="editedItem.departamento"
                                :label="$t('lDepartment')"
                                type="text"
                                :rules="[rules.length25ValidationMax]"
                  ></v-text-field>
                </v-col>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class"
                                v-model.trim="editedItem.cargo"
                                :label="$t('lPosition')"
                                type="text"
                                :rules="[rules.length100ValidationMax]"
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="3">
                  <v-autocomplete outlined
                                  class="text-field-class mr-6"
                                  item-text="nombre"
                                  v-model="editedItem.pais"
                                  :items="paises"
                                  :label="$t('lCountry')"
                                  @change="editedItem.pais.idPais !== 79 ? editedItem.provincia = null: editedItem.provincia"
                                  return-object
                  ></v-autocomplete>
                </v-col>
                <v-col cols="3">
                  <v-autocomplete outlined
                                  class="text-field-class mr-6"
                                  item-text="nombre"
                                  v-model="editedItem.provincia"
                                  :items="provincias"
                                  :label="$t('lProvince')"
                                  :disabled="editedItem.pais == null || editedItem.pais.idPais !== 79"
                                  return-object
                  ></v-autocomplete>
                </v-col>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class mr-6"
                                v-model.trim="editedItem.localidad"
                                :label="$t('lCity')"
                                type="text"
                                :rules="[rules.length30ValidationMax]"
                  ></v-text-field>
                </v-col>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class mr-6"
                                v-model.trim="editedItem.codigoPostal"
                                :label="$t('lPostalCode')"
                                type="text"
                                :rules="[rules.validations.alphanumeric, rules.length5ValidationMax]"
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="5">
                  <v-text-field outlined
                                class="text-field-class mr-6"
                                v-model.trim="editedItem.direccion"
                                :label="$t('lAddress')"
                                type="text"
                                :rules="[rules.length40ValidationMax]"
                  ></v-text-field>
                </v-col>
                <v-col cols="7">
                  <v-text-field outlined
                                class="text-field-class mr-6"
                                :value="editedItem.cliente !== null ?
                                      editedItem.cliente.nombre
                                    : ''"
                                :rules="[rules.validations.required]"
                                :label="$t('lClient')"
                                :placeholder="$t('lRequired')"
                                type="text"
                                readonly
                                append-icon="mdi-briefcase-search"
                                @click="openClientSelection"
                  ></v-text-field>
                </v-col>
              </v-row>
            </v-container>

          <v-row>
            <v-row class="mx-3 mb-3 justify-start">
              <v-col cols="auto">
                <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="close">{{ $t('bCancel') }}</v-btn>
              </v-col>
            </v-row>
          </v-row>
        </v-card>
      </v-form>
    </v-dialog>
    <!-- Dialog de seleccion de clientes-->
    <ClientsSelector :dialogListaClientes.sync="dialogListaClientes"
                     :clientSelected.sync="editedItem.cliente"
                     single-select
                     @cancel="cancelClientSelector"
                     @save="saveClientSelector"
                     class="elevation-2" />
    <componente-tabla :loading-data="loadingData" :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :flag-vista-contactos="true"></componente-tabla>
  </div>
</template>

<script>
import {contactosService} from '@/services/mantenimiento/contactos.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service"
import validations from '@/mixins/validations'
import ClientsSelector from '@/components/ClientsSelector.vue'
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";


export default {
  name: 'contactos',
  components: {
    ClientsSelector,
    componenteTabla,
    ComponenteCabecera,
    dialogAvisos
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

      loadingData: false,
      elements: [],
      paises: [],
      provincias: [],
      dialogSave: false,
      dialogListaClientes: false,
      search: '',
      rules:{
        validations: validations,
        length30ValidationMax: value => {
          if (!value) return true
          else return (value.toString().length <= 30 ||  this.$t('lMaxLengthDefault'))
        },
        length60ValidationMax: value => {
          if (!value) return true
          else return (value.toString().length <= 60 || this.$t('lMaxLengthDefault'))
        },
        length40ValidationMax: value => {
          if (!value) return true
          else return (value.toString().length <= 40 || this.$t('lMaxLengthDefault'))
        },
        length25ValidationMax: value => {
          if (!value) return true
          else return (value.toString().length <= 25 || this.$t('lMaxLengthDefault'))
        },
        length100ValidationMax: value => {
          if (!value) return true
          else return (value.toString().length <= 100 || this.$t('lMaxLengthDefault'))
        },
        length5ValidationMax: value => {
          if (!value) return true
          else return (value.toString().length <= 5 || this.$t('lMaxLengthDefault'))
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      editedIndex: -1,
      editedItem: {
        idContacto: null,
        nombre:'',
        primerApellido: '',
        segundoApellido: '',
        telefono1: '',
        telefono2: '',
        email: '',
        cargo: '',
        departamento: '',
        cliente: {
          idCliente: null,
          nombre:''
        },
        direccion: '',
        codigoPostal: '',
        localidad:'',
        provincia: null,
        pais: null
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100 ,class: "headerTableColor"},
        { text: this.$t('lSurname'), value: 'primerApellido', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true ,class: "headerTableColor"},
        { text: this.$t('lSecondSurname'), value: 'segundoApellido', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true,class: "headerTableColor" },
        { text: this.$t('lClient'), value: 'cliente', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true ,class: "headerTableColor"},
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%',class: "headerTableColor" }
      ],
      defaultContact: {
        idContacto: null,
        nombre:'',
        primerApellido: '',
        segundoApellido: '',
        telefono1: '',
        telefono2: '',
        email: '',
        cargo: '',
        departamento: '',
        cliente: {
          idCliente: null,
          nombre:''
        },
        direccion: '',
        codigoPostal: '',
        localidad:'',
        provincia: null,
        pais: null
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
      this.search = search
    },
    addItem () {
      this.editItem(this.editedItem)
    },
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogSave = true
    },
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item)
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
      this.dialogSave = false
      this.editedItem = Object.assign({}, this.defaultContact)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultContact)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteContact()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.sendContact()
        this.close()
      }
    },
    getContacts () {
      this.elements = []
      contactosService.retrieveContacts()
        .then((response) => {
          this.elements = response.data
          if (this.elements != 0){
            this.loadingData = false
          }
        })
        .catch((error) => {
          console.log(error)
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
        })
    },
    retrieveUbicaciones(){
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          .catch((error) => {
            console.log(error)
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
          })
    },
    deleteContact () {
      contactosService.deleteContact(this.editedItem.idContacto,this.editedItem.cliente.idCliente)
        .then(() => {
          this.getContacts()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lDeactivateAlert'), false, false)
        })
        .catch((error) => {
          console.log(error)
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
        })
    },
    sendContact () {
      if (this.editedItem.idContacto === null) {
        contactosService.addContact(this.editedItem)
          .then(() => {
            this.getContacts()
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
          })
      } else {
        contactosService.updateContact(this.editedItem)
          .then(() => {
            this.getContacts()
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            console.log(error)
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
          })
      }
    },
    validate () {
      return this.$refs.form.validate()
    },
    clearValidations () {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
    },
    /*Abrir el modal para seleccionar un cliente*/
    openClientSelection () {
      this.dialogListaClientes = true
    },
    /*Cuando se cierra el dialogo de elegir un asignamos el cliente al ctContactos*/
    cancelClientSelector(){
      this.dialogListaClientes = false
    },
    saveClientSelector(cliente){
      this.dialogListaClientes = false
      if (cliente != null){
        this.editedItem.cliente = cliente
      }
        else{
        this.editedItem.cliente = null
      }
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewContact') : this.$t('tEditContact')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.elements.filter((element) => {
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

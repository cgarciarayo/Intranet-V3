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
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <componente-cabecera :page-title="pageTitle"
                         :search="search"
                         :filter-search-function="filterSearchFunction"
                         :flag-search="true"
                         :add-function="addItem">
    </componente-cabecera>
    <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="60%">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-10">
          <v-row class="pb-4"><h3 class="ml-3">{{ itemDialogTitle }}</h3></v-row>
          <v-row>
            <v-col cols="3">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-account-outline"
                            v-model.trim="editedItem.nombre"
                            :label="$t('lName')"
                            type="text"
                            :rules="[rules.length30ValidationMax, rules.validations.required]"
              ></v-text-field>
            </v-col>
            <v-col cols="3">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-account-outline"
                            v-model.trim="editedItem.primerApellido"
                            :label="$t('lSurname')"
                            type="text"
                            :rules="[rules.length60ValidationMax]"
              ></v-text-field>
            </v-col>
            <v-col cols="3">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-account-outline"
                            v-model.trim="editedItem.segundoApellido"
                            :label="$t('lSecondSurname')"
                            type="text"
                            :rules="[rules.length60ValidationMax]"
              ></v-text-field>
            </v-col>
            <v-col cols="3">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-email-outline"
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
                            append-icon="mdi-phone-outline"
                            v-model.trim="editedItem.telefono1"
                            :rules="[rules.validations.phoneNumber]"
                            :label="$t('lPhoneNumber1')"
                            type="text"
              ></v-text-field>
            </v-col>
            <v-col cols="3">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-phone-outline"
                            v-model.trim="editedItem.telefono2"
                            :rules="[rules.validations.phoneNumber]"
                            :label="$t('lPhoneNumber2')"
                            type="text"
              ></v-text-field>
            </v-col>
            <v-col cols="3">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-office-building-outline"
                            v-model.trim="editedItem.departamento"
                            :label="$t('lDepartment')"
                            type="text"
                            :rules="[rules.length25ValidationMax]"
              ></v-text-field>
            </v-col>
            <v-col cols="3">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-graph-outline"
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
                              class="text-field-class"
                              item-text="nombre"
                              append-icon="mdi-map-marker-outline"
                              v-model="editedItem.pais"
                              :items="paises"
                              :label="$t('lCountry')"
                              @change="editedItem.pais.idPais !== 79 ? editedItem.provincia = null: editedItem.provincia"
                              return-object
              ></v-autocomplete>
            </v-col>
            <v-col cols="3">
              <v-autocomplete outlined
                              class="text-field-class"
                              item-text="nombre"
                              append-icon="mdi-map-marker-outline"
                              v-model="editedItem.provincia"
                              :items="provincias"
                              :label="$t('lProvince')"
                              :disabled="editedItem.pais == null || editedItem.pais.idPais !== 79"
                              return-object
              ></v-autocomplete>
            </v-col>
            <v-col cols="3">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-map-marker-outline"
                            v-model.trim="editedItem.localidad"
                            :label="$t('lCity')"
                            type="text"
                            :rules="[rules.length30ValidationMax]"
              ></v-text-field>
            </v-col>
            <v-col cols="3">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-mailbox-up-outline"
                            v-model.trim="editedItem.codigoPostal"
                            :label="$t('lPostalCode')"
                            type="text"
                            :rules="[rules.validations.numeric, rules.length5ValidationMax]"
              ></v-text-field>
            </v-col>
          </v-row>
          <v-row>
            <v-col cols="6">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-map-marker-outline"
                            v-model.trim="editedItem.direccion"
                            :label="$t('lAddress')"
                            type="text"
                            :rules="[rules.length40ValidationMax]"
              ></v-text-field>
            </v-col>
            <v-col cols="6">
              <v-text-field outlined
                            class="text-field-class"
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
          <v-row class="justify-start">
              <v-btn class="mr-5 ml-3" color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="close">{{ $t('bCancel') }}</v-btn>
          </v-row>
        </v-card>
      </v-form>
    </v-dialog>
    <!-- Dialog de seleccion de clientes-->
      <ClientesSelectorWithFrontPagination 
        :dialogListaClientes.sync="dialogListaClientes"
        :clientSelectedObject.sync="editedItem.cliente"
        :single-select="true"
        @cancel="cancelClientSelector"
        @save="saveClientSelector"
        class="elevation-2"
      />
    <componente-tabla v-if="filteredElements && filteredElements.length > 0" :loading-data="loadingData" :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :flag-vista-contactos="true"></componente-tabla>
  </div>
</template>

<script>
import {contactosService} from '@/services/mantenimiento/contactos.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service"
import validations from '@/mixins/validations'
import ClientesSelectorWithFrontPagination from '../../components/Selectores/ClientesSelectorWithFrontPagination.vue'
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";
import LoadSpinner from '../../components/LoadSpinner.vue'


export default {
  name: 'contactos',
  components: {
    ClientesSelectorWithFrontPagination,
    componenteTabla,
    ComponenteCabecera,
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

      loadingData: false,
      contacts: [],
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
      },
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
      this.editedIndex = this.contacts.indexOf(item)
      this.editedItem = Object.assign({}, item)
      //console.log(this.editedItem)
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
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      this.contacts = []
      contactosService.retrieveContacts()
        .then((response) => {
          this.contacts = response.data
          if (this.contacts != 0){
            this.loadingData = false
          }
        })
        .catch((error) => {
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
        })
    },
    retrieveUbicaciones(){
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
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
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
        })
    },
    sendContact () {
      if (this.editedItem.idContacto === null) {
        console.log(this.editedItem)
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
        this.editedItem.idCliente = cliente.idCliente
      }
        else{
        this.editedItem.cliente = null
      }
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

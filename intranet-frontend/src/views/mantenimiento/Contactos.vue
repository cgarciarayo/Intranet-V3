<template>
  <div>
    <v-card elevation="0" color="background3" class="rounded-xl mb-10">
      <v-row class=" px-10">
        <v-col cols="auto">
          <div v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
        </v-col>
      </v-row>
      <v-row class="px-10" justify="center">
        <v-col cols="12">
          <v-text-field v-model="search" outlined
                        class="text-field-class" append-icon="mdi-magnify"
                        :label="$t('lFilter')">
          </v-text-field>
        </v-col>
      </v-row>
      <v-row class="px-10" justify="left">
        <v-col cols="auto">
          <v-btn right color="primary" @click="addItem()">{{ $t('bAdd') }}</v-btn>
        </v-col>
      </v-row>
    </v-card>
    <v-dialog v-model="dialogSave" persistent max-width="1000px">
      <v-form ref="form">
        <v-card tile>
          <v-card-title>
            <h3>{{ itemDialogTitle }}</h3></v-card-title>
          <v-card-text>
            <v-container>
              <v-row>
                <v-col cols="3">
                  <v-text-field outlined
                                class="text-field-class"
                                v-model.trim="editedItem.nombre"
                                :label="$t('lName')"
                                type="text"
                                :rules="[rules.length30ValidationMax]"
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
          </v-card-text>
          <v-card-actions>
            <v-row class="mr-2 mb-3 justify-end">
              <v-col cols="auto">
                <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
              </v-col>
            </v-row>
          </v-card-actions>
        </v-card>
      </v-form>
    </v-dialog>
    <!-- Dialog de seleccion de clientes-->
    <clientsSelector :dialogListaClientes.sync="dialogListaClientes"
                     :clientSelected.sync="editedItem.cliente"
                     @cancel="cancelClientSelector"
                     @save="saveClientSelector"
                     class="elevation-2" />
    <componente-tabla :elements="elements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :search="search" v-if="elements.length != 0"></componente-tabla>
  </div>
</template>

<script>
import {contactosService} from '@/services/mantenimiento/contactos.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service"
import validations from '@/mixins/validations'
import ClientsSelector from '@/components/ClientsSelector.vue'
import componenteTabla from "@/components/ComponenteTabla";

export default {
  name: 'contactos',
  components: {
    ClientsSelector,
    componenteTabla,
  },
  data () {
    return {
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
        idContacto:-1,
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
        { text: this.$t('lName'), value: 'nombre', align: 'start', width: '15%' },
        { text: this.$t('lSurname'), value: 'primerApellido', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lClient'), value: 'cliente', align: 'start', sortable: true, filterable: true, width: '45%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],
      defaultContact: {
        idContacto:-1,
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
      this.$swal({
        title: this.$t('tDeleteItem'),
        text: this.$t('lDeleteItemDefinitely'),
        icon: 'question',
        showCancelButton: true,
        cancelButtonText: this.$t('bCancel').toUpperCase(),
        confirmButtonText: this.$t('bAccept').toUpperCase(),
        buttonsStyling: false,
        reverseButtons: true,
        focusCancel: false,
        focusConfirm: false,
        allowEscapeKey: false,
        allowOutsideClick: false
      }).then((result) => {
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
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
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
            this.showErrorMessage()
          })
    },
    deleteContact () {
      contactosService.deleteContact(this.editedItem.idContacto,this.editedItem.cliente.idCliente)
        .then(() => {
          this.getContacts()
          this.showSuccessMessage(this.$t('lDeactivateAlert'))
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
        })
    },
    sendContact () {
      if (this.editedItem.idContacto=== -1) {
        contactosService.addContact(this.editedItem)
          .then(() => {
            this.getContacts()
            this.showSuccessMessage(this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
      } else {
        contactosService.updateContact(this.editedItem)
          .then(() => {
            this.getContacts()
            this.showSuccessMessage(this.$t('lEditAlert'))
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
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
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    showSuccessMessage (message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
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
      cliente != null ? this.editedItem.cliente = cliente : this.editedItem.cliente = null
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewContact') : this.$t('tEditContact')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getContacts()
    this.retrieveUbicaciones()
  }
}
</script>

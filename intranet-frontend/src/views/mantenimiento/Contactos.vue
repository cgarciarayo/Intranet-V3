<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4">
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
            v-model="search"
            class="mr-6"
            append-icon="mdi-magnify"
            :label="$t('lFilter')"
            single-line
            hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-btn
            right
            hide-details
            color="primary"
            @click="addItem()"
          >{{ $t('bAdd') }}
          </v-btn>
        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
          :headers="headers"
          :items="elements"
          :search="search"
          :loading="this.elements.length === 0?true:false"
          :loading-text="$t('lLoading')"
          sort-by="id"
          :footer-props="footerProps"
        >
          <!-- Carga de dialog para alta y edición, con texto título y botón personalizado según acción de carga -->
          <template v-slot:top>
            <v-dialog v-model="dialogSave" persistent max-width="1000px">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                    <v-card-text>
                      <v-container>
                        <v-row justify="space-between">
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.nombre"
                                :label="$t('lName')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.apellido1"
                                :label="$t('lLastName1')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.apellido2"
                                :label="$t('lLastName2')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                        </v-row>
                        <v-row justify="space-between">
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.email"
                                :label="$t('lEmail')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.telf1"
                                :rules="[rules.alphanumeric]"
                                :label="$t('lPhoneNumber1')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.telf2"
                                :rules="[rules.alphanumeric]"
                                :label="$t('lPhoneNumber2')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                        </v-row>
                        <v-row justify="space-between">
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.departamento"
                                :label="$t('lDepartment')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.cargo"
                                :label="$t('lPosition')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.direccion"
                                :label="$t('lAddress')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                        </v-row>
                        <v-row justify="space-between">
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.localidad"
                                :label="$t('lCity')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.provincia"
                                :label="$t('lProvince')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                          <v-col cols="auto">
                            <v-text-field
                                v-model.trim="editedItem.pais"
                                :label="$t('lCountry')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                        </v-row>
                        <v-row justify="space-between">
                          <v-col cols="auto" sm="auto" md="3">
                            <v-text-field
                                v-model.trim="editedItem.localidad"
                                :label="$t('lPostalCode')"
                                type="text"
                            ></v-text-field>
                          </v-col>
                          <v-col cols="auto" sm="auto" md="9">
                            <v-tooltip top>
                              <template v-slot:activator="{ on, attrs }">
                                <v-icon
                                    :color="'primary'"
                                    class="mr-2"
                                    v-bind="attrs"
                                    v-on="on"
                                    @click="selectCliente()"
                                >
                                  mdi-pencil
                                </v-icon>
                              </template>
                              <span>{{ $t('ttModify') }}</span>
                            </v-tooltip>
                            <v-select
                                :items="clientes"
                                :rules="[rules.required]"
                                item-value="id"
                                v-model.number="editedItem.cliente.id"
                                :item-text="item => item.descripcion"
                                :label="$t('lClient')"
                                :placeholder="$t('lRequired')"
                            ></v-select>
                          </v-col>
                        </v-row>
                      </v-container>
                    </v-card-text>
                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                    <v-spacer></v-spacer>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>
          </template>
          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                  :color="item.fechaBaja? 'secondary':'primary'"
                  :disabled="item.fechaBaja?true:false"
                  class="mr-2"
                  v-bind="attrs"
                  v-on="on"
                  @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('ttModify') }}</span>
            </v-tooltip>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                  :color="item.fechaBaja? 'secondary':'error'"
                  :disabled="item.fechaBaja?true:false"
                  class="mr-2"
                  v-bind="attrs"
                  v-on="on"
                  @click="deleteItem(item)"
                >
                  mdi-delete
                </v-icon>
              </template>
              <span>{{ $t('ttDeactivate') }}</span>
            </v-tooltip>
          </template>

          <!-- footer de la tabla-->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
      </v-card>
    </div>
  </div>
</template>

<script>
import {contactosService} from '@/services/mantenimiento/contactos.service'
import {clientesService} from '@/services/mantenimiento/clientes.service'
import validations from '@/mixins/validations'

export default {
  data () {
    return {
      elements: [],
      clientes: [],
      dialogSave: false,
      dialogListaClientes: false,
      search: '',
      rules: validations,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      selectedClientIndex: -1,
      selectedClient: {
        id:'',
        descripcion:'',
      },
      editedIndex: -1,
      editedItem: {
        id:'',
        nombre:'',
        apellido1: '',
        apellido2: '',
        telf1: '',
        telf2: '',
        email: '',
        cargo: '',
        departamento: '',
        contactoResponsable: '',
        cliente: {
          descripcion:''
        },
        direccion: '',
        codigoPostal: '',
        localidad:'',
        provincia: '',
        pais: ''
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'start', width: '15%' },
        { text: this.$t('lLastName1'), value: 'apellido1', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lLastName2'), value: 'apellido2', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lClient'), value: 'cliente.descripcion', align: 'start', sortable: true, filterable: true, width: '45%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],
      defaultContact: {
        id:'',
        nombre:'',
        apellido1: '',
        apellido2: '',
        telf1: '',
        telf2: '',
        email: '',
        cargo: '',
        departamento: '',
        contactoResponsable: '',
        cliente: {
          descripcion:''
        },
        direccion: '',
        codigoPostal: '',
        localidad:'',
        provincia: '',
        pais: ''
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
        text: this.$t('lDeleteItem'),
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
      console.log(this.editedItem)
      this.deletePosition()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        console.log(this.editedItem)
        this.sendPosition()
        this.close()
      }
    },
    getContacts () {
      this.elements = []
      contactosService.retrieveContacts()
        .then((response) => {
          this.elements = response.data
          console.log(this.elements)
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
        })
    },
    deleteContact () {
      contactosService.deleteContact(this.editedItem.id)
        .then((response) => {
          console.log(response)
          this.getContacts()
          this.showSuccessMessage(this.$t('lDeactivateAlert'))
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
        })
    },
    sendContact () {
      if (this.editedItem.idPuesto === -1) {
        contactosService.addContact(this.editedItem)
          .then((response) => {
            console.log(response)
            this.getContacts()
            this.showSuccessMessage(this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
      } else {
        contactosService.updateContact(this.editedItem)
          .then((response) => {
            console.log(response)
            this.getContacts()
            this.showSuccessMessage(this.$t('lEditAlert'))
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
      }
    },
    getClientes () {
      console.log('Llamada a getDirectores')
      clientesService.getClientes()
          .then((response) => {
            this.clientes = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    selectCliente() {
      this.dialogListaClientes = true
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
    }
  },
  computed: {
    clienteDialogTitle () {
      return this.$t('tSelectClient')
    },
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewContact') : this.$t('tEditContact')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getContacts()
    this.getClientes()
  }
}
</script>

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
            :loading="this.elements.length === 0"
            :loading-text="$t('lLoading')"
            sort-by="nombre"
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
                      <v-row>
                        <v-col cols="8">
                          <v-text-field
                              v-model.trim="editedItem.nombre"
                              :label="$t('lName')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="4">
                          <v-text-field
                              v-model.trim="editedItem.cif"
                              :label="$t('lCif')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="8">
                          <v-text-field
                              v-model.trim="editedItem.direccion"
                              :label="$t('lAddress')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="4">
                          <v-text-field
                              v-model.trim="editedItem.codigoPostal"
                              :label="$t('lPostalCode')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="5">
                          <v-text-field
                              v-model.trim="editedItem.localidad"
                              :label="$t('lCity')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="5">
                          <v-text-field
                              v-model.trim="editedItem.provincia"
                              :label="$t('lProvince')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="2">
                          <v-text-field
                              v-model.trim="editedItem.pais"
                              :label="$t('lCountry')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="3">
                          <v-text-field
                              v-model.trim="editedItem.telf1"
                              :label="$t('lPhone1')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="3">
                          <v-text-field
                              v-model.trim="editedItem.telf2"
                              :label="$t('lPhone2')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="2">
                          <v-text-field
                              v-model.trim="editedItem.fax"
                              :label="$t('lFax')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="4">
                          <v-text-field
                              v-model.trim="editedItem.web"
                              :label="$t('lWeb')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="3">
                          <v-select
                              item-text="nombre"
                              v-model="editedItem.tipoCliente"
                              :items="tiposCliente"
                              :label="$t('lClientType')"
                              return-object
                          ></v-select>
                        </v-col>
                        <v-col cols="3">
                          <v-select
                              item-text="nombre"
                              v-model="editedItem.sector"
                              :items="sectores"
                              :label="$t('lSector')"
                              return-object
                          ></v-select>
                        </v-col>
                        <v-col cols="3">
                          <v-text-field
                              v-model.trim="editedItem.area"
                              :label="$t('lArea')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="3">
                          <v-checkbox
                              v-model.trim="editedItem.exCliente"
                              :label="$t('lExClient')"
                          ></v-checkbox>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col>
                          <v-text-field
                              v-model="editedItem.empleadoTam"
                              :label="$t('lEmpleado')"
                              type="text"
                              readonly
                              append-icon="mdi-briefcase-search"
                              @click="showEmpleadoSelector"
                          ></v-text-field>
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
            <!-- Dialog de seleccion de empleadoTAM-->
            <empleado-selector :dialogEmpleadoSelector.sync="dialogEmpleadoSelector" @closeEmpleadoSelector="hideEmpleadoSelector" class="elevation-2" />
            <!---->
          </template>
          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    :color="item.fechaBaja? 'secondary':'primary'"
                    :disabled="item.fechaBaja"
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
import validations from '@/mixins/validations'
import {clientesService} from '@/services/mantenimiento/clientes.service'
import {sectoresService} from '@/services/mantenimiento/sectores.service'
import {tipoclientesService} from '@/services/mantenimiento/tipoClientes.service'
import EmpleadoSelector from "@/components/EmpleadoSelector";

export default {
  name: 'clientes',
  components: {
    EmpleadoSelector
  },
  data () {
    return {
      elements: [],
      sectores: [{idSector: 0, nombre:'Sector 1'},{idSector: 1, nombre:'Sector 2'}],
      tiposCliente: [{idTipoCliente: 0, nombre:'Tipo Cliente 1'},{idSector: 1, nombre:'Tipo Cliente 2'}],
      empleados: [{idEmpleado: 0, nombre:'Empleado 1'},{idSector: 1, nombre:'Empleado 2'}],
      dialogSave: false,
      dialogEmpleadoSelector: false,
      search: '',
      rules: {
        validations: validations,
        maxLengthName: value => {
          return ((!value || (value) && (value.trim().length <= 50))) || this.$t('lMaxLengthDefault')
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        idCliente:'',
        nombre:'',
        cif: '',
        direccion: '',
        codigoPostal: '',
        localidad:'',
        provincia: '',
        pais: '',
        telf1: '',
        telf2: '',
        fax: '',
        area: '',
        web: '',
        exCliente: false,
        empleadoTam: {idEmpleado: null, nombre:''},
        tipoCliente: {idTipoCliente: null, nombre:''},
        sector: {idSector: null, nombre:''},
      },
      // TODO: Cambiar value al terminar de refactorizar
      headers: [
        { text: this.$t('lName'), value: 'descripcion', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lCif'), value: 'cif', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lArea'), value: 'area', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lType') + ' ' + this.$t('Cliente'), value: 'tipoCliente.nombre', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lSector'), value: 'subSector.nombre', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lEmpleadoTam'), value: 'empleadoTam.nombre', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],
      defaultItem: {
        idCliente: '',
        nombre: '',
        cif: '',
        direccion: '',
        codigoPostal: '',
        localidad:'',
        provincia: '',
        pais: '',
        telf1: '',
        telf2: '',
        fax: '',
        area: '',
        web: '',
        exCliente: false,
        empleadoTam: {idEmpleado: null, nombre:''},
        tipoCliente: {idTipoCliente: null, nombre:''},
        sector: {idSector: null, nombre:''},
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
    close () {
      this.dialogSave = false
      this.editedItem = Object.assign({}, this.defaultItem)
      this.editedIndex = -1
      this.clearValidations()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.saveCliente()
        this.close()
      }
    },
    retrieveClientes () {
      this.elements = []
      clientesService.getClientes()
          .then((response) => {
            this.elements = response.data
            console.log(this.elements)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    showEmpleadoSelector(){
      this.dialogEmpleadoSelector = true
    },
    hideEmpleadoSelector(){
      this.dialogEmpleadoSelector = false
    },
    retrieveSectores () {
      sectoresService.retrieveSectors(true)
          .then((response) => {
            this.sectores = response.data
            console.log(this.sectores)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    retrieveTiposCliente () {
      tipoclientesService.getAllTipoCliente(true)
          .then((response) => {
            this.tiposCliente = response.data
            console.log(this.tiposCliente)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    dischargeCliente () {
      clientesService.deleteContact(this.editedItem.id)
          .then((response) => {
            this.retrieveClientes()
            this.showSuccessMessage(this.$t('lDeactivateAlert'))
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    saveCliente () {
      if (this.editedItem.idPuesto === -1) {
        clientesService.addContact(this.editedItem)
            .then((response) => {
              this.retrieveClientes()
              this.showSuccessMessage(this.$t('lRegisterAlert'))
            })
            .catch((error) => {
              console.log(error)
              this.showErrorMessage()
            })
      } else {
        clientesService.updateContact(this.editedItem)
            .then((response) => {
              this.retrieveClientes()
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

  },
  computed: {

    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewClient') : this.$t('tEditClient')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.retrieveClientes()
    this.retrieveSectores()
    this.retrieveTiposCliente()
  }
}
</script>

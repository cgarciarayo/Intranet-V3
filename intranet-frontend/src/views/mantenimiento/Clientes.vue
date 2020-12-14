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
            sort-by="idCliente"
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
                        <v-col cols="2">
                          <v-text-field
                              v-model.trim="editedItem.cif"
                              :label="$t('lCif')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="2">
                          <v-checkbox
                              v-model.trim="editedItem.exCliente"
                              :label="$t('lExClient')"
                          ></v-checkbox>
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
                        <v-col cols="3">
                          <!--
                          <v-country-select
                              class = v-select
                              v-model.trim="editedItem.pais"
                              :country="editedItem.pais"
                              :label="$t('lCountry')"
                              countryName="true"
                              :placeholder="$t('lRequiredPlaceholder')"
                          />
                          -->
                        </v-col>
                        <v-col cols="3">
                          <!--
                          <v-region-select
                              className = v-select
                              v-model.trim="editedItem.provincia"
                              :country="editedItem.pais"
                              :region="editedItem.provincia"
                              :label="$t('lProvince')"
                              countryName="true"
                              regionName="true"
                              defaultRegion="Madrid"
                          />
                          -->
                        </v-col>
                        <v-col cols="6">
                          <v-text-field
                              v-model.trim="editedItem.localidad"
                              :label="$t('lCity')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="2">
                          <v-text-field
                              v-model.trim="editedItem.telf1"
                              :label="$t('lPhoneNumber1')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="2">
                          <v-text-field
                              v-model.trim="editedItem.telf2"
                              :label="$t('lPhoneNumber2')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="2">
                          <v-text-field
                              v-model.trim="editedItem.fax"
                              :label="$t('lFaxNumber')"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="6">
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
                              :label="$t('lType') + ' ' + $t('Cliente')"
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
                          <v-text-field
                              v-model="editedItem.empleadoTAM.email"
                              :label="$t('lEmployeeTam')"
                              type="text"
                              readonly
                              append-icon="mdi-briefcase-search"
                              @click="dialogEmpleadoSelector = true"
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
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                @closeDialog="closeEmpleadoSelector"
                class="elevation-2" />
            <!---->
          </template>
          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    :color="'primary'"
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
import empleadoSelector from "@/components/EmpleadoSelector";
import {clientesService} from '@/services/mantenimiento/clientes.service'
import {sectoresService} from '@/services/mantenimiento/sectores.service'
import {tipoclientesService} from '@/services/mantenimiento/tipoClientes.service'
//import {VCountrySelect} from '@timbouc/vuetify-country-region-input'
//import {VRegionSelect} from '@timbouc/vuetify-country-region-input'

export default {
  name: 'clientes',
  components: {
    empleadoSelector,
    //VCountrySelect,
    //VRegionSelect
  },
  data () {
    return {
      elements: [],
      sectores: [],
      tiposCliente: [],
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
        empleadoTAM: {idCiaEmpleado: null, email:''},
        tipoCliente: {idTipoCliente: null, nombre:''},
        sector: {idSector: null, nombre:''},
      },
      defaultItem: {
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
        empleadoTAM: {idCiaEmpleado: null, email:''},
        tipoCliente: {idTipoCliente: null, nombre:''},
        sector: {idSector: null, nombre:''},
      },
      // TODO: Cambiar value al terminar de refactorizar
      headers: [
        { text: this.$t('lCode'), value: 'idCliente', align: 'start', sortable: true, filterable: true, width: '10%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lCif'), value: 'cif', align: 'start', sortable: true, filterable: true, width: '10%' },
        { text: this.$t('lArea'), value: 'area', align: 'start', sortable: true, filterable: true, width: '10%' },
        { text: this.$t('lType') + ' ' + this.$t('Cliente'), value: 'tipoCliente.nombre', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lSector'), value: 'sector.nombre', align: 'start', sortable: true, filterable: true, width: '10%' },
        { text: this.$t('lEmployeeTam'), value: 'empleadoTAM.email', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }
      ],
    }
  },
  methods: {
    addItem () {
      this.editItem(this.editedItem)
    },
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)

      this.editedItem.empleadoTAM = {
        idCiaEmpleado: item.idCiaEmpleado,
        email: item.email
      }

      this.dialogSave = true
    },
    /*
    assignEditedItemFields(item){
      this.editedItem.idCliente = item.idCliente
      this.editedItem.nombre = item.nombre
      this.editedItem.cif = item.cif
      this.editedItem.direccion = item.direccion
      this.editedItem.codigoPostal = item.codigoPostal
      this.editedItem.localidad = item.localidad
      this.editedItem.provincia = item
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
          empleadoTAM: {idCiaEmpleado: null, email:''},
      tipoCliente: {idTipoCliente: null, nombre:''},
      sector: {idSector: null, nombre:''},
    }
    ,
     */
    close () {
      this.dialogSave = false
        this.editedItem = Object.assign({}, this.defaultItem)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeEmpleadoSelector(empleado){
      this.dialogEmpleadoSelector = false
      this.editedItem.empleadoTAM = empleado[0];
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.saveCliente()
        this.close()
      }
    },
    retrieveClientes () {
      this.elements = []
      clientesService.getAllClientes()
          .then((response) => {
            this.elements = response.data
            console.log(response.data)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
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

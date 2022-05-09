<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4" color="background2">
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              class="text-field-class mr-6"
              outlined
              v-model="userTextFilter"

              append-icon="mdi-magnify"
              :label="$t('lClientFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-btn
              color="primary"
              right
              hide-details
              @click="addItem()"
          >{{ $t('bAdd') }}
          </v-btn>
        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
            :headers="headers"
            :items="elements"
            :search="userTextFilter"
            sort-by="idCliente"
            :footer-props="footerProps"
            :options.sync="pageOptions"
            :server-items-length="pageOptions.totalItems"
            :loading="loading"
            :loading-text="$t('lLoading')"
            :no-reults="this.elements.length===0"
            :no-data-text="this.$t('tNoDataAvailable')"
            @update:page="this.retrieveClientes"


        >
          <!-- Carga de dialog para alta y edición, con texto título y botón personalizado según acción de carga -->
          <template v-slot:top>
            <v-dialog v-model="dialogSave" persistent max-width="80%">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row>
                        <v-col cols="12" sm="8">
                          <v-text-field
                              class="text-field-class"
                              outlined :placeholder="$t('lRequiredPlaceholder')"
                              v-model.trim="editedItem.nombre"
                              :label="$t('lName')"
                              :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLength100]"
                              type="text"
                              append-icon="mdi-account-outline"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="6" sm="2">
                          <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedItem.cif"
                              :rules="[rules.validations.cif]"
                              :label="$t('lCif')"
                              append-icon="mdi-smart-card-outline"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="6" sm="2">
                          <v-checkbox v-model.trim="editedItem.exCliente" :label="$t('lExClient')" class="my-0"
                          ></v-checkbox>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="12" sm="6">
                          <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedItem.direccion"
                              :rules="[rules.maxLength100]"
                              :label="$t('lAddress')"
                              append-icon="mdi-map-marker-outline"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="12" sm="3">
                          <v-autocomplete
                              class="text-field-class"
                              outlined
                              item-text="nombre"
                              v-model="editedItem.pais"
                              :items="paises"
                              :label="$t('lCountry')"
                              append-icon="mdi-map-marker-outline"
                              @change="editedItem.pais.idPais !== 79 ? editedItem.provincia = null: editedItem.provincia"
                              return-object
                          ></v-autocomplete>
                        </v-col>
                        <v-col cols="12" sm="3">
                          <v-autocomplete
                              class="text-field-class"
                              outlined
                              item-text="nombre"
                              v-model="editedItem.provincia"
                              :items="provincias"
                              :label="$t('lProvince')"
                              append-icon="mdi-map-marker-outline"
                              :disabled="editedItem.pais == null || editedItem.pais.idPais !== 79"
                              return-object
                          ></v-autocomplete>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="12" sm="3">
                          <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedItem.codigoPostal"
                              :rules="[rules.validations.alphanumeric, rules.maxLength5]"
                              :label="$t('lPostalCode')"
                              append-icon="mdi-mailbox-up-outline"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="12" sm="3">
                          <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedItem.localidad"
                              :rules="[rules.maxLength30]"
                              :label="$t('lCity')"
                              append-icon="mdi-map-marker-outline"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="12" sm="3">
                          <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedItem.telefono1"
                              :rules="[rules.validations.phoneNumber]"
                              :label="$t('lPhoneNumber1')"
                              append-icon="mdi-phone-outline"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="12" sm="3">
                          <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedItem.telefono2"
                              :rules="[rules.validations.phoneNumber]"
                              :label="$t('lPhoneNumber2')"
                              append-icon="mdi-phone-outline"
                              type="text"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="12" sm="3">
                          <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedItem.fax"
                              :rules="[rules.validations.phoneNumber]"
                              :label="$t('lFaxNumber')"
                              append-icon="mdi-fax"
                              type="text"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="12" sm="3">
                          <v-autocomplete
                              class="text-field-class"
                              outlined
                              item-text="nombre"
                              v-model="editedItem.tipoCliente"
                              :items="tiposCliente"
                              :label="$t('lType') + ' ' + $t('lClient')"
                              return-object
                          ></v-autocomplete>
                        </v-col>
                        <v-col cols="12" sm="3">
                          <v-autocomplete
                              class="text-field-class"
                              outlined
                              item-text="nombre"
                              v-model="editedItem.sector"
                              :items="sectores"
                              :label="$t('lSector')"
                              return-object
                          ></v-autocomplete>
                        </v-col>
                        <v-col cols="12" sm="3">
                          <v-text-field
                              class="text-field-class"
                              outlined
                              :value="editedItem.empleadoTAM !== null ?
                                      editedItem.empleadoTAM.idCiaEmpleado + ' - ' +
                                      editedItem.empleadoTAM.nombre + ' ' +
                                      editedItem.empleadoTAM.primerApellido + ' ' +
                                      editedItem.empleadoTAM.segundoApellido
                                    : ''"
                              :label="$t('lEmployeeTamSdm')"
                              type="text"
                              readonly
                              append-icon="mdi-account-outline"
                              @click="dialogEmpleadoByPuestoSelector = true"
                          >
                          </v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="12">
                          <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedItem.web"
                              :rules="[rules.validations.web]"
                              :label="$t('lWeb')"
                              append-icon="mdi-web"
                              type="text"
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
            <!-- Dialog de seleccion de empleadoTAM/SDM-->
            <empleado-by-puesto-selector
                :dialogEmpleadoByPuestoSelector.sync="dialogEmpleadoByPuestoSelector"
                :empleadoSelected.sync="editedItem.empleadoTAM"
                :singleSelection="true"
                @cancel="cancelEmpleadoSelector"
                @save="saveEmpleadoSelector"
                class="elevation-2"
            />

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

          <!-- template para mostrar empleado TAM con formato [idCiaEmpleado] - [nombre] [apellido1] [segundoApellido]-->
          <template v-slot:[`item.empleadoTAM`]="{item}">
              {{item.empleadoTAM !== null ?
                item.empleadoTAM.idCiaEmpleado + ' - ' +
                item.empleadoTAM.nombre + ' ' +
                item.empleadoTAM.primerApellido + ' ' +
                item.empleadoTAM.segundoApellido
                : ''}}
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
import empleadoByPuestoSelector from "@/components/EmpleadoByPuestoSelector"
import {clientesService} from '@/services/mantenimiento/clientes.service'
import {sectoresService} from '@/services/mantenimiento/sectores.service'
import {tipoclientesService} from '@/services/mantenimiento/tipoClientes.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service";
import {gestionarErrores, gestionarAvisos} from '@/mixins/gestionAvisos.js'

const originView = 'selectorEmpleadosByPuesto'


export default {
  name: 'clientes',
  components: {
    empleadoByPuestoSelector,
  },


  data() {
    return {
      elements: [],
      sectores: [],
      tiposCliente: [],
      paises: [],
      pageOptions: {
        page:1,
        itemsPerPage:10,
        totalItems:0,
        sortBy:['idCliente'],
        sortDesc:[false],
        sorting: 'idCliente' + ',' + 'asc'

      },
      provincias: [],
      dialogSave: false,
      dialogEmpleadoByPuestoSelector: false,
      userTextFilter: '',
      addButtonColor: this.$vuetify.theme.themes.light.primary,
      rules: {
        validations: validations,

        maxLength100: value => {
          return (!value || (value) && (value.trim().length <= 100)) || this.$t('lMaxLengthDefault')
        },
        maxLength30: value => {
          return (!value || (value) && (value.trim().length <= 30)) || this.$t('lMaxLengthDefault')
        },
        maxLength5: value => {
          return (!value || (value) && (value.trim().length <= 5)) || this.$t('lMaxLengthDefault')
        },

      },
      loading: false,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value:-1}],

      },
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
        {text: this.$t('lCode'), value: 'idCliente', align: 'start', sortable: true, filterable: true, width: '10%'},
        {text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '20%'},
        {text: this.$t('lCif'), value: 'cif', align: 'start', sortable: true, filterable: true, width: '10%'},
        {text: this.$t('lType') + ' ' + this.$t('lClient'), value: 'tipoCliente.nombre', align: 'start', sortable: true, filterable: true, width: '15%'},
        {text: this.$t('lSector'),value: 'sector.nombre', align: 'start', sortable: true, filterable: true, width: '10%'},
        {text: this.$t('lEmployeeTamSdm'), value: 'empleadoTAM', align: 'start', sortable: false, filterable: false, width: '20%'},
        {text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '5%'}
      ],
      empleados: [],
      selectedEmpleado: [{}],
      defaultEmpleado: [{}],
      afterSelectionEmpleado: [{}],
    }
  },
  methods: {
    addItem() {
      this.editItem(this.editedItem)
    },
    editItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogSave = true
    },
    close() {
      this.dialogSave = false
      this.editedItem = Object.assign({}, this.defaultItem)
      this.editedIndex = -1
      this.clearValidations()
    },
    cancelEmpleadoSelector() {
      this.dialogEmpleadoByPuestoSelector = false
    },
    saveEmpleadoSelector(empleado) {
      this.dialogEmpleadoByPuestoSelector = false
      empleado != null ?
          this.editedItem.empleadoTAM = empleado :
          this.editedItem.empleadoTAM = null
    },
    saveItemConfirm() {
      if (this.validate()) {
        this.saveCliente()
        this.close()
      }
    },
    retrieveClientes() {
      this.elements = []
      this.loading =true
      clientesService.getClientsPageable(this.userTextFilter,this.pageOptions)
            .then((response) => {
              this.elements = response.data.content
              this.pageOptions.totalItems=response.data.totalElements
              this.footerProps["items-per-page-options"][3].value= this.pageOptions.totalItems
              this.loading=false

            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })

    },
    retrieveSectores() {
      sectoresService.retrieveSectors(true)
          .then((response) => {
            this.sectores = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    retrieveTiposCliente() {
      tipoclientesService.getAllTipoCliente(true)
          .then((response) => {
            this.tiposCliente = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    retrieveUbicaciones() {
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    saveCliente() {
      if (this.editedItem.idCliente === -1) {
        clientesService.createCliente(this.editedItem)
            .then(() => {
              this.retrieveClientes()
              gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      } else {
        clientesService.updateCliente(this.editedItem)
            .then(() => {
              this.retrieveClientes()
              gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      }
    },

    validate() {
      return this.$refs.form.validate()
    },
    clearValidations() {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
    },
    mensaje(){
      console.log('in')
    },
    mensaje2(){
      console.log('out')
    },

  },

  computed: {

    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewClient') : this.$t('tEditClient')
    },
    pageTitle () {
      return this.$route.meta.title
    },
  },

  watch:{

    userTextFilter: {
      handler(){
        this.retrieveClientes()
      },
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


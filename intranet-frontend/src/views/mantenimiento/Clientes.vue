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
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="900px">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-8">
          <v-row><h3 class="ml-4 mb-4 mt-2">{{ itemDialogTitle }}</h3></v-row>
          <div class="py-4 ml-2">
            <v-container>
              <v-row>
                <v-col cols="12" sm="6">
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
                <v-col cols="6" sm="3">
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
                <v-col cols="6" sm="3">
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
                      :rules="[rules.validations.numeric, rules.maxLength5]"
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
          </div>
            <v-row class="justify-start">
              <v-col cols="auto">
                <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="close">{{ $t('bCancel') }}</v-btn>
              </v-col>
            </v-row>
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
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="filteredElements"
                                   :call-edit="editItem"
                                   :total-pages="totalPages"
                                   :total-items="totalItems"
                                    @updateData="retrieveClientes"
    ></ComponenteTablaPaginacionBack>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import empleadoByPuestoSelector from "@/components/Selectores/EmpleadoByPuestoSelector"
import {clientesService} from '@/services/mantenimiento/clientes.service'
import {sectoresService} from '@/services/mantenimiento/sectores.service'
import {tipoclientesService} from '@/services/mantenimiento/tipoClientes.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import dialogAvisos from "@/components/Avisos/Dialog";

const originView = 'selectorEmpleadosByPuesto'


export default {
  name: 'clientes',
  components: {
    empleadoByPuestoSelector,
    ComponenteCabecera,
    ComponenteTablaPaginacionBack,
    dialogAvisos
  },


  data() {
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

      elements: [],
      sectores: [],
      tiposCliente: [],
      paises: [],
      totalPages: 0,
      totalItems: 0,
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
      this.editedItem.empleadoTAM = empleado != null ? empleado : null
    },
    saveItemConfirm() {
      if (this.validate()) {
        this.saveCliente()
        this.close()
      }
    },
    retrieveClientes(options) {
      if(options === undefined){
        options ={
          page:1,
          itemsPerPage:10,
          sorting: 'idCliente' + ',' + 'asc',
          userTextFilter:this.userTextFilter,
        }
      }
      this.elements = []
      this.loading = true
      clientesService.getClientsPageable(this.userTextFilter,options)
            .then((response) => {
              this.elements = response.data.content
              this.totalPages = response.data.totalPages
              this.totalItems = response.data.totalElements
              this.loading = false

            })
            .catch((error) => {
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
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    saveCliente() {
      if (this.editedItem.idCliente === -1) {
        clientesService.createCliente(this.editedItem)
            .then(() => {
              this.retrieveClientes()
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
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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


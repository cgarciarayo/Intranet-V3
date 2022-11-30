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
        :persistent="isPersistent">
    </dialog-avisos>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"/>
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="getEU"
                         :add-function="addItem">
    </componente-cabecera>
    <!-- <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="500px">
          <v-form ref="form">
            <v-card tile color="background3" class="pa-10">
              <v-row class="pb-4">
                <h3 class="ml-3">{{ itemDialogTitle }}</h3>
              </v-row>
              <v-row>
                <v-col cols="12" md="12">
                  <v-text-field
                    outlined
                    class="text-field-class"
                    append-icon="mdi-text"
                    v-model.trim="editedItem.nombre"
                    :rules="[rules.validations.required, rules.validations.notEmptyText, 
                    rules.maxLengthName, rules.validations.noOnlySpecialCharacters,
                    rules.validations.noOnlynumber]"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :label="$t('lName')"
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row>
                <v-col
                  cols="12"
                  md="12"
                >
                  <v-autocomplete
                      outlined
                      class="text-field-class"
                    :items="directores"
                    :rules="[rules.validations.required]"
                    item-value="idCiaEmpleado"
                    append-icon="mdi-account-tie-outline"
                    v-model.number="editedItem.idCiaDirector"
                    :item-text="item => item.idCiaEmpleado +' - '+ item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                    :label="$t('lDirector')"
                    :placeholder="directorPlaceholder"
                  ></v-autocomplete>
                </v-col>
              </v-row>
              <v-row>
                <v-col
                  cols="12"
                  md="12"
                >
                  <v-autocomplete
                      outlined
                      class="text-field-class"
                    :items="productManagers"
                    item-value="idCiaEmpleado"
                    append-icon="mdi-account-tie-outline"
                    v-model.number="editedItem.idCiaPM"
                    :item-text="item => item.idCiaEmpleado +' - '+ item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                    :label="$t('lProductManager')"
                    :placeholder="pmPlaceholder"
                  ></v-autocomplete>
                </v-col>
              </v-row>
              <v-row class="justify-start">
                  <v-btn class="mr-5 ml-3" color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                  <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="close">{{ $t('bCancel') }}</v-btn>
              </v-row>
            </v-card>
          </v-form>
        </v-dialog> -->
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho" 
                        :cerrar="close" 
                        :dialogo="dialogSave"
                        :directores="directores"
                        :directorPlaceholder="directorPlaceholder"
                        :itemPorDefecto="defaultUE"
                        :flagPuestos="true"
                        @guardarDatos="saveItemConfirm"
                        :productManagers="productManagers" 
                        :pmPlaceholder="pmPlaceholder"
                        :titulo="itemDialogTitle">
    </componente-dialogo>
    <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem"></componente-tabla>

  </div>
</template>

<script>
import { unidadesEjecucionService } from '@/services/mantenimiento/unidadEjecucion.service'
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import validations from '@/mixins/validations'
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';

export default {
  components:{
    componenteTabla,
    ComponenteCabecera,
    ComponenteDialogo,
    LoadSpinner,
    dialogAvisos
  },
  data () {
    return {
      //LoadSpinner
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

      filterActive: true,
      elements: [],
      ancho: '500px',
      emptyPM: {
        idCiaPM: -1,
        nombre: '',
        primerApellido: '',
        segundoApellido: ''
      },
      directores: [],
      productManagers: [],
      search: '',
      dialogSave: false,
      rules: {
        validations: validations,
        maxLengthName: value => {
          return ((value) && (value.trim().length <= 60)) || this.$t('lMaxLengthDefault')
        },
         
      },
      editedIndex: -1,
      editedItem: {
        idUnidadEjecucion: -1,
        nombre: null,
        idCiaDirector: null,
        idCiaPM: null
      },
      defaultUE: {
        idUnidadEjecucion: -1,
        nombre: null,
        fechaBaja: null,
        idCiaDirector: null,
        idCiaPM: null
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100 ,class: "headerTableColor"},
        { text: this.$t('lDirector'), value: 'empleadoDirector', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, filterable: true ,class: "headerTableColor"},
        { text: this.$t('lProductManager'), value: 'empleadoPM', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, filterable: false ,class: "headerTableColor"},
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' ,class: "headerTableColor"}
      ]
    }
  },
  mounted () {
    this.getEU()
    this.getEmpleadosPM()
    this.getDirectores()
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
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.gestionAvisos('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'),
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
      this.editedItem = Object.assign({}, this.defaultUE)
      this.editedIndex = -1
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultUE)
      this.editedIndex = -1
    },
    deleteItemConfirm () {
      this.deleteEU()
      this.closeDelete()
    },
    saveItemConfirm (editedItem) {
      this.saveEU(editedItem)
      this.close()
    },
    deleteEU () {
      unidadesEjecucionService.deleteEU(this.editedItem.idUnidadEjecucion)
        .then(() => {
          this.getEU()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lDeactivateAlert'))

        })
        .catch(() => {
          this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    saveEU (editedItem) {
      this.editedItem = editedItem
      if (this.editedItem.idUnidadEjecucion === -1) {
        unidadesEjecucionService.addEU(this.editedItem)
          .then(() => {
            this.getEU()
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
      } else {
        unidadesEjecucionService.updateEU(this.editedItem)
          .then(() => {
            this.getEU()
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
      }
    },
    getEU () {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      this.elements = []
      this.filterActive = this.$refs.componenteCabecera.filterActive
      unidadesEjecucionService.getEU(this.filterActive)
        .then((response) => {
          this.elements = response.data
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
            this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    getEmpleadosPM () {
      let idPuestoPM = 12
      empleadosService.getEmployeesByIdPuesto(idPuestoPM)
        .then((response) => {
          this.productManagers = response.data
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
            this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    getDirectores () {
      let idRolDirector = 4
      empleadosService.getEmployeesByIdRol(idRolDirector)
        .then((response) => {
          this.dialogLoadSpinner = false
          this.directores = response.data
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
          this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewEU') : this.$t('tEditEU')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    directorPlaceholder () {
      if (this.editedItem.idCiaDirector && this.editedItem.empleadoDirector) {
        return this.editedItem.empleadoDirector.nombre + ' ' + this.editedItem.empleadoDirector.primerApellido + ' ' + this.editedItem.empleadoDirector.segundoApellido
      }
      return this.$t('lRequiredPlaceholder')
    },
    pmPlaceholder () {
      if (this.editedItem.idCiaPM && this.editedItem.empleadoPM) {
        return this.editedItem.empleadoPM.nombre + ' ' + this.editedItem.empleadoPM.primerApellido + ' ' + this.editedItem.empleadoPM.segundoApellido
      }
      return null
    },
    filteredElements(){
      return this.elements.filter((element) => {
          let toSearch = element.nombre
          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')
        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  }
}
</script>

<style>
tbody tr:nth-of-type(odd) {
  background-color: rgba(0, 0, 0, .03) !important;
}

.v-data-table > .v-data-table__wrapper > table > thead > tr > th
{

  font-size: 18px !important;
}


:focus {
  outline: none;
}

</style>

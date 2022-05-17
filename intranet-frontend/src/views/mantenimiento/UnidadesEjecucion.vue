<template>
  <div>
    <v-card elevation="0" color="background3" class="rounded-xl">
        <v-row class=" px-10">
          <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
        </v-row>
      <v-row class="mb-5 px-10" justify="center">
        <v-text-field v-model="search" outlined
                      class="text-field-class mr-6" append-icon="mdi-magnify"
                      :label="$t('lFilter')">
        </v-text-field>
        <v-checkbox v-model="filterActive" class="mb-4 mt-0" :label="$t('lSeeActive')" @change="toggleFilterCheckbox">
        </v-checkbox>
        <v-spacer></v-spacer>
        <v-spacer></v-spacer>
        <v-btn right color="primary" @click="addItem()">{{ $t('bAdd') }}</v-btn>
      </v-row>
    </v-card>

        <v-dialog v-model="dialogSave" persistent max-width="35%">
          <v-form ref="form">
            <v-card tile>
              <v-card-title>
                <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
              <v-card-text>
                <v-container>
                <v-row justify="space-between">
                    <v-col
                      cols="12"
                      md="12"
                    >
                      <v-text-field
                          outlined
                          class="text-field-class"
                        v-model.trim="editedItem.nombre"
                        :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        :label="$t('lName')"
                      ></v-text-field>
                    </v-col>
                </v-row>
                <v-row justify="space-between">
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
                        v-model.number="editedItem.idCiaDirector"
                        :item-text="item => item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                        :label="$t('lDirector')"
                        :placeholder="directorPlaceholder"
                      ></v-autocomplete>
                      {{editedItem.idCiaDirector}}
                    </v-col>
                </v-row>
                <v-row justify="space-between">
                    <v-col
                      cols="12"
                      md="12"
                    >
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                        :items="productManagers"
                        item-value="idCiaEmpleado"
                        v-model.number="editedItem.idCiaPM"
                        :item-text="item => item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                        :label="$t('lProductManager')"
                        :placeholder="pmPlaceholder"
                      ></v-autocomplete>
                      {{editedItem.idCiaPM}}
                    </v-col>
                </v-row>
                </v-container>
              </v-card-text>

              <v-card-actions>
                <v-row class="d-flex flex-row justify-end mr-6 mb-3">
                  <v-btn color="secondary" @click="close" class="mr-3">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                </v-row>
              </v-card-actions>
            </v-card>
          </v-form>

        </v-dialog>
      <componente-tabla :elements="elements" :headers="headers" :call-edit="editItem"
      :call-delete="deleteItem" :search="search"></componente-tabla>
  </div>
</template>

<script>
import { unidadesEjecucionService } from '@/services/mantenimiento/unidadEjecucion.service'
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import validations from '@/mixins/validations'
import {gestionarErrores, gestionarAvisos,mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";

export default {
  components:{
    componenteTabla
  },
  data () {
    return {
      filterActive: true,
      elements: [],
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
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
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
        { text: this.$t('lName'), value: 'nombre', align: 'start', width: '30%' },
        { text: this.$t('lDirector'), value: 'idCiaDirector', align: 'start', filterable: true, width: '30%' },
        { text: this.$t('lProductManager'), value: 'idCiaPM', align: 'start', sortable: false, filterable: false, width: '30%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ]
    }
  },
  mounted () {
    this.getEU(this.filterActive)
    this.getEmpleadosPM()
    this.getDirectores()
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
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'),
          this.$t('bCancel').toUpperCase(),this.$t('bDeactivate').toUpperCase()).then((result) => {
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
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultUE)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteEU()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.saveEU()
        this.close()
      }
    },
    deleteEU () {
      unidadesEjecucionService.deleteEU(this.editedItem.idUnidadEjecucion)
        .then(() => {
          this.getEU(this.filterActive)
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lDeactivateAlert'))

        })
        .catch(() => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    saveEU () {
      if (this.editedItem.idUnidadEjecucion === -1) {
        unidadesEjecucionService.addEU(this.editedItem)
          .then(() => {
            this.getEU(this.filterActive)
            gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'))
          })
          .catch(() => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      } else {
        unidadesEjecucionService.updateEU(this.editedItem)
          .then(() => {
            this.getEU(this.filterActive)
            gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
          })
          .catch(() => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
    getEU (filteredActive) {
      this.elements = []
      unidadesEjecucionService.getEU(filteredActive)
        .then((response) => {
          this.elements = response.data
        })
    },
    getEmpleadosPM () {
      let idPuestoPM = 12
      empleadosService.getEmployeesByIdPuesto(idPuestoPM)
        .then((response) => {
          this.productManagers = response.data
          this.productManagers.unshift(this.emptyPM)
        })
    },
    getDirectores () {
      let idRolDirector = 4
      empleadosService.getEmployeesByIdRol(idRolDirector)
        .then((response) => {
          this.directores = response.data
        })
    },
    toggleFilterCheckbox () {
      this.getEU(this.filterActive)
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
    }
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

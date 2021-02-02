<template>
  <div>
    <div  class="titlefont mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="filtro ma-5" >
      <v-card tile elevation="4">
        <v-card-title>
          <v-text-field
            v-model="search"
            class="mr-6"
            append-icon="mdi-magnify"
            :label="$t('lFilter')"
            single-line
            hide-details
          ></v-text-field>
          <v-checkbox
            v-model="filterActive"
            hide-details
            color="#026fc1"
            :label="$t('lSeeActive')"
            @change="toggleFilterCheckbox"
          ></v-checkbox>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-btn class="white--text"
            right
            hide-details
            color="#026fc1"
            @click="addItem()"
          >{{ $t('bAdd') }}
          </v-btn>
        </v-card-title>
        <v-data-table
          :headers="headers"
          :items="elements"
          :search="search"
          :loading="this.elements.length === 0?true:false"
          :loading-text="$t('lLoading')"
          sort-by="nombre"
          :footer-props="footerProps"
        >
          <template v-slot:[`item.idCiaDirector`]="{ item }">
            <template v-if="item.empleadoDirector">
              {{item.empleadoDirector.idCiaEmpleado}} - {{item.empleadoDirector.nombre}} {{item.empleadoDirector.primerApellido}} {{item.empleadoDirector.segundoApellido}}
            </template>
            <template v-else>
              -
            </template>
          </template>

          <template v-slot:[`item.idCiaPM`]="{ item }">
            <template v-if="item.empleadoPM">
              {{item.empleadoPM.idCiaEmpleado}} - {{item.empleadoPM.nombre}} {{item.empleadoPM.primerApellido}} {{item.empleadoPM.segundoApellido}}
            </template>
            <template v-else>
              -
            </template>
          </template>

          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                  :color="item.fechaBaja? 'secondary':'#026fc1'"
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

          <!-- Personalización de footer de tabla para locale -->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
        <v-dialog v-model="dialogSave" persistent max-width="500px">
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
                        v-model.trim="editedItem.nombre"
                        :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        :label="$t('lExecutionUnit')"
                      ></v-text-field>
                    </v-col>
                </v-row>
                <v-row justify="space-between">
                    <v-col
                      cols="12"
                      md="12"
                    >
                      <v-autocomplete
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
                <v-spacer></v-spacer>
                  <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
                  <v-btn class="white--text"  color="#026fc1" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                <v-spacer></v-spacer>
              </v-card-actions>
            </v-card>
          </v-form>

        </v-dialog>
      </v-card>
    </div>
  </div>
</template>

<script>
import { unidadesEjecucionService } from '@/services/mantenimiento/unidadEjecucion.service'
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import validations from '@/mixins/validations'

export default {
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
      console.log(this.directores)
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
      console.log(this.editedItem)
      this.deleteEU()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        console.log(this.editedItem)
        this.saveEU()
        this.close()
      }
    },
    deleteEU () {
      unidadesEjecucionService.deleteEU(this.editedItem.idUnidadEjecucion)
        .then((response) => {
          console.log(response)
          this.getEU(this.filterActive)
          this.showSuccessMessage(this.$t('lDeactivateAlert'))
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
        })
    },
    saveEU () {
      if (this.editedItem.idUnidadEjecucion === -1) {
        console.log('new EU')
        console.log(this.editedItem.idUnidadEjecucion)
        unidadesEjecucionService.addEU(this.editedItem)
          .then((response) => {
            console.log(response)
            this.getEU(this.filterActive)
            this.showSuccessMessage(this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
      } else {
        console.log('update EU')
        console.log(this.editedItem.idUnidadEjecucion)
        console.log(this.editedItem)
        unidadesEjecucionService.updateEU(this.editedItem)
          .then((response) => {
            console.log(response)
            this.getEU(this.filterActive)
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
    getEU (filteredActive) {
      console.log('Llamada a getEU')
      this.elements = []
      unidadesEjecucionService.getEU(filteredActive)
        .then((response) => {
          console.log('Respuesta de getEU')
          console.log(response)
          this.elements = response.data
        })
        .catch((error) => {
          console.log(error)
        })
    },
    getEmpleadosPM () {
      console.log('Llamada a getEmpleadosPM')
      let idPuestoPM = 12
      empleadosService.getEmployeesByIdPuesto(idPuestoPM)
        .then((response) => {
          console.log('Respuesta de getEmpleadosPM')
          console.log(response)
          this.productManagers = response.data
          this.productManagers.unshift(this.emptyPM)
          console.log(this.productManagers)
        })
        .catch((error) => {
          console.log(error)
        })
    },
    getDirectores () {
      console.log('Llamada a getDirectores')
      let idRolDirector = 4
      empleadosService.getEmployeesByIdRol(idRolDirector)
        .then((response) => {
          console.log('Respuesta de getDirectores')
          console.log(response)
          this.directores = response.data
          console.log(this.directores)
        })
        .catch((error) => {
          console.log(error)
        })
    },
    toggleFilterCheckbox () {
      this.getEU(this.filterActive)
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
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewEU') : this.$t('tEditEU')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    directorPlaceholder () {
      console.log(this.editedItem)
      if (this.editedItem.idCiaDirector && this.editedItem.empleadoDirector) {
        return this.editedItem.empleadoDirector.nombre + ' ' + this.editedItem.empleadoDirector.primerApellido + ' ' + this.editedItem.empleadoDirector.segundoApellido
      }
      return this.$t('lRequiredPlaceholder')
    },
    pmPlaceholder () {
      console.log(this.editedItem)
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
.titlefont{
  font-family: 'Montserrat';
  font-size: 24px !important;
  font-weight: 400;
}

.filtro {
  font-family:'Montserrat' !important;
  font-size: 15px !important;
}

#swal2-content{
  font-family: 'Roboto', sans-serif !important;
  font-size: 14px !important;
}

.swal2-cancel{
  border-radius: 2px;
  font-size: 14px;
  padding: 7px 19px;
  text-shadow: 0px -1px 0px rgba(0, 0, 0, .03);
}

.swal2-confirm{
  border-radius: 2px;
  font-size: 14px;
  padding: 7px 19px;
  text-shadow: 0px -1px 0px rgba(0, 0, 0, .03);
}

button.swal2-confirm{
  color: #FFFFFF;
  font-family: 'Roboto', sans-serif !important;
  background-color: #dc3545;
  border-color: #dc3545 !important;
  margin: 0px 0px 0px 8px;
}

button.swal2-cancel{
  color: #FFFFFF;
  font-family: 'Roboto', sans-serif !important;
  background-color: #424242;
  border-color: #424242 !important;
}

:focus {
  outline: none;
}

</style>

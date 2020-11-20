<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4">
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lExecutionUnitFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-checkbox
              v-model="filterActive"
              hide-details
              :label="$t('lSeeActive')"
              @change="toggleFilterCheckbox"
          ></v-checkbox>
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
            {{item.empleadoDirector.idEmpleadoCia}} - {{item.empleadoDirector.nombre}} {{item.empleadoDirector.primerApellido}} {{item.empleadoDirector.segundoApellido}}
          </template>

          <template v-slot:[`item.idCiaPM`]="{ item }">
            {{item.empleadoPM.idEmpleadoCia}} - {{item.empleadoPM.nombre}} {{item.empleadoPM.primerApellido}} {{item.empleadoPM.segundoApellido}}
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
                          :rules="[rules.required,rules.notEmptyText]"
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
                      <v-select
                          :items="directores"
                          :rules="[rules.required]"
                          item-value="idEmpleadoCia"
                          v-model.number="editedItem.idCiaDirector"
                          :item-text="item => item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                          :label="$t('lDirector')"
                          :placeholder="directorPlaceholder"
                      ></v-select>
                      {{editedItem.idCiaDirector}}
                    </v-col>
                  </v-row>
                  <v-row justify="space-between">
                    <v-col
                        cols="12"
                        md="12"
                    >
                      <v-select
                          :items="productManagers"
                          item-value="idEmpleadoCia"
                          v-model.number="editedItem.idCiaPM"
                          :item-text="item => item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                          :label="$t('lProductManager')"
                          :placeholder="pmPlaceholder"
                      ></v-select>
                      {{editedItem.idCiaPM}}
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
      </v-card>
    </div>
  </div>
</template>

<script>
import { unidadesEjecucionService } from '@/services/unidadEjecucion.service'
import { empleadosService } from '@/services/empleados.service'
import validations from '@/mixins/validations'

export default {
  data() {
    return {
      filterActive: true,
      elements: [],
      dialogSave: false,
      search: '',
      rules: validations,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: '-1'}]
      },
      editedIndex: -1,
      editedItem: {
        idValores: -1,
        descripcion: null,
        tipo: 0,
        clave: null,
        valor: 0,
        idCiaUsuarioAlta: null,
      },
      headers: [
        {text: this.$t('lType'), value: 'tipo', align: 'start', width: '30%'},
        {text: this.$t('lDescripcion'), value: 'descripcion', align: 'start', width: '40%'},
        {text: this.$t('lKey'), value: 'clave', align: 'start', filterable: true, width: '30%'},
        {text: this.$t('lValue'), value: 'valor', align: 'start', sortable: false, filterable: false, width: '30%'},
        {text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%'}
      ],
      defaultUE: {
        idValores: -1,
        descripcion: null,
        tipo: 0,
        clave: null,
        valor: 0,
        fechaBaja: null,
        fechaAlta: 0,
        fechaModificacion: 0,
        idCiaUsuarioAlta: null
      },

    }
  },
  mounted() {
    this.getValores()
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
    deleteItem(item) {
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
    close() {
      this.dialogSave = false
      this.editedItem = Object.assign({}, this.defaultValor)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete() {
      this.editedItem = Object.assign({}, this.defaultValor)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm() {
      this.deleteValue()
      this.closeDelete()
    },
    saveItemConfirm() {
      if (this.validate()) {
        this.sendValue()
        this.close()
      }
    },
    deleteValue() {
      unidadesEjecucionService.deleteEU(this.editedItem.id)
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
    saveValue() {
      if (this.editedItem.id === -1) {
        console.log('new EU')
        console.log(this.editedItem.id)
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
        console.log(this.editedItem.id)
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
    validate() {
      return this.$refs.form.validate()
    },
    clearValidations() {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
    },
    getValue(filteredActive) {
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
    toggleFilterCheckbox() {
      this.getValue(this.filterActive)
    },
    showErrorMessage() {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    showSuccessMessage(message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewValue') : this.$t('tEditValue')
    },
    pageTitle() {
      return this.$route.meta.title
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

#swal2-title {
  font-family: 'Roboto', sans-serif !important;
  font-size: 24px !important;
  font-weight: 400;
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


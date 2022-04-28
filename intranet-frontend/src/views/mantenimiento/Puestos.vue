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
              outlined
              class="text-field-class mr-6"
            v-model="search"
            append-icon="mdi-magnify"
            :label="$t('lFilter')"
            single-line
            hide-details
          ></v-text-field>
          <v-checkbox
            v-model="filterActive"
            class="mb-4"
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

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
          :headers="headers"
          :items="elements"
          :search="search"
          :loading="this.elements.length === 0?true:false"
          :loading-text="$t('lLoading')"
          sort-by="nombre"
          :footer-props="footerProps"
        >
          <template v-slot:[`item.conRentabilidad`]="{ item }">
            <span>
               <v-icon color="green" v-if="item.conRentabilidad === true">mdi-check-circle-outline</v-icon>
            </span>
          </template>

          <!-- Carga de dialog para alta y edición, con texto título y botón personalizado según acción de carga -->
          <template v-slot:top>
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
                                outlined
                                class="text-field-class"
                              v-model.trim="editedItem.nombre"
                              :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lPosition')"
                            ></v-text-field>
                          </v-col>

                          <v-col
                              cols="12"
                              md="12"
                          >
                            <v-text-field
                                outlined
                                class="text-field-class"
                                v-model.number="editedItem.costeHora"
                                :rules="[(editedItem.conRentabilidad === false) || rules.validations.required, rules.validations.noNegativeValue ]"
                                :label="$t('lCostpHour')"
                            ></v-text-field>
                          </v-col>

                          <v-col cols="auto">
                            <v-checkbox
                                v-model="editedItem.conRentabilidad"
                                :label="$t('lWithProfitability')"
                                append-icon="mdi-clipboard-text-outline"
                            >
                            </v-checkbox>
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

          <!-- Personalización de footer de tabla para locale -->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
      </v-card>
    </div>
  </div>
</template>

<script>
import { puestosService } from '@/services/mantenimiento/puestos.service'
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";


export default {
  data () {
    return {
      filterActive: true,
      profitUpdate: false,
      conRentabilidad: false,
      elements: [],
      employees: [],
      dialogSave: false,
      search: '',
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
        costeHora: null,
        nombre: '',
        conRentabilidad: false,
        idPuesto: -1,
        idCiaUsuarioAlta: ''
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'start', width: '30%' },
        { text: this.$t('lWithProfitability'), value: 'conRentabilidad', align: 'center', width: '30%', type: 'checkbox'},
        { text: this.$t('lCostpHour'), value: 'costeHora', align: 'center', sortable: false, filterable: false, width: '30%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '20%' }
      ],
      defaultPosition: {
        costeHora: null,
        nombre: '',
        conRentabilidad: false,
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idPuesto: -1,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: '',
        profitUpdate: false,
      }
    }
  },
  methods: {
    addItem () {
      this.editItem(this.editedItem)
    },
    editItem (item) {

      if(item.conRentabilidad){
        this.profitUpdate = true
      }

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
      this.editedItem = Object.assign({}, this.defaultPosition)
      this.editedIndex = -1
      this.clearValidations()
      this.editedItem.conRentabilidad=false
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultPosition)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {

      this.deletePosition()
      this.closeDelete()
    },
    saveItemConfirm () {

      if (this.profitUpdate===true && this.editedItem.conRentabilidad===false){
        this.profitUpdate=false
        mostrarSolicitudConfirmarOperacion('warning',this.$t('tWarning'),this.$t('lWithoutProfitability'),
            this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase()).then((result) => {
          if (result.isConfirmed) {
            if (this.validate()) {

              this.sendPosition()
              this.close()
            }
          } else if (result.isDismissed) {
            this.closeDelete()
            this.close()
          }
        })

      }else{
        if (this.validate()) {

          this.sendPosition()
          this.close()

        }
      }


    },
    getPositions (filterActive) {

      this.elements = []

      puestosService.retrievePositions(filterActive)
        .then((response) => {
          this.elements = response.data

        })
        .catch((error) => {

          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))

        })
    },
    deletePosition () {
      this.editedItem.conRentabilidad=false
      puestosService.deletePosition(this.editedItem.idPuesto)
        .then((response) => {

          this.getPositions(this.filterActive)
          gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))
        })
        .catch((error) => {

          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))

        })
    },
    sendPosition () {
      if (this.editedItem.idPuesto === -1) {
        puestosService.addPosition(this.editedItem)
          .then((response) => {

            this.getPositions(this.filterActive)
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {

            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))          })
      } else {
        puestosService.updatePosition(this.editedItem)
          .then((response) => {

            this.getPositions(this.filterActive)
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
          })
          .catch((error) => {

            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))          })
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
    toggleFilterCheckbox () {
      this.getPositions(this.filterActive)
    }

  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewPosition') : this.$t('tEditPosition')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getPositions(this.filterActive)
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

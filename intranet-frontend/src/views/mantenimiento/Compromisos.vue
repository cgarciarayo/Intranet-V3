<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4">
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field v-model="search"  outlined
                        class="text-field-class mr-6" append-icon="mdi-magnify"
                        :label="$t('lFilter')" single-line hide-details>
          </v-text-field>
          <v-checkbox v-model="filterActive"
            hide-details class="mb-4" :label="$t('lSeeActive')" @change="toggleFilterCheckbox">
          </v-checkbox>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
            <v-btn right color="primary" @click="addItem()">
              {{ $t('bAdd') }}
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
          <!-- Carga de dialog para alta y edición, con texto título y botón personalizado según acción de carga -->
          <template v-slot:top>
              <v-dialog v-model="dialogSave" persistent max-width="25%">
                <v-form ref="form">
                  <v-card tile>
                    <v-card-title>
                      <h3>{{ itemDialogTitle }}</h3></v-card-title>
                    <v-card-text class="py-0">
                      <v-container>
                        <v-row justify="space-between">
                            <v-col cols="12" md="12">
                              <v-text-field class="text-field-class" outlined
                                v-model.trim="editedItem.nombre"
                                :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                                :placeholder="$t('lRequiredPlaceholder')"
                                :label="$t('lCommitment')"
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
              <span>{{ $t('ttEdit') }}</span>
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
import { compromisosService } from '@/services/mantenimiento/compromisos.service'
import validations from '@/mixins/validations'
import {mostrarSolicitudConfirmarOperacion, gestionarErrores, gestionarAvisos} from '@/mixins/gestionAvisos.js'

export default {
  data () {
    return {
      filterActive: true,
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        validations: validations,
        maxLengthName: value => {
          return ((value) && (value.trim().length <= 30)) || this.$t('lMaxLengthDefault')
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        nombre: '',
        idCompromiso: -1
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'start', width: '50%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],
      defaultCommitment: {
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCompromiso: -1,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: ''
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
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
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
      this.editedItem = Object.assign({}, this.defaultCommitment)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultCommitment)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteCommitment()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.sendCommitment()
        this.close()
      }
    },
    getCommitments (filterActive) {

      this.elements = []
      if (filterActive) {

      } else {

      }
      compromisosService.retrieveCommitments(filterActive)
        .then((response) => {
          this.elements = response.data
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    deleteCommitment () {
      compromisosService.deleteCommitment(this.editedItem.idCompromiso)
        .then(() => {

          this.getCommitments(this.filterActive)
          gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    sendCommitment () {
      if (this.editedItem.idCompromiso === -1) {
        compromisosService.addCommitment(this.editedItem)
          .then(() => {
            this.getCommitments(this.filterActive)
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      } else {
        compromisosService.updateCommitment(this.editedItem)
          .then(() => {
            this.getCommitments(this.filterActive)
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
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
    toggleFilterCheckbox () {
      this.getCommitments(this.filterActive)
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewCommitment') : this.$t('tEditCommitment')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getCommitments(this.filterActive)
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

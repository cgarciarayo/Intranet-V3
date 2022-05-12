<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="1" color="background2">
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
          :loading="this.elements.length === 0"
          :loading-text="$t('lLoading')"
          sort-by="nombre"
          :footer-props="footerProps"
        >
          <!-- Carga de dialog para alta y edición, con texto título y botón personalizado según acción de carga -->
          <template v-slot:top>
            <v-dialog v-model="dialogSave" persistent max-width="35%">
                <v-form ref="form">
                  <v-card tile>
                    <v-card-title>
                        <h3>{{ itemDialogTitle }}</h3></v-card-title>
                    <v-card-text>
                      <v-container>
                        <v-row justify="space-between">
                            <v-text-field
                                outlined
                                class="text-field-class"
                              v-model.trim="editedItem.nombre"
                              :rules="[rules.val.required, rules.val.notEmptyText, rules.maxLengthName]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lName')"
                            ></v-text-field>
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
                  :disabled="!item.fechaBaja"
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
                  :disabled="!item.fechaBaja"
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
import { sectoresService } from '@/services/mantenimiento/sectores.service'
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";

export default {
  data () {
    return {
      filterActive: true,
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        val: validations,
        maxLengthName: value => {
          return ((value) && (value.trim().length <= 50)) || this.$t('lMaxLengthDefault')
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        nombre: '',
        idSector: -1,
        idCiaUsuarioAlta: ''
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: false, filterable: true, width: '70%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '30%' }
      ],
      defaultSector: {
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idSector: -1,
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
      this.editedItem = Object.assign({}, this.defaultSector)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultSector)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteSector()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.sendSector()
        this.close()
      }
    },
    getSector () {
      sectoresService.retrieveSectors(this.filterActive)
        .then((response) => {
          this.elements = response.data
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    deleteSector () {
      sectoresService.deleteSector(this.editedItem.idSector)
        .then(() => {
          this.getSector()
          gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    sendSector () {
      if (this.editedItem.idSector === -1) {
        sectoresService.addSector(this.editedItem)
          .then(() => {
            this.getSector()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      } else {
        sectoresService.updateSector(this.editedItem)
          .then(() => {
            this.getSector()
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
      this.getSector()
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewSector') : this.$t('tEditSector')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getSector()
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

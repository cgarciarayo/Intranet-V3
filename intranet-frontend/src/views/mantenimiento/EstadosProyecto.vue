<template>
  <div>
    <v-card elevation="0" color="background3" class="rounded-xl pa-5 mb-10">
      <v-row class=" px-5">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-row class="px-5">
        <v-text-field v-model="search" 
                      outlined
                      class="text-field-class" 
                      append-icon="mdi-magnify"
                      hide-details
                      single-line
                      :label="$t('lFilter')">
        </v-text-field>
      </v-row>
      <v-row class="px-5">
        <v-checkbox v-model="filterActive" 
                    class="ml-3 mb-5" 
                    hide-details
                    :label="$t('lSeeActive')" 
                    @change="toggleFilterCheckbox">
        </v-checkbox>
      </v-row>
      <v-row class="px-5">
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
            <v-row class="mr-2 mb-3">
              <v-spacer></v-spacer>
              <v-btn color="secondary" @click="close" class="mr-3">{{ $t('bCancel') }}</v-btn>
              <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
            </v-row>
          </v-card-actions>
        </v-card>
      </v-form>
    </v-dialog>
    <componente-tabla :elements="elements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :search="search" v-if="elements.length != 0"></componente-tabla>
  </div>
</template>

<script>
import { estadosProyectoService } from '@/services/mantenimiento/estadosProyecto.service'
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";
export default {
  components:{
    componenteTabla,
  },
  data () {
    return {
      filterActive: true,
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        val: validations,
        maxLengthName: v => {
          return ((v) && (v.trim().length <= 50)) || this.$t('lMaxLengthDefault')
        }
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        nombre: '',
        idEstadoProyecto: -1,
        idCiaUsuarioAlta: ''
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: false, filterable: true, width: '70%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '30%' }
      ],
      defaultEstadosProyecto: {
        idEstadoProyecto: -1,
        nombre: '',
        fechaAlta: 0,
        idCiaUsuarioAlta: '',
        fechaModi: 0,
        idCiaUsuarioModi: '',
        fechaBaja: null,
        idCiaUsuarioBaja: ''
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
      this.editedItem = Object.assign({}, this.defaultEstadosProyecto)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultEstadosProyecto)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteEstadosProyecto()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.sendEstadosProyecto()
        this.close()
      }
    },
    getEstadosProyecto () {
      estadosProyectoService.retrieveEstadosProyecto( this.filterActive )
        .then((response) => {
          this.elements = response.data
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))

        })
    },
    deleteEstadosProyecto () {
      estadosProyectoService.deleteEstadosProyecto(this.editedItem.idEstadoProyecto)
        .then(() => {
          this.getEstadosProyecto()
          gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    sendEstadosProyecto () {
      if (this.editedItem.idEstadoProyecto === -1) {
        estadosProyectoService.addEstadosProyecto(this.editedItem)
          .then(() => {
            this.getEstadosProyecto()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      } else {
        estadosProyectoService.updateEstadosProyecto(this.editedItem)
          .then(() => {
            this.getEstadosProyecto()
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
      this.getEstadosProyecto()
    },

  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewProyectState') : this.$t('tEditProyectState')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getEstadosProyecto()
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

</style>

<template>
  <div>
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="toggleFilterCheckbox"
                         :add-function="addItem">
    </componente-cabecera>
    <v-dialog v-model="dialogSave" persistent max-width="35%">
      <v-form ref="form">
        <v-card tile>
          <v-card-title>
            <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
          <v-card-text class="pt-4">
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
            <v-row class="mx-0 mb-3 justify-start">
              <v-col cols="auto">
                <v-btn color="primary" @click="saveItemConfirm" class="mr-3">{{ $t('bSave') }}</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="close">{{ $t('bCancel') }}</v-btn>
              </v-col>
            </v-row>
          </v-card-actions>
        </v-card>
      </v-form>
    </v-dialog>
    <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem"></componente-tabla>
  </div>
</template>

<script>
import { estadosProyectoService } from '@/services/mantenimiento/estadosProyecto.service'
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"

export default {
  components:{
    componenteTabla,
    ComponenteCabecera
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
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, filterable: true ,class: "headerTableColor"},
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '30%' ,class: "headerTableColor"}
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
    filterSearchFunction(search) {
      this.search = search
    },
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
          this.$t('bCancel'),this.$t('bDeactivate')).then((result) => {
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
      estadosProyectoService.retrieveEstadosProyecto(this.filterActive)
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
      this.filterActive=this.$refs.componenteCabecera.filterActive
      this.getEstadosProyecto(this.filterActive)
    },

  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewProyectState') : this.$t('tEditProyectState')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.elements.filter((element) => {
          let toSearch = element.nombre

          return !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p))

        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  mounted () {
    this.getEstadosProyecto(this.filterActive)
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

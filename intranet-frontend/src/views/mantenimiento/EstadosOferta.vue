<template>
  <div>
    <componente-cabecera  ref="componenteCabecera"
                          :page-title="pageTitle" 
                          :flag-search="true"
                          :search="search" 
                          :filter-search-function="filterSearchFunction"
                          :flag-filter-active="true"
                          :filter-active-function="retrieveEstadosOferta" 
                          :add-function="addItem">
    </componente-cabecera>
    <v-dialog v-model="dialogSave"
              persistent
              max-width="35%">
      <v-form ref="form">
        <v-card tile>
          <v-card-title>
            <h3>{{ itemDialogTitle }}</h3></v-card-title>
          <v-card-text>
            <v-container>
              <v-row justify="space-between">
                <v-col cols="12" md="12">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model.trim="editedItem.nombre"
                      :rules="[rules.validations.required,rules.validations.notEmptyText, rules.maxLengthName]"
                      :placeholder="$t('lRequiredPlaceholder')"
                      :label="$t('lName')"
                      append-icon="mdi-account-outline"
                  ></v-text-field>
                </v-col>
              </v-row>
            </v-container>
          </v-card-text>

          <v-card-actions>
            <v-row class="mx-2 mb-3 justify-start">
              <v-col cols="auto">
                <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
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
import { estadosOfertaService } from '@/services/mantenimiento/estadosOferta.service.js'
import validations from '@/mixins/validations'
import {mostrarSolicitudConfirmarOperacion, gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";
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
        validations: validations,
        maxLengthName: value => {
          return (!value || (value) && (value.trim().length <= 50)) || this.$t('lMaxLengthDefault')
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        idEstadoOferta: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: ''
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100,class: "headerTableColor" },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '40%' ,class: "headerTableColor"}
      ],
      defaultPosition: {
        idEstadoOferta: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: ''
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
      this.editedItem = Object.assign({}, this.defaultPosition)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultPosition)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.dischargeEstadoOferta()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {

        this.saveEstadoOferta()
        this.close()
      }
    },
    retrieveEstadosOferta () {
      this.filterActive=this.$refs.componenteCabecera.filterActive
      estadosOfertaService.getAllEstadosOferta(this.filterActive)
          .then((response) => {
            this.elements = response.data

          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    dischargeEstadoOferta () {
      estadosOfertaService.dischargeEstadoOferta(this.editedItem.idEstadoOferta)
          .then(() => {
            this.retrieveEstadosOferta()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    saveEstadoOferta () {
      if (this.editedItem.idEstadoOferta === -1) {
        estadosOfertaService.createEstadoOferta(this.editedItem)
            .then(() => {
              this.retrieveEstadosOferta(this.filterActive)
              gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
            })
            .catch((error) => {
              gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      } else {
        estadosOfertaService.updateEstadoOferta(this.editedItem)
            .then(() => {
              this.retrieveEstadosOferta()
              gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
            })
            .catch((error) => {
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
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewOfferState') : this.$t('tEditOfferState')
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
    this.retrieveEstadosOferta(this.filterActive)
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

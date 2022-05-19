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
                      single-line
                      hide-details
                      :label="$t('lFilter')">
        </v-text-field>
      </v-row>
      <v-row class="px-5">
        <v-checkbox v-model="filterActive" 
                    class="ml-3 mb-5"
                    hide-details
                    :label="$t('lSeeActive')" 
                    @change="retrieveEstadosOferta">
        </v-checkbox>
      </v-row>
      <v-row class="px-5">
        <v-btn right color="primary" @click="addItem()">{{ $t('bAdd') }}</v-btn>
      </v-row>
    </v-card>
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
    <componente-tabla :elements="elements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :search="search" v-if="elements.length != 0"></componente-tabla>
  </div>
</template>

<script>
import { estadosOfertaService } from '@/services/mantenimiento/estadosOferta.service.js'
import validations from '@/mixins/validations'
import {mostrarSolicitudConfirmarOperacion, gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";

export default {
  components:{
    componenteTabla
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
        { text: this.$t('lName'), value: 'nombre', align: 'start', width: '30%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '40%' }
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
              this.retrieveEstadosOferta()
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
    }
  },
  mounted () {
    this.retrieveEstadosOferta()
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

<template>
  <div>
    <v-card elevation="0" color="background3" class="rounded-xl">
        <v-row class=" px-10">
          <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
        </v-row>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-row class="mb-5 px-10" justify="center">
          <v-text-field v-model="search" outlined
                        class="text-field-class mr-6" append-icon="mdi-magnify"
                        :label="$t('lFilter')">
          </v-text-field>
          <v-checkbox v-model="filterActive" class="mb-4 mt-0"
                      :label="$t('lSeeActive')" @change="toggleFilterCheckbox">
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
            <h3>{{ itemDialogTitle }}</h3></v-card-title>
          <v-card-text>
            <v-container>
              <v-row justify="space-between">
                <v-text-field
                    outlined
                    class="text-field-class"
                    v-model.trim="editedItem.nombre"
                    :rules="[rules.validations.required,rules.validations.notEmptyText,rules.maxLengthName]"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :label="$t('lActivity')"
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
    <componente-tabla :elements="elements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :search="search"></componente-tabla>
  </div>
</template>

<script>
import { tipoActividadService } from '@/services/mantenimiento/tipoActividades.service'
import validations from '@/mixins/validations'
import {mostrarSolicitudConfirmarOperacion, gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla"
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
          return ((value) && (value.trim().length <= 100)) || this.$t('lMaxLengthDefault')
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        nombre: '',
        idTipoActividad: -1,
        idCiaUsuarioAlta: -1
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'start', width: '50%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],
      defaultActivity: {
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idTipoActividad: -1,
        idCiaUsuarioAlta: -1,
        idCiaUsuarioModi: -1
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
      this.editedItem = Object.assign({}, this.defaultActivity)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultActivity)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteActivity()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.sendActivity()
        this.close()
      }
    },
    getActivities (filterActive) {
      this.elements = []
      tipoActividadService.retrieveActivities(filterActive)
        .then((response) => {
          this.elements = response.data
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    deleteActivity () {
      tipoActividadService.deleteActivity(this.editedItem.idTipoActividad)
        .then(() => {
          this.getActivities(this.filterActive)
          gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    sendActivity () {
      if (this.editedItem.idTipoActividad === -1) {
        tipoActividadService.addActivity(this.editedItem)
          .then(() => {
            this.getActivities(this.filterActive)
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))

          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      } else {
        tipoActividadService.updateActivity(this.editedItem)
          .then(() => {
            this.getActivities(this.filterActive)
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
      this.getActivities(this.filterActive)
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewActivity') : this.$t('tEditActivity')
    },
    pageTitle: function () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getActivities(this.filterActive)
  }
}
</script>

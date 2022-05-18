<template>
  <div>
      <v-card elevation="0" color="background3" class="rounded-xl">
          <v-row class=" px-10">
            <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
          </v-row>
          <v-row class="mb-5 px-10" justify="center">
            <v-text-field v-model="search" outlined
                class="text-field-class mr-6" append-icon="mdi-magnify"
                :label="$t('lFilerValores')">
            </v-text-field>
            <v-checkbox v-model="filtroActivo" class="mb-4 mt-0" :label="$t('lSeeActive')" @change="getAllValues">
            </v-checkbox>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
          </v-row>

          <!--<v-btn
              right
              hide-details
              color="primary"
              @click="addItem()"
          >{{ $t('bAdd') }}
          </v-btn> -->
      </v-card>

      <componente-tabla :elements="elements" :headers="headers" :search="search"></componente-tabla>
          <!-- Carga de dialog para alta y edición, con texto título y botón personalizado según acción de carga -->
          <!--<template v-slot:top>
            <v-dialog v-model="dialogSave" persistent max-width="35%">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row justify="space-between">
                        <v-col
                            cols="12"
                            md="9"
                        >
                          <v-text-field
                              v-model.trim="editedItem.descripcion"
                              :rules="[rules.required,rules.notEmptyText,rules.maxLengthDescripcion]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lDescription')"
                          ></v-text-field>
                        </v-col>
                        <v-col
                            cols="12"
                            md="3"
                        >
                        <v-text-field
                            v-model.trim="editedItem.tipo"
                            :rules="[rules.required,rules.notEmptyText]"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :label="$t('lType')"
                        ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row justify="space-between">
                        <v-col
                            cols="12"
                            md="9"
                        >
                          <v-text-field
                              v-model.trim="editedItem.clave"
                              :rules="[rules.required,rules.notEmptyText]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lKey')"
                          ></v-text-field>
                        </v-col>
                        <v-col
                            cols="12"
                            md="3"
                        >
                        <v-text-field
                            v-model.trim="editedItem.valor"
                            :rules="[rules.required,rules.notEmptyText]"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :label="$t('lValue')"
                        ></v-text-field>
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
          </template> -->
    </div>
</template>


<script>

import validations from '@/mixins/validations'
import { valoresService } from "@/services/mantenimiento/valores.service";
import {gestionarErrores} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";


export default {
  components:{
    componenteTabla
  },
  data() {
    return {
      filtroActivo: true,
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        validations: validations,
        maxLengthDescripcion: descripcion => {
          return ((descripcion) && (descripcion.trim().length <= 500)) || this.$t('lMaxLengthDefault')
        },
      },
      editedIndex: -1,
      editedItem: {
        idValores: -1,
        descripcion: '',
        tipo: 0,
        clave: '',
        valor: 0,
        idCiaUsuarioAlta: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioModi: ''
      },
      headers: [
        {text: this.$t('lType'), value: 'tipo', align: 'center', width: '30%'},
        {text: this.$t('lDescription'), value: 'descripcion', align: 'start', width: '40%'},
        {text: this.$t('lKey'), value: 'clave', align: 'start', filterable: true, width: '30%'},
        {text: this.$t('lValue'), value: 'valor', align: 'start', sortable: false, filterable: false, width: '30%'},
        //{text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '10%'}
      ],
      defaultValue: {
        idValores: -1,
        descripcion: '',
        tipo: 0,
        clave: '',
        valor: 0,
        fechaBaja: null,
        fechaAlta: 0,
        fechaModi: 0,
        idCiaUsuarioAlta: -1,
        idCiaUsuarioModi:-1
      },

    }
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
      this.editedItem = Object.assign({}, this.defaultValue)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete() {
      this.editedItem = Object.assign({}, this.defaultValue)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm() {
      this.deleteValue()
      this.closeDelete()
    },
    saveItemConfirm() {
      if (this.validate()) {
        this.addValue()
        this.close()
      }
    },
    getAllValues () {
      valoresService.getAllValues(this.filtroActivo)
          .then((response) => {
            this.elements = response.data
          })
          .catch(() => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    deleteValue() {
      valoresService.bajaValues(this.editedItem.idValores)
          .then(() => {
            this.getAllValues()
            this.showSuccessMessage(this.$t('lDeactivateAlert'))
          })
          .catch(() => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    addValue() {
      if (this.editedItem.idValores === -1) {
        valoresService.createValues(this.editedItem)
            .then(() => {
              this.getAllValues()
              this.showSuccessMessage(this.$t('lRegisterAlert'))
            })
            .catch(() => {
              gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      } else {
        valoresService.updateValues(this.editedItem)
            .then(() => {
              this.getAllValues()
              this.showSuccessMessage(this.$t('lEditAlert'))
            })
            .catch(() => {
              gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
  },
  mounted () {
    this.getAllValues()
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


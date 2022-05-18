<template>
  <div>
    <v-card elevation="0" color="background3" class="rounded-xl">
      <v-row class=" px-10">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-row class="mb-5 px-10" justify="center">
        <v-text-field v-model="search" outlined
                      class="text-field-class mr-6" append-icon="mdi-magnify"
                      :label="$t('lFilter')">
        </v-text-field>
        <v-checkbox v-model="filterActive" class="mb-4 mt-0" :label="$t('lSeeActive')" @change="toggleFilterCheckbox">
        </v-checkbox>
        <v-spacer></v-spacer>
        <v-spacer></v-spacer>
        <v-btn right color="primary" @click="addItem()">{{ $t('bAdd') }}</v-btn>
      </v-row>
    </v-card>
    <v-dialog v-model="dialogSave" persistent max-width="500px">
      <v-form ref="form">
        <v-card tile>
          <v-card-title>
            <h3>{{ itemDialogTitle }}</h3></v-card-title>
          <v-card-text>
            <v-container>
              <v-row justify="space-between">
                <v-col cols="12" md="6">
                  <v-text-field outlined class="text-field-class"
                                v-model.trim="editedItem.nombre"
                                :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                                :placeholder="$t('lRequiredPlaceholder')" :label="$t('lPosition')">
                  </v-text-field>
                </v-col>
                <v-col cols="12" md="6">
                  <v-text-field outlined
                                class="text-field-class" v-model.number="editedItem.costeHora"
                                :rules="[(editedItem.conRentabilidad === false) || rules.validations.required, rules.validations.noNegativeValue ]"
                                :label="$t('lCostpHour')" :placeholder="$t('lRequiredPlaceholder')"
                  ></v-text-field>
                </v-col>

                <v-col cols="auto" class="pt-0">
                  <v-checkbox class="mt-0" v-model="editedItem.conRentabilidad"
                              :label="$t('lWithProfitability')" append-icon="mdi-clipboard-text-outline">
                  </v-checkbox>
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
                      :call-delete="deleteItem" :search="search"></componente-tabla>
  </div>

</template>

<script>
import { puestosService } from '@/services/mantenimiento/puestos.service'
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";

export default {
  components:{
    componenteTabla
  },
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
        { text: this.$t('lCostpHour'), value: 'costeHora', align: 'center', sortable: false, filterable: false, width: '30%' },
        { text: this.$t('lWithProfitability'), value: 'conRentabilidad', align: 'center', width: '30%', type: 'checkbox'},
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
        .then(() => {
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
          .then(() => {
            this.getPositions(this.filterActive)
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {

            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))          })
      } else {
        puestosService.updatePosition(this.editedItem)
          .then(() => {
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


:focus {
    outline: none;
}

</style>

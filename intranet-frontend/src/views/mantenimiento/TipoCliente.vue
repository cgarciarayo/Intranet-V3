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
       <v-checkbox v-model="filterActive" class="mb-4 mt-0" :label="$t('lSeeActive')" @change="getAllTipoCliente">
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
               <v-text-field
                   outlined
                   class="text-field-class mr-6"
                   v-model.trim="editedItem.nombre"
                   :rules="[rules.required,rules.notEmptyText,rules.maxLengthName]"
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
   <componente-tabla :elements="elements" :headers="headers" :call-edit="editItem"
                     :call-delete="deleteItem" :search="search"></componente-tabla>
  </div>
</template>

<script>
import { tipoclientesService } from '@/services/mantenimiento/tipoClientes.service'
import validations from '@/mixins/validations'
import componenteTabla from "@/components/ComponenteTabla"

export default {
  components:{
    componenteTabla,
  },
  data () {
    return {
      filtroActivo: true,
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        validations: validations,
        maxLengthName: value => {
          return ((value) && (value.trim().length <= 50)) || this.$t('lMaxLengthDefault')
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      editedIndex: -1,
      editedItem: {
        idTipoCliente: -1,
        nombre: '',
        idCiaUsuarioAlta: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioModi: ''
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'start', filterable: true, width: '70%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', filterable: false, width: '30%' }
      ],
      defaultTypeClient: {
        idTipoCliente: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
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
      this.$swal({
        title: this.$t('tDeactivateItem'),
        text: this.$t('lDeactivateItem'),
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
    close () {
      this.dialogSave = false
      this.editedItem = Object.assign({}, this.defaultTypeClient)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultTypeClient)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteTipocliente()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.addTipoCliente()
        this.close()
      }
    },
    getAllTipoCliente () {
      tipoclientesService.getAllTipoCliente(this.filtroActivo)
        .then((response) => {
          this.elements = response.data
        })
        .catch(() => {
          this.showErrorMessage()
        })
    },
    deleteTipocliente () {
      tipoclientesService.bajaTipoCliente(this.editedItem.idTipoCliente)
        .then(() => {
          this.getAllTipoCliente()
          this.showSuccessMessage(this.$t('lDeactivateAlert'))
        })
        .catch(() => {
          this.showErrorMessage()
        })
    },
    addTipoCliente () {
      if (this.editedItem.idTipoCliente === -1) {
        tipoclientesService.createTipoCliente(this.editedItem)
          .then(() => {
            this.getAllTipoCliente()
            this.showSuccessMessage(this.$t('lRegisterAlert'))
          })
          .catch(() => {
            this.showErrorMessage()
          })
      } else {
        tipoclientesService.updateTipoCliente(this.editedItem)
          .then(() => {
            this.getAllTipoCliente()
            this.showSuccessMessage(this.$t('lEditAlert'))
          })
          .catch(() => {
            this.showErrorMessage()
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
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    showSuccessMessage (message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewTypeClient') : this.$t('tEditTypeClient')
    },
    pageTitle() {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getAllTipoCliente()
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

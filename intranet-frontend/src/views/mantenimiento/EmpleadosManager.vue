<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5">
      <v-card tile elevation="4">
        <v-card-title>
          <v-form>
            <v-container fluid>
              <v-row>
                <v-col cols="12" sm="12">
                  <v-text-field
                      v-model="getAllManager"
                      append-icon="mdi-magnify"
                      :label="$t('lManager')"
                      hint="Código de Manager"
                      @click:append="getAllManager()"
                  ></v-text-field>
                </v-col>
              </v-row>
            </v-container>
          </v-form>

          <v-btn
              right
              hide-details
              color="primary"
              @click="searchManager()"
          >{{ $t('bSearch') }}
          </v-btn>
          <v-spacer></v-spacer>
          <v-btn
              center
              hide-details
              color="primary"
              @click="Export()"
          >{{ $t('bExport') }}
          </v-btn>
        </v-card-title>
        <v-data-table
            :headers="headers"
            :items="elements"
            :loading="this.elements.length === 0?true:false"
            :loading-text="$t('lLoading')"
            sort-by="codigo"
            :footer-props="footerProps"
        >
          <!-- Carga de dialog para alta y edición, con texto título y botón personalizado según acción de carga -->
          <template v-slot:top>
            <v-dialog v-model="dialogSave" persistent max-width="500px">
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
                              v-model.trim="editedItem.nombre"
                              :rules="[rules.required,rules.notEmptyText,rules.maxLengthDescripcion]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lName')"
                          ></v-text-field>
                        </v-col>
                        <v-col
                            cols="12"
                            md="3"
                        >
                          <v-text-field
                              v-model.trim="editedItem.apellidos"
                              :rules="[rules.required,rules.notEmptyText]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lLastName')"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row justify="space-between">
                        <v-col
                            cols="12"
                            md="9"
                        >
                          <v-text-field
                              v-model.trim="editedItem.email"
                              :rules="[rules.required,rules.notEmptyText]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lEmail')"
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
          </template>

          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    :color="secondary"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('ttModify') }}</span>
            </v-tooltip>
          </template>
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
      </v-card>
    </div>
  </div>
</template>


<script>

import validations from '@/mixins/validations'

export default {
  data() {
    return {
      elements: [],
      dialogSave: false,
      dialogManager: false,
      search: '',
      rules: {
        validations: validations,
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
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
        {text: this.$t('lCode'), value: 'codigo', align: 'start', width: '10%'},
        {text: this.$t('lName'), value: 'name', align: 'start', filterable: true, width: '30%'},
        {text: this.$t('lLastName'), value: 'apellidos', align: 'start', filterable: true, width: '30%'},
        {text: this.$t('lEmail'), value: 'email', align: 'start', sortable: false, filterable: false, width: '30%'},
        {text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%'}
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
        idCiaUsuarioModificacion: -1
      },

    }
  },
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

#swal2-title {
  font-family: 'Roboto', sans-serif !important;
  font-size: 24px !important;
  font-weight: 400;
}

#swal2-content{
  font-family: 'Roboto', sans-serif !important;
  font-size: 14px !important;
}

.swal2-cancel{
  border-radius: 2px;
  font-size: 14px;
  padding: 7px 19px;
  text-shadow: 0px -1px 0px rgba(0, 0, 0, .03);
}

.swal2-confirm{
  border-radius: 2px;
  font-size: 14px;
  padding: 7px 19px;
  text-shadow: 0px -1px 0px rgba(0, 0, 0, .03);
}

button.swal2-confirm{
  color: #FFFFFF;
  font-family: 'Roboto', sans-serif !important;
  background-color: #dc3545;
  border-color: #dc3545 !important;
  margin: 0px 0px 0px 8px;
}

button.swal2-cancel{
  color: #FFFFFF;
  font-family: 'Roboto', sans-serif !important;
  background-color: #424242;
  border-color: #424242 !important;
}

:focus {
  outline: none;
}

</style>


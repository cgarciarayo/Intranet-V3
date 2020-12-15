<template>
  <div>
    <div class="mt-5 ml-5" v-if=this.pageTitle>
      <h1>{{ this.pageTitle }}</h1>
    </div>
    <v-card  class="ma-5" elevation="4" tile>
      <v-card-title>
        <v-text-field v-model="search" append-icon="mdi-magnify" single-line :label="$t('lFilter')"></v-text-field>
        <v-spacer></v-spacer>
        <v-spacer></v-spacer>
        <v-btn
            right
            color="primary"
            @click="editItem()">{{ $t('bAdd') }}</v-btn>
      </v-card-title>
      <v-data-table
          :headers="headers"
          :items="employees"
          :search="search"
          :loading="this.employees.length === 0"
          :footer-props="footerProps"
          sort-by="idCiaEmpleado"
          sort-desc
      >

        <template v-slot:[`item.fechaBaja`]="{ item }">
          <span v-if="item.fechaBaja != null">{{ item.fechaBaja.split('-').reverse().join('/') }}</span>
        </template>

        <template v-slot:[`item.actions`]="{ item }">
          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-icon color="primary" v-bind="attrs" v-on="on" @click="editItem(item)">mdi-pencil</v-icon>
            </template>
            <span>{{ $t('ttEdit') }}</span>
          </v-tooltip>

          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-icon color="error" v-bind="attrs" v-on="on" @click="deleteItem(item)">mdi-delete</v-icon>
            </template>
            <span>Eliminar</span>
          </v-tooltip>
        </template>

        <template v-slot:top>
          <v-dialog v-model="dialog" persistent>
            <v-form ref="form">
              <v-card tile>
                <v-card-title>
                  <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                <v-card-text>
                  <v-container>
                    <v-row>
                      <v-col cols="auto" class="">
                        <v-text-field
                            v-model="editedItem.idCiaEmpleado"
                            :rules="[rules.required]"
                            :label="$t('lCode')"
                            type="number"
                            append-icon="mdi-numeric"
                        ></v-text-field>
                      </v-col>

                      <v-col cols="auto" class="">
                        <v-text-field
                            v-model="editedItem.numeroTarjeta"
                            :rules="[rules.required]"
                            label="Núm. Tarjeta"
                            append-icon="mdi-smart-card-outline"
                        ></v-text-field>
                      </v-col>

                      <v-col cols="auto" class="">
                        <v-text-field
                            v-model="editedItem.horasSemanales"
                            :rules="[rules.required]"
                            label="Núm. Horas Semales"
                            type="number"
                            append-icon="mdi-calendar-clock"
                        ></v-text-field>
                      </v-col>

                      <v-col cols="auto" class="">
                        <v-text-field
                            v-model="editedItem.fechaAlta"
                            :rules="[rules.required]"
                            label="Fecha de Alta"
                            type="date"
                        >
                        </v-text-field>
                      </v-col>

                      <v-col cols="auto" class="">
                        <v-text-field
                            v-model="editedItem.fechaBaja"
                            :label="$t('lLeavingDate')"
                            type="date"
                        >
                        </v-text-field>
                      </v-col>
                    </v-row>
                    <v-row>
                      <v-col>
                        <v-text-field
                            v-model="editedItem.nombre"
                            :rules="[rules.required,rules.notEmptyText]"
                            :label="$t('lName')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            append-icon="mdi-account-outline"
                        ></v-text-field>
                      </v-col>

                      <v-col>
                        <v-text-field
                            v-model="editedItem.apellido1"
                            :rules="[rules.required,rules.notEmptyText]"
                            label="Primer Apellido"
                            :placeholder="$t('lRequiredPlaceholder')"
                            append-icon="mdi-account-outline"
                        ></v-text-field>
                      </v-col>

                      <v-col>
                        <v-text-field
                            v-model="editedItem.apellido2"
                            label="Segundo Apellido"
                            append-icon="mdi-account-outline"
                        ></v-text-field>
                      </v-col>
                    </v-row>
                    <v-row>
                      <v-col>
                        <v-text-field
                            v-model="editedItem.email"
                            :rules="[rules.required]"
                            :label="$t('lEmail')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            type="Email"
                            append-icon="mdi-email-outline"
                        ></v-text-field>
                      </v-col>

                      <v-col>
                        <v-select
                            v-model="editedItem.puesto"
                            :items="positions"
                            :label="$t('lPosition')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            append-icon="mdi-graph-outline"
                        ></v-select>
                      </v-col>

                      <v-col>
                        <v-select
                            v-model="editedItem.idSede"
                            :items="sedes"
                            :label="$t('lOffice')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            append-icon="mdi-office-building-marker-outline"
                        ></v-select>
                      </v-col>
                    </v-row>
                    <v-row>
                      <v-col>
                        <v-text-field
                            v-model="editedItem.cuentaBancaria"
                            label="Núm. Cuenta Bancaria"
                            append-icon="mdi-bank-outline"
                        ></v-text-field>
                      </v-col>

                      <v-col cols="auto" class="ml-10">
                        <v-checkbox
                            v-model="editedItem.excluirNotificaciones"
                            label="Excluir de Notificaciones"
                            append-icon="mdi-bell-remove-outline"
                        >
                        </v-checkbox>
                      </v-col>
                    </v-row>
                    <v-divider class="my-3"></v-divider>
                    <v-row>
                      <v-col cols="auto" class="">
                        <v-select
                            :rules="[rules.required]"
                            v-model="editedItem.idCiaManager"
                            :item-text="item => item.idCiaEmpleado+'-'+item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                            label="Manager"
                            type="number"
                            :items="managers"
                            :placeholder="$t('lRequiredPlaceholder')"
                        >
                        </v-select>
                      </v-col>
                    </v-row>
                  </v-container>
                </v-card-text>

                <v-card-actions>
                  <v-spacer></v-spacer>
                  <v-btn color="secondary" @click="dialog = false; $refs.form.reset()">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
                  <v-spacer></v-spacer>
                </v-card-actions>
              </v-card>
            </v-form>
          </v-dialog>
        </template>

        <template v-slot:[`footer.page-text`]="props">
          {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
        </template>
      </v-data-table>
    </v-card>
  </div>
</template>

<script>
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js'
import validations from '@/mixins/validations'

export default {
  name: 'empleados',
  data () {
    return {
      selected: [],
      dialog: false,
      dialog2: false,
      defaultCoverValue: { portada: false },
      editedIndex: -1,
      editedItem: {},
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '10%' },
        { text: this.$t('lName'), value: 'nombre', sortable: false, align: 'left', filterable: true, width: '10%' },
        { text: this.$t('lSurnames'), value: 'primerApellido', align: 'left', sortable: false, width: '5%' },
        { text: '', value: 'segundoApellido', align: 'left', sortable: false, width: '30%' },
        { text: this.$t('lEmail'), value: 'email', sortable: false, align: 'left', width: '30%' },
        { text: this.$t('lLeavingDate'), value: 'fechaBaja', sortable: false, align: 'center', width: '30%' },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, width: '10%' }
      ],
      headersManagers: [
        // { text: 'Asignar', value: 'asignar', align: 'center', width: '3%' },
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', width: '10%' },
        { text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '10%' },
        { text: this.$t('lSurnames'), value: 'apellidos', align: 'left', sortable: false, width: '15%' }
      ],
      rules: validations,
      search: '',
      searchManager: '',
      positions: [{ text: this.$t('lAll'), value: 0 }, { text: 'Madrid', value: 1 }, { text: 'Cuenca', value: 2 }],
      sedes: [{ text: this.$t('lAll'), value: 0 }, { text: 'Madrid', value: 1 }, { text: 'Cuenca', value: 2 }],
      employees: [{ idCiaEmpleado: '0000', nombre: 'nombre', primerApellido: 'Apellido_1', segundoApellido: 'Apellido_2', email: 'mail@mail.com', fechaBaja: '2020-12-01', idCiaManager: '0003' }],
      managers: [
        { idCiaEmpleado: '0001', nombre: 'nombre1', primerApellido: 'Apellido_1', segundoApellido: 'Apellido_2' },
        { idCiaEmpleado: '0002', nombre: 'nombre2', primerApellido: 'Apellido_1', segundoApellido: 'Apellido_2' },
        { idCiaEmpleado: '0003', nombre: 'nombre3', primerApellido: 'Apellido_1', segundoApellido: 'Apellido_2' },
        { idCiaEmpleado: '0004', nombre: 'nombre4', primerApellido: 'Apellido_1', segundoApellido: 'Apellido_2' },
        { idCiaEmpleado: '0005', nombre: 'nombre5', primerApellido: 'Apellido_1', segundoApellido: 'Apellido_2' },
        { idCiaEmpleado: '0006', nombre: 'nombre6', primerApellido: 'Apellido_1', segundoApellido: 'Apellido_2' }
      ],
      managerAsigned: [{}]
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tRegisterEmployee') : this.$t('tEditEmployee')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  methods: {
    prueba (item) {
      console.log(item)
    },
    toggle (isSelected, select, e) {
      select(!isSelected)
    },
    getVideos () {
      const originView = 'cmVideos'

      comunicacionService.getVideos(originView)
          .then((response) => {
            console.log(response)
            this.videos = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    actionSelection (editedItem) {
      if (this.$refs.form.validate()) {
        this.dialog = false

        if (editedItem.idVideo != null) {
          this.updateVideo(editedItem)
        } else {
          this.newVideo(editedItem)
        }
        this.$refs.form.reset()
      }
    },
    editItem (item) {
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialog = true
    },
    editItem2 (item) {
      this.selected.push({ idCiaEmpleado: item })
      console.log(this.selected)
      this.dialog2 = true
    },
    deleteItem (item) {
      this.editedIndex = this.videos.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.$swal({
        title: this.$t('tDeleteItem'),
        text: this.$t('lDeleteVideo'),
        icon: 'question',
        showCancelButton: true,
        cancelButtonText: this.$t('bCancel').toUpperCase(),
        confirmButtonText: this.$t('bAccept').toUpperCase(),
        buttonsStyling: false,
        reverseButtons: true,
        focusCancel: false,
        focusConfirm: false,
        allowOutsideClick: true
      }).then((result) => {
        if (result.isConfirmed) {
          this.deleteVideo(item)
        }
      })
    },
    newVideo (editedItem) {
      comunicacionService.newVideo(editedItem)
          .then((response) => {
            console.log(response)
            this.getVideos()
            this.$swal({
              icon: 'success',
              title: this.$t('tOkAlert'),
              text: this.$t('lEditAlert')
            })
          })
          .catch((error) => {
            console.log(error)
            this.$swal({
              icon: 'error',
              title: this.$t('tErrorAlert'),
              text: this.$t('lErrorAlert')
            })
          })
    },
    updateVideo (editedItem) {
      comunicacionService.updateVideo(editedItem)
          .then((response) => {
            console.log(response)
            this.getVideos()
            this.$swal({
              icon: 'success',
              title: this.$t('tOkAlert'),
              text: this.$t('lEditAlert')
            })
          })
          .catch((error) => {
            console.log(error)
            this.$swal({
              icon: 'error',
              title: this.$t('tErrorAlert'),
              text: this.$t('lErrorAlert')
            })
          })
    },
    deleteVideo (item) {
      const idVideo = item.idVideo

      comunicacionService.deleteVideo(idVideo)
          .then((response) => {
            console.log(response)
            this.getVideos()
            this.$swal({
              icon: 'success',
              title: this.$t('tOkAlert'),
              text: this.$t('lEditAlert')
            })
          })
          .catch((error) => {
            console.log(error)
            this.$swal({
              icon: 'error',
              title: this.$t('tErrorAlert'),
              text: this.$t('lErrorAlert')
            })
          })
      this.$refs.form.reset()
    }
  },
  mounted () {
  }
}
</script>

<style scoped>

</style>

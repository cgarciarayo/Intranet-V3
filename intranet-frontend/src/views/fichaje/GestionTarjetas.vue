<template>
  <div>
    <componente-cabecera  :page-title="this.pageTitle"
                          :search="search"
                          :add-tarj-emp-function="addTarjetaEmpleado"
                          :add-tarj-inv-function="addTarjetaInvitado"
                          :filter-search-function="filterSearchFunction"
                          :flag-search="true">
    </componente-cabecera>

    <!-- Alta tarjeta invitado-->
    <FormGestionTarjetas :title-tarjeta="$t('tNewGestCard')"
                         :dialog-tarjeta="dialogAltaTarjetaInvitado"
                         :is-new-invitado="true"
                         :edited-tarjeta="tarjeta"
                         @saveTarjeta="saveGuestCards"
                         @cancel="closeTarjeta">
    </FormGestionTarjetas>


    <!-- Editar tarjeta invitado-->
    <FormGestionTarjetas :title-tarjeta="$t('ttEditGuestCard')"
                         :dialog-tarjeta="dialogEditTarjetaInvitado"
                         :is-edit-invitado="true"
                         :edited-tarjeta="tarjeta"
                         @saveTarjeta="updateGuestCards"
                         @cancel="closeTarjeta">
    </FormGestionTarjetas>

    <!-- Carga de dialog para alta de tarjeta temporal para empleados-->
    <FormGestionTarjetas :title-tarjeta="$t('tNewTemporaryCard')"
                         :dialog-tarjeta="dialogAltaTarjetaEmpleado"
                         :is-new-empleado="true"
                         :edited-tarjeta="tarjeta"
                         @saveTarjeta="saveTarjetaEmpleado"
                         @cancel="closeTarjeta">
    </FormGestionTarjetas>

    <!-- Carga de dialog para edición de tarjeta de empleado -->
    <FormGestionTarjetas :title-tarjeta="$t('tEditEmployee')"
                         :dialog-tarjeta="dialogEditTarjetaEmpleado"
                         :is-edit-empleado="true"
                         :edited-tarjeta="tarjeta"
                         @saveTarjeta="updateCard"
                         @cancel="closeTarjeta">
    </FormGestionTarjetas>

    <v-card elevation="0" color="background3" class="rounded-xl mt-5 mx-3">
      <v-tabs v-model="tab" show-arrows>
        <v-tabs-slider></v-tabs-slider>
        <v-tab>{{ $t('lEmployees') }}</v-tab>
        <v-tab>{{ $t('lGuests') }}</v-tab>
      </v-tabs>
      <v-tabs-items v-model="tab" >
        <v-tab-item>
          <componente-tabla :elements="filteredCards" :headers="headersEmployees" :call-edit="editTarjetaEmpleado"
                            :call-delete="deleteTarjetaEmpleado">
          </componente-tabla>
        </v-tab-item>
        <v-tab-item>
          <componente-tabla :elements="filteredGuestCards" :headers="headersGuestCards" :call-edit="editTarjetaInvitado"
                            :call-delete="deleteInvitado">
          </componente-tabla>
        </v-tab-item>
      </v-tabs-items>
    </v-card>
  </div>
</template>

<script>
import componenteTabla from "@/components/ComponenteTabla"
import {gestionTarjetasService} from "@/services/fichaje/gestionTarjetas.service";
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import dateFormatting from "@/mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera";
import FormGestionTarjetas from "@/components/Formularios/FormGestionTarjetas";

export default {
  name: "GestionTarjetas",

  mixins:[dateFormatting],
  components: {
    componenteTabla,
    ComponenteCabecera,
    FormGestionTarjetas,
  },

  data(){
    return{
      tarjeta:{},

      // Boolean para activar los formularios
      dialogAltaTarjetaInvitado: false,
      dialogEditTarjetaInvitado: false,
      dialogAltaTarjetaEmpleado: false,
      dialogEditTarjetaEmpleado: false,

      employeeCards: {
        accesoAlmacen: false,
        accesoCPD: false,
        descripcion: null,
        fechaAlta: null,
        fechaAltaTarjeta: null,
        fechaBajaTarjeta: null,
        fechaModi: null,
        idCiaEmpleado: -1,
        idCiaUsuarioAlta: -1,
        idCiaUsuarioModi: -1,
        idTarjeta: -1,
        idUsuario: -1,
        procedencia: null,
        tarjeta: null,
        tarjetaControlAcceso: null,
        tipoTarjeta: null,
      },

      raspberryCards: [],
      GuestCards: [],
      Cards: [],
      tab: null,
      search: '',

      headersEmployees: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', width: 100 },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lName'), value: 'descripcion', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'left', sortable: true, filterable: false, width: 100 },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }
      ],

      headersGuestCards: [
        { text: this.$t('lCode'), value: 'idUsuario', align: 'left', width: 100 },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lDescription'), value: 'descripcion', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'left', sortable: true, filterable: false, width: 100 },
        { text: this.$t(''), value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }
      ],
    }
  },

  methods: {
    filterSearchFunction(search) {
      this.search = search
    },

    // FUNCIONES OBTENCION TARJETAS //
    getAllEmployeeCards () {
      gestionTarjetasService.retrieveEmployeeCards()
          .then((response) => {
            this.employeeCards = response.data

          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          });
      gestionTarjetasService.retrieveRaspberryCards()
          .then((response) => {
            this.raspberryCards = response.data

            for(let row of this.employeeCards) {
              this.Cards.push({
                ...row,
                ...(this.raspberryCards.find((itmInner) => itmInner.idUsuario === row.idCiaEmpleado))}
              );
            }
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          });
    },

    getGuestCards(){
      gestionTarjetasService.retrieveGestCards()
          .then((response) => {
            this.GuestCards = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    // FUNCIONES FORMULARIOS TARJETAS
    addTarjetaInvitado(){
      this.dialogAltaTarjetaInvitado = true
    },

    editTarjetaInvitado(item){
      Object.assign(this.tarjeta, item)
      this.dialogEditTarjetaInvitado = true
    },

    addTarjetaEmpleado(){
      this.dialogAltaTarjetaEmpleado = true
    },

    editTarjetaEmpleado(item){
      Object.assign(this.tarjeta, item)
      this.dialogEditTarjetaEmpleado = true
    },

    closeTarjeta() {
      this.dialogAltaTarjetaInvitado = false
      this.dialogEditTarjetaInvitado = false
      this.dialogAltaTarjetaEmpleado = false
      this.dialogEditTarjetaEmpleado = false
      this.resetObject()
    },

    resetObject(){
      delete this.tarjeta.accesoAlmacen
      delete this.tarjeta.accesoCPD
      delete this.tarjeta.descripcion
      delete this.tarjeta.fechaAlta
      delete this.tarjeta.fechaAltaTarjeta
      delete this.tarjeta.fechaBajaTarjeta
      delete this.tarjeta.fechaModi
      delete this.tarjeta.idCiaEmpleado
      delete this.tarjeta.idCiaUsuarioAlta
      delete this.tarjeta.idCiaUsuarioModi
      delete this.tarjeta.idTarjeta
      delete this.tarjeta.idUsuario
      delete this.tarjeta.procedencia
      delete this.tarjeta.tarjeta
      delete this.tarjeta.tipoTarjeta
    },

    saveGuestCards(tarjeta) {
      gestionTarjetasService.createGuestCards(tarjeta)
          .then(() => {
            this.getGuestCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    updateGuestCards(tarjeta){
      gestionTarjetasService.updateGuestCard(tarjeta)
          .then(() => {
            this.getGuestCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    saveTarjetaEmpleado(tarjeta) {
      if (tarjeta.accesoCPD == null){
        tarjeta.accesoCPD = false
      }
      if (tarjeta.accesoAlmacen == null){
        tarjeta.accesoAlmacen = false
      }
      gestionTarjetasService.createTemporaryEmployeeCards(tarjeta)
          .then(() => {
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
            this.updateView()
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    updateCard(tarjeta){
      gestionTarjetasService.updateEmployeeCard(tarjeta)
          .then(() => {
            gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
            this.updateView()
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },


    // FUNCIONES BORRADO TARJETA INVITADO //
    deleteInvitado (item) {
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteItem'),this.$t('lDeleteItem'),
          this.$t('bCancel'),this.$t('bDelete')).then((result) => {
        if (result.isConfirmed) {
          this.deleteExternalUserCard(item)
        }
      })
    },

    deleteExternalUserCard(item){
      gestionTarjetasService.deleteExternalUserCards(item.idUsuario)
          .then(() => {
            this.getGuestCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    // FUNCIONES BORRADO TARJETA EMPLEADO //
    deleteTarjetaEmpleado (item) {
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteItem'),this.$t('lDeleteItem'),
          this.$t('bCancel'),this.$t('bDelete')).then((result) => {
        if (result.isConfirmed) {
          this.deleteEmployeeCards(item)
        }
      })
    },

    deleteEmployeeCards(item){
      gestionTarjetasService.deleteEmployeeCards(item.idCiaEmpleado)
          .then(() => {
            this.updateView()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    updateView(){
      this.Cards = []
      this.getAllEmployeeCards()
    },

  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
    },

    filteredCards(){
      return this.Cards.filter((element) => {
          let toSearch = element.descripcion

          return !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p))

        })
    },

    filteredGuestCards(){
      return this.GuestCards.filter((element) => {
          let toSearch = element.descripcion

          return !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p))

        })
    }
  },

  created(){
    this.getAllEmployeeCards()
    this.getGuestCards()
  }
}

</script>

<template>
  <v-dialog
      v-model="responsableComercialDialog"
      persistent
      max-width="1000px"
      hide-overlay
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <div class="mt-5 pl-5" v-if=this.pageTitle>
          <h2>Añadir un responsable comercial</h2>
        </div>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilterCiaCode')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>
        <!-- Tabla -->
        <v-data-table
            v-model="authorOfferSelected"
            :headers="headers"
            :items="authorOffer"
            :single-select="true"
            show-select
            class="elevation-1"
            :search="search"
            :footer-props="footerProps"
            item-key="idCiaEmpleado"
            return-object
        >
          <!-- footer de la tabla-->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
        <v-card-actions>
          <v-spacer></v-spacer>
          <v-btn
              color="secondary"
              @click="cancel"
          >
            {{ $t('bCancel') }}
          </v-btn>
          <v-btn
              color="primary"
              @click="save"
          >
            {{ $t('bSave') }}
          </v-btn>
          <v-spacer></v-spacer>
        </v-card-actions>
      </v-card>
    </div>
  </v-dialog>
</template>
<script>
import {clientesService} from '@/services/mantenimiento/clientes.service'
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {rolesService} from "@/services/mantenimiento/roles.service";

export default {
  name:'responsableComercialOferta',
  props: {
    responsableComercialDialog: {
      type: Boolean,
      default: false
    },
    authorOfferSelected: null

  },
  data () {
    return {
      authorOffer: [],
      search: '',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      authorOfferSelected: [{}],
      defalutAuthor: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCliente', align: 'center', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '35%' },
        { text: this.$t('lCif'), value: 'cif', align: 'center', sortable: true, filterable: true, width: '25%' },
        { text: this.$t('lCountry'), value: 'pais.nombre', align: 'center', sortable: true, filterable: true, width: '25%' }
      ],
    }
  },
  methods: {
    getAuthors () {
      rolesService.retrieveRolesExcept(8)
          .then((response) => {
            this.authorOffer = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    cancel(){
      this.$emit('cancel')
    },
    save(){
      this.$emit('save', this.authorOfferSelected[0])
      this.authorOfferSelected = this.defalutAuthor
    }
  },
  computed: {
    pageTitle () {
      return this.$t('tSelectClient')
    }
  },
  watch: {
    clientSelected: function(){
      this.selectedClient[0] = this.clientSelected
    }
  },
  mounted () {
    this.getClientes()
  }
}
</script>

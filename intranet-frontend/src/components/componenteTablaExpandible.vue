<template>
  <div>
    <v-row>
      <v-col cols="12" sm="6">
        <v-row>
          <v-subheader>Filas por página</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
        </v-row>
      </v-col>
      <v-col cols="12" sm="6" align="right">
        <v-row justify="end">
          <v-subheader>{{elements.length}} Elementos encontrados</v-subheader>
          <p class="mb-0 mt-3 pr-3">Ir a la pagina</p>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize" ></v-select>
        </v-row>
      </v-col>
    </v-row>
    <v-data-table
        :headers="headers"
        :items="elements"
        :search="search"
        :page.sync="page"
        hide-default-footer  @page-count="pageCount = $event" :items-per-page="itemsPerPage"
        :loading="loading"
        :loading-text="$t('lLoading')"
        :no-reults="this.elements.length===0"
        :no-data-text="this.$t('tNoDataAvailable')"
        sort-by="fechaAlta"
        show-expand
        class="elevation-0"
        item-key="solicitudesVacaciones.idSolicitudVacaciones">

      <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
        {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
      </template>

      <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
        {{ (new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString($t('lDateStringFormat').toString())).split('/').join('.')}}
      </template>

      <template v-slot:[`item.periodosVacaciones`]="{item}">
        {{ item.periodosVacaciones.length}}
      </template>

      <template v-slot:[`item.solicitudesVacaciones.estadoVacaciones.estado`]="{item}">
        <v-tooltip top>
          <template v-slot:activator="{ on, attrs }">
            <v-chip class="ma-2"
                    :color="statusColorRenderer(item.solicitudesVacaciones.estadoVacaciones)"
                    v-bind="attrs"
                    v-on="on"
            >
              {{item.solicitudesVacaciones.estadoVacaciones.estado}}
            </v-chip>
          </template>
          <span>{{item.solicitudesVacaciones.estadoVacaciones.descripcion}}
          <br>
                        {{item.validadoresRestantesString}}</span>
        </v-tooltip>
      </template>
      <template slot="item.actions" slot-scope="{item}">
        <v-menu offset-y transition="slide-y-transition">
          <template v-slot:activator="{ on }">
            <v-btn icon v-on="on">
              <v-icon>mdi-dots-vertical</v-icon>
            </v-btn>
          </template>
          <v-list>
            <v-list-item @click="confirmarValidate(item)" v-if="callAccept">
              <v-list-item-content>
                <v-list-item-title>
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon class="mr-2" v-bind="attrs" v-on="on">
                        mdi-check
                      </v-icon>
                      {{ $t('tValidate') }}
                    </template>
                    <span>{{ $t('tValidate') }}</span>
                  </v-tooltip>
                </v-list-item-title>
              </v-list-item-content>
            </v-list-item>
            <v-list-item  @click="confirmarRechazo(item)" v-if="callReject">
              <v-list-item-content>
                <v-list-item-title>
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon class="mr-2"
                          v-bind="attrs" v-on="on">
                        mdi-block-helper
                      </v-icon>
                      {{ $t('tReject') }}
                    </template>
                    <span>{{ $t('tReject') }}</span>
                  </v-tooltip>
                </v-list-item-title>
              </v-list-item-content>
            </v-list-item>
            <v-list-item v-if="callDelete"
              @click="confirmarDelete(item)"
              :disabled="item.solicitudesVacaciones.estadoVacaciones.estado !== 'Pendiente' &&
                      item.solicitudesVacaciones.estadoVacaciones.estado !== 'Validada'">
              <v-list-item-content>
                <v-list-item-title> 
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                        <v-icon
                              color="error"
                              class="mr-2"
                              v-bind="attrs"
                              v-on="on"
                              :disabled="item.solicitudesVacaciones.estadoVacaciones.estado !== 'Pendiente' &&
                                          item.solicitudesVacaciones.estadoVacaciones.estado !== 'Validada'" >
                          mdi-delete                         
                        </v-icon>
                        <span>{{ $t('ttCancelRequest') }}</span>
                    </template>
                    <span>{{ $t('ttCancelRequest') }}</span>
                  </v-tooltip>
                </v-list-item-title>
              </v-list-item-content>
            </v-list-item>   
          </v-list>
        </v-menu>
      </template>

      <template v-slot:expanded-item="{ item }">
        <td :colspan="headers.length">
          <div class="row">
            <div class="col m1" >
              <h3>{{ $t('lVacationPeriods') }}</h3>
              <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                {{new Date(periodo.fechaInicio).toLocaleDateString($t('lDateStringFormat').toString())}} -  {{new Date(periodo.fechaFin).toLocaleDateString($t('lDateStringFormat').toString())}}
              </div>
            </div>
            <div class="col m1">
              <h3>{{ $t('lVacationTotalDays') }}</h3>
              <div>{{item.solicitudesVacaciones.diasPresenteConsumidos}}</div>
            </div>
            <div class="col m1"></div>
            <div class="col m1"></div>
            <div class="col m1"></div>
          </div>
        </td>
      </template>

    </v-data-table>
    <v-card color="background1" elevation="0" class="px-5">
      <v-row>
        <v-col cols="12" sm="4">
          <v-row>
            <v-subheader>Filas por página</v-subheader>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
          </v-row>
        </v-col>
        <v-col cols="12" sm="4">
          <v-pagination v-model="page" :length="pageCount"></v-pagination>
        </v-col>
        <v-spacer></v-spacer>
        <v-col cols="12" sm="4" align="right">
          <v-row justify="end">
            <v-subheader>{{elements.length}} Elementos encontrados</v-subheader>
            <p class="mb-0 mt-3 pr-3">Ir a la pagina</p>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>
  </div>

</template>

<script>
import dateFormatting from "../mixins/dateFormatting";

/* Constantes de calendario */
const DIA_CADUCIDAD = "Caducidad"
const DIA_FUTURE = "Dia Future"
const DIA_FESTIVO = "Dia Festivo"
const DIA_SELECCIONADO = "Seleccionado"

/* Constantes comunes */
const PAST = "Pasado"
const PRESENT = "Presnte"
const DAY_SELECTED = "Seleccionado"

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  name: "componenteTablaExpandible.vue",
  mixins:[dateFormatting],
  props:{
    headers:{type:Object, required:true},
    elements:{type:Object, required: true},
    search:{type:String},
    loading:{type: Boolean},
    callAccept:{type:Function},
    callReject:{type:Function},
    callDelete:{type:Function},
  },
  data(){
    return{
      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
    }
  },
  methods:{
    confirmarRechazo(item){
      this.callReject(item)
    },
    confirmarValidate(item){
      this.callAccept(item)
    },
    confirmarDelete(item){
      this.callDelete(item)
    },
    statusColorRenderer: function (status){
      switch (status.estado){
        case ESTADO_CANCELADA: return this.estadosVacaciones.cancelada.color
        case ESTADO_VALIDADA: return this.estadosVacaciones.validada.color
        case ESTADO_DISFRUTADA: return this.estadosVacaciones.disfrutada.color
        case ESTADO_RECHAZADA: return this.estadosVacaciones.rechazadaPL.color
        case ESTADO_PENDIENTE: return this.estadosVacaciones.pendientePL.color
        case ESTADO_DISFRUTADA_PENDIENTE: return this.estadosVacaciones.disfrutadaPendiente.color
      }
    }

  }
}
</script>

<style scoped>
.selectSize {
  max-width: 75px;
}
</style>
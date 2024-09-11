<template>
  <div>
    <v-card elevation="0" class="rounded-xl mt-5 mr-3 ml-3 px-3" tile color="background3">
      <v-row v-if="titleTable" class="px-4 pt-5 mx-0">
        <div>
          <h3>{{titleTable}}</h3>
        </div>
      </v-row>
      <v-row class="d-flex flex-row justify-space-between px-sm-5 mb-2">
        <v-row class="mt-3">
          <v-subheader class="pr-0">{{this.$t('lRowsPerPage')}}</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 " style="max-width: 90px"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-none d-md-flex">{{ elements.length }} {{$t('lElementsFounded')}}</v-subheader>
          <p class="mb-0 mt-4 pr-0">{{$t('lGoToPage')}}</p>
          <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0" style="max-width: 90px" ></v-select>
        </v-row>
      </v-row>
      <!-- buscador de vista rentabilidad -->
      <v-card-title v-if="flagDMI">
              <v-text-field class="text-field-class"
                            v-model="dataSearched"
                            append-icon="mdi-magnify"
                            outlined
                            :label="$t('lConsultsFilter')"
                            >
              </v-text-field>
            </v-card-title>
    <v-data-table
        :headers="headers"
        :items="elements"
        :search="dataSearched"
        :page.sync="page"
        hide-default-footer  @page-count="pageCount = $event" :items-per-page="itemsPerPage"
        :loading="loading"
        :class="{headerTablaDark: isDark, headerTablaLight: !isDark, scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark}"
        :loading-text="$t('lOnlyLoading')"
        :no-reults="this.elements.length===0"
        :no-data-text="this.$t('tNoDataAvailable')"
        :header-props="{ sortIcon: null }"
        sort-by="fechaAlta"
        show-expand
        class="elevation-0 mt-3 mb-3"
        :item-key="this.keyTable"
        >
      <!-- Distribucion Mensual de Ingresos -->
      <template v-slot:[`item.unitExecution`]="{ item }">
        <tooltip-tabla
          :tooltipText= "item.unitExecution"
          textMaxLength= 25
        ></tooltip-tabla>
      </template>
      <template v-slot:[`item.name`]="{ item }">
        <tooltip-tabla
          :tooltipText= "item.name"
          textMaxLength= 25
        ></tooltip-tabla>
      </template>
      <template v-slot:[`item.developmentType`]="{ item }">
        <tooltip-tabla
          :tooltipText= "item.developmentType"
          textMaxLength= 25
        ></tooltip-tabla>
      </template>
      <template v-slot:[`item.client`]="{ item }">
        <tooltip-tabla
          :tooltipText= "item.client"
          textMaxLength= 25
        ></tooltip-tabla>
      </template>
      <!-- Fechas de Distribución Mensual de Ingresos -->
      <template v-if="flagDMI" v-slot:[`item.fechaInicio`]="{ item }"> {{ item.fechaInicio.split('/').join('.') }} </template>
      <template v-if="flagDMI" v-slot:[`item.fechaFin`]="{ item }"> {{ item.fechaFin.split('/').join('.') }} </template>
      <template v-if="flagDMI" v-slot:[`item.fechaGarantia`]="{ item }"> {{ item.fechaGarantia.split('/').join('.') }} </template>
      <!------------------>

      <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{ item }">
        <tooltip-tabla
          :tooltipText= "item.solicitudesVacaciones.empleado.nombre + ' ' + item.solicitudesVacaciones.empleado.primerApellido + ' ' + item.solicitudesVacaciones.empleado.segundoApellido"
          textMaxLength= 25
        ></tooltip-tabla>
      </template>

      <template v-slot:[`item.empleado`]="{ item }">
        <tooltip-tabla
          :tooltipText= "item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido"
          textMaxLength= 25
        ></tooltip-tabla>
      </template>



      <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
        {{ (new Date(item.solicitudesVacaciones.fechaAlta).toISOString().substring(0,10).split('-').reverse().join('.')) }}
      </template>

      <template v-slot:[`item.periodosVacaciones`]="{item}">
        {{ item.periodosVacaciones.length}}
      </template>

      <template v-slot:[`item.estadoVacaciones`]="{item}">
        <v-tooltip content-class="custom-tooltip" bottom>
          <template v-slot:activator="{ on, attrs }">
            <span
                v-bind="attrs"
                v-on="on"
            >
              {{item.estadoVacaciones.estado}}
            </span>
          </template>
          <span>{{item.estadoVacaciones.descripcion}}</span>
        </v-tooltip>
      </template>

      <template v-slot:[`item.solicitudesVacaciones.estadoVacaciones`]="{item}">
        <v-tooltip content-class="custom-tooltip" bottom>
          <template v-slot:activator="{ on, attrs }">
            <span v-bind="attrs" v-on="on">
              {{item.solicitudesVacaciones.estadoVacaciones.estado}}
            </span>
          </template>
          <span>{{item.solicitudesVacaciones.estadoVacaciones.descripcion}}
                <br>{{item.validadoresRestantesString}}
          </span>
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
                  <v-tooltip content-class="custom-tooltip" top>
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
                  <v-tooltip content-class="custom-tooltip" top>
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
                  <v-tooltip content-class="custom-tooltip" top>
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
            <v-list-item @click="confirmarRevisar(item)" v-if="callCheck">
              <v-list-item-content>
                <v-list-item-title>
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon class="mr-2" v-bind="attrs" v-on="on">
                        mdi-check
                      </v-icon>
                      {{ $t('tReview') }}
                    </template>
                    <span>{{ $t('tReview') }}</span>
                  </v-tooltip>
                </v-list-item-title>
              </v-list-item-content>
            </v-list-item>
          </v-list>
        </v-menu>
      </template>
      <!-- Expandible de Distribución Mensual de Ingresos -->
      <template v-slot:[`item.code`]="{item}">
        <span class="text_light" style="font-weight: bold">{{ item.code }}</span>
      </template>

      <template v-if="flagDMI" v-slot:expanded-item="{ headers, item }" >
                <td :colspan="headers.length" >
                  <v-data-table :items="listFinal(item.months)"
                                :headers="headersDatails"
                                :hide-default-footer="(item.months.length < 10 ? true : false)"
                                class="elevation-1 mb-5 mt-5"
                                :no-data-text="$t('tNoDataAvailable')"
                                >
                    <template v-slot:[`item.progress`]="{ item }"> {{ item.progress +'%' }} </template>
                    <template v-slot:[`item.earnings`]="{ item }"> {{ formatterEuro(item.earnings) }} </template>
                  </v-data-table>
                </td>
      </template>
      <!----------------------- ------------------->
      <template v-else v-slot:expanded-item="{ item }">
        <td :colspan="headers.length">
          <div class="row py-2" >
            <div class="col p-2 " >
              <span class="font-weight-bold">{{ $t('lVacationPeriods') }}</span>
              <div class="mt-1" v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                {{new Date(periodo.fechaInicio).toISOString().substring(0,10).split('-').reverse().join('.') }} -  {{new Date(periodo.fechaFin).toISOString().substring(0,10).split('-').reverse().join('.') }}
              </div>
            </div>
            <div class="col p-2" v-if="item.solicitudesVacaciones">
              <span class="font-weight-bold">{{ $t('lVacationTotalDays') }}</span>
              <div class="mt-1">{{item.solicitudesVacaciones.diasPresenteConsumidos}}</div>
            </div>
            <div class="col p-2" v-if="callShowSolape">
              <span class="font-weight-bold align-end">{{ $t('lSeeOverlap') }}</span>
              <v-checkbox  class="mt-1" v-model="item.showSolape" @change="confirmarVerSolape(item)"></v-checkbox>
            </div>
          </div>
        </td>
      </template>
    </v-data-table>
    </v-card>
    <v-card color="background1" elevation="0" class="px-5">
      <v-row class="mt-3 d-flex flex-row justify-space-between">
        <v-col cols="auto">
          <v-row>
            <p class="mb-0 mt-3 pr-0">{{this.$t('lRowsPerPage')}}</p>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0" style="max-width: 90px"></v-select>
          </v-row>
        </v-col>
        <v-col cols="auto" class="custom-pagination" >
          <v-pagination v-if="deshabilitarPaginacion(pageCount)"  v-model="page" :length="pageCount" :total-visible="5" class="mt-n2"></v-pagination>
        </v-col>
        <v-col cols="auto" md="auto" v-if="deshabilitarPaginacion(pageCount)" class="mr-0">
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0">{{this.$t('lGoToPage')}}</p>
            <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0" style="max-width: 90px" ></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>

  </div>

</template>

<script>
import dateFormatting from "../mixins/dateFormatting";
import TooltipTabla from '@/components/ui/TooltipTabla.vue'

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  name: "ComponenteTablaExpandible.vue",
  mixins:[dateFormatting],
  props:{
    headers:{type:Array, required:true},
    elements:{type:Array, required: true},
    search:{type:String},
    titleTable:{type:String},
    keyTable:{type:String},
    loading:{type: Boolean},
    callAccept:{type:Function},
    callReject:{type:Function},
    callDelete:{type:Function},
    callCheck:{type:Function},
    callShowSolape:{type:Function},
    flagDMI: {type:Boolean},
    headersDatails: {type: Array},

  },
  components: {
    TooltipTabla
  },
  data(){
    return{
      dataSearched: '',
      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
      expanded: [],
    }
  },
  methods:{

    formatterEuro(value) {
     let result = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR'})
     return result.format(value)
    },

    listFinal(listMoths) {
      let list = [];
      for (let i = 0; i < listMoths.length / 2; i++){
        let ob = {
          month: listMoths[i].month,
          progress: listMoths[i].progress,
        }
        if (i === listMoths.length / 2 - 1){
          ob.earnings = listMoths[listMoths.length / 2].earnings
        }
        else {
          ob.earnings = listMoths[i + (listMoths.length / 2) + 1].earnings
        }
        list.push(ob);
      }

      /* Comentado por posibles fallos
      listMoths.forEach(function(mes) {
        // Creamos un nuevo objeto vacío para cada mes, con copias independientes
        let ob = {
          month: mes.month,
        };

        let nombreMes = ob["month"];
        
        // Buscamos si ya existe el mes en la lista
        let index = list.findIndex((element) => element.month === nombreMes);
        ob.progress = 
        if (index !== -1) {
          // Si ya existe, hacemos una copia profunda del objeto existente
          let existingObj = JSON.parse(JSON.stringify(list[index]));
          
          // Solo actualizamos progress si hay un nuevo valor
          if (ob.progress !== undefined) {
            existingObj.progress = ob.progress;
          }
          // Solo actualizamos earnings si hay un nuevo valor
          if (ob.earnings !== undefined) {
            existingObj.earnings = ob.earnings;
          }

          // Actualizamos el objeto en la lista con la versión fusionada
          list[index] = existingObj;
          
        } else {
          // Si no existe el mes, agregamos un nuevo objeto, evitando referencias compartidas
          list.push(JSON.parse(JSON.stringify(ob)));
        }
      });*/

      return list;
    },    confirmarVerSolape(item){
      this.callShowSolape(item)
    },
    confirmarRevisar(item){
      this.callCheck(item)
    },
    confirmarRechazo(item){
      this.callReject(item)
    },
    confirmarValidate(item){
      this.callAccept(item)
    },
    confirmarDelete(item){
      this.callDelete(item)
    },
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    deshabilitarPaginacion(pageCount){
      return pageCount != 1;
    },
  },computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
    computedSearch(){
      return this.search;
    }
  }
}
</script>

<style scoped></style>
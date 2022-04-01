<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <div class="ma-5">
      <v-card tile elevation="4">
        <v-card-title>


              <v-col cols="12" sm="6" lg="2">
              <!--    Filtro por unidades de ejecución-->
              <v-text-field outlined
                            class="text-field-class mt-4" :value="unidadesEjecucionSelectedIds"
                            type="text" clearable
                            append-icon="mdi-magnify"
                            :label="$t('lRoleFilterByEU')"
                            @click="dialogEUSelector=true"

                            @click:clear="unidadesEjecucionSelectedIds=[];unidadesEjecucionSelected=[];getProjects"
              ></v-text-field>
              <UnidadesEjecucionSelector
                  outlined
                  class="text-field-class"
                  :dialogUnidadesEjecucionSelector.sync="dialogEUSelector"
                  :unidadesSelected.sync="unidadesEjecucionSelected"
                  :unidades-ejecucion-list.sync="unidadesEjecucionList"
                  :singleSelection="false"
                  @cancel="dialogEUSelector=false"
                  @save="saveEUSelector"
              >
              </UnidadesEjecucionSelector>
              </v-col>
              <v-col cols="12" sm="6" lg="2" >

                <!--          Filtro por responsables técnico-->
                <v-text-field outlined
                              class="text-field-class mt-4"
                              v-if="rtFilterActive"
                              :value="rtsSelectedIds"
                              type="text" clearable
                              append-icon="mdi-magnify"
                              :label="$t('lFilterByRt')"

                              @click="dialogRTsSelector=true"
                              @click:clear="rtsSelected=[]; rtsSelectedIds=[]"
                >
                </v-text-field>
                <empleado-selector
                    :dialogEmpleadoSelector.sync="dialogRTsSelector"
                    :empleadoSelected.sync="rtsSelected"
                    :empleadosList.sync="rtsList"
                    :page-title="this.$t('tSelectRT')"
                    :singleSelection="false"
                    @cancel="dialogRTsSelector = false;"
                    @save="saveRTsSelector"
                >
                </empleado-selector>
              </v-col>
              <v-col cols=12 xs="12" sm="6" lg="2">

                <!--          Filtros por responsables comerciales-->
                <v-text-field outlined
                              class="text-field-class mt-4"
                              v-if="rcFilterActive"
                              :value="rcsSelectedIds"
                              type="text" clearable
                              append-icon="mdi-magnify"
                              :label="$t('lFilterByRc')"

                              @click="dialogRCsSelector=true"
                              @click:clear="rcsSelected=[]; rcsSelectedIds=[]"
                >
                </v-text-field>
                <empleado-selector
                    :dialogEmpleadoSelector.sync="dialogRCsSelector"
                    :empleadoSelected.sync="rcsSelected"
                    :empleadosList.sync="rcsList"
                    :page-title="this.$t('tSelectRC')"
                    :singleSelection="false"
                    @cancel="dialogRCsSelector = false;"
                    @save="saveRCsSelector"
                >
                </empleado-selector>
              </v-col>


                <v-checkbox
                    v-model="filterActive"
                    class="mb-6"
                    hide-details
                    :label="$t('lSeeActives2')"
                    @change="toggleFilterCheckbox"
                ></v-checkbox>



                <v-spacer></v-spacer>


                <div class="mb-2">
                  <v-spacer></v-spacer>
                  <v-btn

                      hide-details
                      color="primary"
                      @click="addItem()"
                  >{{ $t('bAdd') }}
                  </v-btn>

                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">

                      <v-btn
                          class=" ma-3"
                          right
                          :loading="loadingExcel"
                          @click="confirmExport"
                          v-bind="attrs"
                          v-on="on"
                          color="primary"
                      >{{ $t('bExport') }}
                      </v-btn>

                    </template>
                    <span>{{$t('ttExcelExport')}}</span>
                  </v-tooltip>
                </div>












        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
            :headers="headers"
            :items="projectsItems"
            :loading-text="$t('lLoading')"
            :no-data-text="$t('tNoDataFound')"
            :footer-props="footerProps"
            :options.sync="optionsTable"
            :server-items-length="optionsTable.totalItems"
            :loading="showLoading"
            mobile-breakpoint="800"
            @update:page="this.getProjects"
            @update:items-per-page="this.getProjects"
            @update:sort-by="this.getProjects"
            @update:sort-desc="this.getProjects">

          <!--  Filtros      -->
          <template v-slot:body.prepend v-if="filterMultiStatus">
            <tr>
<!--              Filtro por codigo-->
              <td :width="headers[0].width" style="white-space: nowrap; overflow: hidden;">
                <v-text-field v-model="searchVariableByCode" type="text" clearable
                              :hint="'Filtrar por '+headers[0].text ">
                  <template v-slot:label>
                    <v-icon style="vertical-align: middle">mdi-magnify</v-icon>
                  </template>
                </v-text-field>
              </td>
<!--              Filtro por nombre-->
              <td :width="headers[1].width" style="white-space: nowrap; overflow: hidden;">
                <v-text-field v-model="searchVariableByName" type="text" clearable
                              :hint="'Filtrar por '+headers[1].text">
                  <template v-slot:label>
                    <v-icon style="vertical-align: middle">mdi-magnify</v-icon>
                  </template>
                </v-text-field>
              </td>
<!--              Filtro por código padre-->
              <td :width="headers[2].width" style="white-space: nowrap; overflow: hidden;">
                <v-text-field v-model="proyectosPadreSelectedFilter" type="text" clearable
                              :hint="'Filtrar por '+headers[2].text ">
                  <template v-slot:label>
                    <v-icon style="vertical-align: middle">mdi-magnify</v-icon>
                  </template>
                </v-text-field>
                <proyecto-selector
                    :dialog-proyecto-selector.sync="dialogProyectoSelector"
                    :proyecto-selected.sync="proyectosPadreSelectedModal"
                    :proyectosList.sync="proyectosPadreList"
                    @cancel="dialogProyectoSelector=false"
                    @save="saveProyectoSelector"
                    :singleSelection="false"

                />
              </td>

<!--              Filtro por fecha de inicio (va por rango)-->
              <td :width="headers[3].width" style="white-space: nowrap; overflow: hidden;">

                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarStartDateStartActive"
                    ref="menuStartDateStart"
                    :close-on-content-click="false"
                    transition="scale-transition"
                    :return-value.sync="filterStartDateDesde"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterStartDateDesdeFormatted" readonly clearable
                                  :hint="headers[3].text  + ' ' + $t('lFrom') "
                                  :placeholder="$t('lFrom')"
                                  v-bind="attrs" v-on="on" @click:clear="filterStartDateDesde=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarStartDateStartActive"
                      v-model="filterStartDateDesde"
                      :max="filterStartDateHasta"
                      no-title
                      width="300"
                      locale="es-ES"
                      first-day-of-week="1"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarStartDateStartActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuStartDateStart.save(filterStartDateDesde)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>

                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarStartDateEndActive"
                    ref="menuStartDateEnd"
                    :close-on-content-click="false"
                    :return-value.sync="filterStartDateHasta"
                    transition="scale-transition"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterStartDateHastaFormatted" readonly clearable
                                  :hint="headers[3].text  + ' ' + $t('lTo') "
                                  :placeholder="$t('lTo')"
                                  v-bind="attrs" v-on="on" @click:clear="filterStartDateHasta=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarStartDateEndActive"
                      v-model="filterStartDateHasta"
                      :min="filterStartDateDesde"
                      width="300"
                      no-title
                      locale="es-ES"
                      first-day-of-week="1"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarStartDateEndActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuStartDateEnd.save(filterStartDateHasta)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>

              </td>
<!--              Filtro por fecha fin (va por rango)-->
              <td :width="headers[4].width" style="white-space: nowrap; overflow: hidden;">
                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarEndDateStartActive"
                    ref="menuEndDateStart"
                    :close-on-content-click="false"
                    :return-value.sync="filterEndDateDesde"
                    transition="scale-transition"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterEndDateDesdeFormatted" readonly clearable
                                  :hint="headers[4].text  + ' ' + $t('lFrom') "
                                  :placeholder="$t('lFrom') "
                                  v-bind="attrs" v-on="on" @click:clear="filterEndDateDesde=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarEndDateStartActive"
                      v-model="filterEndDateDesde"
                      :max="filterEndDateHasta"
                      no-title
                      width="300"
                      locale="es-ES"
                      first-day-of-week="1"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarEndDateStartActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuEndDateStart.save(filterEndDateDesde)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>

                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarEndDateEndActive"
                    ref="menuEndDateEnd"
                    :close-on-content-click="false"
                    :return-value.sync="filterEndDateHasta"
                    transition="scale-transition"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterEndDateHastaFormatted" readonly clearable
                                  :hint="headers[4].text  + ' ' + $t('lTo') "
                                  :placeholder="$t('lTo')"
                                  v-bind="attrs" v-on="on" @click:clear="filterEndDateHasta=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarEndDateEndActive"
                      v-model="filterEndDateHasta"
                      :min="filterEndDateDesde"
                      no-title
                      width="300"
                      locale="es-ES"
                      first-day-of-week="1"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarEndDateEndActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuEndDateEnd.save(filterEndDateHasta)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>
              </td>
              <!--Filtro por fecha de garantía por rango-->
              <td :width="headers[5].width">
                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarWarrantyDateStartActive"
                    ref="menuWarrantyDateStart"
                    :close-on-content-click="false"
                    transition="scale-transition"
                    :return-value.sync="filterWarrantyDateDesde"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterWarrantyDateDesdeFormatted" readonly clearable
                                  :hint="headers[5].text  + ' ' + $t('lFrom') "
                                  :placeholder="$t('lFrom')"
                                  v-bind="attrs" v-on="on" @click:clear="filterWarrantyDateDesde=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarWarrantyDateStartActive"
                      v-model="filterWarrantyDateDesde"
                      :max="filterWarrantyDateHasta"
                      no-title
                      width="300"
                      locale="es-ES"
                      first-day-of-week="1"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarWarrantyDateStartActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuWarrantyDateStart.save(filterWarrantyDateDesde)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>

                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarWarrantyDateEndActive"
                    ref="menuWarrantyDateEnd"
                    :close-on-content-click="false"
                    :return-value.sync="filterWarrantyDateHasta"
                    transition="scale-transition"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterWarrantyDateHastaFormatted" readonly clearable
                                  :hint="headers[5].text  + ' ' + $t('lTo') "
                                  :placeholder="$t('lTo')"
                                  v-bind="attrs" v-on="on" @click:clear="filterWarrantyDateHasta=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarWarrantyDateEndActive"
                      v-model="filterWarrantyDateHasta"
                      :min="filterWarrantyDateDesde"
                      width="300"
                      no-title
                      locale="es-ES"
                      first-day-of-week="1"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarWarrantyDateEndActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuWarrantyDateEnd.save(filterWarrantyDateHasta)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>
              </td>
<!--              Filtro por estado de proyecto-->
              <td :width="headers[6].width" style="white-space: nowrap; overflow: hidden;">
                <v-autocomplete v-model="estadosSelected" type="text" clearable
                                :items="estadosProyecto"
                                multiple
                                item-text="nombre"
                                item-value="idEstadoProyecto">
                  <template v-slot:label>
                    <v-icon style="vertical-align: middle">mdi-magnify</v-icon>
                  </template>
                </v-autocomplete>
              </td>
<!--          Filtro por clientes-->
              <td :width="headers[7].width" style="white-space: nowrap; overflow: hidden;">
                <v-text-field
                    :value="clientesSelectedFilter"
                    @click="dialogListaClientes=true"
                    readonly
                    clearable
                    :hint="'Filtrar por '+headers[7].text"
                    @click:clear="clientesSelectedFilter=[];clientesSelectedModal=[]"
                >
                  <template v-slot:label>
                    <v-icon style="vertical-align: middle">mdi-magnify</v-icon>
                  </template>
                </v-text-field>
                <ClientesSelectorWithFrontPagination
                    :dialogListaClientes.sync="dialogListaClientes"
                    :clientSelected.sync="clientesSelectedModal"
                    :clientesList.sync="clientesAll"
                    :singleSelect="false"
                    :only-clients-of-active-projects="filterActive"
                    @cancel="dialogListaClientes = false"
                    @save="saveClienteSelector"
                    class="elevation-2"
                />
              </td>
<!--              Filtro por equipo vacío -->
              <td :width="headers[8].width">
                <v-switch v-model="filterEquipoTrabajo">
                </v-switch>
              </td>
              <!--Filtro por oferta vacío -->
              <td :width="headers[9].width">
                <v-switch v-model="filterOferta">
                </v-switch>
              </td>
              <!--Filtro por pedido vacío -->
              <td :width="headers[10].width">
                <v-switch v-model="filterPedido">
                </v-switch>
              </td>
              <!-- Columna de acciones con un boton para buscar -->
              <td :width="headers[11].width" style="text-align: center; padding-right: 30px">
                <v-btn
                    hide-details
                    color="primary"
                    @click="clickSearchButton"
                >{{ $t('bSearch') }}
                </v-btn>
              </td>
            </tr>
          </template>

          <!--  Formatos de fechas       -->
          <template v-slot:[`item.proyecto.fechaInicio`]="{ item }">
            <span v-if="item.proyecto.fechaInicio != null">{{
                item.proyecto.fechaInicio.split('-').reverse().join('/')
              }}</span>
          </template>
          <template v-slot:[`item.proyecto.fechaFin`]="{ item }">
            <span v-if="item.proyecto.fechaFin != null">{{
                item.proyecto.fechaFin.split('-').reverse().join('/')
              }}</span>
          </template>
          <template v-slot:[`item.proyecto.fechaGarantia`]="{ item }">
            <span v-if="item.proyecto.fechaGarantia != null">{{
                item.proyecto.fechaGarantia.split('-').reverse().join('/')
              }}</span>
          </template>
          <!-- Icono de equipo de trabajo-->
          <template v-slot:[`item.tieneEquipoTrabajo`]="{ item }">
            <span>
               <v-icon color="blue" v-if="item.tieneEquipoTrabajo === true">mdi-account-group</v-icon>
            </span>
          </template>
          <!--  Icono de oferta       -->
          <template v-slot:[`item.tieneOferta`]="{ item }">
            <span>
               <v-icon color="blue" v-if="item.tieneOferta === true">mdi-file-word</v-icon>
            </span>
          </template>
          <!-- Icono de Pedido         -->
          <template v-slot:[`item.tienePedido`]="{ item }">
            <span>
               <v-icon color="blue" v-if="item.tienePedido === true">mdi-file-excel</v-icon>
            </span>
          </template>
          <!-- Accion edición -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    :color="item.fechaBaja? 'secondary':'primary'"
                    :disabled="!!item.fechaBaja"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('tEditProyect') }}</span>
            </v-tooltip>
          </template>
          <template v-slot:[`footer.page-text`]="props">
            {{ props.pageStart }}-{{ props.pageStop }} {{ $t('lFooterOf') }} {{ props.itemsLength }}
          </template>
        </v-data-table>
      </v-card>
    </div>
  </div>
</template>

<script>
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
import {estadosProyectoService} from "@/services/mantenimiento/estadosProyecto.service";
import empleadoSelector from "@/components/EmpleadoSelector";
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector";
import ClientesSelectorWithFrontPagination from "@/components/ClientesSelectorWithFrontPagination";
import {clientesService} from "@/services/mantenimiento/clientes.service";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service";
import {gestionarAvisos, mostrarMensajeError, mostrarSolicitudConfirmarOperacion} from "../../mixins/gestionAvisos";
import proyectoSelector from "@/components/ProyectoSelector";


export default {
  name: 'gestionProyectos',
  components:{
    UnidadesEjecucionSelector,
    ClientesSelectorWithFrontPagination,
    empleadoSelector,
    proyectoSelector,
  },
  data() {
    return {
      optionsTable: {
        page: 1,
        itemsPerPage: 20,
        totalItems: 0,
        sortBy: ['proyecto.idProyecto'],
        sortDesc: [true],
        sorting: 'proyecto.idProyecto' + ',' + 'asc'
      },
      projectsItems: [],
      filterActive: true,
      filterOptions: [],
      editedItem: {
        proyecto: {
          idProyecto: -1
        }
      },
      showLoading:false,
      //Para el selector de proyectos
      dialogProyectoSelector:false,
      proyectosPadreSelectedFilter:[],
      proyectosPadreSelectedModal:[],
      proyectosPadreList: [],
      //Para el modal de seleccionar unidades de ejecución
      dialogEUSelector:false,
      unidadesEjecucionSelected: [],
      unidadesEjecucionSelectedIds:[],
      unidadesEjecucionList:[],
      //Para el modal de seleccionar RTs
      rtFilterActive:false,
      rtsSelected:[],
      rtsSelectedIds:[],
      rtsList:[],
      dialogRTsSelector:false,
      //Para el modal de filtrar por RC
      rcFilterActive:false,
      rcsSelected:[],
      rcsSelectedIds:[],
      rcsList:[],
      dialogRCsSelector:false,
      //Para el modal de filtro por clientes
      clientesAll:[],
      clientesSelectedModal:[],
      clientesSelectedFilter:[],
      dialogListaClientes: false,
      //Para saber si se está esperando a recibir la lista de proyectos del servidor
      waitingForProjects: false,
      //Variables para los filtros de búsqueda
      filterMultiStatus: true,
      filterStartDateDesde:'',
      filterStartDateHasta:'',
      filterEndDateDesde:'',
      filterEndDateHasta:'',
      filterWarrantyDateDesde:'',
      filterWarrantyDateHasta:'',
      filterEquipoTrabajo: false,
      filterOferta:false,
      filterPedido:false,
      //
      calendarStartDateStartActive:false,
      calendarStartDateEndActive:false,
      calendarEndDateStartActive:false,
      calendarEndDateEndActive:false,
      calendarWarrantyDateStartActive:false,
      calendarWarrantyDateEndActive:false,
      estadosProyecto: [],
      estadosSelected:[],
      searchVariableByCode: '',
      searchVariableByName: '',
      loadingExcel: false,

      headers: [
        {
          text: this.$t('lCode'),
          value: 'proyecto.idProyecto',
          align: 'center',
          sortable: true,
          filterable: true,
          width: '5%'
        },
        {
          text: this.$t('lName'),
          value: 'proyecto.nombre',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '15%'
        },
        {
          text: this.$t('lCodeFather'),
          value: 'proyecto.proyectoPadre.idProyecto',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lStartDate'),
          value: 'proyecto.fechaInicio',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lEndDate'),
          value: 'proyecto.fechaFin',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lWarrantyDate'),
          value: 'proyecto.fechaGarantia',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lState'),
          value: 'proyecto.estadoProyecto.nombre',
          align: 'start',
          sortable: false,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lClient'),
          value: 'proyecto.cliente.nombre',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lTeam'),
          value: 'tieneEquipoTrabajo',
          align: 'center',
          sortable: false,
          filterable: false,
          width: '5%'
        },
        {
          text: this.$t('lOffer'),
          value: 'tieneOferta',
          align: 'center',
          sortable: false,
          filterable: false,
          width: '5%'
        },
        {
          text: this.$t('lOrder'),
          value: 'tienePedido',
          align: 'center',
          sortable: false,
          filterable: false,
          width: '5%'
        },
        {
          text: this.$t('lActions'),
          value: 'actions',
          align: 'center',
          sortable: false,
          filterable: false,
          width: '5%'
        }
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20]
      },
      defaultProject: {
        idProyecto: -1
      }
    }
  },
  methods: {
    addItem() {
      this.$router.push('/intranet/gestionProyectos/proyecto/');
    },
    editItem(item) {
      this.editedIndex = this.projectsItems.indexOf(item)
      this.editedItem = Object.assign({}, item)
      let idProyectoEdit = this.editedItem.proyecto.idProyecto.toString();
      this.$router.push('/intranet/gestionProyectos/proyecto/' + idProyectoEdit);
      console.log(this.$router.currentRoute.fullPath)
    },
    getProjects() {
      this.projectsItems = []
      this.showLoading = true
      this.sorting()
      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page-1
      if (!this.waitingForProjects){
        this.waitingForProjects=true
        let params = {
          pagination:optionsAux,
          activos: this.filterActive,
          unidadesEjecucion: this.unidadesEjecucionSelectedIds.toString(),
          searchByCode: this.searchVariableByCode,
          searchByName: this.searchVariableByName,
          proyectosPadreSelectedIds:this.proyectosPadreSelectedFilter,
          filterStartDateDesde: this.filterStartDateDesde,
          filterStartDateHasta: this.filterStartDateHasta,
          filterEndDateDesde: this.filterEndDateDesde,
          filterEndDateHasta: this.filterEndDateHasta,
          estados: this.estadosSelected.toString(),
          clientesSelectedIds: this.clientesSelectedFilter.toString(),
          rtsSelectedIds: this.rtsSelectedIds.toString(),
          rcsSelectedIds: this.rcsSelectedIds.toString(),
          filterWarrantyDateDesde: this.filterWarrantyDateDesde,
          filterWarrantyDateHasta: this.filterWarrantyDateHasta,
          filterEquipoTrabajo: this.filterEquipoTrabajo,
          filterOferta: this.filterOferta,
          filterPedido: this.filterPedido,
        }
        gestionProyectosService.retrieveProjects(params)
            .then((response) => {
              this.waitingForProjects=false
              this.projectsItems = response.data.content
              // Paginacion
              this.optionsTable.totalItems = response.data.totalElements
              this.showLoading=false
            })
            .catch((error) => {
              this.waitingForProjects=false
                gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
              this.showLoading=false
            })
      }
    },
    confirmExport(){

      if(this.unidadesEjecucionSelectedIds.toString().length == 0 &&
          this.rtsSelectedIds.toString().length == 0 &&
          this.rcsSelectedIds.toString().length == 0 &&
          this.searchVariableByCode.toString().length == 0 &&
          this.searchVariableByName.toString().length == 0 &&
          this.proyectosPadreSelectedFilter.toString().length == 0 &&
          this.estadosSelected.toString().length == 0 &&
          this.clientesSelectedFilter.toString().length == 0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportProjects'),this.$t('lExportProjects'),
            this.$t('bCancel').toUpperCase(),this.$t('bExport').toUpperCase()).then((result) => {
          if (result.isConfirmed) {
            this.exportProjects()
          }
        })
      }else{
        if(this.projectsItems == 0){
          gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lDataError'))
        }else{
          this.exportProjects()
        }
      }
    },
    exportProjects(){

        this.sorting()
        let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
        optionsAux.page = optionsAux.page-1
        if (!this.waitingForProjects){
          this.waitingForProjects=true
          let params = {
            pagination:optionsAux,
            activos: this.filterActive,
            unidadesEjecucion: this.unidadesEjecucionSelectedIds.toString(),
            searchByCode: this.searchVariableByCode,
            searchByName: this.searchVariableByName,
            proyectosPadreSelectedIds:this.proyectosPadreSelectedFilter,
            filterStartDateDesde: this.filterStartDateDesde,
            filterStartDateHasta: this.filterStartDateHasta,
            filterEndDateDesde: this.filterEndDateDesde,
            filterEndDateHasta: this.filterEndDateHasta,
            estados: this.estadosSelected.toString(),
            clientesSelectedIds: this.clientesSelectedFilter.toString(),
            rtsSelectedIds: this.rtsSelectedIds.toString(),
            rcsSelectedIds: this.rcsSelectedIds.toString(),
            filterWarrantyDateDesde: this.filterWarrantyDateDesde,
            filterWarrantyDateHasta: this.filterWarrantyDateHasta,
            filterEquipoTrabajo: this.filterEquipoTrabajo,
            filterOferta: this.filterOferta,
            filterPedido: this.filterPedido,
          }
          gestionProyectosService.exportProjects(params)
              .then((response) => {
                try{
                  this.loadingExcel = false
                  this.waitingForProjects = false
                  const url = window.URL.createObjectURL(new Blob([response.data]));
                  const link = document.createElement('a');
                  link.href = url;
                  link.setAttribute('download', 'ConsultaProyectos.xlsx');
                  document.body.appendChild(link);
                  link.click();
                }
                catch (e){}
              })
              .catch((error) => {
                gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                this.loadingExcel = false
              })
        }

    },
    getEstadosProyecto() {
      estadosProyectoService.getEstadosProyectoForActiveOrAllProjects(this.filterActive)
          .then((response) => {
            this.estadosProyecto = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    //Antiguamente se utilizaba un selector de proyectos para el filtro por proyecto padre, por razones técnicas el
    //componente ya no es adecuado para la tarea y no se puede usar, asi que se ha sustituido por un campo de texto normal
    //Dejo las funciones por si en un futuro alguien quiere volver a implementar un selector de proyectos para filtrar
    //por proyecto padre
    getProyectosPadre() {
      this.proyectosPadreList = []
      gestionProyectosService.getParentProjectsLimitedFromProjects(this.filterActive)
          .then((response) => {
            this.proyectosPadreList = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getClientes() {
      this.clientesAll = []
        clientesService.getClientesLimitedFromProjectsByUser(this.filterActive)
            .then((response) => {
              this.clientesAll = response.data
            })
            .catch((error) => {
                gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
    },
    getResponsablesTecnicos() {
      this.rtsList = []
      empleadosService.getRtsFromProjectsByUser(this.filterActive)
          .then((response) => {
            this.rtsList = response.data
            this.rtFilterActive = this.rtsList.length > 1;
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getResponsablesComerciales() {
      this.rcsList = []
      empleadosService.getRcsFromProjectsByUser(this.filterActive)
          .then((response) => {
            this.rcsList = response.data
            this.rcFilterActive = this.rcsList.length > 1;
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getUnidadesEjecucion() {
      this.rcsList = []
      unidadesEjecucionService.getListEUFromProjectsByCurrentUser(this.filterActive)
          .then((response) => {
            this.unidadesEjecucionList = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    saveClienteSelector(clienteList) {
      this.dialogListaClientes = false
      this.clientesSelectedFilter = []

      for(let cliente of clienteList){
        this.clientesSelectedFilter.push(cliente.idCliente)
      }

    },
    saveRTsSelector(empleados){
      this.rtsSelectedIds = []
      this.rtsSelected = empleados
      for(let emp of empleados) {
        this.rtsSelectedIds.push(emp.idCiaEmpleado)
      }
      this.dialogRTsSelector = false
    },
    saveRCsSelector(empleados){
      this.rcsSelectedIds = []
      this.rcsSelected = empleados
      for(let emp of empleados) {
        this.rcsSelectedIds.push(emp.idCiaEmpleado)
      }
      this.dialogRCsSelector = false
    },
    saveEUSelector(unidades){
      this.unidadesEjecucionSelectedIds = []
      this.unidadesEjecucionSelected = unidades
      for(let eu of unidades) {
        this.unidadesEjecucionSelectedIds.push(eu.idUnidadEjecucion)
      }
      this.dialogEUSelector = false
    },
    saveProyectoSelector(proyectos){
      this.dialogProyectoSelector= false
      this.proyectosPadreSelectedFilter = []

      for(let proyectoPadre of proyectos){
        this.proyectosPadreSelectedFilter.push(proyectoPadre.idProyecto)
      }
    },
    toggleFilterCheckbox() {
      this.estadosSelected = []
      this.getProjects()
      this.getEstadosProyecto()
      this.getClientes()
      this.getResponsablesTecnicos()
      this.getResponsablesComerciales()
      this.getUnidadesEjecucion()
      this.getProyectosPadre()
    },

    clickSearchButton(){
      this.getProjects()
      this.getClientes()
    },
    parseDate (date) {
      if (date==null || date ==='') return null

      return date.split('-').reverse().join('/')
    },
    sorting() {
      if (this.optionsTable.sortBy.length === 1 && this.optionsTable.sortDesc.length === 1) {
        this.optionsTable.sorting = this.optionsTable.sortBy[0] + ',' + (this.optionsTable.sortDesc[0] ? 'desc' : 'asc')
      } else {
        this.optionsTable.sorting = 'proyecto.id' + ',' + 'asc'
      }
    }
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    filterStartDateDesdeFormatted(){
      return this.parseDate(this.filterStartDateDesde)
    },
    filterStartDateHastaFormatted(){
      return this.parseDate(this.filterStartDateHasta)
    },
    filterEndDateDesdeFormatted(){
      return this.parseDate(this.filterEndDateDesde)
    },
    filterEndDateHastaFormatted(){
      return this.parseDate(this.filterEndDateHasta)
    },
    filterWarrantyDateDesdeFormatted(){
      return this.parseDate(this.filterWarrantyDateDesde)
    },
    filterWarrantyDateHastaFormatted(){
      return this.parseDate(this.filterWarrantyDateHasta)
    },
  },
  mounted() {
    this.getEstadosProyecto()
    this.getProjects()
    this.getClientes()
    this.getResponsablesTecnicos()
    this.getResponsablesComerciales()
    this.getUnidadesEjecucion()
    // this.getProyectosPadre()
  },
  created() {
    window.addEventListener('keyup', (e) => {
      if (e.origin!==null && e.key === 'Enter') {
        this.getProjects()
      }
    });
  },
}
</script>

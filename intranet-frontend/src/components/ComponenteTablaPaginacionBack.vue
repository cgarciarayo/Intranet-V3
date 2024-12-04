<template>
  <div>
    <v-card elevation="0" class="rounded-xl mt-5 mr-3 ml-3 px-3" tile color="background3">
      <v-row v-if="flagTitle" class="pt-5 ml-3 pb-5">
        <h2 class="font-weight-bold mt-1 "> {{ cardTitle }} </h2>
      </v-row>
      <!-- Cabecera para el input de búsqueda -->
      <v-card-title v-if="flagSearch">
          <v-text-field class="text-field-class"
                        outlined v-model="dataSearched"
                        append-icon="mdi-magnify"
                        :label="$t('ttSearchByNameOrCode')" 
                        single-line 
                        hide-details
                        >
          </v-text-field>
      </v-card-title>
      <v-row class="d-flex flex-row justify-space-between mb-8">
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0 hide_element1000px">{{this.$t('lRowsPerPage')}}</v-subheader>
          <v-select v-model="pageOptions.itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 " style="max-width: 90px"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-md-flex">{{totalItems}} {{$t('lElementsFounded')}}</v-subheader>
          <p class="mb-0 mt-3 pr-0 hide_element1000px">{{$t('lGoToPage')}}</p>
          <v-select v-model="pageOptions.page" :items="getArrayNumPages(totalPages)" class="px-3 mr-1 mt-2 py-0" style="max-width: 90px" @change="updateData"></v-select>
        </v-row>
      </v-row>
      <v-data-table
          class="elevation-0 table mt-3 mb-3"
          :class="{headerTablaDark: isDark, headerTablaLight: !isDark,scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark}"
          :headers="headers"
          :items="elements"
          :disable-sort="false"
          :search="dataSearched"
          :options.sync="pageOptions"
          :server-items-length="totalItems"
          :header-props="{ sortIcon: null }"
          :no-results="this.elements.length===0"
          :no-data-text="this.$t('tNoDataAvailable')"
          :loading="loadingData"
          hide-default-footer
          :loading-text="$t('lLoading')"
          @update:items-per-page="updateData"
          :sort-by.sync="optionsTable.sortBy"
          :sort-desc.sync="optionsTable.sortDesc"
      >
        <template v-slot:[`item.idCliente`]="{item}">
            <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              {{item.idCliente}}
            </span>
        </template>
        <template #[`item.fechaBajaCia`]="{ item }">
          <span v-if="item.fechaBajaCia ? item.fechaBajaCia.includes('-') : null"> {{
              item.fechaBajaCia ? item.fechaBajaCia.split('-').reverse().join('.') : null
            }} </span>
          <span v-else-if="item.fechaBajaCia ? item.fechaBajaCia.includes('/') : null">{{
              item.fechaBajaCia ? item.fechaBajaCia.split('/').join('.') : null
            }}</span>
        </template>
        <template #[`item.fechaAltaCia`]="{ item }">
          <span v-if="item.fechaAltaCia ? item.fechaAltaCia.includes('-') : null"> {{
              item.fechaAltaCia ? item.fechaAltaCia.split('-').reverse().join('.') : null
            }} </span>
          <span v-else-if="item.fechaAltaCia ? item.fechaAltaCia.includes('/') : null">{{
              item.fechaAltaCia ? item.fechaAltaCia.split('/').join('.') : null
            }}</span>
        </template>
        <!-- acciones de menu -->
        <template v-slot:[`item.actions`]="{item}">
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <span v-if="flagProyectos">
                <v-list-item @click="editItem(item)" v-if="callEdit && !(item.proyecto.fechaBaja != null || item.idCiaUsuarioBaja != null) && flagProyectos">
                    <v-list-item-content>
                      <v-list-item-title>{{ $t('ttEdit') }}</v-list-item-title>
                    </v-list-item-content>
                </v-list-item>
                <v-list-item  @click="deleteItem(item)" v-if="callDelete && !(item.proyecto.fechaBaja != null || item.idCiaUsuarioBaja != null) && flagIsAdmin">
                  <v-list-item-content>
                    <v-list-item-title v-if="item.fechaBaja || item.fechaBajaCia || item.fechaBajaCia === null || item.fechaBaja === null || item.activo">{{ $t('ttDeactivate') }}</v-list-item-title>
                    <v-list-item-title v-else>{{ $t('ttDeactivate') }}</v-list-item-title>
                  </v-list-item-content>
                </v-list-item>
                <v-list-item  @click="activeItem(item)" v-if="callActiveItem && (item.proyecto.fechaBaja != null || item.idCiaUsuarioBaja != null) && flagIsAdmin">
                  <v-list-item-content>
                    <v-list-item-title>{{ $t('ttActivate') }}</v-list-item-title>
                  </v-list-item-content>
                </v-list-item>
              </span> 

              <span v-if="!flagProyectos">

                  <v-list-item @click="editItem(item)" v-if="callEdit && !(item.fechaBaja != null || item.idCiaUsuarioBaja != null)">
                      <v-list-item-content>
                        <v-list-item-title>{{ $t('ttEdit') }}</v-list-item-title>
                      </v-list-item-content>
                  </v-list-item>
                  <v-list-item  @click="deleteItem(item)" v-if="callDelete && !item.noMostrar && !(item.fechaBaja != null || item.idCiaUsuarioBaja != null)">
                    <v-list-item-content>
                      <v-list-item-title v-if="item.fechaBaja || item.fechaBajaCia || item.fechaBajaCia === null || item.fechaBaja === null || item.activo">{{ $t('ttDeactivate') }}</v-list-item-title>
                      <v-list-item-title v-else>{{ $t('ttDeactivate') }}</v-list-item-title>
                    </v-list-item-content>
                  </v-list-item>
                  <v-list-item  @click="activeItem(item)" v-if="!item.noMostrar && (item.fechaBaja != null || item.idCiaUsuarioBaja != null) && callEdit">
                    <v-list-item-content>
                      <v-list-item-title>{{ $t('ttActivate') }}</v-list-item-title>
                    </v-list-item-content>
                  </v-list-item>
                  <v-list-item  @click="activeItem(item)" v-else-if="callActiveItem && (item.fechaBaja != null || item.idCiaUsuarioBaja != null)">
                    <v-list-item-content>
                      <v-list-item-title>{{ $t('ttActivate') }}</v-list-item-title>
                    </v-list-item-content>
                  </v-list-item>
              </span>
            </v-list>
          </v-menu>
        </template>

        <!-- Sobreesfuerzo -->

        <template v-slot:[`item.idCiaEmpleado`]= "{item}">
          <span style="color: #026FC1; font-weight: bold;">{{item.idCiaEmpleado}}</span>
        </template>

        <template v-slot:[`item.empleado`]="{item}">
          <tooltip-tabla v-if="item.segundoApellido != null"
            :tooltipText= "item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
          <tooltip-tabla v-else
            :tooltipText= "item.empleado.nombre + ' ' + item.empleado.primerApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>

        <template v-slot:[`item.emSolicitor`]="{item}">
          <tooltip-tabla v-if="item.segundoApellido != null"
            :tooltipText= "item.emSolicitor.nombre + ' ' + item.emSolicitor.primerApellido + ' ' + item.emSolicitor.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
          <tooltip-tabla v-else
            :tooltipText= "item.emSolicitor.nombre + ' ' + item.emSolicitor.primerApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <!-- Mantenimiento Intranet -->
        <template v-slot:[`item.nombre`]="{item}">
          <tooltip-tabla
            :tooltipText= "item.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.email`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.email"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.fullName`]="{ item }">
          <tooltip-tabla v-if="item.tooltip != null"
                         :tooltipText= "item.tooltip">
          </tooltip-tabla>
          <tooltip-tabla v-else-if="item.segundoApellido != null"
                         :tooltipText= "item.nombre + ' ' + item.primerApellido + ' ' + item.segundoApellido"
                         textMaxLength= 25
          ></tooltip-tabla>
          <tooltip-tabla v-else
                         :tooltipText= "item.nombre + ' ' + item.primerApellido"
                         textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template #[`item.manager`]="{ item }">
          <tooltip-tabla v-if="item.manager == null"
              tooltipText=""
          ></tooltip-tabla>
          <tooltip-tabla v-else-if="item.manager.segundoApellido != null"
              :tooltipText="item.manager.nombre + ' ' + item.manager.primerApellido + ' ' + item.manager.segundoApellido"
              textMaxLength=25
          ></tooltip-tabla>
          <tooltip-tabla v-else
              :tooltipText="item.manager.nombre + ' ' + item.manager.primerApellido"
              textMaxLength=25
          ></tooltip-tabla>
          
        </template>
        <template v-slot:[`item.cliente`]="{ item }">
          <tooltip-tabla
              :tooltipText= "flagClientRent ? item.cliente : item.cliente.nombre"
              textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.pais.nombre`]="{item}">
          <tooltip-tabla v-if="item.sector!=null"
            :tooltipText= "item.pais.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.sector.nombre`]="{item}">
          <tooltip-tabla v-if="item.sector!=null"
            :tooltipText= "item.sector.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.tipoCliente.nombre`]="{item}">
          <tooltip-tabla v-if="item.tipoCliente!=null"
            :tooltipText= "item.tipoCliente.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>

        <template v-slot:[`item.rechazarM`] = "{item}">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn v-if="flagRechazoSobreesfuerzoManager" icon small color="red" :disabled="item.estadoSolicitud.estado === 'Cancelada' || item.estadoSolicitud.estado === 'Validada' || item.estadoSolicitud.estado === 'Rechazada'"
                     @click="confirmarRechazo(item)"
                     class="ml-5"
                     v-bind="attrs"
                     v-on="on">
                <v-icon >mdi-close-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{$t('bReject')}}</span>
          </v-tooltip>

        </template>
        <!-- Template para mostrar los colores de los botones según el estado de la solicitud -->
        <template v-slot:[`item.estadoSolicitud.estado`]= "{item}">

          <badge v-if="item.estadoSolicitud.estado === 'Pendiente'"
                 :title="item.estadoSolicitud.estado"
                 :type="'solicitudPendiente'">
          </badge>
          <badge v-if="item.estadoSolicitud.estado === 'Cancelada'"
                 :title="item.estadoSolicitud.estado"
                 :type="'solicitudCancelada'">
          </badge>
          <badge v-if="item.estadoSolicitud.estado === 'Validada'"
                 :title="item.estadoSolicitud.estado"
                 :type="'solicitudValidada'">
          </badge>
          <badge v-if="item.estadoSolicitud.estado === 'Disfrutada'"
                 :title="item.estadoSolicitud.estado"
                 :type="'solicitudDisfrutada'">
          </badge>
          <badge v-if="item.estadoSolicitud.estado === 'Rechazada'"
                 :title="item.estadoSolicitud.estado"
                 :type="'solicitudCancelada'">
          </badge>
        </template>

        <!-- template para mostrar empleado TAM con formato [idCiaEmpleado] - [nombre] [apellido1] [segundoApellido]-->
        <template v-slot:[`item.empleadoTAM`]="{item}">
          <tooltip-tabla v-if="item.empleadoTAM!=null"
            :tooltipText="item.empleadoTAM.idCiaEmpleado + ' - ' +item.empleadoTAM.nombre + ' ' +item.empleadoTAM.primerApellido + ' ' +item.empleadoTAM.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
       
        
        <!--Consulta Sobreesfuerzo-->
        <template v-slot:[`item.justificacion`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.justificacion"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>

        <template v-slot:[`item.estado`]="{ item }">
          <span v-if="item.fechaBaja === null || item.idCiaUsuarioBaja === null">
             Activado
          </span>
          <span v-else>
             Desactivado
          </span>
        </template>

        <!-- Gestión de proyectos -->
          <!--  Tooltip de nombre, cliente, estado      -->
        <template v-slot:[`item.proyecto.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.proyecto.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.proyecto.cliente.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.proyecto.cliente.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.proyecto.estadoProyecto.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.proyecto.estadoProyecto.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>

          <!--  Iconos de oferta       -->
        <template v-slot:[`item.tieneOferta`]="{ item }">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"><v-icon dense style="color: #026FC1" v-if="item.tieneEquipoTrabajo === true" class="px-2">mdi-account-group</v-icon></span>
            </template>

           <v-list>
            <v-list-item>
              <v-list-item-content>
                <v-list-item-title>
                    <span><strong>Jefe Proyecto:</strong></span>
                </v-list-item-title>
              </v-list-item-content>
            </v-list-item>
          </v-list>

    

          <v-list dense>
            <v-list-item>
              <v-list-item-content>
                <span>{{item.proyecto.responsableTecnico.nombre +" "+item.proyecto.responsableTecnico.primerApellido+" "+item.proyecto.responsableTecnico.segundoApellido}}</span>
              </v-list-item-content>
            </v-list-item>
          </v-list>
          <v-divider></v-divider>

           <v-list>
            <v-list-item>
              <v-list-item-content>
                <v-list-item-title>
                    <span><strong>Responsable técnico:</strong></span>
                </v-list-item-title>
              </v-list-item-content>
            </v-list-item>
          </v-list>

    

          <v-list dense>
            <v-list-item>
              <v-list-item-content>
                <span>{{item.proyecto.segundoResponsableTecnico.nombre +" "+item.proyecto.segundoResponsableTecnico.primerApellido+" "+item.proyecto.segundoResponsableTecnico.segundoApellido}}</span>
              </v-list-item-content>
            </v-list-item>
          </v-list>
          <v-divider></v-divider>

          <v-list>
            <v-list-item>
              <v-list-item-content>
                <v-list-item-title>
                    <span><strong>Empleados:</strong></span>
                </v-list-item-title>
              </v-list-item-content>
            </v-list-item>
          </v-list>

          

          <v-list dense>
            <v-list-item v-for="empleado in item.empleados" :key="empleado.id">
            <v-list-item-content>
              <span>{{ empleado.nombre +" "+empleado.primerApellido+" "+empleado.segundoApellido }}</span>
            </v-list-item-content>
          </v-list-item>
          </v-list>
          </v-tooltip>

          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <a @click="downloadOffer(item.idUltimaOferta)"><span v-bind="attrs" v-on="on"><v-icon dense style="color: #026FC1" v-if="(item.tieneOferta === true) && (item.estadoOferta.includes('ACEPTADA'))" class="px-2">mdi-file-word</v-icon></span></a>
            </template>
            <span>{{ $t("ttOffer") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <a @click="downloadOrder(item.uriUltimoPedido)"><span v-bind="attrs" v-on="on"><v-icon dense style="color: #026FC1" v-if="item.tienePedido === true" class="px-2">mdi-file-excel</v-icon></span></a>
            </template>
            <span>{{ $t("ttOrder") }}</span>
          </v-tooltip>
        </template>
        <!--  Gestión de Proyectos       -->
          <!--  Formatos de fechas       -->
        <template v-slot:[`item.proyecto.fechaInicio`]="{ item }">
            <span v-if="item.proyecto.fechaInicio != null">{{ item.proyecto.fechaInicio ?
                item.proyecto.fechaInicio.split('-').reverse().join('.')
                : null }}</span>
        </template>
        <template v-slot:[`item.proyecto.fechaFin`]="{ item }">
            <span v-if="item.proyecto.fechaFin != null">{{ item.proyecto.fechaFin ?
                item.proyecto.fechaFin.split('-').reverse().join('.')
                : null }}</span>
        </template>
        <template v-slot:[`item.proyecto.fechaGarantia`]="{ item }">
            <span v-if="item.proyecto.fechaGarantia != null">{{ item.proyecto.fechaGarantia ?
                item.proyecto.fechaGarantia.split('-').reverse().join('.')
                : null }}</span>
        </template>
        <!-- Id proyecto Gestión de proyextos -->
        <template v-slot:[`item.proyecto.idProyecto`]="{ item }">
            <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
               {{item.proyecto.idProyecto}}
            </span>
        </template>

        <!-- Mantenimiento -->

        <!-- ROLES -->
        <template v-slot:[`item.roles`]="{ item }">
            <span v-for="ctRoles in getAuthorities(item.roles)" :key="ctRoles.name">
              {{ ctRoles }}
              <br>
            </span>
        </template>

        <template v-slot:[`item.empleadoDirector`]="{ item }">
          <tooltip-tabla
              v-if = "item.empleadoDirector !== null && item.empleadoDirector.idCiaEmpleado !== undefined && item.empleadoDirector.idCiaEmpleado !== null"
              :tooltipText= "item.empleadoDirector.idCiaEmpleado+ ' - ' + item.empleadoDirector.nombre + ' ' + item.empleadoDirector.primerApellido + ' ' + item.empleadoDirector.segundoApellido"
              textMaxLength= 25
          ></tooltip-tabla>
          <span v-else>No existen datos</span>
        </template>
        <template v-slot:[`item.empleadoPM`]="{ item }">
          <tooltip-tabla
              v-if = "item.empleadoPM !== null && item.empleadoPM.idCiaEmpleado !== undefined && item.empleadoPM.idCiaEmpleado !== null"
              :tooltipText= "item.empleadoPM.idCiaEmpleado+ ' - ' + item.empleadoPM.nombre + ' ' + item.empleadoPM.primerApellido + ' ' + item.empleadoPM.segundoApellido"
              textMaxLength= 25
          ></tooltip-tabla>

        </template>

      </v-data-table>
    </v-card>
    <v-card color="transparent" elevation="0" class="px-5">
      <v-row class="mt-3 d-flex flex-row justify-space-between">
        <v-col cols="auto" >
          <v-row class="ml-2">
            <p class="mb-0 mt-3 pr-0 hide_element1000px">{{this.$t('lRowsPerPage')}}</p>
            <v-select v-model="pageOptions.itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 hide_element1000px" style="max-width: 90px"></v-select>
          </v-row>
        </v-col>
        <v-col cols="auto" class="custom-pagination" >
          <!-- <v-pagination v-model="pageOptions.page" :key="paginationKey" :length="totalPages" :total-visible="totalPages < 5 ? totalPages : 5" class="mt-n2" @input="updateData"></v-pagination> -->
          <v-pagination
            v-model="pageOptions.page"
            :length="totalPages"
            :total-visible="totalPages < 7 ? totalPages : 7"
            class="mt-4 pt-2 mr-4"
            :key="paginationKey"
            @input="updateData"
          ></v-pagination>
        </v-col>
        <v-col cols="auto" class="mr-0">
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0 hide_element1000px">{{this.$t('lGoToPage')}}</p>
            <v-select v-model="pageOptions.page" :items="getArrayNumPages(totalPages)" class="px-3 mr-1 mt-2 py-0 hide_element1000px" style="max-width: 90px" @change="updateData"></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>
  </div>
</template>

<script>
import Badge from '../components/ui/BaseBadge.vue'
import TooltipTabla from '@/components/ui/TooltipTabla.vue'

export default {
  name: "ComponenteTablaPaginacionBack",
  components:{
    Badge,
    TooltipTabla
  },
  props:{
    flagIsAdmin: {type: Boolean},
    flagSearch: {type: Boolean},
    cardTitle: {type: String},
    flagTitle: {type: Boolean},
    flagProyectos: {type: Boolean},
    flagClientRent: {Type: Boolean},
    headers: {type: Array, required: true},
    elements: {type: Array, required: true},
    totalPages: {type: Number, required: true},
    totalItems: {type: Number, required:true},
    updateDataFunction: {type: Function},
    callEdit: {type: Function},
    callReject: {type: Function},
    callActiveItem:{type:Function},
    callDelete:{type:Function},
    loadingData:{type: Boolean},
    flagRechazoSobreesfuerzoManager:{Type:Boolean},
    optionsTable: {type: Object},
  },

  data(){
    return{
      itemsPage: 10,
      itemsPerPageList:[5,10,15,20],
      pageOptions: {
        page:1,
        itemsPerPage:10,
      },
      dataSearched: '',
      paginationKey: 0,//Propiedad para forzar el reset de la paginación

      rolesEmpleados: [
        {label: this.$t('lRoleAdmin'), idRol:1},
        {label: this.$t('lRoleComunicacion'), idRol:3},
        {label: this.$t('lRoleDirector'), idRol:4},
        {label: this.$t('lRoleJefeProyecto'), idRol:5},
        {label: this.$t('lRoleManager'), idRol:6},
        {label: this.$t('lRoleRespComercial'), idRol:7},
        {label: this.$t('lRoleValidador'), idRol:9}
      ],
    }
  },
  watch: {
    //Ordena la actualización cuando ve un cambio en items por pagina
    'pageOptions.itemsPerPage': function (newVal, oldVal) {
      if (newVal !== oldVal) {
        this.updatePagination();
        this.updateData();
      }
    },
  //Ordena la actualización cuando ve un cambio en total de paginas, si el numero total de paginas es menor que el anterior se queda en la primera pagina
    'totalPages':function (newVal, oldVal) {
      if (newVal !== oldVal) {
        if(newVal < oldVal){
          this.pageOptions.page=1;
        }
        this.updatePagination();
        this.updateData();
      }
    },
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
  },
  methods:{
    getAuthorities(roles){
      let salida = [];

      for (let ctRoles of roles) {
        for (const item of this.rolesEmpleados) {
          let rol = item.idRol;
          if(rol === ctRoles.idRol){
            salida.push(item.label)
          }
        }
      }
      return salida;
    },
    editItem(item){
      this.callEdit(item)
    },
    updateData(){
      this.updatePage();
      this.$emit('updateData', this.pageOptions) //Se emite el evento del componente hijo al padre.
    },
    /*****************************************************************
     * Refactorización: función para actualizar los items por página *
     *****************************************************************/
    updatePage(){
    if (this.pageOptions === undefined) { //Si es "undefined" se carga el último valor y primera página...
        this.pageOptions.page = 1
        this.pageOptions.itemsPerPage = this.itemsPage
      } else {
        this.itemsPage = this.pageOptions.itemsPerPage //...si se cambian los items por página, se actualiza el nuevo valor.
      }
    },
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    downloadOffer(id){
      this.$emit('downloadOfferEvent', id)
    },
    downloadOrder(nameFileFromUrl){
      this.$emit('downloadOrderEvent', nameFileFromUrl)
    },
    activeItem(item){
      this.callActiveItem(item)
    },
    deleteItem(item){
      this.callDelete(item)
    },
    confirmarRechazo(item){
      this.callReject(item)
    },
    //Metodo que fuerza que se refresque la paginación
    updatePagination() {
      this.paginationKey++;
    }
  },
  created() {
    this.updatePagination();
  },
}
</script>

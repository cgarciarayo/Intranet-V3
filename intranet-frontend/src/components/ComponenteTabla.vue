<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <v-card elevation="0" class="rounded-xl mt-5 mr-3 ml-3 px-3" tile color="background3">
        <v-row v-if="flagTitle" class="pt-5 ml-3 pb-5">
          <h2 class="font-weight-bold mt-1 "> {{ cardTitle }} </h2>
          <div class="ml-2 mt-n1" v-show="flagHistorialSolicitudesVacaciones && !historial">
            <v-btn icon plain @click="historialTrue" large>
              <v-icon>
                mdi-menu-down
              </v-icon>
            </v-btn>
          </div>
          <div class="ml-2 mt-n1" v-show="flagHistorialSolicitudesVacaciones && historial">
            <v-btn icon plain  @click="historialFalse" large>
              <v-icon>
                mdi-menu-up
              </v-icon>
            </v-btn>
          </div>
        </v-row>


      <v-row v-if="flagEmpleadoData" class="ml-3 pt-3">
        <h3  class="text_light font-weight-bold">{{empleadoData.idCiaEmpleado}}</h3> <h3 class="ml-2">{{empleadoData.nombreCompleto}}</h3>
      </v-row>
      <!-- Cabeceras para Proyectos con Rentabilidad -->
      <v-card-title v-if="flagTitleWithRent" style="font-size:3ex" class="pt-5">
          <h3 class="font-weight-bold"> {{ cardTitle }} </h3>
          <v-spacer></v-spacer>
          <v-checkbox
              v-model="$parent.projectsFilterValueRentabilidad"
              :label="$t('lSeeActives2')"
          >
          </v-checkbox>
        </v-card-title>
        <!-- Cabeceras para Proyectos con Sin Rentabilidad -->
        <v-card-title v-if="flagTitleWithoutRent" style="font-size:3ex" class="pt-5">
          <h3 class="font-weight-bold"> {{ cardTitle }} </h3>
          <v-spacer></v-spacer>
          <v-checkbox
              v-model="$parent.projectsFilterValueSinRentabilidad"
              :label="$t('lSeeActives2')"
          >
          </v-checkbox>
        </v-card-title>
        <!-- Cabecera para el input de búsqueda -->
        <v-card-title v-if="flagSearch " >
            <v-text-field class="text-field-class"
                          outlined v-model="dataSearched"
                          append-icon="mdi-magnify"
                          :label="$t('ttSearchByNameOrCode')" 
                          single-line 
                          hide-details
                          >
            </v-text-field>

        </v-card-title>

      <!-- Cabecera para el input de búsqueda por estado -->
      <v-card-title v-if="flagSearchByState && historial" >
        <v-text-field class="text-field-class"
                      outlined v-model="search"
                      append-icon="mdi-magnify"
                      :label="$t('ttSearchByState')"
                      single-line
                      hide-details
        >
        </v-text-field>

      </v-card-title>

      <v-row class="d-flex justify-center mx-4" v-if="flagAbstract">
      <table id="tablaResumen"  class="tablaResumen my-3" style="width: 100%">
        <tr >
          <th scope="row" class="d-flex justify-start pl-2 border_top_left border_bottom_left" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" style="width: auto">Estados</th>
          <th scope="col" style="width: auto;" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1">mdi-exclamation</v-icon><span>Pendiente</span></th>
          <th scope="col" style="width: auto;" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" > <v-icon dense class="mt-n1 mr-1">mdi-account-check</v-icon><span>Validada</span> </th>
          <th scope="col" style="width: auto;" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" ><v-icon dense class="mt-n1 mr-1">mdi-umbrella-beach-outline</v-icon><span>Disfrutada</span>  </th>
          <th scope="col" style="width: auto;" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1">mdi-cancel</v-icon><span>Rechazada</span> </th>
          <th scope="col" class="border_top_right border_bottom_right" style="width: auto" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"><v-icon dense class="mt-0 mr-1 ">mdi-close</v-icon><span>Cancelada</span> </th>
        </tr>
        <tr>
          <th scope="row" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" class="d-flex justify-start pl-2 border_top_left border_bottom_left">Solicitudes</th>
          <td style="width: auto; "><span class="d-flex justify-center">{{ Abstract.Pendiente }}</span></td>
          <td style="width: auto;"><span class="d-flex justify-center">{{ Abstract.Validada }}</span></td>
          <td style="width: auto;"><span class="d-flex justify-center">{{ Abstract.Disfrutada }}</span></td>
          <td style="width: auto;"><span class="d-flex justify-center">{{ Abstract.Rechazada }}</span></td>
          <td style="width: auto; " class="border_top_right border_bottom_right"><span class="d-flex justify-center ">{{ Abstract.Cancelada }}</span></td>
        </tr>
      </table>

      </v-row>
      <v-row v-if="messageOverlaps" class="ml-4">
        <span>Coincidencias de periodos de vacaciones con el resto del equipo</span>
      </v-row>

      <v-row class="d-flex flex-row justify-space-between mb-8" v-if="historial && !noPaginacion " >
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0 hide_element1000px">{{this.$t('lRowsPerPage')}}</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 " style="max-width: 90px"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-none d-md-flex">{{elements.length}} {{$t('lElementsFounded')}}</v-subheader>
          <p v-if="deshabilitarPaginacion(pageCount)" class="mb-0 mt-3 pr-0 hide_element1000px">{{$t('lGoToPage')}}</p>
          <v-select v-if="deshabilitarPaginacion(pageCount)" v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0 " style="max-width: 90px" ></v-select>
        </v-row>
      </v-row>
      <v-data-table v-if="historial" :headers="headers" :disable-sort="false" :items="elements" :page.sync="page"
                    hide-default-footer  @page-count="pageCount = $event" :items-per-page="itemsPerPage"
                    :loading="this.loadingData" class="elevation-0 table mt-3 mb-3 pb-3"
                    :class="{headerTablaDark: isDark, headerTablaLight: !isDark,scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark}"
                    :loading-text="$t('lLoading')" :search="dataSearched" :no-results="this.elements.length===0"
                    :header-props="{ sortIcon: null }"
                    :no-data-text="this.$t('tNoDataAvailable')" :item-class="itemClass">


        <template v-slot:[`header.nombreActividad`] ="{header}" v-if="infoActividad">
          <div class="d-flex flex-row justify-start help-button" >
            <v-icon class="mr-2" @click="infoHelp = true" :color="isDark ? 'white' : '#1B1B1B'" >mdi-help-circle</v-icon>
            <span >{{ header.text }}</span>
          </div>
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
        

        <!-- PUESTOS -->
        <template v-slot:[`item.costeHora`]="{item}"> 
          <span>{{ item.costeHora }} </span>
        </template>
        <template v-slot:[`item.conRentabilidad`]="{item}"> 
          <span v-if="item.conRentabilidad">{{ 'Si' }} </span>
          <span v-else>{{ 'No' }} </span>
        </template>
        <!-- Sobreesfuerzo -->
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
        
        <!-- Dias de sobreesfuerzo -->
        <template v-slot:[`item.estadoSolicitud`]="{item}">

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
                 :type="'solicitudRechazada'">
          </badge>
        </template>

        <!-- Validacion sobreesfuerzo -->
        <template v-slot:[`item.validarSobreesfuerzo`] = "{item}">
          <v-tooltip  bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn  icon small color="green" @click="confirmarValidate(item)"
                      v-bind="attrs"
                      v-on="on"
              >
                <v-icon >mdi-check-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{$t('tValidate')}}</span>
          </v-tooltip>
          <v-tooltip bottom >
            <template v-slot:activator="{ on, attrs }">
              <v-btn  icon small color="red" @click="confirmarRechazo(item)"
                      v-bind="attrs"
                      v-on="on">
                <v-icon >mdi-close-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{$t('bReject')}}</span>
          </v-tooltip>
        </template>
        <!-- Validacion IA -->
        <template v-slot:[`item.nombreActividad`]="{ item }">   
          <tooltip-tabla v-if="item.nombreActividad != null"
            :tooltipText= "item.nombreActividad"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        


        <template v-slot:[`item.validadores.nombre`]="{ item }">   
          <tooltip-tabla
            :tooltipText= "item.validadores.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>

        <!-- Tarjetas -->
        <template v-slot:[`item.tipoTarjeta`]="{ item }"> 
          <tooltip-tabla v-if="item.tipoTarjeta != null"
            :tooltipText= "item.tipoTarjeta"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.procedencia`]="{ item }">
          <tooltip-tabla v-if="item.procedencia != null"
            :tooltipText= "item.procedencia"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
<!--  ANTES.  NO QUITAR FALTA IMPLEMENTAR       <template v-slot:[`item.nombre`]="{ item }">
          <v-tooltip max-width="50%" top>
            <template v-slot:activator="{ on, attrs }">
              <p v-bind="attrs" v-on="on">{{ item.nombre }} {{item.primerApellido}} {{item.segundoApellido}} </p>
            </template>
            <span top v-if="item.descripcion !=null">{{ item.descripcion }}</span>
            <span top v-else>{{ $t('lNoVideoDescription')}}</span>
          </v-tooltip>
        </template> -->
        <!-- TODO ¿Tooltips para enlaces videos? -->
       <!--  <template v-slot:[`item.url`]="{ item }">
          <tooltip-tabla v-if="!flagOfertas"
            :tooltipText= "item.url"
            textMaxLength= 25
          ></tooltip-tabla>

           <template v-if="flagOfertas">
            <a v-if="flagOfertas" @click="downloadOffer(item.url)">
              <tooltip-tabla
                :tooltipText= 'item.url.split("/")[6]'
                textMaxLength= 25
              >
              </tooltip-tabla>
            </a>
          </template> -->
          <!-- Pruebas directorio local con Windows -->
           <!-- <template v-if="flagOfertas">
            <a @click="downloadOffer(item.url)">
              {{ item.url ? item.url.split("\\")[7] : null }}  
            </a>
          </template>   -->
          <!-- Pruebas directorio DEV/PRE con Windows -->
          <!-- <template v-if="flagOfertas">
            <a @click="downloadOffer(item.url)">
              {{ item.url ? item.url.split("/")[7] : null }}  
            </a>
          </template> 
        </template> -->
        <!-- FICHAJE -->
        <template v-slot:[`item.acTipoFichaje.nombre`]="{ item }">   
          <tooltip-tabla v-if="item.acTipoFichaje.nombre != null"
            :tooltipText= "item.acTipoFichaje.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.acTipoProcedencia.nombre`]="{ item }">   
          <tooltip-tabla v-if="item.acTipoProcedencia.nombre != null"
            :tooltipText= "item.acTipoProcedencia.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.value`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.value"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.tarjeta`]="{ item }">
          <tooltip-tabla v-if="item.tarjeta != null"
            :tooltipText= "item.tarjeta"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.nombreCompleto`]="{ item }">
          <tooltip-tabla v-if="item.nombreCompleto != null"
            :tooltipText= "item.nombreCompleto"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.tarjetaControlAcceso`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.tarjetaControlAcceso"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <!-- MANTENIMIENTO -->
        <!-- TODO. NO QUITAR FALTA IMPLEMENTAR-->
<!--         <template v-slot:[`item.tipoCliente.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.tipoCliente.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.sector.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.sector.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template> -->
<!--         <template v-slot:[`item.empleadoTAM`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.empleadoTAM.idCiaEmpleado + ' - ' + item.empleadoTAM.nombre + ' ' + item.empleadoTAM.primerApellido + ' ' + item.empleadoTAM.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template> -->

        <template v-slot:[`item.primerApellido`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.primerApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.segundoApellido`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>

        <!-- Historial solicitud de vacaciones -->
        <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
          <!--{{ (new Date(item.solicitudesVacaciones.fechaAlta).toISOString().substring(0,10).split('-').reverse().join('.')) }}-->
          {{formatDateFechaAlta(item.solicitudesVacaciones.fechaAlta)}}
        </template>
        <template v-slot:[`item.periodosVacaciones`]="{item}">
          <div v-for="periodo in item.periodosVacaciones" :key="periodo.key" class="justify-center my-4">
            <v-row>
            <div style="width: 110px !important;"><span>{{formatDatePeriodo(periodo.fechaInicio) }}</span></div>
            <div class="mr-2"><v-icon class="mx-2" :class="{flecha_icon_dark: isDark, flecha_icon_light: !isDark}" small>mdi-arrow-right-box</v-icon></div>
            <div><span>{{ formatDatePeriodo(periodo.fechaFin)}}</span></div>
            </v-row>
          </div>
        </template>
        <template v-slot:[`item.diasTotalesPeriodo`]="{item}">
          <span class="ml-10">{{ item.diasTotalesPeriodo}}</span>
        </template>
        <template v-if="callShowSolape" v-slot:[`item.showSolape`]="{item}">
          <v-row>
            <span class="align-end mt-5">{{ $t('lSeeOverlap') }}</span>
            <v-checkbox  class="mt-3 ml-4" v-model="item.showSolape" @change="confirmarVerSolape(item)"></v-checkbox>
          </v-row>
        </template>
        <!-- Tabla historial solicitud de vacaciones -->
        
        <template v-slot:[`item.solicitudesVacaciones.estadoVacaciones`]="{item}">
          <tooltip-tabla  v-if="item.solicitudesVacaciones.estadoVacaciones.idEstadoVacaciones === 11 && item.solicitudesVacaciones.empleado.nombreCompletoManager"
              :tooltipText= "item.solicitudesVacaciones.estadoVacaciones.descripcion"
              textMaxLength= 25
              :conditionalText="item.solicitudesVacaciones.empleado.nombreCompletoManager"
          >
          </tooltip-tabla>
          <tooltip-tabla v-else-if="item.solicitudesVacaciones.estadoVacaciones.idEstadoVacaciones === 10 && (item.solicitudesVacaciones.rtsPorValidar ? item.solicitudesVacaciones.rtsPorValidar.length !== 0 : false)"
              :tooltipText= "item.solicitudesVacaciones.estadoVacaciones.descripcion"
              textMaxLength= 25
              :conditionalText="item.solicitudesVacaciones.rtsPorValidar.toString().split(',').join(', ')"
          >
          </tooltip-tabla>
          <tooltip-tabla v-else
              :tooltipText= "item.solicitudesVacaciones.estadoVacaciones.descripcion"
              textMaxLength= 25
          >
          </tooltip-tabla>
        </template>
          
        <template v-slot:[`item.empleado.idCiaEmpleado`]="{item}">
          <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">{{item.empleado.idCiaEmpleado}}</span>
        </template>

        <!-- Validación de vacaciones RRHH-->
        <template v-slot:[`item.solicitudesVacaciones.idCiaEmpleado`]="{item}">
          <span style="font-weight: bold" class="codigoEmpleadoLight">{{item.solicitudesVacaciones.idCiaEmpleado}}</span>
        </template>
        <template v-slot:[`item.solicitudesVacaciones.empleado`]="{item}">
          <tooltip-tabla v-if="item.segundoApellido != null"
            :tooltipText= "item.solicitudesVacaciones.empleado.nombre + ' ' + item.solicitudesVacaciones.empleado.primerApellido + ' ' + item.solicitudesVacaciones.empleado.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
          <tooltip-tabla v-else
            :tooltipText= "item.solicitudesVacaciones.empleado.nombre + ' ' + item.solicitudesVacaciones.empleado.primerApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>

        <!-- Historial solicitud de vacaciones final -->
        <!-- Validación de vacaciones PL-->
        <template v-slot:[`item.diasTotalesConsumidos`]="{item}">
            <span class="ml-10">{{item.diasTotalesConsumidos}}</span>
        </template>

        <template v-slot:[`item.validar`] = "{item}">
          <span v-if="flagValidacionVacacionesPL">{{$t('tReview')}}</span>
          <v-btn v-if="flagValidacionVacacionesPL" icon x-small class="ml-2" color="iconColor" @click="confirmarRevisar(item)">
            <v-icon >mdi-calendar-search</v-icon>
          </v-btn>

          <v-tooltip v-if="flagValidacionVacacionesManager" bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn  icon small color="green" @click="confirmarValidate(item)"
                     v-bind="attrs"
                     v-on="on"
                      :disabled="item.solicitudesVacaciones.estadoVacaciones.estado === 'Validada' ? true:
                       item.solicitudesVacaciones.estadoVacaciones.estado === 'Disfrutada'"
              >
                <v-icon >mdi-check-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{$t('tValidate')}}</span>
          </v-tooltip>

          <v-tooltip bottom v-if="flagValidacionVacacionesManager">
            <template v-slot:activator="{ on, attrs }">
              <v-btn  icon small color="red" @click="confirmarRechazo(item)"
                     v-bind="attrs"
                     v-on="on">
                <v-icon >mdi-close-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{$t('bReject')}}</span>
          </v-tooltip>


        </template>

        <template v-slot:[`item.rechazarM`] = "{item}">
          <span v-if="flagValidacionVacacionesPL">{{$t('tReview')}}</span>
          <v-btn v-if="flagValidacionVacacionesPL" icon x-small class="ml-2" color="iconColor" @click="confirmarRevisar(item)">
            <v-icon >mdi-calendar-search</v-icon>
          </v-btn>

          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn v-if="flagValidacionVacacionesManager" icon small color="red" :disabled="item.estadoSolicitud.estado === 'Cancelada' || item.estadoSolicitud.estado === 'Validada' || item.estadoSolicitud.estado === 'Rechazada'"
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

        <template v-slot:[`item.empleado`]="{item}">
          <tooltip-tabla v-if="item.segundoApellido != null"
            :tooltipText= "item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
          <tooltip-tabla v-else-if="item.nombre !== undefined && item.nombre.primerApellido !== undefined"
            :tooltipText= "item.empleado.nombre + ' ' + item.empleado.primerApellido"
            textMaxLength= 25
          ></tooltip-tabla>
          <tooltip-tabla v-else
                         :tooltipText= "item.empleado"
                         textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.manager`]="{ item }">
          <tooltip-tabla
                  :tooltipText= "item.manager"
                  textMaxLength= 25
                ></tooltip-tabla>
        </template>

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
        <template v-slot:[`item.estadoVacaciones`]= "{item}">

          <badge v-if="item.estadoVacaciones.estado === 'Pendiente'"
                 :title="item.estadoVacaciones.estado"
                 :type="'solicitudPendiente'">
          </badge>
          <badge v-if="item.estadoVacaciones.estado === 'Cancelada'"
                 :title="item.estadoVacaciones.estado"
                 :type="'solicitudCancelada'">
          </badge>
          <badge v-if="item.estadoVacaciones.estado === 'Validada'"
                 :title="item.estadoVacaciones.estado"
                 :type="'solicitudValidada'">
          </badge>
          <badge v-if="item.estadoVacaciones.estado === 'Disfrutada'"
                 :title="item.estadoVacaciones.estado"
                 :type="'solicitudDisfrutada'">
          </badge>
          <badge v-if="item.estadoVacaciones.estado === 'Rechazada'"
                 :title="item.estadoVacaciones.estado"
                 :type="'solicitudCancelada'">
          </badge>
        </template>


        <template v-slot:[`item.cliente`]="{ item }">
          <tooltip-tabla
            :tooltipText= "flagClientRent ? item.cliente : item.cliente.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.email`]="{ item }">
          <tooltip-tabla  v-if="item.email != null"
            :tooltipText= "item.email"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.manNombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.manNombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.manPrimerApellido`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.manPrimerApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.empleadoDirector`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.empleadoDirector.idCiaEmpleado+ ' - ' + item.empleadoDirector.nombre + ' ' + item.empleadoDirector.primerApellido + ' ' + item.empleadoDirector.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.empleadoPM`]="{ item }">
          <tooltip-tabla
            v-if = "item.empleadoPM.idCiaEmpleado !== null"
            :tooltipText= "item.empleadoPM.idCiaEmpleado+ ' - ' + item.empleadoPM.nombre + ' ' + item.empleadoPM.primerApellido + ' ' + item.empleadoPM.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>

        <template v-slot:[`item.descripcion`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.descripcion"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.clave`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.clave"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <!-- PROYECTOS -->
        <template v-slot:[`item.unidadEjecucion`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.unidadEjecucion"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.proyecto.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.proyecto.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.proyecto.estadoProyecto.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.proyecto.estadoProyecto.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.proyecto.cliente.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.proyecto.cliente.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.roles`]="{ item }">
            <span v-for="ctRoles in getAuthorities(item.roles)" :key="ctRoles.name">
              {{ ctRoles }}
              <br>
            </span>
        </template>
        <template v-slot:[`item.puesto.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.puesto.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        
        <!-- gggg
          VALIDACION VACACIONES
          <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{ item }">
            <tooltip-tabla
              :tooltipText= "item.solicitudesVacaciones.empleado.nombre"
              textMaxLength= 25
            ></tooltip-tabla>
          </template> 

          VALIDACION SOBREESFUERZO
          <template v-slot:[`item.empleado.nombre`]="{ item }">
            <tooltip-tabla
              :tooltipText= "item.empleado.nombre"
              textMaxLength= 25
            ></tooltip-tabla>
          </template>
          <template v-slot:[`item.emSolicitor.nombre`]="{ item }">
            <tooltip-tabla
              :tooltipText= "item.emSolicitor.nombre"
              textMaxLength= 25
            ></tooltip-tabla>
          </template>
        -->
        <!--  Pendiente de ordenar  -->
          <!--Validacion Sobreesfuerzo-->
        <template v-slot:[`item.justificacion`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.justificacion"
            textMaxLength= 25
          ></tooltip-tabla>
        </template> 





        <template v-slot:[`item.idCiaEmpleado`]="{item}">
            <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              {{item.idCiaEmpleado}}
            </span>
        </template>

        <template v-slot:[`item.tipo`]="{item}">
            <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              {{item.tipo}}
            </span>
        </template>

        <!--
        <template v-slot:[`item.solicitudesVacaciones.idSolicitudVacaciones`]="{item}">
            <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              {{item.solicitudesVacaciones.idSolicitudVacaciones}}
            </span>
        </template>-->

        <template v-slot:[`item.codigo`]="{item}">
            <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              {{item.codigo}}
            </span>
        </template>
        <template v-slot:[`item.full_nameRC`]="{ item }">
          {{ item.responsableComercial.nombre }}
          {{ item.responsableComercial.primerApellido }}
          {{ item.responsableComercial.segundoApellido }}
        </template>
        <template v-slot:[`item.full_nameRT`]="{ item }">
          {{ item.responsableTecnico.nombre }}
          {{ item.responsableTecnico.primerApellido }}
          {{ item.responsableTecnico.segundoApellido }}
        </template>
        <!-- PROYECTO (DOCUMENTACIÓN) -->
        <template v-slot:[`item.url`]="{ item }">
          <tooltip-tabla v-if="!flagOfertas"
            :tooltipText= "item.url"
            textMaxLength= 25
          ></tooltip-tabla>
           <!-- <template v-if="flagOfertas">
            {{ item.url ? item.url.split("/")[7] : null }}
          </template>  -->
           <template v-else>
            <a v-if="item.fechaBaja !== null" style="color: black; cursor: default">
              <tooltip-tabla
                :tooltipText= "item.url.split(/\\|\//)[6]"
                textMaxLength= 25
                :lineThroughText="true"
              >
              </tooltip-tabla>
            </a>
            <a v-else @click="downloadOffer(item.url)">
              <tooltip-tabla
                :tooltipText= "item.url.split(/\\|\//)[6]"
                textMaxLength= 25
              >
              </tooltip-tabla>
            </a>
          </template>
        </template>
        <template v-slot:[`item.uri`]="{ item }">
          <tooltip-tabla v-if="!flagPedidos"
            :tooltipText= "item.uri"
            textMaxLength= 25
          ></tooltip-tabla>
           <template v-else>
            <a v-if="item.fechaBaja !== null" style="color: black">
              <tooltip-tabla
                :tooltipText= "item.uri.split(/\\|\//)[6]"
                textMaxLength= 25
                :lineThroughText="true"
              >
              </tooltip-tabla>
            </a>
            <a v-else @click="downloadOrder(item.uri)">
              <tooltip-tabla
                :tooltipText= "item.uri.split(/\\|\//)[6]"
                textMaxLength= 25
              >
              </tooltip-tabla>
            </a>
        </template>
          <!-- Pruebas directorio local con Windows -->
          <!-- <template v-if="flagPedidos">
            <a @click="downloadOrder(item.uri)">
              {{ item.uri ? item.uri.split("\\")[6] : null }}
            </a>
          </template> -->
        </template>
        <template v-slot:[`item.autor`]="{ item }">
            <tooltip-tabla        
              :tooltipText= "flagPedidos ? item.empleadoAlta.nombre + ' ' + item.empleadoAlta.primerApellido + ' ' + item.empleadoAlta.segundoApellido : item.autor"
              textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.numeroVersion`]="{ item }">
          <template>
            {{ item.numeroVersion }}
          </template>
        </template>
        <template v-slot:[`item.numeroRevision`]="{ item }">
          <template>
            {{ item.numeroRevision }}
          </template>
        </template>
        <template v-slot:[`item.estadoOferta`]="{ item }">
          <template>
            {{ item.estadoOferta.nombre}}
          </template>
        </template>

        <!------------- slots para rentabilidad ------------------->
        <template v-slot:[`item.valorOferta`]="{ item }">
            <v-text-field
                v-model="item.valorOferta"
                placeholder="Cantidad"
                :rules="[rules.validations.required]"
                type="number"
                append-icon="mdi-currency-eur"
                @change="actualizarEstados(item)"
                :disabled="disabledRentInicalyValorOferta || isOnlyRT"
            ></v-text-field>
        </template>
        <!--<template v-else v-slot:[`item.valorOferta`]="{ item }">
            {{ formatterEuro(item.valorOferta) }}
        </template>-->
        <template v-slot:item.rentabilidadMinimaObjetivo="{ item }">
          <v-text-field
              v-model="item.rentabilidadMinimaObjetivo"
              placeholder="Porcentaje"
              :rules="[rules.validations.required]"
              type="number"
              append-icon="mdi-percent-outline"
              @change="actualizarEstados(item)"
              :disabled="disabledRentMinObj || isOnlyRT"
          ></v-text-field>
        </template>
        <!--<template v-else v-slot:[`item.rentabilidadMinimaObjetivo`]="{ item }">
          {{ item.rentabilidadMinimaObjetivo + '%'}}
        </template>-->
        <template v-slot:item.rentabilidadActualFinal="{ item }">
              <p v-if="(item.rentabilidadActualFinal === null)" class="display-1 black--text">
                {{ ' %' }}
              </p>
              <p v-else-if="(item.rentabilidadActualFinal >= (item.rentabilidadInicial
                  - (item.rentabilidadInicial*0.1)))" class="display-1 green--text">
                {{ item.rentabilidadActualFinal + ' %' }}
              </p>
              <p v-else-if="(item.rentabilidadActualFinal <= (item.rentabilidadInicial
                  - (item.rentabilidadInicial*0.2)))" class="display-1 red--text">
                {{ item.rentabilidadActualFinal + ' %' }}
              </p>
              <p v-else-if="(item.rentabilidadActualFinal < (item.rentabilidadInicial
                  - (item.rentabilidadInicial*0.1)))" class="display-1 yellow--text">
                {{ item.rentabilidadActualFinal + ' %' }}
              </p>
        </template>
        <!--<template v-else v-slot:[`item.rentabilidadActualFinal`]="{ item }">
          <v-chip :color="getColor(item.rentabilidad)" dark>
            {{ item.rentabilidadActualFinal + '%'}}
          </v-chip>
        </template>-->
        <template v-slot:[`item.rentabilidadInicial`]="{ item }">
          <v-text-field
            v-model="item.rentabilidadInicial"
            placeholder="Porcentaje"
            :rules="[rules.validations.required]"
            type="number"
            append-icon="mdi-percent-outline"
            @change="actualizarEstados(item)"
            :disabled="disabledRentInicalyValorOferta"
        ></v-text-field>
        </template>
        <!--<template v-else v-slot:[`item.rentabilidadInicial`]="{ item }">
              {{ item.rentabilidadInicial + '%'}}
        </template>-->
        <template v-slot:[`item.oferta`]="{ item }">
            <v-icon v-if="item.oferta" color="green">{{item.oferta}} mdi-checkbox-marked-circle</v-icon>
            <v-icon v-else color="orange">mdi-minus-circle</v-icon>
        </template>
        <template v-slot:[`item.pedido`]="{ item }">
            <v-icon v-if="item.pedido" color="green">{{item.pedido}} mdi-checkbox-marked-circle</v-icon>
            <v-icon v-else color="orange">mdi-minus-circle</v-icon>
        </template>

         
        <template v-if="!viewAlarm" v-slot:[`item.nombre`]="{ item }">
          <tooltip-tabla
            v-if ="(item.nombre != null) && (item.primerApellido != null) && (item.segundoApellido != null)"
            :tooltipText= "flagVistaContactos || flagRoles || flagValidadoresYEquipo ? item.nombre : item.nombre + ' ' + item.primerApellido + ' ' + item.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
          <tooltip-tabla
            v-else
            :tooltipText= "item.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>

        <template v-if="viewAlarm" v-slot:[`item.nombre`]="{ item }">
          <tooltip-tabla
              :tooltipText= "item.nombre"
              :conditional-text = "item.descripcion"
              textMaxLength= 25
          ></tooltip-tabla>
        </template>


        <!-- consultado estado validacion -->
        <template v-if="flagValidacionIA"  v-slot:body="{ items }">
        <tr v-for="(item,d) in items" :key="d">
          <td
              v-for="(header,n) in headers"
              class=" headcol  py-2"
              :key="n"
              :class="item[header.value] !== undefined ? item[header.value].color : ''"
          >
            <div v-if="header.value === 'idCiaEmpleado'" class="ml-5" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}" >
              <span style="font-weight: bold">{{ item.idCiaEmpleado }}</span>
            </div>
            <div v-else-if="header.value === 'codigo'" class="ml-5">
              <span style="font-weight: bold">{{ item.codigo  }}</span>
            </div>
            <div v-else-if="header.value === 'nombre'" class="ml-5">
              <tooltip-tabla
                :tooltipText= "item.nombre"
                textMaxLength= 25
              ></tooltip-tabla>
            </div>
            <div v-else style="text-align: center" >
                  {{ item[header.value] ? item[header.value].value : '' }}
            </div>
          </td>
        </tr>
        <!------------  ------------->
        </template>
        
        <!-- Consulta validacion vacaciones -->
        <template v-else-if="flagValidacion"  v-slot:body="{ items }">
          <tr v-for="(item,d) in items" :key="d">
            <td
                v-for="(header,n) in headers"
                class="headcol centrar_texto pt-3 pb-3"
                :class="item[header.value] !== undefined ? item[header.value] : ''"
                :key="n"
            >
              <div v-if="header.value==='codigo'" class="px-4 my-3" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
                <span style="font-weight: bold">{{ item.codigo }}</span>
              </div>
              <div v-else-if="header.value==='nombreCompleto'" class="px-4">
                <tooltip-tabla
                  :tooltipText= "item.nombreCompleto"
                  textMaxLength= 25
                ></tooltip-tabla>
              </div>
              <div v-else-if="header.value==='manager'" class="px-4">
                <tooltip-tabla
                  :tooltipText= "item.manager"
                  textMaxLength= 25
                ></tooltip-tabla>
              </div>
              <div v-else-if="header.value==='total'" class="text-center px-4">
                {{ item.total }}
              </div>
              <div v-else style="text-align: center"  class="px-4">
                {{ item[header.value] }}
              </div>
            </td>
          </tr>
        </template>

        <!-- Datos de ejecución -->
        <template v-else-if="flagRentabilidadProyectoDatosEjecucion" v-slot:body="{ items, headers }">
          <tbody>
            <tr v-for="(item,idx) in items" :key="idx">
              <td v-for="(header,key) in headers" :key="key">
                <div v-if="header.value === 'name'"
                style="width: 300px !important;">
                  <v-row>
                  <v-icon color="iconColor">{{ getIcon(idx) }}</v-icon><p class="mt-4 ml-2" style="font-weight: bold">{{ item.name }}</p>
                  </v-row>
                </div>
                <!-- Grado de avance -->
                <div class="center"
                     v-else-if="header.value === 'totalProyecto' && item.name===$t('lDegreeOfProgress')
                     && parseFloat(calculoTotalGradoAvance) > 100" style="color:red;">
                     {{ calculoTotalGradoAvance ? calculoTotalGradoAvance : null + '%' }}
                </div>
                <div class="center"
                      v-else-if="header.value === 'totalProyecto' && item.name===$t('lDegreeOfProgress')
                      && calculoTotalGradoAvance !== null" style="color:green;">
                      {{ calculoTotalGradoAvance ? calculoTotalGradoAvance : null + '%' }}
                </div>
                <v-text-field
                    v-else-if="header.value !== 'totalProyecto' && item.name===$t('lDegreeOfProgress')"
                    type="number"
                    v-model="rentabilidadProyecto.gradoAvance[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    suffix="%"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast(fechasRentabilidadProyecto[key-1])"
                ></v-text-field>
                <!-- Distribución de ingresos -->
                <div class="center" v-else-if="item.name===$t('lIncomeDistribution') && parseFloat(distribucionIngresos[key]) >= 0" style="color:green">
                    {{ distribucionIngresos[key] !== null ? distribucionIngresos[key]+ "€": null }}
                </div>
                <div class="center" v-else-if="item.name===$t('lIncomeDistribution') && parseFloat(distribucionIngresos[key]) < 0" style="color:red">
                    {{ distribucionIngresos[key] !== null ? distribucionIngresos[key]+ "€": null }}
                </div>
                <!-- Total Horas -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lTotalHours')">
                      {{ costeTotalProyectoHorasTotales !== 0 ? costeTotalProyectoHorasTotales.toString().replace(".", ",") : null}} </div>

                <div class="center" v-else-if="item.name===$t('lTotalHours')">
                  {{ horasTotales[key-1] !== undefined ? horasTotales[key-1].toString().replace(".",",") : horasTotales[key-1]}}
                </div>
                <!-- Horas Otros -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursOthers')" >
                  {{ calculoTotalHorasOtros ? calculoTotalHorasOtros : null}}
                </div>
                <v-text-field
                    v-else-if="item.name ===$t('lHoursOthers') && header.value !== 'totalProyecto'"
                    type="number"
                    v-model="rentabilidadProyecto.horasOtros[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast2Months(fechasRentabilidadProyecto[key+1])"
                ></v-text-field>
                <div class="center" v-else-if="item.name===$t('lHoursOthers')">{{ distribucionIngresos[key] }} </div>
                <!-- Horas PL -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursProjectLeader')" >
                      {{ horasPL }}
                </div>
                <v-text-field
                    v-else-if="item.name ===$t('lHoursProjectLeader') && header.value !== 'totalProyecto'"
                    type="number"
                    v-model="rentabilidadProyecto.horasPl[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast2Months(fechasRentabilidadProyecto[key+1])"
                ></v-text-field>
                <!-- Horas Designer -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursDesigner')" >
                  {{ horasDesigner }}
                </div>
                <v-text-field
                    v-else-if="item.name ===$t('lHoursDesigner') && header.value !== 'totalProyecto'"
                    type="number"
                    v-model="rentabilidadProyecto.horasDesigner[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast2Months(fechasRentabilidadProyecto[key+1])"
                ></v-text-field>
                <!-- Horas Developer -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursDeveloper')" >
                  {{ horasDeveloper }}
                </div>
                <v-text-field
                    v-else-if="item.name ===$t('lHoursDeveloper') && header.value !== 'totalProyecto'"
                    type="number"
                    v-model="rentabilidadProyecto.horasDeveloper[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast2Months(fechasRentabilidadProyecto[key+1])"
                ></v-text-field>
                <!-- Horas Becario -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursScholar')" >
                  {{ horasBecario }}
                </div>
                <v-text-field
                    v-else-if="item.name ===$t('lHoursScholar') && header.value !== 'totalProyecto'"
                    type="number"
                    v-model="rentabilidadProyecto.horasBecario[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast2Months(fechasRentabilidadProyecto[key+1])"
                ></v-text-field>
                <!-- Horas Analista Inteligencia -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursIntelligenceAnalyst')" >
                  {{ horasAnalistaInteligencia }}
                </div>
                <v-text-field
                    v-else-if="item.name === $t('lHoursIntelligenceAnalyst') && header.value !== 'totalProyecto'"
                    type="number"
                    v-model="rentabilidadProyecto.horasAnalistaInteligencia[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast2Months(fechasRentabilidadProyecto[key+1])"
                ></v-text-field>
                <!-- Horas Analista Junior Inteligencia -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursIntelligenceAnalystJunior')" >
                  {{ horasAnalistaJuniorInteligencia }}
                </div>
                <v-text-field
                    v-else-if="item.name ===$t('lHoursIntelligenceAnalystJunior') && header.value !== 'totalProyecto'"
                    type="number"
                    v-model="rentabilidadProyecto.horasAnalistaJuniorInteligencia[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast2Months(fechasRentabilidadProyecto[key+1])"
                ></v-text-field>
                <!-- Horas Analista Datos -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursDataAnalyst')" >
                  {{ horasAnalistaDatos }}
                </div>
                <v-text-field
                    v-else-if="item.name ===$t('lHoursDataAnalyst') && header.value !== 'totalProyecto'"
                    type="number"
                    v-model="rentabilidadProyecto.horasAnalistaDatos[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast2Months(fechasRentabilidadProyecto[key+1])"
                ></v-text-field>
                <!-- Horas Analista Datos Junior -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursDataAnalystJunior')" >
                  {{ horasAnalistaDatosJunior }}
                </div>
                <v-text-field
                    v-else-if="item.name ===$t('lHoursDataAnalystJunior') && header.value !== 'totalProyecto'"
                    type="number"
                    v-model="rentabilidadProyecto.horasAnalistaDatosJunior[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast2Months(fechasRentabilidadProyecto[key+1])"
                ></v-text-field>
                <!-- Otros Costes -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lOtherCosts')" >
                      {{ otrosCostesTotal !== null ? otrosCostesTotal + "€" : null}}
                </div>
                <v-text-field
                    v-else-if="item.name === $t('lOtherCosts')"
                    type="number"
                    v-model="rentabilidadProyecto.otrosCostes[fechasRentabilidadProyecto[key-1]]"
                    class="v-text-field-table"
                    suffix="€"
                    @change="actualizarDatosEjecucion"
                    :disabled="isDatePast(fechasRentabilidadProyecto[key-1])"
                ></v-text-field>
                <!-- Costes Total -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name === $t('lTotalCosts') && costeTotalProyectoCosteTotal >=0" style="color:green">
                  {{ costeTotalProyectoCosteTotal === 0 ? null:
                    costeTotalProyectoCosteTotal.toFixed(2).toString().replace(".", ",") + "€" }}
                </div>
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name === $t('lTotalCosts') && costeTotalProyectoCosteTotal < 0" style="color:red" >
                  {{ costeTotalProyectoCosteTotal === 0 ? null:
                    costeTotalProyectoCosteTotal.toFixed(2).toString().replace(".", ",") + "€" }}
                </div>
                <div class="center" v-else-if="item.name === $t('lTotalCosts')" >
                  {{ costeTotal[key-1] === 0 ? null:
                    costeTotal[key-1].toFixed(2).toString().replace(".", ",") + "€" }}
                </div>
                <!-- Margen Bruto -->
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name === $t('lGrossMargin') && costeTotalProyectoMargenBruto >= 0" style="color:green">
                  {{ costeTotalProyectoMargenBruto === 0 ? '0':
                    costeTotalProyectoMargenBruto.toFixed(2).toString().replace(".", ",") + "€"}}
                </div>
                <div class="center" v-else-if="header.value === 'totalProyecto' && item.name === $t('lGrossMargin') && costeTotalProyectoMargenBruto < 0" style="color:red">
                  {{ costeTotalProyectoMargenBruto === 0 ? '0':
                    costeTotalProyectoMargenBruto.toFixed(2).toString().replace(".", ",") + "€"}}
                </div>
                <div class="center" v-else-if="item.name === $t('lGrossMargin')" >
                  {{margenBruto[key] === 0 ? '0': margenBruto[key].toFixed(2).toString().replace(".", ",") + "€"}}
                </div>
                <!-- Rentabilidad -->
                <div class="center" v-else-if="item.name === $t('lRentability') && header.value === 'totalProyecto' && parseFloat(costeTotalProyectoMargenBruto)/parseFloat(distribucionIngresos[key]) >= 0" style="color:green">
                  {{!isFinite(parseFloat(costeTotalProyectoMargenBruto)/parseFloat(distribucionIngresos[key])) ?
                    null : ((parseFloat(costeTotalProyectoMargenBruto)/parseFloat(distribucionIngresos[key]))*100).toFixed(2).toString().replace(".", ",") + " %"}}
                </div>
                <div class="center" v-else-if="item.name === $t('lRentability') && header.value === 'totalProyecto' && parseFloat(costeTotalProyectoMargenBruto)/parseFloat(distribucionIngresos[key]) < 0" style="color:red">
                  {{!isFinite(parseFloat(costeTotalProyectoMargenBruto)/parseFloat(distribucionIngresos[key])) ?
                    null : ((parseFloat(costeTotalProyectoMargenBruto)/parseFloat(distribucionIngresos[key]))*100).toFixed(2).toString().replace(".", ",") + " %"}}
                </div>
                <div class="center" v-else-if="item.name === $t('lRentability')" >
                  {{!isFinite(parseFloat(margenBruto[key])/parseFloat(distribucionIngresos[key])) ?
                    null : ((parseFloat(margenBruto[key])/parseFloat(distribucionIngresos[key]))*100).toFixed(2).toString().replace(".", ",") + " %"}}
                </div>

                <div v-else>{{ item[header.value] }}</div>
              </td>
            </tr>
          </tbody>
        </template>
        <!-- template para mostrar empleado TAM con formato [idCiaEmpleado] - [nombre] [apellido1] [segundoApellido]-->
        <!-- TODO -->
        <template v-slot:[`item.empleadoTAM`]="{item}">
          <tooltip-tabla v-if="item.empleadoTAM!=null"
            :tooltipText="item.empleadoTAM.idCiaEmpleado + ' - ' +item.empleadoTAM.nombre + ' ' +item.empleadoTAM.primerApellido + ' ' +item.empleadoTAM.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.tipoAlarma`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.tipoAlarma ? $t('lPeriodicAlarm') : $t('lEventAlarm')"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <!-- personalizacion de columna periodicidad-->
        <template v-slot:[`item.periodicidad`]="{ item }">
          <v-container>
            {{ item.tipoAlarma ? item.periodicidad : 0 }}
          </v-container>
        </template>
        <!-- personalizacion de columna tipo notificacion-->
        <template v-slot:[`item.tipoNotificacion`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.tipoAlarma ? item.tipoNotificacion : $t('lNotificationTypeEmailSent')"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <!--          &lt;!&ndash; Personalización de columna de boton de apagado y encendido &ndash;&gt;-->
        <template v-if="viewAlarm" v-slot:[`item.estado`]="{ item }">
          <v-row >
            <v-col style="max-width: 70px">
              <span class="switch-estado">OFF</span>
            </v-col>
            <v-switch
                :disabled="!!item.fechaBaja"
                inset
                v-model="item.estado"
                @change="changeEstado(item)"
            >
            </v-switch>
            <v-col>
              <span class="switch-estado">ON</span>
            </v-col>
          </v-row>
        </template>
        <template v-else v-slot:[`item.estado`]="{ item }">
          <tooltip-tabla
                  :tooltipText= "item.estado"
                  textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.fechaInicio`]="{ item }">
          <span v-if="item.fechaInicio ? item.fechaInicio.includes('-') : null"> {{ item.fechaInicio ? item.fechaInicio.split('-').reverse().join('.') : null }} </span>
          <span v-else-if="item.fechaInicio ? item.fechaInicio.includes('/') : null">{{ item.fechaInicio ? item.fechaInicio.split('/').join('.') : null }}</span>
        </template>
        <template v-slot:[`item.fechaFin`]="{ item }">
          <span v-if="item.fechaFin ? item.fechaFin.includes('-') : null"> {{ item.fechaFin ? item.fechaFin.split('-').reverse().join('.') : null }} </span>
          <span v-else-if="item.fechaFin ? item.fechaFin.includes('/') : null">{{ item.fechaFin ? item.fechaFin.split('/').join('.') : null }}</span>
        </template>
        <template v-slot:[`item.fechaGarantia`]="{ item }">
          <span v-if="item.fechaGarantia ? item.fechaGarantia.includes('-') : null"> {{ item.fechaGarantia ? item.fechaGarantia.split('-').reverse().join('.') : null }} </span>
          <span v-if="item.fechaGarantia ? item.fechaGarantia.includes('/') : null">{{ item.fechaGarantia ? item.fechaGarantia.split('/').join('.') : null }}</span>
        </template>
        <template v-slot:[`item.fechaModi`]="{ item }">
          <span v-if="item.fechaModi != null">{{ item.fechaModi ? (new Date(item.fechaModi).toLocaleString()).split('/').join('.') : null }}</span>
        </template>
        <template v-slot:[`item.fechaPublicacion`]="{ item }">
          <span v-if="item.fechaPublicacion != null">{{ item.fechaPublicacion ? item.fechaPublicacion.split('-').reverse().join('.') : null }}</span>
        </template> 
        <template v-slot:[`item.horaFichaje`]="{item}">
          {{ item.horaFichaje ? new Date(Date.parse(item.horaFichaje)).toLocaleDateString().split("/").join(".") + " "
        + new Date(Date.parse(item.horaFichaje)).getHours().toLocaleString(undefined, {minimumIntegerDigits: 2,
          useGrouping:false})+ ':'
        + new Date(Date.parse(item.horaFichaje)).getMinutes()
            .toLocaleString(undefined, {minimumIntegerDigits: 2, useGrouping:false})
          : null }}
        </template>
        <template v-slot:[`item.fechaBajaCia`]="{ item }">
          <span v-if="item.fechaBajaCia != null">{{ item.fechaBajaCia ? item.fechaBajaCia.split('-').reverse().join('.') : null }}</span>
        </template>
        <template v-slot:[`item.nombreEstado`]="{ item }">
          <badge v-if="item.nombreEstado === 'Pendiente'"
                 :title="item.nombreEstado"
                 :type="'solicitudPendiente'">
          </badge>
          <badge v-if="item.nombreEstado === 'Cancelada'"
                 :title="item.nombreEstado"
                 :type="'solicitudCancelada'">
          </badge>
          <badge v-if="item.nombreEstado === 'Validada'"
                 :title="item.nombreEstado"
                 :type="'solicitudValidada'">
          </badge>
          <badge v-if="item.nombreEstado === 'Completada'"
                 :title="item.nombreEstado"
                 :type="'solicitudDisfrutada'">
          </badge>
          <badge v-if="item.nombreEstado === 'Rechazada'"
                 :title="item.nombreEstado"
                 :type="'solicitudRechazada'">
          </badge>
        </template>
        <template v-slot:[`item.fechaJornada`]="{item}">
          {{ item.fechaJornada ? new Date(Date.parse(item.fechaJornada)).toISOString().substring(0,10).split('-').reverse().join('.') : null }}
        </template>
        <template v-slot:[`item.tiempoTotal`]="{item}">
          {{secondsToHms(item.tiempoTotal)}}
        </template>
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
        <!--  id Proyecto       -->
        <template v-slot:[`item.proyecto.idProyecto`]="{ item }">
            <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
               {{item.proyecto.idProyecto}}
            </span>

        </template>
        <!--  Iconos de oferta       -->
        <template v-slot:[`item.tieneOferta`]="{ item }">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"><v-icon dense style="color: #026FC1" v-if="item.tieneEquipoTrabajo === true" class="px-2">mdi-account-group</v-icon></span>
            </template>
            <span>{{ $t("ttTeam") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"><v-icon dense style="color: #026FC1" v-if="item.tieneOferta === true" class="px-2">mdi-file-word</v-icon></span>
            </template>
            <span>{{ $t("ttOffer") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"><v-icon dense style="color: #026FC1" v-if="item.tienePedido === true" class="px-2">mdi-file-excel</v-icon></span>
            </template>
              <span>{{ $t("ttOrder") }}</span>
          </v-tooltip>
        </template>
        <!-- actions to menu for redirect -->
        <template v-if="redirect" v-slot:[`item.actions`]="{ item }">
                <v-icon
                  :color="'primary'"
                  :disabled="item.idEstadoImputacion !== 1 && item.idEstadoImputacion !== 4"
                  @click="$router.push({ name: 'iasPasadasEditar', params: item })"
                  class="mr-2"
                >
                  mdi-pencil
                </v-icon>
        </template>

        <template v-else-if="flagHistorialSolicitudesVacaciones" v-slot:[`item.actions`]="{ item }">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
          <v-icon
           @click="callDelete(item)"
           style="color: red"
           :disabled="item.solicitudesVacaciones.estadoVacaciones.estado !== 'Pendiente' &&
                      item.solicitudesVacaciones.estadoVacaciones.estado !== 'Validada'"
           v-bind="attrs"
           v-on="on"
           class="mr-2"
          >
            mdi-close-circle-outline
          </v-icon>
            </template>
            <span>Cancelar solicitud</span>
          </v-tooltip>
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-icon
                  :disabled="!item.solicitudesVacaciones.estadoVacaciones.estado.includes('Rechazada')"
                  :class="{iconNotice: item.solicitudesVacaciones.estadoVacaciones.estado.includes('Rechazada'),
                  disabledIcon: !item.solicitudesVacaciones.estadoVacaciones.estado.includes('Rechazada')}"
                  v-bind="attrs"
                  v-on="on"
                  class="mr-2"
              >
                mdi-chat-plus-outline
              </v-icon>
            </template>
            <span>Estado: {{ item.solicitudesVacaciones.estadoVacaciones.descripcion }} </span>
            <span v-if="(item.solicitudesVacaciones.estadoVacaciones.estado.includes('Rechazada'))
                        && (item.solicitudesVacaciones.descripcion != null)">
              - Motivo: {{ item.solicitudesVacaciones.descripcion }}</span>
          </v-tooltip>
          <!--
          <v-icon
              :disabled="item.solicitudesVacaciones.estadoVacaciones.estado !== 'Disfrutada'"
              :class="{iconDisfrutada: item.solicitudesVacaciones.estadoVacaciones.estado == 'Disfrutada',
                  disabledIcon: item.solicitudesVacaciones.estadoVacaciones.estado.includes('Rechazada')||
                item.solicitudesVacaciones.estadoVacaciones.estado.includes('Cancelada')}"
          >
            mdi-check-circle-outline
          </v-icon>-->
        </template>

        <template v-else-if="flagValidacionIaRtVal" v-slot:[`item.actions`]>
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="confirmarRechazo(obj)" v-if="callReject">
                  <v-list-item-content>
                    <v-list-item-title>{{ $t('tReject') }}</v-list-item-title>
                  </v-list-item-content>
              </v-list-item>
              <v-list-item  @click="confirmarValidate(obj)" v-if="callAccept">
                <v-list-item-content>
                  <v-list-item-title>{{ $t('tValidate') }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>

        <template v-else-if="flagEmployeeWithoutIa" v-slot:[`item.actions`]="{item}">
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="confirmarEnvioEmail(item)" v-if="callEmail">
                  <v-list-item-content>
                    <v-list-item-title>{{ $t('lNotificationTypeEmailSent') }}</v-list-item-title>
                  </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>

        <template v-else-if="flagClientRent" v-slot:[`item.actions`]="{item}">
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn :disabled="item.estado === 'FINALIZADO'" icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="editItem(item)">
                <v-list-item-content>
                  <v-list-item-title>{{ $t('bEdit') }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>

        <template v-else-if="viewAlarm" v-slot:[`item.actions`]="{item}">
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="editItem(item)">
                <v-list-item-content>
                  <v-list-item-title>{{ $t('bEdit') }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>

        <!-- acciones de menu -->
        <template v-else v-slot:[`item.actions`]="{item}">
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="editItem(item)" v-if="callEdit && !(item.fechaBaja != null || item.idCiaUsuarioBaja != null)">
                  <v-list-item-content>
                    <v-list-item-title>{{ $t('ttEdit') }}</v-list-item-title>
                  </v-list-item-content>
              </v-list-item>
              <v-list-item  @click="activeItem(item)" v-if="(item.fechaBaja != null || item.idCiaUsuarioBaja != null) && callEdit">
                <v-list-item-content>
                  <v-list-item-title>{{ $t('ttActivate') }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item  @click="deleteItem(item)" v-if="callDelete && !(item.fechaBaja != null || item.idCiaUsuarioBaja != null)">
                <v-list-item-content>
                  <v-list-item-title v-if="item.fechaBaja || item.fechaBajaCia || item.fechaBajaCia === null || item.fechaBaja === null">{{ $t('ttDeactivate') }}</v-list-item-title>
                  <v-list-item-title v-else>{{ $t('ttDeactivate') }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>

      </v-data-table>
    </v-card>

    <v-card color="transparent" elevation="0" class="px-5" v-if="historial && !noPaginacion" >
      <v-row class="mt-3 d-flex flex-row justify-space-between">
        <v-col cols="auto" >
          <v-row class="ml-2">
            <p class="mb-0 mt-3 pr-0 hide_element1000px">{{this.$t('lRowsPerPage')}}</p>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 hide_element1000px" style="max-width: 90px"></v-select>
          </v-row>
        </v-col>
        <v-col cols="auto"  class="custom-pagination" >
          <v-pagination v-if="deshabilitarPaginacion(pageCount)"  v-model="page" :length="pageCount" :total-visible="5" class="mt-n2"></v-pagination>
        </v-col>
        <v-col cols="auto"  v-if="deshabilitarPaginacion(pageCount)" class="mr-0">
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0 hide_element1000px">{{this.$t('lGoToPage')}}</p>
            <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0 hide_element1000px" style="max-width: 90px" ></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>

    <v-dialog
        v-if="infoActividad"
        v-model="this.infoHelp"
        width="50%"
        max-height="50%"
        @click:outside="infoHelp = false"
    >
      <info-proyectos-imputacion-actividad></info-proyectos-imputacion-actividad>
    </v-dialog>
  </div>
</template>

<script>
import {alarmaService} from "@/services/mantenimiento/alarma.service";
import TooltipTabla from '../components/TooltipTabla.vue'
import Badge from '../components/ui/BaseBadge.vue'
import validations from "@/mixins/validations";
import dialogAvisos from "@/components/Avisos/Dialog";
import infoProyectosImputacionActividad from "@/components/InfoProyectosImputacionActividad";

export default {
  name: "ComponenteTabla",
  components: {
    TooltipTabla,
    Badge,
    dialogAvisos,
    infoProyectosImputacionActividad
  },
  props:{
    headers:{type:Array, required:true},
    elements:{type:Array, required: true},
    callEdit:{type:Function},
    callActiveItem:{type:Function},
    callDelete:{type:Function},
    search:{type:String},
    itemClass:{type:Function},
    viewAlarm: {type: Boolean},
    redirect: {type: Boolean },
    flagTitleWithRent: {type: Boolean},
    flagTitleWithoutRent: {type: Boolean},
    flagTitle:{type: Boolean},
    cardTitle: {type: String},
    flagSearch: {type: Boolean},
    flagClientRent: {type: Boolean},
    flagValidacion: {type:Boolean},
    flagValidacionIA: {type: Boolean},
    Abstract: {type:Object},
    flagAbstract :{type: Boolean},
    flagVistaContactos: {type: Boolean},
    flagValidadoresYEquipo: {type: Boolean},
    flagRoles:{type:Boolean},
    loadingData:{type:Boolean},
    flagHistorialSolicitudesVacaciones:{type:Boolean},
    flagSearchByState:{type:Boolean},
    callCheck:{type:Function},
    flagEmpleadoData:{Type:Boolean},
    empleadoData:{Type:Object},
    callShowSolape:{type:Function},
    messageOverlaps:{Type: Boolean},
    callAccept:{type:Function},
    callReject:{type:Function},
    callEmail: {type:Function},
    flagValidacionVacacionesPL:{Type:Boolean},
    flagValidacionVacacionesManager:{Type:Boolean},
    flagHistorialVacaciones:{Type:Boolean},
    flagOfertas: {type:Boolean},
    flagPedidos: {type:Boolean},
    flagVacacionesPasadas: {type:Boolean, default: false}, //Este flag se usa principalmente para mostrar el nombre del
    // empleado cuando viene el nombre completo en un string, en caso contrario se desglosará, se llama flag-vacaciones-pasadas
    // porque esa vista es donde ocurre, no obstante pueden aparecer más en la aplicación ya que desde backend no se ha
    // establecido un formato a la hora de enviar estos datos del empleado.
    flagValidacionIaRtVal: {type:Boolean},
    flagEmployeeWithoutIa: {type:Boolean},
    // Rentabilidad de un proyecto
    noPaginacion: {type:Boolean, default: false},
    disabledRentInicalyValorOferta: {type:Boolean},
    disabledRentMinObj: {type:Boolean},
    otrosCostesDisabled: {type:Boolean},
    // Estados de rentabilidad
    flagRentabilidadProyectoEstados: {type:Boolean},
    estadosOfertaProyecto:{type:Object},
    IdEstadoProyecto: {type:Number},
    estadoProyectoDesplegable: {type:Object},
    userLoggedInIdCia: {type:Number},
    roles: {type:Array},
    // Datos de ejecución
    flagRentabilidadProyectoDatosEjecucion: {type:Boolean, default: false},
    rentabilidadProyecto:{type:Object},
    fechasRentabilidadProyecto:{type:Array},
    calculoTotalGradoAvance: {type:String},
    calculoTotalHorasOtros:{type:String},
    otrosCostesTotal: {type:String},
    horasTotales: {type:Array},
    costeTotal: {type:Array},
    margenBruto: {type:Array},
    distribucionIngresos: {type:Array},
    costeTotalProyectoCosteTotal: {type:Number},
    costeTotalProyectoMargenBruto: {type:Number},
    costeTotalProyectoHorasTotales: {type:Number},
    horasPL: {type:String},
    horasDesigner: {type:String},
    horasDeveloper: {type:String},
    horasBecario: {type:String},
    horasAnalistaInteligencia: {type:String},
    horasAnalistaJuniorInteligencia: {type:String},
    horasAnalistaDatos: {type:String},
    horasAnalistaDatosJunior: {type:String},
    // Validación IAs
    obj: {type:Array},
    infoActividad: {type: Boolean, default: false}
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      dataSearched:'',

      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
      information:[
        {text: 'Todos los elementos', disabled: false,},
        {text: 'Proyectos Activos', disabled: false,},
        {text: 'Proyectos en proceso', disabled: false,},
        {text: 'Proyectos Cancelados', disabled: false,},
        {text: 'Papelera', disabled: false,}
      ],
      rules: {
          validations: validations,
        },
      codeOptions:[
          'Orden ascendente',
          'Orden descendente'
      ],
      statusOptions:[
          'Activo',
          'Aprobado',
          'En proceso',
          'Cancelado',
          'Rechazados'
      ],
      dateOptions:[
          'Más recientes',
          'Más antiguos',
          'Año en curso',
          'Años anteriores'
      ],
      rolesEmpleados: [
        {label: this.$t('lRoleAdmin'), idRol:1},
        {label: this.$t('lRoleAdminIQA'), idRol:2},
        {label: this.$t('lRoleComunicacion'), idRol:3},
        {label: this.$t('lRoleDirector'), idRol:4},
        {label: this.$t('lRoleJefeProyecto'), idRol:5},
        {label: this.$t('lRoleManager'), idRol:6},
        {label: this.$t('lRoleRespComercial'), idRol:7},
        {label: this.$t('lRoleValidador'), idRol:9}
      ],
      historial: true,
      rolesEmployee: [],
      isOnlyRT: false,

      infoHelp: false,
    }
  },
  methods:{
    getIcon(id){
      switch (id){
        case 0:
          return 'mdi-percent'
        case 1:
          return 'mdi-currency-eur'
        case 2:
          return 'mdi-alarm'
        case 3:
          return 'mdi-account-clock'
        case 4:
          return 'mdi-account-star'
        case 5:
          return 'mdi-format-color-fill'
        case 6:
          return 'mdi-laptop-account'
        case 7:
          return 'mdi-school'
        case 8:
          return 'mdi-chart-bar'
        case 9:
          return 'mdi-account-details'
        case 10:
          return 'mdi-chart-scatter-plot'
        case 11:
          return 'mdi-chart-scatter-plot'
        case 12:
          return 'mdi-currency-eur'
        case 13:
          return 'mdi-currency-eur'
        case 14:
          return 'mdi-currency-eur'
        case 15:
          return 'mdi-chart-line'
        default:
          return ''


      }
    },
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    historialFalse(){
      this.historial=false
    },
    historialTrue(){
      this.historial=true
    },
    confirmarRechazo(item){
      this.callReject(item)
    },
    confirmarValidate(item){
      this.callAccept(item)
    },
    confirmarEnvioEmail(item){
      this.callEmail(item)
    },
    downloadOffer(nameFileFromUrl){
      this.$emit('downloadOfferEvent', nameFileFromUrl)
    },
    downloadOrder(nameFileFromUrl){
      this.$emit('downloadOrderEvent', nameFileFromUrl)
    },
    /**
     * Mét0do que convierte segundos a minutos y horas. Además incrementa una variable
     * con las horas totales
     * @param d segundos de un día
     * @returns {string} Cadena con horas y minutos
     */
    secondsToHms(d) {
      d = Number(d);
      let h = Math.floor(d / 3600)
      let m = Math.floor(d % 3600 / 60)
      if(h===0 && m === 0){
        return '--'
      } else {
        if(h<10)
          h = "0" + h;
        if(m<10)
          m = "0" + m;
        return h + ':' + m
      }

    },

    getColor (estado) {
      if (estado === 'Baja') return 'red'
      else if (estado === 'Media') return 'yellow'
      else return 'green'
    },

    formatterEuro(value) {
     let result = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR'})

     return result.format(value)
    },

    colorStates(item){
      switch (item.estadoImputacion.idEstadoImputacion) {
        case 1:
          return "#F5B7B1"
        case 2:
          return  "#2874A6"
        case 3:
          return  "#7DCEA0"
        case 4:
          return "#F5B7B1"
        case 5:
          return "#AED6F1"
        case 6:
          return "#F5B7B1"
      }
    },
    editItem(item){
      this.callEdit(item)
    },
    activeItem(item){
      this.callActiveItem(item)
    },
    deleteItem(item){
      this.callDelete(item)
    },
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
    /**
     * Metodo que cambia el estado de la alarma en la BBDD
     */
    changeEstado(item) {
      alarmaService
          .updateAlarma(item)
          .then(() => {
            this.getAlarms(this.filterActive);
            this.gestionAvisos(
                "success",
                this.$t("tOkAlert"),
                this.$t("lEditAlert"),
                false, false
            );
          })
          .catch((error) => {
            this.gestionAvisos(
                "error",
                this.$t("tErrorAlert"),
                this.$t("e" + error.response.headers["errorKey"]),
                false, false
            );
          });
    },
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    deshabilitarPaginacion(pageCount){
      return pageCount !== 1;
    },
    formatDatePeriodo(date){
      let fecha = new Date(date)
      let numMonth = fecha.getMonth()
      let year = fecha.getFullYear()
      let month = null;
      let day = fecha.getDate()



      switch(numMonth) {
        case 0:
          month = "Ene";
          break;
        case 1:
          month = "Feb";
          break;
        case 2:
          month = "Mar";
          break;
        case 3:
          month = "Abr";
          break;
        case 4:
          month = "May";
          break;
        case 5:
          month = "Jun";
          break;
        case 6:
          month = "Jul";
          break;
        case 7:
          month = "Ago";
          break;
        case 8:
          month = "Sep";
          break;
        case 9:
          month = "Oct";
          break;
        case 10:
          month = "Nov";
          break;
        case 11:
          month = "Dic";
          break;
      }

      fecha = day + ' de ' + month + ' ' + year

      return fecha
    },
    formatDateFechaAlta(date){
      let fecha = new Date(date)
      let numMonth = fecha.getMonth()
      let year = fecha.getFullYear()
      let month = null;
      let day = fecha.getDate()



      switch(numMonth) {
        case 0:
          month = "Enero";
          break;
        case 1:
          month = "Febrero";
          break;
        case 2:
          month = "Marzo";
          break;
        case 3:
          month = "Abril";
          break;
        case 4:
          month = "Mayo";
          break;
        case 5:
          month = "Junio";
          break;
        case 6:
          month = "Julio";
          break;
        case 7:
          month = "Agosto";
          break;
        case 8:
          month = "Septiembre";
          break;
        case 9:
          month = "Octubre";
          break;
        case 10:
          month = "Noviembre";
          break;
        case 11:
          month = "Diciembre";
          break;
      }

      fecha = day + ' de ' + month + ' ' + year

      return fecha
    },
    calculateDays(item){
      return item.solicitudVacaciones.diasPasadosConsumidos + item.solicitudVacaciones.diasPresenteConsumidos + item.solicitudVacaciones.diasSobreEsfuerzoConsumidos
    },
    confirmarRevisar(item){
      this.callCheck(item)
    },
    confirmarVerSolape(item){
      this.callShowSolape(item)
    },    
    actualizarDatosEjecucion(){
      let datos = this.rentabilidadProyecto
      this.$emit('actualizarDatosEjecucion', datos)
    },
    actualizarEstados(item){
      this.$emit('actualizarEstados', item)
    },
  },
  computed:{
    searchData:{
      get: function(){
        return this.search
      },
      setter: function(value){
        this.dataSearched = value
      }
    },

    isDark(){
      return this.$vuetify.theme.dark
    },
    isDatePast: function() {
        let today = new Date();
        let currentDate;
        let editable = false;

        if (today.getMonth()>8){
          currentDate = today.getFullYear()+'-'+(today.getMonth()+1);
        }
        else{
          currentDate = today.getFullYear()+'-0'+(today.getMonth()+1);
        }
        // Compruebo que el proyecto está en esta acuerdo o pedido
        /** ACUERDO = 4, PEDIDO = 6 */
        if (this.IdEstadoProyecto === 4 || this.IdEstadoProyecto === 6){
          editable = true
        }
        return function (date) {
          return (date < currentDate || (this.userLoggedInIdCia !== this.estadoProyectoDesplegable.idCiaRT
              && !this.roles.includes("ROLE_ADMIN")) || !editable)

        };

      },
    isDatePast2Months: function() {
        let today = new Date();
        let currentDate;
        var editable = false;
        if (today.getMonth()>8){
          currentDate = today.getFullYear()+'-'+(today.getMonth());
        }
        else{
          currentDate = today.getFullYear()+'-0'+(today.getMonth());
        }
        // Compruebo que el proyecto está en esta acuerdo o pedido
        /** ACUERDO = 4, PEDIDO = 6 */
        if (this.IdEstadoProyecto === 4 || this.IdEstadoProyecto === 6){
          editable = true
        }
        return function (date) {
          return (date < currentDate || (this.userLoggedInIdCia !== this.estadoProyectoDesplegable.idCiaRC
              && !this.roles.includes("ROLE_ADMIN") && !this.roles.includes("ROLE_JEFE_PROYECTO")) || !editable)
        };
      },
  },
  mounted() { 
    let user = JSON.parse(this.$store.getters.user)
    user.roles.forEach((rol, index) => {
      this.rolesEmployee[index] = user.roles[index].nombre;
    });

    if(this.rolesEmployee !== undefined){
      //En el caso de que sea PL y no sea los demás, se deahabilitarán las opciones de añadir pedido y cambiar el estado del proyecto
      this.isOnlyRT = this.rolesEmployee.includes("ROLE_JEFE_PROYECTO") &&
          !this.rolesEmployee.includes("ROLE_ADMIN") &&
          !this.rolesEmployee.includes("ROLE_RESP_COMERCIAL") &&
          !this.rolesEmployee.includes("ROLE_DIRECTOR");
    }else{
      this.isOnlyRT =false
    }

    //En el caso de que no haya paginación para la tabla de ejecuciones de rentabilidad
    if(this.flagRentabilidadProyectoDatosEjecucion){
      this.itemsPerPage = this.elements.length
    }




  },
  created() {
    this.historial = !this.flagHistorialSolicitudesVacaciones;
  },
}
</script>

<style scoped>
.v-data-table  .v-data-table__wrapper table thead tr th{
  font-size: 14px!important;
}

</style>
<template>
  <div>
    <v-card elevation="0" class="rounded-xl mt-5 mr-3 ml-3 px-3" tile color="background3">

      <!-- Cabeceras para Proyectos con Rentabilidad -->
      <v-card-title v-if="flagTitleWithRent" style="font-size:3ex" class="pt-5">
          <span><bold>{{ cardTitle }} </bold></span>
          <v-spacer></v-spacer>
          <v-checkbox
              v-model="$parent.projectsFilterValueRentabilidad"
              :label="$t('lSeeActives2')"
          >
          </v-checkbox>
        </v-card-title>
        <!-- Cabeceras para Proyectos con Sin Rentabilidad -->
        <v-card-title v-if="flagTitleWithoutRent" style="font-size:3ex" class="pt-5">
          <span><bold>{{ cardTitle }} </bold></span>
          <v-spacer></v-spacer>
          <v-checkbox
              v-model="$parent.projectsFilterValueSinRentabilidad"
              :label="$t('lSeeActives2')"
          >
          </v-checkbox>
        </v-card-title>
        <!-- Cabecera para el input de búsqueda -->
        <v-card-title v-if="flagSearch" >
            <v-text-field class="text-field-class"
                          outlined v-model="search" 
                          append-icon="mdi-magnify"
                          :label="$t('ttSearchByNameOrCode')" 
                          single-line 
                          hide-details
                          >
            </v-text-field>
        </v-card-title>

      <table id="tablaResumen" v-if="flagAbstract" class="ml-4 tablaResumen my-3">
        <tr >
          <th scope="row" class="d-flex justify-start pl-2 border_top_left border_bottom_left" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" style="width: 100px">Estados</th>
          <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" ><span>Disfrutada</span> <v-icon dense class="mt-n1 ml-1">mdi-umbrella-beach-outline</v-icon> </th>
          <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" ><span>Validada</span> <v-icon dense class="mt-n1 ml-1">mdi-account-check</v-icon></th>
          <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"><span>Rechazada</span> <v-icon dense class="mt-0 ml-1">mdi-cancel</v-icon></th>
          <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"><span>Cancelada</span> <v-icon dense class="mt-0 ml-1">mdi-close</v-icon></th>
          <th scope="col" class="border_top_right border_bottom_right" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"><span>Pendiente</span> <v-icon dense class="mt-0 ml-1">mdi-exclamation</v-icon></th>
        </tr>
        <tr >
          <th scope="row" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" class="d-flex justify-start pl-2 border_top_left border_bottom_left">Solicitudes</th>
          <td style="width: 130px"><span class="d-flex justify-center">{{ Abstract.Disfrutada }}</span></td>
          <td style="width: 130px"><span class="d-flex justify-center">{{ Abstract.Validada }}</span></td>
          <td style="width: 130px"><span class="d-flex justify-center">{{ Abstract.Rechazada }}</span></td>
          <td style="width: 130px; "><span class="d-flex justify-center">{{ Abstract.Cancelada }}</span></td>
          <td class="border_top_right border_bottom_right" style="width: 100px; "><span class="d-flex justify-center">{{ Abstract.Pendiente }}</span></td>
        </tr>

      </table>
      <!--<v-row>
        <v-breadcrumbs :items="information" divider="|"></v-breadcrumbs>
      </v-row>-->
      <!--<v-row class="px-5">
        <v-col cols="12" sm="8">
          <v-row>
            <v-col cols="6" sm="2">
              <v-autocomplete :items="codeOptions" outlined label="Código" prepend-inner-icon="mdi-layers-triple"  class="text-field-class">
              </v-autocomplete>
            </v-col>
            <v-col cols="6" sm="2">
              <v-autocomplete :items="statusOptions" outlined label="Estado" prepend-inner-icon="mdi-download-circle-outline" class="text-field-class">
              </v-autocomplete>
            </v-col>
            <v-col cols="6" sm="2">
              <v-autocomplete :items="dateOptions" outlined label="Fecha" prepend-inner-icon="mdi-calendar" class="text-field-class">
              </v-autocomplete>
            </v-col>
            <v-col cols="6" sm="1">
              <v-autocomplete :items="accionesLote" outlined class="text-field-class">
                <v-icon>mdi-plus</v-icon>
              </v-autocomplete>
            </v-col>
          </v-row>
        </v-col>
        <v-spacer></v-spacer>
        <v-col cols="12" sm="2" align="right">
          <v-btn>Filtrar
          </v-btn>
        </v-col>
      </v-row>-->
      <v-row class="d-flex flex-row justify-space-between mb-8">
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0">{{this.$t('lRowsPerPage')}}</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 selectSize"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-none d-md-flex">{{elements.length}} {{$t('lElementsFounded')}}</v-subheader>
          <p v-if="deshabilitarPaginacion(pageCount)" class="mb-0 mt-3 pr-0">{{$t('lGoToPage')}}</p>
          <v-select v-if="deshabilitarPaginacion(pageCount)" v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0 selectSize" ></v-select>
        </v-row>
      </v-row>
      <v-data-table :headers="headers" :disable-sort="false" :items="elements" :page.sync="page"
                    hide-default-footer  @page-count="pageCount = $event" :items-per-page="itemsPerPage"
                    :loading="this.elements.length === 0" class="elevation-0 table mt-3 mb-3"
                    :class="{headerTablaDark: isDark, headerTablaLight: !isDark,scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark}"
                    :loading-text="$t('lLoading')" :search="search" :no-reults="this.elements.length===0"
                    :no-data-text="this.$t('tNoDataAvailable')" :item-class="itemClass">
        <!-- COMUNICACION -->
        <template v-slot:[`item.nombre`]="{ item }">
          <tooltip-tabla
            v-if = "(item.nombre != null) && (item.primerApellido != null) && (item.segundoApellido != null)"
            :tooltipText= "item.nombre + ' ' + item.primerApellido + ' ' + item.segundoApellido"
            textMaxLength= 25
          ></tooltip-tabla>
          <!-- TODO -->
          <!-- AHORA -->
<!--           <tooltip-tabla
            v-else-if = "item.descripcion != null"
            :tooltipText= "item.descripcion"
            textMaxLength= 25
          ></tooltip-tabla>
          <tooltip-tabla
            v-else-if = "item.descripcion = null"
            :tooltipText= "$t('lNoVideoDescription')"
            textMaxLength= 25
          ></tooltip-tabla> -->
          <!-- TODO -->
          <tooltip-tabla
            v-else
            :tooltipText= "item.nombre"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
<!--  ANTES       <template v-slot:[`item.nombre`]="{ item }">
          <v-tooltip max-width="50%" top>
            <template v-slot:activator="{ on, attrs }">
              <p v-bind="attrs" v-on="on">{{ item.nombre }} {{item.primerApellido}} {{item.segundoApellido}} </p>
            </template>
            <span top v-if="item.descripcion !=null">{{ item.descripcion }}</span>
            <span top v-else>{{ $t('lNoVideoDescription')}}</span>
          </v-tooltip>
        </template> -->
        <!-- TODO ¿Tooltips para enlaces videos? -->
        <template v-slot:[`item.url`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.url"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <!-- FICHAJE -->
        <template v-slot:[`item.value`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.value"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.tarjeta`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.tarjeta"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.nombreCompleto`]="{ item }">
          <tooltip-tabla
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
        <!-- TODOS -->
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
        <template v-slot:[`item.cliente`]="{ item }">
          <tooltip-tabla
            :tooltipText= "item.cliente"
            textMaxLength= 25
          ></tooltip-tabla>
        </template>
        <template v-slot:[`item.email`]="{ item }">
          <tooltip-tabla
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
        <!------------- slots para rentabilidad ------------------->
        <template v-slot:[`item.valorOferta`]="{ item}">
            {{ formatterEuro(item.valorOferta) }}
          </template>

          <template v-slot:[`item.rentabilidadMinimaObjetivo`]="{ item }">
              {{ item.rentabilidadMinimaObjetivo + '%'}}
          </template>

          <template v-slot:[`item.rentabilidadActualFinal`]="{ item }">
            <v-chip :color="getColor(item.rentabilidad)" dark>
              {{ item.rentabilidadActualFinal + '%'}}
            </v-chip>
          </template>
        <template v-slot:[`item.rentabilidadInicial`]="{ item }">
              {{ item.rentabilidadInicial + '%'}}
        </template>
        <template v-slot:[`item.oferta`]="{ item }">
            <v-icon v-if="item.oferta" color="green">{{item.oferta}} mdi-checkbox-marked-circle</v-icon>
            <v-icon v-else color="orange">mdi-minus-circle</v-icon>
        </template>
        <template v-slot:[`item.pedido`]="{ item }">
            <v-icon v-if="item.pedido" color="green">{{item.pedido}} mdi-checkbox-marked-circle</v-icon>
            <v-icon v-else color="orange">mdi-minus-circle</v-icon>
        </template>
        <!-- consultado estado validacion -->
        <template v-if="flagValidacionIA"  v-slot:body="{ items }">
        <tr v-for="(item,d) in items" :key="d">
          <td
              v-for="(header,n) in headers"
              class=" headcol  pt-1 pb-1"
              :key="n"
          >
            <div v-if="header.value === 'idCiaEmpleado'" class="ml-5" >
              {{ item.idCiaEmpleado }}
            </div>
            <div v-else-if="header.value === 'codigo'" class="ml-5">
              {{ item.codigo  }}
            </div>
            <div v-else-if="header.value === 'nombre'" class="ml-5">
              {{ item.nombre  }}
            </div>
            <div v-else style="text-align: center" :class="item[header.value] !== undefined ? item[header.value].color : ''">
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
                class=" headcol  pt-1 pb-1"
                :key="n"
            >
              <div v-if="header.value==='idCiaEmpleado'" class="ml-5">
                {{ item.idCiaEmpleado }}
              </div>
              <div v-else-if="header.value==='nombreCompleto'" class="ml-5">
                {{ item.nombreCompleto }}
              </div>
              <div v-else-if="header.value==='manager'" class="ml-5">
                {{ item.manager }}
              </div>
              <div v-else-if="header.value==='total'" class="centrar_texto">
                {{ item.total }}
              </div>
              <div v-else style="text-align: center" :class="item[header.value] !== undefined ? item[header.value].color : ''">
                {{ item[header.value] ? item[header.value].value : '' }}
              </div>
            </td>
          </tr>
          <!------------  ------------->
        </template>
        <!-- template para mostrar empleado TAM con formato [idCiaEmpleado] - [nombre] [apellido1] [segundoApellido]-->
        <!-- TODO -->
        <template v-slot:[`item.empleadoTAM`]="{item}">
          {{item.empleadoTAM !== null ?
            item.empleadoTAM.idCiaEmpleado + ' - ' +
            item.empleadoTAM.nombre + ' ' +
            item.empleadoTAM.primerApellido + ' ' +
            item.empleadoTAM.segundoApellido
            : ''}}
        </template>
        <!-- TODO -->
        <template v-slot:[`item.cliente`]="{item}">

          {{ flagClientRent ? item.cliente : item.cliente.nombre }}
        </template>
        <template v-slot:[`item.tipoAlarma`]="{ item }">
          <v-container>
            {{ item.tipoAlarma ? $t("lPeriodicAlarm") : $t("lEventAlarm") }}
          </v-container>
        </template>
        <!-- personalizacion de columna periodicidad-->
        <template v-slot:[`item.periodicidad`]="{ item }">
          <v-container>
            {{ item.tipoAlarma ? item.periodicidad : 0 }}
          </v-container>
        </template>
        <!-- personalizacion de columna tipo notificacion-->
        <template v-slot:[`item.tipoNotificacion`]="{ item }">
          <v-container>
            {{item.tipoAlarma ? item.tipoNotificacion : $t("lNotificationTypeEmailSent") }}
          </v-container>
        </template>
        <!--          &lt;!&ndash; Personalización de columna de boton de apagado y encendido &ndash;&gt;-->
        <template v-if="viewAlarm" v-slot:[`item.estado`]="{ item }">
          <v-row >
            <v-col >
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
        <template v-slot:[`item.portada`]="{ item }">
        <span>
           <v-icon color="green" v-if="item.portada === true">
             mdi-check-circle-outline
           </v-icon>
        </span>
        </template>
        <template v-slot:[`item.fechaInicio`]="{ item }">
          <span v-if="item.fechaInicio.includes('-')"> {{ item.fechaInicio.split('-').reverse().join('.') }} </span>
          <span v-else-if="item.fechaInicio != null">{{ item.fechaInicio.split('/').join('.') }}</span>
        </template>
        <template v-slot:[`item.fechaFin`]="{ item }">
          <span v-if="item.fechaFin.includes('-')"> {{ item.fechaFin.split('-').reverse().join('.') }} </span>
          <span v-else-if="item.fechaFin != null">{{ item.fechaFin.split('/').join('.') }}</span>
        </template>
        <template v-slot:[`item.fechaGarantia`]="{ item }">
          <span v-if="item.fechaGarantia != null">{{ item.fechaGarantia.split('/').join('.') }}</span>
        </template>
        <template v-slot:[`item.fechaModi`]="{ item }">
          <span v-if="item.fechaModi != null">{{(new Date(item.fechaModi).toLocaleString()).split('/').join('.')}}</span>
        </template>
        <template v-slot:[`item.fechaPublicacion`]="{ item }">
          <span v-if="item.fechaPublicacion != null">{{ item.fechaPublicacion.split('-').reverse().join('.') }}</span>
        </template> 
        <template v-slot:[`item.horaFichaje`]="{item}">
          {{ new Date(Date.parse(item.horaFichaje)).toLocaleDateString().split("/").join("-") + " "
        + new Date(Date.parse(item.horaFichaje)).getHours().toLocaleString(undefined, {minimumIntegerDigits: 2,
          useGrouping:false})+ ':'
        + new Date(Date.parse(item.horaFichaje)).getMinutes()
            .toLocaleString(undefined, {minimumIntegerDigits: 2, useGrouping:false})
          }}
        </template>
        <template v-slot:[`item.fechaBajaCia`]="{ item }">
          <span v-if="item.fechaBajaCia != null">{{ item.fechaBajaCia.split('-').reverse().join('.') }}</span>
        </template>
        <template v-slot:[`item.nombreEstado`]="{ item }">
          <v-chip class="ma-2" :color="colorStates(item)">
            {{item.nombreEstado}}
          </v-chip>
        </template>
        <!--  Formatos de fechas       -->
        <template v-slot:[`item.proyecto.fechaInicio`]="{ item }">
            <span v-if="item.proyecto.fechaInicio != null">{{
                item.proyecto.fechaInicio.split('-').reverse().join('.')
              }}</span>
        </template>
        <template v-slot:[`item.proyecto.fechaFin`]="{ item }">
            <span v-if="item.proyecto.fechaFin != null">{{
                item.proyecto.fechaFin.split('-').reverse().join('.')
              }}</span>
        </template>
        <template v-slot:[`item.proyecto.fechaGarantia`]="{ item }">
            <span v-if="item.proyecto.fechaGarantia != null">{{
                item.proyecto.fechaGarantia.split('-').reverse().join('.')
              }}</span>
        </template>
        <!--  Icono de oferta       -->
        <template v-slot:[`item.proyecto.idProyecto`]="{ item }">
            <span v-if="!isDark" style="color: #026FC1">
               {{item.proyecto.idProyecto}}
            </span>
            <span v-else style="color: white">
               {{item.proyecto.idProyecto}}
            </span>
        </template>
        <!--  Iconos de oferta       -->
        <template v-slot:[`item.tieneOferta`]="{ item }">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"><v-icon dense color="blue" v-if="item.tieneEquipoTrabajo === true" class="px-2">mdi-account-group</v-icon></span>
            </template>
            <span>{{ $t("ttTeam") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"><v-icon dense color="blue" v-if="item.tieneOferta === true" class="px-2">mdi-file-word</v-icon></span>
            </template>
            <span>{{ $t("ttOffer") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"><v-icon dense color="blue" v-if="item.tienePedido === true" class="px-2">mdi-file-excel</v-icon></span>
            </template>
              <span>{{ $t("ttOrder") }}</span>
          </v-tooltip>
        </template>
        <!-- actions to menu for redirect -->
        <template v-if="redirect" v-slot:[`item.actions`]="{ item }">
                <v-icon
                  :color="'primary'"
                  :disabled="item.idEstadoImputacion != 1 && item.idEstadoImputacion != 4"
                  @click="$router.push({ name: 'iasPasadasEditar', params: item })"
                  class="mr-2"
                >
                  mdi-pencil
                </v-icon>
        </template>
        <!-- acciones de menu -->
        <template v-else slot="item.actions" slot-scope="{item}">
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="editItem(item)">
                  <v-list-item-content>
                    <v-list-item-title>{{ $t('ttEdit') }}</v-list-item-title>
                  </v-list-item-content>
              </v-list-item>
              <v-list-item  @click="deleteItem(item)" v-if="callDelete">
                <v-list-item-content>
                  <v-list-item-title>{{ $t('ttDelete') }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>
      </v-data-table>
    </v-card>
    <v-card color="background1" elevation="0" class="px-5">
      <v-row class="mt-3">
        <v-col cols="12" md="3" >
          <v-row>
            <p class="mb-0 mt-3 pr-0">{{this.$t('lRowsPerPage')}}</p>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 selectSize"></v-select>
          </v-row>
        </v-col>
        <v-col cols="12" md="6" class="custom-pagination" >
          <v-pagination v-if="deshabilitarPaginacion(pageCount)"  v-model="page" :length="pageCount" :total-visible="5" class="mt-n2"></v-pagination>
        </v-col>
        <v-col cols="12" md="3" v-if="deshabilitarPaginacion(pageCount)" class="mr-0">
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0">{{this.$t('lGoToPage')}}</p>
            <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0 selectSize" ></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>
  </div>
</template>

<script>
import {alarmaService} from "@/services/mantenimiento/alarma.service";
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";
import TooltipTabla from '../components/TooltipTabla.vue'

export default {
  name: "ComponenteTabla",
  components: {
    TooltipTabla
  },
  props:{
    headers:{type:Array, required:true},
    elements:{type:Array, required: true},
    callEdit:{type:Function},
    callDelete:{type:Function},
    search:{type:String},
    itemClass:{type:Function},
    viewAlarm: {type: Boolean},
    redirect: {type: Boolean },
    flagTitleWithRent: {type: Boolean},
    flagTitleWithoutRent: {type: Boolean},
    cardTitle: {type: String},
    flagSearch: {type: Boolean},
    flagClientRent: {type: Boolean},
    flagValidacion: {type:Boolean},
    flagValidacionIA: {type: Boolean},
    Abstract: {type:Object},
    flagAbstract :{type: Boolean}
  },
  data() {
    return {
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
    }
  },
  methods:{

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
      //console.log('Estado alarma', item.estado)
      alarmaService
          .updateAlarma(item)
          .then(() => {
            this.getAlarms(this.filterActive);
            gestionarAvisos(
                "success",
                this.$t("tOkAlert"),
                this.$t("lEditAlert")
            );
          })
          .catch((error) => {
            gestionarErrores(
                error,
                "error",
                this.$t("tErrorAlert"),
                this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
            );
          });
    },
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    deshabilitarPaginacion(pageCount){
      if(pageCount==1){
        return false
      } else
      return true
    },
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
  }
}
</script>

<style scoped>
.selectSize {
  max-width: 75px;
}
.v-data-table  .v-data-table__wrapper table thead tr th{
  font-size: 14px!important;
}

.Pendiente {
  background-color: #e0dbd7;
}
.Validada {
  background-color: rgba(2,111,193,0.5)
}
.Rechazada {
  background-color: rgba(193,22,32,0.5)
}
.Disfrutada{
  background-color: rgba(81,180,78,0.5)
}
.Cancelada{
  background-color: rgba(242, 244, 103, 0.5)
}

.Modificada{
  background-color: rgba(242, 244, 103, 0.5)
}

.Completada {
  background-color: #51B44E;
}

</style>
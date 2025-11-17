<template>
  <div id="componenteTabla">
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
    <v-card
      elevation="0"
      class="rounded-xl mt-5 mr-3 ml-3 px-3"
      tile
      color="background3"
    >
      <v-row v-if="flagTitle" class="pt-5 ml-3 pb-5">
        <h2 class="font-weight-bold mt-1">{{ cardTitle }}</h2>
        <div
          class="ml-2 mt-n1"
          v-show="flagHistorialSolicitudesVacaciones && !historial"
        >
          <v-btn icon plain @click="historialTrue" large>
            <v-icon> mdi-menu-down </v-icon>
          </v-btn>
        </div>
        <div
          class="ml-2 mt-n1"
          v-show="flagHistorialSolicitudesVacaciones && historial"
        >
          <v-btn icon plain @click="historialFalse" large>
            <v-icon> mdi-menu-up </v-icon>
          </v-btn>
        </div>
      </v-row>

      <v-row v-if="flagTitleRentHistory" class="pt-5 ml-3 pb-5">
        <h2 class="font-weight-bold mt-1">{{ cardTitle }}</h2>
        <div
          class="ml-2 mt-n1"
          v-show="flagHistoricoRentabilidad && !historial"
        >
          <v-btn icon plain @click="historialTrue" large>
            <v-icon> mdi-menu-down </v-icon>
          </v-btn>
        </div>
        <div
          class="ml-2 mt-n1"
          v-show="flagHistoricoRentabilidad && historial"
        >
          <v-btn icon plain @click="historialFalse" large>
            <v-icon> mdi-menu-up </v-icon>
          </v-btn>
        </div>
      </v-row>

      <v-row v-if="flagEmpleadoData" class="ml-3 pt-3">
        <h3 class="text_light font-weight-bold">
          {{ empleadoData.idCiaEmpleado }}
        </h3>
        <h3 class="ml-2">{{ empleadoData.nombreCompleto }}</h3>
      </v-row>
      <!-- Cabeceras para Proyectos con Rentabilidad -->
      <v-card-title
        v-if="flagTitleWithRent"
        style="font-size: 3ex"
        class="pt-5"
      >
        <h3 class="font-weight-bold">{{ cardTitle }}</h3>
        <v-spacer></v-spacer>
        <v-checkbox
          v-model="$parent.projectsFilterValueRentabilidad"
          :label="$t('lSeeActives2')"
        >
        </v-checkbox>
      </v-card-title>
      <!-- Cabeceras para Proyectos con Sin Rentabilidad -->
      <v-card-title
        v-if="flagTitleWithoutRent"
        style="font-size: 3ex"
        class="pt-5"
      >
        <h3 class="font-weight-bold">{{ cardTitle }}</h3>
        <v-spacer></v-spacer>
        <v-checkbox
          v-model="$parent.projectsFilterValueSinRentabilidad"
          :label="$t('lSeeActives2')"
        >
        </v-checkbox>
      </v-card-title>
      <!-- Cabecera para el input de búsqueda -->
      <v-card-title v-if="flagSearch">
        <v-text-field
          class="text-field-class"
          outlined
          v-model="dataSearched"
          append-icon="mdi-magnify"
          :label="$t('ttSearchByNameOrCode')"
          single-line
          hide-details
        >
        </v-text-field>
      </v-card-title>

      <v-card-title v-if="flagSearch2">
        <v-text-field
          class="text-field-class"
          outlined
          v-model="dataSearched"
          append-icon="mdi-magnify"
          :label="$t('lFilterSigning')"
          single-line
          hide-details
        >
        </v-text-field>
      </v-card-title>

      <!-- Cabecera para el input de búsqueda por estado -->
      <v-card-title v-if="flagSearchByState && historial">
        <v-row cols="12" sm="3">
          <v-autocomplete
            outlined
            class="text-field-class"
            v-model="selectEstadoVacaciones"
            :items="itemsEstadoVacaciones"
            item-text="estado"
            :label="$t('lState')"
            clearable
            @click:clear="selectEstadoVacaciones = ''"
          >
          </v-autocomplete>
          <v-btn
            v-if="searchFunction"
            class="mb-4 ml-3"
            right
            color="primary"
            @click="find"
            >{{ $t("bSearch") }}
          </v-btn>
        </v-row>
      </v-card-title>

      <v-row class="d-flex justify-center mx-4" v-if="flagAbstract">
        <table id="tablaResumen" class="tablaResumen my-3" style="width: 100%">
          <tr>
            <th
              scope="row"
              class="d-flex justify-start pl-2 border_top_left border_bottom_left"
              :class="{
                header_cell_abstract_dark: isDark,
                header_cell_abstract_light: !isDark,
              }"
              style="width: auto"
            >
              Estados
            </th>
            <th
              scope="col"
              style="width: auto"
              :class="{
                header_cell_abstract_dark: isDark,
                header_cell_abstract_light: !isDark,
              }"
            >
              <v-icon dense class="mt-0 mr-1">mdi-exclamation</v-icon>
              <span>Pendiente</span>
            </th>
            <th
              scope="col"
              style="width: auto"
              :class="{
                header_cell_abstract_dark: isDark,
                header_cell_abstract_light: !isDark,
              }"
            >
              <v-icon dense class="mt-n1 mr-1">mdi-account-check</v-icon>
              <span>Validada</span>
            </th>
            <th
              scope="col"
              style="width: auto"
              :class="{
                header_cell_abstract_dark: isDark,
                header_cell_abstract_light: !isDark,
              }"
            >
              <v-icon dense class="mt-n1 mr-1"
                >mdi-umbrella-beach-outline</v-icon
              >
              <span>Disfrutada</span>
            </th>
            <th
              scope="col"
              style="width: auto"
              :class="{
                header_cell_abstract_dark: isDark,
                header_cell_abstract_light: !isDark,
              }"
            >
              <v-icon dense class="mt-n1 mr-1"
                >mdi-umbrella-beach-outline</v-icon
              >
              <span>Disfrutada/Pendiente</span>
            </th>
            <th
              scope="col"
              style="width: auto"
              :class="{
                header_cell_abstract_dark: isDark,
                header_cell_abstract_light: !isDark,
              }"
            >
              <v-icon dense class="mt-0 mr-1">mdi-cancel</v-icon>
              <span>Rechazada</span>
            </th>
            <th
              scope="col"
              class="border_top_right border_bottom_right"
              style="width: auto"
              :class="{
                header_cell_abstract_dark: isDark,
                header_cell_abstract_light: !isDark,
              }"
            >
              <v-icon dense class="mt-0 mr-1">mdi-close</v-icon>
              <span>Cancelada</span>
            </th>
          </tr>
          <tr>
            <th
              scope="row"
              :class="{
                header_cell_abstract_dark: isDark,
                header_cell_abstract_light: !isDark,
              }"
              class="d-flex justify-start pl-2 border_top_left border_bottom_left"
            >
              Solicitudes
            </th>
            <td style="width: auto">
              <span class="d-flex justify-center">{{
                Abstract.Pendiente
              }}</span>
            </td>
            <td style="width: auto">
              <span class="d-flex justify-center">{{ Abstract.Validada }}</span>
            </td>
            <td style="width: auto">
              <span class="d-flex justify-center">{{
                Abstract.Disfrutada
              }}</span>
            </td>
            <td style="width: auto">
              <span class="d-flex justify-center">{{
                Abstract ['Disfrutada/Pendiente']
              }}</span>
            </td>
            <td style="width: auto">
              <span class="d-flex justify-center">{{
                Abstract.Rechazada
              }}</span>
            </td>
            <td
              style="width: auto"
              class="border_top_right border_bottom_right"
            >
              <span class="d-flex justify-center">{{
                Abstract.Cancelada
              }}</span>
            </td>
          </tr>
        </table>
      </v-row>
      <v-row v-if="messageOverlaps" class="ml-4">
        <span>Coincidencias de periodos de vacaciones con el resto del equipo</span>
      </v-row>

      <v-row
        class="d-flex flex-row justify-space-between mb-8"
        v-if="historial && !noPaginacion"
      >
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0 hide_element1000px">{{
            this.$t("lRowsPerPage")
          }}</v-subheader>
          <v-select
            v-model="itemsPerPage"
            :items="itemsPerPageList"
            class="px-3 mx-3 mt-2 py-0"
            style="max-width: 90px"
          ></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-none d-md-flex"
            >{{ elements.length }} {{ $t("lElementsFounded") }}</v-subheader>
          <p class="mb-0 mt-3 pr-0 hide_element1000px">
            {{ $t("lGoToPage") }}
          </p>
          <v-select
            v-model="page"
            :items="getArrayNumPages(pageCount)"
            class="px-3 mr-1 mt-2 py-0"
            style="max-width: 90px"
          ></v-select>
        </v-row>
      </v-row>
      <v-data-table
        v-if="historial"
        :no-data-text="customNoDataText"
        :headers="headers"
        :disable-sort="false"
        :items="elements"
        :page.sync="page"
        hide-default-footer
        @page-count="pageCount = $event"
        :items-per-page="itemsPerPage"
        :loading="this.loadingData"
        class="elevation-0 table mt-3 mb-3"
        :class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
        }"
        :loading-text="$t('lLoading')"
        :search="dataSearched"
        :no-results="this.elements.length === 0"
        :header-props="{ sortIcon: null }"
        :item-class="itemClass"
      >
        <template #[`header.estado.nombre`]="{ header }" v-if="flagTooltipEstado">
          <v-tooltip bottom max-width="400">
            <template v-slot:activator="{ on, attrs }">
              <span
                v-bind="attrs"
                v-on="on"
              >{{ header.text }}</span>
            </template>
            <span>{{ $t('lStateDescription') }}</span>
          </v-tooltip>
        </template>

        <template #[`header.nombreActividad`]="{ header }" v-if="infoActividad">
          <div class="d-flex flex-row justify-start help-button">
            <v-icon
              class="mr-2"
              @click="infoHelp = true"
              :color="isDark ? 'white' : '#1B1B1B'"
              >mdi-help-circle</v-icon
            >
            <span>{{ header.text }}</span>
          </div>
        </template>

        <template #[`item.fullName`]="{ item }">
          <tooltip-tabla
            v-if="item.tooltip != null"
            :tooltipText="item.nombre"
          >
          </tooltip-tabla>
          <tooltip-tabla
            v-else-if="item.segundoApellido != null"
            :tooltipText="
              item.nombre +
              ' ' +
              item.primerApellido +
              ' ' +
              item.segundoApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
          <tooltip-tabla
            v-else
            :tooltipText="item.nombre + ' ' + item.primerApellido"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>

        <!-- PUESTOS -->
        <template #[`item.fechaInicioAplicacion`]="{ item }">
          <span>{{ formatDateFechaAlta(item.fechaInicioAplicacion) }}</span>
        </template>
        <template #[`item.costeHora`]="{ item }">
          <span>{{ item.costeHora }} </span>
        </template>
        <template #[`item.conRentabilidad`]="{ item }">
          <span v-if="item.conRentabilidad">{{ "Sí" }} </span>
          <span v-else>{{ "No" }} </span>
        </template>

        <!-- Sobreesfuerzo -->
        <template #[`item.emSolicitor`]="{ item }">
          <tooltip-tabla
            v-if="item.segundoApellido != null"
            :tooltipText="
              item.emSolicitor.nombre +
              ' ' +
              item.emSolicitor.primerApellido +
              ' ' +
              item.emSolicitor.segundoApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
          <tooltip-tabla
            v-else
            :tooltipText="
              item.emSolicitor.nombre + ' ' + item.emSolicitor.primerApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
         
        <!-- Dias de sobreesfuerzo -->
        <template #[`item.estadoSolicitud`]="{ item }">
          <badge
            v-if="item.estadoSolicitud.estado === 'Pendiente'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudPendiente'"
          >
          </badge>
          <badge
            v-if="item.estadoSolicitud.estado === 'Cancelada'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudCancelada'"
          >
          </badge>
          <badge
            v-if="item.estadoSolicitud.estado === 'Validada'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudValidada'"
          >
          </badge>
          <badge
            v-if="item.estadoSolicitud.estado === 'Disfrutada'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudDisfrutada'"
          >
          </badge>
          <badge
            v-if="item.estadoSolicitud.estado === 'Rechazada'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudRechazada'"
          >
          </badge>
        </template>

        <template #[`item.estadoValidada`]="{ item }">
          <div class="d-flex justify-center">
            <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-btn
                    icon
                    small
                    color="red"
                    @click="confirmarRechazo(item)"
                    v-bind="attrs"
                    v-on="on"
                  >
                    <v-icon>mdi-close-circle-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{ $t("bReject") }}</span>
              </v-tooltip>
          </div> 
        </template>

        <template #[`item.validarSobreesfuerzo`]="{ item }">
          <v-tooltip bottom>
            <template #activator="{ on, attrs }">
              <v-btn v-if="flagValidacionSobreesfuerzo"
                :disabled="item.estadoSolicitud.estado === 'Cancelada' || item.estadoSolicitud.estado === 'Validada' || item.estadoSolicitud.estado === 'Rechazada'"
                icon
                small
                color="green"
                @click="confirmarValidate(item)"
                v-bind="attrs"
                v-on="on"
              >
                <v-icon>mdi-check-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{ $t("tValidate") }}</span>
          </v-tooltip>
         
          <v-tooltip bottom>
            <template #activator="{ on, attrs }">
              <v-btn
                icon
                small
                color="red"
                @click="confirmarRechazo(item)"
                v-bind="attrs"
                v-on="on"
              >
                <v-icon>mdi-close-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{ $t("bReject") }}</span>
          </v-tooltip>
        </template>
        <!-- Validacion IA -->
        <template #[`item.nombreActividad`]="{ item }">
          <tooltip-tabla
            v-if="item.nombreActividad != null"
            :tooltipText="item.nombreActividad"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.validadores.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.validadores.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>

        <!-- Tarjetas -->
        <template #[`item.tipoTarjeta`]="{ item }">
          <tooltip-tabla
            v-if="item.tipoTarjeta != null"
            :tooltipText="item.tipoTarjeta"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.procedencia`]="{ item }">
          <tooltip-tabla
            v-if="item.procedencia != null"
            :tooltipText="item.procedencia"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <!--  ANTES.  NO QUITAR FALTA IMPLEMENTAR       <template #[`item.nombre`]="{ item }">
                  <v-tooltip max-width="50%" top>
                    <template #activator="{ on, attrs }">
                      <p v-bind="attrs" v-on="on">{{ item.nombre }} {{item.primerApellido}} {{item.segundoApellido}} </p>
                    </template>
                    <span top v-if="item.descripcion !=null">{{ item.descripcion }}</span>
                    <span top v-else>{{ $t('lNoVideoDescription')}}</span>
                  </v-tooltip>
                </template> -->
        <!-- TODO ¿Tooltips para enlaces videos? -->
        <!--  <template #[`item.url`]="{ item }">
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
        <template #[`item.acTipoFichaje.nombre`]="{ item }">
          <tooltip-tabla
            v-if="item.acTipoFichaje.nombre != null"
            :tooltipText="item.acTipoFichaje.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.acTipoProcedencia.nombre`]="{ item }">
          <tooltip-tabla
            v-if="item.acTipoProcedencia.nombre != null"
            :tooltipText="item.acTipoProcedencia.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.value`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.value"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.tarjeta`]="{ item }">
          <tooltip-tabla
            v-if="item.tarjeta != null"
            :tooltipText="item.tarjeta"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.nombreCompleto`]="{ item }">
          <tooltip-tabla
            v-if="item.nombreCompleto != null"
            :tooltipText="item.nombreCompleto"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.tarjetaControlAcceso`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.tarjetaControlAcceso"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <!-- MANTENIMIENTO -->
        <!-- TODO. NO QUITAR FALTA IMPLEMENTAR-->
        <!--         <template #[`item.tipoCliente.nombre`]="{ item }">
                  <tooltip-tabla
                    :tooltipText= "item.tipoCliente.nombre"
                    textMaxLength= 25
                  ></tooltip-tabla>
                </template>
                <template #[`item.sector.nombre`]="{ item }">
                  <tooltip-tabla
                    :tooltipText= "item.sector.nombre"
                    textMaxLength= 25
                  ></tooltip-tabla>
                </template> -->
        <!--         <template #[`item.empleadoTAM`]="{ item }">
                  <tooltip-tabla
                    :tooltipText= "item.empleadoTAM.idCiaEmpleado + ' - ' + item.empleadoTAM.nombre + ' ' + item.empleadoTAM.primerApellido + ' ' + item.empleadoTAM.segundoApellido"
                    textMaxLength= 25
                  ></tooltip-tabla>
                </template> -->

        <template #[`item.primerApellido`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.primerApellido"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.segundoApellido`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.segundoApellido"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>

        <!-- Historial solicitud de vacaciones -->
        <template #[`item.solicitudesVacaciones.fechaAlta`]="{ item }">
          <!--{{ (new Date(item.solicitudesVacaciones.fechaAlta).toISOString().substring(0,10).split('-').reverse().join('.')) }}-->
          {{ formatDateFechaAlta(item.solicitudesVacaciones.fechaAlta) }}
        </template>
        <template #[`item.periodosVacaciones`]="{ item }">
          <div
            v-for="periodo in item.periodosVacaciones"
            :key="periodo.key"
            class="justify-center my-4"
          >
            <v-row>
              <div style="width: 110px !important">
                <span>{{ formatDatePeriodo(periodo.fechaInicio) }}</span>
              </div>
              <div class="mr-2">
                <v-icon
                  class="mx-2"
                  :class="{
                    flecha_icon_dark: isDark,
                    flecha_icon_light: !isDark,
                  }"
                  small
                >
                  mdi-arrow-right-box
                </v-icon>
              </div>
              <div>
                <span>{{ formatDatePeriodo(periodo.fechaFin) }}</span>
              </div>
            </v-row>
          </div>
        </template>
        <template #[`item.diasTotalesPeriodo`]="{ item }">
          <span class="ml-10">{{ item.diasTotalesPeriodo }}</span>
        </template>
        <template v-if="callShowSolape" #[`item.showSolape`]="{ item }">
          <v-row>
            <span class="align-end mt-5">{{ $t("lSeeOverlap") }}</span>
            <v-checkbox
              class="mt-3 ml-4"
              v-model="item.showSolape"
              @change="confirmarVerSolape(item)"
            ></v-checkbox>
          </v-row>
        </template>
        <!-- Tabla historial solicitud de vacaciones -->

        <template #[`item.solicitudesVacaciones.estadoVacaciones`]="{ item }">
          <tooltip-generico
            :descriptionText="
              item.solicitudesVacaciones.estadoVacaciones.descripcion
            "
            :tooltipText="getValidators(item)"
          />
        </template>

        <template #[`item.empleado.idCiaEmpleado`]="{ item }">
          <span
            style="font-weight: bold"
            :class="{
              codigoEmpleadoDark: isDark,
              codigoEmpleadoLight: !isDark,
            }"
            >{{ item.empleado.idCiaEmpleado }}</span
          >
        </template>

        <!-- Validación de vacaciones RRHH-->
        <template #[`item.solicitudesVacaciones.idCiaEmpleado`]="{ item }">
          <span style="font-weight: bold" class="codigoEmpleadoLight">{{
            item.solicitudesVacaciones.idCiaEmpleado
          }}</span>
        </template>
        <template #[`item.solicitudesVacaciones.empleado`]="{ item }">
          <tooltip-tabla
            v-if="item.segundoApellido != null"
            :tooltipText="
              item.solicitudesVacaciones.empleado.nombre +
              ' ' +
              item.solicitudesVacaciones.empleado.primerApellido +
              ' ' +
              item.solicitudesVacaciones.empleado.segundoApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
          <tooltip-tabla
            v-else
            :tooltipText="
              item.solicitudesVacaciones.empleado.nombre +
              ' ' +
              item.solicitudesVacaciones.empleado.primerApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
        </template>

        <!-- Historial solicitud de vacaciones final -->
        <!-- Validación de vacaciones PL-->
        <template #[`item.diasTotalesConsumidos`]="{ item }">
          <span class="ml-10">{{ item.diasTotalesConsumidos }}</span>
        </template>

        <template #[`item.validar`]="{ item }">
          <span v-if="flagValidacionVacacionesPL">{{ $t("tReview") }}</span>
          <v-btn
            v-if="flagValidacionVacacionesPL"
            icon
            x-small
            class="ml-2"
            color="iconColor"
            @click="confirmarRevisar(item)"
          >
            <v-icon>mdi-calendar-search</v-icon>
          </v-btn>

          <v-tooltip v-if="flagValidacionVacacionesManager" bottom>
            <template #activator="{ on, attrs }">
              <v-btn
                icon
                small
                color="green"
                @click="confirmarValidate(item)"
                v-bind="attrs"
                v-on="on"
                :disabled="
                  item.solicitudesVacaciones.estadoVacaciones.estado ===
                  'Validada'
                    ? true
                    : item.solicitudesVacaciones.estadoVacaciones.estado ===
                      'Disfrutada'
                "
              >
                <v-icon>mdi-check-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{ $t("tValidate") }}</span>
          </v-tooltip>

          <v-tooltip bottom v-if="flagValidacionVacacionesManager">
            <template #activator="{ on, attrs }">
              <v-btn
                icon
                small
                color="red"
                @click="confirmarRechazo(item)"
                v-bind="attrs"
                v-on="on"
              >
                <v-icon>mdi-close-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{ $t("bReject") }}</span>
          </v-tooltip>
        </template>

        <template #[`item.rechazarM`]="{ item }">
          <span v-if="flagValidacionVacacionesPL">{{ $t("tReview") }}</span>
          <v-btn
            v-if="flagValidacionVacacionesPL"
            icon
            x-small
            class="ml-2"
            color="iconColor"
            @click="confirmarRevisar(item)"
          >
            <v-icon>mdi-calendar-search</v-icon>
          </v-btn>

          <v-tooltip bottom>
            <template #activator="{ on, attrs }">
              <v-btn
                v-if="flagValidacionVacacionesManager"
                icon
                small
                color="red"
                :disabled="
                  item.estadoSolicitud.estado === 'Cancelada' ||
                  item.estadoSolicitud.estado === 'Validada' ||
                  item.estadoSolicitud.estado === 'Rechazada'
                "
                @click="confirmarRechazo(item)"
                class="ml-5"
                v-bind="attrs"
                v-on="on"
              >
                <v-icon>mdi-close-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{ $t("bReject") }}</span>
          </v-tooltip>
        </template>
        
        <template v-if="flagValidacionVacacionesManager" #[`item.empleado`]="{ item }">
          <tooltip-tabla
            v-if="item.empleado.segundoApellido != null"
            :tooltipText="
              item.empleado.nombre +
              ' ' +
              item.empleado.primerApellido +
              ' ' +
              item.empleado.segundoApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
          <tooltip-tabla
            v-else-if="
              item.empleado.nombre !== undefined &&
              item.empleado.primerApellido !== undefined
            "
            :tooltipText="
              item.empleado.nombre + ' ' + item.empleado.primerApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
          <tooltip-tabla
            v-else
            :tooltipText="item.empleado.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.manager`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.manager"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>

        <template #[`item.estadoSolicitud.estado`]="{ item }">
          <badge
            v-if="item.estadoSolicitud.estado === 'Pendiente'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudPendiente'"
          >
          </badge>
          <badge
            v-if="item.estadoSolicitud.estado === 'Cancelada'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudCancelada'"
          >
          </badge>
          <badge
            v-if="item.estadoSolicitud.estado === 'Validada'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudValidada'"
          >
          </badge>
          <badge
            v-if="item.estadoSolicitud.estado === 'Disfrutada'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudDisfrutada'"
          >
          </badge>
          <badge
            v-if="item.estadoSolicitud.estado === 'Rechazada'"
            :title="item.estadoSolicitud.estado"
            :type="'solicitudCancelada'"
          >
          </badge>
        </template>
        <template #[`item.estadoVacaciones`]="{ item }">
          <badge
            v-if="item.estadoVacaciones.estado === 'Pendiente'"
            :title="item.estadoVacaciones.estado"
            :type="'solicitudPendiente'"
          >
          </badge>
          <badge
            v-if="item.estadoVacaciones.estado === 'Cancelada'"
            :title="item.estadoVacaciones.estado"
            :type="'solicitudCancelada'"
          >
          </badge>
          <badge
            v-if="item.estadoVacaciones.estado === 'Validada'"
            :title="item.estadoVacaciones.estado"
            :type="'solicitudValidada'"
          >
          </badge>
          <badge
            v-if="item.estadoVacaciones.estado === 'Disfrutada'"
            :title="item.estadoVacaciones.estado"
            :type="'solicitudDisfrutada'"
          >
          </badge>
          <badge
            v-if="item.estadoVacaciones.estado === 'Rechazada'"
            :title="item.estadoVacaciones.estado"
            :type="'solicitudCancelada'"
          >
          </badge>
        </template>

        <template #[`item.cliente`]="{ item }">
          <tooltip-tabla
            :tooltipText="flagClientRent ? item.cliente : item.cliente.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.email`]="{ item }">
          <tooltip-tabla
            v-if="item.email != null"
            :tooltipText="item.email"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.manNombre`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.manNombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.manPrimerApellido`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.manPrimerApellido"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.empleadoDirector`]="{ item }">
          <tooltip-tabla
            :tooltipText="
              item.empleadoDirector.idCiaEmpleado +
              ' - ' +
              item.empleadoDirector.nombre +
              ' ' +
              item.empleadoDirector.primerApellido +
              ' ' +
              item.empleadoDirector.segundoApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.empleadoPM`]="{ item }">
          <tooltip-tabla
            v-if="item.empleadoPM.idCiaEmpleado !== null"
            :tooltipText="
              item.empleadoPM.idCiaEmpleado +
              ' - ' +
              item.empleadoPM.nombre +
              ' ' +
              item.empleadoPM.primerApellido +
              ' ' +
              item.empleadoPM.segundoApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
        </template>

        <template #[`item.descripcion`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.descripcion"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.clave`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.clave"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <!-- PROYECTOS -->
        <template #[`item.unidadEjecucion`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.unidadEjecucion"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.proyecto.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.proyecto.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.proyecto.estadoProyecto.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.proyecto.estadoProyecto.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.proyecto.cliente.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.proyecto.cliente.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.roles`]="{ item }">
          <span
            v-for="ctRoles in getAuthorities(item.roles)"
            :key="ctRoles.name"
          >
            {{ ctRoles }}
            <br />
          </span>
        </template>
        <template #[`item.puesto.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.puesto.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <!--  Pendiente de ordenar  -->
        <!--Validacion Sobreesfuerzo-->

        <template #[`item.fechaAlta`]="{ item }">
          {{ formatDateFechaSolicitud(item.fechaAlta) }}
        </template>
        
        <template #[`item.justificacion`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.justificacion"
            textMaxLength="10"
          ></tooltip-tabla>
        </template>

        <template #[`item.idCiaEmpleado`]="{ item }">
          <span
            style="font-weight: bold"
            :class="{
              codigoEmpleadoDark: isDark,
              codigoEmpleadoLight: !isDark,
            }"
          >
            {{ item.idCiaEmpleado }}
          </span>
        </template>

        <template #[`item.tipo`]="{ item }">
          <span
            style="font-weight: bold"
            :class="{
              codigoEmpleadoDark: isDark,
              codigoEmpleadoLight: !isDark,
            }"
          >
            {{ item.tipo }}
          </span>
        </template>

        <template #[`item.codigo`]="{ item }">
          <span
            style="font-weight: bold"
            :class="{
              codigoEmpleadoDark: isDark,
              codigoEmpleadoLight: !isDark,
            }"
          >
            {{ item.codigo }}
          </span>
        </template>
        <template #[`item.full_nameRC`]="{ item }">
          {{ item.responsableComercial.nombre }}
          {{ item.responsableComercial.primerApellido }}
          {{ item.responsableComercial.segundoApellido }}
        </template>
        <template #[`item.full_nameRT`]="{ item }">
          {{ item.responsableTecnico.nombre }}
          {{ item.responsableTecnico.primerApellido }}
          {{ item.responsableTecnico.segundoApellido }}
        </template>
        <!-- PROYECTO (DOCUMENTACIÓN) -->
        <template #[`item.url`]="{ item }">
          <tooltip-tabla
            v-if="!flagOfertas"
            :tooltipText="item.url"
            textMaxLength="25"
          ></tooltip-tabla>
           <a v-if="flagOfertas" @click="downloadOffer(item.idOferta)" style="cursor: pointer">
           {{ getLastURLItem(item.url) }}
           </a>
          <template v-else>
            <a
              v-if="item.fechaBaja !== null"
              style="color: black; cursor: default"
            >
              <tooltip-tabla
                :tooltipText="item.url.split(/\\|\//)[6]"
                textMaxLength="25"
                :lineThroughText="true"
              >
              </tooltip-tabla>
            </a>
            <a v-else @click="downloadOffer(item.idOferta)">
              <tooltip-tabla
                :tooltipText="item.url.split(/\\|\//)[6]"
                textMaxLength="25"
              >
              </tooltip-tabla>
            </a>
          </template>
        </template>
        <template #[`item.uri`]="{ item }">
          <tooltip-tabla
            v-if="!flagPedidos"
            :tooltipText="item.uri"
            textMaxLength="25"
          ></tooltip-tabla>
          <a v-if="flagPedidos" @click="downloadOrder(item.id)" style="cursor: pointer">
           {{ getLastURLItem(item.uri) }}
          </a>
          <template v-else>
            <a v-if="item.fechaBaja !== null" style="color: black">
              <tooltip-tabla
                :tooltipText="item.uri.split(/\\|\//)[6]"
                textMaxLength="25"
                :lineThroughText="true"
              >
              </tooltip-tabla>
            </a>
            <a v-else @click="downloadOrder(item.id)">
              <tooltip-tabla
                :tooltipText="item.uri.split(/\\|\//)[6]"
                textMaxLength="25"
              >
              </tooltip-tabla>
            </a>
          </template>
        </template>
        <template #[`item.autor`]="{ item }">
          <tooltip-tabla
            :tooltipText="
              flagPedidos
                ? item.empleadoAlta.nombre +
                  ' ' +
                  item.empleadoAlta.primerApellido +
                  ' ' +
                  item.empleadoAlta.segundoApellido
                : item.autor
            "
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.numeroVersion`]="{ item }">
          <template>
            {{ item.numeroVersion }}
          </template>
        </template>
        <template #[`item.numeroRevision`]="{ item }">
          <template>
            {{ item.numeroRevision }}
          </template>
        </template>
        <template #[`item.estadoOferta`]="{ item }">
          <template>
            {{ item.estadoOferta.nombre }}
          </template>
        </template>

        <template #[`item.oferta`]="{ item }">
          <v-icon v-if="item.oferta" color="green"
            >{{ item.oferta }} mdi-checkbox-marked-circle</v-icon
          >
          <v-icon v-else color="orange">mdi-minus-circle</v-icon>
        </template>
        <template #[`item.pedido`]="{ item }">
          <v-icon v-if="item.pedido" color="green"
            >{{ item.pedido }} mdi-checkbox-marked-circle</v-icon
          >
          <v-icon v-else color="orange">mdi-minus-circle</v-icon>
        </template>

        <template v-if="!viewAlarm" #[`item.nombre`]="{ item }">
          <tooltip-tabla
            v-if="
              item.nombre != null &&
              item.primerApellido != null &&
              item.segundoApellido != null
            "
            :tooltipText="
              flagVistaContactos || flagRoles || flagValidadoresYEquipo
                ? item.nombre
                : item.nombre +
                  ' ' +
                  item.primerApellido +
                  ' ' +
                  item.segundoApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
          <tooltip-tabla
            v-else
            :tooltipText="item.nombre"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template v-else #[`item.nombre`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.nombre"
            :conditional-text="item.descripcion"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <!-- consultado estado validacion -->
        <template v-if="flagValidacionIA" #body="{ items }">
          <tr v-for="(item, d) in items" :key="d">
            <td
              v-for="(header, n) in headers"
              class="headcol py-2"
              :key="n"
              :class="
                item[header.value] !== undefined ? item[header.value].color : ''
              "
            >
              <div
                v-if="header.value === 'idCiaEmpleado'"
                class="ml-5"
                :class="{
                  codigoEmpleadoDark: isDark,
                  codigoEmpleadoLight: !isDark,
                }"
              >
                <span style="font-weight: bold">{{ item.idCiaEmpleado }}</span>
              </div>
              <div v-else-if="header.value === 'codigo'" class="ml-5">
                <span style="font-weight: bold">{{ item.codigo }}</span>
              </div>
              <div v-else-if="header.value === 'nombre'" class="ml-5">
                <tooltip-tabla
                  :tooltipText="item.nombre"
                  textMaxLength="25"
                ></tooltip-tabla>
              </div>
              <div v-else style="text-align: center">
                {{ item[header.value] ? item[header.value].value : "" }}
              </div>
            </td>
          </tr>
          <!------------  ------------->
        </template>

        <!-- Consulta validacion vacaciones -->
        <template v-else-if="flagValidacion" #body="{ items }">
          <tr v-for="(item, d) in items" :key="d">
            <td
              v-for="(header, n) in headers"
              class="headcol centrar_texto pt-3 pb-3"
              :class="
                item[header.value] !== undefined ? item[header.value] : ''
              "
              :key="n"
            >
              <div
                v-if="header.value === 'codigo'"
                class="px-4 my-3"
                :class="{
                  codigoEmpleadoDark: isDark,
                  codigoEmpleadoLight: !isDark,
                }"
              >
                <span style="font-weight: bold">{{ item.codigo }}</span>
              </div>
              <div v-else-if="header.value === 'nombreCompleto'" class="px-4">
                <tooltip-tabla
                  :tooltipText="item.nombreCompleto"
                  textMaxLength="25"
                ></tooltip-tabla>
              </div>
              <div v-else-if="header.value === 'manager'" class="px-4">
                <tooltip-tabla
                  :tooltipText="item.manager"
                  textMaxLength="25"
                ></tooltip-tabla>
              </div>
              <div
                v-else-if="header.value === 'total'"
                class="text-center px-4"
              >
                {{ item.total }}
              </div>
              <div v-else style="text-align: center" class="px-4">
                {{ item[header.value] }}
              </div>
            </td>
          </tr>
        </template>
        <!-- template para mostrar empleado TAM con formato [idCiaEmpleado] - [nombre] [apellido1] [segundoApellido]-->

        <template #[`item.empleadoTAM`]="{ item }">
          <tooltip-tabla
            v-if="item.empleadoTAM != null"
            :tooltipText="
              item.empleadoTAM.idCiaEmpleado +
              ' - ' +
              item.empleadoTAM.nombre +
              ' ' +
              item.empleadoTAM.primerApellido +
              ' ' +
              item.empleadoTAM.segundoApellido
            "
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.tipoAlarma`]="{ item }">
          <tooltip-tabla
            :tooltipText="
              item.tipoAlarma ? $t('lPeriodicAlarm') : $t('lEventAlarm')
            "
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <!-- personalizacion de columna periodicidad-->
        <template #[`item.periodicidad`]="{ item }">
          <v-container>
            {{ item.tipoAlarma ? item.periodicidad : 0 }}
          </v-container>
        </template>
        <!-- personalizacion de columna tipo notificacion-->
        <template #[`item.tipoNotificacion`]="{ item }">
          <tooltip-tabla
            :tooltipText="
              item.tipoAlarma
                ? item.tipoNotificacion
                : $t('lNotificationTypeEmailSent')
            "
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <!--          &lt;!&ndash; Personalización de columna de boton de apagado y encendido &ndash;&gt;-->
        <template v-if="viewAlarm" #[`item.estadoAlarma`]="{ item }">
          <v-row>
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
        <template v-if="!viewAlarm" #[`item.estado`]="{ item }">
          <tooltip-tabla
            :tooltipText="item.estado"
            textMaxLength="25"
          ></tooltip-tabla>
        </template>
        <template #[`item.fechaInicio`]="{ item }">
          <span v-if="item.fechaInicio ? item.fechaInicio.includes('-') : null">
            {{
              item.fechaInicio
                ? item.fechaInicio.split("-").reverse().join(".")
                : null
            }}
          </span>
          <span
            v-else-if="item.fechaInicio ? item.fechaInicio.includes('/') : null"
            >{{
              item.fechaInicio ? item.fechaInicio.split("/").join(".") : null
            }}</span
          >
        </template>
        <template #[`item.fechaFin`]="{ item }">
          <span v-if="item.fechaFin ? item.fechaFin.includes('-') : null">
            {{
              item.fechaFin
                ? item.fechaFin.split("-").reverse().join(".")
                : null
            }}
          </span>
          <span
            v-else-if="item.fechaFin ? item.fechaFin.includes('/') : null"
            >{{
              item.fechaFin ? item.fechaFin.split("/").join(".") : null
            }}</span
          >
        </template>
        <template #[`item.fechaGarantia`]="{ item }">
          <span
            v-if="item.fechaGarantia ? item.fechaGarantia.includes('-') : null"
          >
            {{
              item.fechaGarantia
                ? item.fechaGarantia.split("-").reverse().join(".")
                : null
            }}
          </span>
          <span
            v-if="item.fechaGarantia ? item.fechaGarantia.includes('/') : null"
            >{{
              item.fechaGarantia
                ? item.fechaGarantia.split("/").join(".")
                : null
            }}</span
          >
        </template>
        <template #[`item.fechaModi`]="{ item }">
          <span v-if="item.fechaModi != null">{{
            item.fechaModi
              ? new Date(item.fechaModi).toLocaleString().split("/").join(".")
              : null
          }}</span>
        </template>
        <template #[`item.fechaPublicacion`]="{ item }">
          <span v-if="item.fechaPublicacion != null">{{
            item.fechaPublicacion
              ? item.fechaPublicacion.split("-").reverse().join(".")
              : null
          }}</span>
        </template>
        <template #[`item.horaFichaje`]="{ item }">
          <span>
            {{ horasMinutos(item) }}
          </span>
        </template>
        <template #[`item.fechaBajaCia`]="{ item }">
          <span v-if="item.fechaBajaCia != null">{{
            item.fechaBajaCia
              ? item.fechaBajaCia.split("-").reverse().join(".")
              : null
          }}</span>
        </template>
        <template #[`item.nombreEstado`]="{ item }">
          <badge
            v-if="item.nombreEstado === 'Pendiente'"
            :title="item.nombreEstado"
            :type="'solicitudPendiente'"
          >
          </badge>
          <badge
            v-if="item.nombreEstado === 'Cancelada'"
            :title="item.nombreEstado"
            :type="'solicitudCancelada'"
          >
          </badge>
          <badge
            v-if="item.nombreEstado === 'Validada'"
            :title="item.nombreEstado"
            :type="'solicitudValidada'"
          >
          </badge>
          <badge
            v-if="item.nombreEstado === 'Completada'"
            :title="item.nombreEstado"
            :type="'solicitudDisfrutada'"
          >
          </badge>
          <badge
            v-if="item.nombreEstado === 'Rechazada'"
            :title="item.nombreEstado"
            :type="'solicitudRechazada'"
          >
          </badge>
          <badge
            v-if="item.nombreEstado === 'Modificada'"
            :title="item.nombreEstado"
            :type="'solicitudModificada'"
          >
          </badge>
        </template>
        <template #[`item.fechaJornada`]="{ item }">
          {{
            item.fechaJornada
              ? new Date(item.fechaJornada)
                  .toLocaleDateString("es-ES", {
                    day: "2-digit",
                    month: "2-digit",
                    year: "numeric",
                  })
                  .split("/")
                  .join(".")
              : null
          }}
        </template>
        <template #[`item.tiempoTotal`]="{ item }">
          {{ secondsToHms(item.tiempoTotal) }}
        </template>
        <!--  Formatos de fechas       -->
        <template #[`item.proyecto.fechaInicio`]="{ item }">
          <span v-if="item.proyecto.fechaInicio != null">{{
            item.proyecto.fechaInicio
              ? item.proyecto.fechaInicio.split("-").reverse().join(".")
              : null
          }}</span>
        </template>
        <template #[`item.proyecto.fechaFin`]="{ item }">
          <span v-if="item.proyecto.fechaFin != null">{{
            item.proyecto.fechaFin
              ? item.proyecto.fechaFin.split("-").reverse().join(".")
              : null
          }}</span>
        </template>
        <template #[`item.proyecto.fechaGarantia`]="{ item }">
          <span v-if="item.proyecto.fechaGarantia != null">{{
            item.proyecto.fechaGarantia
              ? item.proyecto.fechaGarantia.split("-").reverse().join(".")
              : null
          }}</span>
        </template>
        <!--  id Proyecto       -->
        <template #[`item.proyecto.idProyecto`]="{ item }">
          <span
            style="font-weight: bold"
            :class="{
              codigoEmpleadoDark: isDark,
              codigoEmpleadoLight: !isDark,
            }"
          >
            {{ item.proyecto.idProyecto }}
          </span>
        </template>
        <!--  Iconos de oferta       -->
        <template #[`item.tieneOferta`]="{ item }">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template #activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"
                ><v-icon
                  dense
                  style="color: #026fc1"
                  v-if="item.tieneEquipoTrabajo === true"
                  class="px-2"
                  >mdi-account-group</v-icon
                ></span
              >
            </template>
            <span>{{ $t("ttTeam") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template #activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"
                ><v-icon
                  dense
                  style="color: #026fc1"
                  v-if="item.tieneOferta === true"
                  class="px-2"
                  >mdi-file-word</v-icon
                ></span
              >
            </template>
            <span>{{ $t("ttOffer") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template #activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on"
                ><v-icon
                  dense
                  style="color: #026fc1"
                  v-if="item.tienePedido === true"
                  class="px-2"
                  >mdi-file-excel</v-icon
                ></span
              >
            </template>
            <span>{{ $t("ttOrder") }}</span>
          </v-tooltip>
        </template>
        <!-- actions to menu for redirect -->
        <template v-if="redirect" #[`item.actions`]="{ item }">
          <v-icon
            :color="'primary'"
            :disabled="
              item.idEstadoImputacion !== 1 && item.idEstadoImputacion !== 4
            "
            @click="$router.push({ name: 'iasPasadasEditar', params: item })"
            class="mr-2"
          >
            mdi-pencil
          </v-icon>
        </template>

        <template
          v-else-if="flagHistorialSolicitudesVacaciones"
          #[`item.actions`]="{ item }"
        >
          <v-tooltip bottom>
            <template #activator="{ on, attrs }">
              <v-icon
                @click="callDelete(item)"
                style="color: red"
                :disabled="
                  item.solicitudesVacaciones.estadoVacaciones.estado !== 'Pendiente' &&
                  item.solicitudesVacaciones.estadoVacaciones.estado !== 'Disfrutada' && 
                  item.solicitudesVacaciones.estadoVacaciones.estado !==    'Validada' 
                "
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
            <template #activator="{ on, attrs }">
              <v-icon
                :disabled="
                  !item.solicitudesVacaciones.estadoVacaciones.estado.includes(
                    'Rechazada'
                  )
                "
                :class="{
                  iconNotice:
                    item.solicitudesVacaciones.estadoVacaciones.estado.includes(
                      'Rechazada'
                    ),
                  disabledIcon:
                    !item.solicitudesVacaciones.estadoVacaciones.estado.includes(
                      'Rechazada'
                    ),
                }"
                v-bind="attrs"
                v-on="on"
                class="mr-2"
              >
                mdi-chat-plus-outline
              </v-icon>
            </template>
            <span
              >Estado:
              {{ item.solicitudesVacaciones.estadoVacaciones.descripcion }}
            </span>
            <span
              v-if="
                item.solicitudesVacaciones.estadoVacaciones.estado.includes(
                  'Rechazada'
                ) && item.solicitudesVacaciones.descripcion != null
              "
            >
              - Motivo: {{ item.solicitudesVacaciones.descripcion }}</span
            >
          </v-tooltip>
        </template>

        <template
          v-else-if="flagValidacionIaRtVal"
          #[`item.actions`]="{ item }"
        >
          <v-menu offset-y transition="slide-y-transition">
            <template #activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="confirmarRechazo(item)" v-if="callReject">
                <v-list-item-content>
                  <v-list-item-title>{{ $t("tReject") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item @click="confirmarValidate(item)" v-if="callAccept">
                <v-list-item-content>
                  <v-list-item-title>{{ $t("tValidate") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>

        <template
          v-else-if="flagEmployeeWithoutIa"
          #[`item.actions`]="{ item }"
        >
          <v-menu offset-y transition="slide-y-transition">
            <template #activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="confirmarEnvioEmail(item)" v-if="callEmail">
                <v-list-item-content>
                  <v-list-item-title>{{
                    $t("lNotificationTypeEmailSent")
                  }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>

        <template v-else-if="flagClientRent" #[`item.actions`]="{ item }">
          <v-menu offset-y transition="slide-y-transition">
            <template #activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="editItem(item)">
                <v-list-item-content>
                  <v-list-item-title>{{ $t("bEdit") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>

        <template v-else-if="viewAlarm" #[`item.actions`]="{ item }">
          <v-menu offset-y transition="slide-y-transition">
            <template #activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="editItem(item)"
              v-if="
                  (item.fechaBaja == null || item.idCiaUsuarioBaja == null) &&
                  callEdit
                ">
                <v-list-item-content>
                  <v-list-item-title>{{ $t("bEdit") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item @click="deleteItem(item)"
                v-if="
                  (item.fechaBaja == null || item.idCiaUsuarioBaja == null) &&
                  callEdit
                ">
                <v-list-item-content>
                  <v-list-item-title>{{ $t("bDeactivate") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item
                @click="activeItem(item)"
                v-if="
                  (item.fechaBaja != null || item.idCiaUsuarioBaja != null) &&
                  callEdit
                "
              >
                <v-list-item-content>
                  <v-list-item-title>{{ $t("ttActivate") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>
        <!-- acciones de menu -->
        <template v-else #[`item.actions`]="{ item }">
          <v-menu offset-y transition="slide-y-transition">
            <template #activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item
                @click="editItem(item)"
                v-if="
                  callEdit &&
                  !(item.fechaBaja != null || item.idCiaUsuarioBaja != null)
                "
              >
                <v-list-item-content>
                  <v-list-item-title>{{ $t("ttEdit") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item
              @click="editAddPeriod(item)"
              v-if="
                callAdd &&
                !(item.fechaBaja != null || item.idCiaUsuarioBaja != null)
              "
            >
              <v-list-item-content>
                <v-list-item-title>{{ $t("ttAdd") }}</v-list-item-title>
              </v-list-item-content>
            </v-list-item>
              <v-list-item
                @click="activeItem(item)"
                v-if="
                  (item.fechaBaja != null || item.idCiaUsuarioBaja != null) &&
                  callEdit
                "
              >
                <v-list-item-content>
                  <v-list-item-title>{{ $t("ttActivate") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item
                @click="deleteItem(item)"
                v-if="
                  callDelete &&
                  !(item.fechaBaja != null || item.idCiaUsuarioBaja != null)
                "
              >
                <v-list-item-content>
                  <v-list-item-title
                    v-if="
                      item.fechaBaja ||
                      item.fechaBajaCia ||
                      item.fechaBajaCia === null ||
                      item.fechaBaja === null
                    "
                  >
                    {{ $t("ttDeactivate") }}
                  </v-list-item-title>
                  <v-list-item-title v-else>{{
                    $t("ttDelete")
                  }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>
      </v-data-table>
    </v-card>

    <v-card
      color="transparent"
      elevation="0"
      class="px-5"
      v-if="historial && !noPaginacion"
    >
      <v-row class="mt-3 d-flex flex-row justify-space-between">
        <v-col cols="auto">
          <v-row class="ml-2">
            <p class="mb-0 mt-3 pr-0 hide_element1000px">
              {{ this.$t("lRowsPerPage") }}
            </p>
            <v-select
              v-model="itemsPerPage"
              :items="itemsPerPageList"
              class="px-3 mx-3 mt-2 py-0 hide_element1000px"
              style="max-width: 90px"
            ></v-select>
          </v-row>
        </v-col>
        <v-col cols="auto" class="custom-pagination">
          <v-pagination
            v-model="page"
            :length="pageCount"
            :total-visible="7"
            class="mt-n2"
          ></v-pagination>
        </v-col>
        <v-col
          cols="auto"
          class="mr-0"
        >
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0 hide_element1000px">
              {{ this.$t("lGoToPage") }}
            </p>
            <v-select
              v-model="page"
              :items="getArrayNumPages(pageCount)"
              class="px-3 mr-1 mt-2 py-0 hide_element1000px"
              style="max-width: 90px"
            ></v-select>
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
import { alarmaService } from "@/services/mantenimiento/alarma.service";
import TooltipTabla from "@/components/ui/TooltipTabla.vue";
import TooltipGenerico from "@/components/ui/TooltipGenerico.vue";
import Badge from "../components/ui/BaseBadge.vue";
import validations from "@/mixins/validations";
import dialogAvisos from "@/components/Avisos/Dialog";
import infoProyectosImputacionActividad from "@/components/InfoProyectosImputacionActividad";
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  name: "ComponenteTabla",
  components: {
    TooltipTabla,
    TooltipGenerico,
    Badge,
    dialogAvisos,
    infoProyectosImputacionActividad,
  },
  props: {
    headers: { type: Array, required: true },
    elements: { type: Array, required: true },
    defaultItemsPerPage: { type: Number, default: 10 },
    pageProp: { type: Number, default: 1 },
    pageCountProp: { type: Number, default: 0 },
    callEdit: { type: Function },
    callActiveItem: { type: Function },
    callDelete: { type: Function },
    callAdd: { type: Function },
    search: { type: String },
    itemClass: { type: Function },
    viewAlarm: { type: Boolean, default: false },
    redirect: { type: Boolean },
    flagTooltipEstado: { type: Boolean},
    flagTitleRentHistory: { type: Boolean },
    flagTitleWithRent: { type: Boolean },
    flagTitleWithoutRent: { type: Boolean },
    flagTitle: { type: Boolean },
    cardTitle: { type: String },
    flagSearch: { type: Boolean },
    flagSearch2: { type: Boolean },
    flagClientRent: { type: Boolean },
    flagValidacion: { type: Boolean },
    flagValidacionIA: { type: Boolean },
    Abstract: { type: Object },
    flagAbstract: { type: Boolean },
    flagVistaContactos: { type: Boolean },
    flagValidadoresYEquipo: { type: Boolean },
    flagRoles: { type: Boolean },
    loadingData: { type: Boolean },
    flagHistorialSolicitudesVacaciones: { type: Boolean },
    flagHistoricoRentabilidad: { type: Boolean },
    itemsEstadoVacaciones: { type: Array },
    searchFunction: { type: Function },
    flagSearchByState: { type: Boolean },
    callCheck: { type: Function },
    flagEmpleadoData: { Type: Boolean },
    empleadoData: { Type: Object },
    callShowSolape: { type: Function },
    messageOverlaps: { Type: Boolean },
    callAccept: { type: Function },
    callReject: { type: Function },
    callEmail: { type: Function },
    flagValidacionVacacionesPL: { Type: Boolean },
    flagValidacionSobreesfuerzo: { Type: Boolean },
    flagSobreesfuerzoValidadas: { Type: Boolean },
    flagValidacionVacacionesManager: { Type: Boolean },
    flagHistorialVacaciones: { Type: Boolean },
    flagOfertas: { type: Boolean },
    flagPedidos: { type: Boolean },
    flagVacacionesPasadas: { type: Boolean, default: false}, //Este flag se usa principalmente para mostrar el nombre del
    // empleado cuando viene el nombre completo en un string, en caso contrario se desglosará, se llama flag-vacaciones-pasadas
    // porque esa vista es donde ocurre, no obstante pueden aparecer más en la aplicación ya que desde backend no se ha
    // establecido un formato a la hora de enviar estos datos del empleado.
    flagValidacionIaRtVal: { type: Boolean },
    flagEmployeeWithoutIa: { type: Boolean },
    noPaginacion: { type: Boolean, default: false },
    // Validación IAs
    obj: { type: Array },
    infoActividad: { type: Boolean, default: false },
  },
  data() {
    return {
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      labelTextArea: "",
      flagTextArea: false,
      textAreaValidation: "",
      isPersistent: false,
      buttonAccpetOrReject: false,

      dataSearched: "",

      //Estado de vacaciones:
      selectEstadoVacaciones: "",
      page: this.pageProp,
      pageCount: this.pageCountProp,
      itemsPerPage: this.defaultItemsPerPage,
      itemsPerPageList: [5, 10, 15, 20],
      information: [
        { text: "Todos los elementos", disabled: false },
        { text: "Proyectos Activos", disableddataSearched: false },
        { text: "Proyectos en proceso", disabled: false },
        { text: "Proyectos Cancelados", disabled: false },
        { text: "Papelera", disabled: false },
      ],
      rules: {
        validations: validations,
      },
      codeOptions: ["Orden ascendente", "Orden descendente"],
      statusOptions: [
        "Activo",
        "Aprobado",
        "En proceso",
        "Cancelado",
        "Rechazados",
      ],
      dateOptions: [
        "Más recientes",
        "Más antiguos",
        "Año en curso",
        "Años anteriores",
      ],
      rolesEmpleados: [
        { label: this.$t("lRoleAdmin"), idRol: 1 },
        { label: this.$t("lRoleComunicacion"), idRol: 3 },
        { label: this.$t("lRoleDirector"), idRol: 4 },
        { label: this.$t("lRoleJefeProyecto"), idRol: 5 },
        { label: this.$t("lRoleManager"), idRol: 6 },
        { label: this.$t("lRoleRespComercial"), idRol: 7 },
        { label: this.$t("lRoleValidador"), idRol: 9 },
      ],
      historial: true,
      rolesEmployee: [],
      isOnlyRT: false,

      infoHelp: false,
    };
  },
  methods: {
    getLastURLItem(url){
      if(url){
        const urlParts=url.split(/\/|\\/);
        return urlParts[urlParts.length - 1]
      }
      return null;
    },
    getValidators(item) {
      switch (item.solicitudesVacaciones.estadoVacaciones.idEstadoVacaciones) {
        case 13:
        return item.solicitudesVacaciones.rtRechazar;
        case 10:
          return item.solicitudesVacaciones.rtsPorValidar
            .toString()
            .split(",")
            .join(", ");
        case 11:
        case 14:
          return item.solicitudesVacaciones.empleado.nombreCompletoManager;
        default:
          return null;
      }
    },
    horasMinutos(item) {
      return item.horaFichaje
        ? new Date(Date.parse(item.horaFichaje))
            .toLocaleDateString()
            .split("/")
            .join(".") +
            " " +
            new Date(Date.parse(item.horaFichaje))
              .getHours()
              .toLocaleString(undefined, {
                minimumIntegerDigits: 2,
                useGrouping: false,
              }) +
            ":" +
            new Date(Date.parse(item.horaFichaje))
              .getMinutes()
              .toLocaleString(undefined, {
                minimumIntegerDigits: 2,
                useGrouping: false,
              })
        : null;
    },
    getIcon(id) {
      switch (id) {
        case 0:
          return "mdi-percent";
        case 1:
          return "mdi-currency-eur";
        case 2:
          return "mdi-alarm";
        case 3:
          return "mdi-account-clock";
        case 4:
          return "mdi-account-star";
        case 5:
          return "mdi-format-color-fill";
        case 6:
          return "mdi-laptop-account";
        case 7:
          return "mdi-school";
        case 8:
          return "mdi-chart-bar";
        case 9:
          return "mdi-account-details";
        case 10:
          return "mdi-chart-scatter-plot";
        case 11:
          return "mdi-chart-scatter-plot";
        case 12:
          return "mdi-currency-eur";
        case 13:
          return "mdi-currency-eur";
        case 14:
          return "mdi-currency-eur";
        case 15:
          return "mdi-chart-line";
        default:
          return "";
      }
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;

      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    historialFalse() {
      this.historial = false;
    },
    historialTrue() {
      this.historial = true;
    },
    confirmarRechazo(item) {
      this.callReject(item);
    },
    confirmarValidate(item) {
      this.callAccept(item);
    },
    confirmarEnvioEmail(item) {
      this.callEmail(item);
    },
    downloadOffer(id) {
      this.$emit("downloadOfferEvent", id);
    },
    downloadOrder(id) {
      this.$emit("downloadOrderEvent", id);
    },
    /**
     * Mét0do que convierte segundos a minutos y horas. Además incrementa una variable
     * con las horas totales
     * @param d segundos de un día
     * @returns {string} Cadena con horas y minutos
     */
    secondsToHms(d) {
      d = Number(d);
      let h = Math.floor(d / 3600);
      let m = Math.floor((d % 3600) / 60);
      if (h === 0 && m === 0) {
        return "--";
      } else {
        if (h < 10) h = "0" + h;
        if (m < 10) m = "0" + m;
        return h + ":" + m;
      }
    },

    getColor(estado) {
      if (estado === "Baja") return "red";
      else if (estado === "Media") return "yellow";
      else return "green";
    },

    formatterEuro(value) {
      let result = new Intl.NumberFormat("es-ES", {
        style: "currency",
        currency: "EUR",
      });

      return result.format(value);
    },
    isDatePastOneMonth(date){
    let date2 = new Date(date)
    let today = new Date();
    let mesEnMilis = 30*24*60*60*1000;
    let fechaUnMesAntes = new Date(date2.getTime() - mesEnMilis);

    // Comparar si la fecha está en el rango de hace un mes hasta hoy
    return (today - fechaUnMesAntes) > mesEnMilis;
    },
    colorStates(item) {
      switch (item.estadoImputacion.idEstadoImputacion) {
        case 1:
          return "#F5B7B1";
        case 2:
          return "#2874A6";
        case 3:
          return "#7DCEA0";
        case 4:
          return "#F5B7B1";
        case 5:
          return "#AED6F1";
        case 6:
          return "#F5B7B1";
      }
    },
    editItem(item) {
      this.callEdit(item);
    },
    editAddPeriod(item) {
      this.callAdd(item);
    },
    activeItem(item) {
      this.callActiveItem(item);
    },
    deleteItem(item) {
      this.callDelete(item);
    },
    getAuthorities(roles) {
      let salida = [];
      for (let ctRoles of roles) {
        for (const item of this.rolesEmpleados) {
          let rol = item.idRol;
          if (rol === ctRoles.idRol) {
            salida.push(item.label);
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
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            item.estado ? this.$t("lActiveAlarm") : this.$t("lNotActiveAlarm") ,
            false,
            false
          );
        })
        .catch((error) => {
          console.log(error);
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    getArrayNumPages(value) {
      let range = (start, stop, step) =>
        Array.from(
          { length: (stop - start) / step + 1 },
          (_, i) => start + i * step
        );
      return range(1, value, 1);
    },
    deshabilitarPaginacion(pageCount) {
      return pageCount !== 1;
    },
    formatDatePeriodo(date) {
      let fecha = new Date(date);
      let numMonth = fecha.getMonth();
      let year = fecha.getFullYear();
      let month = null;
      let day = fecha.getDate();
      switch (numMonth) {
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
      fecha = day + " de " + month + " " + year;
      return fecha;
    },
    formatDateFechaAlta(date) {
      let fecha = new Date(date);
      let numMonth = fecha.getMonth();
      let year = fecha.getFullYear();
      let month = null;
      let day = fecha.getDate();
      switch (numMonth) {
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
      fecha = day + " de " + month + " " + year;
      return fecha;
    },
    formatDateFechaSolicitud(date) {
      let fecha = new Date(date);
      let numMonth = fecha.getMonth();
      let year = fecha.getFullYear();
      let month = null;
      let day = fecha.getDate();
      switch (numMonth) {
        case 0:
          month = ".01.";
          break;
        case 1:
          month = ".02.";
          break;
        case 2:
          month = ".03.";
          break;
        case 3:
          month = ".04.";
          break;
        case 4:
          month = ".05.";
          break;
        case 5:
          month = ".06.";
          break;
        case 6:
          month = ".07.";
          break;
        case 7:
          month = ".08.";
          break;
        case 8:
          month = ".09.";
          break;
        case 9:
          month = ".10.";
          break;
        case 10:
          month = ".11.";
          break;
        case 11:
          month = ".12.";
          break;
      }
      fecha = day + month + year;
      return fecha;
    },
    calculateDays(item) {
      return (
        item.solicitudVacaciones.diasPasadosConsumidos +
        item.solicitudVacaciones.diasPresenteConsumidos +
        item.solicitudVacaciones.diasSobreEsfuerzoConsumidos
      );
    },
    confirmarRevisar(item) {
      this.callCheck(item);
    },
    confirmarVerSolape(item) {
      this.callShowSolape(item);
    },
    actualizarEstados(item) {
      this.$emit("actualizarEstados", item);
    },
    find() {
      this.searchFunction();
    },
  },
  computed: {
    customNoDataText(){
      if ((this.flagValidacionVacacionesPL || this.flagValidacionVacacionesManager) && !this.flagValidacionSobreesfuerzo){
        return this.$t('lNoHolidaysValidation');
      }
      else{
        return this.$t('tNoDataAvailable');
      }
    },
    searchData: {
      get: function () {
        return this.search;
      },
      setter: function (value) {
        this.dataSearched = value;
      },
    },

    isDark() {
      return this.$vuetify.theme.dark;
    },
    isDatePast: function () {
      let today = new Date();
      let currentDate;
      let editable = false;

      if (today.getMonth() > 8) {
        currentDate = today.getFullYear() + "-" + (today.getMonth() + 1);
      } else {
        currentDate = today.getFullYear() + "-0" + (today.getMonth() + 1);
      }
      // Compruebo que el proyecto está en esta acuerdo o pedido
      /** ACUERDO = 4, PEDIDO = 6 */
      if (this.IdEstadoProyecto === 4 || this.IdEstadoProyecto === 6) {
        editable = true;
      }
      return function (date) {
        return (
          date < currentDate ||
          (this.userLoggedInIdCia !== this.estadoProyectoDesplegable.idCiaRT &&
            !this.roles.includes("ROLE_ADMIN")) ||
          !editable
        );
      };
    },
    isDatePast2Months: function () {
      let today = new Date();
      let currentDate;
      let editable = false;
      if (today.getMonth() > 8) {
        currentDate = today.getFullYear() + "-" + today.getMonth();
      } else {
        currentDate = today.getFullYear() + "-0" + today.getMonth();
      }
      // Compruebo que el proyecto está en esta acuerdo o pedido
      /** ACUERDO = 4, PEDIDO = 6 */
      if (this.IdEstadoProyecto === 4 || this.IdEstadoProyecto === 6) {
        editable = true;
      }
      return function (date) {
        return (
          date < currentDate ||
          (this.userLoggedInIdCia !== this.estadoProyectoDesplegable.idCiaRC &&
            !this.roles.includes("ROLE_ADMIN") &&
            !this.roles.includes("ROLE_JEFE_PROYECTO")) ||
          !editable
        );
      };
    },
  },
  mounted() {
    let user = JSON.parse(this.$store.getters.user);
    user.roles.forEach((rol, index) => {
      this.rolesEmployee[index] = user.roles[index].nombre;
    });

    if (this.rolesEmployee !== undefined) {
      //En el caso de que sea PL y no sea los demás, se deahabilitarán las opciones de añadir pedido y cambiar el estado del proyecto
      this.isOnlyRT =
        this.rolesEmployee.includes("ROLE_JEFE_PROYECTO") &&
        !this.rolesEmployee.includes("ROLE_ADMIN") &&
        !this.rolesEmployee.includes("ROLE_RESP_COMERCIAL") &&
        !this.rolesEmployee.includes("ROLE_DIRECTOR");
    } else {
      this.isOnlyRT = false;
    }
  },
  created() {
    if (this.flagHistoricoRentabilidad) {
      this.historial = false;
    } else {
      this.historial = !this.flagHistorialSolicitudesVacaciones;
    }
  },
  /*watch: {
    elements: {
      handler() {
        this.$nextTick(() => {
          this.page = 1;
        });
      },
      deep: true
    },
    itemsPerPage(val) {
      this.$nextTick(() => {
        this.page = 1;
      });
    }
  },*/
};
</script>
<style scoped>
  .v-data-table .v-data-table__wrapper table thead tr th {
    font-size: 14px !important;
  }
  .v-data-table .v-data-table__wrapper table td {
    padding: 0 15px 0 0;
  }
</style>

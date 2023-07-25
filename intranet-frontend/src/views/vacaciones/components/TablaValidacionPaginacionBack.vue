<template>
	<div id="tablaValidacionPaginacionBack">
		<dialog-avisos
				ref="modalDialog"
				:string="stringAviso"
				:title="titleAviso"
				:flag-button-yes-or-no="buttonYesOrNo"
				:icon="icon"
				:flag-button-cancel-or-reject="buttonAcceptOrReject"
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
			<v-row
					class="d-flex flex-row justify-space-between mb-8"
					v-if="historial && !noPaginacion"
			>
				<v-row class="ml-3 mt-3">
					<v-subheader class="pr-0 hide_element1000px">{{
							this.$t("lRowsPerPage")
						}}</v-subheader>
					<v-select
							v-model="paginationOptions.itemsPerPage"
							:items="itemsPerPageList"
							class="px-3 mx-3 mt-2 py-0"
							style="max-width: 90px"
					></v-select>
				</v-row>
				<v-row class="mr-0 d-flex flex-row justify-end mt-3">
					<v-subheader class="pr-5 d-none d-md-flex"
					>{{ totalElements}} {{ $t("lElementsFounded") }}</v-subheader
					>
					<p
							v-if="deshabilitarPaginacion(pageCount)"
							class="mb-0 mt-3 pr-0 hide_element1000px"
					>
						{{ $t("lGoToPage") }}
					</p>
					<v-select
							v-if="deshabilitarPaginacion(pageCount)"
							v-model="paginationOptions.page"
							:items="getArrayNumPages(pageCount)"
							class="px-3 mr-1 mt-2 py-0"
							style="max-width: 90px"
					></v-select>
				</v-row>
			</v-row>
			<v-data-table
					:headers="headers"
					:items="elements"
					hide-default-footer
					:items-per-page="itemsPerPage"
					:loading="this.loadingData"
					class="elevation-0 table mt-3 mb-3 pb-3"
					:class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
          }"
					:loading-text="$t('lLoading')"
					:no-results="this.elements.length === 0"
					:header-props="{ sortIcon: null }"
					:no-data-text="this.$t('tNoDataAvailable')"
					:item-class="itemClass"
					:server-items-length="totalElements"
			>
				<template #[`item.solicitudesVacaciones.idCiaEmpleado`]="{ item }">
          <span style="font-weight: bold" class="codigoEmpleadoLight">{{
		          item.solicitudesVacaciones.idCiaEmpleado
	          }}</span>
				</template>
				<template #[`item.solicitudesVacaciones.empleado`]="{ item }">
					<tooltip-tabla
							:tooltipText="formatEmpleadoName(item.solicitudesVacaciones.empleado)"
							textMaxLength="25"
					></tooltip-tabla>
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
				<template #[`item.solicitudesVacaciones.estadoVacaciones`]="{ item }">
					<tooltip-generico
							:descriptionText="
              item.solicitudesVacaciones.estadoVacaciones.descripcion
            "
							:tooltipText="getValidators(item)"
					/>
				</template>
				<template #[`item.validar`]="{ item }">
					<v-tooltip bottom>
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
								v-model="paginationOptions.itemsPerPage"
								:items="itemsPerPageList"
								class="px-3 mx-3 mt-2 py-0 hide_element1000px"
								style="max-width: 90px"
						></v-select>
					</v-row>
				</v-col>
				<v-col cols="auto" class="custom-pagination">
					<v-pagination
							v-if="deshabilitarPaginacion(pageCount)"
							v-model="paginationOptions.page"
							:length="pageCount"
							:total-visible="5"
							class="mt-n2"
					></v-pagination>
				</v-col>
				<v-col
						cols="auto"
						v-if="deshabilitarPaginacion(pageCount)"
						class="mr-0"
				>
					<v-row justify="end">
						<p class="mb-0 mt-3 pr-0 hide_element1000px">
							{{ this.$t("lGoToPage") }}
						</p>
						<v-select
								v-model="paginationOptions.page"
								:items="getArrayNumPages(pageCount)"
								class="px-3 mr-1 mt-2 py-0 hide_element1000px"
								style="max-width: 90px"
						></v-select>
					</v-row>
				</v-col>
			</v-row>
		</v-card>
		
	</div>

</template>

<script>

import DialogAvisos from "../../../components/Avisos/Dialog.vue";
import TooltipTabla from "../../../components/ui/TooltipTabla.vue";
import tooltipGenerico from "../../../components/ui/TooltipGenerico.vue";

export default {
	name: "TablaValidacionPaginacionBack",
	components: {
		TooltipTabla,
		DialogAvisos,
		tooltipGenerico
	},
	props:{
		headers: { type: Array, required: true },
		elements: { type: Array, required: true },
		loadingData: { type: Boolean },
		itemClass: { type: Function },
		callAccept: { type: Function },
		callReject: { type: Function },
		updateElements: {type: Function},
		totalElements: {type: Number, default: 0},
		pageCount: {type: Number, default: 0},
		paginationOptions: {type: Object, default: function (){
			return {
				itemsPerPage: 10,
				page: 1,
				sortBy: null
			}
			}},
		noPaginacion: { type: Boolean, default: false },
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
			buttonAcceptOrReject: false,
			
			page: 1,
			itemsPerPage: 10,
			itemsPerPageList: [5, 10, 15, 20],
			
			historial: true,
		}
	},
	methods: {
		
		formatEmpleadoName(empleado){
			if (empleado.segundoApellido==null){
				return empleado.nombre + " " + empleado.primerApellido
			}else{
				return empleado.nombre + " " + empleado.primerApellido + " " +empleado.segundoApellido
			}
		},
		
		confirmarValidate(item) {
			this.callAccept(item);
		},
		confirmarRechazo(item) {
			this.callReject(item);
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
		deshabilitarPaginacion(pageCount) {
			return pageCount !== 1;
		},
		getArrayNumPages(value) {
			let range = (start, stop, step) =>
					Array.from(
							{ length: (stop - start) / step + 1 },
							(_, i) => start + i * step
					);
			return range(1, value, 1);
		},
	},
	watch: {
		paginationOptions: {
			handler () {
				this.updateElements(this.paginationOptions)
			},
			deep: true
		},
	},
	computed: {
		isDark() {
			return this.$vuetify.theme.dark;
		},
	}
	
	
}

</script>
<style scoped>

</style>

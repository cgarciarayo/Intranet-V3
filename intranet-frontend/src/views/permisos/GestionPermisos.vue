<template>
  <div class="vista-mantenimiento">
    <!--Spinner-->
    <load-spinner 
      :dialogLoadSpinner="dialogLoadSpinner" 
      :message="message"></load-spinner>
    <!--Dialogo de avisos-->
    <dialog-avisos ref="modalDialog" 
      :string="stringAviso" 
      :title="titleAviso" 
      :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon"></dialog-avisos>

    <!--Cabecera-->
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="mt-5 mb-5 ml-0">
        <div>
          <h2>{{ this.pageTitle }}</h2>
        </div>
      </v-row>
      <v-row class="pt-0">
        <v-col cols="12">
          <v-text-field 
            clearable outlined 
            v-model="permissionSearched" 
            class="text-field-class ml-3"
            append-icon="mdi-form-select" 
            :label="$t('lFilterPermisos')"/>
        </v-col>
      </v-row>
      <v-row class="pt-0">
        <!--Filtro de permisos activos-->
        <v-col cols="12" sm="3">
          <v-checkbox 
            class="mt-n1 mb-8 ml-2 mr-8" 
            v-model="filterActive" 
            hide-details 
            :label="$t('lSeeActive')"
            @change="getPermissions"></v-checkbox>
        </v-col>
      </v-row>
      <v-row class="justificacion-botonera pr-3">
        <v-btn @click="addItem" color="primary" class="ml-3 mb-4">{{
          $t("bAdd")
        }}</v-btn>
      </v-row>
    </v-card>
    <!--TABLA DE PERMISOS-->
    <v-card elevation="0" class="rounded-xl mt-5 mr-3 ml-3 px-3" tile color="background3">
      <!--Cabecera de la tabla-->
      <v-row class="d-flex flex-row justify-space-between mb-8">
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0 hide_element1000px">{{
            this.$t("lRowsPerPage")
          }}</v-subheader>
          <v-select v-model="pageOptions.itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 "
            style="max-width: 90px"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-md-flex">{{ permissions.length }} {{ $t("lElementsFounded") }}</v-subheader>
          <p class="mb-0 mt-3 pr-0 hide_element1000px">{{ $t("lGoToPage") }}</p>
          <v-select v-model="pageOptions.page" :items="getArrayNumPages(pageOptions.pageCount)"
            class="px-3 mr-1 mt-2 py-0" style="max-width: 90px"></v-select>
        </v-row>
      </v-row>

      <!--Tabla-->
      <v-data-table 
        :items="filteredElements" 
        @page-count="pageOptions.pageCount = $event"
        :header-props="{ sortIcon: null }" 
        :items-per-page="pageOptions.itemsPerPage" 
        :headers="headers" 
        hide-default-footer 
        fixed-header 
        class="elevation-0 table mt-3 mb-3"
        :loading-text="$t('lLoading')" 
        :options.sync="pageOptions" 
        :no-data-text="this.$t('tNoDataAvailable')"
        :class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
        }">
       <template v-slot:[`item.actions`]="{ item }">
          <v-menu v-if="item.fechaBaja === null" offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="editItem(item)">
                <v-list-item-content>
                  <v-list-item-title>{{ $t("ttEdit") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item @click="bajaPermission(item)">
                <v-list-item-content>
                  <v-list-item-title >{{
                    $t("ttDeactivate")
                  }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
          <v-menu v-if="item.fechaBaja != null" offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="activatePermission(item)">
                <v-list-item-content>
                  <v-list-item-title>{{ $t("ttActivate") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>
      </v-data-table>
    </v-card>

    <!--Paginación abajo-->
    <v-card color="transparent" elevation="0" class="px-5">
      <v-row class="mt-3 d-flex flex-row justify-space-between">
        <v-col cols="auto">
          <v-row class="ml-2">
            <p class="mb-0 mt-3 pr-0">{{ this.$t("lRowsPerPage") }}</p>
            <v-select 
              v-model="pageOptions.itemsPerPage" 
              :items="itemsPerPageList" 
              class="px-3 mx-3 mt-2 py-0"
              style="max-width: 90px"></v-select>
          </v-row>
        </v-col>
        <v-col cols="auto" class="custom-pagination">
          <v-pagination 
            v-model="pageOptions.page" 
            :length="pageOptions.pageCount" 
            :total-visible="5"
            class="mt-n2"></v-pagination>
        </v-col>
        <v-col cols="auto" md="auto" class="mr-0">
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
            <v-select v-model="pageOptions.page" :items="getArrayNumPages(pageOptions.pageCount)"
              class="px-3 mr-1 mt-2 py-0" style="max-width: 90px"></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>

    <!--Formulario de alta de permisos-->
    <v-dialog 
      :max-width="width"
      @click:outside="closeDialog"
      v-model="dialog" persistent
      :key="componentKey">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-8">
          <!--Título-->
          <v-row class="pb-4">
            <h3 class="ml-3">{{ editedIndex > -1 ? (this.$t("tEditPermission")) : (this.$t("tNewPermission")) }}</h3>
          </v-row>
          <v-row>
            <!--Nombre del permiso-->
            <v-col cols="12" sm="6">
              <v-text-field 
                v-model="editedItem.nombre" 
                class="text-field-class"
                outlined append-icon="mdi-text"
                :rules="[rules.val.required, rules.val.notEmptyText]">
                <template v-slot:label>
                  <div>
                    {{ $t('lPermissionName') }}
                    <span class="red-text">*</span>
                  </div>
                </template>
              </v-text-field>
            </v-col>
            <!--Descripcion-->
            <v-col cols="12" sm="6">
              <v-textarea 
                v-model="editedItem.descripcion" 
                outlined class="text-field-class" 
                :label="$t('lDescription')"
                rows="1"></v-textarea>
            </v-col>
          </v-row>
          <v-row>
             <!--Actividad-->
            <v-col cols="12" sm="6">
              <v-autocomplete 
                outlined class="v-selector-class" 
                append-icon="mdi-text" 
                :label="$t('lActivityToAplicate')"
                :items="activities.map((e) => e.nombre)" 
                :rules="[rules.val.required]" 
                v-model="editedItem.idActividad">
                <template v-slot:label>
                  <div>
                    {{ $t('lActivityToAplicate') }}
                    <span class="red-text">*</span>
                  </div>
                </template>
              </v-autocomplete>
            </v-col>
            <!--Check permiso por horas-->
            <v-col cols="12" sm="3">
              <v-checkbox
                v-model="editedItem.casoPorHoras"
                class="my-0" 
                :label="$t('lPermissionHours')">
              </v-checkbox>
            </v-col>
            <!--Numero de dias-->
            <v-col cols="12" sm="3">
              <v-text-field 
                v-model.trim="editedItem.dias" 
                :disabled="disableDays || false" 
                outlined
                class="text-field-class" 
                type="number" 
                append-icon="mdi-numeric" 
                min="0"
                :label="daysOrHoursLabel" :rules="disableDays 
                ? [] 
                //: [rules.val.required, rules.val.numeric, rules.val.maxLength2] 
                //Comentada para eliminar el límite de días, ya que estos límites pueden cambiar por temas legales
                : [rules.val.required, rules.val.numeric]
                  ">
                <template v-slot:label>
                  <div>
                    {{ daysOrHoursLabel }}
                    <span class="red-text">*</span>
                  </div>
                </template>
              </v-text-field>
            </v-col>
          </v-row>

          <v-row class="justificacion-botonera mr-1">
            <v-btn class="mr-5 ml-3" color="primary" @click="save" :disabled="!isFormValid">
              {{ $t("bSave") }}
            </v-btn>
            <v-btn :class="{
              btn_selector_light: !isDark,
              btn_selector_dark: isDark}"
              @click="closeDialog">{{ $t("bCancel") }}
            </v-btn>
          </v-row>
        </v-card>
      </v-form>
    </v-dialog>
  </div>
</template>

<script>
import { permisosService } from "@/services/permisos/permisos.service";
import LoadSpinner from "../../components/LoadSpinner.vue";
import validations from "@/mixins/validations";
import DialogAvisos from "@/components/Avisos/Dialog";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service";

export default {
  components: { LoadSpinner, DialogAvisos },
  name: "gestionPermisos",
  data() {
    return {
      componentKey: 0, //Variable utilizada para refrescar el formulario de dar de alta un nuevo permiso.
      dialog: false,
      dialogLoadSpinner: false,
      message: null,
      width: "70%",
      disableSpecialCondition: true,
      disableDays: false, // Inicializa el estado de disableDays
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      //Filtros
      filterActive: true,
      //Opciones de la data table
      itemsPerPageList: [5, 10, 15, 20],
      pageOptions: {
        page: 1,
        itemsPerPage: 10,
        totalPages: 0,
        pageCount: 0
      },
      activities: [],
      //Edit
      editedIndex: -1,
      editedItem: {},
      defaultPermission: {
        nombre: "",
        dias: 0,
        descripcion: "",
        casoPorHoras: false
      },
      headers: [
        {
          text: this.$t("lName"),
          value: "nombre",
          class: "headerTableColor",
          align: "left"
        },
        {
          text: "Nº Dias/Horas",
          value: "dias",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
          filterable: false,
          align: "left",
        },
        {
          text: this.$t("lDescription"),
          value: "descripcion",
          class: "headerTableColor",
          filterable: false,
          align: "left",
        },
        {
          text: this.$t("lActivity"),
          value: "actividad.nombre",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
          filterable: false,
          align: "left",
        },
        { value: "actions", align: "right", class: "headerTableColor" },
      ],
      permissions: [],
      permissionSearched: "",
      rules: {
        val: validations,
        //maxLength2: (value) => String(value).length <= 2 || this.$t("lMaxLengthDefault"),
        //Línea comentada para eliminar el límite de días. Antes tenía 99 días/horas como máximo.
      },
    };
  },
  methods: {
    /**********************************************************************************************************
     * Modificacion: el método "forceRerender" se utiliza para refrescar el formulario de dar de alta un      *
     * nuevo permiso, ya que al intentar editar un permiso y cancelar o dar error el guardado, al volver a entrar en       *
     * este formulario, los campos obligatorios se mostraban de partida en rojo. Al refrescar el formulario,  *
     * se ha solucionado este problema.                                                                       *
     **********************************************************************************************************/
    forceRerender() {
      this.componentKey += 1;
    },
    activatePermission(item) {
      this.gestionAvisos(
        "question",
        this.$t("tActivateItem"),
        this.$t("lActivateItem"),
        true,
        true
      );
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          this.message = this.$t("lActivatingPermission");
          this.activeSpinner();
          let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
          permisosService
            .activatePermission(item.idTipoPermiso,userLogged)
            .then(() => {
              this.getPermissions();
              this.gestionAvisos(
                "success",
                this.$t("tOkAlert"),
                this.$t("lActivateAlert"),
                false,
                false
              );
            })
            .catch((error) => {
              this.gestionAvisos(
                "error",
                this.$t("tErrorAlert"),
                this.$t("e" + error.response.data.errorKey),
                false,
                false
              );
            })
            .finally(() => this.desactiveSpinner());
        } else if (result.isDismissed) {
          this.editedIndex = -1;
        }
      });
    },
    activeSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactiveSpinner() {
      this.dialogLoadSpinner = false;
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      if (!this.buttonYesOrNo) this.$refs.modalDialog.popUp();
    },
    addItem() {
      this.forceRerender();
      this.disableSpecialCondition = true;
      this.editedItem = { ...this.defaultPermission };
      this.dialog = true;
    },
    save() {
      if (this.validar()) {
        if (this.editedIndex > -1) {
          //si ya existe
          this.updatePermission(this.editedItem);
        } else {
          this.savePermission(this.editedItem);
        }
        this.closeDialog();
        this.resetValidation();
      }
    },
    editItem(item) {
      //busco el index del item para editar
      this.editedIndex = this.permissions.indexOf(item);
      this.editedItem = { ...item };
      this.editedItem.idActividad = this.activities.filter(
        (e) => e.idTipoActividad === item.idActividad
      )[0].nombre;
      this.dialog = true;
    },
    closeDialog() {
      this.editedIndex = -1;
      this.dialog = false;
      this.resetValidation();
    },
    getActivities() {
      tipoActividadService.retrieveActivitiesPermission()
      .then((response) => {
        this.activities = response.data;
      });
    },
    getPermissions() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
      this.permissions = [];
      permisosService
        .getAllPermissions(userLogged)
        .then((response) => {
          if (this.filterActive) {
            this.permissions = response.data.filter(
              (item) => item.fechaBaja === null
            );
          } else {
            this.permissions = response.data;
          }
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() => this.desactiveSpinner());
    },
    validar() {
      return this.$refs.form.validate();
    },
    resetValidation() {
      this.$refs.form.resetValidation();
    },
    getArrayNumPages(value) {
      let range = (start, stop, step) =>
        Array.from(
          { length: (stop - start) / step + 1 },
          (_, i) => start + i * step
        );
      return range(1, value, 1);
    },
    /**
     * Modificación, el siguiente método tiene como objetivo:
     * - Desactiva el checkbox de "Condición especial" cuando "Permiso por horas" está activo.
     * - Asegura que el campo de "Número de días" está habilitado si "Permiso por horas" está activo.
     * - *Método comentado/elimninado porque ya no hay condición especial y afectaba con un funcionamiento erróneo 
     *   en el campo Nº Días / Nº Horas*
     */
    //permissionsByHour() {
      //this.disableDays = !this.editedItem.casoPorHoras;
    //},
    savePermission(editedItem) {
      this.message = this.$t("lSaving");
      this.activeSpinner();
      this.editedItem = editedItem;

      this.editedItem.idActividad = this.activities.filter(
        (e) => e.nombre === editedItem.idActividad
      )[0].idTipoActividad;
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      permisosService
        .addPermission(this.editedItem,userLogged)
        .then(() => {
          this.getPermissions();
          this.editedItem = Object.assign({}, this.defaultPermission);
          this.editedIndex = -1;
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lRegisterAlert"),
            false,
            false
          );
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data["errorKey"]),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
          this.resetValidation();
        });
    },
    updatePermission(editedItem) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.editedItem.idActividad = this.activities.filter(
        (e) => e.nombre === editedItem.idActividad
      )[0].idTipoActividad;
      this.message = this.$t("lSaving");
      this.activeSpinner();
      this.editedItem = editedItem;
      permisosService
        .updatePermission(this.editedItem,userLogged)
        .then(() => {
          this.getPermissions();
          this.editedItem = Object.assign({}, this.defaultPermission);
          this.editedIndex = -1;
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lEditAlert"),
            false,
            false
          );
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data["errorKey"]),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
          this.resetValidation();
        });
    },
    filterPermissionsByActive() {
      this.permissions = this.permissions.filter(
        (item) => item.fechaBaja === null
      );
    },
    deletePermission(item) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      permisosService
        .deletePermission(item.idTipoPermiso,userLogged)
        .then(() => {
          this.getPermissions();
          if (item.enUso) {
            this.gestionAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lDeactivateAlert"),
              false,
              false
            );
          } else {
            this.gestionAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lDeleteAlert"),
              false,
              false
            );
          }
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    bajaPermission(item) {
      this.gestionAvisos(
        "question",
        this.$t("tDeactivatePermission"),
        this.$t("lDeletePermission"),
        true,
        true
      );
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado 
        permisosService
          .bajaPermission(item.idTipoPermiso,userLogged)
          .then(() => {
            this.getPermissions();
            if (item.enUso) {
              this.gestionAvisos(
                "success",
                this.$t("tOkAlert"),
                this.$t("lDeactivateAlert"),
                false,
                false
              );
            } else {
              this.gestionAvisos(
                "success",
                this.$t("tOkAlert"),
                this.$t("lDeleteAlert"),
                false,
                false
              );
            }
          })
          .catch((error) => {
            this.gestionAvisos(
              "error",
              this.$t("tErrorAlert"),
              this.$t("e" + error.response.headers["errorKey"]),
              false,
              false
            );
          });
        }
      })
    },
  },

  computed: {
    filteredElements() {
      if (!this.permissionSearched) {
        return this.permissions;
      }
      const searchTerm = this.permissionSearched.normalize('NFD').replace(/[\u0300-\u036f]/g, "").toLowerCase();
      const filteredResults = this.permissions.filter((element) => {
        const normalizedElementName = element.nombre
          ? element.nombre.normalize('NFD').replace(/[\u0300-\u036f]/g, "").toLowerCase().trim()
          : '';
        return normalizedElementName.includes(searchTerm);
      });

      return filteredResults;
    },
    isFormValid() {
      return this.editedItem.nombre &&
             this.editedItem.idActividad &&
             this.editedItem.dias > 0;
    },
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    daysOrHoursLabel() {
      return this.editedItem.casoPorHoras ? this.$t('lHoursNumber') : this.$t('lDaysNumber');
    }
  },
  mounted() {
    this.getActivities();
    this.getPermissions();
  },
};
</script>

<template>
          <div class="container-fluid">
            <v-row>
              <div class="page-content-inner">
                <v-row>
                  <v-col class="col-xs-12 col-sm-6">
                    <v-img :src="require('@/assets/mantenimiento.png')"></v-img>
                  </v-col>
                  <v-col class="col-xs-8 col-sm-6">
                    <v-row class="row">
                      <div class="text-left">
                        <v-img :src="require('@/assets/mantenimientoIcono.png')"></v-img>
                      </div>
                      <div class="text-center">
                        <br><br><br>
                        <h1 align="center-block" class="modal-title"><strong>Intranet V3</strong></h1>
                        <br><br>
                        <h4 align="center">Esta pagina esta aun en desarrollo.</h4>
                        <br>
                        <h4 align="center">Vuelva a intentarlo más tarde.</h4>
                        <br>
                        <h4 align="center">Disculpe las molestias.</h4>
                      </div>
                    </v-row>
                  </v-col>
                </v-row>
              </div>
            </v-row>
          </div>
</template>

<script>
export default {
  name: "PaginaEnDesarrollo"
}
</script>

<style scoped>

</style>
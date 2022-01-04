
<template>
  <div>
    <div class="mt-5 ml-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
  </div>
</template>
<script>
export default{
  computed: {
    pageTitle () {
      return this.$route.meta.title;
    }
  }
}
</script>
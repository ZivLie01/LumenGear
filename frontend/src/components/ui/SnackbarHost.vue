<template>
  <div class="md-snackbar" role="status" aria-live="polite" :hidden="!snackbar.visible">
    {{ snackbar.message }}
  </div>
</template>

<script setup>
import { snackbar } from '../../ui/snackbar'
</script>

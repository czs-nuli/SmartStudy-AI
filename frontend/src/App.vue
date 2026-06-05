<script setup>
const savedTheme = localStorage.getItem('smartstudy-theme') || 'light'
document.documentElement.dataset.theme = savedTheme
</script>

<template>
  <router-view />
</template>

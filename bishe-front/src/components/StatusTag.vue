<template>
  <el-tag :type="current.type || 'info'" effect="light" round>
    {{ current.label || fallback }}
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  map: {
    type: Object,
    required: true
  },
  value: {
    type: [String, Number],
    default: ''
  },
  fallback: {
    type: String,
    default: '未知'
  }
})

const current = computed(() => props.map[String(props.value)] || {})
</script>

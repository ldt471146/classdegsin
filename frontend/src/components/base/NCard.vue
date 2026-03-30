<template>
  <div :class="cardClasses">
    <slot />
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  padding: {
    type: String,
    default: 'normal',
    validator: (value) => ['none', 'small', 'normal', 'large'].includes(value)
  }
})

const cardClasses = computed(() => {
  const base = 'bg-[#faf6f1] rounded-[2rem] border border-stone-200'
  const paddings = {
    none: '',
    small: 'p-4',
    normal: 'p-6 md:p-8',
    large: 'p-8 md:p-12'
  }

  return `${base} ${paddings[props.padding]}`
})
</script>

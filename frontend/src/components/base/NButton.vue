<template>
  <button
    :class="buttonClasses"
    :disabled="disabled"
    @click="$emit('click', $event)"
  >
    <slot />
  </button>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  variant: {
    type: String,
    default: 'primary',
    validator: (value) => ['primary', 'secondary'].includes(value)
  },
  disabled: {
    type: Boolean,
    default: false
  }
})

defineEmits(['click'])

const buttonClasses = computed(() => {
  const base = 'px-6 py-3 rounded-full font-medium transition-colors duration-300'
  const variants = {
    primary: 'bg-[#5c4033] text-white hover:bg-opacity-90 active:scale-95',
    secondary: 'bg-[#8b9d77] text-white hover:bg-opacity-90 active:scale-95'
  }
  const disabledClass = props.disabled ? 'opacity-50 cursor-not-allowed' : ''

  return `${base} ${variants[props.variant]} ${disabledClass}`
})
</script>

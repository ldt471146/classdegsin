import { reactive } from 'vue'

const DEFAULT_DURATION = 2600

const state = reactive({ items: [] })
let seed = 0

const removeToast = (id) => {
  const index = state.items.findIndex(item => item.id === id)
  if (index !== -1) {
    state.items.splice(index, 1)
  }
}

const showToast = ({ type = 'info', title = '', message = '', duration = DEFAULT_DURATION }) => {
  const id = ++seed
  state.items.push({ id, type, title, message })
  if (duration > 0) {
    window.setTimeout(() => removeToast(id), duration)
  }
  return id
}

export const useToast = () => ({
  state,
  removeToast,
  showToast,
  success(message, title = '操作成功') {
    return showToast({ type: 'success', title, message })
  },
  error(message, title = '操作失败') {
    return showToast({ type: 'error', title, message, duration: 3200 })
  },
  warning(message, title = '请注意') {
    return showToast({ type: 'warning', title, message, duration: 3000 })
  },
  info(message, title = '提示') {
    return showToast({ type: 'info', title, message })
  }
})

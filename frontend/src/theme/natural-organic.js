// Natural Organic 设计系统配置
export const theme = {
  colors: {
    primary: '#5c4033',      // 深棕色 - 主色
    secondary: '#8b9d77',    // 鼠尾草绿 - 辅助色
    accent1: '#d4a373',      // 沙色 - 强调色1
    accent2: '#75a191',      // 海泡石绿 - 强调色2
    bg: '#faf6f1',           // 奶油色 - 背景
    surface: '#ffffff',      // 白色 - 表面
    border: '#e7e5e4',       // stone-200 - 边框
    text: {
      primary: '#5c4033',
      secondary: '#78716c',  // stone-500
      disabled: '#d6d3d1'    // stone-300
    }
  },
  radius: {
    sm: '1rem',
    md: '2rem',
    full: '9999px'
  },
  shadows: {
    sm: '0 1px 2px 0 rgb(0 0 0 / 0.05)',
    none: 'none'
  },
  spacing: {
    section: 'py-16 md:py-24',
    container: 'px-6 md:px-12',
    card: 'p-6 md:p-8'
  }
}

// Tailwind 类名映射
export const classes = {
  button: {
    base: 'px-6 py-3 rounded-full font-medium transition-colors duration-300',
    primary: 'bg-[#5c4033] text-white hover:bg-opacity-90 active:scale-95',
    secondary: 'bg-[#8b9d77] text-white hover:bg-opacity-90 active:scale-95'
  },
  card: {
    base: 'bg-[#faf6f1] rounded-[2rem] border border-stone-200 p-6 md:p-8'
  },
  input: {
    base: 'px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300'
  }
}

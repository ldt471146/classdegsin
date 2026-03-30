/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        primary: '#5c4033',
        secondary: '#faf6f1',
        'accent-1': '#8b9d77',
        'accent-2': '#d4a373',
        'accent-3': '#e9e0d4',
        'accent-4': '#75a191'
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif'],
        serif: ['Georgia', 'serif'],
        mono: ['JetBrains Mono', 'monospace']
      },
      borderRadius: {
        '2rem': '2rem'
      }
    }
  },
  plugins: []
}

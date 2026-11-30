/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      fontFamily: { sans: ['"IBM Plex Sans"', 'system-ui', '-apple-system', 'Segoe UI', 'Roboto', 'sans-serif'] },
      colors: {
        paper: '#f5f6f3',
        ink: { DEFAULT: '#17232b', soft: '#4b5b66' },
        line: '#dde2de',
        brand: { 50: '#e8f3f4', 100: '#cfe6e9', 600: '#0f7080', 700: '#0b5d6b', 800: '#094a56' },
        alert: { 50: '#fbece8', 600: '#b4381f' },
        caution: { 50: '#fbf1dc', 700: '#8a5a00' },
        good: { 50: '#e5f2ea', 700: '#1f6f43' },
      },
    },
  },
  plugins: [],
};

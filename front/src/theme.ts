import { createTheme } from '@mui/material/styles'

interface SeatPalette {
  free: string
  taken: string
  selected: string
  vip: string
}

declare module '@mui/material/styles' {
  interface Palette {
    seat: SeatPalette
  }
  interface PaletteOptions {
    seat: SeatPalette
  }
}

export const theme = createTheme({
  palette: {
    mode: 'dark',
    primary: { main: '#f2a541' },
    secondary: { main: '#5ec4b6' },
    background: { default: '#12141c', paper: '#1c1f2b' },
    seat: { free: '#4d7ea8', taken: '#3a3d4a', selected: '#f2a541', vip: '#9b6dc6' },
  },
  shape: { borderRadius: 10 },
})

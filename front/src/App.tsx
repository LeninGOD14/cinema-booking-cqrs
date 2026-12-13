import Container from '@mui/material/Container'
import Typography from '@mui/material/Typography'
import { Route, Routes } from 'react-router'

function HomePage() {
  return (
    <Container sx={{ paddingY: 4 }}>
      <Typography variant="h3" component="h1">
        CineCentral
      </Typography>
      <Typography color="text.secondary">Venta de entradas de cine</Typography>
    </Container>
  )
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
    </Routes>
  )
}

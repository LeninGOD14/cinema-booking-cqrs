import CircularProgress from '@mui/material/CircularProgress'
import Stack from '@mui/material/Stack'

export default function LoadingIndicator() {
  return (
    <Stack sx={{ alignItems: 'center', paddingY: 6 }}>
      <CircularProgress aria-label="Cargando" />
    </Stack>
  )
}

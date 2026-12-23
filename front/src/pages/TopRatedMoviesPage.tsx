import RefreshIcon from '@mui/icons-material/Refresh'
import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import Card from '@mui/material/Card'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { fetchTopRatedMovies } from '../api/cinemaApi.ts'
import { useRemoteView } from '../api/useRemoteView.ts'
import LoadingIndicator from '../components/LoadingIndicator.tsx'
import RatingSummary from '../components/RatingSummary.tsx'

export default function TopRatedMoviesPage() {
  const { view: topRatedMovies, errorMessage, refresh } = useRemoteView(fetchTopRatedMovies)

  return (
    <Stack spacing={2}>
      <Stack direction="row" sx={{ alignItems: 'center', justifyContent: 'space-between' }}>
        <Typography variant="h4" component="h1">
          Mejor calificadas
        </Typography>
        <Button startIcon={<RefreshIcon />} onClick={refresh}>
          Actualizar
        </Button>
      </Stack>
      {errorMessage && <Alert severity="error">{errorMessage}</Alert>}
      {!topRatedMovies && !errorMessage && <LoadingIndicator />}
      {topRatedMovies?.length === 0 && <Alert severity="info">Todavía no hay películas calificadas.</Alert>}
      {topRatedMovies?.map((movie, index) => (
        <Card key={movie.movieId} sx={{ display: 'flex', alignItems: 'center', gap: 3, padding: 2 }}>
          <Typography variant="h4" component="span" color="primary" sx={{ minWidth: 40, textAlign: 'center' }}>
            {index + 1}
          </Typography>
          <div>
            <Typography variant="h6" component="h2">
              {movie.title}
            </Typography>
            <RatingSummary averageStars={movie.averageStars} ratingCount={movie.ratingCount} />
          </div>
        </Card>
      ))}
    </Stack>
  )
}

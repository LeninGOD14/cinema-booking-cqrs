import LocalMoviesIcon from '@mui/icons-material/LocalMovies'
import Box from '@mui/material/Box'
import Typography from '@mui/material/Typography'

const hueStepBetweenMovies = 67

export default function MoviePoster({ movieId, title }: { movieId: number; title: string }) {
  const hue = (movieId * hueStepBetweenMovies) % 360

  return (
    <Box
      aria-hidden
      sx={{
        width: { xs: 96, sm: 140 },
        aspectRatio: '2 / 3',
        flexShrink: 0,
        alignSelf: 'flex-start',
        borderRadius: 1,
        padding: 1.5,
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        background: `linear-gradient(160deg, hsl(${hue} 55% 38%), hsl(${hue + 50} 60% 14%))`,
      }}
    >
      <LocalMoviesIcon />
      <Typography sx={{ fontWeight: 700, lineHeight: 1.15, fontSize: { xs: 12, sm: 16 } }}>{title}</Typography>
    </Box>
  )
}

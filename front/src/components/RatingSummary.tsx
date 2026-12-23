import Rating from '@mui/material/Rating'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { formatRatingCount, formatStars } from '../formatting/formatters.ts'

export default function RatingSummary({ averageStars, ratingCount }: { averageStars: number; ratingCount: number }) {
  if (ratingCount === 0) {
    return (
      <Typography variant="body2" color="textSecondary">
        Sin calificaciones
      </Typography>
    )
  }
  return (
    <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
      <Rating value={averageStars} precision={0.1} size="small" readOnly />
      <Typography variant="body2" sx={{ fontWeight: 700 }}>
        {formatStars(averageStars)}
      </Typography>
      <Typography variant="body2" color="textSecondary">
        ({formatRatingCount(ratingCount)})
      </Typography>
    </Stack>
  )
}

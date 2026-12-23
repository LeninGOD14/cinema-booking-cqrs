import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import Chip from '@mui/material/Chip'
import Stack from '@mui/material/Stack'
import TextField from '@mui/material/TextField'
import Typography from '@mui/material/Typography'
import { useState, type FormEvent } from 'react'
import { fetchMovieRatingConsistency } from '../../api/synchronizationApi.ts'
import type { MovieRatingConsistencyView } from '../../api/synchronizationViews.ts'
import type { CustomerRatingView } from '../../api/views.ts'
import { formatStars, formatTimeWithSeconds } from '../../formatting/formatters.ts'
import LaboratoryCard from './LaboratoryCard.tsx'

interface CustomerRatingsProperties {
  storeName: string
  averageStars: number
  ratings: CustomerRatingView[]
  differingCustomerIds: number[]
}

function CustomerRatings({ storeName, averageStars, ratings, differingCustomerIds }: CustomerRatingsProperties) {
  return (
    <div>
      <Typography variant="subtitle2">
        {storeName}: promedio {formatStars(averageStars)} ({ratings.length})
      </Typography>
      <Stack direction="row" useFlexGap spacing={0.5} sx={{ flexWrap: 'wrap' }}>
        {ratings.map((rating) => (
          <Chip
            key={rating.customerId}
            label={`Cliente ${rating.customerId}: ${rating.stars}★`}
            size="small"
            color={differingCustomerIds.includes(rating.customerId) ? 'error' : 'default'}
          />
        ))}
      </Stack>
    </div>
  )
}

export default function MovieRatingConsistencyCard() {
  const [movieId, setMovieId] = useState('')
  const [consistency, setConsistency] = useState<MovieRatingConsistencyView | null>(null)
  const [comparedAt, setComparedAt] = useState('')
  const [errorMessage, setErrorMessage] = useState<string | null>(null)

  async function compare(event: FormEvent) {
    event.preventDefault()
    setErrorMessage(null)
    try {
      setConsistency(await fetchMovieRatingConsistency(Number(movieId)))
      setComparedAt(formatTimeWithSeconds(new Date().toISOString()))
    } catch (error) {
      setConsistency(null)
      setErrorMessage((error as Error).message)
    }
  }

  return (
    <LaboratoryCard
      title="Calificaciones: Postgres vs. Redis"
      description="Compara las calificaciones de una película en las dos bases. Rompe CQRS a propósito, solo para diagnóstico."
    >
      <Stack component="form" direction="row" spacing={2} onSubmit={compare}>
        <TextField
          label="Película"
          type="number"
          size="small"
          required
          value={movieId}
          onChange={(event) => setMovieId(event.target.value)}
          sx={{ width: 120 }}
        />
        <Button type="submit" variant="contained">
          Comparar
        </Button>
      </Stack>
      {consistency && (
        <>
          <Alert severity={consistency.consistent ? 'success' : 'warning'}>
            {comparedAt} · Película {consistency.movieId}:{' '}
            {consistency.consistent ? 'las dos bases coinciden' : 'hay diferencias, marcadas en rojo'}
          </Alert>
          <CustomerRatings
            storeName="Postgres"
            averageStars={consistency.postgresAverageStars}
            ratings={consistency.postgresRatings}
            differingCustomerIds={consistency.differingCustomerIds}
          />
          <CustomerRatings
            storeName="Redis"
            averageStars={consistency.redisAverageStars}
            ratings={consistency.redisRatings}
            differingCustomerIds={consistency.differingCustomerIds}
          />
        </>
      )}
      {errorMessage && <Alert severity="error">{errorMessage}</Alert>}
    </LaboratoryCard>
  )
}

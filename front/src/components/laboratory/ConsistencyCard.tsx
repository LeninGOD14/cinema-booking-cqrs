import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import Chip from '@mui/material/Chip'
import Stack from '@mui/material/Stack'
import TextField from '@mui/material/TextField'
import Typography from '@mui/material/Typography'
import { useState, type FormEvent } from 'react'
import { fetchScreeningConsistency } from '../../api/synchronizationApi.ts'
import type { ScreeningConsistencyView } from '../../api/synchronizationViews.ts'
import LaboratoryCard from './LaboratoryCard.tsx'

interface TakenSeatsProperties {
  storeName: string
  takenSeats: string[]
  differingSeats: string[]
}

function TakenSeats({ storeName, takenSeats, differingSeats }: TakenSeatsProperties) {
  return (
    <div>
      <Typography variant="subtitle2">
        {storeName} ({takenSeats.length})
      </Typography>
      <Stack direction="row" useFlexGap spacing={0.5} sx={{ flexWrap: 'wrap' }}>
        {takenSeats.map((seatCode) => (
          <Chip
            key={seatCode}
            label={seatCode}
            size="small"
            color={differingSeats.includes(seatCode) ? 'error' : 'default'}
          />
        ))}
      </Stack>
    </div>
  )
}

interface ConsistencyCardProperties {
  screeningId: string
  onScreeningIdChange: (screeningId: string) => void
}

export default function ConsistencyCard({ screeningId, onScreeningIdChange }: ConsistencyCardProperties) {
  const [consistency, setConsistency] = useState<ScreeningConsistencyView | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)

  async function compare(event: FormEvent) {
    event.preventDefault()
    setErrorMessage(null)
    try {
      setConsistency(await fetchScreeningConsistency(Number(screeningId)))
    } catch (error) {
      setConsistency(null)
      setErrorMessage((error as Error).message)
    }
  }

  return (
    <LaboratoryCard
      title="Postgres vs. Redis"
      description="Compara las butacas ocupadas de una función en las dos bases. Rompe CQRS a propósito, solo para diagnóstico."
    >
      <Stack component="form" direction="row" spacing={2} onSubmit={compare}>
        <TextField
          label="Función"
          type="number"
          size="small"
          required
          value={screeningId}
          onChange={(event) => onScreeningIdChange(event.target.value)}
          sx={{ width: 120 }}
        />
        <Button type="submit" variant="contained">
          Comparar
        </Button>
      </Stack>
      {consistency && (
        <>
          <Alert severity={consistency.consistent ? 'success' : 'warning'}>
            Función {consistency.screeningId}:{' '}
            {consistency.consistent ? 'las dos bases coinciden' : 'hay diferencias, marcadas en rojo'}
          </Alert>
          <TakenSeats
            storeName="Postgres"
            takenSeats={consistency.postgresTakenSeats}
            differingSeats={consistency.missingInRedis}
          />
          <TakenSeats
            storeName="Redis"
            takenSeats={consistency.redisTakenSeats}
            differingSeats={consistency.unexpectedInRedis}
          />
        </>
      )}
      {errorMessage && <Alert severity="error">{errorMessage}</Alert>}
    </LaboratoryCard>
  )
}

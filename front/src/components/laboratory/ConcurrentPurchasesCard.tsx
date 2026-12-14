import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import Stack from '@mui/material/Stack'
import TextField from '@mui/material/TextField'
import { useState, type FormEvent } from 'react'
import { simulateConcurrentPurchases } from '../../api/synchronizationApi.ts'
import type { ConcurrentPurchaseSummary } from '../../api/synchronizationViews.ts'
import LaboratoryCard from './LaboratoryCard.tsx'

interface ConcurrentPurchasesCardProperties {
  screeningId: string
  onScreeningIdChange: (screeningId: string) => void
  onReadModelsChanged: () => void
}

export default function ConcurrentPurchasesCard({
  screeningId,
  onScreeningIdChange,
  onReadModelsChanged,
}: ConcurrentPurchasesCardProperties) {
  const [seatCodesText, setSeatCodesText] = useState('A1')
  const [concurrentAttempts, setConcurrentAttempts] = useState('20')
  const [summary, setSummary] = useState<ConcurrentPurchaseSummary | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [isSimulating, setIsSimulating] = useState(false)

  async function simulate(event: FormEvent) {
    event.preventDefault()
    const seatCodes = seatCodesText.toUpperCase().split(/[\s,]+/).filter(Boolean)
    setIsSimulating(true)
    setErrorMessage(null)
    setSummary(null)
    try {
      setSummary(await simulateConcurrentPurchases(Number(screeningId), seatCodes, Number(concurrentAttempts)))
      onReadModelsChanged()
    } catch (error) {
      setErrorMessage((error as Error).message)
    } finally {
      setIsSimulating(false)
    }
  }

  return (
    <LaboratoryCard
      title="Compras concurrentes"
      description="Lanza varias compras a la vez sobre las mismas butacas. Solo una debe confirmarse, y esa compra es real."
    >
      <Stack component="form" spacing={2} onSubmit={simulate}>
        <Stack direction="row" useFlexGap spacing={2} sx={{ flexWrap: 'wrap' }}>
          <TextField
            label="Función"
            type="number"
            size="small"
            required
            value={screeningId}
            onChange={(event) => onScreeningIdChange(event.target.value)}
            sx={{ width: 120 }}
          />
          <TextField
            label="Butacas"
            size="small"
            required
            value={seatCodesText}
            onChange={(event) => setSeatCodesText(event.target.value)}
            sx={{ width: 140 }}
          />
          <TextField
            label="Intentos"
            type="number"
            size="small"
            required
            value={concurrentAttempts}
            onChange={(event) => setConcurrentAttempts(event.target.value)}
            slotProps={{ htmlInput: { min: 1, max: 50 } }}
            sx={{ width: 110 }}
          />
        </Stack>
        <Button type="submit" variant="contained" loading={isSimulating} sx={{ alignSelf: 'flex-start' }}>
          Lanzar compras
        </Button>
      </Stack>
      {summary && (
        <Alert severity={summary.confirmedCount === 1 ? 'success' : 'warning'}>
          Confirmadas: {summary.confirmedCount} · Rechazadas: {summary.rejectedCount}
          {Object.entries(summary.rejectionsByRule).map(([rule, rejectionCount]) => (
            <div key={rule}>
              {rule}: {rejectionCount}
            </div>
          ))}
        </Alert>
      )}
      {errorMessage && <Alert severity="error">{errorMessage}</Alert>}
    </LaboratoryCard>
  )
}

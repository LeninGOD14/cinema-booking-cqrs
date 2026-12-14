import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import { useState } from 'react'
import { rebuildReadModels } from '../../api/synchronizationApi.ts'
import type { ReadModelRebuildSummary } from '../../api/synchronizationViews.ts'
import LaboratoryCard from './LaboratoryCard.tsx'

export default function RebuildCard({ onReadModelsChanged }: { onReadModelsChanged: () => void }) {
  const [summary, setSummary] = useState<ReadModelRebuildSummary | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [isRebuilding, setIsRebuilding] = useState(false)

  async function rebuild() {
    setIsRebuilding(true)
    setErrorMessage(null)
    setSummary(null)
    try {
      setSummary(await rebuildReadModels())
      onReadModelsChanged()
    } catch (error) {
      setErrorMessage((error as Error).message)
    } finally {
      setIsRebuilding(false)
    }
  }

  return (
    <LaboratoryCard
      title="Rebuild bajo demanda"
      description="Borra todas las claves de Redis, incluidos los últimos lags, y reconstruye las vistas desde Postgres."
    >
      <Button variant="contained" loading={isRebuilding} onClick={rebuild} sx={{ alignSelf: 'flex-start' }}>
        Reconstruir Redis
      </Button>
      {summary && (
        <Alert severity="success">
          {summary.keyCount} claves en {summary.totalMilliseconds} ms
        </Alert>
      )}
      {errorMessage && <Alert severity="error">{errorMessage}</Alert>}
    </LaboratoryCard>
  )
}

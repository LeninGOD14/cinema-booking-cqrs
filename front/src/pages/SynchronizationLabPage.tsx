import RefreshIcon from '@mui/icons-material/Refresh'
import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import FormControlLabel from '@mui/material/FormControlLabel'
import Grid from '@mui/material/Grid'
import Stack from '@mui/material/Stack'
import Switch from '@mui/material/Switch'
import Typography from '@mui/material/Typography'
import { useCallback, useEffect, useState } from 'react'
import { fetchBoxOfficeReport, fetchSynchronizationStatus, fetchTopMovies } from '../api/synchronizationApi.ts'
import { useRemoteView } from '../api/useRemoteView.ts'
import LoadingIndicator from '../components/LoadingIndicator.tsx'
import BoxOfficeReportCard from '../components/laboratory/BoxOfficeReportCard.tsx'
import ConcurrentPurchasesCard from '../components/laboratory/ConcurrentPurchasesCard.tsx'
import ConsistencyCard from '../components/laboratory/ConsistencyCard.tsx'
import LaboratoryCard from '../components/laboratory/LaboratoryCard.tsx'
import RebuildCard from '../components/laboratory/RebuildCard.tsx'
import RecentLagsTable from '../components/laboratory/RecentLagsTable.tsx'
import TopMoviesCard from '../components/laboratory/TopMoviesCard.tsx'
import { listSelectableDates } from '../formatting/formatters.ts'
import { synchronizationModeLabels } from '../formatting/synchronizationModeLabels.ts'

const automaticRefreshIntervalInMilliseconds = 2000

async function fetchLaboratoryView() {
  const today = listSelectableDates(1)[0].isoDate
  const [status, topMovies, boxOfficeReport] = await Promise.all([
    fetchSynchronizationStatus(),
    fetchTopMovies(today),
    fetchBoxOfficeReport(today),
  ])
  return { status, topMovies, boxOfficeReport }
}

export default function SynchronizationLabPage() {
  const loadLaboratoryView = useCallback(() => fetchLaboratoryView(), [])
  const { view: laboratory, errorMessage, refresh } = useRemoteView(loadLaboratoryView)
  const [isRefreshingAutomatically, setIsRefreshingAutomatically] = useState(false)
  const [screeningId, setScreeningId] = useState('')

  useEffect(() => {
    if (!isRefreshingAutomatically) {
      return
    }
    const refreshInterval = setInterval(refresh, automaticRefreshIntervalInMilliseconds)
    return () => clearInterval(refreshInterval)
  }, [isRefreshingAutomatically, refresh])

  return (
    <Stack spacing={3}>
      <Stack direction="row" useFlexGap spacing={2} sx={{ alignItems: 'center', flexWrap: 'wrap' }}>
        <Typography variant="h4" component="h1" sx={{ flexGrow: 1 }}>
          Laboratorio de sincronización
        </Typography>
        <FormControlLabel
          label="Actualizar cada 2 s"
          control={
            <Switch
              checked={isRefreshingAutomatically}
              onChange={(event) => setIsRefreshingAutomatically(event.target.checked)}
            />
          }
        />
        <Button startIcon={<RefreshIcon />} onClick={refresh}>
          Actualizar
        </Button>
      </Stack>
      {errorMessage && <Alert severity="error">{errorMessage}</Alert>}
      {!laboratory && !errorMessage && <LoadingIndicator />}
      {laboratory && (
        <Grid container spacing={2}>
          <Grid size={{ xs: 12, md: 7 }}>
            <LaboratoryCard
              title={`Sincronización ${synchronizationModeLabels[laboratory.status.mode].toLowerCase()}`}
              description={
                laboratory.status.mode === 'IMMEDIATE'
                  ? 'Redis se actualiza en el mismo hilo, antes de responder la compra.'
                  : `Redis se actualiza al consumir el evento de Kafka. Retraso artificial: ${laboratory.status.artificialDelayMilliseconds} ms.`
              }
            >
              <RecentLagsTable recentLags={laboratory.status.recentLags} />
            </LaboratoryCard>
          </Grid>
          <Grid size={{ xs: 12, md: 5 }}>
            <TopMoviesCard topMovies={laboratory.topMovies} />
          </Grid>
          <Grid size={{ xs: 12, md: 4 }}>
            <RebuildCard onReadModelsChanged={refresh} />
          </Grid>
          <Grid size={{ xs: 12, md: 4 }}>
            <ConcurrentPurchasesCard
              screeningId={screeningId}
              onScreeningIdChange={setScreeningId}
              onReadModelsChanged={refresh}
            />
          </Grid>
          <Grid size={{ xs: 12, md: 4 }}>
            <ConsistencyCard screeningId={screeningId} onScreeningIdChange={setScreeningId} />
          </Grid>
          <Grid size={12}>
            <BoxOfficeReportCard report={laboratory.boxOfficeReport} />
          </Grid>
        </Grid>
      )}
    </Stack>
  )
}

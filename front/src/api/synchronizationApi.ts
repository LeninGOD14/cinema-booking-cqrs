import { getJson, postJson } from './httpClient.ts'
import type {
  CinemaComplexBoxOfficeView,
  ConcurrentPurchaseSummary,
  ReadModelRebuildSummary,
  ScreeningConsistencyView,
  SynchronizationStatusView,
  TopMovieView,
} from './synchronizationViews.ts'

export function fetchSynchronizationStatus(): Promise<SynchronizationStatusView> {
  return getJson('/api/administration/synchronization/status')
}

export function rebuildReadModels(): Promise<ReadModelRebuildSummary> {
  return postJson('/api/administration/read-models/rebuild', {})
}

export function simulateConcurrentPurchases(
  screeningId: number,
  seatCodes: string[],
  concurrentAttempts: number,
): Promise<ConcurrentPurchaseSummary> {
  return postJson('/api/administration/simulations/concurrent-purchases', {
    screeningId,
    seatCodes,
    concurrentAttempts,
  })
}

export function fetchScreeningConsistency(screeningId: number): Promise<ScreeningConsistencyView> {
  return getJson(`/api/administration/diagnostics/screenings/${screeningId}/consistency`)
}

export function fetchTopMovies(date: string): Promise<TopMovieView[]> {
  return getJson(`/api/top-movies?date=${date}`)
}

export function fetchBoxOfficeReport(date: string): Promise<CinemaComplexBoxOfficeView[]> {
  return getJson(`/api/box-office-reports?date=${date}`)
}

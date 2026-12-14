export type SynchronizationMode = 'IMMEDIATE' | 'EVENTUAL'

export interface SynchronizationLagView {
  eventType: string
  synchronizationMode: SynchronizationMode
  aggregateId: string
  occurredAt: string
  lagMilliseconds: number
}

export interface SynchronizationStatusView {
  mode: SynchronizationMode
  artificialDelayMilliseconds: number
  boxOfficeReportCron: string
  recentLags: SynchronizationLagView[]
}

export interface ReadModelRebuildSummary {
  keyCount: number
  totalMilliseconds: number
}

export interface ConcurrentPurchaseSummary {
  confirmedCount: number
  rejectedCount: number
  rejectionsByRule: Record<string, number>
}

export interface ScreeningConsistencyView {
  screeningId: number
  consistent: boolean
  postgresTakenSeats: string[]
  redisTakenSeats: string[]
  missingInRedis: string[]
  unexpectedInRedis: string[]
}

export interface TopMovieView {
  movieId: number
  title: string
  soldTickets: number
}

export interface ScreeningOccupancyView {
  screeningId: number
  movieTitle: string
  auditoriumName: string
  startsAt: string
  soldSeats: number
  totalSeats: number
}

export interface CinemaComplexBoxOfficeView {
  cinemaComplexId: number
  cinemaComplexName: string
  soldTickets: number
  revenue: number
  generatedAt: string
  screenings: ScreeningOccupancyView[]
}

export type ScreeningFormat = 'STANDARD' | 'THREE_DIMENSIONAL' | 'IMAX' | 'VIP'

export interface CinemaComplexView {
  cinemaComplexId: number
  name: string
  address: string
}

export interface CityView {
  cityId: number
  name: string
  cinemaComplexes: CinemaComplexView[]
}

export interface ScreeningShowtimeView {
  screeningId: number
  auditoriumName: string
  screeningFormat: ScreeningFormat
  startsAt: string
  seatPrice: number
  availableSeats: number
  totalSeats: number
}

export interface MovieShowtimesView {
  movieId: number
  title: string
  durationInMinutes: number
  ageRating: string
  genres: string[]
  screenings: ScreeningShowtimeView[]
}

export interface ShowtimesView {
  cinemaComplexId: number
  date: string
  movies: MovieShowtimesView[]
}

export interface SeatMapView {
  screeningId: number
  movieTitle: string
  cinemaComplexName: string
  auditoriumName: string
  screeningFormat: ScreeningFormat
  startsAt: string
  seatPrice: number
  rowCount: number
  seatsPerRow: number
  takenSeats: string[]
}

export interface CustomerTicketView {
  ticketPurchaseId: string
  status: 'CONFIRMED' | 'CANCELLED'
  movieTitle: string
  cinemaComplexName: string
  auditoriumName: string
  screeningFormat: ScreeningFormat
  startsAt: string
  seatCodes: string[]
  total: number
  purchasedAt: string
}

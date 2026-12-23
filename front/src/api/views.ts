export type ScreeningFormat = 'STANDARD' | 'THREE_DIMENSIONAL' | 'IMAX' | 'VIP'

export interface CinemaComplexView {
  cinemaComplexId: number
  name: string
  city: string
  address: string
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
  averageStars: number
  ratingCount: number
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
  screeningId: number
  movieTitle: string
  cinemaComplexName: string
  auditoriumName: string
  screeningFormat: ScreeningFormat
  startsAt: string
  seatCodes: string[]
  total: number
  purchasedAt: string
}

export interface CustomerRatingView {
  customerId: number
  stars: number
  ratedAt: string
}

export interface TopRatedMovieView {
  movieId: number
  title: string
  averageStars: number
  ratingCount: number
}

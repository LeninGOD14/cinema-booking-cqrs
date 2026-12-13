import Alert from '@mui/material/Alert'
import FormControl from '@mui/material/FormControl'
import InputLabel from '@mui/material/InputLabel'
import MenuItem from '@mui/material/MenuItem'
import Select from '@mui/material/Select'
import Stack from '@mui/material/Stack'
import Tab from '@mui/material/Tab'
import Tabs from '@mui/material/Tabs'
import Typography from '@mui/material/Typography'
import { useCallback, useState } from 'react'
import { useSearchParams } from 'react-router'
import { fetchCities, fetchShowtimes } from '../api/cinemaApi.ts'
import { useRemoteView } from '../api/useRemoteView.ts'
import type { CityView } from '../api/views.ts'
import LoadingIndicator from '../components/LoadingIndicator.tsx'
import MovieShowtimesCard from '../components/MovieShowtimesCard.tsx'
import { listSelectableDates } from '../formatting/formatters.ts'

const selectableDayCount = 4

function Showtimes({ cinemaComplexId, date }: { cinemaComplexId: number; date: string }) {
  const loadShowtimes = useCallback(() => fetchShowtimes(cinemaComplexId, date), [cinemaComplexId, date])
  const { view: showtimes, errorMessage } = useRemoteView(loadShowtimes)

  if (errorMessage) {
    return <Alert severity="error">{errorMessage}</Alert>
  }
  if (!showtimes) {
    return <LoadingIndicator />
  }
  if (showtimes.movies.length === 0) {
    return <Alert severity="info">No hay funciones para esta fecha.</Alert>
  }
  return (
    <Stack spacing={2}>
      {showtimes.movies.map((movie) => (
        <MovieShowtimesCard key={movie.movieId} movie={movie} />
      ))}
    </Stack>
  )
}

function ShowtimesSelection({ cities }: { cities: CityView[] }) {
  const [searchParameters, setSearchParameters] = useSearchParams()
  const [selectableDates] = useState(() => listSelectableDates(selectableDayCount))

  const requestedComplexId = Number(searchParameters.get('cinemaComplexId'))
  const selectedCity =
    cities.find((city) =>
      city.cinemaComplexes.some((cinemaComplex) => cinemaComplex.cinemaComplexId === requestedComplexId),
    ) ?? cities[0]
  const selectedComplex =
    selectedCity.cinemaComplexes.find((cinemaComplex) => cinemaComplex.cinemaComplexId === requestedComplexId) ??
    selectedCity.cinemaComplexes[0]
  const selectedDate =
    selectableDates.find((selectableDate) => selectableDate.isoDate === searchParameters.get('date')) ??
    selectableDates[0]

  function updateSelection(cinemaComplexId: number, date: string) {
    setSearchParameters({ cinemaComplexId: String(cinemaComplexId), date }, { replace: true })
  }

  function selectCity(cityId: number) {
    const city = cities.find((candidateCity) => candidateCity.cityId === cityId) ?? selectedCity
    updateSelection(city.cinemaComplexes[0].cinemaComplexId, selectedDate.isoDate)
  }

  return (
    <Stack spacing={3}>
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
        <FormControl sx={{ minWidth: 180 }}>
          <InputLabel id="city-label">Ciudad</InputLabel>
          <Select
            labelId="city-label"
            label="Ciudad"
            value={selectedCity.cityId}
            onChange={(event) => selectCity(Number(event.target.value))}
          >
            {cities.map((city) => (
              <MenuItem key={city.cityId} value={city.cityId}>
                {city.name}
              </MenuItem>
            ))}
          </Select>
        </FormControl>
        <FormControl sx={{ minWidth: 280 }}>
          <InputLabel id="cinema-complex-label">Complejo</InputLabel>
          <Select
            labelId="cinema-complex-label"
            label="Complejo"
            value={selectedComplex.cinemaComplexId}
            onChange={(event) => updateSelection(Number(event.target.value), selectedDate.isoDate)}
          >
            {selectedCity.cinemaComplexes.map((cinemaComplex) => (
              <MenuItem key={cinemaComplex.cinemaComplexId} value={cinemaComplex.cinemaComplexId}>
                {cinemaComplex.name}
              </MenuItem>
            ))}
          </Select>
        </FormControl>
      </Stack>
      <Tabs
        value={selectedDate.isoDate}
        onChange={(_, date: string) => updateSelection(selectedComplex.cinemaComplexId, date)}
        variant="scrollable"
        aria-label="Fecha"
      >
        {selectableDates.map((selectableDate) => (
          <Tab key={selectableDate.isoDate} value={selectableDate.isoDate} label={selectableDate.label} />
        ))}
      </Tabs>
      <Showtimes cinemaComplexId={selectedComplex.cinemaComplexId} date={selectedDate.isoDate} />
    </Stack>
  )
}

export default function ShowtimesPage() {
  const { view: cities, errorMessage } = useRemoteView(fetchCities)

  return (
    <Stack spacing={3}>
      <Typography variant="h4" component="h1">
        Cartelera
      </Typography>
      {errorMessage && <Alert severity="error">{errorMessage}</Alert>}
      {!errorMessage && !cities && <LoadingIndicator />}
      {cities && cities.length > 0 && <ShowtimesSelection cities={cities} />}
    </Stack>
  )
}

import Table from '@mui/material/Table'
import TableBody from '@mui/material/TableBody'
import TableCell from '@mui/material/TableCell'
import TableRow from '@mui/material/TableRow'
import Typography from '@mui/material/Typography'
import type { TopMovieView } from '../../api/synchronizationViews.ts'
import LaboratoryCard from './LaboratoryCard.tsx'

export default function TopMoviesCard({ topMovies }: { topMovies: TopMovieView[] }) {
  return (
    <LaboratoryCard title="Más vendidas hoy" description="Entradas compradas hoy. Cambia con cada evento de compra.">
      {topMovies.length === 0 ? (
        <Typography color="textSecondary">Hoy todavía no se venden entradas.</Typography>
      ) : (
        <Table size="small">
          <TableBody>
            {topMovies.map((movie, movieIndex) => (
              <TableRow key={movie.movieId}>
                <TableCell>{movieIndex + 1}</TableCell>
                <TableCell>{movie.title}</TableCell>
                <TableCell align="right">{movie.soldTickets}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      )}
    </LaboratoryCard>
  )
}

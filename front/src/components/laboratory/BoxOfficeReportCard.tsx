import ExpandMoreIcon from '@mui/icons-material/ExpandMore'
import Accordion from '@mui/material/Accordion'
import AccordionDetails from '@mui/material/AccordionDetails'
import AccordionSummary from '@mui/material/AccordionSummary'
import Table from '@mui/material/Table'
import TableBody from '@mui/material/TableBody'
import TableCell from '@mui/material/TableCell'
import TableContainer from '@mui/material/TableContainer'
import TableHead from '@mui/material/TableHead'
import TableRow from '@mui/material/TableRow'
import Typography from '@mui/material/Typography'
import type { CinemaComplexBoxOfficeView } from '../../api/synchronizationViews.ts'
import { formatTime, formatTimeWithSeconds, formatUsd } from '../../formatting/formatters.ts'
import LaboratoryCard from './LaboratoryCard.tsx'

function CinemaComplexAccordion({ cinemaComplex }: { cinemaComplex: CinemaComplexBoxOfficeView }) {
  return (
    <Accordion disableGutters variant="outlined">
      <AccordionSummary expandIcon={<ExpandMoreIcon />}>
        <Typography sx={{ flexGrow: 1 }}>{cinemaComplex.cinemaComplexName}</Typography>
        <Typography color="secondary" sx={{ marginRight: 2 }}>
          {cinemaComplex.soldTickets} entradas · {formatUsd(cinemaComplex.revenue)}
        </Typography>
      </AccordionSummary>
      <AccordionDetails>
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Función</TableCell>
                <TableCell>Hora</TableCell>
                <TableCell>Película</TableCell>
                <TableCell>Sala</TableCell>
                <TableCell align="right">Ocupación</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {cinemaComplex.screenings.map((screening) => (
                <TableRow key={screening.screeningId}>
                  <TableCell>{screening.screeningId}</TableCell>
                  <TableCell>{formatTime(screening.startsAt)}</TableCell>
                  <TableCell>{screening.movieTitle}</TableCell>
                  <TableCell>{screening.auditoriumName}</TableCell>
                  <TableCell align="right">
                    {screening.soldSeats} / {screening.totalSeats}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </AccordionDetails>
    </Accordion>
  )
}

export default function BoxOfficeReportCard({ report }: { report: CinemaComplexBoxOfficeView[] }) {
  return (
    <LaboratoryCard
      title="Reporte de taquilla"
      description="Funciones de hoy. Lo recalcula una tarea programada, así que tarda en reflejar una compra nueva."
    >
      {report.length === 0 ? (
        <Typography color="textSecondary">El reporte de hoy todavía no se ha generado.</Typography>
      ) : (
        <>
          <Typography variant="body2">Generado a las {formatTimeWithSeconds(report[0].generatedAt)}</Typography>
          <div>
            {report.map((cinemaComplex) => (
              <CinemaComplexAccordion key={cinemaComplex.cinemaComplexId} cinemaComplex={cinemaComplex} />
            ))}
          </div>
        </>
      )}
    </LaboratoryCard>
  )
}

import Table from '@mui/material/Table'
import TableBody from '@mui/material/TableBody'
import TableCell from '@mui/material/TableCell'
import TableContainer from '@mui/material/TableContainer'
import TableHead from '@mui/material/TableHead'
import TableRow from '@mui/material/TableRow'
import Typography from '@mui/material/Typography'
import type { SynchronizationLagView } from '../../api/synchronizationViews.ts'
import { formatTimeWithSeconds } from '../../formatting/formatters.ts'
import { synchronizationModeLabels } from '../../formatting/synchronizationModeLabels.ts'

export default function RecentLagsTable({ recentLags }: { recentLags: SynchronizationLagView[] }) {
  if (recentLags.length === 0) {
    return <Typography color="textSecondary">Todavía no hay eventos. Compra o cancela una entrada.</Typography>
  }
  return (
    <TableContainer sx={{ maxHeight: 320 }}>
      <Table size="small" stickyHeader>
        <TableHead>
          <TableRow>
            <TableCell>Hora</TableCell>
            <TableCell>Evento</TableCell>
            <TableCell>Modo</TableCell>
            <TableCell align="right">Lag</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {recentLags.map((lag) => (
            <TableRow key={`${lag.eventType}-${lag.aggregateId}-${lag.lagMilliseconds}`}>
              <TableCell>{formatTimeWithSeconds(lag.occurredAt)}</TableCell>
              <TableCell>{lag.eventType}</TableCell>
              <TableCell>{synchronizationModeLabels[lag.synchronizationMode]}</TableCell>
              <TableCell align="right">{lag.lagMilliseconds} ms</TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </TableContainer>
  )
}

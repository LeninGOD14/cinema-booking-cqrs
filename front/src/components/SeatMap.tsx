import Box from '@mui/material/Box'
import ButtonBase from '@mui/material/ButtonBase'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { Fragment } from 'react'
import type { SeatMapView } from '../api/views.ts'

type SeatColor = 'seat.free' | 'seat.vip' | 'seat.taken' | 'seat.selected'

interface SeatMapProperties {
  seatMap: SeatMapView
  selectedSeats: string[]
  onSeatToggle: (seatCode: string) => void
}

function SeatLegendEntry({ color, label }: { color: SeatColor; label: string }) {
  return (
    <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
      <Box sx={{ width: 16, height: 16, borderRadius: 0.5, backgroundColor: color }} />
      <Typography variant="body2">{label}</Typography>
    </Stack>
  )
}

export default function SeatMap({ seatMap, selectedSeats, onSeatToggle }: SeatMapProperties) {
  const freeSeatColor: SeatColor = seatMap.screeningFormat === 'VIP' ? 'seat.vip' : 'seat.free'
  const takenSeats = new Set(seatMap.takenSeats)
  const rows = Array.from({ length: seatMap.rowCount }, (_, rowIndex) =>
    String.fromCharCode('A'.charCodeAt(0) + rowIndex),
  )
  const seatNumbers = Array.from({ length: seatMap.seatsPerRow }, (_, seatIndex) => seatIndex + 1)

  return (
    <Stack spacing={3} sx={{ alignItems: 'center' }}>
      <Box sx={{ width: '100%', overflowX: 'auto' }}>
        <Box
          sx={{
            display: 'grid',
            gridTemplateColumns: {
              xs: `16px repeat(${seatMap.seatsPerRow}, 24px)`,
              sm: `24px repeat(${seatMap.seatsPerRow}, 36px)`,
            },
            gap: { xs: 0.25, sm: 1 },
            width: 'max-content',
            marginX: 'auto',
            paddingY: 1,
          }}
        >
          <Box
            sx={{
              gridColumn: '2 / -1',
              marginBottom: 3,
              paddingY: 0.5,
              textAlign: 'center',
              borderBottom: 4,
              borderColor: 'secondary.main',
              color: 'text.secondary',
              letterSpacing: 6,
            }}
          >
            PANTALLA
          </Box>
          {rows.map((row) => (
            <Fragment key={row}>
              <Typography color="textSecondary" sx={{ gridColumn: 1, alignSelf: 'center' }}>
                {row}
              </Typography>
              {seatNumbers.map((seatNumber) => {
                const seatCode = `${row}${seatNumber}`
                const isTaken = takenSeats.has(seatCode)
                const isSelected = selectedSeats.includes(seatCode)
                return (
                  <ButtonBase
                    key={seatCode}
                    disabled={isTaken}
                    aria-label={`Butaca ${seatCode}${isTaken ? ', ocupada' : ''}`}
                    aria-pressed={isSelected}
                    onClick={() => onSeatToggle(seatCode)}
                    sx={{
                      aspectRatio: '1',
                      borderRadius: 0.75,
                      fontSize: 12,
                      backgroundColor: isTaken ? 'seat.taken' : isSelected ? 'seat.selected' : freeSeatColor,
                      color: isTaken ? 'text.disabled' : isSelected ? 'primary.contrastText' : 'common.white',
                      '&:hover': { filter: 'brightness(1.2)' },
                      '&.Mui-focusVisible': { outline: '2px solid', outlineColor: 'primary.light' },
                    }}
                  >
                    {seatNumber}
                  </ButtonBase>
                )
              })}
            </Fragment>
          ))}
        </Box>
      </Box>
      <Stack direction="row" useFlexGap spacing={3} sx={{ flexWrap: 'wrap', justifyContent: 'center' }}>
        <SeatLegendEntry color={freeSeatColor} label="Libre" />
        <SeatLegendEntry color="seat.selected" label="Seleccionada" />
        <SeatLegendEntry color="seat.taken" label="Ocupada" />
      </Stack>
    </Stack>
  )
}

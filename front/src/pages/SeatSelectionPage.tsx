import Alert from '@mui/material/Alert'
import Box from '@mui/material/Box'
import Button from '@mui/material/Button'
import Card from '@mui/material/Card'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { useCallback, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import { fetchSeatMap, purchaseTickets } from '../api/cinemaApi.ts'
import { useRemoteView } from '../api/useRemoteView.ts'
import LoadingIndicator from '../components/LoadingIndicator.tsx'
import SeatMap from '../components/SeatMap.tsx'
import { useActiveCustomer } from '../customers/activeCustomerContext.ts'
import { formatDayAndTime, formatUsd, screeningFormatLabels } from '../formatting/formatters.ts'

const maximumSeatsPerPurchase = 10

export default function SeatSelectionPage() {
  const screeningId = Number(useParams().screeningId)
  const navigate = useNavigate()
  const { customerId } = useActiveCustomer()
  const loadSeatMap = useCallback(() => fetchSeatMap(screeningId), [screeningId])
  const { view: seatMap, errorMessage, refresh } = useRemoteView(loadSeatMap)
  const [selectedSeats, setSelectedSeats] = useState<string[]>([])
  const [purchaseErrorMessage, setPurchaseErrorMessage] = useState<string | null>(null)
  const [isPurchasing, setIsPurchasing] = useState(false)

  function toggleSeat(seatCode: string) {
    setPurchaseErrorMessage(null)
    if (selectedSeats.includes(seatCode)) {
      setSelectedSeats(selectedSeats.filter((selectedSeat) => selectedSeat !== seatCode))
    } else if (selectedSeats.length < maximumSeatsPerPurchase) {
      setSelectedSeats([...selectedSeats, seatCode])
    } else {
      setPurchaseErrorMessage(`Puedes comprar hasta ${maximumSeatsPerPurchase} butacas.`)
    }
  }

  async function confirmPurchase() {
    setIsPurchasing(true)
    setPurchaseErrorMessage(null)
    try {
      const { ticketPurchaseId } = await purchaseTickets(screeningId, customerId, selectedSeats)
      navigate('/customer-tickets', { state: { ticketPurchaseId, customerId } })
    } catch (error) {
      setPurchaseErrorMessage((error as Error).message)
      setSelectedSeats([])
      setIsPurchasing(false)
      refresh()
    }
  }

  if (!seatMap) {
    return errorMessage ? <Alert severity="error">{errorMessage}</Alert> : <LoadingIndicator />
  }

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4" component="h1">
          {seatMap.movieTitle}
        </Typography>
        <Typography color="textSecondary">
          {seatMap.cinemaComplexName} · {seatMap.auditoriumName} · {screeningFormatLabels[seatMap.screeningFormat]} ·{' '}
          {formatDayAndTime(seatMap.startsAt)}
        </Typography>
      </Box>
      <SeatMap seatMap={seatMap} selectedSeats={selectedSeats} onSeatToggle={toggleSeat} />
      <Card sx={{ padding: 2, position: 'sticky', bottom: 16 }}>
        {purchaseErrorMessage && (
          <Alert severity="error" sx={{ marginBottom: 2 }}>
            {purchaseErrorMessage}
          </Alert>
        )}
        <Stack
          direction="row"
          useFlexGap
          spacing={2}
          sx={{ alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap' }}
        >
          <Box>
            <Typography variant="body2" color="textSecondary">
              {selectedSeats.length > 0
                ? `Butacas: ${selectedSeats.join(', ')}`
                : `Elige tus butacas · ${formatUsd(seatMap.seatPrice)} cada una`}
            </Typography>
            <Typography variant="h5" component="p">
              {formatUsd(seatMap.seatPrice * selectedSeats.length)}
            </Typography>
          </Box>
          <Button
            variant="contained"
            size="large"
            disabled={selectedSeats.length === 0}
            loading={isPurchasing}
            onClick={confirmPurchase}
          >
            Comprar
          </Button>
        </Stack>
      </Card>
    </Stack>
  )
}

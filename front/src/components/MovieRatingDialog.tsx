import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import Dialog from '@mui/material/Dialog'
import DialogActions from '@mui/material/DialogActions'
import DialogContent from '@mui/material/DialogContent'
import DialogContentText from '@mui/material/DialogContentText'
import DialogTitle from '@mui/material/DialogTitle'
import Rating from '@mui/material/Rating'
import Stack from '@mui/material/Stack'
import { useState } from 'react'
import { rateMovie } from '../api/cinemaApi.ts'
import type { CustomerTicketView } from '../api/views.ts'
import { formatDayAndTime } from '../formatting/formatters.ts'

interface MovieRatingDialogProperties {
  ticket: CustomerTicketView
  customerId: number
  onClose: () => void
  onRated: () => void
}

export default function MovieRatingDialog({ ticket, customerId, onClose, onRated }: MovieRatingDialogProperties) {
  const [stars, setStars] = useState<number | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [isSending, setIsSending] = useState(false)

  async function sendRating(selectedStars: number) {
    setIsSending(true)
    setErrorMessage(null)
    try {
      await rateMovie(ticket.screeningId, customerId, selectedStars)
      onRated()
    } catch (error) {
      setErrorMessage((error as Error).message)
    } finally {
      setIsSending(false)
    }
  }

  return (
    <Dialog open onClose={onClose}>
      <DialogTitle>Calificar {ticket.movieTitle}</DialogTitle>
      <DialogContent>
        <Stack spacing={2} sx={{ alignItems: 'flex-start' }}>
          <DialogContentText>
            Función del {formatDayAndTime(ticket.startsAt)}. Si ya calificaste esta película, la nueva calificación
            reemplaza a la anterior.
          </DialogContentText>
          <Rating
            aria-label="Estrellas"
            size="large"
            value={stars}
            onChange={(_, selectedStars) => setStars(selectedStars)}
          />
          {errorMessage && <Alert severity="error">{errorMessage}</Alert>}
        </Stack>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Cerrar</Button>
        <Button
          variant="contained"
          disabled={stars === null}
          loading={isSending}
          onClick={() => stars !== null && sendRating(stars)}
        >
          Enviar calificación
        </Button>
      </DialogActions>
    </Dialog>
  )
}

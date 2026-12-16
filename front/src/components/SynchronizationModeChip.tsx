import SyncIcon from '@mui/icons-material/Sync'
import Chip from '@mui/material/Chip'
import { fetchSynchronizationStatus } from '../api/synchronizationApi.ts'
import { useRemoteView } from '../api/useRemoteView.ts'
import { synchronizationModeLabels } from '../formatting/synchronizationModeLabels.ts'

export default function SynchronizationModeChip() {
  const { view: status } = useRemoteView(fetchSynchronizationStatus)

  return (
    status && (
      <Chip
        icon={<SyncIcon />}
        label={synchronizationModeLabels[status.mode]}
        color={status.mode === 'IMMEDIATE' ? 'secondary' : 'primary'}
        variant="outlined"
        size="small"
      />
    )
  )
}

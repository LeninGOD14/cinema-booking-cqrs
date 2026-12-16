import type { SynchronizationMode } from '../api/synchronizationViews.ts'

export const synchronizationModeLabels: Record<SynchronizationMode, string> = {
  IMMEDIATE: 'Inmediata',
  EVENTUAL: 'Eventual',
}

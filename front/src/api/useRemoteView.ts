import { useCallback, useEffect, useRef, useState } from 'react'

interface RemoteView<View> {
  view: View | null
  errorMessage: string | null
  refresh: () => void
}

interface LoadedView<View> {
  loadView: () => Promise<View>
  view: View | null
  errorMessage: string | null
}

export function useRemoteView<View>(loadView: () => Promise<View>): RemoteView<View> {
  const [loadedView, setLoadedView] = useState<LoadedView<View> | null>(null)
  const latestRequestNumber = useRef(0)

  const refresh = useCallback(() => {
    const requestNumber = ++latestRequestNumber.current
    const isLatestRequest = () => requestNumber === latestRequestNumber.current
    loadView()
      .then((view) => {
        if (isLatestRequest()) {
          setLoadedView({ loadView, view, errorMessage: null })
        }
      })
      .catch((error: Error) => {
        if (isLatestRequest()) {
          setLoadedView((previousView) => ({
            loadView,
            view: previousView?.loadView === loadView ? previousView.view : null,
            errorMessage: error.message,
          }))
        }
      })
  }, [loadView])

  useEffect(() => {
    const requestNumberReference = latestRequestNumber
    refresh()
    return () => {
      requestNumberReference.current++
    }
  }, [refresh])

  const isCurrentView = loadedView?.loadView === loadView
  return {
    view: isCurrentView ? loadedView.view : null,
    errorMessage: isCurrentView ? loadedView.errorMessage : null,
    refresh,
  }
}

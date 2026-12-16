import { useMemo, useState, type ReactNode } from 'react'
import { ActiveCustomerContext } from './activeCustomerContext.ts'
import { customers } from './customers.ts'

const storageKey = 'cinecentral.activeCustomerId'

function readStoredCustomerId(): number {
  const storedCustomerId = Number(localStorage.getItem(storageKey))
  const storedCustomer = customers.find((customer) => customer.customerId === storedCustomerId)
  return (storedCustomer ?? customers[0]).customerId
}

export default function ActiveCustomerProvider({ children }: { children: ReactNode }) {
  const [customerId, setCustomerId] = useState(readStoredCustomerId)

  const activeCustomer = useMemo(
    () => ({
      customerId,
      selectCustomer: (selectedCustomerId: number) => {
        localStorage.setItem(storageKey, String(selectedCustomerId))
        setCustomerId(selectedCustomerId)
      },
    }),
    [customerId],
  )

  return <ActiveCustomerContext value={activeCustomer}>{children}</ActiveCustomerContext>
}

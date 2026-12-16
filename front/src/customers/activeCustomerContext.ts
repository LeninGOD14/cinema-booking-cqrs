import { createContext, useContext } from 'react'
import { customers } from './customers.ts'

interface ActiveCustomer {
  customerId: number
  selectCustomer: (customerId: number) => void
}

export const ActiveCustomerContext = createContext<ActiveCustomer>({
  customerId: customers[0].customerId,
  selectCustomer: () => {},
})

export function useActiveCustomer(): ActiveCustomer {
  return useContext(ActiveCustomerContext)
}

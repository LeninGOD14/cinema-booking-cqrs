import Card from '@mui/material/Card'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import type { ReactNode } from 'react'

interface LaboratoryCardProperties {
  title: string
  description: string
  children: ReactNode
}

export default function LaboratoryCard({ title, description, children }: LaboratoryCardProperties) {
  return (
    <Card component="section" sx={{ padding: 2, height: '100%' }}>
      <Stack spacing={2}>
        <div>
          <Typography variant="h6" component="h2">
            {title}
          </Typography>
          <Typography variant="body2" color="textSecondary">
            {description}
          </Typography>
        </div>
        {children}
      </Stack>
    </Card>
  )
}

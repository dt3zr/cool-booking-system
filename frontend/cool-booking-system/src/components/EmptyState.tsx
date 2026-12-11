import type { ReactNode } from 'react'
import styles from './states.module.css'

interface Props {
  title: string
  children: ReactNode
}

/** Explains why there is nothing to show and offers a way on (FR-NAV-07). */
export function EmptyState({ title, children }: Props) {
  return (
    <div className={styles.state}>
      <h2>{title}</h2>
      {children}
    </div>
  )
}

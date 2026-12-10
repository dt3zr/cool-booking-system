import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach, vi } from 'vitest'

// jsdom has no scrolling; the shell's scroll restoration would log a warning.
window.scrollTo = vi.fn()

afterEach(cleanup)

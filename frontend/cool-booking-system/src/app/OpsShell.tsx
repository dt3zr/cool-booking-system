import { Outlet } from 'react-router'

/** Separate minimal shell, not linked from public pages (SRS §5.3). */
export function OpsShell() {
  return (
    <div className="shell">
      <meta name="robots" content="noindex" />
      <header className="shell-header">
        <span className="brand">Operator console</span>
      </header>
      <main className="shell-main">
        <Outlet />
      </main>
    </div>
  )
}

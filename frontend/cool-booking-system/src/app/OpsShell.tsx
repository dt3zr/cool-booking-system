import { Outlet } from "react-router";
import styles from "./shell.module.css";

/** Separate minimal shell, not linked from public pages (SRS §5.3). */
export function OpsShell() {
  return (
    <div className={styles.shell}>
      <meta name="robots" content="noindex" />
      <header className={styles.header}>
        <span className={styles.brand}>Operator console</span>
      </header>
      <main className={styles.main}>
        <Outlet />
      </main>
    </div>
  );
}

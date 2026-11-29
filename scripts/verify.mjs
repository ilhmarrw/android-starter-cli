// Generates every variant and builds it for real. Run after any template or version change.
// Usage: node scripts/verify.mjs [--hilt --room ...]. Without flags it builds no add-ons and all add-ons.
import { spawnSync } from 'node:child_process'
import { mkdtempSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { ADDONS, create } from '../bin/create.mjs'
import { COMPATIBLE, NEWEST } from '../bin/studio.mjs'

const TASKS = ['testDebugUnitTest', 'lintDebug', 'assembleDebug', 'assembleRelease']
const windows = process.platform === 'win32'
const flags = process.argv.slice(2)
const flagSets = flags.length > 0 ? [flags] : [[], ADDONS.map((flag) => `--${flag}`)]
let failed = false

for (const set of flagSets) {
  for (const { studio } of [NEWEST, COMPATIBLE]) {
    for (const ui of ['compose', 'xml']) {
      const label = `${ui} [${set.join(' ') || 'no add-ons'}] for Android Studio ${studio}`
      const dir = mkdtempSync(join(tmpdir(), `caa-${ui}-`))
      create([`Verify${ui}`, `--${ui}`, '--studio', studio, '--dir', dir, ...set])
      const { status } = spawnSync(windows ? '.\\gradlew.bat' : './gradlew', [...TASKS, '--no-daemon'], {
        cwd: dir,
        stdio: 'inherit',
        shell: windows,
      })
      if (status === 0) {
        console.log(`PASSED ${label}`)
        // Windows can hold build outputs open for a moment after Gradle exits.
        rmSync(dir, { recursive: true, force: true, maxRetries: 5, retryDelay: 500 })
      } else {
        failed = true
        console.error(`FAILED ${label}. Project kept at ${dir}`)
      }
    }
  }
}

process.exit(failed ? 1 : 0)

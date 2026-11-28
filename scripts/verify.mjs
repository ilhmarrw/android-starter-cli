// Generates every variant and builds it for real. Run after any template or version change.
import { spawnSync } from 'node:child_process'
import { mkdtempSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { create } from '../bin/create.mjs'
import { COMPATIBLE, NEWEST } from '../bin/studio.mjs'

const TASKS = ['testDebugUnitTest', 'lintDebug', 'assembleDebug', 'assembleRelease']
const windows = process.platform === 'win32'
let failed = false

for (const { studio } of [NEWEST, COMPATIBLE]) {
  for (const ui of ['compose', 'xml']) {
    const dir = mkdtempSync(join(tmpdir(), `caa-${ui}-`))
    create([`Verify${ui}`, `--${ui}`, '--studio', studio, '--dir', dir])
    const { status } = spawnSync(windows ? '.\\gradlew.bat' : './gradlew', [...TASKS, '--no-daemon'], {
      cwd: dir,
      stdio: 'inherit',
      shell: windows,
    })
    if (status === 0) {
      rmSync(dir, { recursive: true, force: true })
    } else {
      failed = true
      console.error(`${ui} for Android Studio ${studio} failed. Project kept at ${dir}`)
    }
  }
}

process.exit(failed ? 1 : 0)

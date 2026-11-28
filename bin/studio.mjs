import { readdirSync, readFileSync } from 'node:fs'
import { homedir } from 'node:os'
import { join } from 'node:path'

// Studio requirements come from https://developer.android.com/build/releases/about-agp
// NEWEST describes the AGP in the templates. COMPATIBLE replaces it for an older Studio.
export const NEWEST = { agp: '9.5', studio: '2026.2.2' }
export const COMPATIBLE = { agp: '9.1.1', studio: '2025.3.2' }

const compare = (a, b) => a.localeCompare(b, undefined, { numeric: true })

export function checkStudio(version) {
  if (!/^\d{4}\.\d+\.\d+$/.test(version)) {
    throw new Error(`Invalid --studio "${version}": use your Android Studio version, such as 2026.2.1.`)
  }
}

// Each entry is a folder of possible installs, and where an install keeps product-info.json.
function searchPlaces() {
  const home = homedir()
  if (process.platform === 'darwin') {
    return ['/Applications', join(home, 'Applications')].map((folder) => [folder, 'Contents/Resources'])
  }
  const folders =
    process.platform === 'win32'
      ? [
          join(process.env.ProgramFiles ?? 'C:\\Program Files', 'Android'),
          join(process.env.LOCALAPPDATA ?? join(home, 'AppData', 'Local'), 'Programs'),
        ]
      : ['/opt', '/usr/local', '/snap/android-studio/current', home, join(home, '.local/share/JetBrains/Toolbox/apps')]
  return folders.map((folder) => [folder, ''])
}

function readNames(folder) {
  try {
    return readdirSync(folder)
  } catch {
    return []
  }
}

export function detectStudios(places = searchPlaces()) {
  const versions = []
  for (const [folder, inside] of places) {
    for (const name of readNames(folder)) {
      try {
        const info = JSON.parse(readFileSync(join(folder, name, inside, 'product-info.json'), 'utf8'))
        // Other JetBrains IDEs ship the same file, so only the data folder name tells them apart.
        const match = /^AndroidStudio(?:Preview)?(\d{4}\.\d+(?:\.\d+)?)$/.exec(info.dataDirectoryName)
        if (match) versions.push(match[1])
      } catch {
        // Not an IDE, or unreadable. Detection is a convenience and must never stop a run.
      }
    }
  }
  return [...new Set(versions)].sort(compare)
}

// Returns the AGP to write into the project (null keeps the template's) and what to tell the user.
export function chooseAgp(requested, installed) {
  const sorted = [...installed].sort(compare)
  // The oldest supported install is picked, so the project opens in every supported one.
  const studio = requested ?? sorted.find((v) => compare(v, COMPATIBLE.studio) >= 0) ?? sorted.at(-1)

  if (!studio) {
    return {
      agp: COMPATIBLE.agp,
      notes: [
        `Android Studio not found, using AGP ${COMPATIBLE.agp}.`,
        `Opening the project needs Android Studio ${COMPATIBLE.studio} or newer.`,
        'To choose for your version, use --studio <version>.',
      ],
    }
  }

  const notes = []
  if (!requested && sorted.length > 1) notes.push(`Found Android Studio ${sorted.join(', ')}.`)
  const label = requested ? `Android Studio ${studio} (from --studio)` : `Detected Android Studio ${studio}`

  if (compare(studio, COMPATIBLE.studio) < 0) {
    notes.push(
      `${label}, using AGP ${COMPATIBLE.agp}.`,
      `Warning: this Android Studio can't open the project. Update to ${COMPATIBLE.studio} or newer.`,
    )
    return { agp: COMPATIBLE.agp, notes }
  }
  if (compare(studio, NEWEST.studio) < 0) {
    notes.push(
      `${label}, using AGP ${COMPATIBLE.agp}.`,
      `Note: AGP ${NEWEST.agp} is available with Android Studio ${NEWEST.studio} or newer.`,
    )
    return { agp: COMPATIBLE.agp, notes }
  }
  notes.push(`${label}, using AGP ${NEWEST.agp}.`)
  if (compare(studio, NEWEST.studio) > 0) {
    notes.push('This Android Studio is newer than this generator knows. Check for a generator update.')
  }
  return { agp: null, notes }
}

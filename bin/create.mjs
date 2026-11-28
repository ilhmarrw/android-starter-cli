#!/usr/bin/env node
import { chmodSync, cpSync, existsSync, mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs'
import { dirname, extname, join, relative, resolve, sep } from 'node:path'
import { createInterface } from 'node:readline/promises'
import { fileURLToPath } from 'node:url'
import { parseArgs } from 'node:util'
import { ADDONS, applyMarkers } from './markers.mjs'
import { checkStudio, chooseAgp, detectStudios } from './studio.mjs'

const USAGE = `Usage: android-starter-cli [Name] [options]

Run without a name to be asked for it.

  --compose            Jetpack Compose UI (default)
  --xml                XML views with ViewBinding
  --package <id>       Package name (default: com.example.<name>)
  --min-sdk <level>    Minimum SDK, 24-37 (default: 24)
  --dir <path>         Output folder (default: ./<Name>)
  --studio <version>   Your Android Studio version (default: detected)
  -h, --help           Show this help

Add-ons:
  --hilt               Hilt dependency injection
  --room               Room database (adds --hilt)
  --retrofit           Retrofit + OkHttp networking (adds --hilt)
  --datastore          DataStore preferences (adds --hilt)
  --coil               Coil image loading`

const TEMPLATES = join(dirname(fileURLToPath(import.meta.url)), '..', 'templates')
const TEXT_FILES = new Set(['.kt', '.kts', '.xml', '.toml'])
const PLACEHOLDER_PACKAGE = 'com.example.template'
const PLACEHOLDER_NAME = 'TemplateApp'
// Editors and Gradle drop these into the templates as soon as someone opens the folder.
const LOCAL_ARTIFACTS = new Set(['.keep', '.gradle', '.idea', '.kotlin', '.settings', 'build', '.project', '.classpath', 'local.properties'])
export const isLocalArtifact = (templatePath) => templatePath.split(sep).some((part) => LOCAL_ARTIFACTS.has(part))
const NEEDS_HILT = ['room', 'retrofit', 'datastore']
// A package segment that is a Java or Kotlin keyword produces a project that cannot compile.
const KEYWORDS = new Set(
  ('abstract as assert boolean break byte case catch char class const continue default do double else enum ' +
    'extends false final finally float for fun goto if implements import in instanceof int interface is long ' +
    'native new null object package private protected public return short static strictfp super switch ' +
    'synchronized this throw throws transient true try typealias typeof val var void volatile when while').split(' '),
)

export { ADDONS }

export function resolveAddons(values) {
  const addons = new Set(ADDONS.filter((flag) => values[flag]))
  const needed = NEEDS_HILT.filter((flag) => addons.has(flag))
  const implied = needed.length > 0 && !addons.has('hilt')
  if (needed.length > 0) addons.add('hilt')
  return { addons, note: implied ? `Added Hilt (needed by ${needed.map((flag) => `--${flag}`).join(', ')})` : null }
}

function readArgs(argv) {
  return parseArgs({
    args: argv,
    allowPositionals: true,
    options: {
      compose: { type: 'boolean' },
      xml: { type: 'boolean' },
      ...Object.fromEntries(ADDONS.map((flag) => [flag, { type: 'boolean' }])),
      package: { type: 'string' },
      'min-sdk': { type: 'string', default: '24' },
      dir: { type: 'string' },
      studio: { type: 'string' },
      help: { type: 'boolean', short: 'h' },
    },
  })
}

function checkName(name) {
  if (!/^[A-Za-z][A-Za-z0-9_-]*$/.test(name)) {
    throw new Error(`Invalid name "${name}": start with a letter, then letters, digits, "-" or "_".`)
  }
}

function checkPackage(packageName) {
  const segments = packageName.split('.')
  if (segments.length < 2 || !segments.every((s) => /^[a-z][a-z0-9_]*$/.test(s) && !KEYWORDS.has(s))) {
    throw new Error(`Invalid package "${packageName}": use lowercase like com.company.app, without keywords.`)
  }
}

function checkFolder(dir) {
  if (existsSync(dir) && readdirSync(dir).length > 0) throw new Error(`Folder is not empty: ${dir}`)
}

function checkUiAndMinSdk(values) {
  if (values.compose && values.xml) throw new Error('Choose --compose or --xml, not both.')
  const minSdk = Number(values['min-sdk'])
  if (!Number.isInteger(minSdk) || minSdk < 24 || minSdk > 37) {
    throw new Error('--min-sdk must be a whole number from 24 to 37.')
  }
  return minSdk
}

function defaultPackage(name) {
  return `com.example.${name.toLowerCase().replace(/[^a-z0-9]/g, '')}`
}

function parse(argv) {
  const { values, positionals } = readArgs(argv)
  if (values.help) return null

  if (positionals.length !== 1) throw new Error('Give exactly one project name.')
  const [name] = positionals
  checkName(name)
  const minSdk = checkUiAndMinSdk(values)
  const packageName = values.package ?? defaultPackage(name)
  checkPackage(packageName)
  const { studio } = values
  if (studio !== undefined) checkStudio(studio)

  const { addons, note: addonNote } = resolveAddons(values)

  return { name, packageName, minSdk, studio, addons, addonNote, ui: values.xml ? 'xml' : 'compose', dir: resolve(values.dir ?? name) }
}

async function askUntilValid(ask, log, question, check, fallback = '') {
  for (;;) {
    const answer = (await ask(question)).trim() || fallback
    try {
      check(answer)
      return answer
    } catch (error) {
      log(error.message)
    }
  }
}

// Asks for what is missing when no project name is given, and returns the completed arguments.
export async function completeArgs(argv, ask, log = console.log) {
  const { values, positionals } = readArgs(argv)
  if (values.help || positionals.length > 0) return argv

  // Bad options fail here so nobody answers questions for a run that cannot succeed.
  checkUiAndMinSdk(values)
  if (values.package !== undefined) checkPackage(values.package)
  if (values.dir !== undefined) checkFolder(resolve(values.dir))
  if (values.studio !== undefined) checkStudio(values.studio)

  const name = await askUntilValid(ask, log, 'Project name: ', (answer) => {
    checkName(answer)
    if (values.dir === undefined) checkFolder(resolve(answer))
  })
  const added = [name]

  if (values.package === undefined) {
    let suggestion = defaultPackage(name)
    try {
      checkPackage(suggestion)
    } catch {
      suggestion = ''
    }
    const question = suggestion ? `Package name (${suggestion}): ` : 'Package name: '
    added.push('--package', await askUntilValid(ask, log, question, checkPackage, suggestion))
  }

  if (!values.compose && !values.xml) log('UI: Compose (default, use --xml for XML views)')

  // Added in front, because anything after a "--" in argv is read as a name.
  return [...added, ...argv]
}

export function copyLayer(layer, { name, packageName, minSdk, agp, dir, addons }) {
  const root = resolve(TEMPLATES, layer)
  // An add-on can need no files of its own, and git keeps no empty folder.
  if (!existsSync(root)) return
  for (const entry of readdirSync(root, { recursive: true, withFileTypes: true })) {
    if (!entry.isFile()) continue
    const source = join(entry.parentPath, entry.name)
    const templatePath = relative(root, source)
    if (isLocalArtifact(templatePath)) continue
    const target = join(
      dir,
      templatePath
        .replace(join(...PLACEHOLDER_PACKAGE.split('.')) + sep, join(...packageName.split('.')) + sep)
        // npm drops .gitignore files from packages, so templates store them without the dot.
        .replace(/gitignore$/, '.gitignore'),
    )
    if (!TEXT_FILES.has(extname(source))) {
      mkdirSync(dirname(target), { recursive: true })
      cpSync(source, target)
      continue
    }
    const text = applyMarkers(readFileSync(source, 'utf8'), addons, templatePath)
      .replaceAll(PLACEHOLDER_PACKAGE, packageName)
      .replaceAll(PLACEHOLDER_NAME, name)
      .replace('minSdk = 24', `minSdk = ${minSdk}`)
      .replace(/^agp = "[^"]+"/m, (line) => (agp ? `agp = "${agp}"` : line))
    // A file wrapped entirely in markers belongs to an add-on that is off.
    if (text.trim() === '') continue
    mkdirSync(dirname(target), { recursive: true })
    writeFileSync(target, text)
  }
}

export function create(argv) {
  const options = parse(argv)
  if (!options) return console.log(USAGE)
  checkFolder(options.dir)
  const { agp, notes } = chooseAgp(options.studio, options.studio ? [] : detectStudios())

  copyLayer('base', options)
  copyLayer(options.ui, { ...options, agp })
  for (const flag of ADDONS) if (options.addons.has(flag)) copyLayer(join('addons', flag), options)
  chmodSync(join(options.dir, 'gradlew'), 0o755)

  console.log(`Created ${options.name} (${options.ui}) in ${options.dir}`)
  console.log(`Package: ${options.packageName}`)
  if (options.addonNote) console.log(options.addonNote)
  for (const note of notes) console.log(note)
}

async function run(argv) {
  if (!process.stdin.isTTY) return create(argv)

  const prompt = createInterface({ input: process.stdin, output: process.stdout })
  const cancel = new AbortController()
  // Ctrl+C and Ctrl+D must settle the pending question, or Node exits with an unsettled-await warning.
  prompt.on('SIGINT', () => cancel.abort())
  prompt.on('close', () => cancel.abort())
  let completed
  try {
    completed = await completeArgs(argv, (question) => prompt.question(question, { signal: cancel.signal }))
  } catch (error) {
    if (error.name !== 'AbortError') throw error
    console.log('\nCancelled. Nothing was created.')
    process.exitCode = 130
    // After Ctrl+D, closing the prompt alone can leave stdin holding the process open.
    process.stdin.destroy()
    return
  } finally {
    prompt.close()
  }
  create(completed)
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    await run(process.argv.slice(2))
  } catch (error) {
    console.error(`Error: ${error.message}\n\n${USAGE}`)
    process.exit(1)
  }
}

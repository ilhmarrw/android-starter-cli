#!/usr/bin/env node
import { chmodSync, cpSync, existsSync, mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs'
import { dirname, extname, join, relative, resolve, sep } from 'node:path'
import { fileURLToPath } from 'node:url'
import { parseArgs } from 'node:util'

const USAGE = `Usage: android-starter-cli <Name> [options]

  --compose            Jetpack Compose UI (default)
  --xml                XML views with ViewBinding
  --package <id>       Package name (default: com.example.<name>)
  --min-sdk <level>    Minimum SDK, 24-37 (default: 24)
  --dir <path>         Output folder (default: ./<Name>)
  -h, --help           Show this help`

const TEMPLATES = join(dirname(fileURLToPath(import.meta.url)), '..', 'templates')
const TEXT_FILES = new Set(['.kt', '.kts', '.xml'])
const PLACEHOLDER_PACKAGE = 'com.example.template'
const PLACEHOLDER_NAME = 'TemplateApp'
// Editors and Gradle drop these into the templates as soon as someone opens the folder.
const LOCAL_ARTIFACTS = new Set(['.gradle', '.idea', '.kotlin', '.settings', 'build', '.project', '.classpath', 'local.properties'])
export const isLocalArtifact = (templatePath) => templatePath.split(sep).some((part) => LOCAL_ARTIFACTS.has(part))
// A package segment that is a Java or Kotlin keyword produces a project that cannot compile.
const KEYWORDS = new Set(
  ('abstract as assert boolean break byte case catch char class const continue default do double else enum ' +
    'extends false final finally float for fun goto if implements import in instanceof int interface is long ' +
    'native new null object package private protected public return short static strictfp super switch ' +
    'synchronized this throw throws transient true try typealias typeof val var void volatile when while').split(' '),
)

function parse(argv) {
  const { values, positionals } = parseArgs({
    args: argv,
    allowPositionals: true,
    options: {
      compose: { type: 'boolean' },
      xml: { type: 'boolean' },
      package: { type: 'string' },
      'min-sdk': { type: 'string', default: '24' },
      dir: { type: 'string' },
      help: { type: 'boolean', short: 'h' },
    },
  })
  if (values.help) return null

  if (positionals.length !== 1) throw new Error('Give exactly one project name.')
  const [name] = positionals
  if (!/^[A-Za-z][A-Za-z0-9_-]*$/.test(name)) {
    throw new Error(`Invalid name "${name}": start with a letter, then letters, digits, "-" or "_".`)
  }
  if (values.compose && values.xml) throw new Error('Choose --compose or --xml, not both.')

  const packageName = values.package ?? `com.example.${name.toLowerCase().replace(/[^a-z0-9]/g, '')}`
  const segments = packageName.split('.')
  if (segments.length < 2 || !segments.every((s) => /^[a-z][a-z0-9_]*$/.test(s) && !KEYWORDS.has(s))) {
    throw new Error(`Invalid package "${packageName}": use lowercase like com.company.app, without keywords.`)
  }

  const minSdk = Number(values['min-sdk'])
  if (!Number.isInteger(minSdk) || minSdk < 24 || minSdk > 37) {
    throw new Error('--min-sdk must be a whole number from 24 to 37.')
  }

  return { name, packageName, minSdk, ui: values.xml ? 'xml' : 'compose', dir: resolve(values.dir ?? name) }
}

function copyLayer(layer, { name, packageName, minSdk, dir }) {
  const root = join(TEMPLATES, layer)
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
    mkdirSync(dirname(target), { recursive: true })
    if (!TEXT_FILES.has(extname(source))) {
      cpSync(source, target)
      continue
    }
    const text = readFileSync(source, 'utf8')
      .replaceAll(PLACEHOLDER_PACKAGE, packageName)
      .replaceAll(PLACEHOLDER_NAME, name)
      .replace('minSdk = 24', `minSdk = ${minSdk}`)
    writeFileSync(target, text)
  }
}

export function create(argv) {
  const options = parse(argv)
  if (!options) return console.log(USAGE)
  if (existsSync(options.dir) && readdirSync(options.dir).length > 0) {
    throw new Error(`Folder is not empty: ${options.dir}`)
  }

  copyLayer('base', options)
  copyLayer(options.ui, options)
  chmodSync(join(options.dir, 'gradlew'), 0o755)

  console.log(`Created ${options.name} (${options.ui}) in ${options.dir}`)
  console.log(`Package: ${options.packageName}`)
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    create(process.argv.slice(2))
  } catch (error) {
    console.error(`Error: ${error.message}\n\n${USAGE}`)
    process.exit(1)
  }
}

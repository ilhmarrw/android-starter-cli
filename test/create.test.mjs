import assert from 'node:assert/strict'
import { existsSync, mkdirSync, mkdtempSync, readdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { test } from 'node:test'
import { ADDONS, completeArgs, copyLayer, create, isLocalArtifact, resolveAddons } from '../bin/create.mjs'
import { chooseAgp, COMPATIBLE, detectStudios, NEWEST } from '../bin/studio.mjs'

for (const ui of ['compose', 'xml']) {
  test(`${ui}: renames every placeholder`, (t) => {
    const dir = mkdtempSync(join(tmpdir(), 'caa-'))
    t.after(() => rmSync(dir, { recursive: true, force: true }))

    create(['DemoApp', `--${ui}`, '--package', 'id.demo.shop', '--min-sdk', '26', '--dir', dir])

    assert.ok(existsSync(join(dir, 'app/src/main/kotlin/id/demo/shop/MainActivity.kt')))
    assert.match(readFileSync(join(dir, 'app/build.gradle.kts'), 'utf8'), /minSdk = 26/)
    assert.ok(existsSync(join(dir, '.gitignore')))
    assert.ok(existsSync(join(dir, 'app/.gitignore')))
    for (const entry of readdirSync(dir, { recursive: true, withFileTypes: true })) {
      if (!entry.isFile() || !/\.(kt|kts|xml)$/.test(entry.name)) continue
      const path = join(entry.parentPath, entry.name)
      assert.doesNotMatch(readFileSync(path, 'utf8'), /com\.example\.template|TemplateApp/, path)
    }
  })
}

test('rejects input that would produce a broken project', () => {
  assert.throws(() => create(['1bad']), /Invalid name/)
  assert.throws(() => create(['Demo', '--package', 'com.new.app']), /Invalid package/)
  assert.throws(() => create(['Demo', '--xml', '--compose']), /not both/)
  assert.throws(() => create(['Demo', '--min-sdk', 'abc']), /min-sdk/)
  assert.throws(() => create(['Demo', '--min-sdk', '23']), /min-sdk/)
  assert.throws(() => create(['Demo', '--studio', '2026.2']), /Invalid --studio/)
  assert.throws(() => create(['Demo', '--rooms']), /Unknown option/)
})

const templateAgp = (ui) =>
  readFileSync(join(import.meta.dirname, '..', 'templates', ui, 'gradle', 'libs.versions.toml'), 'utf8').match(
    /^agp = "([^"]+)"/m,
  )[1]

test('templates stay on the AGP line that NEWEST gives a Studio version for', () => {
  // If this fails after an AGP update, set NEWEST in bin/studio.mjs from Google's compatibility table.
  for (const ui of ['compose', 'xml']) assert.ok(templateAgp(ui).startsWith(`${NEWEST.agp}.`), ui)
})

for (const ui of ['compose', 'xml']) {
  test(`${ui}: writes the AGP that matches --studio`, (t) => {
    const root = mkdtempSync(join(tmpdir(), 'caa-'))
    t.after(() => rmSync(root, { recursive: true, force: true }))

    for (const [studio, expected] of [
      [COMPATIBLE.studio, COMPATIBLE.agp],
      [NEWEST.studio, templateAgp(ui)],
    ]) {
      const dir = join(root, studio)
      create(['DemoApp', `--${ui}`, '--studio', studio, '--dir', dir])
      const catalog = readFileSync(join(dir, 'gradle', 'libs.versions.toml'), 'utf8')
      assert.equal(catalog.match(/^agp = "([^"]+)"/m)[1], expected, studio)
    }
  })
}

test('chooses AGP from the requested or installed Studio', () => {
  const cases = [
    { installed: [], agp: COMPATIBLE.agp, says: /not found/ },
    { installed: ['2025.2.3'], agp: COMPATIBLE.agp, says: /can't open/ },
    { installed: ['2025.3.2'], agp: COMPATIBLE.agp, says: /is available with/ },
    { installed: ['2026.2.1'], agp: COMPATIBLE.agp, says: /is available with/ },
    { installed: ['2026.2.2'], agp: null, says: /using AGP 9\.5\.$/ },
    { installed: ['2026.10.1'], agp: null, says: /newer than this generator knows/ },
    // Unsupported installs are ignored, then the oldest supported one wins.
    { installed: ['2026.2.2', '2025.1.4', '2026.2.1'], agp: COMPATIBLE.agp, says: /Detected Android Studio 2026\.2\.1,/ },
    { requested: '2026.2.2', installed: ['2025.3.2'], agp: null, says: /from --studio/ },
  ]
  for (const { requested, installed, agp, says } of cases) {
    const result = chooseAgp(requested, installed)
    const label = `${requested ?? ''} [${installed}]`
    assert.equal(result.agp, agp, label)
    assert.match(result.notes.join('\n'), says, label)
  }
})

test('detects Android Studio installs and skips everything else', (t) => {
  const root = mkdtempSync(join(tmpdir(), 'caa-'))
  t.after(() => rmSync(root, { recursive: true, force: true }))
  const installs = {
    'Android Studio': '{"dataDirectoryName":"AndroidStudio2026.2.1"}',
    Preview: '{"dataDirectoryName":"AndroidStudioPreview2026.3.1"}',
    'Other IDE': '{"dataDirectoryName":"IntelliJIdea2026.2"}',
    Broken: 'not json',
    Leftover: null,
  }
  for (const [name, info] of Object.entries(installs)) {
    mkdirSync(join(root, name, 'Resources'), { recursive: true })
    if (info !== null) writeFileSync(join(root, name, 'Resources', 'product-info.json'), info)
  }

  const places = [
    [root, 'Resources'],
    [join(root, 'missing'), ''],
  ]
  assert.deepEqual(detectStudios(places), ['2026.2.1', '2026.3.1'])
})

test('skips editor and build files left inside the templates', () => {
  for (const path of ['.gradle/9.9.3/gc.properties', 'app/build/outputs/app.apk', 'local.properties']) {
    assert.ok(isLocalArtifact(join(path)), path)
  }
  for (const path of ['build.gradle.kts', 'app/gitignore', 'gradle/wrapper/gradle-wrapper.jar']) {
    assert.ok(!isLocalArtifact(join(path)), path)
  }
})

test('resolves add-ons and the Hilt they imply', () => {
  assert.deepEqual(resolveAddons({ room: true, retrofit: true }), {
    addons: new Set(['hilt', 'room', 'retrofit']),
    note: 'Added Hilt (needed by --room, --retrofit)',
  })
  assert.equal(resolveAddons({ hilt: true, room: true }).note, null)
  assert.ok(!resolveAddons({ coil: true }).addons.has('hilt'))
})

const subsets = Array.from({ length: 2 ** ADDONS.length }, (_, mask) => ADDONS.filter((_, i) => mask & (1 << i)))

for (const ui of ['compose', 'xml']) {
  test(`${ui}: no marker or blank-line run in any of the 32 add-on combinations`, (t) => {
    const root = mkdtempSync(join(tmpdir(), 'caa-'))
    t.after(() => rmSync(root, { recursive: true, force: true }))

    subsets.forEach((flags, n) => {
      const dir = join(root, String(n))
      create(['DemoApp', `--${ui}`, '--studio', NEWEST.studio, '--dir', dir, ...flags.map((flag) => `--${flag}`)])
      for (const entry of readdirSync(dir, { recursive: true, withFileTypes: true })) {
        if (!entry.isFile()) continue
        const path = join(entry.parentPath, entry.name)
        if (/\.(kt|kts|xml|toml)$/.test(entry.name)) {
          const text = readFileSync(path, 'utf8')
          assert.doesNotMatch(text, /^\s*(\/\/|#|<!--)\s*@/m, `${flags} ${path}`)
          assert.doesNotMatch(text, /\n[ \t]*\n[ \t]*\n/, `${flags} ${path}`)
        }
      }
    })
  })
}

for (const ui of ['compose', 'xml']) {
  test(`${ui}: --hilt wires the App class into the manifest`, (t) => {
    const root = mkdtempSync(join(tmpdir(), 'caa-'))
    t.after(() => rmSync(root, { recursive: true, force: true }))
    const manifest = (dir) => readFileSync(join(dir, 'app/src/main/AndroidManifest.xml'), 'utf8')

    create(['DemoApp', `--${ui}`, '--dir', join(root, 'on'), '--hilt'])
    create(['DemoApp', `--${ui}`, '--dir', join(root, 'off')])

    assert.match(manifest(join(root, 'on')), /android:name="\.App"/)
    assert.match(readFileSync(join(root, 'on', 'app/src/main/kotlin/com/example/demoapp/App.kt'), 'utf8'), /@HiltAndroidApp/)
    assert.doesNotMatch(manifest(join(root, 'off')), /android:name="\.App"/)
    assert.ok(!existsSync(join(root, 'off', 'app/src/main/kotlin/com/example/demoapp/App.kt')))
  })
}

test('does not write a file whose markers leave it empty', (t) => {
  const root = mkdtempSync(join(tmpdir(), 'caa-'))
  t.after(() => rmSync(root, { recursive: true, force: true }))
  const layer = join(root, 'layer')
  mkdirSync(layer)
  writeFileSync(join(layer, 'Room.kt'), '// @room\nclass Db\n// @end\n')
  writeFileSync(join(layer, 'Main.kt'), 'class Main\n')
  const dir = join(root, 'out')

  copyLayer(layer, { name: 'Demo', packageName: 'com.example.demo', minSdk: 24, dir, addons: new Set() })
  assert.deepEqual(readdirSync(dir), ['Main.kt'])
  copyLayer(layer, { name: 'Demo', packageName: 'com.example.demo', minSdk: 24, dir, addons: new Set(['room']) })
  assert.deepEqual(readdirSync(dir).sort(), ['Main.kt', 'Room.kt'])
})

test('skips a layer folder that does not exist', (t) => {
  const root = mkdtempSync(join(tmpdir(), 'caa-'))
  t.after(() => rmSync(root, { recursive: true, force: true }))
  const dir = join(root, 'out')

  copyLayer(join(root, 'missing'), { name: 'Demo', packageName: 'com.example.demo', minSdk: 24, dir, addons: new Set() })

  assert.ok(!existsSync(dir))
})

test('refuses to write into a folder that is not empty', () => {
  assert.throws(() => create(['Demo', '--dir', import.meta.dirname]), /not empty/)
})

// Feeds the questions from a list and records what was asked and printed.
async function answer(argv, answers) {
  const questions = []
  const messages = []
  const ask = async (question) => {
    questions.push(question)
    assert.ok(answers.length > 0, `unexpected question: ${question}`)
    return answers.shift()
  }
  const args = await completeArgs(argv, ask, (message) => messages.push(message))
  return { args, questions, messages: messages.join('\n') }
}

test('asks for name and package, and Enter accepts the suggestion', async () => {
  const { args, questions, messages } = await answer([], ['MyApp', ''])

  assert.deepEqual(args, ['MyApp', '--package', 'com.example.myapp'])
  assert.deepEqual(questions, ['Project name: ', 'Package name (com.example.myapp): '])
  assert.match(messages, /UI: Compose/)
})

test('keeps given flags and takes a typed package', async () => {
  const { args, messages } = await answer(['--xml'], ['MyApp', ' id.company.app '])

  assert.deepEqual(args, ['MyApp', '--package', 'id.company.app', '--xml'])
  assert.doesNotMatch(messages, /UI: Compose/)
})

test('asks only for the name when --package is given', async () => {
  const { args, questions } = await answer(['--package', 'id.company.app'], ['MyApp'])

  assert.deepEqual(args, ['MyApp', '--package', 'id.company.app'])
  assert.equal(questions.length, 1)
})

test('asks again after an invalid name or package', async () => {
  // "test" is an existing, non-empty folder, because the tests run from the project root.
  const { args, questions, messages } = await answer([], ['', '1bad', 'test', 'MyApp', 'bad', 'id.company.app'])

  assert.deepEqual(args, ['MyApp', '--package', 'id.company.app'])
  assert.match(messages, /Invalid name/)
  assert.match(messages, /not empty/)
  assert.match(messages, /Invalid package "bad"/)
  assert.equal(questions.length, 6)
})

test('gives no suggestion when the name makes an invalid package', async () => {
  const { args, questions, messages } = await answer([], ['New', '', 'id.company.newapp'])

  assert.deepEqual(args, ['New', '--package', 'id.company.newapp'])
  assert.equal(questions[1], 'Package name: ')
  assert.match(messages, /Invalid package/)
})

test('asks nothing when a name or --help is given', async () => {
  for (const argv of [['MyApp'], ['MyApp', '--xml'], ['--help']]) {
    assert.deepEqual((await answer(argv, [])).args, argv)
  }
})

test('keeps add-on flags when asking for the name', async () => {
  const { args } = await answer(['--room'], ['MyApp', ''])

  assert.ok(args.includes('--room'))
})

test('help lists every add-on flag', (t) => {
  const lines = []
  t.mock.method(console, 'log', (line) => lines.push(line))
  create(['--help'])
  for (const flag of ADDONS) assert.match(lines.join('\n'), new RegExp(`--${flag}\\b`), flag)
})

test('rejects bad options before asking anything', async () => {
  for (const argv of [
    ['--xml', '--compose'],
    ['--min-sdk', '23'],
    ['--package', 'com.new.app'],
    ['--dir', import.meta.dirname],
    ['--studio', 'Rabbit'],
    ['--unknown'],
  ]) {
    await assert.rejects(answer(argv, []), undefined, argv.join(' '))
  }
})

const LAYERED = {
  base: [
    'presentation/base/BaseViewModel.kt',
    'presentation/screen/main/MainViewModel.kt',
    'domain/model/Item.kt',
    'domain/repository/ItemRepository.kt',
    'domain/usecase/GetItemsUseCase.kt',
    'data/repository/ItemRepositoryImpl.kt',
  ],
  compose: [
    'presentation/base/ScreenHost.kt',
    'presentation/screen/main/MainScreen.kt',
    'presentation/theme/Theme.kt',
  ],
  xml: ['presentation/base/BaseFragment.kt', 'presentation/screen/main/MainFragment.kt'],
}

for (const ui of ['compose', 'xml']) {
  test(`${ui}: generates the layered packages`, (t) => {
    const dir = mkdtempSync(join(tmpdir(), 'caa-'))
    t.after(() => rmSync(dir, { recursive: true, force: true }))

    create(['DemoApp', `--${ui}`, '--dir', dir])

    const src = join(dir, 'app/src/main/kotlin/com/example/demoapp')
    for (const path of [...LAYERED.base, ...LAYERED[ui]]) assert.ok(existsSync(join(src, path)), path)
    assert.ok(!existsSync(join(src, 'ui')))
  })
}

for (const [flags, mapper, dao] of [
  [['--room'], true, true],
  [['--retrofit'], true, false],
]) {
  test(`${flags[0]}: generates the data layer files`, (t) => {
    const dir = mkdtempSync(join(tmpdir(), 'caa-'))
    t.after(() => rmSync(dir, { recursive: true, force: true }))

    create(['DemoApp', '--compose', ...flags, '--dir', dir])

    const src = join(dir, 'app/src/main/kotlin/com/example/demoapp')
    assert.equal(existsSync(join(src, 'data/mapper/ItemMapper.kt')), mapper)
    assert.equal(existsSync(join(src, 'data/local/base/BaseDao.kt')), dao)
  })
}

test('datastore: settings go through the domain layer', (t) => {
  const dir = mkdtempSync(join(tmpdir(), 'caa-'))
  t.after(() => rmSync(dir, { recursive: true, force: true }))

  create(['DemoApp', '--compose', '--datastore', '--dir', dir])

  const src = join(dir, 'app/src/main/kotlin/com/example/demoapp')
  for (const path of [
    'domain/repository/SettingsRepository.kt',
    'data/repository/SettingsRepositoryImpl.kt',
    'domain/usecase/GetLaunchCountUseCase.kt',
    'domain/usecase/IncrementLaunchCountUseCase.kt',
  ]) assert.ok(existsSync(join(src, path)), path)
  assert.ok(!existsSync(join(src, 'data/SettingsStore.kt')))
})

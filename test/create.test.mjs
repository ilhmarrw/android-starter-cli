import assert from 'node:assert/strict'
import { existsSync, mkdtempSync, readdirSync, readFileSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { test } from 'node:test'
import { completeArgs, create, isLocalArtifact } from '../bin/create.mjs'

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
})

test('skips editor and build files left inside the templates', () => {
  for (const path of ['.gradle/9.9.3/gc.properties', 'app/build/outputs/app.apk', 'local.properties']) {
    assert.ok(isLocalArtifact(join(path)), path)
  }
  for (const path of ['build.gradle.kts', 'app/gitignore', 'gradle/wrapper/gradle-wrapper.jar']) {
    assert.ok(!isLocalArtifact(join(path)), path)
  }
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

test('rejects bad options before asking anything', async () => {
  for (const argv of [
    ['--xml', '--compose'],
    ['--min-sdk', '23'],
    ['--package', 'com.new.app'],
    ['--dir', import.meta.dirname],
    ['--unknown'],
  ]) {
    await assert.rejects(answer(argv, []), undefined, argv.join(' '))
  }
})

import assert from 'node:assert/strict'
import { existsSync, mkdtempSync, readdirSync, readFileSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { test } from 'node:test'
import { create, isLocalArtifact } from '../bin/create.mjs'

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

import assert from 'node:assert/strict'
import { test } from 'node:test'
import { applyMarkers } from '../bin/markers.mjs'

const kt = '// @room\nroom\n// @end\nkeep\n'
test('keeps a block when its flag is on', () => assert.equal(applyMarkers(kt, new Set(['room'])), 'room\nkeep\n'))
test('drops a block when its flag is off', () => assert.equal(applyMarkers(kt, new Set()), 'keep\n'))
test('a,b keeps for any', () => assert.equal(applyMarkers('# @retrofit,coil\nnet\n# @end\n', new Set(['coil'])), 'net\n'))
test('!flag keeps when off', () => {
  const t = '// @!hilt\nmanual\n// @end\n'
  assert.equal(applyMarkers(t, new Set()), 'manual\n')
  assert.equal(applyMarkers(t, new Set(['hilt'])), '')
})
test('nested block needs its parent', () => {
  const t = '// @room\na\n// @retrofit\nb\n// @end\n// @end\n'
  assert.equal(applyMarkers(t, new Set(['retrofit'])), '')
  assert.equal(applyMarkers(t, new Set(['room', 'retrofit'])), 'a\nb\n')
})
test('xml markers', () => assert.equal(applyMarkers('<!-- @coil -->\n<img/>\n<!-- @end -->\n', new Set(['coil'])), '<img/>\n'))
test('indented markers', () => assert.equal(applyMarkers('  // @hilt\n  @Inject\n  // @end\n', new Set(['hilt'])), '  @Inject\n'))
test('unbalanced throws', () => {
  assert.throws(() => applyMarkers('// @room\nx\n', new Set(), 'A.kt'), /Unbalanced marker in A\.kt/)
  assert.throws(() => applyMarkers('x\n// @end\n', new Set(), 'A.kt'), /Unbalanced marker in A\.kt/)
})
test('leaves CRLF lines alone', () => assert.equal(applyMarkers('a\r\n// @room\r\nb\r\n// @end\r\n', new Set()), 'a\r\n'))
test('unknown marker throws', () => {
  for (const marker of ['// @rooms', '// @room,nope', '// @!nope']) {
    assert.throws(() => applyMarkers(`${marker}\nx\n// @end\n`, new Set(), 'A.kt'), /Unknown marker "@(rooms|nope)" in A\.kt/, marker)
  }
})
test('! cannot be combined with a list', () => {
  assert.throws(() => applyMarkers('// @!room,coil\nx\n// @end\n', new Set(), 'A.kt'), /Unknown marker "@!room" in A\.kt/)
})
